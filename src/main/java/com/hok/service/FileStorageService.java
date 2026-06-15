package com.hok.service;

import com.hok.model.Admin;
import com.hok.model.Equipment;
import com.hok.model.EquipmentType;
import com.hok.model.Hero;
import com.hok.model.HeroType;
import com.hok.model.MatchRecord;
import com.hok.model.MatchResult;
import com.hok.model.Player;
import com.hok.model.PlayerHeroLoadout;
import com.hok.model.Team;
import com.hok.util.PasswordHasher;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Base64;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Stream;

public final class FileStorageService {
    private static final String ADMINS_FILE = "admins.csv";
    private static final String PLAYERS_FILE = "players.csv";
    private static final String TEAMS_FILE = "teams.csv";
    private static final String HEROES_FILE = "heroes.csv";
    private static final String EQUIPMENT_FILE = "equipment.csv";
    private static final String MATCHES_FILE = "matches.csv";

    private static final String[] ADMINS_HEADER = {
            "id", "username", "passwordHash", "displayName", "adminLevel"
    };
    private static final String[] PLAYERS_HEADER = {
            "id", "username", "passwordHash", "displayName", "playerId",
            "teamId", "level", "totalMatches", "wins", "losses", "winRate",
            "heroLoadouts"
    };
    private static final String[] TEAMS_HEADER = {
            "teamId", "name", "memberPlayerIds", "totalMatches",
            "wins", "losses", "winRate"
    };
    private static final String[] HEROES_HEADER = {
            "heroId", "name", "type", "health", "attack", "defense",
            "difficulty", "compatibleEquipmentIds"
    };
    private static final String[] EQUIPMENT_HEADER = {
            "equipmentId", "name", "type", "attackBonus", "magicBonus",
            "defenseBonus", "healthBonus", "movementBonus", "usageCount"
    };
    private static final String[] MATCHES_HEADER = {
            "matchId", "matchDate", "teamAId", "teamBId",
            "winnerTeamId", "result", "playerHeroPickIds", "playerTeamIds"
    };

    private final Path dataDirectory;

    public FileStorageService(Path dataDirectory) {
        this.dataDirectory = Objects.requireNonNull(
                dataDirectory, "dataDirectory must not be null");
    }

    public GameDataManager load() {
        requireAllFiles();
        try {
            GameDataManager data = new GameDataManager();
            loadAdmins(data);
            loadEquipment(data);
            loadHeroes(data);
            loadTeams(data);
            loadPlayers(data);
            loadMatches(data);
            data.refreshEquipmentUsageCounts();
            validateLoadedData(data);
            return data;
        } catch (StorageException exception) {
            throw exception;
        } catch (IOException exception) {
            throw new StorageException(
                    Reason.IO_ERROR, "unable to read stored data", exception);
        } catch (RuntimeException exception) {
            throw invalid("stored data is invalid: " + exception.getMessage(), exception);
        }
    }

    public void save(GameDataManager data) {
        Objects.requireNonNull(data, "data must not be null");
        data.refreshEquipmentUsageCounts();
        try {
            validateLoadedData(data);
        } catch (StorageException exception) {
            throw exception;
        } catch (RuntimeException exception) {
            throw invalid("data cannot be saved: " + exception.getMessage(), exception);
        }

        Map<String, String> contents = new LinkedHashMap<>();
        contents.put(ADMINS_FILE, createAdminsCsv(data));
        contents.put(PLAYERS_FILE, createPlayersCsv(data));
        contents.put(TEAMS_FILE, createTeamsCsv(data));
        contents.put(HEROES_FILE, createHeroesCsv(data));
        contents.put(EQUIPMENT_FILE, createEquipmentCsv(data));
        contents.put(MATCHES_FILE, createMatchesCsv(data));

        Path absoluteDirectory = dataDirectory.toAbsolutePath();
        Path parent = absoluteDirectory.getParent();
        if (parent == null) {
            throw new StorageException(
                    Reason.IO_ERROR, "unable to determine storage location");
        }
        Path stagingDirectory = null;
        Path previousDirectory = null;
        try {
            Files.createDirectories(parent);
            stagingDirectory = Files.createTempDirectory(
                    parent, absoluteDirectory.getFileName() + "-staging-");
            for (Map.Entry<String, String> entry : contents.entrySet()) {
                Files.write(stagingDirectory.resolve(entry.getKey()),
                        entry.getValue().getBytes(StandardCharsets.UTF_8));
            }

            if (Files.exists(absoluteDirectory)) {
                previousDirectory = parent.resolve(
                        absoluteDirectory.getFileName() + "-previous-"
                                + System.nanoTime());
                replace(absoluteDirectory, previousDirectory);
            }
            try {
                replace(stagingDirectory, absoluteDirectory);
                stagingDirectory = null;
            } catch (IOException exception) {
                if (previousDirectory != null
                        && !Files.exists(absoluteDirectory)) {
                    replace(previousDirectory, absoluteDirectory);
                    previousDirectory = null;
                }
                throw exception;
            }
            try {
                deleteRecursively(previousDirectory);
                previousDirectory = null;
            } catch (IOException ignored) {
                // Persisted data is already committed; cleanup can be retried.
            }
        } catch (IOException exception) {
            throw new StorageException(
                Reason.IO_ERROR, "unable to save data", exception);
        } finally {
            try {
                deleteRecursively(stagingDirectory);
            } catch (IOException ignored) {
                // Cleanup failure does not replace the original save result.
            }
        }
    }

