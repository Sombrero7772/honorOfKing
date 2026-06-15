package com.hok;

import com.hok.model.Equipment;
import com.hok.model.EquipmentType;
import com.hok.model.Hero;
import com.hok.model.HeroType;
import com.hok.model.MatchRecord;
import com.hok.model.MatchResult;
import com.hok.model.Player;
import com.hok.model.PlayerHeroLoadout;
import com.hok.model.Team;
import com.hok.service.GameDataManager;
import com.hok.util.InputHelper;
import com.hok.util.PasswordHasher;

import java.io.PrintStream;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

final class AdminDataInput {
    private final InputHelper input;
    private final PrintStream output;
    private final GameDataManager dataManager;

    AdminDataInput(
            InputHelper input, PrintStream output,
            GameDataManager dataManager) {
        this.input = Objects.requireNonNull(input, "input must not be null");
        this.output = Objects.requireNonNull(output, "output must not be null");
        this.dataManager = Objects.requireNonNull(
                dataManager, "dataManager must not be null");
    }

    Player readNewPlayer() {
        String playerId = required("Player ID: ");
        String username = required("Username: ");
        String password = required("Password: ");
        String displayName = required("Display name: ");
        String teamId = optional("Team ID (blank for none): ");
        int level = requiredInt("Level: ", 0, Integer.MAX_VALUE);
        int totalMatches =
                requiredInt("Total matches: ", 0, Integer.MAX_VALUE);
        int wins = requiredInt("Wins: ", 0, Integer.MAX_VALUE);
        int losses = requiredInt("Losses: ", 0, Integer.MAX_VALUE);
        return new Player(playerId, username, PasswordHasher.hash(password),
                displayName, playerId, teamId, level, totalMatches,
                wins, losses, calculateRate(wins, totalMatches),
                readHeroLoadouts());
    }

    Player readUpdatedPlayer(String playerId) {
        Player existing = requirePlayer(playerId);
        String displayName = required("New display name: ");
        String teamId = optional("New team ID (blank for none): ");
        int level = requiredInt("Level: ", 0, Integer.MAX_VALUE);
        int totalMatches =
                requiredInt("Total matches: ", 0, Integer.MAX_VALUE);
        int wins = requiredInt("Wins: ", 0, Integer.MAX_VALUE);
        int losses = requiredInt("Losses: ", 0, Integer.MAX_VALUE);
        return new Player(existing.getId(), existing.getUsername(),
                existing.getPasswordHash(), displayName, playerId, teamId,
                level, totalMatches, wins, losses,
                calculateRate(wins, totalMatches), readHeroLoadouts());
    }

    Team readTeam(String existingId) {
        String teamId =
                existingId == null ? required("Team ID: ") : existingId;
        String name = required(
                existingId == null ? "Team name: " : "New team name: ");
        List<String> members =
                csv("Member player IDs (comma separated): ");
        int totalMatches =
                requiredInt("Total matches: ", 0, Integer.MAX_VALUE);
        int wins = requiredInt("Wins: ", 0, Integer.MAX_VALUE);
        int losses = requiredInt("Losses: ", 0, Integer.MAX_VALUE);
        return new Team(teamId, name, members, totalMatches, wins, losses,
                calculateRate(wins, totalMatches));
    }

    Hero readHero(String existingId) {
        String heroId =
                existingId == null ? required("Hero ID: ") : existingId;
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

    Equipment readEquipment(String existingId) {
        String equipmentId = existingId == null
                ? required("Equipment ID: ") : existingId;
        String name = required("Equipment name: ");
        EquipmentType type =
                readEnum("Equipment type", EquipmentType.values());
        int attack = requiredInt("Attack bonus: ", 0, Integer.MAX_VALUE);
        int magic = requiredInt("Magic bonus: ", 0, Integer.MAX_VALUE);
        int defense = requiredInt("Defense bonus: ", 0, Integer.MAX_VALUE);
        int health = requiredInt("Health bonus: ", 0, Integer.MAX_VALUE);
        int movement =
                requiredInt("Movement bonus: ", 0, Integer.MAX_VALUE);
        return new Equipment(equipmentId, name, type, attack, magic,
                defense, health, movement, 0);
    }

    MatchRecord readMatchRecord(String existingId) {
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

    String required(String prompt) {
        String value = input.readRequiredText(prompt);
        if (value == null) {
            throw new InputEndedException();
        }
        return value;
    }

    private List<PlayerHeroLoadout> readHeroLoadouts() {
        List<String> heroIds =
                csv("Owned hero IDs (comma separated): ");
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

    private <E extends Enum<E>> E readEnum(String label, E[] values) {
        output.println(label + ":");
        for (int index = 0; index < values.length; index++) {
            output.printf("%d. %s%n", index + 1, values[index]);
        }
        int selection = requiredInt("Select: ", 1, values.length);
        return values[selection - 1];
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
            throw new IllegalArgumentException(
                    "team ID does not exist: " + teamId);
        }
        return team;
    }

    private Hero requireHero(String heroId) {
        Hero hero = dataManager.getHeroById(heroId);
        if (hero == null) {
            throw new IllegalArgumentException(
                    "hero ID does not exist: " + heroId);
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

    private static double calculateRate(int wins, int totalMatches) {
        if (totalMatches == 0) {
            return 0.0;
        }
        return Math.round((wins * 1000.0) / totalMatches) / 10.0;
    }

    static final class InputEndedException extends RuntimeException {
        private static final long serialVersionUID = 1L;
    }
}
