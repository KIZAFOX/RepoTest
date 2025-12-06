package fr.leagueuhc.uhc.util;

import org.bukkit.ChatColor;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class StringUtil {

    private static final Pattern HEX_PATTERN = Pattern.compile("&#([A-Fa-f0-9]{6})");
    private static final DecimalFormat DECIMAL_FORMAT = new DecimalFormat("#,###.##",
            new DecimalFormatSymbols(Locale.FRANCE));

    private StringUtil() {
        throw new UnsupportedOperationException("Utility class");
    }

    public static String repeat(String str, int count) {
        if (str == null || count <= 0) {
            return "";
        }

        if (count == 1) {
            return str;
        }

        StringBuilder sb = new StringBuilder(str.length() * count);
        for (int i = 0; i < count; i++) {
            sb.append(str);
        }
        return sb.toString();
    }

    public static String color(String text) {
        if (text == null || text.isEmpty()) {
            return "";
        }
        return ChatColor.translateAlternateColorCodes('&', text);
    }

    public static String stripColor(String text) {
        if (text == null || text.isEmpty()) {
            return "";
        }
        return ChatColor.stripColor(text);
    }

    public static String center(String text, int width) {
        if (text == null || text.length() >= width) {
            return text;
        }

        int padding = (width - text.length()) / 2;
        return repeat(" ", padding) + text;
    }

    public static String truncate(String text, int maxLength) {
        if (text == null || text.length() <= maxLength) {
            return text;
        }
        return text.substring(0, maxLength - 3) + "...";
    }

    public static String formatNumber(long number) {
        return DECIMAL_FORMAT.format(number);
    }

    public static String formatNumber(double number) {
        return DECIMAL_FORMAT.format(number);
    }

    public static String formatTime(int totalSeconds) {
        int minutes = totalSeconds / 60;
        int seconds = totalSeconds % 60;
        return String.format("%02d:%02d", minutes, seconds);
    }

    public static String formatTimeLong(int totalSeconds) {
        int hours = totalSeconds / 3600;
        int minutes = (totalSeconds % 3600) / 60;
        int seconds = totalSeconds % 60;

        if (hours > 0) {
            return String.format("%d:%02d:%02d", hours, minutes, seconds);
        }
        return String.format("%d:%02d", minutes, seconds);
    }

    public static String pluralize(int count, String singular, String plural) {
        return count <= 1 ? singular : plural;
    }

    public static String capitalize(String text) {
        if (text == null || text.isEmpty()) {
            return text;
        }
        return text.substring(0, 1).toUpperCase() + text.substring(1).toLowerCase();
    }

    public static String progressBar(int current, int max, int length, char filled, char empty) {
        int filledLength = (int) ((double) current / max * length);
        return repeat(String.valueOf(filled), filledLength) +
                repeat(String.valueOf(empty), length - filledLength);
    }

    public static String coloredProgressBar(int current, int max, int length) {
        int percentage = (int) ((double) current / max * 100);
        int filledLength = (int) ((double) current / max * length);

        ChatColor color;
        if (percentage >= 75) {
            color = ChatColor.GREEN;
        } else if (percentage >= 50) {
            color = ChatColor.YELLOW;
        } else if (percentage >= 25) {
            color = ChatColor.GOLD;
        } else {
            color = ChatColor.RED;
        }

        return ChatColor.WHITE + "[" +
                color + repeat("█", filledLength) +
                ChatColor.DARK_GRAY + repeat("█", length - filledLength) +
                ChatColor.WHITE + "]";
    }

    public static boolean isEmpty(String text) {
        return text == null || text.trim().isEmpty();
    }

    public static boolean isNotEmpty(String text) {
        return !isEmpty(text);
    }

    public static String join(String[] array, String separator) {
        if (array == null || array.length == 0) {
            return "";
        }

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < array.length; i++) {
            if (i > 0) {
                sb.append(separator);
            }
            sb.append(array[i]);
        }
        return sb.toString();
    }

    public static String replace(String template, Object... replacements) {
        if (template == null || replacements.length % 2 != 0) {
            return template;
        }

        String result = template;
        for (int i = 0; i < replacements.length; i += 2) {
            String placeholder = "{" + replacements[i] + "}";
            String value = String.valueOf(replacements[i + 1]);
            result = result.replace(placeholder, value);
        }
        return result;
    }

    public static String separator(int length, char character) {
        return repeat(String.valueOf(character), length);
    }

    public static String separator(int length) {
        return ChatColor.STRIKETHROUGH + repeat("-", length);
    }
}