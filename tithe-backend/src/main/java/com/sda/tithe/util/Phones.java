package com.sda.tithe.util;

public final class Phones {
    private Phones() {}

    /** Rwandan mobile: 07[2389]xxxxxxx, optionally prefixed with +250 / 250 / 0 */
    public static final String REGEX = "^(\\+?250|0)?7[2389]\\d{7}$";

    /** Normalises to the local format 07XXXXXXXX. */
    public static String normalize(String raw) {
        if (raw == null) return null;
        String p = raw.replaceAll("[\\s-]", "");
        if (p.startsWith("+250")) p = p.substring(4);
        else if (p.startsWith("250")) p = p.substring(3);
        else if (p.startsWith("0")) p = p.substring(1);
        return "0" + p;
    }

    public static boolean isValid(String raw) {
        return raw != null && raw.replaceAll("[\\s-]", "").matches(REGEX);
    }
}
