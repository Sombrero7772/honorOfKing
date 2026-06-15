package com.hok.service;

import com.hok.model.Equipment;
import com.hok.model.Hero;
import com.hok.model.MatchRecord;
import com.hok.model.Player;
import com.hok.model.PlayerHeroLoadout;
import com.hok.model.Team;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public final class DisplayService {
    private final GameDataManager dataManager;

    public DisplayService(GameDataManager dataManager) {
        this.dataManager = Objects.requireNonNull(
                dataManager, "dataManager must not be null");
    }

    public String describeHeroes(List<String> heroIds) {
        List<String> descriptions = new ArrayList<>();
        for (String heroId : heroIds) {
            descriptions.add(displayHero(heroId));
        }
        return joinOrNone(descriptions);
    }

    public String describeEquipment(List<String> equipmentIds) {
        List<String> descriptions = new ArrayList<>();
        for (String equipmentId : equipmentIds) {
            descriptions.add(displayEquipment(equipmentId));
        }
        return joinOrNone(descriptions);
    }

    public String describeHeroLoadouts(List<PlayerHeroLoadout> loadouts) {
        List<String> descriptions = new ArrayList<>();
        for (PlayerHeroLoadout loadout : loadouts) {
            List<String> equipmentDescriptions = new ArrayList<>();
            for (Equipment item : loadout.getEquipment()) {
                equipmentDescriptions.add(displayEquipment(item));
            }
            Hero hero = loadout.getHero();
            descriptions.add(hero.getName() + " (" + hero.getHeroId() + "): "
                    + joinOrNone(equipmentDescriptions));
        }
        return joinOrNone(descriptions);
    }

    public String describePlayers(List<String> playerIds) {
        List<String> descriptions = new ArrayList<>();
        for (String playerId : playerIds) {
            descriptions.add(displayPlayer(dataManager.getPlayerById(playerId)));
        }
        return joinOrNone(descriptions);
    }

    public String describeHeroOwners(String heroId) {
        List<String> owners = new ArrayList<>();
        for (Player player : dataManager.getAllPlayers()) {
            if (player.getOwnedHeroIds().contains(heroId)) {
                owners.add(displayPlayer(player));
            }
        }
        owners.sort(String.CASE_INSENSITIVE_ORDER);
        return joinOrNone(owners);
    }

    public String describePicks(MatchRecord match) {
        Objects.requireNonNull(match, "match must not be null");
        List<Map.Entry<String, String>> picks =
                new ArrayList<>(match.getPlayerHeroPickIds().entrySet());
        picks.sort(Comparator.comparing(
                (Map.Entry<String, String> entry) -> entry.getKey(),
                String.CASE_INSENSITIVE_ORDER));
        List<String> descriptions = new ArrayList<>();
        for (Map.Entry<String, String> pick : picks) {
            descriptions.add(displayPlayer(dataManager.getPlayerById(pick.getKey()))
                    + " -> " + displayHero(pick.getValue()));
        }
        return joinOrNone(descriptions);
    }

    public String describeHeroPickRates(
            Map<String, Integer> heroPickCounts, int totalPicks) {
        Objects.requireNonNull(
                heroPickCounts, "hero pick counts must not be null");
        if (heroPickCounts.isEmpty() || totalPicks <= 0) {
            return "None";
        }
        List<Map.Entry<String, Integer>> picks =
                new ArrayList<>(heroPickCounts.entrySet());
        picks.sort(Comparator
                .comparingInt((Map.Entry<String, Integer> entry) ->
                        entry.getValue())
                .reversed()
                .thenComparing(Map.Entry::getKey,
                        String.CASE_INSENSITIVE_ORDER));
        int[] rateTenths = new int[picks.size()];
        double[] remainders = new double[picks.size()];
        int allocatedTenths = 0;
        List<Integer> allocationOrder = new ArrayList<>();
        for (int index = 0; index < picks.size(); index++) {
            double exactTenths =
                    picks.get(index).getValue() * 1000.0 / totalPicks;
            rateTenths[index] = (int) Math.floor(exactTenths);
            remainders[index] = exactTenths - rateTenths[index];
            allocatedTenths += rateTenths[index];
            allocationOrder.add(index);
        }
        allocationOrder.sort(Comparator
                .comparingDouble((Integer index) -> remainders[index])
                .reversed()
                .thenComparing(index -> picks.get(index).getKey(),
                        String.CASE_INSENSITIVE_ORDER));
        int remainingTenths = 1000 - allocatedTenths;
        for (int index = 0; index < remainingTenths; index++) {
            rateTenths[allocationOrder.get(index)]++;
        }

        List<String> descriptions = new ArrayList<>();
        for (int index = 0; index < picks.size(); index++) {
            Map.Entry<String, Integer> pick = picks.get(index);
            descriptions.add(String.format("%s: %d (%.1f%%)",
                    displayHero(pick.getKey()), pick.getValue(),
                    rateTenths[index] / 10.0));
        }
        return String.join(", ", descriptions);
    }

    public String displayTeam(String teamId) {
        if (isBlank(teamId)) {
            return "None";
        }
        Team team = dataManager.getTeamById(teamId);
        if (team == null) {
            return teamId;
        }
        return team.getName() + " (" + team.getTeamId() + ")";
    }

    public String displayTeams(String firstTeamId, String secondTeamId) {
        return displayTeam(firstTeamId) + " vs " + displayTeam(secondTeamId);
    }

    public String displayPlayer(Player player) {
        if (player == null) {
            return "Unknown";
        }
        return player.getDisplayName() + " (" + player.getPlayerId() + ")";
    }

    public String displayHero(String heroId) {
        if (isBlank(heroId)) {
            return "None";
        }
        Hero hero = dataManager.getHeroById(heroId);
        if (hero == null) {
            return heroId;
        }
        return hero.getName() + " (" + hero.getHeroId() + ")";
    }

    public String displayEquipment(String equipmentId) {
        if (isBlank(equipmentId)) {
            return "None";
        }
        Equipment item = dataManager.getEquipmentById(equipmentId);
        if (item == null) {
            return equipmentId;
        }
        return item.getName() + " (" + item.getEquipmentId() + ")";
    }

    private static String displayEquipment(Equipment item) {
        return item.getName() + " (" + item.getEquipmentId() + ")";
    }

    private static String joinOrNone(List<String> values) {
        if (values.isEmpty()) {
            return "None";
        }
        return String.join(", ", values);
    }

    private static boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
