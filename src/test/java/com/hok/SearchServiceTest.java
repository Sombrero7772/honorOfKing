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
        check(searchService.searchPlayers("missing").isEmpty(),
                "unknown search should return an empty list");
        check(searchService.searchTeams(" ").isEmpty(),
                "blank search should return an empty list");

        System.out.println("SearchServiceTest passed");
    }

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }
}
