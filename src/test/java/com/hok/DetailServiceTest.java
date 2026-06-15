package com.hok;

import com.hok.model.MatchRecord;
import com.hok.model.Player;
import com.hok.model.Team;
import com.hok.service.DetailService;
import com.hok.service.GameDataManager;
import com.hok.util.DataInitializer;

public final class DetailServiceTest {
    private DetailServiceTest() {
    }

    public static void main(String[] args) {
        GameDataManager data = DataInitializer.createDefaultData();
        DetailService detailService = new DetailService(data);

        Team team = data.getTeamById("T001");
        check(Double.compare(detailService.averageLevel(team), 28.4) == 0,
                "team average level should be calculated from members");
        check("P001".equals(detailService.findTopPlayer(team).getPlayerId()),
                "top player should use the custom ranking score");

        MatchRecord match = data.getAllMatchRecords().get(0);
        Player player = data.getPlayerById("P001");
        check("T001".equals(detailService.teamIdForPlayerMatch(match, player)),
                "player match team should come from the player's team");
        player.setTeamId("T003");
        check("T001".equals(detailService.teamIdForPlayerMatch(match, player)),
                "historical match team should survive a later transfer");
        check("T002".equals(detailService.opponentTeamId(match, "T001")),
                "opponent should be the other participating team");
        check("WIN".equals(detailService.resultForTeam(match, "T001")),
                "winner team should see a win result");
        check("LOSS".equals(detailService.resultForTeam(match, "T002")),
                "non-winner team should see a loss result");

        System.out.println("DetailServiceTest passed");
    }

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }
}
