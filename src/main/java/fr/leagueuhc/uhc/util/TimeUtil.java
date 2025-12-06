package fr.leagueuhc.uhc.util;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.concurrent.TimeUnit;

public final class TimeUtil {

    private static final SimpleDateFormat DATE_FORMAT = new SimpleDateFormat("dd/MM/yyyy");
    private static final SimpleDateFormat TIME_FORMAT = new SimpleDateFormat("HH:mm:ss");
    private static final SimpleDateFormat DATETIME_FORMAT = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss");

    private TimeUtil() {
        throw new UnsupportedOperationException("Utility class");
    }

    public static int toSeconds(long milliseconds) {
        return (int) (milliseconds / 1000);
    }

    public static int toMinutes(long milliseconds) {
        return (int) (milliseconds / 60000);
    }

    public static int toHours(long milliseconds) {
        return (int) (milliseconds / 3600000);
    }

    public static long secondsToTicks(int seconds) {
        return seconds * 20L;
    }

    public static long minutesToTicks(int minutes) {
        return minutes * 1200L;
    }

    public static int ticksToSeconds(long ticks) {
        return (int) (ticks / 20);
    }

    public static String formatDuration(int totalSeconds) {
        int minutes = totalSeconds / 60;
        int seconds = totalSeconds % 60;
        return String.format("%02d:%02d", minutes, seconds);
    }

    public static String formatDurationLong(int totalSeconds) {
        int hours = totalSeconds / 3600;
        int minutes = (totalSeconds % 3600) / 60;
        int seconds = totalSeconds % 60;

        if (hours > 0) {
            return String.format("%d:%02d:%02d", hours, minutes, seconds);
        }
        return String.format("%d:%02d", minutes, seconds);
    }

    public static String formatDurationWithUnits(long milliseconds) {
        long hours = TimeUnit.MILLISECONDS.toHours(milliseconds);
        long minutes = TimeUnit.MILLISECONDS.toMinutes(milliseconds) % 60;
        long seconds = TimeUnit.MILLISECONDS.toSeconds(milliseconds) % 60;

        StringBuilder sb = new StringBuilder();

        if (hours > 0) {
            sb.append(hours).append("h ");
        }
        if (minutes > 0 || hours > 0) {
            sb.append(minutes).append("m ");
        }
        sb.append(seconds).append("s");

        return sb.toString().trim();
    }

    public static String formatDurationCompact(long milliseconds) {
        long hours = TimeUnit.MILLISECONDS.toHours(milliseconds);
        long minutes = TimeUnit.MILLISECONDS.toMinutes(milliseconds) % 60;

        if (hours > 0) {
            return String.format("%dh%02d", hours, minutes);
        }
        return minutes + "m";
    }

    public static String formatDate(long timestamp) {
        return DATE_FORMAT.format(new Date(timestamp));
    }

    public static String formatTime(long timestamp) {
        return TIME_FORMAT.format(new Date(timestamp));
    }

    public static String formatDateTime(long timestamp) {
        return DATETIME_FORMAT.format(new Date(timestamp));
    }

    public static long now() {
        return System.currentTimeMillis();
    }

    public static int diffSeconds(long start, long end) {
        return (int) ((end - start) / 1000);
    }

    public static int diffMinutes(long start, long end) {
        return (int) ((end - start) / 60000);
    }

    public static boolean isExpired(long timestamp) {
        return System.currentTimeMillis() >= timestamp;
    }

    public static long getRemainingTime(long expirationTime) {
        return Math.max(0, expirationTime - System.currentTimeMillis());
    }

    public static long getExpirationTime(long durationMillis) {
        return System.currentTimeMillis() + durationMillis;
    }

    public static long getExpirationTimeFromSeconds(int seconds) {
        return System.currentTimeMillis() + (seconds * 1000L);
    }

    public static String formatRelative(long timestamp) {
        long diff = System.currentTimeMillis() - timestamp;
        long seconds = diff / 1000;
        long minutes = seconds / 60;
        long hours = minutes / 60;
        long days = hours / 24;

        if (days > 0) {
            return days + " jour" + (days > 1 ? "s" : "") + " ago";
        } else if (hours > 0) {
            return hours + " heure" + (hours > 1 ? "s" : "") + " ago";
        } else if (minutes > 0) {
            return minutes + " minute" + (minutes > 1 ? "s" : "") + " ago";
        } else {
            return seconds + " seconde" + (seconds > 1 ? "s" : "") + " ago";
        }
    }

    public static long parseDuration(String input) {
        if (input == null || input.isEmpty()) {
            return 0;
        }

        long total = 0;
        input = input.toLowerCase().replaceAll("\\s+", "");

        int hIndex = input.indexOf('h');
        if (hIndex > 0) {
            try {
                int hours = Integer.parseInt(input.substring(0, hIndex));
                total += hours * 3600000L;
                input = input.substring(hIndex + 1);
            } catch (NumberFormatException ignored) {}
        }

        int mIndex = input.indexOf('m');
        if (mIndex > 0) {
            try {
                int minutes = Integer.parseInt(input.substring(0, mIndex));
                total += minutes * 60000L;
                input = input.substring(mIndex + 1);
            } catch (NumberFormatException ignored) {}
        }

        int sIndex = input.indexOf('s');
        if (sIndex > 0) {
            try {
                int seconds = Integer.parseInt(input.substring(0, sIndex));
                total += seconds * 1000L;
            } catch (NumberFormatException ignored) {}
        }

        return total;
    }

    public static boolean isSameDay(long timestamp1, long timestamp2) {
        SimpleDateFormat fmt = new SimpleDateFormat("yyyyMMdd");
        return fmt.format(new Date(timestamp1)).equals(fmt.format(new Date(timestamp2)));
    }

    public static long getStartOfDay(long timestamp) {
        return timestamp - (timestamp % 86400000L);
    }

    public static long getEndOfDay(long timestamp) {
        return getStartOfDay(timestamp) + 86400000L - 1;
    }
}