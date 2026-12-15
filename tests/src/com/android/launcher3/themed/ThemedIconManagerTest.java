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

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;

import androidx.test.filters.SmallTest;
import androidx.test.runner.AndroidJUnit4;

import org.junit.Test;
import org.junit.runner.RunWith;

@SmallTest
@RunWith(AndroidJUnit4.class)
public class ThemedIconManagerTest {

    @Test
    public void generation_disabledIsZero() {
        assertEquals(0, ThemedIconManager.computeGeneration(false, 1, 2));
    }

    @Test
    public void generation_enabledIsNonZero() {
        assertNotEquals(0, ThemedIconManager.computeGeneration(true, 1, 2));
    }

    @Test
    public void generation_changesWithColors() {
        assertNotEquals(ThemedIconManager.computeGeneration(true, 1, 2),
                ThemedIconManager.computeGeneration(true, 1, 3));
    }

    @Test
    public void generation_stableForSameInput() {
        assertEquals(ThemedIconManager.computeGeneration(true, 1, 2),
                ThemedIconManager.computeGeneration(true, 1, 2));
    }
}