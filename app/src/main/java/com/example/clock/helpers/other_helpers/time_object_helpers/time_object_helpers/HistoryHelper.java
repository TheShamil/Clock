package com.example.clock.helpers.other_helpers.time_object_helpers.time_object_helpers;

import android.content.Context;

import com.example.clock.helpers.file_helpers.FileHelper;
import com.example.clock.others.others.time_objects.history.HistoryObject;

import java.util.ArrayList;

public class HistoryHelper {
    public static final int MAX_COUNT_OF_HISTORY_OBJECTS = 99;

    public static boolean saveObjectInHistory(Context context, HistoryObject historyObject) {
        if (FileHelper.getDefaultMainSettings(context).isSavingHistory) {
            ArrayList<HistoryObject> history = FileHelper.getHistory(context);
            if (history == null) history = new ArrayList<>();

            history.add(0, historyObject);
            if (history.size() == MAX_COUNT_OF_HISTORY_OBJECTS + 1) history.remove(history.size() - 1);

            FileHelper.saveHistory(context, history);
            return true;
        } else return false;
    }
}