package com.hok.service;

import com.hok.model.Player;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.function.ToDoubleFunction;

public class RankingService {
    private static final double WIN_RATE_WEIGHT = 0.60;
    private static final double LEVEL_WEIGHT = 0.25;
    private static final double MATCH_WEIGHT = 0.15;

    private final GameDataManager dataManager;

    public RankingService(GameDataManager dataManager) {
        this.dataManager = Objects.requireNonNull(
                dataManager, "dataManager must not be null");
    }

    public List<RankedPlayer> rankPlayersByWinRate() {
        return rankPlayers(Player::getWinRate);
    }

    public List<RankedPlayer> rankPlayersByWinRate(int limit) {
        return limitRankings(rankPlayersByWinRate(), limit);
    }

    public List<RankedPlayer> rankPlayersByLevel() {
        return rankPlayers(player -> player.getLevel());
    }

    public List<RankedPlayer> rankPlayersByLevel(int limit) {
        return limitRankings(rankPlayersByLevel(), limit);
    }

    public List<RankedPlayer> rankPlayersByMatchCount() {
        return rankPlayers(player -> player.getTotalMatches());
    }

    public List<RankedPlayer> rankPlayersByMatchCount(int limit) {
        return limitRankings(rankPlayersByMatchCount(), limit);
    }

    public List<RankedPlayer> rankPlayersByCustomScore() {
        return rankPlayers(RankingService::calculateCustomScore);
    }

    public List<RankedPlayer> rankPlayersByCustomScore(int limit) {
        return limitRankings(rankPlayersByCustomScore(), limit);
    }

    /**
     * Custom score = win rate * 60% + level * 25% + match count * 15%.
     */
    public static double calculateCustomScore(Player player) {
        Objects.requireNonNull(player, "player must not be null");
        double score = player.getWinRate() * WIN_RATE_WEIGHT
                + player.getLevel() * LEVEL_WEIGHT
                + player.getTotalMatches() * MATCH_WEIGHT;
        return Math.round(score * 100.0) / 100.0;
    }

    private List<RankedPlayer> rankPlayers(ToDoubleFunction<Player> scoreFunction) {
        List<PlayerScore> scores = new ArrayList<>();
        for (Player player : dataManager.getAllPlayers()) {
            scores.add(new PlayerScore(player, scoreFunction.applyAsDouble(player)));
        }

        scores.sort(Comparator.comparingDouble(PlayerScore::getScore)
                .reversed()
                .thenComparing(score -> score.getPlayer().getPlayerId(),
                        Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER)));

        List<RankedPlayer> rankings = new ArrayList<>();
        double previousScore = 0.0;
        int previousRank = 0;
        for (int index = 0; index < scores.size(); index++) {
            PlayerScore current = scores.get(index);
            int rank = index + 1;
            if (index > 0 && Double.compare(current.getScore(), previousScore) == 0) {
                rank = previousRank;
            }
            rankings.add(new RankedPlayer(rank, current.getPlayer(), current.getScore()));
            previousScore = current.getScore();
            previousRank = rank;
        }
        return Collections.unmodifiableList(rankings);
    }

    private static List<RankedPlayer> limitRankings(
            List<RankedPlayer> rankings, int limit) {
        if (limit <= 0) {
            throw new IllegalArgumentException("limit must be positive");
        }
        int resultSize = Math.min(limit, rankings.size());
        return Collections.unmodifiableList(
                new ArrayList<>(rankings.subList(0, resultSize)));
    }

    private static final class PlayerScore {
        private final Player player;
        private final double score;

        private PlayerScore(Player player, double score) {
            this.player = player;
            this.score = score;
        }

        private Player getPlayer() {
            return player;
        }

        private double getScore() {
            return score;
        }
    }

    public static final class RankedPlayer {
        private final int rank;
        private final Player player;
        private final double score;

        private RankedPlayer(int rank, Player player, double score) {
            this.rank = rank;
            this.player = player;
            this.score = score;
        }

        public int getRank() {
            return rank;
        }

        public Player getPlayer() {
            return player;
        }

        public double getScore() {
            return score;
        }
    }
}
