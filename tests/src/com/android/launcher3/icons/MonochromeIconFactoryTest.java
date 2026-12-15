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

import static org.junit.Assert.assertTrue;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.drawable.AdaptiveIconDrawable;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.ShapeDrawable;
import android.graphics.drawable.shapes.OvalShape;

import androidx.test.filters.SmallTest;
import androidx.test.runner.AndroidJUnit4;

import org.junit.Test;
import org.junit.runner.RunWith;

@SmallTest
@RunWith(AndroidJUnit4.class)
public class MonochromeIconFactoryTest {

    @Test
    public void wrap_drawsNonEmptySilhouette() {
        ShapeDrawable fg = new ShapeDrawable(new OvalShape());
        fg.getPaint().setColor(Color.WHITE);
        AdaptiveIconDrawable icon = new AdaptiveIconDrawable(
                new ColorDrawable(Color.BLACK), fg);

        Drawable mono = new MonochromeIconFactory(192).wrap(icon);
        Bitmap bitmap = Bitmap.createBitmap(192, 192, Bitmap.Config.ALPHA_8);
        mono.setBounds(0, 0, 192, 192);
        mono.draw(new Canvas(bitmap));

        assertTrue(maxAlpha(bitmap) > 0);
    }

    private static int maxAlpha(Bitmap bitmap) {
        int max = 0;
        for (int y = 0; y < bitmap.getHeight(); y++) {
            for (int x = 0; x < bitmap.getWidth(); x++) {
                max = Math.max(max, Color.alpha(bitmap.getPixel(x, y)));
            }
        }
        return max;
    }
}