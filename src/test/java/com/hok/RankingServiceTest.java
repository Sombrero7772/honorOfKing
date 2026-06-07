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
                Collections.emptyList(), Collections.emptyList());
    }

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }
}
