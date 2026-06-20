package com.example.clock.others.others;

import android.content.Context;

import com.example.clock.R;
import com.example.clock.helpers.StringHelper;
import com.example.clock.others.others.repeats.DayOfWeek;
import com.example.clock.others.others.repeats.Repeat;

import java.io.Serializable;
import java.util.Calendar;
import java.util.Locale;
import java.util.Objects;

public class Time implements Serializable, Comparable<Time> {
    public int dayOfWeek, hour, minute, second, millisecond;

    public Time() {
    }

    public Time(int dayOfWeek, int hour, int minute, int second, int millisecond) {
        this.dayOfWeek = dayOfWeek;
        this.hour = hour;
        this.minute = minute;
        this.second = second;
        this.millisecond = millisecond;
    }

    public Time(Time time) {
        this.dayOfWeek = time.dayOfWeek;
        this.hour = time.hour;
        this.minute = time.minute;
        this.second = time.second;
        this.millisecond = time.millisecond;
    }

    public static Time getCurrentTime() {
        return getTimeFromCalendar(Calendar.getInstance());
    }

    public static Time getTimeFromCalendar(Calendar calendar) {
        int dayOfWeek = calendar.get(Calendar.DAY_OF_WEEK) - 2;
        // Sunday.
        if (dayOfWeek == -1) dayOfWeek = 6;

        return new Time(dayOfWeek, calendar.get(Calendar.HOUR_OF_DAY), calendar.get(Calendar.MINUTE), calendar.get(Calendar.SECOND),
                calendar.get(Calendar.MILLISECOND));
    }

    public static Time getTimeFromMillis(long millis) {
        return new Time(
                (int) (millis / (1000 * 60 * 60 * 24)),
                (int) (millis / (1000 * 60 * 60) % 24),
                (int) (millis / (1000 * 60) % 60),
                (int) (millis / 1000 % 60),
                (int) (millis % 1000)
        );
    }

