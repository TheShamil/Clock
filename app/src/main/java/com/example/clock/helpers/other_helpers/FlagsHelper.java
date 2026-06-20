package com.example.clock.helpers.other_helpers;

import android.content.Context;

import com.example.clock.helpers.file_helpers.FileHelper;
import com.example.clock.others.others.Flag;
import com.example.clock.others.others.Time;
import com.example.clock.others.others.repeats.Repeat;
import com.example.clock.others.others.time_objects.Stopwatch;

import java.util.ArrayList;

public class FlagsHelper {
    public static final int MAX_COUNT_OF_FLAGS = 99;

    public static Boolean isAddingFlagPossible(Context context, Stopwatch stopwatch, ArrayList<Flag> flags) {
        if (flags == null) flags = new ArrayList<>();

        Time elapsedTimeFromPreviousFlag;

        if (flags.size() == 0) elapsedTimeFromPreviousFlag = stopwatch.elapsedTime;
        else {
            Flag previousFlag = flags.get(flags.size() - 1);
            if (stopwatch.elapsedTime.equals(previousFlag.commonElapsedTime)) return null;
            elapsedTimeFromPreviousFlag = Time.getDurationBetweenTimes(previousFlag.commonElapsedTime, stopwatch.elapsedTime, Repeat.getOnce());
        }

        flags.add(new Flag(stopwatch.elapsedTime, elapsedTimeFromPreviousFlag));

        if (flags.size() == MAX_COUNT_OF_FLAGS + 1) {
            flags.remove(0);
            FileHelper.saveFlags(context, flags);
            return false;
        } else {
            FileHelper.saveFlags(context, flags);
            return true;
        }
    }
}