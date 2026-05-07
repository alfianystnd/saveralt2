package cyanogenmod.app;

import android.content.ThemeVersion;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/* loaded from: classes19.dex */
public class ThemeVersion {
    private static final int CM11 = 1;
    private static final int CM12_PRE_VERSIONING = 2;
    private static final String MIN_SUPPORTED_THEME_VERSION_FIELD_NAME = "MIN_SUPPORTED_THEME_VERSION";
    private static final String THEME_VERSION_CLASS_NAME = "android.content.ThemeVersion";
    private static final String THEME_VERSION_FIELD_NAME = "THEME_VERSION";

    public static int getVersion() {
        try {
            Class<?> themeVersionClass = Class.forName(THEME_VERSION_CLASS_NAME);
            Field themeVersionField = themeVersionClass.getField(THEME_VERSION_FIELD_NAME);
            int version = ((Integer) themeVersionField.get(null)).intValue();
            return version;
        } catch (Exception e) {
            return 2;
        }
    }

    public static int getMinSupportedVersion() {
        try {
            Class<?> themeVersionClass = Class.forName(THEME_VERSION_CLASS_NAME);
            Field themeVersionField = themeVersionClass.getField(MIN_SUPPORTED_THEME_VERSION_FIELD_NAME);
            int getMinSupportedVersion = ((Integer) themeVersionField.get(null)).intValue();
            return getMinSupportedVersion;
        } catch (Exception e) {
            return 2;
        }
    }

    public static ComponentVersion getComponentVersion(ThemeComponent component) {
        int version = getVersion();
        if (version == 1) {
            throw new UnsupportedOperationException();
        }
        if (version == 2) {
            return ThemeVersionImpl2.getDeviceComponentVersion(component);
        }
        return ThemeVersionImpl3.getDeviceComponentVersion(component);
    }

    public static List<ComponentVersion> getComponentVersions() {
        int version = getVersion();
        if (version == 1) {
            throw new UnsupportedOperationException();
        }
        if (version == 2) {
            return ThemeVersionImpl2.getDeviceComponentVersions();
        }
        return ThemeVersionImpl3.getDeviceComponentVersions();
    }

    /* loaded from: classes19.dex */
    public static class ComponentVersion {
        protected ThemeComponent component;
        protected int currentVersion;

        /* renamed from: id, reason: collision with root package name */
        protected int f20id;
        protected int minVersion;
        protected String name;

        protected ComponentVersion(int id2, ThemeComponent component, int targetVersion) {
            this(id2, component, component.name(), targetVersion, targetVersion);
        }

        protected ComponentVersion(int id2, ThemeComponent component, String name, int minVersion, int targetVersion) {
            this.f20id = id2;
            this.component = component;
            this.name = name;
            this.minVersion = minVersion;
            this.currentVersion = targetVersion;
        }

        public ComponentVersion(ComponentVersion copy) {
            this(copy.f20id, copy.component, copy.name, copy.minVersion, copy.currentVersion);
        }

        public int getId() {
            return this.f20id;
        }

        public String getName() {
            return this.name;
        }

        public ThemeComponent getComponent() {
            return this.component;
        }

        public int getMinVersion() {
            return this.minVersion;
        }

        public int getCurrentVersion() {
            return this.currentVersion;
        }
    }

    /* loaded from: classes19.dex */
    private static class ThemeVersionImpl2 {
        private static ArrayList<ComponentVersion> cVersions = new ArrayList<ComponentVersion>() { // from class: cyanogenmod.app.ThemeVersion.ThemeVersionImpl2.1
            {
                add(new ComponentVersion(0, ThemeComponent.OVERLAY, 2));
                add(new ComponentVersion(1, ThemeComponent.BOOT_ANIM, 1));
                add(new ComponentVersion(2, ThemeComponent.WALLPAPER, 1));
                add(new ComponentVersion(3, ThemeComponent.LOCKSCREEN, 1));
                add(new ComponentVersion(4, ThemeComponent.ICON, 1));
                add(new ComponentVersion(5, ThemeComponent.FONT, 1));
                add(new ComponentVersion(6, ThemeComponent.SOUND, 1));
            }
        };

        private ThemeVersionImpl2() {
        }

        public static ComponentVersion getDeviceComponentVersion(ThemeComponent component) {
            Iterator i$ = cVersions.iterator();
            while (i$.hasNext()) {
                ComponentVersion compVersion = i$.next();
                if (compVersion.component.equals(component)) {
                    return new ComponentVersion(compVersion);
                }
            }
            return null;
        }

        public static List<ComponentVersion> getDeviceComponentVersions() {
            ArrayList<ComponentVersion> versions = new ArrayList<>();
            versions.addAll(cVersions);
            return versions;
        }
    }

    /* loaded from: classes19.dex */
    private static class ThemeVersionImpl3 {
        private ThemeVersionImpl3() {
        }

        public static ComponentVersion getDeviceComponentVersion(ThemeComponent component) {
            ThemeVersion.ComponentVersion[] arr$ = ThemeVersion.ComponentVersion.values();
            for (ThemeVersion.ComponentVersion version : arr$) {
                ComponentVersion sdkVersionInfo = fwCompVersionToSdkVersion(version);
                if (sdkVersionInfo.component.equals(component)) {
                    return sdkVersionInfo;
                }
            }
            return null;
        }

        public static List<ComponentVersion> getDeviceComponentVersions() {
            List<ComponentVersion> versions = new ArrayList<>();
            ThemeVersion.ComponentVersion[] arr$ = ThemeVersion.ComponentVersion.values();
            for (ThemeVersion.ComponentVersion version : arr$) {
                versions.add(fwCompVersionToSdkVersion(version));
            }
            return versions;
        }

        public static ComponentVersion fwCompVersionToSdkVersion(ThemeVersion.ComponentVersion version) {
            ThemeComponent component = ThemeComponent.UNKNOWN;
            ThemeComponent[] arr$ = ThemeComponent.values();
            for (ThemeComponent aComponent : arr$) {
                if (aComponent.f19id == version.id) {
                    component = aComponent;
                }
            }
            int id2 = version.id;
            String name = version.name();
            int minVersion = version.minSupportedVersion;
            int targetVersion = version.currentVersion;
            return new ComponentVersion(id2, component, name, minVersion, targetVersion);
        }
    }
}