    public static Time getDurationBetweenTimes(Time startTime, Time endTime, Repeat repeat) {
        Time duration = new Time();

        if (endTime.millisecond >= startTime.millisecond) {
            duration.millisecond = endTime.millisecond - startTime.millisecond;
            if (endTime.second >= startTime.second) {
                duration.second = endTime.second - startTime.second;
                if (endTime.minute >= startTime.minute) {
                    duration.minute = endTime.minute - startTime.minute;
                    if (endTime.hour >= startTime.hour) {
                        duration.hour = endTime.hour - startTime.hour;
                        duration.dayOfWeek = getDurationBetweenDaysAfter(startTime, repeat);
                    } else {
                        duration.hour = (endTime.hour + 24) - startTime.hour;
                        duration.dayOfWeek = getDurationBetweenDaysBefore(startTime, repeat);
                    }
                } else {
                    duration.minute = (endTime.minute + 60) - startTime.minute;
                    if (endTime.hour - 1 >= startTime.hour) {
                        duration.hour = (endTime.hour - 1) - startTime.hour;
                        duration.dayOfWeek = getDurationBetweenDaysAfter(startTime, repeat);
                    } else {
                        duration.hour = (endTime.hour + 23) - startTime.hour;
                        duration.dayOfWeek = getDurationBetweenDaysBefore(startTime, repeat);
                    }
                }
            } else {
                duration.second = (endTime.second + 60) - startTime.second;
                if (endTime.minute - 1 >= startTime.minute) {
                    duration.minute = (endTime.minute - 1) - startTime.minute;
                    if (endTime.hour >= startTime.hour) {
                        duration.hour = endTime.hour - startTime.hour;
                        duration.dayOfWeek = getDurationBetweenDaysAfter(startTime, repeat);
                    } else {
                        duration.hour = (endTime.hour + 24) - startTime.hour;
                        duration.dayOfWeek = getDurationBetweenDaysBefore(startTime, repeat);
                    }
                } else {
                    duration.minute = (endTime.minute + 59) - startTime.minute;
                    if (endTime.hour - 1 >= startTime.hour) {
                        duration.hour = (endTime.hour - 1) - startTime.hour;
                        duration.dayOfWeek = getDurationBetweenDaysAfter(startTime, repeat);
                    } else {
                        duration.hour = (endTime.hour + 23) - startTime.hour;
                        duration.dayOfWeek = getDurationBetweenDaysBefore(startTime, repeat);
                    }
                }
            }
        } else {
            duration.millisecond = (endTime.millisecond + 1000) - startTime.millisecond;
            if (endTime.second - 1 >= startTime.second) {
                duration.second = (endTime.second - 1) - startTime.second;
                if (endTime.minute >= startTime.minute) {
                    duration.minute = endTime.minute - startTime.minute;
                    if (endTime.hour >= startTime.hour) {
                        duration.hour = endTime.hour - startTime.hour;
                        duration.dayOfWeek = getDurationBetweenDaysAfter(startTime, repeat);
                    } else {
                        duration.hour = (endTime.hour + 24) - startTime.hour;
                        duration.dayOfWeek = getDurationBetweenDaysBefore(startTime, repeat);
                    }
                } else {
                    duration.minute = (endTime.minute + 60) - startTime.minute;
                    if (endTime.hour - 1 >= startTime.hour) {
                        duration.hour = (endTime.hour - 1) - startTime.hour;
                        duration.dayOfWeek = getDurationBetweenDaysAfter(startTime, repeat);
                    } else {
                        duration.hour = (endTime.hour + 23) - startTime.hour;
                        duration.dayOfWeek = getDurationBetweenDaysBefore(startTime, repeat);
                    }
                }
            } else {
                duration.second = (endTime.second + 59) - startTime.second;
                if (endTime.minute - 1 >= startTime.minute) {
                    duration.minute = (endTime.minute - 1) - startTime.minute;
                    if (endTime.hour >= startTime.hour) {
                        duration.hour = endTime.hour - startTime.hour;
                        duration.dayOfWeek = getDurationBetweenDaysAfter(startTime, repeat);
                    } else {
                        duration.hour = (endTime.hour + 24) - startTime.hour;
                        duration.dayOfWeek = getDurationBetweenDaysBefore(startTime, repeat);
                    }
                } else {
                    duration.minute = (endTime.minute + 59) - startTime.minute;
                    if (endTime.hour - 1 >= startTime.hour) {
                        duration.hour = (endTime.hour - 1) - startTime.hour;
                        duration.dayOfWeek = getDurationBetweenDaysAfter(startTime, repeat);
                    } else {
                        duration.hour = (endTime.hour + 23) - startTime.hour;
                        duration.dayOfWeek = getDurationBetweenDaysBefore(startTime, repeat);
                    }
                }
            }
        }
        return duration;
    }

