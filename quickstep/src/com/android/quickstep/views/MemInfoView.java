/*
 * Copyright (C) 2022 Project Kaleidoscope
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

package com.android.quickstep.views;

import android.app.ActivityManager;
import android.content.Context;
import android.content.Intent;
import android.os.Debug;
import android.os.Handler;
import android.os.Looper;
import android.text.format.Formatter;
import android.util.AttributeSet;
import android.view.View;
import android.widget.TextView;

import com.android.internal.util.MemInfoReader;
import com.android.launcher3.R;
import com.android.launcher3.util.Executors;

import java.util.List;

public class MemInfoView extends TextView {

    private static Handler sWorkerHandler;

    private final ActivityManager mActivityManager;
    private final ActivityManager.MemoryInfo mMemoryInfo = new ActivityManager.MemoryInfo();
    private final MemInfoReader mMemInfoReader = new MemInfoReader();
    private final Handler mMainHandler = new Handler(Looper.getMainLooper());
    private final Context mContext;
    private final String mMemInfoText;
    private final String mTotalResult;

    private boolean mMonitoring;

    private final Runnable mWorker = new Runnable() {
        @Override
        public void run() {
            if (!mMonitoring) {
                return;
            }
            mMemInfoReader.readMemInfo();
            long freeMemory = mMemInfoReader.getFreeSize() + mMemInfoReader.getCachedSize()
                    + getTotalBackgroundMemory();
            String availResult = Formatter.formatShortFileSize(mContext, freeMemory);
            final String text = String.format(mMemInfoText, availResult, mTotalResult);
            mMainHandler.post(() -> {
                if (mMonitoring) {
                    setText(text);
                }
            });
            if (mMonitoring) {
                sWorkerHandler.postDelayed(this, 1000);
            }
        }
    };

    public MemInfoView(Context context, AttributeSet attrs) {
        super(context, attrs);
        mContext = context;
        mActivityManager = (ActivityManager) context.getSystemService(Context.ACTIVITY_SERVICE);
        mMemInfoText = context.getResources().getString(R.string.meminfo_text);
        mTotalResult = formatTotalMemory();
        setOnClickListener(this::openRunningServices);
    }

    @Override
    public void setVisibility(int visibility) {
        if (visibility == getVisibility()) {
            return;
        }
        super.setVisibility(visibility);
        if (mContext == null) {
            return;
        }
        if (visibility == VISIBLE) {
            startMemoryMonitoring();
        } else {
            stopMemoryMonitoring();
        }
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        if (getVisibility() == VISIBLE) {
            startMemoryMonitoring();
        }
    }

    private void startMemoryMonitoring() {
        stopMemoryMonitoring();
        if (sWorkerHandler == null) {
            sWorkerHandler = new Handler(Executors.createAndStartNewLooper("recents-meminfo"));
        }
        mMonitoring = true;
        sWorkerHandler.post(mWorker);
    }

    private void stopMemoryMonitoring() {
        mMonitoring = false;
        if (sWorkerHandler != null) {
            sWorkerHandler.removeCallbacks(mWorker);
        }
    }

    @Override
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        stopMemoryMonitoring();
    }

    private String formatTotalMemory() {
        mActivityManager.getMemoryInfo(mMemoryInfo);
        double totalMemoryGB = mMemoryInfo.totalMem / (1024.0 * 1024.0 * 1024.0);
        int roundedMemoryGB = roundToNearestKnownRamSize(totalMemoryGB);
        return roundedMemoryGB + " GB";
    }

    private static int roundToNearestKnownRamSize(double memoryGB) {
        int[] knownSizes = {1, 2, 3, 4, 6, 8, 10, 12, 16, 32, 48, 64};
        if (memoryGB <= 0) return 1;
        for (int size : knownSizes) {
            if (memoryGB <= size) return size;
        }
        return knownSizes[knownSizes.length - 1];
    }

    private long getTotalBackgroundMemory() {
        long totalBackgroundMemory = 0;
        try {
            List<ActivityManager.RunningAppProcessInfo> runningProcesses =
                    mActivityManager.getRunningAppProcesses();
            if (runningProcesses != null && !runningProcesses.isEmpty()) {
                int[] pids = new int[runningProcesses.size()];
                for (int i = 0; i < runningProcesses.size(); i++) {
                    pids[i] = runningProcesses.get(i).pid;
                }
                Debug.MemoryInfo[] memoryInfos = mActivityManager.getProcessMemoryInfo(pids);
                for (int i = 0; i < memoryInfos.length; i++) {
                    if (runningProcesses.get(i).importance
                            == ActivityManager.RunningAppProcessInfo.IMPORTANCE_BACKGROUND) {
                        totalBackgroundMemory += memoryInfos[i].getTotalPss() * 1024L;
                    }
                }
            }
        } catch (RuntimeException e) {
            // Fall back to MemInfoReader numbers when process memory is unavailable.
        }
        return totalBackgroundMemory;
    }

    private void openRunningServices(View view) {
        Intent intent = new Intent(Intent.ACTION_MAIN);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        intent.setClassName("com.android.settings",
                "com.android.settings.Settings$RunningServicesActivity");
        try {
            mContext.startActivity(intent);
        } catch (RuntimeException e) {
            // Running services screen is not available on this build.
        }
    }
}
