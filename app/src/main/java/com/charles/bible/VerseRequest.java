package com.charles.bible;

import java.nio.charset.StandardCharsets;

/** Builds the bible-api.com request URL for a user-typed reference. */
public final class VerseRequest {

    public static final String BASE_URL = "https://bible-api.com/";

    private VerseRequest() {
    }

    /** Returns null when the reference is blank. */
    public static String buildUrl(String reference) {
        if (reference == null) return null;
        String trimmed = reference.trim();
        if (trimmed.isEmpty()) return null;

        StringBuilder out = new StringBuilder(BASE_URL);
        boolean lastWasSpace = false;
        for (int i = 0; i < trimmed.length(); i++) {
            char c = trimmed.charAt(i);
            if (Character.isWhitespace(c)) {
                if (!lastWasSpace) out.append('+');
                lastWasSpace = true;
                continue;
            }
            lastWasSpace = false;
            if ((c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z') || (c >= '0' && c <= '9')
                    || c == ':' || c == ',' || c == '-' || c == '.') {
                out.append(c);
            } else {
                for (byte b : String.valueOf(c).getBytes(StandardCharsets.UTF_8)) {
                    out.append('%').append(String.format("%02X", b & 0xFF));
                }
            }
        }
        return out.toString();
    }
}
