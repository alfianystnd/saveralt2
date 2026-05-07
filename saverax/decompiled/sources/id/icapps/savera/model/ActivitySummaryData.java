package id.icapps.savera.model;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import com.google.gson.typeadapters.RuntimeTypeAdapterFactory;
import id.icapps.savera.activities.workouts.entries.ActivitySummaryEntry;
import id.icapps.savera.activities.workouts.entries.ActivitySummaryProgressEntry;
import id.icapps.savera.activities.workouts.entries.ActivitySummarySimpleEntry;
import id.icapps.savera.activities.workouts.entries.ActivitySummaryTableRowEntry;
import java.lang.reflect.Type;
import java.util.LinkedHashMap;
import java.util.Set;
import org.apache.commons.lang3.StringUtils;

/* loaded from: classes15.dex */
public class ActivitySummaryData {
    private static final Gson GSON = new GsonBuilder().registerTypeAdapterFactory(RuntimeTypeAdapterFactory.m387of(ActivitySummaryEntry.class, "type").registerSubtype(ActivitySummarySimpleEntry.class, null).registerSubtype(ActivitySummaryProgressEntry.class, "progress").registerSubtype(ActivitySummaryTableRowEntry.class, "tableRow").recognizeSubtypes()).create();
    private final LinkedHashMap<String, ActivitySummaryEntry> entries;

    public ActivitySummaryData() {
        this.entries = new LinkedHashMap<>();
    }

    public ActivitySummaryData(LinkedHashMap<String, ActivitySummaryEntry> entries) {
        this.entries = entries;
    }

    public void add(String key, Number value, String unit) {
        add(null, key, value, unit, false);
    }

    public void add(String key, Number value, String unit, boolean forceDisplay) {
        add(null, key, value, unit, forceDisplay);
    }

    public void add(String group, String key, Number value, String unit) {
        add(group, key, value, unit, false);
    }

    public void add(String group, String key, Number value, String unit, boolean forceDisplay) {
        if (value.doubleValue() != 0.0d || forceDisplay) {
            this.entries.put(key, new ActivitySummarySimpleEntry(group, value, unit));
        }
    }

    public void add(String key, String value) {
        add((String) null, key, value);
    }

    public void add(String group, String key, String value) {
        if (StringUtils.isBlank(key) || StringUtils.isBlank(value)) {
            return;
        }
        this.entries.put(key, new ActivitySummarySimpleEntry(group, value, "string"));
    }

    public void add(String key, ActivitySummaryEntry entry) {
        this.entries.put(key, entry);
    }

    public Set<String> getKeys() {
        return this.entries.keySet();
    }

    public ActivitySummaryEntry get(String key) {
        return this.entries.get(key);
    }

    public boolean has(String key) {
        return this.entries.containsKey(key);
    }

    public Number getNumber(String key, Number defaultValue) {
        ActivitySummaryEntry entry = this.entries.get(key);
        if (!(entry instanceof ActivitySummarySimpleEntry)) {
            return defaultValue;
        }
        ActivitySummarySimpleEntry simpleEntry = (ActivitySummarySimpleEntry) entry;
        Object value = simpleEntry.getValue();
        if (!(value instanceof Number)) {
            return defaultValue;
        }
        return Double.valueOf(((Number) value).doubleValue());
    }

    public boolean getBoolean(String key, boolean defaultValue) {
        ActivitySummaryEntry entry = this.entries.get(key);
        if (!(entry instanceof ActivitySummarySimpleEntry)) {
            return defaultValue;
        }
        ActivitySummarySimpleEntry simpleEntry = (ActivitySummarySimpleEntry) entry;
        Object value = simpleEntry.getValue();
        if (value instanceof Boolean) {
            return ((Boolean) value).booleanValue();
        }
        if (!(value instanceof String)) {
            return defaultValue;
        }
        return Boolean.parseBoolean((String) value);
    }

    public static ActivitySummaryData fromJson(String string) {
        if (StringUtils.isBlank(string)) {
            return null;
        }
        Type type = new TypeToken<LinkedHashMap<String, ActivitySummaryEntry>>() { // from class: id.icapps.savera.model.ActivitySummaryData.1
        }.getType();
        LinkedHashMap<String, ActivitySummaryEntry> entries = (LinkedHashMap) GSON.fromJson(string, type);
        return new ActivitySummaryData(entries);
    }

    public String toString() {
        return toJson();
    }

    public String toJson() {
        return GSON.toJson(this.entries);
    }
}
