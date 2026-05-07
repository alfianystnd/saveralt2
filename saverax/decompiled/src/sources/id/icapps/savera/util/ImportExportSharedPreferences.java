package id.icapps.savera.util;

import android.content.SharedPreferences;
import android.util.Xml;
import com.bumptech.glide.load.Key;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.Writer;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.xmlpull.v1.XmlSerializer;

@Deprecated
/* loaded from: classes3.dex */
public class ImportExportSharedPreferences {
    private static final String NAME = "name";
    private static final String PREFERENCES = "preferences";
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) ImportExportSharedPreferences.class);
    private static final String BOOLEAN = Boolean.class.getSimpleName();
    private static final String FLOAT = Float.class.getSimpleName();
    private static final String INTEGER = Integer.class.getSimpleName();
    private static final String LONG = Long.class.getSimpleName();
    private static final String STRING = String.class.getSimpleName();
    private static final String HASHSET = HashSet.class.getSimpleName();

    public static void exportToFile(SharedPreferences sharedPreferences, File outFile) throws IOException {
        FileWriter outputWriter = new FileWriter(outFile);
        try {
            export(sharedPreferences, outputWriter);
            outputWriter.close();
        } catch (Throwable th) {
            try {
                outputWriter.close();
            } catch (Throwable th2) {
                th.addSuppressed(th2);
            }
            throw th;
        }
    }

    public static void export(SharedPreferences sharedPreferences, Writer writer) throws IOException {
        XmlSerializer serializer = Xml.newSerializer();
        serializer.setOutput(writer);
        serializer.setFeature("http://xmlpull.org/v1/doc/features.html#indent-output", true);
        serializer.startDocument(Key.STRING_CHARSET_NAME, true);
        serializer.startTag("", PREFERENCES);
        for (Map.Entry<String, ?> entry : sharedPreferences.getAll().entrySet()) {
            String key = entry.getKey();
            Object valueObject = entry.getValue();
            if (valueObject != null) {
                String valueType = valueObject.getClass().getSimpleName();
                String value = valueObject.toString();
                serializer.startTag("", valueType);
                serializer.attribute("", "name", key);
                serializer.text(value);
                serializer.endTag("", valueType);
            }
        }
        serializer.endTag("", PREFERENCES);
        serializer.endDocument();
    }

    public static boolean importFromFile(SharedPreferences sharedPreferences, File inFile) throws Exception {
        return importFromReader(sharedPreferences, new FileReader(inFile));
    }

    /* JADX WARN: Code restructure failed: missing block: B:59:0x00cf, code lost:
    
        if (r4.equals(id.icapps.savera.util.GBPrefs.PACKAGE_PEBBLEMSG_BLACKLIST) != false) goto L75;
     */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    public static boolean importFromReader(android.content.SharedPreferences r9, java.io.Reader r10) throws java.lang.Exception {
        /*
            Method dump skipped, instructions count: 508
            To view this dump add '--comments-level debug' option
        */
        throw new UnsupportedOperationException("Method not decompiled: id.icapps.savera.util.ImportExportSharedPreferences.importFromReader(android.content.SharedPreferences, java.io.Reader):boolean");
    }

    private static Set<String> stringToSet(String text) {
        Set<String> ret = new HashSet<>();
        String[] split = text.replace("[", "").replace("]", "").split(",");
        for (String s : split) {
            ret.add(s.trim());
        }
        return ret;
    }
}
