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

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;

import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.drawable.AdaptiveIconDrawable;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.ShapeDrawable;
import android.graphics.drawable.shapes.OvalShape;

import androidx.test.filters.SmallTest;
import androidx.test.runner.AndroidJUnit4;

import org.junit.Test;
import org.junit.runner.RunWith;

@SmallTest
@RunWith(AndroidJUnit4.class)
public class ThemedIconRendererTest {

    private static final int BG = 0xFFD3E3FD;
    private static final int FG = 0xFF0842A0;

    @Test
    public void render_drawsForegroundAtCenter() {
        ShapeDrawable fg = new ShapeDrawable(new OvalShape());
        fg.getPaint().setColor(Color.WHITE);
        AdaptiveIconDrawable icon = new AdaptiveIconDrawable(
                new ColorDrawable(Color.BLACK), fg);

        Bitmap bitmap = ThemedIconRenderer.render(icon, 1f, 192, new int[]{BG, FG});

        assertNotNull(bitmap);
        assertEquals(192, bitmap.getWidth());
        assertEquals(FG, bitmap.getPixel(96, 96));
    }

    @Test
    public void render_returnsNullForBlankIcon() {
        AdaptiveIconDrawable icon = new AdaptiveIconDrawable(
                new ColorDrawable(Color.TRANSPARENT),
                new ColorDrawable(Color.TRANSPARENT));

        assertNull(ThemedIconRenderer.render(icon, 1f, 192, new int[]{BG, FG}));
    }
}