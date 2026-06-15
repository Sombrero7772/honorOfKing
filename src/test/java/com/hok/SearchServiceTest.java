package com.hok;

import com.hok.service.SearchService;
import com.hok.util.DataInitializer;

public final class SearchServiceTest {
    private SearchServiceTest() {
    }

    public static void main(String[] args) {
        SearchService searchService =
                new SearchService(DataInitializer.createDefaultData());

        check(searchService.searchPlayers("sky").size() == 1,
                "player search should find a display name");
        check("P001".equals(searchService.searchPlayers("P001").get(0).getPlayerId()),
                "player search should find an ID");
        check("T001".equals(searchService.searchTeams("dragon").get(0).getTeamId()),
                "team search should find a name");
        check("H002".equals(searchService.searchHeroes("ANGELA").get(0).getHeroId()),
                "hero search should be case insensitive");
        check("E001".equals(searchService.searchEquipment("shadow").get(0)
                        .getEquipmentId()),
                "equipment search should find a name");
        check("E020".equals(searchService.rankEquipmentByUsage().get(0)
                        .getEquipmentId()),
                "equipment ranking should derive usage from player loadouts");
        check(searchService.rankEquipmentByUsage().get(0).getUsageCount() == 8,
                "derived equipment usage should match loadout references");
        check("M010".equals(searchService.findMatchesForPlayer("P001").get(0)
                        .getMatchId()),
                "player match history should be sorted by recent date");
        check("M010".equals(searchService.findMatchesForTeam("T001").get(0)
                        .getMatchId()),
                "team match history should be sorted by recent date");
        check(searchService.findMatchesForPlayer("P001", 2).size() == 2,
                "player match history should honor the requested limit");
        check(searchService.findMatchesForTeam("T001", 100).size()
                        == searchService.findMatchesForTeam("T001").size(),
                "an oversized team limit should return all available matches");
        expectIllegal(() -> searchService.findMatchesForPlayer("P001", 0));
        check(searchService.searchPlayers("missing").isEmpty(),
                "unknown search should return an empty list");
        check(searchService.searchTeams(" ").isEmpty(),
                "blank search should return an empty list");
        check(searchService.searchEquipment(" ").isEmpty(),
                "blank equipment search should return an empty list");

        System.out.println("SearchServiceTest passed");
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
