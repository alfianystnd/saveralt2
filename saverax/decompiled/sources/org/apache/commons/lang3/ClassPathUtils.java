package org.apache.commons.lang3;

import ch.qos.logback.core.CoreConstants;
import id.icapps.savera.activities.files.FileManagerActivity;
import p010j$.util.Objects;

/* loaded from: classes19.dex */
public class ClassPathUtils {
    public static String packageToPath(String path) {
        return ((String) Objects.requireNonNull(path, FileManagerActivity.EXTRA_PATH)).replace('.', '/');
    }

    public static String pathToPackage(String path) {
        return ((String) Objects.requireNonNull(path, FileManagerActivity.EXTRA_PATH)).replace('/', '.');
    }

    public static String toFullyQualifiedName(Class<?> context, String resourceName) {
        Objects.requireNonNull(context, CoreConstants.CONTEXT_SCOPE_VALUE);
        Objects.requireNonNull(resourceName, "resourceName");
        return toFullyQualifiedName(context.getPackage(), resourceName);
    }

    public static String toFullyQualifiedName(Package context, String resourceName) {
        Objects.requireNonNull(context, CoreConstants.CONTEXT_SCOPE_VALUE);
        Objects.requireNonNull(resourceName, "resourceName");
        return context.getName() + "." + resourceName;
    }

    public static String toFullyQualifiedPath(Class<?> context, String resourceName) {
        Objects.requireNonNull(context, CoreConstants.CONTEXT_SCOPE_VALUE);
        Objects.requireNonNull(resourceName, "resourceName");
        return toFullyQualifiedPath(context.getPackage(), resourceName);
    }

    public static String toFullyQualifiedPath(Package context, String resourceName) {
        Objects.requireNonNull(context, CoreConstants.CONTEXT_SCOPE_VALUE);
        Objects.requireNonNull(resourceName, "resourceName");
        return packageToPath(context.getName()) + "/" + resourceName;
    }

    @Deprecated
    public ClassPathUtils() {
    }
}
