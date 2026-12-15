/*
 * Copyright (C) 2024 The Android Open Source Project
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

package com.android.systemui.monet;

import android.graphics.Color;

import com.google.ux.material.libmonet.hct.Hct;

/**
 * Minimal TONAL_SPOT color scheme for API 29. Chroma values match AOSP
 * {@code ColorSpec2021} for the TONAL_SPOT variant.
 */
public class ColorScheme {
    private static final int GOOGLE_BLUE = 0xFF1b6ef3;
    private static final int MIN_CHROMA = 5;

    private final TonalPalette mAccent1;
    private final TonalPalette mAccent2;

    public ColorScheme(int seed, boolean isDark) {
        Hct seedHct = Hct.fromInt(seed == Color.TRANSPARENT ? GOOGLE_BLUE : seed);
        if (seedHct.getChroma() < MIN_CHROMA) {
            seedHct = Hct.fromInt(GOOGLE_BLUE);
        }
        mAccent1 = new TonalPalette(
                com.google.ux.material.libmonet.palettes.TonalPalette.fromHueAndChroma(
                        seedHct.getHue(), 36.0));
        mAccent2 = new TonalPalette(
                com.google.ux.material.libmonet.palettes.TonalPalette.fromHueAndChroma(
                        seedHct.getHue(), 16.0));
    }

    public TonalPalette getAccent1() {
        return mAccent1;
    }

    public TonalPalette getAccent2() {
        return mAccent2;
    }
}