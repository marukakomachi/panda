package jp.maruka.komachi.view.util;

import jp.maruka.komachi.R;
import android.app.Activity;
import android.graphics.Insets;
import android.os.Build;
import android.view.DisplayCutout;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowInsets;
import android.view.WindowInsetsController;

/**
 * Android 15+ の Edge-to-Edge 強制表示および DisplayCutout 環境で、
 * コンテンツがシステムバーやカメラ切り欠きと重ならないように余白・背景を適用するヘルパ。
 */
public final class WindowInsetsHelper {

    private WindowInsetsHelper() {
    }

    public static void applyWindowInsets(Activity activity, boolean applyNotebookBackground, boolean isLightSystemBars) {
        if (activity == null || activity.getWindow() == null) {
            return;
        }

        configureSystemBarAppearance(activity, isLightSystemBars);

        ViewGroup contentView = (ViewGroup) activity.findViewById(android.R.id.content);
        if (contentView == null) {
            return;
        }

        if (applyNotebookBackground && contentView.getChildCount() > 0) {
            ViewSetting.setBackground(contentView.getChildAt(0), R.drawable.main_back);
        }

        contentView.setOnApplyWindowInsetsListener(new View.OnApplyWindowInsetsListener() {
            @Override
            public WindowInsets onApplyWindowInsets(View v, WindowInsets windowInsets) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                    Insets insets = windowInsets.getInsets(
                            WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout());
                    v.setPadding(insets.left, insets.top, insets.right, insets.bottom);
                    return WindowInsets.CONSUMED;
                } else {
                    int left = windowInsets.getSystemWindowInsetLeft();
                    int top = windowInsets.getSystemWindowInsetTop();
                    int right = windowInsets.getSystemWindowInsetRight();
                    int bottom = windowInsets.getSystemWindowInsetBottom();
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P && windowInsets.getDisplayCutout() != null) {
                        DisplayCutout cutout = windowInsets.getDisplayCutout();
                        left = Math.max(left, cutout.getSafeInsetLeft());
                        top = Math.max(top, cutout.getSafeInsetTop());
                        right = Math.max(right, cutout.getSafeInsetRight());
                        bottom = Math.max(bottom, cutout.getSafeInsetBottom());
                    }
                    v.setPadding(left, top, right, bottom);
                    return windowInsets.consumeSystemWindowInsets();
                }
            }
        });
        contentView.requestApplyInsets();
    }

    @SuppressWarnings("deprecation")
    private static void configureSystemBarAppearance(Activity activity, boolean isLightSystemBars) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            WindowInsetsController controller = activity.getWindow().getInsetsController();
            if (controller != null) {
                int mask = WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS
                        | WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS;
                int appearance = isLightSystemBars ? mask : 0;
                controller.setSystemBarsAppearance(appearance, mask);
            }
        } else {
            View decorView = activity.getWindow().getDecorView();
            int flags = decorView.getSystemUiVisibility();
            int lightFlags = View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                lightFlags |= View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
            }
            if (isLightSystemBars) {
                flags |= lightFlags;
            } else {
                flags &= ~lightFlags;
            }
            decorView.setSystemUiVisibility(flags);
        }
    }
}
