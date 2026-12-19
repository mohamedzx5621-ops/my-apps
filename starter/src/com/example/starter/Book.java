package com.example.starter;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import java.util.ArrayList;

/** كتاب واحد كنص متصل، مع خريطة ترجع لكل صفحة مطبوعة. */
public class Book {
    public int id; public String title = ""; public String text = "";
    public int[] starts;   // بداية كل صفحة مطبوعة داخل النص

    public static Book load(SQLiteDatabase db, int bookId) {
        Book b = new Book();
        b.id = bookId;
        Cursor c1 = db.rawQuery("SELECT title FROM books WHERE id=?", new String[]{"" + bookId});
        if (c1.moveToFirst()) b.title = c1.getString(0);
        c1.close();
        ArrayList<String> pages = new ArrayList<String>();
        Cursor c2 = db.rawQuery("SELECT text FROM pages WHERE book=? ORDER BY pg", new String[]{"" + bookId});
        while (c2.moveToNext()) pages.add(c2.getString(0) == null ? "" : c2.getString(0));
        c2.close();
        StringBuilder sb = new StringBuilder(1 << 16);
        b.starts = new int[pages.size()];
        for (int i = 0; i < pages.size(); i++) {
            if (sb.length() > 0) sb.append("\n\n");
            b.starts[i] = sb.length();
            sb.append(pages.get(i).trim());
        }
        b.text = sb.toString();
        return b;
    }
}
