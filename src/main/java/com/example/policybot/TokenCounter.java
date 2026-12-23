package com.example.policybot;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class TokenCounter {
    private static final Pattern WORD = Pattern.compile("[\\p{L}\\p{N}]+|[^\\s]");

    private TokenCounter() { }

    public static int count(String text) {
        if (text == null || text.isBlank()) return 0;
        Matcher matcher = WORD.matcher(text);
        int pieces = 0;
        while (matcher.find()) pieces++;
        return (int) Math.ceil(pieces * 1.15);
    }
}
