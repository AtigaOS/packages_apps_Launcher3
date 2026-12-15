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

import com.android.systemui.monet.ColorScheme;
import com.google.ux.material.libmonet.hct.Hct;

public final class ThemedIconPalette {
    public static final int GOOGLE_BLUE = 0xFF1b6ef3;
    public static final int MIN_CHROMA = 5;

    public static final int[] FALLBACK_LIGHT = {0xFFD3E3FD, 0xFF0842A0};
    public static final int[] FALLBACK_DARK = {0xFF003355, 0xFFA8C7FA};

    private ThemedIconPalette() {
    }

    public static int chooseSeed(int primary, int secondary, int tertiary) {
        for (int color : new int[]{primary, secondary, tertiary}) {
            if (color != 0 && Hct.fromInt(color).getChroma() >= MIN_CHROMA) {
                return color;
            }
        }
        return GOOGLE_BLUE;
    }

    public static int[] getColors(int seed, boolean dark) {
        ColorScheme scheme = new ColorScheme(seed, dark);
        return dark
                ? new int[]{opaque(scheme.getAccent2().getS800()),
                        opaque(scheme.getAccent1().getS200())}
                : new int[]{opaque(scheme.getAccent1().getS100()),
                        opaque(scheme.getAccent1().getS700())};
    }

    private static int opaque(int color) {
        return (color & 0x00FFFFFF) | 0xFF000000;
    }
}