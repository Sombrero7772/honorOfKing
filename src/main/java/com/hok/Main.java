package com.hok;

import com.hok.model.Equipment;
import com.hok.model.Hero;
import com.hok.model.MatchRecord;
import com.hok.model.Person;
import com.hok.model.Player;
import com.hok.model.PlayerHeroLoadout;
import com.hok.model.Role;
import com.hok.model.Team;
import com.hok.service.AccessControlService;
import com.hok.service.AuthenticationService;
import com.hok.service.DetailService;
import com.hok.service.DetailService.MatchHistorySummary;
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

import java.io.InputStream;
import java.io.PrintStream;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Collections;
import java.util.List;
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
    private final AdminDataInput adminDataInput;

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
        adminDataInput = new AdminDataInput(input, output, dataManager);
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
        accessControlService.createPlayer(admin, adminDataInput.readNewPlayer());
        output.println("Player created.");
    }

    private void updatePlayer(Person admin) {
        String playerId =
                adminDataInput.required("Player ID to update: ");
        Player replacement = adminDataInput.readUpdatedPlayer(playerId);
        accessControlService.updatePlayer(admin, playerId, replacement);
        output.println("Player updated.");
    }

    private void deletePlayer(Person admin) {
        accessControlService.deletePlayer(
                admin, adminDataInput.required("Player ID to delete: "));
        output.println("Player deleted.");
    }

    private void createTeam(Person admin) {
        accessControlService.createTeam(admin, adminDataInput.readTeam(null));
        output.println("Team created.");
    }

    private void updateTeam(Person admin) {
        String teamId = adminDataInput.required("Team ID to update: ");
        Team replacement = adminDataInput.readTeam(teamId);
        accessControlService.updateTeam(admin, teamId, replacement);
        output.println("Team updated.");
    }

    private void deleteTeam(Person admin) {
        accessControlService.deleteTeam(
                admin, adminDataInput.required("Team ID to delete: "));
        output.println("Team deleted.");
    }

    private void createHero(Person admin) {
        accessControlService.createHero(admin, adminDataInput.readHero(null));
        output.println("Hero created.");
    }

    private void updateHero(Person admin) {
        String heroId = adminDataInput.required("Hero ID to update: ");
        Hero hero = adminDataInput.readHero(heroId);
        accessControlService.updateHero(admin, heroId, hero);
        output.println("Hero updated.");
    }

    private void deleteHero(Person admin) {
        accessControlService.deleteHero(
                admin, adminDataInput.required("Hero ID to delete: "));
        output.println("Hero deleted.");
    }

    private void createEquipment(Person admin) {
        accessControlService.createEquipment(
                admin, adminDataInput.readEquipment(null));
        output.println("Equipment created.");
    }

    private void updateEquipment(Person admin) {
        String equipmentId =
                adminDataInput.required("Equipment ID to update: ");
        Equipment equipment = adminDataInput.readEquipment(equipmentId);
        accessControlService.updateEquipment(admin, equipmentId, equipment);
        output.println("Equipment updated.");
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

    private void deleteEquipment(Person admin) {
        accessControlService.deleteEquipment(
                admin, adminDataInput.required("Equipment ID to delete: "));
        output.println("Equipment deleted.");
    }

    private void createMatchRecord(Person admin) {
        MatchRecord matchRecord = adminDataInput.readMatchRecord(null);
        accessControlService.createMatchRecord(admin, matchRecord);
        output.println("Match record created.");
    }

    private void updateMatchRecord(Person admin) {
        String matchId =
                adminDataInput.required("Match ID to update: ");
        if (dataManager.getMatchRecordById(matchId) == null) {
            throw new IllegalArgumentException(
                    "match ID does not exist: " + matchId);
        }
        MatchRecord replacement = adminDataInput.readMatchRecord(matchId);
        accessControlService.updateMatchRecord(admin, matchId, replacement);
        output.println("Match record updated.");
    }

    private void deleteMatchRecord(Person admin) {
        accessControlService.deleteMatchRecord(
                admin, adminDataInput.required("Match ID to delete: "));
        output.println("Match record deleted.");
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

    private String required(String prompt) {
        String value = input.readRequiredText(prompt);
        if (value == null) {
            throw new InputEndedException();
        }
        return value;
    }

    private void runAction(Action action) {
        try {
            action.run();
            saveData();
        } catch (InputEndedException
                 | AdminDataInput.InputEndedException exception) {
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
        Integer limit = input.readIntInRange(
                "Number of top players: ", 1, Integer.MAX_VALUE);
        if (limit == null) {
            return;
        }

        List<RankedPlayer> rankings;
        switch (choice) {
            case 1:
                rankings = rankingService.rankPlayersByWinRate(limit);
                break;
            case 2:
                rankings = rankingService.rankPlayersByLevel(limit);
                break;
            case 3:
                rankings = rankingService.rankPlayersByMatchCount(limit);
                break;
            case 4:
                rankings = rankingService.rankPlayersByCustomScore(limit);
                break;
            default:
                throw new IllegalArgumentException("unsupported ranking choice: " + choice);
        }
        output.printf("Top %d player%s:%n", rankings.size(),
                rankings.size() == 1 ? "" : "s");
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
        List<MatchRecord> allMatches =
                searchService.findMatchesForPlayer(player.getPlayerId());
        if (allMatches.isEmpty()) {
            output.println("No matches found.");
            return;
        }
        Integer limit = input.readIntInRange(
                "Number of recent matches: ", 1, Integer.MAX_VALUE);
        if (limit == null) {
            return;
        }
        List<MatchRecord> matches = searchService.findMatchesForPlayer(
                player.getPlayerId(), limit);
        output.printf("Recent %d matches for %s (%s):%n",
                matches.size(), player.getDisplayName(), player.getPlayerId());
        for (MatchRecord match : matches) {
            printMatchForPlayer(match, player);
        }
        printMatchSummary(
                detailService.summarizePlayerMatches(player, matches));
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
        List<MatchRecord> allMatches =
                searchService.findMatchesForTeam(team.getTeamId());
        if (allMatches.isEmpty()) {
            output.println("No matches found.");
            return;
        }
        Integer limit = input.readIntInRange(
                "Number of recent matches: ", 1, Integer.MAX_VALUE);
        if (limit == null) {
            return;
        }
        List<MatchRecord> matches =
                searchService.findMatchesForTeam(team.getTeamId(), limit);
        output.printf("Recent %d matches for %s (%s):%n",
                matches.size(), team.getName(), team.getTeamId());
        for (MatchRecord match : matches) {
            printMatchForTeam(match, team);
        }
        printMatchSummary(
                detailService.summarizeTeamMatches(team.getTeamId(), matches));
    }

    private void printMatchSummary(MatchHistorySummary summary) {
        output.printf(
                "Summary | Matches: %d | Wins: %d | Losses: %d | Draws: %d | Cancelled: %d | Win rate: %.1f%%%n",
                summary.getTotalMatches(), summary.getWins(),
                summary.getLosses(), summary.getDraws(),
                summary.getCancelled(), summary.getWinRate());
        output.println("Hero pick rates: "
                + displayService.describeHeroPickRates(
                        summary.getHeroPickCounts(),
                        summary.getTotalHeroPicks()));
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
