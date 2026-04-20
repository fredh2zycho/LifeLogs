package com.redlab.lifelogs;

import android.content.Context;
import android.database.Cursor;
import android.net.Uri;
import android.provider.MediaStore;

public class MediaUtils {
    public static String getRealPathFromUri(Context context, Uri uri) {
        if (uri == null) return null;
        String[] proj = {MediaStore.MediaColumns.DATA};
        try (Cursor c = context.getContentResolver().query(uri, proj, null, null, null)) {
            if (c != null && c.moveToFirst()) {
                String path = c.getString(c.getColumnIndexOrThrow(MediaStore.MediaColumns.DATA));
                if (path != null && !path.isEmpty()) return path;
            }
        } catch (Exception ignored) {}
        return uri.getPath();
    }
}
