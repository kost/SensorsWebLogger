package org.kost.android.sensorsweblogger;

import android.view.View;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

/**
 * Android 15+ (target SDK 35+) always draws apps edge-to-edge. The toolbar takes the status bar
 * inset, the scrolling content takes the navigation bar inset.
 */
final class EdgeToEdgeUtil {
    private EdgeToEdgeUtil() {
    }

    private static final int BARS =
            WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout();

    static void setup(AppCompatActivity activity) {
        EdgeToEdge.enable(activity);
        Toolbar toolbar = activity.findViewById(R.id.toolbar);
        activity.setSupportActionBar(toolbar);

        final int top = toolbar.getPaddingTop();
        ViewCompat.setOnApplyWindowInsetsListener(toolbar, (v, windowInsets) -> {
            Insets bars = windowInsets.getInsets(BARS);
            v.setPadding(bars.left, top + bars.top, bars.right, v.getPaddingBottom());
            return windowInsets;
        });
    }

    static void padContent(View view) {
        final int left = view.getPaddingLeft();
        final int right = view.getPaddingRight();
        final int bottom = view.getPaddingBottom();
        ViewCompat.setOnApplyWindowInsetsListener(view, (v, windowInsets) -> {
            Insets bars = windowInsets.getInsets(BARS);
            v.setPadding(left + bars.left, v.getPaddingTop(), right + bars.right, bottom + bars.bottom);
            return windowInsets;
        });
    }
}
