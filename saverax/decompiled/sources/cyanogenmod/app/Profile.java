package cyanogenmod.app;

import android.content.Context;
import android.media.AudioManager;
import android.os.Parcel;
import android.os.ParcelUuid;
import android.os.Parcelable;
import android.provider.Settings;
import android.text.TextUtils;
import android.util.Log;
import com.android.internal.policy.IKeyguardService;
import cyanogenmod.p002os.Build;
import cyanogenmod.p002os.Concierge;
import cyanogenmod.profiles.AirplaneModeSettings;
import cyanogenmod.profiles.BrightnessSettings;
import cyanogenmod.profiles.ConnectionSettings;
import cyanogenmod.profiles.LockSettings;
import cyanogenmod.profiles.RingModeSettings;
import cyanogenmod.profiles.StreamSettings;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.xmlpull.v1.XmlPullParser;
import org.xmlpull.v1.XmlPullParserException;

/* loaded from: classes19.dex */
public final class Profile implements Parcelable, Comparable {
    public static final Parcelable.Creator<Profile> CREATOR = new Parcelable.Creator<Profile>() { // from class: cyanogenmod.app.Profile.1
        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public Profile createFromParcel(Parcel in) {
            return new Profile(in);
        }

        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public Profile[] newArray(int size) {
            return new Profile[size];
        }
    };
    private static final String TAG = "Profile";
    private Map<Integer, ConnectionSettings> connections;
    private AirplaneModeSettings mAirplaneMode;
    private BrightnessSettings mBrightness;
    private ProfileGroup mDefaultGroup;
    private boolean mDirty;
    private int mDozeMode;
    private int mExpandedDesktopMode;
    private String mName;
    private int mNameResId;
    private int mNotificationLightMode;
    private int mProfileType;
    private RingModeSettings mRingMode;
    private LockSettings mScreenLockMode;
    private ArrayList<UUID> mSecondaryUuids;
    private boolean mStatusBarIndicator;
    private Map<String, ProfileTrigger> mTriggers;
    private UUID mUuid;
    private Map<Integer, ConnectionSettings> networkConnectionSubIds;
    private Map<UUID, ProfileGroup> profileGroups;
    private Map<Integer, StreamSettings> streams;

    /* loaded from: classes19.dex */
    public static class DozeMode {
        public static final int DEFAULT = 0;
        public static final int DISABLE = 2;
        public static final int ENABLE = 1;
    }

    /* loaded from: classes19.dex */
    public static class ExpandedDesktopMode {
        public static final int DEFAULT = 0;
        public static final int DISABLE = 2;
        public static final int ENABLE = 1;
    }

    /* loaded from: classes19.dex */
    public static class LockMode {
        public static final int DEFAULT = 0;
        public static final int DISABLE = 2;
        public static final int INSECURE = 1;
    }

    /* loaded from: classes19.dex */
    public static class NotificationLightMode {
        public static final int DEFAULT = 0;
        public static final int DISABLE = 2;
        public static final int ENABLE = 1;
    }

    /* loaded from: classes19.dex */
    public static class TriggerState {
        public static final int DISABLED = 2;
        public static final int ON_A2DP_CONNECT = 3;
        public static final int ON_A2DP_DISCONNECT = 4;
        public static final int ON_CONNECT = 0;
        public static final int ON_DISCONNECT = 1;
    }

    /* loaded from: classes19.dex */
    public static class TriggerType {
        public static final int BLUETOOTH = 1;
        public static final int WIFI = 0;
    }

    /* loaded from: classes19.dex */
    public static class Type {
        public static final int CONDITIONAL = 1;
        public static final int TOGGLE = 0;
    }

    /* loaded from: classes19.dex */
    public static class ProfileTrigger implements Parcelable {
        public static final Parcelable.Creator<ProfileTrigger> CREATOR = new Parcelable.Creator<ProfileTrigger>() { // from class: cyanogenmod.app.Profile.ProfileTrigger.1
            /* JADX WARN: Can't rename method to resolve collision */
            @Override // android.os.Parcelable.Creator
            public ProfileTrigger createFromParcel(Parcel in) {
                return new ProfileTrigger(in);
            }

            /* JADX WARN: Can't rename method to resolve collision */
            @Override // android.os.Parcelable.Creator
            public ProfileTrigger[] newArray(int size) {
                return new ProfileTrigger[size];
            }
        };
        private String mId;
        private String mName;
        private int mState;
        private int mType;

