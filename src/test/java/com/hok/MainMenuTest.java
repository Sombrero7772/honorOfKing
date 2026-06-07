package com.hok;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

public final class MainMenuTest {
    private MainMenuTest() {
    }

    public static void main(String[] args) {
        testPlayerMenuFlow();
        testAdminMenuFlow();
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

    private static String run(String commands) {
        ByteArrayOutputStream outputBytes = new ByteArrayOutputStream();
        Main.run(
                new ByteArrayInputStream(commands.getBytes(StandardCharsets.UTF_8)),
                new PrintStream(outputBytes));
        return new String(outputBytes.toByteArray(), StandardCharsets.UTF_8);
    }

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }
}
