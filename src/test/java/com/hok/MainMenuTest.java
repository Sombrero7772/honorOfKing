package com.hok;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public final class MainMenuTest {
    private MainMenuTest() {
    }

    public static void main(String[] args) {
        testPlayerMenuFlow();
        testPlayerProfileUpdate();
        testRequirementDetailMenus();
        testAdminMenuFlow();
        testAdminDataManagement();
        testAdminMatchManagement();
        testFailedLogin();
        System.out.println("MainMenuTest passed");
    }

    private static void testPlayerMenuFlow() {
        String commands = String.join("\n",
                "1",
                "player01",
                "player123",
                "1",
                "SkyBlade",
                "",
                "4",
                "1",
                "5",
                "",
                "7",
                "",
                "0",
                "0") + "\n";

        String output = run(commands);
        check(output.contains("Welcome, SkyBlade."),
                "successful login should welcome the player");
        check(output.contains("=== Player Menu ==="),
                "player login should open the player menu");
        check(output.contains("P001 | SkyBlade"),
                "player search should display the matching player");
        check(output.contains("Rank | Player | Score"),
                "leaderboard selection should display rankings");
        check(output.contains("Top 5 players:"),
                "leaderboard should honor the requested top-player count");
        check(output.contains("Logged out."),
                "zero should log out");
        check(output.contains("Goodbye."),
                "zero on the main menu should exit");
    }

    private static void testFailedLogin() {
        String output = run("1\nadmin\nwrong\n0\n");
        check(output.contains("Invalid username or password."),
                "failed login should display an error");
        check(output.contains("Goodbye."),
                "the application should remain usable after failed login");
    }

    private static void testAdminMenuFlow() {
        String output = run("1\nadmin\nadmin123\n0\n0\n");
        check(output.contains("Welcome, System Admin."),
                "successful login should welcome the administrator");
        check(output.contains("=== Administrator Menu ==="),
                "admin login should open the administrator menu");
        check(output.contains("11. Manage match records"),
                "administrator menu should expose match record management");
        check(!output.contains("View my profile"),
                "the administrator menu should not show player-only options");
    }

    private static void testPlayerProfileUpdate() {
        String commands = String.join("\n",
                "1",
                "player01",
                "player123",
                "8",
                "Updated SkyBlade",
                "",
                "7",
                "",
                "0",
                "0") + "\n";

        String output = run(commands);
        check(output.contains("Display name updated."),
                "player should receive confirmation after updating their profile");
        check(output.contains("P001 | Updated SkyBlade"),
                "updated display name should appear in the profile");
    }

    private static void testAdminDataManagement() {
        String commands = String.join("\n",
                "1",
                "admin",
                "admin123",
                "10",
                "1",
                "E900",
                "Test Blade",
                "1",
                "10",
                "0",
                "0",
                "0",
                "0",
                "",
                "0",
                "0",
                "0") + "\n";

        String output = run(commands);
        check(output.contains("=== Equipment Management ==="),
                "administrator should see equipment management");
        check(output.contains("Equipment created."),
                "administrator should create equipment through the menu");
    }

    private static void testAdminMatchManagement() {
        String commands = String.join("\n",
                "1",
                "admin",
                "admin123",
                "11",
                "1",
                "M900",
                "2026-06-15",
                "T001",
                "T002",
                "1",
                "T001",
                "P001",
                "H001",
                "P006",
                "H001",
                "",
                "3",
                "M900",
                "",
                "0",
                "0",
                "0") + "\n";

        String output = run(commands);
        check(output.contains("=== Match Record Management ==="),
                "administrator should see match record management");
        check(output.contains("Match record created."),
                "administrator should create match records through the menu");
        check(output.contains("Match record deleted."),
                "administrator should delete match records through the menu");
    }

    private static void testRequirementDetailMenus() {
        String commands = String.join("\n",
                "1",
                "player01",
                "player123",
                "1",
                "SkyBlade",
                "",
                "2",
                "DragonFire",
                "",
                "3",
                "Arthur",
                "",
                "5",
                "",
                "",
                "6",
                "1",
                "P001",
                "3",
                "",
                "0",
                "0") + "\n";

        String output = run(commands);
        check(output.contains("Owned heroes and equipment:"),
                "player details should include hero loadouts");
        check(output.contains(
                        "Arthur (H001): Guardian Armor (E008)"),
                "player details should display equipment for each hero");
        check(output.contains("Average level:"),
                "team details should include average level");
        check(output.contains("Top player:"),
                "team details should include a top player");
        check(output.contains("Compatible equipment:"),
                "hero details should include compatible equipment");
        check(output.contains("Owned by players:"),
                "hero details should include owning players");
        check(output.contains("Rank | Equipment | Type | Usage count"),
                "equipment usage ranking should be available");
        check(output.contains("Recent 3 matches for SkyBlade (P001):"),
                "player match history should be available");
        check(output.contains("Hero picks:"),
                "match history should display hero picks");
        check(output.contains("Summary | Matches: 3"),
                "match history should summarize the selected recent matches");
        check(output.contains("Hero pick rates:"),
                "match history should display hero pick rates");
    }

    private static String run(String commands) {
        ByteArrayOutputStream outputBytes = new ByteArrayOutputStream();
        try {
            Path dataDirectory = Files.createTempDirectory("hok-menu-test")
                    .resolve("data");
            Main.run(
                    new ByteArrayInputStream(
                            commands.getBytes(StandardCharsets.UTF_8)),
                    new PrintStream(outputBytes),
                    dataDirectory);
        } catch (java.io.IOException exception) {
            throw new AssertionError("unable to create test directory", exception);
        }
        return new String(outputBytes.toByteArray(), StandardCharsets.UTF_8);
    }

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }
}