        public ProfileTrigger(int type, String id2, int state, String name) {
            this.mType = type;
            this.mId = id2;
            this.mState = state;
            this.mName = name;
        }

        private ProfileTrigger(Parcel in) {
            Concierge.ParcelInfo parcelInfo = Concierge.receiveParcel(in);
            int parcelableVersion = parcelInfo.getParcelVersion();
            if (parcelableVersion >= 2) {
                this.mType = in.readInt();
                this.mId = in.readString();
                this.mState = in.readInt();
                this.mName = in.readString();
            }
            parcelInfo.complete();
        }

        @Override // android.os.Parcelable
        public void writeToParcel(Parcel dest, int flags) {
            Concierge.ParcelInfo parcelInfo = Concierge.prepareParcel(dest);
            dest.writeInt(this.mType);
            dest.writeString(this.mId);
            dest.writeInt(this.mState);
            dest.writeString(this.mName);
            parcelInfo.complete();
        }

        @Override // android.os.Parcelable
        public int describeContents() {
            return 0;
        }

        public int getType() {
            return this.mType;
        }

        public String getName() {
            return this.mName;
        }

        public String getId() {
            return this.mId;
        }

        public int getState() {
            return this.mState;
        }

        public void getXmlString(StringBuilder builder, Context context) {
            String itemType = this.mType == 0 ? "wifiAP" : "btDevice";
            builder.append("<");
            builder.append(itemType);
            builder.append(StringUtils.SPACE);
            builder.append(getIdType(this.mType));
            builder.append("=\"");
            builder.append(this.mId);
            builder.append("\" state=\"");
            builder.append(this.mState);
            builder.append("\" name=\"");
            builder.append(this.mName);
            builder.append("\"></");
            builder.append(itemType);
            builder.append(">\n");
        }

        public static ProfileTrigger fromXml(XmlPullParser xpp, Context context) {
            int type;
            String name = xpp.getName();
            if (name.equals("wifiAP")) {
                type = 0;
            } else {
                if (!name.equals("btDevice")) {
                    return null;
                }
                type = 1;
            }
            String id2 = xpp.getAttributeValue(null, getIdType(type));
            int state = Integer.valueOf(xpp.getAttributeValue(null, "state")).intValue();
            String triggerName = xpp.getAttributeValue(null, "name");
            if (triggerName == null) {
                triggerName = id2;
            }
            return new ProfileTrigger(type, id2, state, triggerName);
        }

        private static String getIdType(int type) {
            return type == 0 ? "ssid" : "address";
        }
    }

    public Profile(String name) {
        this(name, -1, UUID.randomUUID());
    }

    public Profile(String name, int nameResId, UUID uuid) {
        this.mSecondaryUuids = new ArrayList<>();
        this.profileGroups = new HashMap();
        this.mStatusBarIndicator = false;
        this.streams = new HashMap();
        this.mTriggers = new HashMap();
        this.connections = new HashMap();
        this.networkConnectionSubIds = new HashMap();
        this.mRingMode = new RingModeSettings();
        this.mAirplaneMode = new AirplaneModeSettings();
        this.mBrightness = new BrightnessSettings();
        this.mScreenLockMode = new LockSettings();
        this.mExpandedDesktopMode = 0;
        this.mDozeMode = 0;
        this.mNotificationLightMode = 0;
        this.mName = name;
        this.mNameResId = nameResId;
        this.mUuid = uuid;
        this.mProfileType = 0;
        this.mDirty = false;
    }

    private Profile(Parcel in) {
        this.mSecondaryUuids = new ArrayList<>();
        this.profileGroups = new HashMap();
        this.mStatusBarIndicator = false;
        this.streams = new HashMap();
        this.mTriggers = new HashMap();
        this.connections = new HashMap();
        this.networkConnectionSubIds = new HashMap();
        this.mRingMode = new RingModeSettings();
        this.mAirplaneMode = new AirplaneModeSettings();
        this.mBrightness = new BrightnessSettings();
        this.mScreenLockMode = new LockSettings();
        this.mExpandedDesktopMode = 0;
        this.mDozeMode = 0;
        this.mNotificationLightMode = 0;
        readFromParcel(in);
    }

