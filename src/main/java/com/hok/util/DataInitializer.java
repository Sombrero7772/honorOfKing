package com.hok.util;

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
import com.hok.service.GameDataManager;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class DataInitializer {
    private DataInitializer() {
    }

    public static GameDataManager createDefaultData() {
        GameDataManager dataManager = new GameDataManager();
        addAdmins(dataManager);
        addEquipment(dataManager);
        addHeroes(dataManager);
        addTeams(dataManager);
        addPlayers(dataManager);
        addMatchRecords(dataManager);
        validateDefaultData(dataManager);
        return dataManager;
    }

    private static void addAdmins(GameDataManager dataManager) {
        dataManager.addAdmin("A001",
                new Admin("A001", "admin", PasswordHasher.hash("admin123"), "System Admin", "SUPER"));
        dataManager.addAdmin("A002",
                new Admin("A002", "operator", PasswordHasher.hash("operator123"), "Data Operator", "NORMAL"));
    }

    private static void addEquipment(GameDataManager dataManager) {
        dataManager.addEquipment("E001", new Equipment("E001", "Shadow Blade", EquipmentType.ATTACK, 80, 0, 0, 0, 5, 11));
        dataManager.addEquipment("E002", new Equipment("E002", "Endless Edge", EquipmentType.ATTACK, 110, 0, 0, 0, 0, 9));
        dataManager.addEquipment("E003", new Equipment("E003", "Storm Bow", EquipmentType.ATTACK, 60, 0, 0, 0, 8, 8));
        dataManager.addEquipment("E004", new Equipment("E004", "Piercing Spear", EquipmentType.ATTACK, 90, 0, 0, 0, 0, 7));
        dataManager.addEquipment("E005", new Equipment("E005", "Arcane Staff", EquipmentType.MAGIC, 0, 100, 0, 0, 0, 10));
        dataManager.addEquipment("E006", new Equipment("E006", "Echo Wand", EquipmentType.MAGIC, 0, 80, 0, 0, 4, 6));
        dataManager.addEquipment("E007", new Equipment("E007", "Frost Tome", EquipmentType.MAGIC, 0, 70, 20, 300, 0, 5));
        dataManager.addEquipment("E008", new Equipment("E008", "Guardian Armor", EquipmentType.DEFENSE, 0, 0, 120, 800, 0, 9));
        dataManager.addEquipment("E009", new Equipment("E009", "Phoenix Shield", EquipmentType.DEFENSE, 0, 0, 90, 1000, 0, 8));
        dataManager.addEquipment("E010", new Equipment("E010", "Revival Plate", EquipmentType.DEFENSE, 0, 0, 100, 500, 0, 4));
        dataManager.addEquipment("E011", new Equipment("E011", "Swift Boots", EquipmentType.MOVEMENT, 0, 0, 0, 0, 60, 12));
        dataManager.addEquipment("E012", new Equipment("E012", "Resistance Boots", EquipmentType.MOVEMENT, 0, 0, 40, 0, 45, 10));
        dataManager.addEquipment("E013", new Equipment("E013", "Jungle Knife", EquipmentType.JUNGLE, 40, 0, 0, 0, 5, 6));
        dataManager.addEquipment("E014", new Equipment("E014", "Hunt Axe", EquipmentType.JUNGLE, 70, 0, 20, 0, 0, 5));
        dataManager.addEquipment("E015", new Equipment("E015", "Support Emblem", EquipmentType.SUPPORT, 0, 30, 30, 500, 5, 7));
        dataManager.addEquipment("E016", new Equipment("E016", "Healing Bell", EquipmentType.SUPPORT, 0, 60, 0, 600, 0, 6));
        dataManager.addEquipment("E017", new Equipment("E017", "Roaming Guard", EquipmentType.ROAMING, 0, 0, 60, 700, 20, 8));
        dataManager.addEquipment("E018", new Equipment("E018", "Vision Stone", EquipmentType.ROAMING, 0, 40, 20, 400, 15, 5));
        dataManager.addEquipment("E019", new Equipment("E019", "Blood Scythe", EquipmentType.ATTACK, 100, 0, 0, 250, 0, 6));
        dataManager.addEquipment("E020", new Equipment("E020", "Holy Grail", EquipmentType.MAGIC, 0, 90, 30, 350, 0, 7));
    }

    private static void addHeroes(GameDataManager dataManager) {
        dataManager.addHero("H001", new Hero("H001", "Arthur", HeroType.TANK, 3600, 170, 220, 2, list("E008", "E009", "E012")));
        dataManager.addHero("H002", new Hero("H002", "Angela", HeroType.MAGE, 2500, 120, 90, 3, list("E005", "E006", "E020")));
        dataManager.addHero("H003", new Hero("H003", "Hou Yi", HeroType.MARKSMAN, 2700, 210, 80, 2, list("E001", "E002", "E003")));
        dataManager.addHero("H004", new Hero("H004", "Li Bai", HeroType.ASSASSIN, 2600, 230, 85, 5, list("E001", "E004", "E013")));
        dataManager.addHero("H005", new Hero("H005", "Sun Bin", HeroType.SUPPORT, 2800, 110, 120, 3, list("E015", "E016", "E017")));
        dataManager.addHero("H006", new Hero("H006", "Lu Bu", HeroType.WARRIOR, 3400, 220, 180, 4, list("E002", "E008", "E019")));
        dataManager.addHero("H007", new Hero("H007", "Diao Chan", HeroType.MAGE, 2550, 160, 100, 5, list("E005", "E007", "E020")));
        dataManager.addHero("H008", new Hero("H008", "Zhao Yun", HeroType.WARRIOR, 3200, 210, 160, 3, list("E004", "E012", "E014")));
        dataManager.addHero("H009", new Hero("H009", "Marco Polo", HeroType.MARKSMAN, 2650, 205, 85, 4, list("E001", "E003", "E011")));
        dataManager.addHero("H010", new Hero("H010", "Zhang Fei", HeroType.TANK, 3900, 130, 250, 3, list("E008", "E009", "E017")));
        dataManager.addHero("H011", new Hero("H011", "Han Xin", HeroType.ASSASSIN, 2550, 240, 75, 5, list("E001", "E013", "E014")));
        dataManager.addHero("H012", new Hero("H012", "Cai Wenji", HeroType.SUPPORT, 2700, 90, 110, 2, list("E015", "E016", "E020")));
        dataManager.addHero("H013", new Hero("H013", "Mulan", HeroType.WARRIOR, 3100, 215, 150, 4, list("E004", "E010", "E019")));
        dataManager.addHero("H014", new Hero("H014", "Yao", HeroType.SUPPORT, 2600, 100, 100, 3, list("E015", "E017", "E018")));
        dataManager.addHero("H015", new Hero("H015", "Meng Qi", HeroType.ALL_ROUNDER, 3300, 180, 190, 4, list("E007", "E008", "E019")));
    }

    private static void addTeams(GameDataManager dataManager) {
        dataManager.addTeam("T001", new Team("T001", "DragonFire", list("P001", "P002", "P003", "P004", "P005"), 12, 8, 4, rate(8, 12)));
        dataManager.addTeam("T002", new Team("T002", "Moonlight", list("P006", "P007", "P008", "P009", "P014"), 12, 7, 5, rate(7, 12)));
        dataManager.addTeam("T003", new Team("T003", "StormPeak", list("P010", "P011", "P012", "P013", "P015"), 12, 6, 6, rate(6, 12)));
    }

    private static void addPlayers(GameDataManager dataManager) {
        dataManager.addPlayer("P001", player("P001", "player01", "SkyBlade", "T001", 31, 46, 31, 15,
                loadouts(loadout(dataManager, "H001", "E008", "E012"), loadout(dataManager, "H006", "E002", "E019"), loadout(dataManager, "H013", "E004", "E010"))));
        dataManager.addPlayer("P002", player("P002", "player02", "RiverMage", "T001", 28, 40, 25, 15,
                loadouts(loadout(dataManager, "H002", "E005", "E006"), loadout(dataManager, "H007", "E007", "E020"), loadout(dataManager, "H012", "E015", "E016"))));
        dataManager.addPlayer("P003", player("P003", "player03", "ArrowRain", "T001", 30, 44, 30, 14,
                loadouts(loadout(dataManager, "H003", "E001", "E002"), loadout(dataManager, "H009", "E003", "E011"), loadout(dataManager, "H014", "E017", "E018"))));
        dataManager.addPlayer("P004", player("P004", "player04", "SilentStep", "T001", 27, 38, 23, 15,
                loadouts(loadout(dataManager, "H004", "E001", "E004"), loadout(dataManager, "H011", "E013", "E014"), loadout(dataManager, "H008", "E012", "E014"))));
        dataManager.addPlayer("P005", player("P005", "player05", "BrightGuard", "T001", 26, 35, 22, 13,
                loadouts(loadout(dataManager, "H005", "E015", "E017"), loadout(dataManager, "H010", "E008", "E009"), loadout(dataManager, "H012", "E016", "E020"))));
        dataManager.addPlayer("P006", player("P006", "player06", "MoonTank", "T002", 29, 42, 26, 16,
                loadouts(loadout(dataManager, "H001", "E008", "E009"), loadout(dataManager, "H010", "E009", "E017"), loadout(dataManager, "H015", "E007", "E019"))));
        dataManager.addPlayer("P007", player("P007", "player07", "StarMage", "T002", 32, 48, 33, 15,
                loadouts(loadout(dataManager, "H002", "E005", "E006"), loadout(dataManager, "H007", "E007", "E020"), loadout(dataManager, "H015", "E008", "E019"))));
        dataManager.addPlayer("P008", player("P008", "player08", "QuickShot", "T002", 25, 34, 20, 14,
                loadouts(loadout(dataManager, "H003", "E001", "E002"), loadout(dataManager, "H009", "E003", "E011"), loadout(dataManager, "H004", "E004", "E013"))));
        dataManager.addPlayer("P009", player("P009", "player09", "BlueRoam", "T002", 24, 32, 18, 14,
                loadouts(loadout(dataManager, "H005", "E015", "E016"), loadout(dataManager, "H014", "E017", "E018"), loadout(dataManager, "H012", "E016", "E020"))));
        dataManager.addPlayer("P010", player("P010", "player10", "StormFighter", "T003", 30, 43, 27, 16,
                loadouts(loadout(dataManager, "H006", "E002", "E019"), loadout(dataManager, "H008", "E004", "E014"), loadout(dataManager, "H013", "E010", "E019"))));
        dataManager.addPlayer("P011", player("P011", "player11", "CloudAssassin", "T003", 28, 39, 22, 17,
                loadouts(loadout(dataManager, "H004", "E001", "E004"), loadout(dataManager, "H011", "E013", "E014"), loadout(dataManager, "H009", "E003", "E011"))));
        dataManager.addPlayer("P012", player("P012", "player12", "CalmSupport", "T003", 26, 36, 20, 16,
                loadouts(loadout(dataManager, "H005", "E015", "E017"), loadout(dataManager, "H012", "E016", "E020"), loadout(dataManager, "H014", "E017", "E018"))));
        dataManager.addPlayer("P013", player("P013", "player13", "PeakMarksman", "T003", 29, 41, 24, 17,
                loadouts(loadout(dataManager, "H003", "E001", "E002"), loadout(dataManager, "H009", "E003", "E011"), loadout(dataManager, "H002", "E005", "E020"))));
        dataManager.addPlayer("P014", player("P014", "player14", "SilverGuard", "T002", 23, 30, 17, 13,
                loadouts(loadout(dataManager, "H010", "E008", "E009"), loadout(dataManager, "H006", "E002", "E019"), loadout(dataManager, "H005", "E015", "E017"))));
        dataManager.addPlayer("P015", player("P015", "player15", "DawnMage", "T003", 25, 33, 19, 14,
                loadouts(loadout(dataManager, "H002", "E005", "E006"), loadout(dataManager, "H007", "E007", "E020"), loadout(dataManager, "H012", "E016", "E020"))));
    }

    private static void addMatchRecords(GameDataManager dataManager) {
        addMatch(dataManager, "M001", LocalDate.of(2026, 5, 1), "T001", "T002", "T001", MatchResult.WIN,
                picks("P001", "H001", "P002", "H002", "P003", "H003", "P006", "H010", "P007", "H007", "P008", "H009"));
        addMatch(dataManager, "M002", LocalDate.of(2026, 5, 3), "T002", "T003", "T002", MatchResult.WIN,
                picks("P006", "H015", "P007", "H002", "P009", "H014", "P010", "H006", "P011", "H011", "P013", "H003"));
        addMatch(dataManager, "M003", LocalDate.of(2026, 5, 5), "T001", "T003", "T003", MatchResult.WIN,
                picks("P001", "H006", "P004", "H004", "P005", "H005", "P010", "H013", "P011", "H011", "P012", "H012"));
        addMatch(dataManager, "M004", LocalDate.of(2026, 5, 8), "T001", "T002", "T001", MatchResult.WIN,
                picks("P002", "H007", "P003", "H009", "P005", "H010", "P006", "H001", "P008", "H003", "P009", "H005"));
        addMatch(dataManager, "M005", LocalDate.of(2026, 5, 10), "T002", "T003", "", MatchResult.DRAW,
                picks("P006", "H010", "P007", "H007", "P008", "H003", "P010", "H008", "P012", "H014", "P013", "H009"));
        addMatch(dataManager, "M006", LocalDate.of(2026, 5, 13), "T003", "T001", "T001", MatchResult.WIN,
                picks("P010", "H006", "P011", "H004", "P013", "H003", "P001", "H001", "P002", "H002", "P004", "H011"));
        addMatch(dataManager, "M007", LocalDate.of(2026, 5, 16), "T001", "T002", "T002", MatchResult.WIN,
                picks("P001", "H013", "P003", "H003", "P005", "H012", "P006", "H015", "P007", "H002", "P009", "H014"));
        addMatch(dataManager, "M008", LocalDate.of(2026, 5, 19), "T002", "T003", "T003", MatchResult.WIN,
                picks("P006", "H001", "P008", "H009", "P009", "H005", "P010", "H013", "P011", "H011", "P012", "H012"));
        addMatch(dataManager, "M009", LocalDate.of(2026, 5, 22), "T003", "T001", "T003", MatchResult.WIN,
                picks("P010", "H008", "P011", "H004", "P013", "H009", "P001", "H006", "P002", "H007", "P003", "H003"));
        addMatch(dataManager, "M010", LocalDate.of(2026, 5, 25), "T001", "T002", "T001", MatchResult.WIN,
                picks("P001", "H001", "P004", "H011", "P005", "H005", "P006", "H010", "P007", "H007", "P008", "H003"));
        dataManager.refreshEquipmentUsageCounts();
    }

    private static void addMatch(
            GameDataManager dataManager, String matchId, LocalDate date,
            String teamAId, String teamBId, String winnerTeamId,
            MatchResult result, Map<String, String> picks) {
        Map<String, String> playerTeams = new LinkedHashMap<>();
        for (String playerId : picks.keySet()) {
            playerTeams.put(playerId,
                    dataManager.getPlayerById(playerId).getTeamId());
        }
        dataManager.addMatchRecord(new MatchRecord(
                matchId, date, teamAId, teamBId, winnerTeamId, result,
                picks, playerTeams));
    }

    private static Player player(String playerId, String username, String displayName,
                                 String teamId, int level, int totalMatches, int wins,
                                 int losses, List<PlayerHeroLoadout> heroLoadouts) {
        return new Player(playerId, username, PasswordHasher.hash("player123"), displayName, playerId, teamId,
                level, totalMatches, wins, losses, rate(wins, totalMatches), heroLoadouts);
    }

    private static List<String> list(String... values) {
        return Arrays.asList(values);
    }

    private static List<PlayerHeroLoadout> loadouts(
            PlayerHeroLoadout... loadouts) {
        return Arrays.asList(loadouts);
    }

    private static PlayerHeroLoadout loadout(
            GameDataManager dataManager, String heroId, String... equipmentIds) {
        List<Equipment> items = new java.util.ArrayList<>();
        for (String equipmentId : equipmentIds) {
            items.add(dataManager.getEquipmentById(equipmentId));
        }
        return new PlayerHeroLoadout(dataManager.getHeroById(heroId), items);
    }

    private static Map<String, String> picks(String... values) {
        if (values.length % 2 != 0) {
            throw new IllegalArgumentException("player hero picks must be paired");
        }
        Map<String, String> picks = new LinkedHashMap<>();
        for (int i = 0; i < values.length; i += 2) {
            picks.put(values[i], values[i + 1]);
        }
        return picks;
    }

    private static double rate(int wins, int totalMatches) {
        if (totalMatches == 0) {
            return 0.0;
        }
        return Math.round((wins * 1000.0) / totalMatches) / 10.0;
    }

    private static void validateDefaultData(GameDataManager dataManager) {
        if (dataManager.getTeamCount() < 3
                || dataManager.getPlayerCount() < 10
                || dataManager.getHeroCount() < 15
                || dataManager.getEquipmentCount() < 20
                || dataManager.getMatchRecordCount() < 10) {
            throw new IllegalStateException("default data does not meet project minimums");
        }

        for (Team team : dataManager.getAllTeams()) {
            if (team.getMemberPlayerIds().size() < 5) {
                throw new IllegalStateException("team " + team.getTeamId()
                        + " must contain at least 5 players");
            }
            for (String playerId : team.getMemberPlayerIds()) {
                Player player = dataManager.getPlayerById(playerId);
                if (player == null || !team.getTeamId().equals(player.getTeamId())) {
                    throw new IllegalStateException("inconsistent team membership for player "
                            + playerId);
                }
            }
        }

        for (Player player : dataManager.getAllPlayers()) {
            Team team = dataManager.getTeamById(player.getTeamId());
            if (team == null || !team.getMemberPlayerIds().contains(player.getPlayerId())) {
                throw new IllegalStateException("player " + player.getPlayerId()
                        + " is not listed in team " + player.getTeamId());
            }
        }
    }
}
