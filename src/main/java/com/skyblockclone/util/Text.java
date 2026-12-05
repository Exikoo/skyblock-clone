package com.skyblockclone.util;

import org.bukkit.ChatColor;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Small chat formatting helpers: colour codes, progress bars, roman numerals.
 */
public final class Text {

    private static final Pattern HEX = Pattern.compile("&#[0-9a-fA-F]{6}");

    private Text() {
    }

    /**
     * Translates {@code &} colour codes (and {@code #RRGGBB} hex codes) to legacy section codes.
     */
    public static String color(String input) {
        if (input == null) {
            return "";
        }
        Matcher matcher = HEX.matcher(input);
        StringBuffer buffer = new StringBuffer();
        while (matcher.find()) {
            matcher.appendReplacement(buffer, net.md_5.bungee.api.ChatColor.of(matcher.group().substring(1)).toString());
        }
        matcher.appendTail(buffer);
        return ChatColor.translateAlternateColorCodes('&', buffer.toString());
    }

    /**
     * Builds a progress bar such as {@code [■■■■□□□□]} for the given fraction.
     */
    public static String bar(long value, long max, int length) {
        if (max <= 0 || length <= 0) {
            return "";
        }
        int filled = (int) Math.round(length * Math.min(1.0, Math.max(0.0, (double) value / max)));
        StringBuilder bar = new StringBuilder();
        for (int i = 0; i < length; i++) {
            bar.append(i < filled ? "&a■" : "&8■");
        }
        return color(bar.toString());
    }

    /**
     * Roman numeral for 1..200 (collection tiers and skill levels stay well inside this).
     */
    public static String roman(int number) {
        if (number <= 0) {
            return String.valueOf(number);
        }
        int[] values = {100, 90, 50, 40, 10, 9, 5, 4, 1};
        String[] symbols = {"C", "XC", "L", "XL", "X", "IX", "V", "IV", "I"};
        StringBuilder result = new StringBuilder();
        int remaining = number;
        for (int i = 0; i < values.length; i++) {
            while (remaining >= values[i]) {
                result.append(symbols[i]);
                remaining -= values[i];
            }
        }
        return result.toString();
    }

    /**
     * Turns {@code OAK_LOG} into {@code Oak Log}.
     */
    public static String titleCase(String raw) {
        StringBuilder out = new StringBuilder(raw.length());
        for (String part : raw.split("_")) {
            if (part.isEmpty()) {
                continue;
            }
            if (out.length() > 0) {
                out.append(' ');
            }
            out.append(Character.toUpperCase(part.charAt(0)));
            if (part.length() > 1) {
                out.append(part.substring(1).toLowerCase());
            }
        }
        return out.toString();
    }

    /**
     * Formats a number with thousands separators, e.g. {@code 12,345}.
     */
    public static String commas(long number) {
        return String.format("%,d", number);
    }
}