    public int getTriggerState(int type, String id2) {
        ProfileTrigger trigger = id2 != null ? this.mTriggers.get(id2) : null;
        if (trigger != null) {
            return trigger.mState;
        }
        return 2;
    }

    public ArrayList<ProfileTrigger> getTriggersFromType(int type) {
        ArrayList<ProfileTrigger> result = new ArrayList<>();
        for (Map.Entry<String, ProfileTrigger> profileTrigger : this.mTriggers.entrySet()) {
            ProfileTrigger trigger = profileTrigger.getValue();
            if (trigger.getType() == type) {
                result.add(trigger);
            }
        }
        return result;
    }

    public void setTrigger(int type, String id2, int state, String name) {
        if (id2 == null || type < 0 || type > 1 || state < 0 || state > 4) {
            return;
        }
        ProfileTrigger trigger = this.mTriggers.get(id2);
        if (state == 2) {
            if (trigger != null) {
                this.mTriggers.remove(id2);
            }
        } else if (trigger != null) {
            trigger.mState = state;
        } else {
            this.mTriggers.put(id2, new ProfileTrigger(type, id2, state, name));
        }
        this.mDirty = true;
    }

    public void setTrigger(ProfileTrigger trigger) {
        setTrigger(trigger.getType(), trigger.getId(), trigger.getState(), trigger.getName());
    }

    @Override // java.lang.Comparable
    public int compareTo(Object obj) {
        Profile tmp = (Profile) obj;
        if (this.mName.compareTo(tmp.mName) < 0) {
            return -1;
        }
        if (this.mName.compareTo(tmp.mName) > 0) {
            return 1;
        }
        return 0;
    }

    public void addProfileGroup(ProfileGroup profileGroup) {
        if (profileGroup == null) {
            return;
        }
        if (profileGroup.isDefaultGroup()) {
            if (this.mDefaultGroup != null) {
                return;
            } else {
                this.mDefaultGroup = profileGroup;
            }
        }
        this.profileGroups.put(profileGroup.getUuid(), profileGroup);
        this.mDirty = true;
    }

    public void removeProfileGroup(UUID uuid) {
        if (!this.profileGroups.get(uuid).isDefaultGroup()) {
            this.profileGroups.remove(uuid);
        } else {
            Log.e(TAG, "Cannot remove default group: " + uuid);
        }
    }

    public ProfileGroup[] getProfileGroups() {
        return (ProfileGroup[]) this.profileGroups.values().toArray(new ProfileGroup[this.profileGroups.size()]);
    }

    public ProfileGroup getProfileGroup(UUID uuid) {
        return this.profileGroups.get(uuid);
    }

    public ProfileGroup getDefaultGroup() {
        return this.mDefaultGroup;
    }

    @Override // android.os.Parcelable
    public int describeContents() {
        return 0;
    }

