package com.mysiupysiu.shameplant.store;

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

    public static void delete(Context context, String id) {
        preferences(context).edit().remove(TAG_PREFIX + id).apply();
    }

    public static List<SavedTag> getAll(Context context) {
        List<SavedTag> tags = new ArrayList<>();
        Map<String, ?> values = preferences(context).getAll();
        for (Map.Entry<String, ?> entry : values.entrySet()) {
            if (entry.getKey().startsWith(TAG_PREFIX) && entry.getValue() instanceof String) {
                String id = entry.getKey().substring(TAG_PREFIX.length());
                tags.add(new SavedTag(id, (String) entry.getValue()));
            }
        }
        Collections.sort(tags, (first, second) -> first.id.compareTo(second.id));
        return tags;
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
