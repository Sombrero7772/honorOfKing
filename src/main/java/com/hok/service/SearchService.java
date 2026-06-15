package com.hok.service;

import com.hok.model.Equipment;
import com.hok.model.Hero;
import com.hok.model.MatchRecord;
import com.hok.model.Player;
import com.hok.model.Searchable;
import com.hok.model.Team;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

public class SearchService {
    private final GameDataManager dataManager;

    public SearchService(GameDataManager dataManager) {
        this.dataManager = Objects.requireNonNull(
                dataManager, "dataManager must not be null");
    }

    public List<Player> searchPlayers(String keyword) {
        return findMatches(dataManager.getAllPlayers(), keyword);
    }

    public List<Team> searchTeams(String keyword) {
        return findMatches(dataManager.getAllTeams(), keyword);
    }

    public List<Hero> searchHeroes(String keyword) {
        return findMatches(dataManager.getAllHeroes(), keyword);
    }

    public List<Equipment> searchEquipment(String keyword) {
        return findMatches(dataManager.getAllEquipment(), keyword);
    }

    public List<Equipment> rankEquipmentByUsage() {
        dataManager.refreshEquipmentUsageCounts();
        List<Equipment> ranked = new ArrayList<>(dataManager.getAllEquipment());
        ranked.sort(Comparator.comparingInt(Equipment::getUsageCount)
                .reversed()
                .thenComparing(Equipment::getEquipmentId,
                        Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER)));
        return Collections.unmodifiableList(ranked);
    }

    public List<MatchRecord> findMatchesForPlayer(String playerId) {
        if (isBlank(playerId)) {
            return Collections.emptyList();
        }
        String normalizedPlayerId = playerId.trim();
        List<MatchRecord> matches = new ArrayList<>();
        for (MatchRecord match : dataManager.getAllMatchRecords()) {
            if (match.getPlayerHeroPickIds().containsKey(normalizedPlayerId)) {
                matches.add(match);
            }
        }
        sortMatchesByDate(matches);
        return Collections.unmodifiableList(matches);
    }

    public List<MatchRecord> findMatchesForPlayer(String playerId, int limit) {
        return limitMatches(findMatchesForPlayer(playerId), limit);
    }

    public List<MatchRecord> findMatchesForTeam(String teamId) {
        if (isBlank(teamId)) {
            return Collections.emptyList();
        }
        String normalizedTeamId = teamId.trim();
        List<MatchRecord> matches = new ArrayList<>();
        for (MatchRecord match : dataManager.getAllMatchRecords()) {
            if (normalizedTeamId.equals(match.getTeamAId())
                    || normalizedTeamId.equals(match.getTeamBId())) {
                matches.add(match);
            }
        }
        sortMatchesByDate(matches);
        return Collections.unmodifiableList(matches);
    }

    public List<MatchRecord> findMatchesForTeam(String teamId, int limit) {
        return limitMatches(findMatchesForTeam(teamId), limit);
    }

    private static <T extends Searchable> List<T> findMatches(
            Collection<T> items, String keyword) {
        if (isBlank(keyword)) {
            return Collections.emptyList();
        }

        List<T> matches = new ArrayList<>();
        for (T item : items) {
            if (item.matches(keyword)) {
                matches.add(item);
            }
        }
        return Collections.unmodifiableList(matches);
    }

    private static void sortMatchesByDate(List<MatchRecord> matches) {
        matches.sort(Comparator.comparing(MatchRecord::getMatchDate,
                        Comparator.nullsLast(Comparator.naturalOrder()))
                .reversed()
                .thenComparing(MatchRecord::getMatchId,
                        Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER)));
    }

    private static List<MatchRecord> limitMatches(
            List<MatchRecord> matches, int limit) {
        if (limit <= 0) {
            throw new IllegalArgumentException("limit must be positive");
        }
        int resultSize = Math.min(limit, matches.size());
        return Collections.unmodifiableList(
                new ArrayList<>(matches.subList(0, resultSize)));
    }

    private static boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
