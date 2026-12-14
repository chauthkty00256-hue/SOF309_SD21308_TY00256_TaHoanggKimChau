package com.demo.selenium.utils;

import java.util.concurrent.atomic.AtomicInteger;

public final class DataGenerator {

    private static final AtomicInteger SEQ = new AtomicInteger(10);

    private DataGenerator() {
    }

    private static String sixDigits() {
        long tail = (System.currentTimeMillis() % 10000L) * 100L + (SEQ.getAndIncrement() % 100);
        return String.format("%06d", tail % 1_000_000L);
    }

    /**
     * Sinh username động khớp regex ^[a-zA-Z0-9_]{3,20}$.
     */
    public static String uniqueUsername(String prefix) {
        String cleanPrefix = (prefix == null || prefix.isBlank()) ? "u" : prefix.replaceAll("[^a-zA-Z0-9_]", "");
        if (cleanPrefix.length() > 10) {
            cleanPrefix = cleanPrefix.substring(0, 10);
        }
        return cleanPrefix + "_" + sixDigits();
    }

    public static String uniqueEmail(String username) {
        return username + "@test.com";
    }

    /**
     * Sinh mã suất chiếu động dạng MV-XXXXXX khớp regex ^[A-Z0-9-]{3,15}$.
     */
    public static String uniqueShowCode() {
        return "MV-" + sixDigits();
    }
}
