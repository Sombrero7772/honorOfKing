package com.hok;

import com.hok.model.MatchRecord;
import com.hok.model.Player;
import com.hok.service.DisplayService;
import com.hok.service.GameDataManager;
import com.hok.util.DataInitializer;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

public final class DisplayServiceTest {
    private DisplayServiceTest() {
    }

    public static void main(String[] args) {
        GameDataManager data = DataInitializer.createDefaultData();
        DisplayService displayService = new DisplayService(data);
        Player player = data.getPlayerById("P001");

        check("DragonFire (T001)".equals(displayService.displayTeam("T001")),
                "team display should include name and ID");
        check("SkyBlade (P001)".equals(displayService.displayPlayer(player)),
                "player display should include name and ID");
        check("Arthur (H001)".equals(displayService.displayHero("H001")),
                "hero display should include name and ID");
        check("Shadow Blade (E001)".equals(
                        displayService.displayEquipment("E001")),
                "equipment display should include name and ID");

        check("None".equals(displayService.displayTeam("")),
                "blank IDs should display as none");
        check("Unknown".equals(displayService.displayPlayer(null)),
                "missing players should display as unknown");
        check("H999".equals(displayService.displayHero("H999")),
                "unknown IDs should remain visible");
        check("None".equals(displayService.describeHeroes(
                        Collections.emptyList())),
                "empty detail lists should display as none");

        check(displayService.describeHeroes(player.getOwnedHeroIds())
                        .contains("Arthur (H001)"),
                "owned hero descriptions should resolve hero names");
        String loadouts =
                displayService.describeHeroLoadouts(player.getHeroLoadouts());
        check(loadouts.contains(
                        "Arthur (H001): Guardian Armor (E008)"),
                "player loadouts should display equipment for each hero");
        check("MoonTank (P006), SkyBlade (P001)".equals(
                        displayService.describeHeroOwners("H001")),
                "hero owners should be sorted by display name");

        MatchRecord match = data.getAllMatchRecords().get(0);
        String picks = displayService.describePicks(match);
        check(picks.indexOf("SkyBlade (P001)") < picks.indexOf("RiverMage (P002)"),
                "match picks should be sorted by player ID");
        check(picks.contains("SkyBlade (P001) -> Arthur (H001)"),
                "match picks should resolve player and hero names");

        Map<String, Integer> pickCounts = new LinkedHashMap<>();
        pickCounts.put("H001", 2);
        pickCounts.put("H002", 1);
        String pickRates =
                displayService.describeHeroPickRates(pickCounts, 3);
        check(pickRates.contains("Arthur (H001): 2 (66.7%)"),
                "hero pick rates should include counts and percentages");
        check(pickRates.contains("Angela (H002): 1 (33.3%)"),
                "hero pick rates should resolve hero labels");
        pickCounts.clear();
        pickCounts.put("H001", 1);
        pickCounts.put("H002", 1);
        pickCounts.put("H003", 1);
        pickRates = displayService.describeHeroPickRates(pickCounts, 3);
        check(pickRates.contains("33.4%"),
                "displayed pick rates should absorb rounding to total 100%");

        System.out.println("DisplayServiceTest passed");
    }

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }
}
