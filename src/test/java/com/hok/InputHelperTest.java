package com.hok;

import com.hok.util.InputHelper;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

public final class InputHelperTest {
    private InputHelperTest() {
    }

    public static void main(String[] args) {
        ByteArrayOutputStream outputBytes = new ByteArrayOutputStream();
        InputHelper input = new InputHelper(
                bytes("text\n9\n2\n"),
                new PrintStream(outputBytes));

        Integer choice = input.readIntInRange("Select: ", 0, 4);
        check(choice != null && choice == 2,
                "input helper should retry until the number is valid");

        String output = new String(outputBytes.toByteArray(), StandardCharsets.UTF_8);
        check(output.contains("Enter a number from 0 to 4."),
                "invalid input should print a validation message");

        System.out.println("InputHelperTest passed");
    }

    private static ByteArrayInputStream bytes(String value) {
        return new ByteArrayInputStream(value.getBytes(StandardCharsets.UTF_8));
    }

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }
}
