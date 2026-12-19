package com.example.starter;
import android.content.Context;
import android.view.MotionEvent;
import android.view.VelocityTracker;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.widget.FrameLayout;

/** The reading area. It owns the horizontal gesture and the animated turn: the page under the
 *  finger follows the finger, the incoming page comes in from the far edge, and on release the
 *  turn either finishes or springs back with a decelerating curve. One gesture moves one page.
 *  Direction follows a right-bound book: a rightward drag goes to the next page, which comes in
 *  from the left while the current page leaves to the right. */
public class Pager extends FrameLayout {
    public interface Listener {
        /** the view that already holds the neighbour page in that direction, or null when there is
         *  none. It must come back fully rendered: nothing is built during the gesture. */
        View pageFor(int dir);
        void onCommit(int dir);
        void onCancel();
        void onTap();
    }

    Listener listener; View front, back; float backRest;
    int minPx = 60, tapPx = 18;
    float x0, y0; long t0;
    boolean dragging; int dir;
    float widthPx = 1f;
    VelocityTracker vt;
    android.animation.ValueAnimator anim;

    public Pager(Context c) { super(c); }
    public void setViews(View f) { front = f; }
    public void setListener(Listener l) { listener = l; }
    public void setThresholds(int min, int tap) { minPx = min; tapPx = tap; }

    @Override public boolean onInterceptTouchEvent(MotionEvent e) {
        // the page has no interactive children: the pager takes every event, so nothing downstream
        // can swallow a horizontal drag
        return true;
    }

    @Override public boolean onTouchEvent(MotionEvent e) {
        if (listener == null || front == null) return true;
        widthPx = Math.max(1f, getWidth());
        switch (e.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                if (anim != null && anim.isRunning()) anim.end();
                x0 = e.getX(); y0 = e.getY(); t0 = System.currentTimeMillis();
                dragging = false; dir = 0;
                if (vt == null) vt = VelocityTracker.obtain();
                vt.clear();
                vt.addMovement(e);
                return true;
            case MotionEvent.ACTION_MOVE: {
                if (vt != null) vt.addMovement(e);
                float dx = e.getX() - x0, dy = e.getY() - y0;
                if (!dragging && Math.abs(dx) > minPx * 0.5f && Math.abs(dx) > Math.abs(dy) * 1.3f) {
                    int d = dx > 0 ? Swipe.NEXT : Swipe.PREV;   // rightward drag goes forward
                    View incoming = listener.pageFor(d);
                    dragging = true;
                    dir = incoming == null ? 0 : d;   // no page that way: rubber band only
                    if (incoming != null) {
                        back = incoming;
                        backRest = dir > 0 ? -widthPx : widthPx;
                        back.setTranslationX(backRest);
                    }
                }
                if (dragging) {
                    float d = e.getX() - x0;
                    if (dir == 0) d *= 0.30f;
                    apply(d);
                }
                return true;
            }
            case MotionEvent.ACTION_UP: {
                float dx = e.getX() - x0, dy = e.getY() - y0;
                long dt = Math.max(1, System.currentTimeMillis() - t0);
                float v = 0f;
                if (vt != null) { vt.addMovement(e); vt.computeCurrentVelocity(1000); v = vt.getXVelocity(); }
                if (dragging) {
                    boolean go = dir != 0 && Turn.commit(dx, v, widthPx, dir);
                    settle(go ? dir : 0, dx);
                } else if (Swipe.isTap(dx, dy, dt, tapPx)) {
                    listener.onTap();
                }
                dragging = false; dir = 0;
                return true;
            }
            case MotionEvent.ACTION_CANCEL:
                if (dragging) settle(0, 0f);
                dragging = false; dir = 0;
                return true;
        }
        return true;
    }

    /** Called by the nav buttons so a button turn looks exactly like a swipe turn. */
    public void animateTurn(int d) {
        if (listener == null || front == null) return;
        if (anim != null && anim.isRunning()) return;
        View incoming = listener.pageFor(d);
        if (incoming == null) return;
        dir = d;
        back = incoming;
        backRest = d > 0 ? -widthPx : widthPx;
        back.setTranslationX(backRest);
        settle(d, 0f);
    }

    void apply(float dx) {
        front.setTranslationX(dx);
        if (back != null) back.setTranslationX(dx + backRest);
    }

    void settle(final int commit, float from) {
        final float target = commit == 0 ? 0f : (commit > 0 ? widthPx : -widthPx);
        final int movingDir = commit != 0 ? commit : dir;
        if (movingDir != 0) dir = movingDir;
        anim = android.animation.ValueAnimator.ofFloat(from, target);
        anim.setDuration(Turn.DURATION_MS);
        anim.setInterpolator(new DecelerateInterpolator(Turn.EASE_FACTOR));
        anim.addUpdateListener(new android.animation.ValueAnimator.AnimatorUpdateListener() {
            public void onAnimationUpdate(android.animation.ValueAnimator a) {
                apply(((Float) a.getAnimatedValue()).floatValue());
            }
        });
        anim.addListener(new android.animation.AnimatorListenerAdapter() {
            @Override public void onAnimationEnd(android.animation.Animator a) {
                if (commit != 0) listener.onCommit(commit); else listener.onCancel();
                front.setTranslationX(0f);
                // the incoming page is never hidden: it stays parked off-screen, already laid out and
                // painted, so the first frame of the next turn already has real text
                if (back != null) back.setTranslationX(backRest);
                back = null;
                dir = 0;
            }
        });
        anim.start();
    }
}
