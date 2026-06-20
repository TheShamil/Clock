package com.example.clock.helpers.file_helpers;

import android.content.Context;

import com.example.clock.others.others.Flag;
import com.example.clock.others.others.Time;
import com.example.clock.others.others.default_settings.DefaultAlarmSettings;
import com.example.clock.others.others.default_settings.DefaultMainSettings;
import com.example.clock.others.others.default_settings.DefaultTimerSettings;
import com.example.clock.others.others.ringtones.ringtones.TimerRingtone;
import com.example.clock.others.others.ringtones.ringtones.WeatherRingtone;
import com.example.clock.others.others.repeats.Repeat;
import com.example.clock.others.others.time_objects.Alarm;
import com.example.clock.others.others.time_objects.history.HistoryObject;
import com.example.clock.others.others.time_objects.Stopwatch;
import com.example.clock.others.others.time_objects.Timer;
import com.example.clock.others.others.time_objects.time_object_settings.AlarmSettings;
import com.example.clock.others.others.time_objects.time_object_settings.TimerSettings;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.ArrayList;
import java.util.concurrent.locks.ReentrantLock;

public class FileHelper {
    private static final String DEFAULT_MAIN_SETTINGS_FILE_NAME = "default_main_settings.dat",
            DEFAULT_ALARM_SETTINGS_FILE_NAME = "default_alarm_settings.dat",
            DEFAULT_TIMER_SETTINGS_FILE_NAME = "default_timer_settings.dat",
            HISTORY_FILE_NAME = "history.dat",
            ALARMS_FILE_NAME = "alarms.dat",
            ALARM_TRASH_FILE_NAME = "alarm_trash.dat",
            STOPWATCH_FILE_NAME = "stopwatch.dat",
            FLAGS_FILE_NAME = "flags.dat",
            TIMER_FILE_NAME = "timer.dat";

    private static final ReentrantLock stopwatchLock = new ReentrantLock(), timerLock = new ReentrantLock();

    public static void saveDefaultMainSettings(Context context, DefaultMainSettings defaultMainSettings) {
        try (ObjectOutputStream oos = new ObjectOutputStream(context.openFileOutput(DEFAULT_MAIN_SETTINGS_FILE_NAME, Context.MODE_PRIVATE))) {
            oos.writeObject(defaultMainSettings);
        } catch (IOException ignored) {
        }
    }

    public static DefaultMainSettings getDefaultMainSettings(Context context) {
        try (ObjectInputStream ois = new ObjectInputStream(context.openFileInput(DEFAULT_MAIN_SETTINGS_FILE_NAME))) {
            return (DefaultMainSettings) ois.readObject();
        } catch (IOException | ClassNotFoundException ex) {
            return new DefaultMainSettings(true, true);
        }
    }

    public static void saveDefaultAlarmSettings(Context context, DefaultAlarmSettings defaultAlarmSettings) {
        try (ObjectOutputStream oos = new ObjectOutputStream(context.openFileOutput(DEFAULT_ALARM_SETTINGS_FILE_NAME, Context.MODE_PRIVATE))) {
            oos.writeObject(defaultAlarmSettings);
        } catch (IOException ignored) {
        }
    }

    public static DefaultAlarmSettings getDefaultAlarmSettings(Context context) {
        try (ObjectInputStream ois = new ObjectInputStream(context.openFileInput(DEFAULT_ALARM_SETTINGS_FILE_NAME))) {
            return (DefaultAlarmSettings) ois.readObject();
        } catch (IOException | ClassNotFoundException ex) {
            return new DefaultAlarmSettings(true, new Time(0, 1, 0, 0, 0),
                    new Time(0, 0, 10, 0, 0), new Time(0, 0, 0, 20, 0),
                    new Time(0, 0, 10, 0, 0), 3, new AlarmSettings(null,
                    new WeatherRingtone(), Repeat.getOnce(), "", true, false));
        }
    }

    public static void saveDefaultTimerSettings(Context context, DefaultTimerSettings defaultTimerSettings) {
        try (ObjectOutputStream oos = new ObjectOutputStream(context.openFileOutput(DEFAULT_TIMER_SETTINGS_FILE_NAME, Context.MODE_PRIVATE))) {
            oos.writeObject(defaultTimerSettings);
        } catch (IOException ignored) {
        }
    }

    public static synchronized DefaultTimerSettings getDefaultTimerSettings(Context context) {
        try (ObjectInputStream ois = new ObjectInputStream(context.openFileInput(DEFAULT_TIMER_SETTINGS_FILE_NAME))) {
            return (DefaultTimerSettings) ois.readObject();
        } catch (IOException | ClassNotFoundException ex) {
            return new DefaultTimerSettings(new Time(0, 0, 5, 0, 0), new Time(),
                    new TimerSettings(null, new TimerRingtone(), true));
        }
    }