    @Override // android.os.Parcelable
    public void writeToParcel(Parcel parcel, int i) {
        Concierge.ParcelInfo prepareParcel = Concierge.prepareParcel(parcel);
        if (!TextUtils.isEmpty(this.mName)) {
            parcel.writeInt(1);
            parcel.writeString(this.mName);
        } else {
            parcel.writeInt(0);
        }
        if (this.mNameResId != 0) {
            parcel.writeInt(1);
            parcel.writeInt(this.mNameResId);
        } else {
            parcel.writeInt(0);
        }
        if (this.mUuid != null) {
            parcel.writeInt(1);
            new ParcelUuid(this.mUuid).writeToParcel(parcel, 0);
        } else {
            parcel.writeInt(0);
        }
        if (this.mSecondaryUuids != null && !this.mSecondaryUuids.isEmpty()) {
            ArrayList arrayList = new ArrayList(this.mSecondaryUuids.size());
            Iterator<UUID> it = this.mSecondaryUuids.iterator();
            while (it.hasNext()) {
                arrayList.add(new ParcelUuid(it.next()));
            }
            parcel.writeInt(1);
            parcel.writeParcelableArray((Parcelable[]) arrayList.toArray(new Parcelable[arrayList.size()]), i);
        } else {
            parcel.writeInt(0);
        }
        parcel.writeInt(this.mStatusBarIndicator ? 1 : 0);
        parcel.writeInt(this.mProfileType);
        parcel.writeInt(this.mDirty ? 1 : 0);
        if (this.profileGroups != null && !this.profileGroups.isEmpty()) {
            parcel.writeInt(1);
            parcel.writeTypedArray((Parcelable[]) this.profileGroups.values().toArray(new ProfileGroup[0]), i);
        } else {
            parcel.writeInt(0);
        }
        if (this.streams != null && !this.streams.isEmpty()) {
            parcel.writeInt(1);
            parcel.writeTypedArray((Parcelable[]) this.streams.values().toArray(new StreamSettings[0]), i);
        } else {
            parcel.writeInt(0);
        }
        if (this.connections != null && !this.connections.isEmpty()) {
            parcel.writeInt(1);
            parcel.writeTypedArray((Parcelable[]) this.connections.values().toArray(new ConnectionSettings[0]), i);
        } else {
            parcel.writeInt(0);
        }
        if (this.mRingMode != null) {
            parcel.writeInt(1);
            this.mRingMode.writeToParcel(parcel, 0);
        } else {
            parcel.writeInt(0);
        }
        if (this.mAirplaneMode != null) {
            parcel.writeInt(1);
            this.mAirplaneMode.writeToParcel(parcel, 0);
        } else {
            parcel.writeInt(0);
        }
        if (this.mBrightness != null) {
            parcel.writeInt(1);
            this.mBrightness.writeToParcel(parcel, 0);
        } else {
            parcel.writeInt(0);
        }
        if (this.mScreenLockMode != null) {
            parcel.writeInt(1);
            this.mScreenLockMode.writeToParcel(parcel, 0);
        } else {
            parcel.writeInt(0);
        }
        parcel.writeTypedArray((Parcelable[]) this.mTriggers.values().toArray(new ProfileTrigger[0]), i);
        parcel.writeInt(this.mExpandedDesktopMode);
        parcel.writeInt(this.mDozeMode);
        parcel.writeInt(this.mNotificationLightMode);
        if (this.networkConnectionSubIds != null && !this.networkConnectionSubIds.isEmpty()) {
            parcel.writeInt(1);
            parcel.writeTypedArray((Parcelable[]) this.networkConnectionSubIds.values().toArray(new ConnectionSettings[0]), i);
        } else {
            parcel.writeInt(0);
        }
        prepareParcel.complete();
    }

    public void readFromParcel(Parcel in) {
        Concierge.ParcelInfo parcelInfo = Concierge.receiveParcel(in);
        int parcelableVersion = parcelInfo.getParcelVersion();
        if (parcelableVersion >= 2) {
            if (in.readInt() != 0) {
                this.mName = in.readString();
            }
            if (in.readInt() != 0) {
                this.mNameResId = in.readInt();
            }
            if (in.readInt() != 0) {
                this.mUuid = ((ParcelUuid) ParcelUuid.CREATOR.createFromParcel(in)).getUuid();
            }
            if (in.readInt() != 0) {
                Parcelable[] arr$ = in.readParcelableArray(null);
                for (Parcelable parcel : arr$) {
                    ParcelUuid u = (ParcelUuid) parcel;
                    this.mSecondaryUuids.add(u.getUuid());
                }
            }
            this.mStatusBarIndicator = in.readInt() == 1;
            this.mProfileType = in.readInt();
            this.mDirty = in.readInt() == 1;
            if (in.readInt() != 0) {
                ProfileGroup[] arr$2 = (ProfileGroup[]) in.createTypedArray(ProfileGroup.CREATOR);
                for (ProfileGroup group : arr$2) {
                    this.profileGroups.put(group.getUuid(), group);
                    if (group.isDefaultGroup()) {
                        this.mDefaultGroup = group;
                    }
                }
            }
            if (in.readInt() != 0) {
                StreamSettings[] arr$3 = (StreamSettings[]) in.createTypedArray(StreamSettings.CREATOR);
                for (StreamSettings stream : arr$3) {
                    this.streams.put(Integer.valueOf(stream.getStreamId()), stream);
                }
            }
            if (in.readInt() != 0) {
                ConnectionSettings[] arr$4 = (ConnectionSettings[]) in.createTypedArray(ConnectionSettings.CREATOR);
                for (ConnectionSettings connection : arr$4) {
                    this.connections.put(Integer.valueOf(connection.getConnectionId()), connection);
                }
            }
            if (in.readInt() != 0) {
                this.mRingMode = RingModeSettings.CREATOR.createFromParcel(in);
            }
            if (in.readInt() != 0) {
                this.mAirplaneMode = AirplaneModeSettings.CREATOR.createFromParcel(in);
            }
            if (in.readInt() != 0) {
                this.mBrightness = BrightnessSettings.CREATOR.createFromParcel(in);
            }
            if (in.readInt() != 0) {
                this.mScreenLockMode = LockSettings.CREATOR.createFromParcel(in);
            }
            ProfileTrigger[] arr$5 = (ProfileTrigger[]) in.createTypedArray(ProfileTrigger.CREATOR);
            for (ProfileTrigger trigger : arr$5) {
                this.mTriggers.put(trigger.mId, trigger);
            }
            this.mExpandedDesktopMode = in.readInt();
            this.mDozeMode = in.readInt();
        }
        if (parcelableVersion >= 5) {
            this.mNotificationLightMode = in.readInt();
            if (in.readInt() != 0) {
                ConnectionSettings[] arr$6 = (ConnectionSettings[]) in.createTypedArray(ConnectionSettings.CREATOR);
                for (ConnectionSettings connection2 : arr$6) {
                    this.networkConnectionSubIds.put(Integer.valueOf(connection2.getSubId()), connection2);
                }
            }
        }
        parcelInfo.complete();
    }