    public Path getDataDirectory() {
        return dataDirectory;
    }

    public boolean hasAnyStoredData() {
        for (String fileName : requiredFiles()) {
            if (Files.exists(dataDirectory.resolve(fileName))) {
                return true;
            }
        }
        return false;
    }

    public Path backupExistingData() {
        if (!Files.exists(dataDirectory)) {
            return null;
        }
        Path absoluteDirectory = dataDirectory.toAbsolutePath();
        Path parent = absoluteDirectory.getParent();
        if (parent == null) {
            throw new StorageException(
                    Reason.IO_ERROR, "unable to determine backup location");
        }
        Path backup = parent.resolve(
                absoluteDirectory.getFileName() + "-backup-"
                        + System.currentTimeMillis());
        try {
            replace(absoluteDirectory, backup);
            return backup;
        } catch (IOException exception) {
            throw new StorageException(
                    Reason.IO_ERROR, "unable to back up stored data", exception);
        }
    }

    private void requireAllFiles() {
        if (!Files.isDirectory(dataDirectory)) {
            throw new StorageException(
                    Reason.MISSING_DATA, "data directory does not exist");
        }
        for (String fileName : requiredFiles()) {
            if (!Files.isRegularFile(dataDirectory.resolve(fileName))) {
                throw new StorageException(
                        Reason.MISSING_DATA, "missing data file: " + fileName);
            }
        }
    }

    private void loadAdmins(GameDataManager data) throws IOException {
        List<List<String>> rows = readRows(ADMINS_FILE, ADMINS_HEADER);
        for (int index = 0; index < rows.size(); index++) {
            List<String> row = rows.get(index);
            try {
                Admin admin = new Admin(
                        required(row.get(0), "admin id"),
                        required(row.get(1), "admin username"),
                        required(row.get(2), "admin password hash"),
                        required(row.get(3), "admin display name"),
                        required(row.get(4), "admin level"));
                data.addAdmin(admin.getId(), admin);
            } catch (RuntimeException exception) {
                throw rowError(ADMINS_FILE, index + 2, exception);
            }
        }
    }

    private void loadPlayers(GameDataManager data) throws IOException {
        List<List<String>> rows = readRows(PLAYERS_FILE, PLAYERS_HEADER);
        for (int index = 0; index < rows.size(); index++) {
            List<String> row = rows.get(index);
            try {
                Player player = new Player(
                        required(row.get(0), "person id"),
                        required(row.get(1), "player username"),
                        required(row.get(2), "player password hash"),
                        required(row.get(3), "player display name"),
                        required(row.get(4), "player id"),
                        row.get(5),
                        integer(row.get(6), "level"),
                        integer(row.get(7), "total matches"),
                        integer(row.get(8), "wins"),
                        integer(row.get(9), "losses"),
                        decimal(row.get(10), "win rate"),
                        decodeLoadouts(row.get(11), data));
                data.addPlayer(player.getPlayerId(), player);
            } catch (RuntimeException exception) {
                throw rowError(PLAYERS_FILE, index + 2, exception);
            }
        }
    }

