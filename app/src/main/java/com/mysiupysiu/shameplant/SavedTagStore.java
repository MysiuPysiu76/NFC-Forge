package com.mysiupysiu.shameplant;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

public final class SavedTagStore {

    private static final String PREFERENCES = "saved_tags";
    private static final String TAG_PREFIX = "tag_";

    private SavedTagStore() {
    }

    public static void save(Context context, String id, String data) {
        preferences(context).edit().putString(TAG_PREFIX + id, data).apply();
    }


    private static SharedPreferences preferences(Context context) {
        return context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE);
    }

    public static final class SavedTag {
        public final String id;
        public final String data;

        public SavedTag(String id, String data) {
            this.id = id;
            this.data = data;
        }
    }
}
