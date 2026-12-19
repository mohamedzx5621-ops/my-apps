package com.example.starter;

import android.app.Activity;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.TextView;
import java.util.ArrayList;

/** شاشة القراءة: نص الكتاب يُقسَّم إلى صفحات بحجم الشاشة، وكل صفحة تتحرك مع الإصبع. */
public class ReaderActivity extends Activity {
    Book bk;
    Pager area;
    TextView head, body, next, prev;          // body = الصفحة الحالية، next/prev = الجيران
    final ArrayList<Integer> starts = new ArrayList<Integer>();
    int cur = 0, perPage = 600, areaW = 0, areaH = 0;
    int nextIdx = -1, prevIdx = -1;
    boolean chrome = true;

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        int bookId = getIntent().getIntExtra("book", 1);
        android.widget.LinearLayout root = new android.widget.LinearLayout(this);
        root.setOrientation(android.widget.LinearLayout.VERTICAL);
        root.setBackgroundColor(0xFFF7F5F0);

        head = new TextView(this);
        head.setTextSize(15); head.setTextColor(0xFFFFFFFF); head.setBackgroundColor(0xFF124559);
        head.setPadding(28, 30, 28, 30);
        root.addView(head);

        area = new Pager(this);
        body = page(); next = page(); prev = page();
        area.addView(body, new FrameLayout.LayoutParams(-1, -1));
        area.addView(next, new FrameLayout.LayoutParams(-1, -1));
        area.addView(prev, new FrameLayout.LayoutParams(-1, -1));
        area.setViews(body);
        area.setThresholds(dp(45), dp(14));
        area.setListener(new Pager.Listener() {
            public View pageFor(int dir) { return neighbour(dir); }
            public void onCommit(int dir) { commit(dir); }
            public void onCancel() { park(); }
            public void onTap() { toggleChrome(); }
        });
        root.addView(area, new android.widget.LinearLayout.LayoutParams(-1, 0, 1));
        setContentView(root);

        try {
            bk = Book.load(Store.open(this), bookId);
            if (bk.text.length() == 0) { body.setText("مفيش نص في الكتاب ده."); return; }
        } catch (Exception e) { body.setText("تعذّر فتح البيانات: " + e); return; }

        area.post(new Runnable() { public void run() { layoutThenPaginate(); } });
    }

    TextView page() {
        TextView v = new TextView(this);
        v.setTextSize(20); v.setTextColor(0xFF22302F);
        v.setLineSpacing(0, 1.5f);
        v.setIncludeFontPadding(false);
        v.setPadding(dp(16), dp(12), dp(16), dp(8));
        GradientDrawable g = new GradientDrawable();
        g.setColor(0xFFF7F5F0); g.setCornerRadius(dp(6));
        g.setStroke(Math.max(1, dp(1)), 0x22000000);
        v.setBackground(g);
        return v;
    }

    int dp(int v) { return Math.round(v * getResources().getDisplayMetrics().density); }

    void layoutThenPaginate() {
        areaW = body.getWidth() - body.getPaddingLeft() - body.getPaddingRight();
        areaH = body.getHeight() - body.getPaddingTop() - body.getPaddingBottom();
        if (areaW <= 0 || areaH <= 0) { area.postDelayed(new Runnable() { public void run() { layoutThenPaginate(); } }, 60); return; }
        measureBudget();
        buildStarts();
        cur = 0;
        show();
    }

    /** كم حرفًا يسع الشاشة: قياس عيّنة ثم ٩٠٪ منها احتياطًا. */
    void measureBudget() {
        int probe = Math.min(bk.text.length(), 3000);
        android.text.StaticLayout sl = android.text.StaticLayout.Builder
            .obtain(bk.text.subSequence(0, probe), 0, probe, body.getPaint(), areaW)
            .setLineSpacing(0f, 1.5f).setIncludePad(false).build();
        int linesFit = 0;
        for (int i = 0; i < sl.getLineCount(); i++) if (sl.getLineBottom(i) <= areaH) linesFit++;
        double perLine = probe / (double) Math.max(1, sl.getLineCount());
        perPage = (int) (perLine * Math.max(1, linesFit) * 0.90);
        if (perPage < 200) perPage = 200;
    }

    int nextOffset(int start) {
        int len = bk.text.length();
        if (start >= len) return len;
        int end = Math.min(len, start + perPage);
        int floor = start + Math.max(60, perPage / 3);
        while (end > floor && end < len && !Character.isWhitespace(bk.text.charAt(end))) end--;
        if (end <= start) end = Math.min(len, start + 200);
        return end;
    }

    void buildStarts() {
        starts.clear();
        int o = 0, guard = 0, len = bk.text.length();
        while (o < len && guard++ < 200000) { starts.add(o); o = nextOffset(o); }
        if (starts.isEmpty()) starts.add(0);
    }

    CharSequence pageText(int idx) {
        int s = starts.get(Math.max(0, Math.min(idx, starts.size() - 1)));
        int e = (idx + 1 < starts.size()) ? starts.get(idx + 1) : bk.text.length();
        return bk.text.subSequence(s, e);
    }

    View neighbour(int dir) {
        int target = cur + dir;
        if (target < 0 || target >= starts.size()) return null;
        TextView v = dir > 0 ? next : prev;
        int have = dir > 0 ? nextIdx : prevIdx;
        if (have != target) { v.setText(pageText(target)); if (dir > 0) nextIdx = target; else prevIdx = target; }
        park();
        return v;
    }

    void park() {
        int w = area.getWidth();
        if (w <= 0) return;
        next.setTranslationX(-w);
        prev.setTranslationX(w);
    }

    void commit(int dir) {
        int target = cur + dir;
        if (target < 0 || target >= starts.size()) return;
        TextView arrived = dir > 0 ? next : prev;
        cur = target;
        body.setText(arrived.getText());
        show();
    }

    void show() {
        body.setText(pageText(cur));
        head.setText(bk.title + "  ·  صفحة " + (cur + 1) + " من " + starts.size());
        nextIdx = -1; prevIdx = -1;
        body.post(new Runnable() { public void run() {
            if (cur + 1 < starts.size()) { next.setText(pageText(cur + 1)); nextIdx = cur + 1; }
            if (cur - 1 >= 0) { prev.setText(pageText(cur - 1)); prevIdx = cur - 1; }
            park();
        } });
    }

    void toggleChrome() {
        chrome = !chrome;
        head.setVisibility(chrome ? View.VISIBLE : View.INVISIBLE);
    }
}
