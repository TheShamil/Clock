package com.example.clock.helpers;

public class DelayHelper {
    public static long calculateExactDelayDependingOnElapsedTimeInNanos(long primaryDelayNanos, long previousExactDelayNanos,
                                                                        long previousEndTimeNanos) {
        if (previousExactDelayNanos == -1 && previousEndTimeNanos == -1) return primaryDelayNanos;

        long elapsedTime = System.nanoTime() - previousEndTimeNanos - previousExactDelayNanos;

        long exactDelay = primaryDelayNanos - elapsedTime;

        if (exactDelay < 0) {
            //Log.d("DELAY", "exactDelay < 0");
            return 0;
        }
        return exactDelay;
    }

    public static long calculateExactDelayDependingOnElapsedTimeInMillis(long primaryDelayMillis, long previousExactDelayMillis,
                                                                         long previousEndTimeMillis) {
        if (previousExactDelayMillis == -1 && previousEndTimeMillis == -1) return primaryDelayMillis;

        long elapsedTime = System.currentTimeMillis() - previousEndTimeMillis - previousExactDelayMillis;

        long exactDelay = primaryDelayMillis - elapsedTime;

        if (exactDelay < 0) {
            //Log.d("DELAY", "exactDelay < 0");
            return 0;
        }
        return exactDelay;
    }
}