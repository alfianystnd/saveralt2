package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAwareBase;
import java.io.File;

/* loaded from: classes.dex */
public class FileUtil extends ContextAwareBase {
    static final int BUF_SIZE = 32768;

    public FileUtil(Context context) {
        setContext(context);
    }

    public static boolean createMissingParentDirectories(File file) {
        File parentFile = file.getParentFile();
        if (parentFile == null) {
            return true;
        }
        parentFile.mkdirs();
        return parentFile.exists();
    }

    public static String prefixRelativePath(String str, String str2) {
        return (str == null || OptionHelper.isEmpty(str.trim()) || new File(str2).isAbsolute()) ? str2 : str + "/" + str2;
    }

    /* JADX WARN: Removed duplicated region for block: B:28:0x007b A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:34:? A[SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:35:0x0074 A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    public void copy(java.lang.String r8, java.lang.String r9) throws ch.qos.logback.core.rolling.RolloverFailure {
        /*
            r7 = this;
            r0 = 0
            java.io.BufferedInputStream r1 = new java.io.BufferedInputStream     // Catch: java.lang.Throwable -> L3d java.io.IOException -> L40
            java.io.FileInputStream r2 = new java.io.FileInputStream     // Catch: java.lang.Throwable -> L3d java.io.IOException -> L40
            r2.<init>(r8)     // Catch: java.lang.Throwable -> L3d java.io.IOException -> L40
            r1.<init>(r2)     // Catch: java.lang.Throwable -> L3d java.io.IOException -> L40
            java.io.BufferedOutputStream r2 = new java.io.BufferedOutputStream     // Catch: java.lang.Throwable -> L35 java.io.IOException -> L38
            java.io.FileOutputStream r3 = new java.io.FileOutputStream     // Catch: java.lang.Throwable -> L35 java.io.IOException -> L38
            r3.<init>(r9)     // Catch: java.lang.Throwable -> L35 java.io.IOException -> L38
            r2.<init>(r3)     // Catch: java.lang.Throwable -> L35 java.io.IOException -> L38
            r3 = 32768(0x8000, float:4.5918E-41)
            byte[] r3 = new byte[r3]     // Catch: java.io.IOException -> L33 java.lang.Throwable -> L70
        L1a:
            int r4 = r1.read(r3)     // Catch: java.io.IOException -> L33 java.lang.Throwable -> L70
            r5 = -1
            if (r4 == r5) goto L26
            r5 = 0
            r2.write(r3, r5, r4)     // Catch: java.io.IOException -> L33 java.lang.Throwable -> L70
            goto L1a
        L26:
            r1.close()     // Catch: java.io.IOException -> L33 java.lang.Throwable -> L70
            r2.close()     // Catch: java.lang.Throwable -> L2d java.io.IOException -> L2f
            return
        L2d:
            r8 = move-exception
            goto L72
        L2f:
            r1 = move-exception
            r6 = r1
            r1 = r0
            goto L3b
        L33:
            r0 = move-exception
            goto L44
        L35:
            r8 = move-exception
            r2 = r0
            goto L71
        L38:
            r2 = move-exception
            r6 = r2
            r2 = r0
        L3b:
            r0 = r6
            goto L44
        L3d:
            r8 = move-exception
            r2 = r0
            goto L72
        L40:
            r1 = move-exception
            r2 = r0
            r0 = r1
            r1 = r2
        L44:
            java.lang.StringBuilder r3 = new java.lang.StringBuilder     // Catch: java.lang.Throwable -> L70
            r3.<init>()     // Catch: java.lang.Throwable -> L70
            java.lang.String r4 = "Failed to copy ["
            java.lang.StringBuilder r3 = r3.append(r4)     // Catch: java.lang.Throwable -> L70
            java.lang.StringBuilder r8 = r3.append(r8)     // Catch: java.lang.Throwable -> L70
            java.lang.String r3 = "] to ["
            java.lang.StringBuilder r8 = r8.append(r3)     // Catch: java.lang.Throwable -> L70
            java.lang.StringBuilder r8 = r8.append(r9)     // Catch: java.lang.Throwable -> L70
            java.lang.String r9 = "]"
            java.lang.StringBuilder r8 = r8.append(r9)     // Catch: java.lang.Throwable -> L70
            java.lang.String r8 = r8.toString()     // Catch: java.lang.Throwable -> L70
            r7.addError(r8, r0)     // Catch: java.lang.Throwable -> L70
            ch.qos.logback.core.rolling.RolloverFailure r9 = new ch.qos.logback.core.rolling.RolloverFailure     // Catch: java.lang.Throwable -> L70
            r9.<init>(r8)     // Catch: java.lang.Throwable -> L70
            throw r9     // Catch: java.lang.Throwable -> L70
        L70:
            r8 = move-exception
        L71:
            r0 = r1
        L72:
            if (r0 == 0) goto L79
            r0.close()     // Catch: java.io.IOException -> L78
            goto L79
        L78:
            r9 = move-exception
        L79:
            if (r2 == 0) goto L80
            r2.close()     // Catch: java.io.IOException -> L7f
            goto L80
        L7f:
            r9 = move-exception
        L80:
            throw r8
        */
        throw new UnsupportedOperationException("Method not decompiled: ch.qos.logback.core.util.FileUtil.copy(java.lang.String, java.lang.String):void");
    }
}