    private void loadTeams(GameDataManager data) throws IOException {
        List<List<String>> rows = readRows(TEAMS_FILE, TEAMS_HEADER);
        for (int index = 0; index < rows.size(); index++) {
            List<String> row = rows.get(index);
            try {
                Team team = new Team(
                        required(row.get(0), "team id"),
                        required(row.get(1), "team name"),
                        decodeList(row.get(2)),
                        integer(row.get(3), "total matches"),
                        integer(row.get(4), "wins"),
                        integer(row.get(5), "losses"),
                        decimal(row.get(6), "win rate"));
                data.addTeam(team.getTeamId(), team);
            } catch (RuntimeException exception) {
                throw rowError(TEAMS_FILE, index + 2, exception);
            }
        }
    }

    private void loadHeroes(GameDataManager data) throws IOException {
        List<List<String>> rows = readRows(HEROES_FILE, HEROES_HEADER);
        for (int index = 0; index < rows.size(); index++) {
            List<String> row = rows.get(index);
            try {
                Hero hero = new Hero(
                        required(row.get(0), "hero id"),
                        required(row.get(1), "hero name"),
                        enumValue(HeroType.class, row.get(2), "hero type"),
                        integer(row.get(3), "health"),
                        integer(row.get(4), "attack"),
                        integer(row.get(5), "defense"),
                        integer(row.get(6), "difficulty"),
                        decodeList(row.get(7)));
                data.addHero(hero.getHeroId(), hero);
            } catch (RuntimeException exception) {
                throw rowError(HEROES_FILE, index + 2, exception);
            }
        }
    }

    private void loadEquipment(GameDataManager data) throws IOException {
        List<List<String>> rows = readRows(EQUIPMENT_FILE, EQUIPMENT_HEADER);
        for (int index = 0; index < rows.size(); index++) {
            List<String> row = rows.get(index);
            try {
                Equipment item = new Equipment(
                        required(row.get(0), "equipment id"),
                        required(row.get(1), "equipment name"),
                        enumValue(EquipmentType.class, row.get(2), "equipment type"),
                        integer(row.get(3), "attack bonus"),
                        integer(row.get(4), "magic bonus"),
                        integer(row.get(5), "defense bonus"),
                        integer(row.get(6), "health bonus"),
                        integer(row.get(7), "movement bonus"),
                        integer(row.get(8), "usage count"));
                data.addEquipment(item.getEquipmentId(), item);
            } catch (RuntimeException exception) {
                throw rowError(EQUIPMENT_FILE, index + 2, exception);
            }
        }
    }

    private void loadMatches(GameDataManager data) throws IOException {
        List<List<String>> rows = readRows(MATCHES_FILE, MATCHES_HEADER);
        for (int index = 0; index < rows.size(); index++) {
            List<String> row = rows.get(index);
            try {
                MatchRecord match = new MatchRecord(
                        required(row.get(0), "match id"),
                        date(row.get(1), "match date"),
                        required(row.get(2), "team A id"),
                        required(row.get(3), "team B id"),
                        row.get(4),
                        enumValue(MatchResult.class, row.get(5), "match result"),
                        decodeMap(row.get(6)),
                        decodeMap(row.get(7)));
                data.addMatchRecord(match);
            } catch (RuntimeException exception) {
                throw rowError(MATCHES_FILE, index + 2, exception);
            }
        }
    }

    private List<List<String>> readRows(
            String fileName, String[] expectedHeader) throws IOException {
        String content = new String(
                Files.readAllBytes(dataDirectory.resolve(fileName)),
                StandardCharsets.UTF_8);
        List<List<String>> rows = parseCsv(content);
        if (rows.isEmpty()) {
            throw invalid(fileName + " is empty");
        }
        List<String> header = rows.remove(0);
        if (header.size() != expectedHeader.length) {
            throw invalid(fileName + " has an invalid header");
        }
        for (int index = 0; index < expectedHeader.length; index++) {
            if (!expectedHeader[index].equals(header.get(index))) {
                throw invalid(fileName + " has an invalid header");
            }
        }
        for (int index = 0; index < rows.size(); index++) {
            if (rows.get(index).size() != expectedHeader.length) {
                throw invalid(fileName + " row " + (index + 2)
                        + " has " + rows.get(index).size()
                        + " fields; expected " + expectedHeader.length);
            }
        }
        return rows;
    }

    private String createAdminsCsv(GameDataManager data) {
        List<List<String>> rows = new ArrayList<>();
        for (Admin admin : data.getAllAdmins()) {
            rows.add(row(admin.getId(), admin.getUsername(), admin.getPasswordHash(),
                    admin.getDisplayName(), admin.getAdminLevel()));
        }
        return createCsv(ADMINS_HEADER, rows);
    }