    public String getName() {
        return this.mName;
    }

    public void setName(String name) {
        this.mName = name;
        this.mNameResId = -1;
        this.mDirty = true;
    }

    public int getProfileType() {
        return this.mProfileType;
    }

    public void setProfileType(int type) {
        this.mProfileType = type;
        this.mDirty = true;
    }

    public UUID getUuid() {
        if (this.mUuid == null) {
            this.mUuid = UUID.randomUUID();
        }
        return this.mUuid;
    }

    public UUID[] getSecondaryUuids() {
        return (UUID[]) this.mSecondaryUuids.toArray(new UUID[this.mSecondaryUuids.size()]);
    }

    public void setSecondaryUuids(List<UUID> uuids) {
        this.mSecondaryUuids.clear();
        if (uuids != null) {
            this.mSecondaryUuids.addAll(uuids);
            this.mDirty = true;
        }
    }

    public void addSecondaryUuid(UUID uuid) {
        if (uuid != null) {
            this.mSecondaryUuids.add(uuid);
            this.mDirty = true;
        }
    }

    public boolean getStatusBarIndicator() {
        return this.mStatusBarIndicator;
    }

    public void setStatusBarIndicator(boolean newStatusBarIndicator) {
        this.mStatusBarIndicator = newStatusBarIndicator;
        this.mDirty = true;
    }

    public boolean isConditionalType() {
        return this.mProfileType == 1;
    }

    public void setConditionalType() {
        this.mProfileType = 1;
        this.mDirty = true;
    }

    public RingModeSettings getRingMode() {
        return this.mRingMode;
    }

    public void setRingMode(RingModeSettings descriptor) {
        this.mRingMode = descriptor;
        this.mDirty = true;
    }

    public LockSettings getScreenLockMode() {
        return this.mScreenLockMode;
    }

    public void setScreenLockMode(LockSettings screenLockMode) {
        this.mScreenLockMode = screenLockMode;
        this.mDirty = true;
    }

    public int getExpandedDesktopMode() {
        return this.mExpandedDesktopMode;
    }

    public void setExpandedDesktopMode(int expandedDesktopMode) {
        if (expandedDesktopMode < 0 || expandedDesktopMode > 2) {
            this.mExpandedDesktopMode = 0;
        } else {
            this.mExpandedDesktopMode = expandedDesktopMode;
        }
        this.mDirty = true;
    }

    public int getDozeMode() {
        return this.mDozeMode;
    }

    public void setDozeMode(int dozeMode) {
        if (dozeMode < 0 || dozeMode > 2) {
            this.mDozeMode = 0;
        } else {
            this.mDozeMode = dozeMode;
        }
        this.mDirty = true;
    }

    public int getNotificationLightMode() {
        return this.mNotificationLightMode;
    }

