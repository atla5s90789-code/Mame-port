package org.mamedev.mame;

import android.app.Activity;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.FrameLayout;

import org.libsdl.app.SDLActivity;

/** Tombol layar sentuh yang mengirim tombol keyboard bawaan MAME untuk pemain 1. */
final class TouchControls {
    private TouchControls() {}

    static void attach(Activity activity, ViewGroup parent) {
        FrameLayout layer = new FrameLayout(activity);
        int left = Gravity.BOTTOM | Gravity.LEFT;
        int right = Gravity.BOTTOM | Gravity.RIGHT;
        // label, tombol, posisi, jarak samping (dp), jarak bawah atau atas (dp)
        add(activity, layer, "▲", KeyEvent.KEYCODE_DPAD_UP, left, 72, 136);
        add(activity, layer, "▼", KeyEvent.KEYCODE_DPAD_DOWN, left, 72, 8);
        add(activity, layer, "◀", KeyEvent.KEYCODE_DPAD_LEFT, left, 8, 72);
        add(activity, layer, "▶", KeyEvent.KEYCODE_DPAD_RIGHT, left, 136, 72);
        add(activity, layer, "A", KeyEvent.KEYCODE_CTRL_LEFT, right, 136, 40);
        add(activity, layer, "B", KeyEvent.KEYCODE_ALT_LEFT, right, 72, 8);
        add(activity, layer, "C", KeyEvent.KEYCODE_SPACE, right, 8, 72);
        add(activity, layer, "D", KeyEvent.KEYCODE_SHIFT_LEFT, right, 72, 104);
        add(activity, layer, "COIN", KeyEvent.KEYCODE_5, Gravity.TOP | Gravity.LEFT, 8, 8);
        add(activity, layer, "START", KeyEvent.KEYCODE_1, Gravity.TOP | Gravity.RIGHT, 8, 8);
        parent.addView(layer, new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
    }

    private static void add(Activity activity, FrameLayout layer, String label,
                            final int key, int gravity, int side, int edge) {
        float dp = activity.getResources().getDisplayMetrics().density;
        Button button = new Button(activity);
        button.setText(label);
        button.setAlpha(0.45f);
        button.setFocusable(false);
        button.setPadding(0, 0, 0, 0);
        button.setOnTouchListener(new View.OnTouchListener() {
            @Override public boolean onTouch(View v, MotionEvent event) {
                switch (event.getActionMasked()) {
                    case MotionEvent.ACTION_DOWN:
                        SDLActivity.onNativeKeyDown(key);
                        v.setPressed(true);
                        break;
                    case MotionEvent.ACTION_UP:
                    case MotionEvent.ACTION_CANCEL:
                        SDLActivity.onNativeKeyUp(key);
                        v.setPressed(false);
                        break;
                    default:
                        break;
                }
                return true;
            }
        });
        FrameLayout.LayoutParams params =
                new FrameLayout.LayoutParams((int) (64 * dp), (int) (64 * dp), gravity);
        int x = (int) (side * dp);
        int y = (int) (edge * dp);
        params.setMargins(x, y, x, y);
        layer.addView(button, params);
    }
}