    private String createPlayersCsv(GameDataManager data) {
        List<List<String>> rows = new ArrayList<>();
        for (Player player : data.getAllPlayers()) {
            rows.add(row(player.getId(), player.getUsername(),
                    player.getPasswordHash(), player.getDisplayName(),
                    player.getPlayerId(), player.getTeamId(),
                    number(player.getLevel()), number(player.getTotalMatches()),
                    number(player.getWins()), number(player.getLosses()),
                    number(player.getWinRate()),
                    encodeLoadouts(player.getHeroLoadouts())));
        }
        return createCsv(PLAYERS_HEADER, rows);
    }

    private String createTeamsCsv(GameDataManager data) {
        List<List<String>> rows = new ArrayList<>();
        for (Team team : data.getAllTeams()) {
            rows.add(row(team.getTeamId(), team.getName(),
                    encodeList(team.getMemberPlayerIds()),
                    number(team.getTotalMatches()), number(team.getWins()),
                    number(team.getLosses()), number(team.getWinRate())));
        }
        return createCsv(TEAMS_HEADER, rows);
    }

    private String createHeroesCsv(GameDataManager data) {
        List<List<String>> rows = new ArrayList<>();
        for (Hero hero : data.getAllHeroes()) {
            rows.add(row(hero.getHeroId(), hero.getName(), hero.getType().name(),
                    number(hero.getHealth()), number(hero.getAttack()),
                    number(hero.getDefense()), number(hero.getDifficulty()),
                    encodeList(hero.getCompatibleEquipmentIds())));
        }
        return createCsv(HEROES_HEADER, rows);
    }

    private String createEquipmentCsv(GameDataManager data) {
        List<List<String>> rows = new ArrayList<>();
        for (Equipment item : data.getAllEquipment()) {
            rows.add(row(item.getEquipmentId(), item.getName(), item.getType().name(),
                    number(item.getAttackBonus()), number(item.getMagicBonus()),
                    number(item.getDefenseBonus()), number(item.getHealthBonus()),
                    number(item.getMovementBonus()), number(item.getUsageCount())));
        }
        return createCsv(EQUIPMENT_HEADER, rows);
    }

    private String createMatchesCsv(GameDataManager data) {
        List<List<String>> rows = new ArrayList<>();
        for (MatchRecord match : data.getAllMatchRecords()) {
            rows.add(row(match.getMatchId(), match.getMatchDate().toString(),
                    match.getTeamAId(), match.getTeamBId(), match.getWinnerTeamId(),
                    match.getResult().name(),
                    encodeMap(match.getPlayerHeroPickIds()),
                    encodeMap(match.getPlayerTeamIds())));
        }
        return createCsv(MATCHES_HEADER, rows);
    }

    private static String createCsv(String[] header, List<List<String>> rows) {
        StringBuilder content = new StringBuilder();
        appendRow(content, row(header));
        for (List<String> row : rows) {
            appendRow(content, row);
        }
        return content.toString();
    }

    private static void appendRow(StringBuilder content, List<String> row) {
        for (int index = 0; index < row.size(); index++) {
            if (index > 0) {
                content.append(',');
            }
            content.append(escapeCsv(row.get(index)));
        }
        content.append('\n');
    }

    private static String escapeCsv(String value) {
        String safe = value == null ? "" : value;
        if (safe.indexOf(',') >= 0 || safe.indexOf('"') >= 0
                || safe.indexOf('\n') >= 0 || safe.indexOf('\r') >= 0) {
            return "\"" + safe.replace("\"", "\"\"") + "\"";
        }
        return safe;
    }

    private static List<List<String>> parseCsv(String content) {
        List<List<String>> rows = new ArrayList<>();
        List<String> row = new ArrayList<>();
        StringBuilder field = new StringBuilder();
        boolean quoted = false;
        boolean justClosedQuote = false;

        for (int index = 0; index < content.length(); index++) {
            char character = content.charAt(index);
            if (quoted) {
                if (character == '"') {
                    if (index + 1 < content.length()
                            && content.charAt(index + 1) == '"') {
                        field.append('"');
                        index++;
                    } else {
                        quoted = false;
                        justClosedQuote = true;
                    }
                } else {
                    field.append(character);
                }
            } else if (character == '"' && field.length() == 0 && !justClosedQuote) {
                quoted = true;
            } else if (character == '"') {
                throw invalid("unexpected quote in an unquoted CSV field");
            } else if (character == ',') {
                row.add(field.toString());
                field.setLength(0);
                justClosedQuote = false;
            } else if (character == '\n' || character == '\r') {
                if (character == '\r' && index + 1 < content.length()
                        && content.charAt(index + 1) == '\n') {
                    index++;
                }
                row.add(field.toString());
                field.setLength(0);
                rows.add(row);
                row = new ArrayList<>();
                justClosedQuote = false;
            } else {
                if (justClosedQuote) {
                    throw invalid("unexpected text after a quoted CSV field");
                }
                field.append(character);
            }
        }
        if (quoted) {
            throw invalid("unterminated quoted CSV field");
        }
        if (field.length() > 0 || !row.isEmpty()) {
            row.add(field.toString());
            rows.add(row);
        }
        return rows;
    }

