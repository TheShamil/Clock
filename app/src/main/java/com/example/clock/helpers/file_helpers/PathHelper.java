package com.example.clock.helpers.file_helpers;

import android.content.Context;
import android.database.Cursor;
import android.net.Uri;
import android.provider.MediaStore;

public class PathHelper {
    public static String getPath(Context context, Uri uri) {
        String path;
        String[] projection = {MediaStore.Files.FileColumns.DATA};
        Cursor cursor = context.getContentResolver().query(uri, projection, null, null, null);

        if (cursor == null) path = uri.getPath();
        else {
            cursor.moveToFirst();
            path = cursor.getString(cursor.getColumnIndexOrThrow(projection[0]));
            cursor.close();
        }

        return path == null || path.isEmpty() ? uri.getPath() : path;
    }
}