    private static int getDurationBetweenDaysAfter(Time startTime, Repeat repeat) {
        if (repeat.isOnce() || repeat.isDaily()) return 0;

        if (startTime.dayOfWeek == 0) {
            if (repeat.contains(DayOfWeek.MONDAY)) return 0;
            else if (repeat.contains(DayOfWeek.TUESDAY)) return 1;
            else if (repeat.contains(DayOfWeek.WEDNESDAY)) return 2;
            else if (repeat.contains(DayOfWeek.THURSDAY)) return 3;
            else if (repeat.contains(DayOfWeek.FRIDAY)) return 4;
            else if (repeat.contains(DayOfWeek.SATURDAY)) return 5;
            else if (repeat.contains(DayOfWeek.SUNDAY)) return 6;
        } else if (startTime.dayOfWeek == 1) {
            if (repeat.contains(DayOfWeek.TUESDAY)) return 0;
            else if (repeat.contains(DayOfWeek.WEDNESDAY)) return 1;
            else if (repeat.contains(DayOfWeek.THURSDAY)) return 2;
            else if (repeat.contains(DayOfWeek.FRIDAY)) return 3;
            else if (repeat.contains(DayOfWeek.SATURDAY)) return 4;
            else if (repeat.contains(DayOfWeek.SUNDAY)) return 5;
            else if (repeat.contains(DayOfWeek.MONDAY)) return 6;
        } else if (startTime.dayOfWeek == 2) {
            if (repeat.contains(DayOfWeek.WEDNESDAY)) return 0;
            else if (repeat.contains(DayOfWeek.THURSDAY)) return 1;
            else if (repeat.contains(DayOfWeek.FRIDAY)) return 2;
            else if (repeat.contains(DayOfWeek.SATURDAY)) return 3;
            else if (repeat.contains(DayOfWeek.SUNDAY)) return 4;
            else if (repeat.contains(DayOfWeek.MONDAY)) return 5;
            else if (repeat.contains(DayOfWeek.TUESDAY)) return 6;
        } else if (startTime.dayOfWeek == 3) {
            if (repeat.contains(DayOfWeek.THURSDAY)) return 0;
            else if (repeat.contains(DayOfWeek.FRIDAY)) return 1;
            else if (repeat.contains(DayOfWeek.SATURDAY)) return 2;
            else if (repeat.contains(DayOfWeek.SUNDAY)) return 3;
            else if (repeat.contains(DayOfWeek.MONDAY)) return 4;
            else if (repeat.contains(DayOfWeek.TUESDAY)) return 5;
            else if (repeat.contains(DayOfWeek.WEDNESDAY)) return 6;
        } else if (startTime.dayOfWeek == 4) {
            if (repeat.contains(DayOfWeek.FRIDAY)) return 0;
            else if (repeat.contains(DayOfWeek.SATURDAY)) return 1;
            else if (repeat.contains(DayOfWeek.SUNDAY)) return 2;
            else if (repeat.contains(DayOfWeek.MONDAY)) return 3;
            else if (repeat.contains(DayOfWeek.TUESDAY)) return 4;
            else if (repeat.contains(DayOfWeek.WEDNESDAY)) return 5;
            else if (repeat.contains(DayOfWeek.THURSDAY)) return 6;
        } else if (startTime.dayOfWeek == 5) {
            if (repeat.contains(DayOfWeek.SATURDAY)) return 0;
            else if (repeat.contains(DayOfWeek.SUNDAY)) return 1;
            else if (repeat.contains(DayOfWeek.MONDAY)) return 2;
            else if (repeat.contains(DayOfWeek.TUESDAY)) return 3;
            else if (repeat.contains(DayOfWeek.WEDNESDAY)) return 4;
            else if (repeat.contains(DayOfWeek.THURSDAY)) return 5;
            else if (repeat.contains(DayOfWeek.FRIDAY)) return 6;
        } else if (startTime.dayOfWeek == 6)
            if (repeat.contains(DayOfWeek.SUNDAY)) return 0;
            else if (repeat.contains(DayOfWeek.MONDAY)) return 1;
            else if (repeat.contains(DayOfWeek.TUESDAY)) return 2;
            else if (repeat.contains(DayOfWeek.WEDNESDAY)) return 3;
            else if (repeat.contains(DayOfWeek.THURSDAY)) return 4;
            else if (repeat.contains(DayOfWeek.FRIDAY)) return 5;
            else if (repeat.contains(DayOfWeek.SATURDAY)) return 6;

        return -1;
    }