    private static String encodeList(List<String> values) {
        StringBuilder encoded = new StringBuilder();
        for (String value : values) {
            if (encoded.length() > 0) {
                encoded.append(';');
            }
            encoded.append(encode(value));
        }
        return encoded.toString();
    }

    private static List<String> decodeList(String value) {
        List<String> decoded = new ArrayList<>();
        if (value == null || value.isEmpty()) {
            return decoded;
        }
        for (String item : value.split(";", -1)) {
            decoded.add(decode(item));
        }
        return decoded;
    }

    private static String encodeMap(Map<String, String> values) {
        StringBuilder encoded = new StringBuilder();
        for (Map.Entry<String, String> entry : values.entrySet()) {
            if (encoded.length() > 0) {
                encoded.append(';');
            }
            encoded.append(encode(entry.getKey()))
                    .append(':')
                    .append(encode(entry.getValue()));
        }
        return encoded.toString();
    }

    private static String encodeLoadouts(List<PlayerHeroLoadout> loadouts) {
        StringBuilder encoded = new StringBuilder();
        for (PlayerHeroLoadout loadout : loadouts) {
            if (encoded.length() > 0) {
                encoded.append(';');
            }
            encoded.append(encode(loadout.getHero().getHeroId()))
                    .append(':');
            for (int index = 0; index < loadout.getEquipment().size(); index++) {
                if (index > 0) {
                    encoded.append(',');
                }
                encoded.append(encode(
                        loadout.getEquipment().get(index).getEquipmentId()));
            }
        }
        return encoded.toString();
    }

    private static List<PlayerHeroLoadout> decodeLoadouts(
            String value, GameDataManager data) {
        List<PlayerHeroLoadout> loadouts = new ArrayList<>();
        if (value == null || value.isEmpty()) {
            return loadouts;
        }
        for (String encodedLoadout : value.split(";", -1)) {
            int separator = encodedLoadout.indexOf(':');
            if (separator <= 0) {
                throw new IllegalArgumentException(
                        "invalid encoded hero loadout");
            }
            String heroId = decode(encodedLoadout.substring(0, separator));
            Hero hero = data.getHeroById(heroId);
            if (hero == null) {
                throw new IllegalArgumentException(
                        "unknown hero ID in player loadout: " + heroId);
            }

            List<Equipment> items = new ArrayList<>();
            String encodedItems = encodedLoadout.substring(separator + 1);
            if (!encodedItems.isEmpty()) {
                for (String encodedItem : encodedItems.split(",", -1)) {
                    String equipmentId = decode(encodedItem);
                    Equipment item = data.getEquipmentById(equipmentId);
                    if (item == null) {
                        throw new IllegalArgumentException(
                                "unknown equipment ID in player loadout: "
                                        + equipmentId);
                    }
                    items.add(item);
                }
            }
            loadouts.add(new PlayerHeroLoadout(hero, items));
        }
        return loadouts;
    }

    private static Map<String, String> decodeMap(String value) {
        Map<String, String> decoded = new LinkedHashMap<>();
        if (value == null || value.isEmpty()) {
            return decoded;
        }
        for (String pair : value.split(";", -1)) {
            int separator = pair.indexOf(':');
            if (separator <= 0 || separator == pair.length() - 1) {
                throw new IllegalArgumentException("invalid encoded map");
            }
            String previous = decoded.put(
                    decode(pair.substring(0, separator)),
                    decode(pair.substring(separator + 1)));
            if (previous != null) {
                throw new IllegalArgumentException("duplicate map key");
            }
        }
        return decoded;
    }

    private static String encode(String value) {
        return Base64.getUrlEncoder().withoutPadding().encodeToString(
                required(value, "encoded value").getBytes(StandardCharsets.UTF_8));
    }

