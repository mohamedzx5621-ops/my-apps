package com.example.starter;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

/** يفتح قاعدة البيانات: ينسخها مرة واحدة من assets إلى مجلد التطبيق ثم يفتحها للقراءة. */
public class Store {
    static SQLiteDatabase db;

    public static synchronized SQLiteDatabase open(Context c) throws IOException {
        if (db != null && db.isOpen()) return db;
        File f = new File(c.getFilesDir(), "books.db");
        if (!f.exists() || f.length() < 1024) {
            File tmp = new File(c.getFilesDir(), "books.db.tmp");
            try (InputStream in = c.getAssets().open("books.db");
                 OutputStream out = new FileOutputStream(tmp)) {
                byte[] b = new byte[65536]; int n;
                while ((n = in.read(b)) > 0) out.write(b, 0, n);
            }
            f.delete(); tmp.renameTo(f);
        }
        db = SQLiteDatabase.openDatabase(f.getPath(), null, SQLiteDatabase.OPEN_READONLY);
        return db;
    }

    public static void close() { try { if (db != null && db.isOpen()) db.close(); } catch (Exception ignored) { } db = null; }
}
