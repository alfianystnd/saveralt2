package id.icapps.savera.activities.devicesettings;

import android.os.Parcel;
import android.os.Parcelable;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import p010j$.util.Objects;

/* loaded from: classes7.dex */
public class DeviceSpecificSettings implements Parcelable {
    public static final Parcelable.Creator<DeviceSpecificSettings> CREATOR = new Parcelable.Creator<DeviceSpecificSettings>() { // from class: id.icapps.savera.activities.devicesettings.DeviceSpecificSettings.1
        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public DeviceSpecificSettings createFromParcel(Parcel in) {
            DeviceSpecificSettings deviceSpecificSettings = new DeviceSpecificSettings();
            int numRootScreens = in.readInt();
            for (int i = 0; i < numRootScreens; i++) {
                deviceSpecificSettings.addRootScreen(in.readInt());
            }
            int numSubScreens = in.readInt();
            for (int i2 = 0; i2 < numSubScreens; i2++) {
                String key = in.readString();
                int numScreens = in.readInt();
                int[] screens = new int[numScreens];
                for (int j = 0; j < numScreens; j++) {
                    screens[j] = in.readInt();
                }
                deviceSpecificSettings.addSubScreen(key, screens);
            }
            return deviceSpecificSettings;
        }

        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public DeviceSpecificSettings[] newArray(int size) {
            return new DeviceSpecificSettings[size];
        }
    };
    private final List<Integer> rootScreens = new ArrayList();
    private final Map<String, List<Integer>> subScreens = new LinkedHashMap();

    public DeviceSpecificSettings() {
    }

    public DeviceSpecificSettings(int[] rootScreens) {
        for (int setting : rootScreens) {
            this.rootScreens.add(Integer.valueOf(setting));
        }
    }

    public void addRootScreen(int screen) {
        if (!this.rootScreens.contains(Integer.valueOf(screen))) {
            this.rootScreens.add(Integer.valueOf(screen));
        }
    }

    public List<Integer> addRootScreen(DeviceSpecificSettingsScreen screen) {
        if (!this.rootScreens.contains(Integer.valueOf(screen.getXml()))) {
            this.rootScreens.add(Integer.valueOf(screen.getXml()));
        }
        return addSubScreen(screen, screen.getXml());
    }

    public List<Integer> addRootScreen(DeviceSpecificSettingsScreen screen, int... subScreens) {
        List<Integer> subScreenScreens = addRootScreen(screen);
        for (int subScreen : subScreens) {
            subScreenScreens.add(Integer.valueOf(subScreen));
        }
        return subScreenScreens;
    }

    public void addRootScreen(int index, int screen) {
        this.rootScreens.add(index, Integer.valueOf(screen));
    }

    public List<Integer> addSubScreen(DeviceSpecificSettingsScreen rootScreen, int... screens) {
        return addSubScreen(rootScreen.getKey(), screens);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public List<Integer> addSubScreen(String key, int... screens) {
        if (!this.subScreens.containsKey(key)) {
            this.subScreens.put(key, new ArrayList());
        }
        List<Integer> subscreenPages = (List) Objects.requireNonNull(this.subScreens.get(key));
        for (int screen : screens) {
            if (!subscreenPages.contains(Integer.valueOf(screen))) {
                subscreenPages.add(Integer.valueOf(screen));
            }
        }
        return subscreenPages;
    }

    public void mergeFrom(DeviceSpecificSettings deviceSpecificSettings) {
        for (Integer rootScreen : deviceSpecificSettings.rootScreens) {
            addRootScreen(rootScreen.intValue());
        }
        for (Map.Entry<String, List<Integer>> e : deviceSpecificSettings.subScreens.entrySet()) {
            if (!this.subScreens.containsKey(e.getKey())) {
                this.subScreens.put(e.getKey(), new ArrayList());
            }
            Iterator<Integer> it = e.getValue().iterator();
            while (it.hasNext()) {
                int screen = it.next().intValue();
                ((List) Objects.requireNonNull(this.subScreens.get(e.getKey()))).add(Integer.valueOf(screen));
            }
        }
    }

    public List<Integer> getRootScreens() {
        return this.rootScreens;
    }

    public List<Integer> getScreen(String key) {
        return this.subScreens.get(key);
    }

    public List<Integer> getAllNonRootScreens() {
        List<Integer> allScreens = new ArrayList<>();
        for (List<Integer> screens : this.subScreens.values()) {
            allScreens.addAll(screens);
        }
        allScreens.removeAll(this.rootScreens);
        return allScreens;
    }

    public List<Integer> getAllScreens() {
        List<Integer> allScreens = new ArrayList<>(this.rootScreens);
        for (List<Integer> screens : this.subScreens.values()) {
            allScreens.addAll(screens);
        }
        return allScreens;
    }

    @Override // android.os.Parcelable
    public int describeContents() {
        return 0;
    }

    @Override // android.os.Parcelable
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeInt(this.rootScreens.size());
        for (Integer rootScreen : this.rootScreens) {
            dest.writeInt(rootScreen.intValue());
        }
        dest.writeInt(this.subScreens.size());
        for (Map.Entry<String, List<Integer>> e : this.subScreens.entrySet()) {
            dest.writeString(e.getKey());
            dest.writeInt(e.getValue().size());
            for (Integer s : e.getValue()) {
                dest.writeInt(s.intValue());
            }
        }
    }
}
