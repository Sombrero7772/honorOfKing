package com.hok;

import com.hok.model.Player;
import com.hok.service.GameDataManager;
import com.hok.service.RankingService;
import com.hok.service.RankingService.RankedPlayer;
import com.hok.util.DataInitializer;

import java.util.Collections;
import java.util.List;

public final class RankingServiceTest {
    private RankingServiceTest() {
    }

    public static void main(String[] args) {
        RankingService rankingService =
                new RankingService(DataInitializer.createDefaultData());

        check("P007".equals(rankingService.rankPlayersByWinRate()
                        .get(0).getPlayer().getPlayerId()),
                "P007 should lead the win-rate ranking");
        check("P007".equals(rankingService.rankPlayersByLevel()
                        .get(0).getPlayer().getPlayerId()),
                "P007 should lead the level ranking");
        check("P007".equals(rankingService.rankPlayersByMatchCount()
                        .get(0).getPlayer().getPlayerId()),
                "P007 should lead the match-count ranking");
        check("P007".equals(rankingService.rankPlayersByCustomScore()
                        .get(0).getPlayer().getPlayerId()),
                "P007 should lead the custom-score ranking");
        check(rankingService.rankPlayersByWinRate(5).size() == 5,
                "win-rate ranking should honor the requested limit");
        check(rankingService.rankPlayersByLevel(100).size() == 15,
                "an oversized ranking limit should return all players");
        expectIllegal(() -> rankingService.rankPlayersByMatchCount(0));

        GameDataManager tiedData = new GameDataManager();
        tiedData.addPlayer("P101", createPlayer("P101", 20, 10, 50.0));
        tiedData.addPlayer("P102", createPlayer("P102", 20, 10, 50.0));
        tiedData.addPlayer("P103", createPlayer("P103", 19, 10, 50.0));

        List<RankedPlayer> tiedRanking =
                new RankingService(tiedData).rankPlayersByLevel();
        check(tiedRanking.get(0).getRank() == 1,
                "first player should have rank 1");
        check(tiedRanking.get(1).getRank() == 1,
                "equal scores should share a rank");
        check(tiedRanking.get(2).getRank() == 3,
                "ranking should continue after the tied positions");
        List<RankedPlayer> limitedTiedRanking =
                new RankingService(tiedData).rankPlayersByLevel(2);
        check(limitedTiedRanking.size() == 2
                        && limitedTiedRanking.get(0).getRank() == 1
                        && limitedTiedRanking.get(1).getRank() == 1,
                "limiting rankings should preserve tied rank numbers");

        double customScore = RankingService.calculateCustomScore(
                createPlayer("P104", 20, 10, 50.0));
        check(Double.compare(customScore, 36.5) == 0,
                "custom score formula should use the documented weights");

        System.out.println("RankingServiceTest passed");
    }

    private static Player createPlayer(
            String playerId, int level, int matches, double winRate) {
        return new Player(playerId, playerId.toLowerCase(), "hash", playerId,
                playerId, "", level, matches, 0, 0, winRate,
                Collections.emptyList());
    }

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }

    private static void expectIllegal(Action action) {
        try {
            action.run();
            throw new AssertionError("expected IllegalArgumentException");
        } catch (IllegalArgumentException expected) {
            // Expected.
        }
    }

    @FunctionalInterface
    private interface Action {
        void run();
    }
}
