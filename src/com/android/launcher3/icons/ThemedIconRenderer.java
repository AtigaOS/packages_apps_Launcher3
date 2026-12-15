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

package com.android.launcher3.icons;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PorterDuff;
import android.graphics.Rect;
import android.graphics.PorterDuffColorFilter;
import android.graphics.drawable.AdaptiveIconDrawable;
import android.graphics.drawable.Drawable;

import androidx.annotation.Nullable;

import com.android.launcher3.graphics.IconShape;

/**
 * Renders a themed icon: a solid background plate in the adaptive icon shape with a tinted
 * monochrome silhouette on top.
 */
public final class ThemedIconRenderer {

    private ThemedIconRenderer() {
    }

    @Nullable
    public static Bitmap render(AdaptiveIconDrawable icon, float scale, int size, int[] colors) {
        if (colors == null || colors.length < 2) {
            return null;
        }

        Drawable mono = new MonochromeIconFactory(size).wrap(icon);
        Bitmap monoBitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ALPHA_8);
        mono.setBounds(0, 0, size, size);
        mono.draw(new Canvas(monoBitmap));

        if (!hasContent(monoBitmap)) {
            return null;
        }

        Bitmap out = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(out);

        int offset = Math.max((int) Math.ceil(ShadowGenerator.BLUR_FACTOR * size),
                Math.round(size * (1 - scale) / 2));
        Rect content = new Rect(offset, offset, size - offset, size - offset);
        icon.setBounds(content);

        Path mask = icon.getIconMask();
        if (mask == null || mask.isEmpty()) {
            mask = new Path();
            IconShape.getShape().addToPath(mask, content.exactCenterX(),
                    content.exactCenterY(), content.width() / 2f);
        }

        Paint bgPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        bgPaint.setColor(colors[0]);
        canvas.drawPath(mask, bgPaint);

        int save = canvas.save();
        canvas.clipPath(mask);

        Paint fgPaint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
        fgPaint.setColorFilter(new PorterDuffColorFilter(colors[1], PorterDuff.Mode.SRC_IN));
        canvas.drawBitmap(monoBitmap, null, content, fgPaint);

        canvas.restoreToCount(save);
        return out;
    }

    private static boolean hasContent(Bitmap bitmap) {
        int min = 255;
        int max = 0;
        for (int y = 0; y < bitmap.getHeight(); y++) {
            for (int x = 0; x < bitmap.getWidth(); x++) {
                int alpha = Color.alpha(bitmap.getPixel(x, y));
                min = Math.min(min, alpha);
                max = Math.max(max, alpha);
            }
        }
        return max > 0 && min < max;
    }
}