    private static String decode(String value) {
        try {
            return new String(
                    Base64.getUrlDecoder().decode(value), StandardCharsets.UTF_8);
        } catch (IllegalArgumentException exception) {
            throw new IllegalArgumentException("invalid encoded value", exception);
        }
    }

    private static void validateLoadedData(GameDataManager data) {
        if (data.getAdminCount() == 0) {
            throw invalid("at least one administrator is required");
        }
        if (data.getTeamCount() < 3) {
            throw invalid("at least three teams are required");
        }

        Set<String> usernames = new HashSet<>();
        for (Admin admin : data.getAllAdmins()) {
            required(admin.getId(), "admin id");
            unique(usernames, admin.getUsername(), "username");
            validPasswordHash(admin.getPasswordHash(), "admin password hash");
            required(admin.getDisplayName(), "admin display name");
            required(admin.getAdminLevel(), "admin level");
        }
        for (Equipment item : data.getAllEquipment()) {
            required(item.getEquipmentId(), "equipment id");
            required(item.getName(), "equipment name");
            Objects.requireNonNull(item.getType(), "equipment type must not be null");
            nonNegative(item.getAttackBonus(), "attack bonus");
            nonNegative(item.getMagicBonus(), "magic bonus");
            nonNegative(item.getDefenseBonus(), "defense bonus");
            nonNegative(item.getHealthBonus(), "health bonus");
            nonNegative(item.getMovementBonus(), "movement bonus");
            nonNegative(item.getUsageCount(), "usage count");
        }
        for (Hero hero : data.getAllHeroes()) {
            required(hero.getHeroId(), "hero id");
            required(hero.getName(), "hero name");
            Objects.requireNonNull(hero.getType(), "hero type must not be null");
            nonNegative(hero.getHealth(), "health");
            nonNegative(hero.getAttack(), "attack");
            nonNegative(hero.getDefense(), "defense");
            if (hero.getDifficulty() < 1 || hero.getDifficulty() > 5) {
                throw invalid("hero difficulty must be from 1 to 5");
            }
            references(hero.getCompatibleEquipmentIds(), "equipment",
                    data::hasEquipment);
        }
        for (Team team : data.getAllTeams()) {
            required(team.getTeamId(), "team id");
            required(team.getName(), "team name");
            if (team.getMemberPlayerIds().size() < 5) {
                throw invalid("team must contain at least five players: "
                        + team.getTeamId());
            }
            matchTotals(team.getTotalMatches(), team.getWins(), team.getLosses());
            percentage(team.getWinRate(), "team win rate");
            consistentRate(team.getWins(), team.getTotalMatches(),
                    team.getWinRate(), "team win rate");
            references(team.getMemberPlayerIds(), "player", data::hasPlayer);
            for (String playerId : team.getMemberPlayerIds()) {
                Player player = data.getPlayerById(playerId);
                if (!team.getTeamId().equals(player.getTeamId())) {
                    throw invalid("team membership is inconsistent for player: "
                            + playerId);
                }
            }
        }
        for (Player player : data.getAllPlayers()) {
            required(player.getId(), "person id");
            required(player.getPlayerId(), "player id");
            unique(usernames, player.getUsername(), "username");
            validPasswordHash(player.getPasswordHash(), "player password hash");
            required(player.getDisplayName(), "player display name");
            matchTotals(player.getTotalMatches(), player.getWins(), player.getLosses());
            nonNegative(player.getLevel(), "level");
            percentage(player.getWinRate(), "player win rate");
            consistentRate(player.getWins(), player.getTotalMatches(),
                    player.getWinRate(), "player win rate");
            if (!isBlank(player.getTeamId()) && !data.hasTeam(player.getTeamId())) {
                throw invalid("unknown team ID: " + player.getTeamId());
            }
            if (!isBlank(player.getTeamId())
                    && !data.getTeamById(player.getTeamId())
                    .getMemberPlayerIds().contains(player.getPlayerId())) {
                throw invalid("player is missing from team member list: "
                        + player.getPlayerId());
            }
            validatePlayerLoadouts(player, data);
        }

        Set<String> matchIds = new HashSet<>();
        for (MatchRecord match : data.getAllMatchRecords()) {
            unique(matchIds, match.getMatchId(), "match ID");
            Objects.requireNonNull(match.getMatchDate(), "match date must not be null");
            if (!data.hasTeam(match.getTeamAId())
                    || !data.hasTeam(match.getTeamBId())) {
                throw invalid("match references an unknown team");
            }
            if (match.getTeamAId().equals(match.getTeamBId())) {
                throw invalid("match teams must be different");
            }
            Objects.requireNonNull(match.getResult(), "match result must not be null");
            if ((match.getResult() == MatchResult.WIN
                    || match.getResult() == MatchResult.LOSS)
                    && isBlank(match.getWinnerTeamId())) {
                throw invalid("winning match must specify a winner");
            }
            if ((match.getResult() == MatchResult.DRAW
                    || match.getResult() == MatchResult.CANCELLED)
                    && !isBlank(match.getWinnerTeamId())) {
                throw invalid(
                        "drawn or cancelled match must not specify a winner");
            }
            if (!isBlank(match.getWinnerTeamId())
                    && !match.getWinnerTeamId().equals(match.getTeamAId())
                    && !match.getWinnerTeamId().equals(match.getTeamBId())) {
                throw invalid("match winner must be one of the participating teams");
            }
            Map<String, String> picks = match.getPlayerHeroPickIds();
            Map<String, String> playerTeams = match.getPlayerTeamIds();
            if (picks.isEmpty() && match.getResult() == MatchResult.CANCELLED
                    && playerTeams.isEmpty()) {
                continue;
            }
            if (picks.isEmpty() || !picks.keySet().equals(playerTeams.keySet())) {
                throw invalid(
                        "every match player must have both a hero and a team");
            }
            int teamACount = 0;
            int teamBCount = 0;
            for (Map.Entry<String, String> pick : picks.entrySet()) {
                if (!data.hasPlayer(pick.getKey())) {
                    throw invalid("match references unknown player: " + pick.getKey());
                }
                if (!data.hasHero(pick.getValue())) {
                    throw invalid("match references unknown hero: " + pick.getValue());
                }
                String historicalTeamId = playerTeams.get(pick.getKey());
                if (match.getTeamAId().equals(historicalTeamId)) {
                    teamACount++;
                } else if (match.getTeamBId().equals(historicalTeamId)) {
                    teamBCount++;
                } else {
                    throw invalid(
                            "match player is assigned to a non-participating team: "
                                    + pick.getKey());
                }
                if (!data.getPlayerById(pick.getKey()).getOwnedHeroIds()
                        .contains(pick.getValue())) {
                    throw invalid("match player does not own selected hero: "
                            + pick.getKey());
                }
            }
            if (teamACount == 0 || teamACount != teamBCount) {
                throw invalid(
                        "match teams must have equal non-zero player counts");
            }
        }
    }

