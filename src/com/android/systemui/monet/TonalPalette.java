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

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class TonalPalette {
    private final com.google.ux.material.libmonet.palettes.TonalPalette mMaterialTonalPalette;

    /**
     * @deprecated Do not use. For color system only.
     */
    @Deprecated
    public final List<Integer> allShades;
    public final Map<Integer, Integer> allShadesMapped;

    TonalPalette(com.google.ux.material.libmonet.palettes.TonalPalette materialTonalPalette) {
        mMaterialTonalPalette = materialTonalPalette;
        allShades = SHADE_KEYS.stream()
                .map(key -> getAtTone(key.floatValue()))
                .collect(Collectors.toList());
        allShadesMapped = SHADE_KEYS.stream()
                .collect(Collectors.toMap(key -> key, key -> getAtTone(key.floatValue())));
    }

    /**
     * Dynamically computed tones across the full range from 0 to 1000.
     *
     * @param shade expected shade from 0 (white) to 1000 (black)
     * @return int representing color at new shade / tone
     */
    public int getAtTone(float shade) {
        return mMaterialTonalPalette.tone((int) ((1000.0f - shade) / 10f));
    }

    public int getS0() {
        return allShades.get(0);
    }

    public int getS10() {
        return allShades.get(1);
    }

    public int getS50() {
        return allShades.get(2);
    }

    public int getS100() {
        return allShades.get(3);
    }

    public int getS200() {
        return allShades.get(4);
    }

    public int getS300() {
        return allShades.get(5);
    }

    public int getS400() {
        return allShades.get(6);
    }

    public int getS500() {
        return allShades.get(7);
    }

    public int getS600() {
        return allShades.get(8);
    }

    public int getS700() {
        return allShades.get(9);
    }

    public int getS800() {
        return allShades.get(10);
    }

    public int getS900() {
        return allShades.get(11);
    }

    public int getS1000() {
        return allShades.get(12);
    }

    public static final List<Integer> SHADE_KEYS = Arrays.asList(0, 10, 50, 100, 200, 300, 400, 500,
            600, 700, 800, 900, 1000);
}