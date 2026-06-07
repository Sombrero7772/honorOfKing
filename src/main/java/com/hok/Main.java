package com.hok;

import com.hok.model.Hero;
import com.hok.model.Person;
import com.hok.model.Player;
import com.hok.model.Role;
import com.hok.model.Team;
import com.hok.service.AuthenticationService;
import com.hok.service.GameDataManager;
import com.hok.service.RankingService;
import com.hok.service.RankingService.RankedPlayer;
import com.hok.service.SearchService;
import com.hok.util.DataInitializer;
import com.hok.util.InputHelper;

import java.io.InputStream;
import java.io.PrintStream;
import java.util.List;
import java.util.Optional;

public final class Main {
    private final InputHelper input;
    private final PrintStream output;
    private final AuthenticationService authenticationService;
    private final SearchService searchService;
    private final RankingService rankingService;

    private Main(InputStream inputStream, PrintStream output) {
        GameDataManager dataManager = DataInitializer.createDefaultData();
        this.input = new InputHelper(inputStream, output);
        this.output = output;
        authenticationService = new AuthenticationService(dataManager);
        searchService = new SearchService(dataManager);
        rankingService = new RankingService(dataManager);
    }

    public static void main(String[] args) {
        run(System.in, System.out);
    }

    public static void run(InputStream input, PrintStream output) {
        new Main(input, output).start();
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
            showAdminMenu();
        } else {
            showPlayerMenu((Player) user);
        }
    }

    private void showAdminMenu() {
        while (true) {
            printCommonMenu("Administrator Menu", false);
            Integer choice = input.readIntInRange("Select: ", 0, 4);
            if (choice == null || choice == 0) {
                output.println("Logged out.");
                return;
            }
            handleCommonChoice(choice);
        }
    }

    private void showPlayerMenu(Player currentPlayer) {
        while (true) {
            printCommonMenu("Player Menu", true);
            Integer choice = input.readIntInRange("Select: ", 0, 5);
            if (choice == null || choice == 0) {
                output.println("Logged out.");
                return;
            }
            if (choice == 5) {
                printPlayer(currentPlayer);
                input.pause();
            } else {
                handleCommonChoice(choice);
            }
        }
    }

    private void printCommonMenu(String title, boolean includeProfile) {
        output.println();
        output.println("=== " + title + " ===");
        output.println("1. Search players");
        output.println("2. Search teams");
        output.println("3. Search heroes");
        output.println("4. Player leaderboard");
        if (includeProfile) {
            output.println("5. View my profile");
        }
        output.println("0. Logout");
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
            default:
                throw new IllegalArgumentException("unsupported menu choice: " + choice);
        }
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
                output.printf("%s | %s | Members: %d | Matches: %d | Win rate: %.1f%%%n",
                        team.getTeamId(), team.getName(),
                        team.getMemberPlayerIds().size(), team.getTotalMatches(),
                        team.getWinRate());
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
                output.printf(
                        "%s | %s | Type: %s | HP: %d | Attack: %d | Defense: %d | Difficulty: %d%n",
                        hero.getHeroId(), hero.getName(), hero.getType(),
                        hero.getHealth(), hero.getAttack(), hero.getDefense(),
                        hero.getDifficulty());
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

    private void printPlayer(Player player) {
        output.printf(
                "%s | %s | Team: %s | Level: %d | Matches: %d | Win rate: %.1f%%%n",
                player.getPlayerId(), player.getDisplayName(), player.getTeamId(),
                player.getLevel(), player.getTotalMatches(), player.getWinRate());
    }
}
