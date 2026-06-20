package com.example.clock.others.others.repeats;

import android.content.Context;

import com.example.clock.R;

import java.io.Serializable;

public enum DayOfWeek implements Serializable {
    MONDAY {
        @Override
        public String getInString(Context context) {
            return context.getString(R.string.monday_shortcut);
        }
    }, TUESDAY {
        @Override
        public String getInString(Context context) {
            return context.getString(R.string.tuesday_shortcut);
        }
    }, WEDNESDAY {
        @Override
        public String getInString(Context context) {
            return context.getString(R.string.wednesday_shortcut);
        }
    }, THURSDAY {
        @Override
        public String getInString(Context context) {
            return context.getString(R.string.thursday_shortcut);
        }
    }, FRIDAY {
        @Override
        public String getInString(Context context) {
            return context.getString(R.string.friday_shortcut);
        }
    }, SATURDAY {
        @Override
        public String getInString(Context context) {
            return context.getString(R.string.saturday_shortcut);
        }
    }, SUNDAY {
        @Override
        public String getInString(Context context) {
            return context.getString(R.string.sunday_shortcut);
        }
    };

    public abstract String getInString(Context context);
}