    public void setNotificationLightMode(int notificationLightMode) {
        if (notificationLightMode < 0 || notificationLightMode > 2) {
            this.mNotificationLightMode = 0;
        } else {
            this.mNotificationLightMode = notificationLightMode;
        }
        this.mDirty = true;
    }

    public AirplaneModeSettings getAirplaneMode() {
        return this.mAirplaneMode;
    }

    public void setAirplaneMode(AirplaneModeSettings descriptor) {
        this.mAirplaneMode = descriptor;
        this.mDirty = true;
    }

    public BrightnessSettings getBrightness() {
        return this.mBrightness;
    }

    public void setBrightness(BrightnessSettings descriptor) {
        this.mBrightness = descriptor;
        this.mDirty = true;
    }

    public boolean isDirty() {
        if (this.mDirty) {
            return true;
        }
        for (ProfileGroup group : this.profileGroups.values()) {
            if (group.isDirty()) {
                return true;
            }
        }
        for (StreamSettings stream : this.streams.values()) {
            if (stream.isDirty()) {
                return true;
            }
        }
        for (ConnectionSettings conn : this.connections.values()) {
            if (conn.isDirty()) {
                return true;
            }
        }
        for (ConnectionSettings conn2 : this.networkConnectionSubIds.values()) {
            if (conn2.isDirty()) {
                return true;
            }
        }
        return this.mRingMode.isDirty() || this.mAirplaneMode.isDirty() || this.mBrightness.isDirty();
    }

    public void getXmlString(StringBuilder builder, Context context) {
        builder.append("<profile ");
        if (this.mNameResId > 0) {
            builder.append("nameres=\"");
            builder.append(context.getResources().getResourceEntryName(this.mNameResId));
        } else {
            builder.append("name=\"");
            builder.append(TextUtils.htmlEncode(getName()));
        }
        builder.append("\" uuid=\"");
        builder.append(TextUtils.htmlEncode(getUuid().toString()));
        builder.append("\">\n");
        builder.append("<uuids>");
        Iterator i$ = this.mSecondaryUuids.iterator();
        while (i$.hasNext()) {
            UUID u = i$.next();
            builder.append("<uuid>");
            builder.append(TextUtils.htmlEncode(u.toString()));
            builder.append("</uuid>");
        }
        builder.append("</uuids>\n");
        builder.append("<profiletype>");
        builder.append(getProfileType() == 0 ? "toggle" : "conditional");
        builder.append("</profiletype>\n");
        builder.append("<statusbar>");
        builder.append(getStatusBarIndicator() ? BooleanUtils.YES : BooleanUtils.f877NO);
        builder.append("</statusbar>\n");
        if (this.mScreenLockMode != null) {
            builder.append("<screen-lock-mode>");
            this.mScreenLockMode.writeXmlString(builder, context);
            builder.append("</screen-lock-mode>\n");
        }
        builder.append("<expanded-desktop-mode>");
        builder.append(this.mExpandedDesktopMode);
        builder.append("</expanded-desktop-mode>\n");
        builder.append("<doze-mode>");
        builder.append(this.mDozeMode);
        builder.append("</doze-mode>\n");
        builder.append("<notification-light-mode>");
        builder.append(this.mNotificationLightMode);
        builder.append("</notification-light-mode>\n");
        this.mAirplaneMode.getXmlString(builder, context);
        this.mBrightness.getXmlString(builder, context);
        this.mRingMode.getXmlString(builder, context);
        for (ProfileGroup pGroup : this.profileGroups.values()) {
            pGroup.getXmlString(builder, context);
        }
        for (StreamSettings sd : this.streams.values()) {
            sd.getXmlString(builder, context);
        }
        for (ConnectionSettings cs : this.connections.values()) {
            cs.getXmlString(builder, context);
        }
        for (ConnectionSettings cs2 : this.networkConnectionSubIds.values()) {
            cs2.getXmlString(builder, context);
        }
        if (!this.mTriggers.isEmpty()) {
            builder.append("<triggers>\n");
            for (ProfileTrigger trigger : this.mTriggers.values()) {
                trigger.getXmlString(builder, context);
            }
            builder.append("</triggers>\n");
        }
        builder.append("</profile>\n");
        this.mDirty = false;
    }

