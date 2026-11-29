package app.jacksonjones.extension.youtube.shared;

import android.view.View;
import android.view.ViewGroup;

/**
 * The watch page of the app, which lays out the video and the rest of the page.
 */
public final class WatchLayout {

    private static final String WATCH_LAYOUT_CLASS_NAME =
            "com.google.android.apps.youtube.app.watch.nextgenwatch.ui.NextGenWatchLayout";

    /**
     * The layouts of the watch page are only calculated again when the size of the watch page changes,
     * which it does not when the app switches between the side by side layout and a single column layout,
     * such as for tabletop mode. The layouts would keep the size of the video of the other layout until the
     * screen is rotated. The watch page is measured once with another size, so the layouts are calculated
     * again when it is measured with its own size.
     */
    public static void remeasure(View decorView) {
        View watchLayout = findViewByClassName(decorView, WATCH_LAYOUT_CLASS_NAME);
        if (watchLayout == null || watchLayout.getWidth() <= 1 || watchLayout.getHeight() <= 0) {
            return;
        }

        watchLayout.measure(
                View.MeasureSpec.makeMeasureSpec(watchLayout.getWidth() - 1, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(watchLayout.getHeight(), View.MeasureSpec.EXACTLY));
        watchLayout.requestLayout();
    }

    private static View findViewByClassName(View view, String className) {
        if (view.getClass().getName().equals(className)) {
            return view;
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0, count = group.getChildCount(); i < count; i++) {
                View found = findViewByClassName(group.getChildAt(i), className);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }
}
