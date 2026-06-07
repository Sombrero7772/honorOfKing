package com.hok.util;

import java.io.InputStream;
import java.io.PrintStream;
import java.util.Objects;
import java.util.Scanner;

public final class InputHelper {
    private final Scanner scanner;
    private final PrintStream output;

    public InputHelper(InputStream input, PrintStream output) {
        scanner = new Scanner(Objects.requireNonNull(input, "input must not be null"));
        this.output = Objects.requireNonNull(output, "output must not be null");
    }

    public String readRequiredText(String prompt) {
        while (true) {
            String value = readText(prompt);
            if (value == null) {
                return null;
            }
            if (!value.isEmpty()) {
                return value;
            }
            output.println("Input must not be blank.");
        }
    }

    public String readText(String prompt) {
        String value = readLine(prompt);
        return value == null ? null : value.trim();
    }

    public Integer readIntInRange(String prompt, int minimum, int maximum) {
        if (minimum > maximum) {
            throw new IllegalArgumentException("minimum must not exceed maximum");
        }

        while (true) {
            String value = readLine(prompt);
            if (value == null) {
                return null;
            }
            try {
                int number = Integer.parseInt(value.trim());
                if (number >= minimum && number <= maximum) {
                    return number;
                }
            } catch (NumberFormatException ignored) {
                // The validation message below applies to non-numeric input too.
            }
            output.printf("Enter a number from %d to %d.%n", minimum, maximum);
        }
    }

    public void pause() {
        readLine("Press Enter to continue...");
    }

    private String readLine(String prompt) {
        output.print(prompt);
        if (!scanner.hasNextLine()) {
            output.println();
            return null;
        }
        return scanner.nextLine();
    }
}
