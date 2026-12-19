package com.example.starter;

import android.app.Activity;
import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;
import java.util.ArrayList;

/** قائمة الكتب. */
public class MainActivity extends Activity {
    final ArrayList<Integer> ids = new ArrayList<Integer>();

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(0xFFF7F5F0);
        TextView head = new TextView(this);
        head.setText("مشروع البداية");
        head.setTextSize(22); head.setTextColor(0xFFFFFFFF); head.setBackgroundColor(0xFF124559);
        head.setGravity(Gravity.CENTER_VERTICAL | Gravity.RIGHT);
        head.setPadding(28, 34, 28, 34);
        root.addView(head);
        ListView list = new ListView(this);
        list.setDivider(null);
        root.addView(list, new LinearLayout.LayoutParams(-1, 0, 1));
        setContentView(root);

        final ArrayList<String> titles = new ArrayList<String>();
        try {
            SQLiteDatabase db = Store.open(this);
            Cursor c = db.rawQuery("SELECT id,title FROM books ORDER BY id", null);
            while (c.moveToNext()) { ids.add(c.getInt(0)); titles.add(c.getString(1)); }
            c.close();
        } catch (Exception e) { titles.add("تعذّر فتح البيانات"); }

        list.setAdapter(new ArrayAdapter<String>(this, android.R.layout.simple_list_item_1, titles));
        list.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            public void onItemClick(AdapterView<?> a, View v, int p, long id) {
                Intent i = new Intent(MainActivity.this, ReaderActivity.class);
                i.putExtra("book", ids.get(p));
                startActivity(i);
            }
        });
    }
}
