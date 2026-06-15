package com.hok.service;

import com.hok.model.MatchRecord;
import com.hok.model.MatchResult;
import com.hok.model.Player;
import com.hok.model.Team;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public final class DetailService {
    private final GameDataManager dataManager;

    public DetailService(GameDataManager dataManager) {
        this.dataManager = Objects.requireNonNull(
                dataManager, "dataManager must not be null");
    }

    public double averageLevel(Team team) {
        Objects.requireNonNull(team, "team must not be null");
        int totalLevel = 0;
        int memberCount = 0;
        for (String playerId : team.getMemberPlayerIds()) {
            Player player = dataManager.getPlayerById(playerId);
            if (player != null) {
                totalLevel += player.getLevel();
                memberCount++;
            }
        }
        if (memberCount == 0) {
            return 0.0;
        }
        return Math.round((totalLevel * 10.0) / memberCount) / 10.0;
    }

    public Player findTopPlayer(Team team) {
        Objects.requireNonNull(team, "team must not be null");
        Player topPlayer = null;
        double topScore = 0.0;
        for (String playerId : team.getMemberPlayerIds()) {
            Player player = dataManager.getPlayerById(playerId);
            if (player == null) {
                continue;
            }
            double score = RankingService.calculateCustomScore(player);
            if (topPlayer == null
                    || Double.compare(score, topScore) > 0
                    || (Double.compare(score, topScore) == 0
                    && player.getPlayerId().compareToIgnoreCase(
                            topPlayer.getPlayerId()) < 0)) {
                topPlayer = player;
                topScore = score;
            }
        }
        return topPlayer;
    }

    public String teamIdForPlayerMatch(MatchRecord match, Player player) {
        Objects.requireNonNull(match, "match must not be null");
        Objects.requireNonNull(player, "player must not be null");
        String historicalTeamId =
                match.getPlayerTeamIds().get(player.getPlayerId());
        if (!isBlank(historicalTeamId)) {
            return historicalTeamId;
        }
        if (!isBlank(player.getTeamId())
                && (player.getTeamId().equals(match.getTeamAId())
                || player.getTeamId().equals(match.getTeamBId()))) {
            return player.getTeamId();
        }
        return "";
    }

    public String opponentTeamId(MatchRecord match, String teamId) {
        Objects.requireNonNull(match, "match must not be null");
        if (Objects.equals(teamId, match.getTeamAId())) {
            return match.getTeamBId();
        }
        if (Objects.equals(teamId, match.getTeamBId())) {
            return match.getTeamAId();
        }
        return "";
    }

    public String resultForTeam(MatchRecord match, String teamId) {
        Objects.requireNonNull(match, "match must not be null");
        if (match.getResult() == MatchResult.DRAW
                || match.getResult() == MatchResult.CANCELLED) {
            return match.getResult().name();
        }
        if (Objects.equals(teamId, match.getWinnerTeamId())) {
            return "WIN";
        }
        if (Objects.equals(match.getTeamAId(), teamId)
                || Objects.equals(match.getTeamBId(), teamId)) {
            return "LOSS";
        }
        return match.getResult().name();
    }

    public MatchHistorySummary summarizePlayerMatches(
            Player player, List<MatchRecord> matches) {
        Objects.requireNonNull(player, "player must not be null");
        Objects.requireNonNull(matches, "matches must not be null");
        MatchHistorySummary summary = new MatchHistorySummary();
        for (MatchRecord match : matches) {
            String teamId = teamIdForPlayerMatch(match, player);
            summary.recordResult(resultForTeam(match, teamId));
            summary.recordHero(match.getPlayerHeroPickIds()
                    .get(player.getPlayerId()));
        }
        return summary;
    }

    public MatchHistorySummary summarizeTeamMatches(
            String teamId, List<MatchRecord> matches) {
        if (isBlank(teamId)) {
            throw new IllegalArgumentException("team ID must not be blank");
        }
        Objects.requireNonNull(matches, "matches must not be null");
        MatchHistorySummary summary = new MatchHistorySummary();
        for (MatchRecord match : matches) {
            summary.recordResult(resultForTeam(match, teamId));
            for (Map.Entry<String, String> pick
                    : match.getPlayerHeroPickIds().entrySet()) {
                if (teamId.equals(match.getPlayerTeamIds().get(pick.getKey()))) {
                    summary.recordHero(pick.getValue());
                }
            }
        }
        return summary;
    }

    private static boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    public static final class MatchHistorySummary {
        private int totalMatches;
        private int wins;
        private int losses;
        private int draws;
        private int cancelled;
        private int totalHeroPicks;
        private final Map<String, Integer> heroPickCounts =
                new LinkedHashMap<>();

        private void recordResult(String result) {
            totalMatches++;
            if ("WIN".equals(result)) {
                wins++;
            } else if ("LOSS".equals(result)) {
                losses++;
            } else if ("DRAW".equals(result)) {
                draws++;
            } else if ("CANCELLED".equals(result)) {
                cancelled++;
            }
        }

        private void recordHero(String heroId) {
            if (isBlank(heroId)) {
                return;
            }
            heroPickCounts.merge(heroId, 1, Integer::sum);
            totalHeroPicks++;
        }

        public int getTotalMatches() {
            return totalMatches;
        }

        public int getWins() {
            return wins;
        }

        public int getLosses() {
            return losses;
        }

        public int getDraws() {
            return draws;
        }

        public int getCancelled() {
            return cancelled;
        }

        public double getWinRate() {
            if (totalMatches == 0) {
                return 0.0;
            }
            return wins * 100.0 / totalMatches;
        }

        public int getTotalHeroPicks() {
            return totalHeroPicks;
        }

        public Map<String, Integer> getHeroPickCounts() {
            return Collections.unmodifiableMap(heroPickCounts);
        }
    }
}
