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

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;

import androidx.test.filters.SmallTest;
import androidx.test.runner.AndroidJUnit4;

import com.android.systemui.monet.ColorScheme;
import com.android.systemui.monet.MonetPalette;

import org.junit.Test;
import org.junit.runner.RunWith;

@SmallTest
@RunWith(AndroidJUnit4.class)
public class ThemedIconPaletteTest {

    @Test
    public void chooseSeed_prefersPrimary() {
        assertEquals(0xFF1b6ef3,
                MonetPalette.chooseSeed(0xFF1b6ef3, 0xFFFF0000, 0xFF00FF00));
    }

    @Test
    public void chooseSeed_skipsLowChroma() {
        assertEquals(0xFFFF0000,
                MonetPalette.chooseSeed(0xFF808080, 0xFFFF0000, 0xFF00FF00));
    }

    @Test
    public void chooseSeed_fallsBackToGoogleBlue() {
        assertEquals(MonetPalette.GOOGLE_BLUE,
                MonetPalette.chooseSeed(0xFF808080, 0xFF888888, 0xFF999999));
    }

    @Test
    public void getColors_lightUsesAccent1Tones() {
        ColorScheme scheme = new ColorScheme(0xFF1b6ef3, false);
        assertArrayEquals(new int[]{
                        opaque(scheme.getAccent1().getS100()),
                        opaque(scheme.getAccent1().getS700())},
                MonetPalette.getColors(0xFF1b6ef3, false));
    }

    @Test
    public void getColors_darkUsesAccent2AndAccent1Tones() {
        ColorScheme scheme = new ColorScheme(0xFF1b6ef3, true);
        assertArrayEquals(new int[]{
                        opaque(scheme.getAccent2().getS800()),
                        opaque(scheme.getAccent1().getS200())},
                MonetPalette.getColors(0xFF1b6ef3, true));
    }

    private static int opaque(int color) {
        return (color & 0x00FFFFFF) | 0xFF000000;
    }
}