    private static void matchTotals(int total, int wins, int losses) {
        nonNegative(total, "total matches");
        nonNegative(wins, "wins");
        nonNegative(losses, "losses");
        if (wins + losses > total) {
            throw invalid("wins and losses exceed total matches");
        }
    }

    private static void references(
            List<String> ids, String type, IdChecker checker) {
        Set<String> uniqueIds = new HashSet<>();
        for (String id : ids) {
            required(id, type + " id");
            if (!uniqueIds.add(id)) {
                throw invalid("duplicate " + type + " ID: " + id);
            }
            if (!checker.exists(id)) {
                throw invalid("unknown " + type + " ID: " + id);
            }
        }
    }

    private static void validatePlayerLoadouts(
            Player player, GameDataManager data) {
        Set<String> heroIds = new HashSet<>();
        for (PlayerHeroLoadout loadout : player.getHeroLoadouts()) {
            Hero hero = Objects.requireNonNull(
                    loadout.getHero(), "loadout hero must not be null");
            String heroId = required(hero.getHeroId(), "hero id");
            if (data.getHeroById(heroId) != hero) {
                throw invalid("player loadout references an unknown hero: "
                        + heroId);
            }
            if (!heroIds.add(heroId)) {
                throw invalid("duplicate hero ID: " + heroId);
            }

            Set<String> equipmentIds = new HashSet<>();
            for (Equipment item : loadout.getEquipment()) {
                String equipmentId = required(
                        item.getEquipmentId(), "equipment id");
                if (data.getEquipmentById(equipmentId) != item) {
                    throw invalid(
                            "player loadout references unknown equipment: "
                                    + equipmentId);
                }
                if (!equipmentIds.add(equipmentId)) {
                    throw invalid("duplicate equipment ID: " + equipmentId);
                }
                if (!hero.getCompatibleEquipmentIds().contains(equipmentId)) {
                    throw invalid("equipment " + equipmentId
                            + " is not compatible with hero " + heroId);
                }
            }
        }
    }

