package com.hok;

import com.hok.model.Equipment;
import com.hok.model.EquipmentType;
import com.hok.model.Hero;
import com.hok.model.HeroType;
import com.hok.model.MatchRecord;
import com.hok.model.MatchResult;
import com.hok.model.Person;
import com.hok.model.Player;
import com.hok.model.PlayerHeroLoadout;
import com.hok.model.Role;
import com.hok.model.Team;
import com.hok.service.AccessControlService;
import com.hok.service.AuthenticationService;
import com.hok.service.DetailService;
import com.hok.service.DisplayService;
import com.hok.service.FileStorageService;
import com.hok.service.FileStorageService.Reason;
import com.hok.service.FileStorageService.StorageException;
import com.hok.service.GameDataManager;
import com.hok.service.RankingService;
import com.hok.service.RankingService.RankedPlayer;
import com.hok.service.SearchService;
import com.hok.util.DataInitializer;
import com.hok.util.InputHelper;
import com.hok.util.PasswordHasher;

import java.io.InputStream;
import java.io.PrintStream;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public final class Main {
    private final InputHelper input;
    private final PrintStream output;
    private final FileStorageService fileStorageService;
    private final GameDataManager dataManager;
    private final AccessControlService accessControlService;
    private final AuthenticationService authenticationService;
    private final SearchService searchService;
    private final RankingService rankingService;
    private final DetailService detailService;
    private final DisplayService displayService;

    private Main(InputStream inputStream, PrintStream output, Path dataDirectory) {
        this.input = new InputHelper(inputStream, output);
        this.output = output;
        fileStorageService = new FileStorageService(dataDirectory);
        dataManager = loadInitialData();
        accessControlService = new AccessControlService(dataManager);
        authenticationService = new AuthenticationService(dataManager);
        searchService = new SearchService(dataManager);
        rankingService = new RankingService(dataManager);
        detailService = new DetailService(dataManager);
        displayService = new DisplayService(dataManager);
    }

    public static void main(String[] args) {
        run(System.in, System.out, defaultDataDirectory());
    }

    public static void run(InputStream input, PrintStream output) {
        run(input, output, defaultDataDirectory());
    }

    public static void run(InputStream input, PrintStream output, Path dataDirectory) {
        new Main(input, output, dataDirectory).start();
    }

    private static Path defaultDataDirectory() {
        return Paths.get(System.getProperty("hok.data.dir", "data"));
    }

    private GameDataManager loadInitialData() {
        try {
            GameDataManager loaded = fileStorageService.load();
            output.println("Loaded saved data from "
                    + fileStorageService.getDataDirectory() + ".");
            return loaded;
        } catch (StorageException exception) {
            GameDataManager defaults = DataInitializer.createDefaultData();
            boolean storageReady = true;
            if (exception.getReason() == Reason.MISSING_DATA) {
                if (fileStorageService.hasAnyStoredData()) {
                    output.println("Saved data is incomplete: "
                            + exception.getMessage());
                    storageReady = backupStoredData();
                } else {
                    output.println(
                            "No complete saved data found. Using default data.");
                }
            } else if (exception.getReason() == Reason.INVALID_DATA) {
                output.println("Saved data is invalid: " + exception.getMessage());
                storageReady = backupStoredData();
            } else {
                output.println("Saved data could not be read: " + exception.getMessage());
                storageReady = backupStoredData();
            }
            if (storageReady) {
                saveDefaults(defaults);
            } else {
                output.println(
                        "Default data is running in memory; existing files were not overwritten.");
            }
            return defaults;
        }
    }

    private boolean backupStoredData() {
        try {
            Path backup = fileStorageService.backupExistingData();
            if (backup != null) {
                output.println("Existing stored data was backed up to "
                        + backup + ".");
            }
            return true;
        } catch (StorageException exception) {
            output.println("Warning: " + exception.getMessage() + ".");
            return false;
        }
    }

    private void saveDefaults(GameDataManager defaults) {
        try {
            fileStorageService.save(defaults);
            output.println("Default data was saved.");
        } catch (StorageException exception) {
            output.println("Warning: default data could not be saved: "
                    + exception.getMessage() + ".");
        }
    }

    private void start() {
        output.println("=== Honor of Kings Information System ===");
        while (true) {
            output.println();
            output.println("1. Login");
            output.println("0. Exit");
            Integer choice = input.readIntInRange("Select: ", 0, 1);
            if (choice == null || choice == 0) {
                output.println("Goodbye.");
                return;
            }

            Optional<Person> authenticatedUser = login();
            if (authenticatedUser.isPresent()) {
                showUserMenu(authenticatedUser.get());
            }
        }
    }

    private Optional<Person> login() {
        String username = input.readRequiredText("Username: ");
        if (username == null) {
            return Optional.empty();
        }
        String password = input.readRequiredText("Password: ");
        if (password == null) {
            return Optional.empty();
        }

        Optional<Person> user = authenticationService.authenticate(username, password);
        if (user.isPresent()) {
            output.printf("Welcome, %s.%n", user.get().getDisplayName());
        } else {
            output.println("Invalid username or password.");
        }
        return user;
    }

    private void showUserMenu(Person user) {
        if (user.getRole() == Role.ADMIN) {
            showAdminMenu(user);
        } else {
            showPlayerMenu((Player) user);
        }
    }

    private void showAdminMenu(Person admin) {
        while (true) {
            output.println();
            output.println("=== Administrator Menu ===");
            printCommonOptions();
            output.println("7. Manage players");
            output.println("8. Manage teams");
            output.println("9. Manage heroes");
            output.println("10. Manage equipment");
            output.println("11. Manage match records");
            output.println("0. Logout");
            Integer choice = input.readIntInRange("Select: ", 0, 11);
            if (choice == null || choice == 0) {
                output.println("Logged out.");
                return;
            }
            if (choice <= 6) {
                handleCommonChoice(choice);
            } else if (choice == 7) {
                showPlayerManagementMenu(admin);
            } else if (choice == 8) {
                showTeamManagementMenu(admin);
            } else if (choice == 9) {
                showHeroManagementMenu(admin);
            } else if (choice == 10) {
                showEquipmentManagementMenu(admin);
            } else {
                showMatchManagementMenu(admin);
            }
        }
    }

    private void showPlayerMenu(Player currentPlayer) {
        while (true) {
            output.println();
            output.println("=== Player Menu ===");
            printCommonOptions();
            output.println("7. View my profile");
            output.println("8. Change display name");
            output.println("9. Change password");
            output.println("0. Logout");
            Integer choice = input.readIntInRange("Select: ", 0, 9);
            if (choice == null || choice == 0) {
                output.println("Logged out.");
                return;
            }
            if (choice == 7) {
                printPlayer(currentPlayer);
                input.pause();
            } else if (choice == 8) {
                changeDisplayName(currentPlayer);
            } else if (choice == 9) {
                changePassword(currentPlayer);
            } else {
                handleCommonChoice(choice);
            }
        }
    }

    private void printCommonOptions() {
        output.println("1. Search players");
        output.println("2. Search teams");
        output.println("3. Search heroes");
        output.println("4. Player leaderboard");
        output.println("5. Equipment lookup and usage ranking");
        output.println("6. Match history");
    }

    private void handleCommonChoice(int choice) {
        switch (choice) {
            case 1:
                searchPlayers();
                break;
            case 2:
                searchTeams();
                break;
            case 3:
                searchHeroes();
                break;
            case 4:
                showLeaderboardMenu();
                break;
            case 5:
                searchEquipment();
                break;
            case 6:
                showMatchHistoryMenu();
                break;
            default:
                throw new IllegalArgumentException("unsupported menu choice: " + choice);
        }
    }

    private void showPlayerManagementMenu(Person admin) {
        while (true) {
            printManagementMenu("Player Management");
            Integer choice = input.readIntInRange("Select: ", 0, 3);
            if (choice == null || choice == 0) {
                return;
            }
            if (choice == 1) {
                runAction(() -> createPlayer(admin));
            } else if (choice == 2) {
                runAction(() -> updatePlayer(admin));
            } else {
                runAction(() -> deletePlayer(admin));
            }
        }
    }

    private void showTeamManagementMenu(Person admin) {
        while (true) {
            printManagementMenu("Team Management");
            Integer choice = input.readIntInRange("Select: ", 0, 3);
            if (choice == null || choice == 0) {
                return;
            }
            if (choice == 1) {
                runAction(() -> createTeam(admin));
            } else if (choice == 2) {
                runAction(() -> updateTeam(admin));
            } else {
                runAction(() -> deleteTeam(admin));
            }
        }
    }

    private void showHeroManagementMenu(Person admin) {
        while (true) {
            printManagementMenu("Hero Management");
            Integer choice = input.readIntInRange("Select: ", 0, 3);
            if (choice == null || choice == 0) {
                return;
            }
            if (choice == 1) {
                runAction(() -> createHero(admin));
            } else if (choice == 2) {
                runAction(() -> updateHero(admin));
            } else {
                runAction(() -> deleteHero(admin));
            }
        }
    }

    private void showEquipmentManagementMenu(Person admin) {
        while (true) {
            printManagementMenu("Equipment Management");
            Integer choice = input.readIntInRange("Select: ", 0, 3);
            if (choice == null || choice == 0) {
                return;
            }
            if (choice == 1) {
                runAction(() -> createEquipment(admin));
            } else if (choice == 2) {
                runAction(() -> updateEquipment(admin));
            } else {
                runAction(() -> deleteEquipment(admin));
            }
        }
    }

    private void printManagementMenu(String title) {
        output.println();
        output.println("=== " + title + " ===");
        output.println("1. Create");
        output.println("2. Update");
        output.println("3. Delete");
        output.println("0. Back");
    }

    private void createPlayer(Person admin) {
        String playerId = required("Player ID: ");
        String username = required("Username: ");
        String password = required("Password: ");
        String displayName = required("Display name: ");
        String teamId = optional("Team ID (blank for none): ");
        int level = requiredInt("Level: ", 0, Integer.MAX_VALUE);
        int totalMatches = requiredInt("Total matches: ", 0, Integer.MAX_VALUE);
        int wins = requiredInt("Wins: ", 0, Integer.MAX_VALUE);
        int losses = requiredInt("Losses: ", 0, Integer.MAX_VALUE);
        List<PlayerHeroLoadout> heroLoadouts = readHeroLoadouts();

        Player player = new Player(playerId, username, PasswordHasher.hash(password),
                displayName, playerId, teamId, level, totalMatches, wins, losses,
                calculateRate(wins, totalMatches), heroLoadouts);
        accessControlService.createPlayer(admin, player);
        output.println("Player created.");
    }

    private void updatePlayer(Person admin) {
        String playerId = required("Player ID to update: ");
        Player existing = requirePlayer(playerId);
        String displayName = required("New display name: ");
        String teamId = optional("New team ID (blank for none): ");
        int level = requiredInt("Level: ", 0, Integer.MAX_VALUE);
        int totalMatches = requiredInt("Total matches: ", 0, Integer.MAX_VALUE);
        int wins = requiredInt("Wins: ", 0, Integer.MAX_VALUE);
        int losses = requiredInt("Losses: ", 0, Integer.MAX_VALUE);
        List<PlayerHeroLoadout> heroLoadouts = readHeroLoadouts();

        Player replacement = new Player(existing.getId(), existing.getUsername(),
                existing.getPasswordHash(), displayName, playerId, teamId,
                level, totalMatches, wins, losses,
                calculateRate(wins, totalMatches), heroLoadouts);
        accessControlService.updatePlayer(admin, playerId, replacement);
        output.println("Player updated.");
    }

    private void deletePlayer(Person admin) {
        accessControlService.deletePlayer(admin, required("Player ID to delete: "));
        output.println("Player deleted.");
    }

    private void createTeam(Person admin) {
        String teamId = required("Team ID: ");
        String name = required("Team name: ");
        List<String> members = csv("Member player IDs (comma separated): ");
        int totalMatches = requiredInt("Total matches: ", 0, Integer.MAX_VALUE);
        int wins = requiredInt("Wins: ", 0, Integer.MAX_VALUE);
        int losses = requiredInt("Losses: ", 0, Integer.MAX_VALUE);
        Team team = new Team(teamId, name, members, totalMatches, wins, losses,
                calculateRate(wins, totalMatches));
        accessControlService.createTeam(admin, team);
        output.println("Team created.");
    }

    private void updateTeam(Person admin) {
        String teamId = required("Team ID to update: ");
        requireTeam(teamId);
        String name = required("New team name: ");
        List<String> members = csv("Member player IDs (comma separated): ");
        int totalMatches = requiredInt("Total matches: ", 0, Integer.MAX_VALUE);
        int wins = requiredInt("Wins: ", 0, Integer.MAX_VALUE);
        int losses = requiredInt("Losses: ", 0, Integer.MAX_VALUE);
        Team replacement = new Team(teamId, name, members,
                totalMatches, wins, losses, calculateRate(wins, totalMatches));
        accessControlService.updateTeam(admin, teamId, replacement);
        output.println("Team updated.");
    }

    private void deleteTeam(Person admin) {
        accessControlService.deleteTeam(admin, required("Team ID to delete: "));
        output.println("Team deleted.");
    }

    private void createHero(Person admin) {
        Hero hero = readHero(null);
        accessControlService.createHero(admin, hero);
        output.println("Hero created.");
    }

    private void updateHero(Person admin) {
        String heroId = required("Hero ID to update: ");
        requireHero(heroId);
        Hero hero = readHero(heroId);
        accessControlService.updateHero(admin, heroId, hero);
        output.println("Hero updated.");
    }

    private Hero readHero(String existingId) {
        String heroId = existingId == null ? required("Hero ID: ") : existingId;
        String name = required("Hero name: ");
        HeroType type = readEnum("Hero type", HeroType.values());
        int health = requiredInt("Health: ", 0, Integer.MAX_VALUE);
        int attack = requiredInt("Attack: ", 0, Integer.MAX_VALUE);
        int defense = requiredInt("Defense: ", 0, Integer.MAX_VALUE);
        int difficulty = requiredInt("Difficulty (1-5): ", 1, 5);
        List<String> equipmentIds =
                csv("Compatible equipment IDs (comma separated): ");
        return new Hero(heroId, name, type, health, attack, defense,
                difficulty, equipmentIds);
    }

    private void deleteHero(Person admin) {
        accessControlService.deleteHero(admin, required("Hero ID to delete: "));
        output.println("Hero deleted.");
    }

    private void createEquipment(Person admin) {
        Equipment equipment = readEquipment(null);
        accessControlService.createEquipment(admin, equipment);
        output.println("Equipment created.");
    }

    private void updateEquipment(Person admin) {
        String equipmentId = required("Equipment ID to update: ");
        requireEquipment(equipmentId);
        Equipment equipment = readEquipment(equipmentId);
        accessControlService.updateEquipment(admin, equipmentId, equipment);
        output.println("Equipment updated.");
    }

    private Equipment readEquipment(String existingId) {
        String equipmentId =
                existingId == null ? required("Equipment ID: ") : existingId;
        String name = required("Equipment name: ");
        EquipmentType type = readEnum("Equipment type", EquipmentType.values());
        int attack = requiredInt("Attack bonus: ", 0, Integer.MAX_VALUE);
        int magic = requiredInt("Magic bonus: ", 0, Integer.MAX_VALUE);
        int defense = requiredInt("Defense bonus: ", 0, Integer.MAX_VALUE);
        int health = requiredInt("Health bonus: ", 0, Integer.MAX_VALUE);
        int movement = requiredInt("Movement bonus: ", 0, Integer.MAX_VALUE);
        return new Equipment(equipmentId, name, type, attack, magic,
                defense, health, movement, 0);
    }

    private void showMatchManagementMenu(Person admin) {
        while (true) {
            printManagementMenu("Match Record Management");
            Integer choice = input.readIntInRange("Select: ", 0, 3);
            if (choice == null || choice == 0) {
                return;
            }
            if (choice == 1) {
                runAction(() -> createMatchRecord(admin));
            } else if (choice == 2) {
                runAction(() -> updateMatchRecord(admin));
            } else {
                runAction(() -> deleteMatchRecord(admin));
            }
        }
    }

    private List<PlayerHeroLoadout> readHeroLoadouts() {
        List<String> heroIds = csv("Owned hero IDs (comma separated): ");
        List<PlayerHeroLoadout> loadouts = new ArrayList<>();
        for (String heroId : heroIds) {
            Hero hero = requireHero(heroId);
            List<String> equipmentIds = csv(
                    "Equipment IDs for " + hero.getName()
                            + " (comma separated): ");
            List<Equipment> items = new ArrayList<>();
            for (String equipmentId : equipmentIds) {
                items.add(requireEquipment(equipmentId));
            }
            loadouts.add(new PlayerHeroLoadout(hero, items));
        }
        return loadouts;
    }

    private void deleteEquipment(Person admin) {
        accessControlService.deleteEquipment(
                admin, required("Equipment ID to delete: "));
        output.println("Equipment deleted.");
    }

    private void createMatchRecord(Person admin) {
        MatchRecord matchRecord = readMatchRecord(null);
        accessControlService.createMatchRecord(admin, matchRecord);
        output.println("Match record created.");
    }

    private void updateMatchRecord(Person admin) {
        String matchId = required("Match ID to update: ");
        if (dataManager.getMatchRecordById(matchId) == null) {
            throw new IllegalArgumentException(
                    "match ID does not exist: " + matchId);
        }
        MatchRecord replacement = readMatchRecord(matchId);
        accessControlService.updateMatchRecord(admin, matchId, replacement);
        output.println("Match record updated.");
    }

    private void deleteMatchRecord(Person admin) {
        accessControlService.deleteMatchRecord(
                admin, required("Match ID to delete: "));
        output.println("Match record deleted.");
    }

    private MatchRecord readMatchRecord(String existingId) {
        String matchId =
                existingId == null ? required("Match ID: ") : existingId;
        LocalDate matchDate = requiredDate("Match date (yyyy-MM-dd): ");
        String teamAId = required("Team A ID: ");
        String teamBId = required("Team B ID: ");
        requireTeam(teamAId);
        requireTeam(teamBId);
        MatchResult result = readEnum("Match result", MatchResult.values());
        String winnerTeamId =
                optional("Winner team ID (blank for draw/cancelled): ");

        Map<String, String> picks = new LinkedHashMap<>();
        Map<String, String> playerTeams = new LinkedHashMap<>();
        readMatchTeamPlayers(teamAId, picks, playerTeams);
        readMatchTeamPlayers(teamBId, picks, playerTeams);
        return new MatchRecord(matchId, matchDate, teamAId, teamBId,
                winnerTeamId, result, picks, playerTeams);
    }

    private void readMatchTeamPlayers(
            String teamId, Map<String, String> picks,
            Map<String, String> playerTeams) {
        List<String> playerIds = csv(
                "Player IDs for " + teamId + " (comma separated): ");
        for (String playerId : playerIds) {
            Player player = requirePlayer(playerId);
            if (!teamId.equals(player.getTeamId())) {
                throw new IllegalArgumentException(
                        "player " + playerId + " is not in team " + teamId);
            }
            if (picks.containsKey(playerId)) {
                throw new IllegalArgumentException(
                        "duplicate match player: " + playerId);
            }
            String heroId = required("Hero ID for " + playerId + ": ");
            requireHero(heroId);
            picks.put(playerId, heroId);
            playerTeams.put(playerId, teamId);
        }
    }

    private void changeDisplayName(Player player) {
        runAction(() -> {
            String displayName = required("New display name: ");
            accessControlService.updatePlayerDisplayName(
                    player, player.getPlayerId(), displayName);
            output.println("Display name updated.");
        });
    }

    private void changePassword(Player player) {
        runAction(() -> {
            String currentPassword = required("Current password: ");
            String newPassword = required("New password: ");
            accessControlService.changeOwnPassword(
                    player, currentPassword, newPassword);
            output.println("Password updated.");
        });
    }

    private <E extends Enum<E>> E readEnum(String label, E[] values) {
        output.println(label + ":");
        for (int index = 0; index < values.length; index++) {
            output.printf("%d. %s%n", index + 1, values[index]);
        }
        int selection = requiredInt("Select: ", 1, values.length);
        return values[selection - 1];
    }

    private String required(String prompt) {
        String value = input.readRequiredText(prompt);
        if (value == null) {
            throw new InputEndedException();
        }
        return value;
    }

    private String optional(String prompt) {
        String value = input.readText(prompt);
        if (value == null) {
            throw new InputEndedException();
        }
        return value;
    }

    private int requiredInt(String prompt, int minimum, int maximum) {
        Integer value = input.readIntInRange(prompt, minimum, maximum);
        if (value == null) {
            throw new InputEndedException();
        }
        return value;
    }

    private LocalDate requiredDate(String prompt) {
        String value = required(prompt);
        try {
            return LocalDate.parse(value);
        } catch (DateTimeParseException exception) {
            throw new IllegalArgumentException(
                    "date must use yyyy-MM-dd format", exception);
        }
    }

    private List<String> csv(String prompt) {
        String value = optional(prompt);
        if (value.isEmpty()) {
            return Collections.emptyList();
        }
        List<String> values = new ArrayList<>();
        for (String part : value.split(",")) {
            values.add(part.trim());
        }
        return values;
    }

    private Player requirePlayer(String playerId) {
        Player player = dataManager.getPlayerById(playerId);
        if (player == null) {
            throw new IllegalArgumentException(
                    "player ID does not exist: " + playerId);
        }
        return player;
    }

    private Team requireTeam(String teamId) {
        Team team = dataManager.getTeamById(teamId);
        if (team == null) {
            throw new IllegalArgumentException("team ID does not exist: " + teamId);
        }
        return team;
    }

    private Hero requireHero(String heroId) {
        Hero hero = dataManager.getHeroById(heroId);
        if (hero == null) {
            throw new IllegalArgumentException("hero ID does not exist: " + heroId);
        }
        return hero;
    }

    private Equipment requireEquipment(String equipmentId) {
        Equipment equipment = dataManager.getEquipmentById(equipmentId);
        if (equipment == null) {
            throw new IllegalArgumentException(
                    "equipment ID does not exist: " + equipmentId);
        }
        return equipment;
    }

    private void runAction(Action action) {
        try {
            action.run();
            saveData();
        } catch (InputEndedException exception) {
            return;
        } catch (IllegalArgumentException | SecurityException exception) {
            output.println("Operation failed: " + exception.getMessage());
        }
        input.pause();
    }

    private void saveData() {
        try {
            fileStorageService.save(dataManager);
        } catch (StorageException exception) {
            output.println("Warning: changes are only in memory; saving failed: "
                    + exception.getMessage() + ".");
        }
    }

    private static double calculateRate(int wins, int totalMatches) {
        if (totalMatches == 0) {
            return 0.0;
        }
        return Math.round(wins * 1000.0 / totalMatches) / 10.0;
    }

    @FunctionalInterface
    private interface Action {
        void run();
    }

    private static final class InputEndedException extends RuntimeException {
        private static final long serialVersionUID = 1L;
    }

    private void searchPlayers() {
        String keyword = input.readRequiredText("Player ID or name: ");
        if (keyword == null) {
            return;
        }
        List<Player> players = searchService.searchPlayers(keyword);
        if (players.isEmpty()) {
            output.println("No players found.");
        } else {
            for (Player player : players) {
                printPlayer(player);
            }
        }
        input.pause();
    }

    private void searchTeams() {
        String keyword = input.readRequiredText("Team ID or name: ");
        if (keyword == null) {
            return;
        }
        List<Team> teams = searchService.searchTeams(keyword);
        if (teams.isEmpty()) {
            output.println("No teams found.");
        } else {
            for (Team team : teams) {
                printTeam(team);
            }
        }
        input.pause();
    }

    private void searchHeroes() {
        String keyword = input.readRequiredText("Hero ID or name: ");
        if (keyword == null) {
            return;
        }
        List<Hero> heroes = searchService.searchHeroes(keyword);
        if (heroes.isEmpty()) {
            output.println("No heroes found.");
        } else {
            for (Hero hero : heroes) {
                printHero(hero);
            }
        }
        input.pause();
    }

    private void searchEquipment() {
        String keyword = input.readText(
                "Equipment ID or name (blank for usage ranking): ");
        if (keyword == null) {
            return;
        }
        if (keyword.isEmpty()) {
            printEquipmentRanking();
        } else {
            List<Equipment> items = searchService.searchEquipment(keyword);
            if (items.isEmpty()) {
                output.println("No equipment found.");
            } else {
                for (Equipment item : items) {
                    printEquipment(item);
                }
            }
        }
        input.pause();
    }

    private void showLeaderboardMenu() {
        output.println();
        output.println("=== Player Leaderboard ===");
        output.println("1. Win rate");
        output.println("2. Level");
        output.println("3. Match count");
        output.println("4. Custom score");
        output.println("0. Back");
        Integer choice = input.readIntInRange("Select: ", 0, 4);
        if (choice == null || choice == 0) {
            return;
        }

        List<RankedPlayer> rankings;
        switch (choice) {
            case 1:
                rankings = rankingService.rankPlayersByWinRate();
                break;
            case 2:
                rankings = rankingService.rankPlayersByLevel();
                break;
            case 3:
                rankings = rankingService.rankPlayersByMatchCount();
                break;
            case 4:
                rankings = rankingService.rankPlayersByCustomScore();
                break;
            default:
                throw new IllegalArgumentException("unsupported ranking choice: " + choice);
        }
        printRankings(rankings);
        input.pause();
    }

    private void showMatchHistoryMenu() {
        output.println();
        output.println("=== Match History ===");
        output.println("1. Player history");
        output.println("2. Team history");
        output.println("0. Back");
        Integer choice = input.readIntInRange("Select: ", 0, 2);
        if (choice == null || choice == 0) {
            return;
        }

        if (choice == 1) {
            showPlayerMatchHistory();
        } else {
            showTeamMatchHistory();
        }
        input.pause();
    }

    private void showPlayerMatchHistory() {
        String playerId = input.readRequiredText("Player ID: ");
        if (playerId == null) {
            return;
        }
        Player player = dataManager.getPlayerById(playerId);
        if (player == null) {
            output.println("No player found.");
            return;
        }
        List<MatchRecord> matches =
                searchService.findMatchesForPlayer(player.getPlayerId());
        if (matches.isEmpty()) {
            output.println("No matches found.");
            return;
        }
        output.printf("Recent matches for %s (%s):%n",
                player.getDisplayName(), player.getPlayerId());
        for (MatchRecord match : matches) {
            printMatchForPlayer(match, player);
        }
    }

    private void showTeamMatchHistory() {
        String teamId = input.readRequiredText("Team ID: ");
        if (teamId == null) {
            return;
        }
        Team team = dataManager.getTeamById(teamId);
        if (team == null) {
            output.println("No team found.");
            return;
        }
        List<MatchRecord> matches = searchService.findMatchesForTeam(team.getTeamId());
        if (matches.isEmpty()) {
            output.println("No matches found.");
            return;
        }
        output.printf("Recent matches for %s (%s):%n",
                team.getName(), team.getTeamId());
        for (MatchRecord match : matches) {
            printMatchForTeam(match, team);
        }
    }

    private void printRankings(List<RankedPlayer> rankings) {
        output.println("Rank | Player | Score");
        for (RankedPlayer ranking : rankings) {
            output.printf("%d | %s (%s) | %.2f%n",
                    ranking.getRank(),
                    ranking.getPlayer().getDisplayName(),
                    ranking.getPlayer().getPlayerId(),
                    ranking.getScore());
        }
    }

    private void printEquipmentRanking() {
        output.println("Rank | Equipment | Type | Usage count");
        List<Equipment> ranked = searchService.rankEquipmentByUsage();
        int previousUsage = -1;
        int previousRank = 0;
        for (int index = 0; index < ranked.size(); index++) {
            Equipment item = ranked.get(index);
            int rank = index + 1;
            if (index > 0 && item.getUsageCount() == previousUsage) {
                rank = previousRank;
            }
            output.printf("%d | %s (%s) | %s | %d%n",
                    rank, item.getName(), item.getEquipmentId(),
                    item.getType(), item.getUsageCount());
            previousUsage = item.getUsageCount();
            previousRank = rank;
        }
    }

    private void printPlayer(Player player) {
        output.printf(
                "%s | %s | Team: %s | Level: %d | Matches: %d | Win rate: %.1f%%%n",
                player.getPlayerId(), player.getDisplayName(),
                displayService.displayTeam(player.getTeamId()),
                player.getLevel(), player.getTotalMatches(), player.getWinRate());
        output.println("Owned heroes and equipment:");
        if (player.getHeroLoadouts().isEmpty()) {
            output.println("  None");
        } else {
            for (PlayerHeroLoadout loadout : player.getHeroLoadouts()) {
                output.println("  " + displayService.describeHeroLoadouts(
                        Collections.singletonList(loadout)));
            }
        }
    }

    private void printTeam(Team team) {
        output.printf("%s | %s | Matches: %d | Win rate: %.1f%%%n",
                team.getTeamId(), team.getName(), team.getTotalMatches(),
                team.getWinRate());
        output.printf("Average level: %.1f | Top player: %s%n",
                detailService.averageLevel(team),
                displayService.displayPlayer(detailService.findTopPlayer(team)));
        output.println("Members: "
                + displayService.describePlayers(team.getMemberPlayerIds()));
    }

    private void printHero(Hero hero) {
        output.printf(
                "%s | %s | Type: %s | HP: %d | Attack: %d | Defense: %d | Difficulty: %d%n",
                hero.getHeroId(), hero.getName(), hero.getType(),
                hero.getHealth(), hero.getAttack(), hero.getDefense(),
                hero.getDifficulty());
        output.println("Compatible equipment: "
                + displayService.describeEquipment(
                        hero.getCompatibleEquipmentIds()));
        output.println("Owned by players: "
                + displayService.describeHeroOwners(hero.getHeroId()));
    }

    private void printEquipment(Equipment item) {
        output.printf(
                "%s | %s | Type: %s | Attack: %d | Magic: %d | Defense: %d | Health: %d | Movement: %d | Usage: %d%n",
                item.getEquipmentId(), item.getName(), item.getType(),
                item.getAttackBonus(), item.getMagicBonus(),
                item.getDefenseBonus(), item.getHealthBonus(),
                item.getMovementBonus(), item.getUsageCount());
    }

    private void printMatchForPlayer(MatchRecord match, Player player) {
        String teamId = detailService.teamIdForPlayerMatch(match, player);
        String opponent = isBlank(teamId)
                ? displayService.displayTeams(
                        match.getTeamAId(), match.getTeamBId())
                : displayService.displayTeam(
                        detailService.opponentTeamId(match, teamId));
        String result = isBlank(teamId) ? match.getResult().name()
                : detailService.resultForTeam(match, teamId);
        output.printf("%s | Opponent: %s | Result: %s | Hero: %s%n",
                match.getMatchDate(), opponent, result,
                displayService.displayHero(match.getPlayerHeroPickIds()
                        .get(player.getPlayerId())));
        output.println("Hero picks: " + displayService.describePicks(match));
    }

    private void printMatchForTeam(MatchRecord match, Team team) {
        output.printf("%s | Opponent: %s | Result: %s%n",
                match.getMatchDate(),
                displayService.displayTeam(
                        detailService.opponentTeamId(
                                match, team.getTeamId())),
                detailService.resultForTeam(match, team.getTeamId()));
        output.println("Hero picks: " + displayService.describePicks(match));
    }

    private static boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
