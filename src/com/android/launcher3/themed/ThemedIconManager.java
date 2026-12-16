/*
 * Copyright (C) 2026 The AtigaOS Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.android.launcher3.themed;

import android.app.WallpaperColors;
import android.app.WallpaperManager;
import android.content.ComponentCallbacks;
import android.content.ContentResolver;
import android.content.Context;
import android.content.res.Configuration;
import android.database.ContentObserver;
import android.graphics.Color;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;

import com.android.launcher3.LauncherAppState;
import com.android.launcher3.util.Executors;
import com.android.launcher3.util.MainThreadInitializedObject;
import com.android.systemui.monet.MonetPalette;

import java.util.Objects;

public class ThemedIconManager {

    public static final String THEMED_ICON_KEY = "themed_icon";

    public static final MainThreadInitializedObject<ThemedIconManager> INSTANCE =
            new MainThreadInitializedObject<>(ThemedIconManager::new);

    private static final long REFRESH_DEBOUNCE_MS = 500;
    private static final int GENERATION_VERSION = 1;

    private final Context mContext;
    private final ContentResolver mResolver;
    private final WallpaperManager mWallpaperManager;
    private final Handler mHandler = new Handler(Looper.getMainLooper());

    private volatile boolean mEnabled;
    private volatile int[] mColors = MonetPalette.FALLBACK_LIGHT;
    private volatile int mGeneration;

    private final Runnable mRefreshRunnable = this::refresh;

    public ThemedIconManager(Context context) {
        mContext = context.getApplicationContext();
        mResolver = mContext.getContentResolver();
        mWallpaperManager = mContext.getSystemService(WallpaperManager.class);

        mEnabled = readEnabled();
        mColors = isDark() ? MonetPalette.FALLBACK_DARK : MonetPalette.FALLBACK_LIGHT;
        mGeneration = computeGeneration(mEnabled, mColors[0], mColors[1]);

        mResolver.registerContentObserver(Settings.Secure.getUriFor(THEMED_ICON_KEY), false,
                new ContentObserver(mHandler) {
                    @Override
                    public void onChange(boolean selfChange) {
                        scheduleRefresh();
                    }
                });

        if (mWallpaperManager != null) {
            mWallpaperManager.addOnColorsChangedListener(
                    (colors, which) -> scheduleRefresh(), mHandler);
        }

        mContext.registerComponentCallbacks(new ComponentCallbacks() {
            @Override
            public void onConfigurationChanged(Configuration newConfig) {
                scheduleRefresh();
            }

            @Override
            public void onLowMemory() {
            }
        });
    }

    public boolean isEnabled() {
        return mEnabled;
    }

    public int getGeneration() {
        return mGeneration;
    }

    public int[] getColors() {
        return mColors.clone();
    }

    private void scheduleRefresh() {
        mHandler.removeCallbacks(mRefreshRunnable);
        mHandler.postDelayed(mRefreshRunnable, REFRESH_DEBOUNCE_MS);
    }

    public void refresh() {
        final boolean enabled = readEnabled();
        final boolean dark = isDark();

        Executors.MODEL_EXECUTOR.execute(() -> {
            WallpaperColors wallpaperColors = null;
            if (mWallpaperManager != null) {
                wallpaperColors = mWallpaperManager.getWallpaperColors(
                        WallpaperManager.FLAG_SYSTEM);
                if (wallpaperColors == null) {
                    wallpaperColors = mWallpaperManager.getWallpaperColors(
                            WallpaperManager.FLAG_LOCK);
                }
            }

            int[] colors;
            if (wallpaperColors == null) {
                colors = dark ? MonetPalette.FALLBACK_DARK
                        : MonetPalette.FALLBACK_LIGHT;
            } else {
                Color primary = wallpaperColors.getPrimaryColor();
                Color secondary = wallpaperColors.getSecondaryColor();
                Color tertiary = wallpaperColors.getTertiaryColor();
                int seed = MonetPalette.chooseSeed(
                        primary == null ? 0 : primary.toArgb(),
                        secondary == null ? 0 : secondary.toArgb(),
                        tertiary == null ? 0 : tertiary.toArgb());
                colors = MonetPalette.getColors(seed, dark);
            }

            int generation = computeGeneration(enabled, colors[0], colors[1]);
            boolean changed = generation != mGeneration;

            mEnabled = enabled;
            mColors = colors;
            mGeneration = generation;

            if (!changed) {
                return;
            }

            LauncherAppState app = LauncherAppState.getInstance(mContext);
            app.getIconCache().clearAll();
            if (app.getModel() != null) {
                Executors.MAIN_EXECUTOR.execute(() -> app.getModel().forceReload());
            }
        });
    }

    private boolean readEnabled() {
        return Settings.Secure.getInt(mResolver, THEMED_ICON_KEY, 0) != 0;
    }

    private boolean isDark() {
        return (mContext.getResources().getConfiguration().uiMode
                & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
    }

    public static int computeGeneration(boolean enabled, int bg, int fg) {
        return enabled ? (Objects.hash(GENERATION_VERSION, bg, fg) | 1) : 0;
    }
}