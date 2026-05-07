package id.icapps.savera.util.backup;

import android.content.SharedPreferences;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.TypeAdapterFactory;
import com.google.gson.typeadapters.RuntimeTypeAdapterFactory;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/* loaded from: classes6.dex */
public class JsonBackupPreferences {
    private static final String BOOLEAN = "Boolean";
    private static final String FLOAT = "Float";
    private static final Gson GSON = new GsonBuilder().registerTypeAdapterFactory(getTypeAdapterFactory()).setPrettyPrinting().serializeNulls().create();
    private static final String HASHSET = "HashSet";
    private static final String INTEGER = "Integer";
    private static final String LONG = "Long";
    private static final String STRING = "String";
    private final Map<String, PreferenceValue> preferences;

    /* loaded from: classes6.dex */
    public interface PreferenceValue {
        void put(SharedPreferences.Editor editor, String str);
    }

    public JsonBackupPreferences(Map<String, PreferenceValue> preferences) {
        this.preferences = preferences;
    }

    public static JsonBackupPreferences fromJson(InputStream inputStream) {
        return (JsonBackupPreferences) GSON.fromJson((Reader) new InputStreamReader(inputStream, StandardCharsets.UTF_8), JsonBackupPreferences.class);
    }

    public String toJson() {
        return GSON.toJson(this);
    }

    public boolean importInto(SharedPreferences sharedPreferences) {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.clear();
        for (Map.Entry<String, PreferenceValue> e : this.preferences.entrySet()) {
            e.getValue().put(editor, e.getKey());
        }
        return editor.commit();
    }

    public static JsonBackupPreferences exportFrom(SharedPreferences sharedPreferences) {
        Map<String, PreferenceValue> values = new HashMap<>();
        for (Map.Entry<String, ?> entry : sharedPreferences.getAll().entrySet()) {
            String key = entry.getKey();
            Object valueObject = entry.getValue();
            if (valueObject != null) {
                String valueType = valueObject.getClass().getSimpleName();
                if (BOOLEAN.equals(valueType)) {
                    values.put(key, new BooleanPreferenceValue(((Boolean) valueObject).booleanValue()));
                } else if (FLOAT.equals(valueType)) {
                    values.put(key, new FloatPreferenceValue(((Float) valueObject).floatValue()));
                } else if (INTEGER.equals(valueType)) {
                    values.put(key, new IntegerPreferenceValue(((Integer) valueObject).intValue()));
                } else if (LONG.equals(valueType)) {
                    values.put(key, new LongPreferenceValue(((Long) valueObject).longValue()));
                } else if (STRING.equals(valueType)) {
                    values.put(key, new StringPreferenceValue((String) valueObject));
                } else if (HASHSET.equals(valueType)) {
                    values.put(key, new StringSetPreferenceValue((HashSet) valueObject));
                } else {
                    throw new IllegalArgumentException("Unknown preference type " + valueType);
                }
            }
        }
        return new JsonBackupPreferences(values);
    }

    /* loaded from: classes6.dex */
    public static class BooleanPreferenceValue implements PreferenceValue {
        private final boolean value;

        public BooleanPreferenceValue(boolean value) {
            this.value = value;
        }

        @Override // id.icapps.savera.util.backup.JsonBackupPreferences.PreferenceValue
        public void put(SharedPreferences.Editor editor, String key) {
            editor.putBoolean(key, this.value);
        }
    }

    /* loaded from: classes6.dex */
    public static class FloatPreferenceValue implements PreferenceValue {
        private final float value;

        public FloatPreferenceValue(float value) {
            this.value = value;
        }

        @Override // id.icapps.savera.util.backup.JsonBackupPreferences.PreferenceValue
        public void put(SharedPreferences.Editor editor, String key) {
            editor.putFloat(key, this.value);
        }
    }

    /* loaded from: classes6.dex */
    public static class IntegerPreferenceValue implements PreferenceValue {
        private final int value;

        public IntegerPreferenceValue(int value) {
            this.value = value;
        }

        @Override // id.icapps.savera.util.backup.JsonBackupPreferences.PreferenceValue
        public void put(SharedPreferences.Editor editor, String key) {
            editor.putInt(key, this.value);
        }
    }

    /* loaded from: classes6.dex */
    public static class LongPreferenceValue implements PreferenceValue {
        private final long value;

        public LongPreferenceValue(long value) {
            this.value = value;
        }

        @Override // id.icapps.savera.util.backup.JsonBackupPreferences.PreferenceValue
        public void put(SharedPreferences.Editor editor, String key) {
            editor.putLong(key, this.value);
        }
    }

    /* loaded from: classes6.dex */
    public static class StringPreferenceValue implements PreferenceValue {
        private final String value;

        public StringPreferenceValue(String value) {
            this.value = value;
        }

        @Override // id.icapps.savera.util.backup.JsonBackupPreferences.PreferenceValue
        public void put(SharedPreferences.Editor editor, String key) {
            editor.putString(key, this.value);
        }
    }

    /* loaded from: classes6.dex */
    public static class StringSetPreferenceValue implements PreferenceValue {
        private final Set<String> value;

        public StringSetPreferenceValue(Set<String> value) {
            this.value = value;
        }

        @Override // id.icapps.savera.util.backup.JsonBackupPreferences.PreferenceValue
        public void put(SharedPreferences.Editor editor, String key) {
            editor.putStringSet(key, new HashSet(this.value));
        }
    }

    public static TypeAdapterFactory getTypeAdapterFactory() {
        return RuntimeTypeAdapterFactory.m387of(PreferenceValue.class, "type").registerSubtype(BooleanPreferenceValue.class, BOOLEAN).registerSubtype(FloatPreferenceValue.class, FLOAT).registerSubtype(IntegerPreferenceValue.class, INTEGER).registerSubtype(LongPreferenceValue.class, LONG).registerSubtype(StringPreferenceValue.class, STRING).registerSubtype(StringSetPreferenceValue.class, HASHSET).recognizeSubtypes();
    }
}