    private static int getDurationBetweenDaysBefore(Time startTime, Repeat repeat) {
        if (repeat.isOnce() || repeat.isDaily()) return 0;

        if (startTime.dayOfWeek == 0) {
            if (repeat.contains(DayOfWeek.TUESDAY)) return 0;
            else if (repeat.contains(DayOfWeek.WEDNESDAY)) return 1;
            else if (repeat.contains(DayOfWeek.THURSDAY)) return 2;
            else if (repeat.contains(DayOfWeek.FRIDAY)) return 3;
            else if (repeat.contains(DayOfWeek.SATURDAY)) return 4;
            else if (repeat.contains(DayOfWeek.SUNDAY)) return 5;
            else if (repeat.contains(DayOfWeek.MONDAY)) return 6;
        } else if (startTime.dayOfWeek == 1) {
            if (repeat.contains(DayOfWeek.WEDNESDAY)) return 0;
            else if (repeat.contains(DayOfWeek.THURSDAY)) return 1;
            else if (repeat.contains(DayOfWeek.FRIDAY)) return 2;
            else if (repeat.contains(DayOfWeek.SATURDAY)) return 3;
            else if (repeat.contains(DayOfWeek.SUNDAY)) return 4;
            else if (repeat.contains(DayOfWeek.MONDAY)) return 5;
            else if (repeat.contains(DayOfWeek.TUESDAY)) return 6;
        } else if (startTime.dayOfWeek == 2) {
            if (repeat.contains(DayOfWeek.THURSDAY)) return 0;
            else if (repeat.contains(DayOfWeek.FRIDAY)) return 1;
            else if (repeat.contains(DayOfWeek.SATURDAY)) return 2;
            else if (repeat.contains(DayOfWeek.SUNDAY)) return 3;
            else if (repeat.contains(DayOfWeek.MONDAY)) return 4;
            else if (repeat.contains(DayOfWeek.TUESDAY)) return 5;
            else if (repeat.contains(DayOfWeek.WEDNESDAY)) return 6;
        } else if (startTime.dayOfWeek == 3) {
            if (repeat.contains(DayOfWeek.FRIDAY)) return 0;
            else if (repeat.contains(DayOfWeek.SATURDAY)) return 1;
            else if (repeat.contains(DayOfWeek.SUNDAY)) return 2;
            else if (repeat.contains(DayOfWeek.MONDAY)) return 3;
            else if (repeat.contains(DayOfWeek.TUESDAY)) return 4;
            else if (repeat.contains(DayOfWeek.WEDNESDAY)) return 5;
            else if (repeat.contains(DayOfWeek.THURSDAY)) return 6;
        } else if (startTime.dayOfWeek == 4) {
            if (repeat.contains(DayOfWeek.SATURDAY)) return 0;
            else if (repeat.contains(DayOfWeek.SUNDAY)) return 1;
            else if (repeat.contains(DayOfWeek.MONDAY)) return 2;
            else if (repeat.contains(DayOfWeek.TUESDAY)) return 3;
            else if (repeat.contains(DayOfWeek.WEDNESDAY)) return 4;
            else if (repeat.contains(DayOfWeek.THURSDAY)) return 5;
            else if (repeat.contains(DayOfWeek.FRIDAY)) return 6;
        } else if (startTime.dayOfWeek == 5) {
            if (repeat.contains(DayOfWeek.SUNDAY)) return 0;
            else if (repeat.contains(DayOfWeek.MONDAY)) return 1;
            else if (repeat.contains(DayOfWeek.TUESDAY)) return 2;
            else if (repeat.contains(DayOfWeek.WEDNESDAY)) return 3;
            else if (repeat.contains(DayOfWeek.THURSDAY)) return 4;
            else if (repeat.contains(DayOfWeek.FRIDAY)) return 5;
            else if (repeat.contains(DayOfWeek.SATURDAY)) return 6;
        } else if (startTime.dayOfWeek == 6)
            if (repeat.contains(DayOfWeek.MONDAY)) return 0;
            else if (repeat.contains(DayOfWeek.TUESDAY)) return 1;
            else if (repeat.contains(DayOfWeek.WEDNESDAY)) return 2;
            else if (repeat.contains(DayOfWeek.THURSDAY)) return 3;
            else if (repeat.contains(DayOfWeek.FRIDAY)) return 4;
            else if (repeat.contains(DayOfWeek.SATURDAY)) return 5;
            else if (repeat.contains(DayOfWeek.SUNDAY)) return 6;

        return -1;
    }

