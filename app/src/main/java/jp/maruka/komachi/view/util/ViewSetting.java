package jp.maruka.komachi.view.util;

import android.app.Activity;
import android.content.Context;
import android.graphics.Insets;
import android.graphics.Rect;
import android.os.Build;
import android.util.DisplayMetrics;
import android.view.DisplayCutout;
import android.view.View;
import android.view.WindowInsets;
import android.view.WindowManager;
import android.view.WindowMetrics;

public class ViewSetting {

    public static void setBackground(View v, int resId) {
        int bottom = v.getPaddingBottom();
        int top = v.getPaddingTop();
        int right = v.getPaddingRight();
        int left = v.getPaddingLeft();
        v.setBackgroundResource(resId);
        v.setPadding(left, top, right, bottom);
    }

    public static int getPixcelFromDip(Context context, int dip) {
        float density = context.getResources().getDisplayMetrics().density;
        return (int) (dip * density);
    }

    public static int getFullWidth(Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            WindowManager wm = (WindowManager) context.getSystemService(Context.WINDOW_SERVICE);
            if (wm != null) {
                WindowMetrics metrics = wm.getCurrentWindowMetrics();
                Rect bounds = metrics.getBounds();
                Insets insets = metrics.getWindowInsets().getInsetsIgnoringVisibility(
                        WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout());
                return Math.max(0, bounds.width() - insets.left - insets.right);
            }
        }
        DisplayMetrics dm = context.getResources().getDisplayMetrics();
        int width = dm.widthPixels;
        if (context instanceof Activity) {
            WindowInsets rootInsets = ((Activity) context).getWindow().getDecorView().getRootWindowInsets();
            if (rootInsets != null) {
                int left = rootInsets.getSystemWindowInsetLeft();
                int right = rootInsets.getSystemWindowInsetRight();
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P && rootInsets.getDisplayCutout() != null) {
                    DisplayCutout cutout = rootInsets.getDisplayCutout();
                    left = Math.max(left, cutout.getSafeInsetLeft());
                    right = Math.max(right, cutout.getSafeInsetRight());
                }
                width = Math.max(0, width - left - right);
            }
        }
        return width;
    }

    public static int getFullHeight(Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            WindowManager wm = (WindowManager) context.getSystemService(Context.WINDOW_SERVICE);
            if (wm != null) {
                WindowMetrics metrics = wm.getCurrentWindowMetrics();
                Rect bounds = metrics.getBounds();
                Insets insets = metrics.getWindowInsets().getInsetsIgnoringVisibility(
                        WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout());
                return Math.max(0, bounds.height() - insets.top - insets.bottom);
            }
        }
        DisplayMetrics dm = context.getResources().getDisplayMetrics();
        int height = dm.heightPixels;
        if (context instanceof Activity) {
            WindowInsets rootInsets = ((Activity) context).getWindow().getDecorView().getRootWindowInsets();
            if (rootInsets != null) {
                int top = rootInsets.getSystemWindowInsetTop();
                int bottom = rootInsets.getSystemWindowInsetBottom();
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P && rootInsets.getDisplayCutout() != null) {
                    DisplayCutout cutout = rootInsets.getDisplayCutout();
                    top = Math.max(top, cutout.getSafeInsetTop());
                    bottom = Math.max(bottom, cutout.getSafeInsetBottom());
                }
                height = Math.max(0, height - top - bottom);
            }
        }
        return height;
    }
}
