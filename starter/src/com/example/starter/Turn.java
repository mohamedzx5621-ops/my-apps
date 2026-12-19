package com.example.starter;

/** Pure physics for the page turn: the easing curve and the decision whether a released drag
 *  finishes the turn or springs back. Kept free of Android types so a plain JVM test can run it. */
public class Turn {
    public static final int DURATION_MS = 240;
    public static final float EASE_FACTOR = 1.6f;      // same as DecelerateInterpolator(1.6f)
    public static final float COMMIT_FRACTION = 0.22f; // share of the width that commits the turn
    public static final float FLICK_VELOCITY = 700f;   // px per second that counts as a flick

    /** DecelerateInterpolator(f) is 1 - (1-t)^(2f); mirrored here so the curve is testable. */
    public static float ease(float t) {
        if (t <= 0f) return 0f;
        if (t >= 1f) return 1f;
        return 1f - (float) Math.pow(1f - t, 2f * EASE_FACTOR);
    }

    /** True when the released drag should finish the turn instead of springing back.
     *  dir is Swipe.NEXT (finger right) or Swipe.PREV (finger left); never more than one page. */
    public static boolean commit(float dx, float velocity, float width, int dir) {
        if (dir == 0) return false;
        if (Math.abs(dx) >= width * COMMIT_FRACTION) return true;
        // a right-bound book: the next page is reached by a rightward drag
        if (dir > 0) return velocity >= FLICK_VELOCITY;
        return velocity <= -FLICK_VELOCITY;
    }
}