    public static Time getExactTime(Time startTime, Time endTime, Repeat repeat) {
        Time exactTime = new Time(endTime);

        if (endTime.millisecond >= startTime.millisecond)
            if (endTime.second >= startTime.second)
                if (endTime.minute >= startTime.minute)
                    if (endTime.hour >= startTime.hour) exactTime.dayOfWeek = getExactDayAfter(startTime, repeat);
                    else exactTime.dayOfWeek = getExactDayBefore(startTime, repeat);
                else if (endTime.hour - 1 >= startTime.hour) exactTime.dayOfWeek = getExactDayAfter(startTime, repeat);
                else exactTime.dayOfWeek = getExactDayBefore(startTime, repeat);
            else if (endTime.minute - 1 >= startTime.minute)
                if (endTime.hour >= startTime.hour) exactTime.dayOfWeek = getExactDayAfter(startTime, repeat);
                else exactTime.dayOfWeek = getExactDayBefore(startTime, repeat);
            else if (endTime.hour - 1 >= startTime.hour) exactTime.dayOfWeek = getExactDayAfter(startTime, repeat);
            else exactTime.dayOfWeek = getExactDayBefore(startTime, repeat);
        else if (endTime.second - 1 >= startTime.second)
            if (endTime.minute >= startTime.minute)
                if (endTime.hour >= startTime.hour) exactTime.dayOfWeek = getExactDayAfter(startTime, repeat);
                else exactTime.dayOfWeek = getExactDayBefore(startTime, repeat);
            else if (endTime.hour - 1 >= startTime.hour) exactTime.dayOfWeek = getExactDayAfter(startTime, repeat);
            else exactTime.dayOfWeek = getExactDayBefore(startTime, repeat);
        else if (endTime.minute - 1 < startTime.minute)
            if (endTime.hour - 1 >= startTime.hour) exactTime.dayOfWeek = getExactDayAfter(startTime, repeat);
            else exactTime.dayOfWeek = getExactDayBefore(startTime, repeat);
        else if (endTime.hour >= startTime.hour) exactTime.dayOfWeek = getExactDayAfter(startTime, repeat);
        else exactTime.dayOfWeek = getExactDayBefore(startTime, repeat);

        return exactTime;
    }

    private static int getExactDayAfter(Time startTime, Repeat repeat) {
        if (repeat.isOnce() || repeat.isDaily()) return startTime.dayOfWeek;

        if (startTime.dayOfWeek == 0) {
            if (repeat.contains(DayOfWeek.MONDAY)) return 0;
            else if (repeat.contains(DayOfWeek.TUESDAY)) return 1;
            else if (repeat.contains(DayOfWeek.WEDNESDAY)) return 2;
            else if (repeat.contains(DayOfWeek.THURSDAY)) return 3;
            else if (repeat.contains(DayOfWeek.FRIDAY)) return 4;
            else if (repeat.contains(DayOfWeek.SATURDAY)) return 5;
            else if (repeat.contains(DayOfWeek.SUNDAY)) return 6;
        } else if (startTime.dayOfWeek == 1) {
            if (repeat.contains(DayOfWeek.TUESDAY)) return 1;
            else if (repeat.contains(DayOfWeek.WEDNESDAY)) return 2;
            else if (repeat.contains(DayOfWeek.THURSDAY)) return 3;
            else if (repeat.contains(DayOfWeek.FRIDAY)) return 4;
            else if (repeat.contains(DayOfWeek.SATURDAY)) return 5;
            else if (repeat.contains(DayOfWeek.SUNDAY)) return 6;
            else if (repeat.contains(DayOfWeek.MONDAY)) return 0;
        } else if (startTime.dayOfWeek == 2) {
            if (repeat.contains(DayOfWeek.WEDNESDAY)) return 2;
            else if (repeat.contains(DayOfWeek.THURSDAY)) return 3;
            else if (repeat.contains(DayOfWeek.FRIDAY)) return 4;
            else if (repeat.contains(DayOfWeek.SATURDAY)) return 5;
            else if (repeat.contains(DayOfWeek.SUNDAY)) return 6;
            else if (repeat.contains(DayOfWeek.MONDAY)) return 0;
            else if (repeat.contains(DayOfWeek.TUESDAY)) return 1;
        } else if (startTime.dayOfWeek == 3) {
            if (repeat.contains(DayOfWeek.THURSDAY)) return 3;
            else if (repeat.contains(DayOfWeek.FRIDAY)) return 4;
            else if (repeat.contains(DayOfWeek.SATURDAY)) return 5;
            else if (repeat.contains(DayOfWeek.SUNDAY)) return 6;
            else if (repeat.contains(DayOfWeek.MONDAY)) return 0;
            else if (repeat.contains(DayOfWeek.TUESDAY)) return 1;
            else if (repeat.contains(DayOfWeek.WEDNESDAY)) return 2;
        } else if (startTime.dayOfWeek == 4) {
            if (repeat.contains(DayOfWeek.FRIDAY)) return 4;
            else if (repeat.contains(DayOfWeek.SATURDAY)) return 5;
            else if (repeat.contains(DayOfWeek.SUNDAY)) return 6;
            else if (repeat.contains(DayOfWeek.MONDAY)) return 0;
            else if (repeat.contains(DayOfWeek.TUESDAY)) return 1;
            else if (repeat.contains(DayOfWeek.WEDNESDAY)) return 2;
            else if (repeat.contains(DayOfWeek.THURSDAY)) return 3;
        } else if (startTime.dayOfWeek == 5) {
            if (repeat.contains(DayOfWeek.SATURDAY)) return 5;
            else if (repeat.contains(DayOfWeek.SUNDAY)) return 6;
            else if (repeat.contains(DayOfWeek.MONDAY)) return 0;
            else if (repeat.contains(DayOfWeek.TUESDAY)) return 1;
            else if (repeat.contains(DayOfWeek.WEDNESDAY)) return 2;
            else if (repeat.contains(DayOfWeek.THURSDAY)) return 3;
            else if (repeat.contains(DayOfWeek.FRIDAY)) return 4;
        } else if (startTime.dayOfWeek == 6)
            if (repeat.contains(DayOfWeek.SUNDAY)) return 6;
            else if (repeat.contains(DayOfWeek.MONDAY)) return 0;
            else if (repeat.contains(DayOfWeek.TUESDAY)) return 1;
            else if (repeat.contains(DayOfWeek.WEDNESDAY)) return 2;
            else if (repeat.contains(DayOfWeek.THURSDAY)) return 3;
            else if (repeat.contains(DayOfWeek.FRIDAY)) return 4;
            else if (repeat.contains(DayOfWeek.SATURDAY)) return 5;

        return -1;
    }

