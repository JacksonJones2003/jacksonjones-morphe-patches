package app.jacksonjones.extension.youtube.patches;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Toast;

import java.lang.ref.WeakReference;

@SuppressWarnings("unused")
public final class SingleColumnLayoutButtonPatch {

    private static final String TAG = "SingleColumnLayout";

    private static final String PREFERENCES_NAME = "jacksonjones_patches";
    private static final String PREFERENCE_KEY = "single_column_layout";

    /** Smallest screen width of the large screen layouts of the app. */
    private static final int LARGE_SCREEN_MIN_WIDTH_DP = 600;

    private static final String WATCH_LAYOUT_CLASS_NAME =
            "com.google.android.apps.youtube.app.watch.nextgenwatch.ui.NextGenWatchLayout";

    private static volatile boolean singleColumn;

    private static WeakReference<ImageView> buttonRef = new WeakReference<>(null);
    private static WeakReference<View> settingsButtonRef = new WeakReference<>(null);

    /**
     * Injection point.
     * <p>
     * Called when the main activity is created. The layout listeners are added when the activity is started,
     * because getting the views any earlier creates the window before the activity has set its theme.
     */
    public static void initialize(Activity activity) {
        try {
            singleColumn = getPreferences(activity).getBoolean(PREFERENCE_KEY, false);
            setConfigurationOrientation(activity);

            activity.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
                private boolean listenersAdded;

                public void onActivityStarted(Activity activity) {
                    try {
                        if (!listenersAdded) {
                            listenersAdded = true;
                            addListeners(activity);
                        }
                    } catch (Exception ex) {
                        Log.e(TAG, "onActivityStarted failure", ex);
                    }
                }

                public void onActivityCreated(Activity a, Bundle b) {}
                public void onActivityResumed(Activity activity) {
                    try {
                        setConfigurationOrientation(activity);
                    } catch (Exception ex) {
                        Log.e(TAG, "onActivityResumed failure", ex);
                    }
                }
                public void onActivityPaused(Activity a) {}
                public void onActivityStopped(Activity a) {}
                public void onActivitySaveInstanceState(Activity a, Bundle b) {}
                public void onActivityDestroyed(Activity a) {}
            });
        } catch (Exception ex) {
            Log.e(TAG, "initialize failure", ex);
        }
    }

    /**
     * Injection point.
     * <p>
     * Called when the system changes the configuration of the main activity,
     * after it updated the configuration of the resources, and before the app handles the change.
     */
    public static void onConfigurationChanged(Activity activity, Configuration newConfiguration) {
        try {
            setOrientation(newConfiguration);
            setConfigurationOrientation(activity);
        } catch (Exception ex) {
            Log.e(TAG, "onConfigurationChanged failure", ex);
        }
    }

    /**
     * The app reads the orientation of the configuration of the resources in many places,
     * so it is portrait while the single column layout is on, and the app lays out everything
     * like on a large screen in portrait. The system replaces the configuration when it changes.
     */
    private static void setConfigurationOrientation(Activity activity) {
        setOrientation(activity.getResources().getConfiguration());
        setOrientation(activity.getApplicationContext().getResources().getConfiguration());
    }

    /**
     * The screen size of the configuration is not changed, so the real orientation is found from it.
     */
    private static void setOrientation(Configuration configuration) {
        if (configuration == null || configuration.screenWidthDp <= configuration.screenHeightDp) {
            return;
        }
        configuration.orientation = singleColumn && isLargeScreen(configuration)
                ? Configuration.ORIENTATION_PORTRAIT
                : Configuration.ORIENTATION_LANDSCAPE;
    }

    /**
     * Injection point.
     * <p>
     * Replaces the helper the app uses to find if the screen is in landscape.
     * A large screen in landscape is reported as portrait while the single column layout is on,
     * so the app lays out the watch page with the video above the related videos.
     */
    public static boolean isLandscape(Context context) {
        Configuration configuration = context.getResources().getConfiguration();
        boolean landscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE;
        if (landscape && singleColumn && isLargeScreen(configuration)) {
            return false;
        }
        return landscape;
    }

    /**
     * Injection point.
     * <p>
     * Called with the configuration whose orientation is given to the layouts the server sends.
     * The orientation is portrait while the single column layout is on, like {@link #isLandscape(Context)}.
     */
    public static Configuration getConfiguration(Configuration configuration) {
        if (configuration != null && configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
                && singleColumn && isLargeScreen(configuration)) {
            Configuration portrait = new Configuration(configuration);
            portrait.orientation = Configuration.ORIENTATION_PORTRAIT;
            return portrait;
        }
        return configuration;
    }

    private static boolean isLargeScreen(Configuration configuration) {
        return configuration.smallestScreenWidthDp >= LARGE_SCREEN_MIN_WIDTH_DP;
    }

    private static SharedPreferences getPreferences(Context context) {
        return context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE);
    }

    /**
     * The app creates the player controls after the activity is started, and can create them again,
     * so the button is added whenever the controls are laid out without it.
     * The button follows the settings button of the player, which the app shows and hides with the controls.
     */
    private static void addListeners(Activity activity) {
        View decorView = activity.getWindow().getDecorView();

        decorView.getViewTreeObserver().addOnGlobalLayoutListener(() -> {
            try {
                addButton(activity, decorView);
            } catch (Exception ex) {
                Log.e(TAG, "addButton failure", ex);
            }
        });

        decorView.getViewTreeObserver().addOnPreDrawListener(() -> {
            try {
                updateButton(activity);
            } catch (Exception ex) {
                Log.e(TAG, "updateButton failure", ex);
            }
            return true;
        });
    }

    /**
     * The button is added next to the captions and cast buttons, left of the settings button.
     */
    private static void addButton(Activity activity, View decorView) {
        ImageView button = buttonRef.get();
        if (button != null && button.isAttachedToWindow()) {
            return;
        }

        Resources resources = activity.getResources();
        String packageName = activity.getPackageName();
        int containerId = resources.getIdentifier("player_additional_view_container", "id", packageName);
        int settingsButtonId = resources.getIdentifier("player_overflow_button", "id", packageName);
        if (containerId == 0 || settingsButtonId == 0) {
            return;
        }

        View container = decorView.findViewById(containerId);
        View settingsButton = decorView.findViewById(settingsButtonId);
        if (!(container instanceof LinearLayout) || settingsButton == null) {
            return;
        }

        button = new ImageView(activity);
        ViewGroup.LayoutParams settingsParams = settingsButton.getLayoutParams();
        button.setLayoutParams(new LinearLayout.LayoutParams(settingsParams.width, settingsParams.height));
        button.setPadding(settingsButton.getPaddingLeft(), settingsButton.getPaddingTop(),
                settingsButton.getPaddingRight(), settingsButton.getPaddingBottom());
        Drawable background = settingsButton.getBackground();
        if (background != null && background.getConstantState() != null) {
            button.setBackground(background.getConstantState().newDrawable(resources).mutate());
        }
        button.setImageDrawable(new LayoutIcon(resources.getDisplayMetrics().density));
        button.setContentDescription("Single column layout");
        button.setOnClickListener(view -> {
            try {
                toggleSingleColumn(activity);
            } catch (Exception ex) {
                Log.e(TAG, "toggleSingleColumn failure", ex);
            }
        });

        ((LinearLayout) container).addView(button);
        buttonRef = new WeakReference<>(button);
        settingsButtonRef = new WeakReference<>(settingsButton);
        updateButton(activity);
    }

    /**
     * The button is shown with the player controls, on a large screen in landscape.
     */
    private static void updateButton(Activity activity) {
        ImageView button = buttonRef.get();
        View settingsButton = settingsButtonRef.get();
        if (button == null || settingsButton == null) {
            return;
        }

        Configuration configuration = activity.getResources().getConfiguration();
        boolean show = configuration.screenWidthDp > configuration.screenHeightDp
                && isLargeScreen(configuration)
                && settingsButton.getVisibility() == View.VISIBLE;

        int visibility = show ? View.VISIBLE : View.GONE;
        if (button.getVisibility() != visibility) {
            button.setVisibility(visibility);
        }
        float alpha = settingsButton.getAlpha();
        if (button.getAlpha() != alpha) {
            button.setAlpha(alpha);
        }
        Drawable icon = button.getDrawable();
        if (icon instanceof LayoutIcon) {
            ((LayoutIcon) icon).setSingleColumn(singleColumn);
        }
    }

    private static void toggleSingleColumn(Activity activity) {
        singleColumn = !singleColumn;
        getPreferences(activity).edit().putBoolean(PREFERENCE_KEY, singleColumn).apply();

        setConfigurationOrientation(activity);
        updateButton(activity);
        Toast.makeText(activity, singleColumn ? "Single column layout" : "Side by side layout",
                Toast.LENGTH_SHORT).show();

        // The app lays out the watch page again when the configuration changes.
        activity.onConfigurationChanged(new Configuration(activity.getResources().getConfiguration()));
        View decorView = activity.getWindow().getDecorView();
        decorView.requestLayout();
        decorView.post(() -> {
            try {
                remeasureWatchLayout(decorView);
            } catch (Exception ex) {
                Log.e(TAG, "remeasureWatchLayout failure", ex);
            }
        });
    }

    /**
     * The layouts of the watch page are only calculated again when the size of the watch page changes,
     * which it does not when the layout is switched, so the layouts would keep the size of the video
     * of the other layout until the screen is rotated. The watch page is measured once with
     * another size, so the layouts are calculated again when it is measured with its own size.
     */
    private static void remeasureWatchLayout(View decorView) {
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

    /**
     * A screen with the video above the related videos. The video is filled while the single column layout is on.
     */
    private static final class LayoutIcon extends Drawable {
        private static final float SIZE_DP = 24;

        private final Paint strokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF frame = new RectF();
        private final RectF video = new RectF();
        private final int size;
        private boolean singleColumn;

        LayoutIcon(float density) {
            size = Math.round(SIZE_DP * density);
            strokePaint.setColor(0xFFFFFFFF);
            strokePaint.setStyle(Paint.Style.STROKE);
            strokePaint.setStrokeJoin(Paint.Join.ROUND);
            fillPaint.setColor(0xFFFFFFFF);
            fillPaint.setStyle(Paint.Style.FILL);
        }

        void setSingleColumn(boolean singleColumn) {
            if (this.singleColumn != singleColumn) {
                this.singleColumn = singleColumn;
                invalidateSelf();
            }
        }

        @Override
        public void draw(Canvas canvas) {
            Rect bounds = getBounds();
            float unit = Math.min(bounds.width(), bounds.height()) / SIZE_DP;
            float left = bounds.exactCenterX() - 9 * unit;
            float top = bounds.exactCenterY() - 8 * unit;
            strokePaint.setStrokeWidth(2 * unit);

            frame.set(left, top, left + 18 * unit, top + 16 * unit);
            canvas.drawRoundRect(frame, 2 * unit, 2 * unit, strokePaint);

            float dividerY = top + 8 * unit;
            canvas.drawLine(frame.left, dividerY, frame.right, dividerY, strokePaint);

            if (singleColumn) {
                video.set(frame.left, frame.top, frame.right, dividerY);
                canvas.drawRoundRect(video, 2 * unit, 2 * unit, fillPaint);
            }
        }

        @Override
        public int getIntrinsicWidth() {
            return size;
        }

        @Override
        public int getIntrinsicHeight() {
            return size;
        }

        @Override
        public void setAlpha(int alpha) {
            strokePaint.setAlpha(alpha);
            fillPaint.setAlpha(alpha);
            invalidateSelf();
        }

        @Override
        public void setColorFilter(ColorFilter colorFilter) {
            strokePaint.setColorFilter(colorFilter);
            fillPaint.setColorFilter(colorFilter);
            invalidateSelf();
        }

        @Override
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }
}
