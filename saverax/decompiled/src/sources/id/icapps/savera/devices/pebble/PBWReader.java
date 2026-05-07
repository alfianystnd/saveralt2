package id.icapps.savera.devices.pebble;

import id.icapps.savera.impl.GBDeviceApp;
import id.icapps.savera.util.UriHelper;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes10.dex */
public class PBWReader {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) PBWReader.class);
    private static final HashMap<String, Byte> appFileTypesMap = new HashMap<>();
    private static final HashMap<String, Byte> fwFileTypesMap;
    private GBDeviceApp app;
    private String hwRevision;
    private boolean isFirmware;
    private boolean isLanguage;
    private boolean isValid;
    private JSONObject mAppKeys;
    private short mAppVersion;
    private int mFlags;
    private int mIconId;
    private short mSdkVersion;
    private ArrayList<PebbleInstallable> pebbleInstallables;
    private final UriHelper uriHelper;

    static {
        appFileTypesMap.put("application", (byte) 5);
        appFileTypesMap.put("resources", (byte) 4);
        appFileTypesMap.put("worker", (byte) 7);
        fwFileTypesMap = new HashMap<>();
        fwFileTypesMap.put("firmware", (byte) 1);
        fwFileTypesMap.put("resources", (byte) 3);
    }

    /* JADX WARN: Removed duplicated region for block: B:184:0x01a3 A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:85:0x04f1 A[ADDED_TO_REGION] */
    /* JADX WARN: Removed duplicated region for block: B:99:0x0525 A[Catch: all -> 0x052e, TRY_LEAVE, TryCatch #9 {all -> 0x052e, blocks: (B:88:0x04f7, B:90:0x0500, B:91:0x050d, B:94:0x0504, B:96:0x050a, B:97:0x0521, B:99:0x0525), top: B:83:0x04ef }] */
    /* JADX WARN: Unreachable blocks removed: 2, instructions: 3 */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    public PBWReader(android.net.Uri r34, android.content.Context r35, java.lang.String r36) throws java.io.IOException {
        /*
            Method dump skipped, instructions count: 1352
            To view this dump add '--comments-level debug' option
        */
        throw new UnsupportedOperationException("Method not decompiled: id.icapps.savera.devices.pebble.PBWReader.<init>(android.net.Uri, android.content.Context, java.lang.String):void");
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    /* JADX WARN: Code restructure failed: missing block: B:23:0x007e, code lost:
    
        r5.close();
        r2 = r2 + 1;
     */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    private java.lang.String determinePlatformDir(id.icapps.savera.util.UriHelper r9, java.lang.String r10) throws java.io.IOException {
        /*
            r8 = this;
            java.lang.String r0 = ""
            int r1 = r10.hashCode()
            r2 = 0
            switch(r1) {
                case -1396206315: goto L29;
                case 94623515: goto L1f;
                case 96623556: goto L15;
                case 1668127346: goto Lb;
                default: goto La;
            }
        La:
            goto L33
        Lb:
            java.lang.String r1 = "diorite"
            boolean r1 = r10.equals(r1)
            if (r1 == 0) goto La
            r1 = 2
            goto L34
        L15:
            java.lang.String r1 = "emery"
            boolean r1 = r10.equals(r1)
            if (r1 == 0) goto La
            r1 = 3
            goto L34
        L1f:
            java.lang.String r1 = "chalk"
            boolean r1 = r10.equals(r1)
            if (r1 == 0) goto La
            r1 = 1
            goto L34
        L29:
            java.lang.String r1 = "basalt"
            boolean r1 = r10.equals(r1)
            if (r1 == 0) goto La
            r1 = 0
            goto L34
        L33:
            r1 = -1
        L34:
            java.lang.String r3 = "aplite/"
            java.lang.String r4 = "basalt/"
            switch(r1) {
                case 0: goto L55;
                case 1: goto L4e;
                case 2: goto L47;
                case 3: goto L40;
                default: goto L3b;
            }
        L3b:
            java.lang.String[] r1 = new java.lang.String[]{r3}
            goto L5a
        L40:
            java.lang.String r1 = "emery/"
            java.lang.String[] r1 = new java.lang.String[]{r1, r4}
            goto L5a
        L47:
            java.lang.String r1 = "diorite/"
            java.lang.String[] r1 = new java.lang.String[]{r1, r3}
            goto L5a
        L4e:
            java.lang.String r1 = "chalk/"
            java.lang.String[] r1 = new java.lang.String[]{r1}
            goto L5a
        L55:
            java.lang.String[] r1 = new java.lang.String[]{r4}
        L5a:
            int r3 = r1.length
        L5b:
            if (r2 >= r3) goto L8e
            r4 = r1[r2]
            java.util.zip.ZipInputStream r5 = new java.util.zip.ZipInputStream
            java.io.InputStream r6 = r9.openInputStream()
            r5.<init>(r6)
        L68:
            java.util.zip.ZipEntry r6 = r5.getNextEntry()     // Catch: java.lang.Throwable -> L84
            r7 = r6
            if (r6 == 0) goto L7e
            java.lang.String r6 = r7.getName()     // Catch: java.lang.Throwable -> L84
            boolean r6 = r6.startsWith(r4)     // Catch: java.lang.Throwable -> L84
            if (r6 == 0) goto L68
        L7a:
            r5.close()
            return r4
        L7e:
            r5.close()
            int r2 = r2 + 1
            goto L5b
        L84:
            r2 = move-exception
            r5.close()     // Catch: java.lang.Throwable -> L89
            goto L8d
        L89:
            r3 = move-exception
            r2.addSuppressed(r3)
        L8d:
            throw r2
        L8e:
            return r0
        */
        throw new UnsupportedOperationException("Method not decompiled: id.icapps.savera.devices.pebble.PBWReader.determinePlatformDir(id.icapps.savera.util.UriHelper, java.lang.String):java.lang.String");
    }

    public boolean isFirmware() {
        return this.isFirmware;
    }

    public boolean isLanguage() {
        return this.isLanguage;
    }

    public boolean isValid() {
        return this.isValid;
    }

    public GBDeviceApp getGBDeviceApp() {
        return this.app;
    }

    public InputStream getInputStreamFile(String filename) {
        ZipEntry ze;
        if (this.isLanguage) {
            try {
                return this.uriHelper.openInputStream();
            } catch (FileNotFoundException e) {
                LOG.warn("file not found: " + e);
                return null;
            }
        }
        ZipInputStream zis = null;
        try {
            zis = new ZipInputStream(this.uriHelper.openInputStream());
        } catch (Throwable e2) {
            if (zis != null) {
                try {
                    zis.close();
                } catch (IOException e3) {
                }
            }
            e2.printStackTrace();
        }
        do {
            ze = zis.getNextEntry();
            if (ze == null) {
                zis.close();
                return null;
            }
        } while (!ze.getName().equals(filename));
        return zis;
    }

    public PebbleInstallable[] getPebbleInstallables() {
        if (this.pebbleInstallables == null) {
            return null;
        }
        return (PebbleInstallable[]) this.pebbleInstallables.toArray(new PebbleInstallable[this.pebbleInstallables.size()]);
    }

    public String getHWRevision() {
        return this.hwRevision;
    }

    public short getSdkVersion() {
        return this.mSdkVersion;
    }

    public short getAppVersion() {
        return this.mAppVersion;
    }

    public int getFlags() {
        return this.mFlags;
    }

    public int getIconId() {
        return this.mIconId;
    }

    public JSONObject getAppKeysJSON() {
        return this.mAppKeys;
    }
}