    private static int getExactDayBefore(Time startTime, Repeat repeat) {
        if (repeat.isOnce() || repeat.isDaily()) return startTime.dayOfWeek + 1 == 7 ? 0 : startTime.dayOfWeek + 1;

        if (startTime.dayOfWeek == 0) {
            if (repeat.contains(DayOfWeek.TUESDAY)) return 1;
            else if (repeat.contains(DayOfWeek.WEDNESDAY)) return 2;
            else if (repeat.contains(DayOfWeek.THURSDAY)) return 3;
            else if (repeat.contains(DayOfWeek.FRIDAY)) return 4;
            else if (repeat.contains(DayOfWeek.SATURDAY)) return 5;
            else if (repeat.contains(DayOfWeek.SUNDAY)) return 6;
            else if (repeat.contains(DayOfWeek.MONDAY)) return 0;
        } else if (startTime.dayOfWeek == 1) {
            if (repeat.contains(DayOfWeek.WEDNESDAY)) return 2;
            else if (repeat.contains(DayOfWeek.THURSDAY)) return 3;
            else if (repeat.contains(DayOfWeek.FRIDAY)) return 4;
            else if (repeat.contains(DayOfWeek.SATURDAY)) return 5;
            else if (repeat.contains(DayOfWeek.SUNDAY)) return 6;
            else if (repeat.contains(DayOfWeek.MONDAY)) return 0;
            else if (repeat.contains(DayOfWeek.TUESDAY)) return 1;
        } else if (startTime.dayOfWeek == 2) {
            if (repeat.contains(DayOfWeek.THURSDAY)) return 3;
            else if (repeat.contains(DayOfWeek.FRIDAY)) return 4;
            else if (repeat.contains(DayOfWeek.SATURDAY)) return 5;
            else if (repeat.contains(DayOfWeek.SUNDAY)) return 6;
            else if (repeat.contains(DayOfWeek.MONDAY)) return 0;
            else if (repeat.contains(DayOfWeek.TUESDAY)) return 1;
            else if (repeat.contains(DayOfWeek.WEDNESDAY)) return 2;
        } else if (startTime.dayOfWeek == 3) {
            if (repeat.contains(DayOfWeek.FRIDAY)) return 4;
            else if (repeat.contains(DayOfWeek.SATURDAY)) return 5;
            else if (repeat.contains(DayOfWeek.SUNDAY)) return 6;
            else if (repeat.contains(DayOfWeek.MONDAY)) return 0;
            else if (repeat.contains(DayOfWeek.TUESDAY)) return 1;
            else if (repeat.contains(DayOfWeek.WEDNESDAY)) return 2;
            else if (repeat.contains(DayOfWeek.THURSDAY)) return 3;
        } else if (startTime.dayOfWeek == 4) {
            if (repeat.contains(DayOfWeek.SATURDAY)) return 5;
            else if (repeat.contains(DayOfWeek.SUNDAY)) return 6;
            else if (repeat.contains(DayOfWeek.MONDAY)) return 0;
            else if (repeat.contains(DayOfWeek.TUESDAY)) return 1;
            else if (repeat.contains(DayOfWeek.WEDNESDAY)) return 2;
            else if (repeat.contains(DayOfWeek.THURSDAY)) return 3;
            else if (repeat.contains(DayOfWeek.FRIDAY)) return 4;
        } else if (startTime.dayOfWeek == 5) {
            if (repeat.contains(DayOfWeek.SUNDAY)) return 6;
            else if (repeat.contains(DayOfWeek.MONDAY)) return 0;
            else if (repeat.contains(DayOfWeek.TUESDAY)) return 1;
            else if (repeat.contains(DayOfWeek.WEDNESDAY)) return 2;
            else if (repeat.contains(DayOfWeek.THURSDAY)) return 3;
            else if (repeat.contains(DayOfWeek.FRIDAY)) return 4;
            else if (repeat.contains(DayOfWeek.SATURDAY)) return 5;
        } else if (startTime.dayOfWeek == 6)
            if (repeat.contains(DayOfWeek.MONDAY)) return 0;
            else if (repeat.contains(DayOfWeek.TUESDAY)) return 1;
            else if (repeat.contains(DayOfWeek.WEDNESDAY)) return 2;
            else if (repeat.contains(DayOfWeek.THURSDAY)) return 3;
            else if (repeat.contains(DayOfWeek.FRIDAY)) return 4;
            else if (repeat.contains(DayOfWeek.SATURDAY)) return 5;
            else if (repeat.contains(DayOfWeek.SUNDAY)) return 6;

        return -1;
    }