    private static List<UUID> readSecondaryUuidsFromXml(XmlPullParser xpp, Context context) throws XmlPullParserException, IOException {
        ArrayList<UUID> uuids = new ArrayList<>();
        int event = xpp.next();
        while (true) {
            if (event != 3 || !xpp.getName().equals("uuids")) {
                if (event == 2) {
                    String name = xpp.getName();
                    if (name.equals(ProfileManager.EXTRA_PROFILE_UUID)) {
                        try {
                            uuids.add(UUID.fromString(xpp.nextText()));
                        } catch (IllegalArgumentException e) {
                            Log.w(TAG, "UUID not recognized");
                        } catch (NullPointerException e2) {
                            Log.w(TAG, "Null Pointer - invalid UUID");
                        }
                    }
                }
                event = xpp.next();
            } else {
                return uuids;
            }
        }
    }

    private static void readTriggersFromXml(XmlPullParser xpp, Context context, Profile profile) throws XmlPullParserException, IOException {
        int event = xpp.next();
        while (true) {
            if (event != 3 || !xpp.getName().equals("triggers")) {
                if (event == 2) {
                    ProfileTrigger trigger = ProfileTrigger.fromXml(xpp, context);
                    if (trigger != null) {
                        profile.mTriggers.put(trigger.mId, trigger);
                    }
                } else if (event == 1) {
                    throw new IOException("Premature end of file while parsing triggers");
                }
                event = xpp.next();
            } else {
                return;
            }
        }
    }

    public void validateRingtones(Context context) {
        for (ProfileGroup pg : this.profileGroups.values()) {
            pg.validateOverrideUris(context);
        }
    }

    public static Profile fromXml(XmlPullParser xmlPullParser, Context context) throws XmlPullParserException, IOException {
        String attributeValue = xmlPullParser.getAttributeValue(null, "nameres");
        int i = -1;
        String str = null;
        if (attributeValue != null && (i = context.getResources().getIdentifier(attributeValue, "string", "cyanogenmod.platform")) > 0) {
            str = context.getResources().getString(i);
        }
        if (str == null) {
            str = xmlPullParser.getAttributeValue(null, "name");
        }
        UUID randomUUID = UUID.randomUUID();
        try {
            randomUUID = UUID.fromString(xmlPullParser.getAttributeValue(null, ProfileManager.EXTRA_PROFILE_UUID));
        } catch (IllegalArgumentException e) {
            Log.w(TAG, "UUID not recognized for " + str + ".  New UUID generated: " + randomUUID.toString());
        } catch (NullPointerException e2) {
            Log.w(TAG, "Null Pointer - UUID not found for " + str + ".  New UUID generated: " + randomUUID.toString());
        }
        Profile profile = new Profile(str, i, randomUUID);
        int next = xmlPullParser.next();
        while (next != 3) {
            if (next == 2) {
                String name = xmlPullParser.getName();
                if (name.equals("uuids")) {
                    profile.setSecondaryUuids(readSecondaryUuidsFromXml(xmlPullParser, context));
                }
                if (name.equals("statusbar")) {
                    profile.setStatusBarIndicator(xmlPullParser.nextText().equals(BooleanUtils.YES));
                }
                if (name.equals("profiletype")) {
                    profile.setProfileType(1 ^ (xmlPullParser.nextText().equals("toggle") ? 1 : 0));
                }
                if (name.equals("ringModeDescriptor")) {
                    profile.setRingMode(RingModeSettings.fromXml(xmlPullParser, context));
                }
                if (name.equals("airplaneModeDescriptor")) {
                    profile.setAirplaneMode(AirplaneModeSettings.fromXml(xmlPullParser, context));
                }
                if (name.equals("brightnessDescriptor")) {
                    profile.setBrightness(BrightnessSettings.fromXml(xmlPullParser, context));
                }
                if (name.equals("screen-lock-mode")) {
                    profile.setScreenLockMode(new LockSettings(Integer.valueOf(xmlPullParser.nextText()).intValue()));
                }
                if (name.equals("expanded-desktop-mode")) {
                    profile.setExpandedDesktopMode(Integer.valueOf(xmlPullParser.nextText()).intValue());
                }
                if (name.equals("doze-mode")) {
                    profile.setDozeMode(Integer.valueOf(xmlPullParser.nextText()).intValue());
                }
                if (name.equals("notification-light-mode")) {
                    profile.setNotificationLightMode(Integer.valueOf(xmlPullParser.nextText()).intValue());
                }
                if (name.equals("profileGroup")) {
                    profile.addProfileGroup(ProfileGroup.fromXml(xmlPullParser, context));
                }
                if (name.equals("streamDescriptor")) {
                    profile.setStreamSettings(StreamSettings.fromXml(xmlPullParser, context));
                }
                if (name.equals("connectionDescriptor")) {
                    ConnectionSettings fromXml = ConnectionSettings.fromXml(xmlPullParser, context);
                    if (Build.CM_VERSION.SDK_INT >= 5 && fromXml.getConnectionId() == 9) {
                        profile.networkConnectionSubIds.put(Integer.valueOf(fromXml.getSubId()), fromXml);
                    } else {
                        profile.connections.put(Integer.valueOf(fromXml.getConnectionId()), fromXml);
                    }
                }
                if (name.equals("triggers")) {
                    readTriggersFromXml(xmlPullParser, context, profile);
                }
            } else if (next == 1) {
                throw new IOException("Premature end of file while parsing profle:" + str);
            }
            next = xmlPullParser.next();
        }
        profile.mDirty = false;
        return profile;
    }