    public static void saveHistory(Context context, ArrayList<HistoryObject> history) {
        try (ObjectOutputStream oos = new ObjectOutputStream(context.openFileOutput(HISTORY_FILE_NAME, Context.MODE_PRIVATE))) {
            oos.writeObject(history);
        } catch (IOException ignored) {
        }
    }

    @SuppressWarnings("unchecked")
    public static ArrayList<HistoryObject> getHistory(Context context) {
        try (ObjectInputStream ois = new ObjectInputStream(context.openFileInput(HISTORY_FILE_NAME))) {
            return (ArrayList<HistoryObject>) ois.readObject();
        } catch (IOException | ClassNotFoundException ex) {
            return null;
        }
    }

    public static void saveAlarms(Context context, ArrayList<Alarm> alarms) {
        try (ObjectOutputStream oos = new ObjectOutputStream(context.openFileOutput(ALARMS_FILE_NAME, Context.MODE_PRIVATE))) {
            oos.writeObject(alarms);
        } catch (IOException ignored) {
        }
    }

    @SuppressWarnings("unchecked")
    public static ArrayList<Alarm> getAlarms(Context context) {
        try (ObjectInputStream ois = new ObjectInputStream(context.openFileInput(ALARMS_FILE_NAME))) {
            return (ArrayList<Alarm>) ois.readObject();
        } catch (IOException | ClassNotFoundException ex) {
            return null;
        }
    }

    public static void saveAlarmTrash(Context context, ArrayList<AlarmSettings> alarmsTrash) {
        try (ObjectOutputStream oos = new ObjectOutputStream(context.openFileOutput(ALARM_TRASH_FILE_NAME, Context.MODE_PRIVATE))) {
            oos.writeObject(alarmsTrash);
        } catch (IOException ignored) {
        }
    }

    @SuppressWarnings("unchecked")
    public static ArrayList<AlarmSettings> getAlarmTrash(Context context) {
        try (ObjectInputStream ois = new ObjectInputStream(context.openFileInput(ALARM_TRASH_FILE_NAME))) {
            return (ArrayList<AlarmSettings>) ois.readObject();
        } catch (IOException | ClassNotFoundException ex) {
            return null;
        }
    }

    public static void saveStopwatch(Context context, Stopwatch stopwatch) {
        try (ObjectOutputStream oos = new ObjectOutputStream(context.openFileOutput(STOPWATCH_FILE_NAME, Context.MODE_PRIVATE))) {
            oos.writeObject(stopwatch);
        } catch (IOException ignored) {
        }
    }

    public static synchronized Stopwatch getStopwatch(Context context, boolean unlockImmediatelyUponReceipt) {
        stopwatchLock.lock();
        Stopwatch stopwatch = null;
        try (ObjectInputStream ois = new ObjectInputStream(context.openFileInput(STOPWATCH_FILE_NAME))) {
            stopwatch = (Stopwatch) ois.readObject();
        } catch (IOException | ClassNotFoundException ignored) {
        } finally {
            if (stopwatch == null || unlockImmediatelyUponReceipt) unlockStopwatchLock();
        }
        return stopwatch;
    }

    public static void unlockStopwatchLock() {
        stopwatchLock.unlock();
    }

    public static void saveFlags(Context context, ArrayList<Flag> flags) {
        try (ObjectOutputStream oos = new ObjectOutputStream(context.openFileOutput(FLAGS_FILE_NAME, Context.MODE_PRIVATE))) {
            oos.writeObject(flags);
        } catch (IOException ignored) {
        }
    }

    @SuppressWarnings("unchecked")
    public static ArrayList<Flag> getFlags(Context context) {
        try (ObjectInputStream ois = new ObjectInputStream(context.openFileInput(FLAGS_FILE_NAME))) {
            return (ArrayList<Flag>) ois.readObject();
        } catch (IOException | ClassNotFoundException ex) {
            return null;
        }
    }

    public static void saveTimer(Context context, Timer timer) {
        try (ObjectOutputStream oos = new ObjectOutputStream(context.openFileOutput(TIMER_FILE_NAME, Context.MODE_PRIVATE))) {
            oos.writeObject(timer);
        } catch (IOException ignored) {
        }
    }

    public static synchronized Timer getTimer(Context context, boolean unlockImmediatelyUponReceipt) {
        timerLock.lock();
        Timer timer = null;
        try (ObjectInputStream ois = new ObjectInputStream(context.openFileInput(TIMER_FILE_NAME))) {
            timer = (Timer) ois.readObject();
        } catch (IOException | ClassNotFoundException ignored) {
        } finally {
            if (timer == null || unlockImmediatelyUponReceipt) unlockTimerLock();
        }
        return timer;
    }

    public static void unlockTimerLock() {
        timerLock.unlock();
    }
}