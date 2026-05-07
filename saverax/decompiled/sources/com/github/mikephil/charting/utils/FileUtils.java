package com.github.mikephil.charting.utils;

import android.content.res.AssetManager;
import android.os.Environment;
import android.util.Log;
import com.bumptech.glide.load.Key;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.data.Entry;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;

/* loaded from: classes.dex */
public class FileUtils {
    private static final String LOG = "MPChart-FileUtils";

    public static List<Entry> loadEntriesFromFile(String path) {
        File sdcard = Environment.getExternalStorageDirectory();
        File file = new File(sdcard, path);
        List<Entry> entries = new ArrayList<>();
        try {
            BufferedReader br = new BufferedReader(new FileReader(file));
            while (true) {
                String line = br.readLine();
                if (line == null) {
                    break;
                }
                String[] split = line.split("#");
                if (split.length <= 2) {
                    entries.add(new Entry(Float.parseFloat(split[0]), Integer.parseInt(split[1])));
                } else {
                    float[] vals = new float[split.length - 1];
                    for (int i = 0; i < vals.length; i++) {
                        vals[i] = Float.parseFloat(split[i]);
                    }
                    entries.add(new BarEntry(Integer.parseInt(split[split.length - 1]), vals));
                }
            }
        } catch (IOException e) {
            Log.e(LOG, e.toString());
        }
        return entries;
    }

    public static List<Entry> loadEntriesFromAssets(AssetManager am, String path) {
        List<Entry> entries = new ArrayList<>();
        BufferedReader reader = null;
        try {
            try {
                try {
                    reader = new BufferedReader(new InputStreamReader(am.open(path), Key.STRING_CHARSET_NAME));
                    for (String line = reader.readLine(); line != null; line = reader.readLine()) {
                        String[] split = line.split("#");
                        if (split.length <= 2) {
                            entries.add(new Entry(Float.parseFloat(split[1]), Float.parseFloat(split[0])));
                        } else {
                            float[] vals = new float[split.length - 1];
                            for (int i = 0; i < vals.length; i++) {
                                vals[i] = Float.parseFloat(split[i]);
                            }
                            entries.add(new BarEntry(Integer.parseInt(split[split.length - 1]), vals));
                        }
                    }
                    reader.close();
                } catch (IOException e) {
                    Log.e(LOG, e.toString());
                    if (reader != null) {
                        reader.close();
                    }
                }
            } catch (Throwable th) {
                if (reader != null) {
                    try {
                        reader.close();
                    } catch (IOException e2) {
                        Log.e(LOG, e2.toString());
                    }
                }
                throw th;
            }
        } catch (IOException e3) {
            Log.e(LOG, e3.toString());
        }
        return entries;
    }

    public static void saveToSdCard(List<Entry> entries, String path) {
        File sdcard = Environment.getExternalStorageDirectory();
        File saved = new File(sdcard, path);
        if (!saved.exists()) {
            try {
                saved.createNewFile();
            } catch (IOException e) {
                Log.e(LOG, e.toString());
            }
        }
        try {
            BufferedWriter buf = new BufferedWriter(new FileWriter(saved, true));
            for (Entry e2 : entries) {
                buf.append((CharSequence) (e2.getY() + "#" + e2.getX()));
                buf.newLine();
            }
            buf.close();
        } catch (IOException e3) {
            Log.e(LOG, e3.toString());
        }
    }

    public static List<BarEntry> loadBarEntriesFromAssets(AssetManager am, String path) {
        List<BarEntry> entries = new ArrayList<>();
        BufferedReader reader = null;
        try {
            try {
                try {
                    reader = new BufferedReader(new InputStreamReader(am.open(path), Key.STRING_CHARSET_NAME));
                    for (String line = reader.readLine(); line != null; line = reader.readLine()) {
                        String[] split = line.split("#");
                        entries.add(new BarEntry(Float.parseFloat(split[1]), Float.parseFloat(split[0])));
                    }
                    reader.close();
                } catch (IOException e) {
                    Log.e(LOG, e.toString());
                    if (reader != null) {
                        reader.close();
                    }
                }
            } catch (IOException e2) {
                Log.e(LOG, e2.toString());
            }
            return entries;
        } catch (Throwable th) {
            if (reader != null) {
                try {
                    reader.close();
                } catch (IOException e3) {
                    Log.e(LOG, e3.toString());
                }
            }
            throw th;
        }
    }
}