    public long getTimeInMillis() {
        return dayOfWeek * 1000 * 60 * 60 * 24L + hour * 1000 * 60 * 60L + minute * 1000 * 60L + second * 1000L + millisecond;
    }

    public boolean isPM() {
        return hour >= 12;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Time)) return false;

        Time time = (Time) o;
        return dayOfWeek == time.dayOfWeek && hour == time.hour && minute == time.minute && second == time.second && millisecond == time.millisecond;
    }

    @Override
    public int hashCode() {
        return Objects.hash(dayOfWeek, hour, minute, second, millisecond);
    }

    @Override
    public int compareTo(Time o) {
        long difference = getTimeInMillis() - o.getTimeInMillis();

        if (difference < 0) return -1;
        else if (difference > 0) return 1;
        else return 0;
    }

    // (PM).
    public String getTimeOfDayInString(Context context, boolean is24HourFormat) {
        return is24HourFormat ? "" : (isPM() ? context.getString(R.string.pm) : context.getString(R.string.am));
    }

    public void setHourDependingOnTimeOfDay(int hour, boolean is24HourFormat) {
        if (is24HourFormat) this.hour = hour;
        else if (isPM())
            if (hour == 12) this.hour = hour;
            else this.hour = hour + 12;
        else if (hour == 12) this.hour = 0;
        else this.hour = hour;
    }

    public int getHourDependingOnTimeOfDay(boolean is24HourFormat) {
        if (is24HourFormat) return hour;
        else if (isPM())
            if (hour == 12) return hour;
            else return hour - 12;
        else if (hour == 0) return 12;
        else return hour;
    }

    // 10:00.
    public String getTimeInString1(boolean is24HourFormat) {
        return String.format(Locale.getDefault(), "%02d:%02d", getHourDependingOnTimeOfDay(is24HourFormat), minute);
    }

    // 10:00( PM).
    public String getTimeInString2(Context context, boolean is24HourFormat) {
        String timeOfDayInString = getTimeOfDayInString(context, is24HourFormat);
        return getTimeInString1(is24HourFormat) + (timeOfDayInString.isEmpty() ? "" : " " + timeOfDayInString);
    }

    // Mn 10:00( PM).
    public String getTimeInString3(Context context, boolean is24HourFormat) {
        StringBuilder timeInString = new StringBuilder();

        if (dayOfWeek == 0) timeInString.append(context.getString(R.string.monday_shortcut)).append(" ");
        else if (dayOfWeek == 1) timeInString.append(context.getString(R.string.tuesday_shortcut)).append(" ");
        else if (dayOfWeek == 2) timeInString.append(context.getString(R.string.wednesday_shortcut)).append(" ");
        else if (dayOfWeek == 3) timeInString.append(context.getString(R.string.thursday_shortcut)).append(" ");
        else if (dayOfWeek == 4) timeInString.append(context.getString(R.string.friday_shortcut)).append(" ");
        else if (dayOfWeek == 5) timeInString.append(context.getString(R.string.saturday_shortcut)).append(" ");
        else if (dayOfWeek == 6) timeInString.append(context.getString(R.string.sunday_shortcut)).append(" ");

        timeInString.append(getTimeInString2(context, is24HourFormat));

        return timeInString.toString();
    }

    // 10:00:00.
    public String getTimeInString4() {
        return String.format(Locale.getDefault(), "%02d:%02d:%02d", hour, minute, second);
    }

    // 10:00:00 (with ceil rounding to seconds).
    public String getTimeInString5() {
        Time time = new Time(this);

        time.roundToSecondsByCeil();

        return String.format(Locale.getDefault(), "%02d:%02d:%02d", time.hour, time.minute, time.second);
    }

    // 10:00:00.00.
    public String getTimeInString6() {
        return String.format(Locale.getDefault(), "%02d:%02d:%02d.%02d", hour, minute, second, millisecond / 10);
    }

    // 1 d 1 h 1 min 1 sec.
    public String getTimeInString7(Context context) {
        return getTimeInString(context, false);
    }

    // Now | In 1 d 1 h 1 min 1 sec.
    public String getTimeInString8(Context context) {
        String timeInString = getTimeInString(context, true);
        return timeInString.isEmpty() ? context.getString(R.string.now) : context.getString(R.string.in) + " " + timeInString;
    }

    // Never | 1 d 1 h 1 min 1 sec.
    public String getTimeInString9(Context context) {
        String timeInString = getTimeInString(context, true);
        return timeInString.isEmpty() ? context.getString(R.string.never) : timeInString;
    }

    private String getTimeInString(Context context, boolean canStringBeEmpty) {
        String timeInString = dayOfWeek == 0 ? "" : StringHelper.getIntegerInString(dayOfWeek) + " " + context.getString(R.string.day_shortcut);
        String hours = hour == 0 ? "" : StringHelper.getIntegerInString(hour) + " " + context.getString(R.string.hour_shortcut);
        timeInString += hours.isEmpty() ? "" : timeInString.isEmpty() ? hours : " " + hours;
        String minutes = minute == 0 ? "" : StringHelper.getIntegerInString(minute) + " " + context.getString(R.string.minute_shortcut);
        timeInString += minutes.isEmpty() ? "" : timeInString.isEmpty() ? minutes : " " + minutes;
        String seconds = canStringBeEmpty
                ? (second == 0 ? "" : StringHelper.getIntegerInString(second) + " " + context.getString(R.string.second_shortcut))
                : (second == 0
                ? (timeInString.isEmpty() ? StringHelper.getIntegerInString(second) + " " + context.getString(R.string.second_shortcut) : "")
                : (StringHelper.getIntegerInString(second) + " " + context.getString(R.string.second_shortcut)));
        timeInString += seconds.isEmpty() ? "" : timeInString.isEmpty() ? seconds : " " + seconds;
        return timeInString;
    }

    public void roundToSecondsByCeil() {
        if (millisecond != 0) {
            millisecond = 0;
            if (second + 1 >= 60) {
                second = 0;
                if (minute + 1 >= 60) {
                    minute = 0;
                    hour++;
                } else minute++;
            } else second++;
        }
    }
}