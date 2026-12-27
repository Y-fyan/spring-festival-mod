package com.springfestival.firework;

import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;

/** Exact wall-clock calculations so countdown shells BURST in the sky at target timestamps. */
public final class CountdownTimeHelper {
    /** Nominal shell flight duration from cannon launch to sky burst (34 ticks = 1.70s at 20 TPS). */
    public static final int NOMINAL_FLIGHT_TICKS = 34;
    public static final long NOMINAL_FLIGHT_MS = NOMINAL_FLIGHT_TICKS * 50L;
    /** Countdown starts bursting at 30 seconds before Jan 1 00:00:00. */
    public static final int START_SECONDS = 30;
    /** Lead buffer for test/rehearsal mode so "30" launches cleanly after arming. */
    public static final long REHEARSAL_DURATION_MS = (START_SECONDS * 1000L) + NOMINAL_FLIGHT_MS + 1300L;

    private CountdownTimeHelper() {}

    public static long nextNewYearEpochMillis(long nowEpochMillis, ZoneId zone) {
        ZonedDateTime now = Instant.ofEpochMilli(nowEpochMillis).atZone(zone);
        ZonedDateTime nextJan1 = ZonedDateTime.of(now.getYear() + 1, 1, 1, 0, 0, 0, 0, zone);
        return nextJan1.toInstant().toEpochMilli();
    }

    public static int yearOf(long epochMillis, ZoneId zone) {
        return Instant.ofEpochMilli(epochMillis).atZone(zone).getYear();
    }

    /** Exact wall-clock epoch ms when the shell displaying {@code secondsRemaining} should burst. */
    public static long burstEpochMillis(long targetEpochMillis, int secondsRemaining) {
        return targetEpochMillis - (secondsRemaining * 1000L);
    }

    /** Exact wall-clock epoch ms to launch so the shell reaches the sky and bursts on time. */
    public static long launchEpochMillis(long targetEpochMillis, int secondsRemaining) {
        return burstEpochMillis(targetEpochMillis, secondsRemaining) - NOMINAL_FLIGHT_MS;
    }

    /** Dynamic fuse ticks compensating for any minor server tick jitter before launch. */
    public static int computeFlightTicks(long nowEpochMillis, long burstEpochMillis) {
        long msLeft = burstEpochMillis - nowEpochMillis;
        int ticks = (int) Math.round(msLeft / 50.0);
        return Math.max(10, Math.min(44, ticks));
    }

    /** Vertical launch velocity calibrated so shells explode around ~36 blocks high regardless of jittered fuse ticks. */
    public static double computeLaunchVelocityY(int flightTicks, double targetHeight) {
        // Approximate sum of geometric series with per-tick drag 0.972 and gravity -0.008
        double drag = 0.972;
        double grav = 0.008;
        double dragSum = 0.0;
        double gravDrop = 0.0;
        double vyCoeff = 1.0;
        double gTerm = 0.0;
        for (int t = 0; t < flightTicks; t++) {
            dragSum += vyCoeff;
            gravDrop += gTerm;
            vyCoeff *= drag;
            gTerm = gTerm * drag + grav;
        }
        double needed = (targetHeight + gravDrop) / Math.max(1.0, dragSum);
        return Math.max(0.85, Math.min(2.6, needed));
    }

    public static String formatRemaining(long remainingMs) {
        if (remainingMs <= 0) {
            return "已到零点！";
        }
        long totalSec = (remainingMs + 999L) / 1000L;
        long days = totalSec / 86_400L;
        long hours = (totalSec % 86_400L) / 3_600L;
        long mins = (totalSec % 3_600L) / 60L;
        long secs = totalSec % 60L;
        if (days > 0) {
            return days + "天 " + hours + "小时 " + mins + "分 " + secs + "秒";
        }
        if (hours > 0) {
            return hours + "小时 " + mins + "分 " + secs + "秒";
        }
        if (mins > 0) {
            return mins + "分 " + secs + "秒";
        }
        return secs + "秒";
    }
}
