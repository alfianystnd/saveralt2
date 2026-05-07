package org.slf4j.helpers;

/* loaded from: classes19.dex */
public class Slf4jEnvUtil {
    public static String slf4jVersion() {
        Package pkg = Slf4jEnvUtil.class.getPackage();
        if (pkg == null) {
            return null;
        }
        String pkgVersion = pkg.getImplementationVersion();
        return pkgVersion;
    }
}
