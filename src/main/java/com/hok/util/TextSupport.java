package com.hok.util;

import java.util.Locale;

public final class TextSupport {
    private TextSupport() {
    }

    public static boolean matchesAny(String keyword, String... candidates) {
        String normalizedKeyword = normalize(keyword);
        if (normalizedKeyword.isEmpty() || candidates == null) {
            return false;
        }

        for (String candidate : candidates) {
            if (normalize(candidate).contains(normalizedKeyword)) {
                return true;
            }
        }
        return false;
    }

    private static String normalize(String value) {
        return value == null ? "" : value.trim().toLowerCase(Locale.ROOT);
    }
}
