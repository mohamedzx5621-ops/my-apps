package com.example.starter;

/** Pure decision logic for the reader's gestures, kept free of Android types so it can be
 *  exercised by a plain JVM test. RTL convention: a leftward drag goes to the next page. */
public class Swipe {
    public static final int NONE = 0, NEXT = 1, PREV = -1;

    /** @param dx finger travel on X (negative = leftward), dy travel on Y, minPx the drag threshold */
    public static int decide(float dx, float dy, long dt, int minPx) {
        if (Math.abs(dx) < minPx) return NONE;
        if (Math.abs(dx) < Math.abs(dy) * 1.3f) return NONE;   // mostly vertical: leave it alone
        return dx > 0 ? NEXT : PREV;
    }

    public static boolean isTap(float dx, float dy, long dt, int maxPx) {
        return Math.abs(dx) < maxPx && Math.abs(dy) < maxPx && dt < 500;
    }
}