    public void doSelect(Context context, IKeyguardService keyguardService) {
        AudioManager am = (AudioManager) context.getSystemService("audio");
        Iterator i$ = this.streams.values().iterator();
        while (true) {
            if (!i$.hasNext()) {
                break;
            }
            StreamSettings sd = i$.next();
            if (sd.isOverride()) {
                am.setStreamVolume(sd.getStreamId(), sd.getValue(), 0);
            }
        }
        for (ConnectionSettings cs : this.connections.values()) {
            if (cs.isOverride()) {
                cs.processOverride(context);
            }
        }
        for (ConnectionSettings cs2 : this.networkConnectionSubIds.values()) {
            if (cs2.isOverride()) {
                cs2.processOverride(context);
            }
        }
        this.mRingMode.processOverride(context);
        this.mAirplaneMode.processOverride(context);
        this.mBrightness.processOverride(context);
        if (keyguardService != null) {
            this.mScreenLockMode.processOverride(context, keyguardService);
        } else {
            Log.e(TAG, "cannot process screen lock override without a keyguard service.");
        }
        if (this.mDozeMode != 0) {
            Settings.Secure.putIntForUser(context.getContentResolver(), "doze_enabled", this.mDozeMode == 1 ? 1 : 0, -2);
        }
        if (this.mNotificationLightMode != 0) {
            Settings.System.putIntForUser(context.getContentResolver(), "notification_light_pulse", this.mNotificationLightMode == 1 ? 1 : 0, -2);
        }
    }

    public StreamSettings getSettingsForStream(int streamId) {
        return this.streams.get(Integer.valueOf(streamId));
    }

    public void setStreamSettings(StreamSettings descriptor) {
        this.streams.put(Integer.valueOf(descriptor.getStreamId()), descriptor);
        this.mDirty = true;
    }

    public Collection<StreamSettings> getStreamSettings() {
        return this.streams.values();
    }

    public ConnectionSettings getSettingsForConnection(int connectionId) {
        if (connectionId == 9) {
            if (this.networkConnectionSubIds.size() > 1) {
                throw new UnsupportedOperationException("Use getConnectionSettingsWithSubId for MSIM devices!");
            }
            return this.networkConnectionSubIds.values().iterator().next();
        }
        return this.connections.get(Integer.valueOf(connectionId));
    }

    public ConnectionSettings getConnectionSettingWithSubId(int subId) {
        return this.networkConnectionSubIds.get(Integer.valueOf(subId));
    }

    public void setConnectionSettings(ConnectionSettings descriptor) {
        if (descriptor.getConnectionId() == 9) {
            this.networkConnectionSubIds.put(Integer.valueOf(descriptor.getSubId()), descriptor);
        } else {
            this.connections.put(Integer.valueOf(descriptor.getConnectionId()), descriptor);
        }
        this.mDirty = true;
    }

    public Collection<ConnectionSettings> getConnectionSettings() {
        List<ConnectionSettings> combinedList = new ArrayList<>();
        combinedList.addAll(this.connections.values());
        combinedList.addAll(this.networkConnectionSubIds.values());
        return combinedList;
    }
}
