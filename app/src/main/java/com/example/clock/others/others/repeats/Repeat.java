package com.example.clock.others.others.repeats;

import android.content.Context;

import com.example.clock.R;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Repeat implements Serializable {
    private final ArrayList<DayOfWeek> daysOfWeeks;

    public Repeat(ArrayList<DayOfWeek> daysOfWeeks) {
        this.daysOfWeeks = daysOfWeeks;
    }

    public static Repeat getOnce() {
        return new Repeat(new ArrayList<>());
    }

    public static Repeat getDaily() {
        return new Repeat(new ArrayList<>(List.of(DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY, DayOfWeek.THURSDAY, DayOfWeek.FRIDAY,
                DayOfWeek.SATURDAY, DayOfWeek.SUNDAY)));
    }

    public static Repeat getWeekdays() {
        return new Repeat(new ArrayList<>(List.of(DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY, DayOfWeek.THURSDAY, DayOfWeek.FRIDAY)));
    }

    public void add(DayOfWeek dayOfWeek) {
        if (contains(dayOfWeek)) return;

        daysOfWeeks.add(dayOfWeek);
        Collections.sort(daysOfWeeks);
    }

    public void remove(DayOfWeek dayOfWeek) {
        daysOfWeeks.remove(dayOfWeek);
    }

    public boolean contains(DayOfWeek dayOfWeek) {
        return daysOfWeeks.contains(dayOfWeek);
    }

    public boolean isOnce() {
        return daysOfWeeks.size() == 0;
    }

    public boolean isDaily() {
        return daysOfWeeks.size() == 7;
    }

    public boolean isWeekdays() {
        return daysOfWeeks.size() == 5 && !daysOfWeeks.contains(DayOfWeek.SATURDAY) && !daysOfWeeks.contains(DayOfWeek.SUNDAY);
    }

    public String getInString(Context context) {
        if (isOnce()) return context.getString(R.string.once);
        else if (isDaily()) return context.getString(R.string.daily);
        else if (isWeekdays()) return context.getString(R.string.weekdays);
        else {
            StringBuilder repeatInString = new StringBuilder();
            for (int i = 0; i < daysOfWeeks.size(); i++) {
                repeatInString.append(daysOfWeeks.get(i).getInString(context));
                if (i != daysOfWeeks.size() - 1) repeatInString.append(" ");
            }
            return repeatInString.toString();
        }
    }
}