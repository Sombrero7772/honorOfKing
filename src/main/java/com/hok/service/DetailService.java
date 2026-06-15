package com.hok.service;

import com.hok.model.MatchRecord;
import com.hok.model.MatchResult;
import com.hok.model.Player;
import com.hok.model.Team;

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

    private static boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
