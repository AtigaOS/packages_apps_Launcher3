/*
 * Copyright (C) 2022 The AtigaOS Project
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
package com.android.launcher3.atiga.trust;

import android.content.Context;
import android.content.SharedPreferences;

import com.android.launcher3.Utilities;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Locale;

/**
 * Stores the secret word used to reveal the hidden apps manager. The hidden package set itself is
 * kept in {@link HiddenAppsFilter}'s backing database so the drawer keeps filtering hidden apps.
 */
public class HiddenAppsManager {

    private static final String KEY_SECRET_HASH = "hidden_apps_secret_hash";
    private static final String DEFAULT_SECRET = "hidden";

    private static HiddenAppsManager sInstance;

    private final SharedPreferences mPrefs;

    public static synchronized HiddenAppsManager getInstance(Context context) {
        if (sInstance == null) {
            sInstance = new HiddenAppsManager(context.getApplicationContext());
        }
        return sInstance;
    }

    private HiddenAppsManager(Context context) {
        mPrefs = Utilities.getPrefs(context);
    }

    public boolean isSecretWordSet() {
        String hash = mPrefs.getString(KEY_SECRET_HASH, "");
        return hash != null && !hash.isEmpty();
    }

    public void setSecretWord(String word) {
        mPrefs.edit().putString(KEY_SECRET_HASH, hash(word)).apply();
    }

    /**
     * Returns whether the given search query should reveal the hidden apps manager. When no
     * secret word has been configured yet the default word is used.
     */
    public boolean matchesSecret(String query) {
        if (query == null) {
            return false;
        }
        String trimmed = query.trim();
        if (trimmed.isEmpty()) {
            return false;
        }
        String stored = mPrefs.getString(KEY_SECRET_HASH, "");
        if (stored == null || stored.isEmpty()) {
            return DEFAULT_SECRET.equalsIgnoreCase(trimmed);
        }
        return MessageDigest.isEqual(stored.getBytes(StandardCharsets.UTF_8),
                hash(trimmed).getBytes(StandardCharsets.UTF_8));
    }

    private static String hash(String input) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] bytes = digest.digest(input.getBytes(StandardCharsets.UTF_8));
            StringBuilder builder = new StringBuilder(bytes.length * 2);
            for (byte b : bytes) {
                builder.append(String.format(Locale.US, "%02x", b & 0xff));
            }
            return builder.toString();
        } catch (Exception e) {
            return "";
        }
    }
}