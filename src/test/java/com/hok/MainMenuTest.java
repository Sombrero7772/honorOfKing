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
        testAdminMenuFlow();
        testAdminDataManagement();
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
                "",
                "5",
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
        check(!output.contains("5. View my profile"),
                "the administrator menu should not show player-only options");
    }

    private static void testPlayerProfileUpdate() {
        String commands = String.join("\n",
                "1",
                "player01",
                "player123",
                "6",
                "Updated SkyBlade",
                "",
                "5",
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
                "8",
                "1",
                "E900",
                "Test Blade",
                "1",
                "10",
                "0",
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