    private static void unique(Set<String> values, String value, String name) {
        String normalized = required(value, name).toLowerCase(java.util.Locale.ROOT);
        if (!values.add(normalized)) {
            throw invalid("duplicate " + name + ": " + value);
        }
    }

    private static void nonNegative(int value, String name) {
        if (value < 0) {
            throw invalid(name + " must not be negative");
        }
    }

    private static void percentage(double value, String name) {
        if (Double.isNaN(value) || Double.isInfinite(value)
                || value < 0.0 || value > 100.0) {
            throw invalid(name + " must be from 0 to 100");
        }
    }

    private static void consistentRate(
            int wins, int totalMatches, double value, String name) {
        double expected = totalMatches == 0
                ? 0.0
                : Math.round((wins * 1000.0) / totalMatches) / 10.0;
        if (Double.compare(expected, value) != 0) {
            throw invalid(name + " is inconsistent with match totals");
        }
    }

    private static void validPasswordHash(String value, String name) {
        if (!PasswordHasher.isValidHash(value)) {
            throw invalid(name + " is invalid");
        }
    }

    private static String required(String value, String name) {
        if (isBlank(value)) {
            throw new IllegalArgumentException(name + " must not be blank");
        }
        return value.trim();
    }

    private static boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    private static int integer(String value, String name) {
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException(name + " is not an integer", exception);
        }
    }

    private static double decimal(String value, String name) {
        try {
            return Double.parseDouble(value);
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException(name + " is not a number", exception);
        }
    }

    private static LocalDate date(String value, String name) {
        try {
            return LocalDate.parse(value);
        } catch (DateTimeParseException exception) {
            throw new IllegalArgumentException(name + " is invalid", exception);
        }
    }

    private static <E extends Enum<E>> E enumValue(
            Class<E> type, String value, String name) {
        try {
            return Enum.valueOf(type, value);
        } catch (IllegalArgumentException exception) {
            throw new IllegalArgumentException(name + " is invalid", exception);
        }
    }

    private static String number(int value) {
        return Integer.toString(value);
    }

    private static String number(double value) {
        return Double.toString(value);
    }

    private static List<String> row(String... values) {
        List<String> row = new ArrayList<>();
        java.util.Collections.addAll(row, values);
        return row;
    }

    private static String[] requiredFiles() {
        return new String[] {
                ADMINS_FILE, PLAYERS_FILE, TEAMS_FILE,
                HEROES_FILE, EQUIPMENT_FILE, MATCHES_FILE
        };
    }

    private static void replace(Path source, Path target) throws IOException {
        try {
            Files.move(source, target, StandardCopyOption.REPLACE_EXISTING,
                    StandardCopyOption.ATOMIC_MOVE);
        } catch (AtomicMoveNotSupportedException exception) {
            Files.move(source, target, StandardCopyOption.REPLACE_EXISTING);
        }
    }

    private static void deleteRecursively(Path path) throws IOException {
        if (path == null || !Files.exists(path)) {
            return;
        }
        try (Stream<Path> paths = Files.walk(path)) {
            Path[] ordered = paths.sorted(java.util.Comparator.reverseOrder())
                    .toArray(Path[]::new);
            for (Path item : ordered) {
                Files.deleteIfExists(item);
            }
        }
    }

    private static StorageException rowError(
            String fileName, int rowNumber, RuntimeException cause) {
        return invalid(fileName + " row " + rowNumber
                + " is invalid: " + cause.getMessage(), cause);
    }

    private static StorageException invalid(String message) {
        return new StorageException(Reason.INVALID_DATA, message);
    }

    private static StorageException invalid(
            String message, Throwable cause) {
        return new StorageException(Reason.INVALID_DATA, message, cause);
    }

    @FunctionalInterface
    private interface IdChecker {
        boolean exists(String id);
    }

    public enum Reason {
        MISSING_DATA,
        INVALID_DATA,
        IO_ERROR
    }

    public static final class StorageException extends RuntimeException {
        private static final long serialVersionUID = 1L;

        private final Reason reason;

        public StorageException(Reason reason, String message) {
            super(message);
            this.reason = reason;
        }

        public StorageException(Reason reason, String message, Throwable cause) {
            super(message, cause);
            this.reason = reason;
        }

        public Reason getReason() {
            return reason;
        }
    }
}
