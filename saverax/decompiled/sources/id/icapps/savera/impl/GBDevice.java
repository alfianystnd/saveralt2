package id.icapps.savera.impl;

import android.content.Context;
import android.content.Intent;
import android.os.Parcel;
import android.os.Parcelable;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import id.icapps.savera.C1661R;
import id.icapps.savera.devices.DeviceCoordinator;
import id.icapps.savera.model.BatteryState;
import id.icapps.savera.model.DeviceType;
import id.icapps.savera.model.GenericItem;
import id.icapps.savera.model.ItemWithDetails;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes6.dex */
public class GBDevice implements Parcelable {
    public static final String ACTION_DEVICE_CHANGED = "id.icapps.savera.gbdevice.action.device_changed";
    public static final short BATTERY_ICON_DEFAULT = -1;
    public static final String BATTERY_INDEX = "battery_index";
    public static final short BATTERY_LABEL_DEFAULT = -1;
    public static final short BATTERY_UNKNOWN = -1;
    private static final String DEVINFO_ADDR = "ADDR: ";
    private static final String DEVINFO_ADDR2 = "ADDR2: ";
    private static final String DEVINFO_FW2_VER = "FW2: ";
    private static final String DEVINFO_FW_VER = "FW: ";
    private static final String DEVINFO_HW_VER = "HW: ";
    public static final String EXTRA_DEVICE = "device";
    public static final String EXTRA_UPDATE_SUBJECT = "EXTRA_UPDATE_SUBJECT";
    public static final String EXTRA_UUID = "extraUUID";
    public static final short RSSI_UNKNOWN = 0;
    private final String mAddress;
    private String mAlias;
    private int[] mBatteryIcons;
    private int[] mBatteryLabels;
    private int[] mBatteryLevel;
    private BatteryState[] mBatteryState;
    private float[] mBatteryVoltage;
    private String mBusyTask;
    private List<ItemWithDetails> mDeviceInfos;
    private final DeviceType mDeviceType;
    private HashMap<String, Object> mExtraInfos;
    private String mFirmwareVersion;
    private String mFirmwareVersion2;
    private String mModel;
    private String mName;
    private int mNotificationIconConnected;
    private int mNotificationIconDisconnected;
    private int mNotificationIconLowBattery;
    private short mRssi;
    private State mState;
    private String mVolatileAddress;
    private String parentFolder;
    public static final Parcelable.Creator<GBDevice> CREATOR = new Parcelable.Creator<GBDevice>() { // from class: id.icapps.savera.impl.GBDevice.1
        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public GBDevice createFromParcel(Parcel source) {
            return new GBDevice(source);
        }

        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public GBDevice[] newArray(int size) {
            return new GBDevice[size];
        }
    };
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) GBDevice.class);

    /* loaded from: classes6.dex */
    public enum DeviceUpdateSubject {
        UNKNOWN,
        NOTHING,
        CONNECTION_STATE,
        DEVICE_STATE
    }

    public GBDevice(String address, String name, String alias, String parentFolder, DeviceType deviceType) {
        this(address, null, name, alias, parentFolder, deviceType);
    }

    public GBDevice(String address, String address2, String name, String alias, String parentFolder, DeviceType deviceType) {
        this.mState = State.NOT_CONNECTED;
        this.mBatteryLevel = new int[]{-1, -1, -1};
        this.mBatteryVoltage = new float[]{-1.0f, -1.0f, -1.0f};
        this.mBatteryState = new BatteryState[]{BatteryState.UNKNOWN, BatteryState.UNKNOWN, BatteryState.UNKNOWN};
        this.mBatteryIcons = new int[]{-1, -1, -1};
        this.mBatteryLabels = new int[]{-1, -1, -1};
        this.mRssi = (short) 0;
        this.mNotificationIconConnected = C1661R.drawable.ic_notification;
        this.mNotificationIconDisconnected = C1661R.drawable.ic_notification_disconnected;
        this.mNotificationIconLowBattery = C1661R.drawable.ic_notification_low_battery;
        this.mAddress = address;
        this.mVolatileAddress = address2;
        this.mName = name != null ? name : this.mAddress;
        this.mAlias = alias;
        this.mDeviceType = deviceType;
        this.parentFolder = parentFolder;
        validate();
    }

    private GBDevice(Parcel in) {
        this.mState = State.NOT_CONNECTED;
        this.mBatteryLevel = new int[]{-1, -1, -1};
        this.mBatteryVoltage = new float[]{-1.0f, -1.0f, -1.0f};
        this.mBatteryState = new BatteryState[]{BatteryState.UNKNOWN, BatteryState.UNKNOWN, BatteryState.UNKNOWN};
        this.mBatteryIcons = new int[]{-1, -1, -1};
        this.mBatteryLabels = new int[]{-1, -1, -1};
        this.mRssi = (short) 0;
        this.mNotificationIconConnected = C1661R.drawable.ic_notification;
        this.mNotificationIconDisconnected = C1661R.drawable.ic_notification_disconnected;
        this.mNotificationIconLowBattery = C1661R.drawable.ic_notification_low_battery;
        this.mName = in.readString();
        this.mAlias = in.readString();
        this.parentFolder = in.readString();
        this.mAddress = in.readString();
        this.mVolatileAddress = in.readString();
        this.mDeviceType = DeviceType.values()[in.readInt()];
        this.mFirmwareVersion = in.readString();
        this.mFirmwareVersion2 = in.readString();
        this.mModel = in.readString();
        this.mState = State.values()[in.readInt()];
        this.mBatteryLevel = in.createIntArray();
        this.mBatteryVoltage = in.createFloatArray();
        this.mBatteryState = ordinalsToEnums(in.createIntArray());
        this.mBatteryIcons = in.createIntArray();
        this.mBatteryLabels = in.createIntArray();
        this.mRssi = (short) in.readInt();
        this.mBusyTask = in.readString();
        this.mDeviceInfos = in.readArrayList(getClass().getClassLoader());
        this.mExtraInfos = (HashMap) in.readSerializable();
        this.mNotificationIconConnected = in.readInt();
        this.mNotificationIconDisconnected = in.readInt();
        this.mNotificationIconLowBattery = in.readInt();
        validate();
    }

    public void copyFromDevice(GBDevice device) {
        if (!device.mAddress.equals(this.mAddress)) {
            throw new RuntimeException("Cannot copy from device with other address");
        }
        this.mName = device.mName;
        this.mAlias = device.mAlias;
        this.parentFolder = device.parentFolder;
        this.mVolatileAddress = device.mVolatileAddress;
        this.mFirmwareVersion = device.mFirmwareVersion;
        this.mFirmwareVersion2 = device.mFirmwareVersion2;
        this.mModel = device.mModel;
        this.mState = device.mState;
        this.mBatteryLevel = device.mBatteryLevel;
        this.mBatteryVoltage = device.mBatteryVoltage;
        this.mBatteryState = device.mBatteryState;
        this.mBatteryIcons = device.mBatteryIcons;
        this.mBatteryLabels = device.mBatteryLabels;
        this.mRssi = device.mRssi;
        this.mBusyTask = device.mBusyTask;
        this.mDeviceInfos = device.mDeviceInfos;
        this.mExtraInfos = device.mExtraInfos;
        this.mNotificationIconConnected = device.mNotificationIconConnected;
        this.mNotificationIconDisconnected = device.mNotificationIconDisconnected;
        this.mNotificationIconLowBattery = device.mNotificationIconLowBattery;
    }

    @Override // android.os.Parcelable
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(this.mName);
        dest.writeString(this.mAlias);
        dest.writeString(this.parentFolder);
        dest.writeString(this.mAddress);
        dest.writeString(this.mVolatileAddress);
        dest.writeInt(this.mDeviceType.ordinal());
        dest.writeString(this.mFirmwareVersion);
        dest.writeString(this.mFirmwareVersion2);
        dest.writeString(this.mModel);
        dest.writeInt(this.mState.ordinal());
        dest.writeIntArray(this.mBatteryLevel);
        dest.writeFloatArray(this.mBatteryVoltage);
        dest.writeIntArray(enumsToOrdinals(this.mBatteryState));
        dest.writeIntArray(this.mBatteryIcons);
        dest.writeIntArray(this.mBatteryLabels);
        dest.writeInt(this.mRssi);
        dest.writeString(this.mBusyTask);
        dest.writeList(this.mDeviceInfos);
        dest.writeSerializable(this.mExtraInfos);
        dest.writeInt(this.mNotificationIconConnected);
        dest.writeInt(this.mNotificationIconDisconnected);
        dest.writeInt(this.mNotificationIconLowBattery);
    }

    private void validate() {
        if (getAddress() == null) {
            throw new IllegalArgumentException("address must not be null");
        }
    }

    private int[] enumsToOrdinals(BatteryState[] arrayEnum) {
        int[] ordinals = new int[arrayEnum.length];
        for (int i = 0; i < arrayEnum.length; i++) {
            ordinals[i] = arrayEnum[i].ordinal();
        }
        return ordinals;
    }

    private BatteryState[] ordinalsToEnums(int[] arrayInt) {
        BatteryState[] enums = new BatteryState[arrayInt.length];
        for (int i = 0; i < arrayInt.length; i++) {
            enums[i] = BatteryState.values()[arrayInt[i]];
        }
        return enums;
    }

    public String getParentFolder() {
        return this.parentFolder;
    }

    public void setParentFolder(String parentFolder) {
        this.parentFolder = parentFolder;
    }

    public String getName() {
        return this.mName;
    }

    public String getAlias() {
        return this.mAlias;
    }

    public String getAliasOrName() {
        if (this.mAlias != null && !this.mAlias.equals("")) {
            return this.mAlias;
        }
        return this.mName;
    }

    public void setName(String name) {
        if (name == null) {
            LOG.warn("Ignoring setting of GBDevice name to null for " + this);
        } else {
            this.mName = name;
        }
    }

    public void setAlias(String alias) {
        this.mAlias = alias;
    }

    public String getAddress() {
        return this.mAddress;
    }

    public String getVolatileAddress() {
        return this.mVolatileAddress;
    }

    public String getFirmwareVersion() {
        return this.mFirmwareVersion;
    }

    public String getFirmwareVersion2() {
        return this.mFirmwareVersion2;
    }

    public void setFirmwareVersion(String firmwareVersion) {
        this.mFirmwareVersion = firmwareVersion;
    }

    public void setFirmwareVersion2(String firmwareVersion2) {
        this.mFirmwareVersion2 = firmwareVersion2;
    }

    public void setVolatileAddress(String volatileAddress) {
        this.mVolatileAddress = volatileAddress;
    }

    public String getModel() {
        return this.mModel;
    }

    public void setModel(String model) {
        this.mModel = model;
    }

    public boolean isConnected() {
        return this.mState == State.SCANNED || this.mState.equalsOrHigherThan(State.CONNECTED);
    }

    public boolean isInitializing() {
        return this.mState == State.INITIALIZING;
    }

    public boolean isInitialized() {
        return this.mState == State.SCANNED || this.mState.equalsOrHigherThan(State.INITIALIZED);
    }

    public boolean isConnecting() {
        return this.mState == State.CONNECTING;
    }

    public boolean isBusy() {
        return this.mBusyTask != null;
    }

    public String getBusyTask() {
        return this.mBusyTask;
    }

    public int getNotificationIconConnected() {
        return this.mNotificationIconConnected;
    }

    public void setNotificationIconConnected(int mNotificationIconConnected) {
        this.mNotificationIconConnected = mNotificationIconConnected;
    }

    public int getNotificationIconDisconnected() {
        return this.mNotificationIconDisconnected;
    }

    public void setNotificationIconDisconnected(int notificationIconDisconnected) {
        this.mNotificationIconDisconnected = notificationIconDisconnected;
    }

    public int getNotificationIconLowBattery() {
        return this.mNotificationIconLowBattery;
    }

    public void setNotificationIconLowBattery(int mNotificationIconLowBattery) {
        this.mNotificationIconLowBattery = mNotificationIconLowBattery;
    }

    public void setBusyTask(String task) {
        if (task == null) {
            throw new IllegalArgumentException("busy task must not be null");
        }
        if (this.mBusyTask != null) {
            LOG.warn("Attempt to mark device as busy with: " + task + ", but is already busy with: " + this.mBusyTask);
        }
        LOG.info("Mark device as busy: " + task);
        this.mBusyTask = task;
    }

    public void unsetBusyTask() {
        if (this.mBusyTask == null) {
            LOG.error("Attempt to mark device as not busy anymore, but was not busy before.");
        } else {
            LOG.info("Mark device as NOT busy anymore: " + this.mBusyTask);
            this.mBusyTask = null;
        }
    }

    public State getState() {
        return this.mState;
    }

    public int getStateOrdinal() {
        return this.mState.ordinal();
    }

    public void setState(State state) {
        this.mState = state;
        if (state.ordinal() <= State.CONNECTED.ordinal()) {
            unsetDynamicState();
        }
    }

    private void unsetDynamicState() {
        setBatteryLevel(-1, 0);
        setBatteryLevel(-1, 1);
        setBatteryLevel(-1, 2);
        setBatteryState(BatteryState.UNKNOWN, 0);
        setBatteryState(BatteryState.UNKNOWN, 1);
        setBatteryState(BatteryState.UNKNOWN, 2);
        setFirmwareVersion(null);
        setFirmwareVersion2(null);
        setRssi((short) 0);
        resetExtraInfos();
        if (this.mBusyTask != null) {
            unsetBusyTask();
        }
    }

    public String getStateString(Context context) {
        return getStateString(context, true);
    }

    private String getStateString(Context context, boolean simple) {
        try {
            if (simple) {
                return context.getString(this.mState.getSimpleStringId());
            }
            return context.getString(this.mState.getStringId());
        } catch (Exception e) {
            return context.getString(C1661R.string.unknown_state);
        }
    }

    public DeviceType getType() {
        return this.mDeviceType;
    }

    public DeviceCoordinator getDeviceCoordinator() {
        return this.mDeviceType.getDeviceCoordinator();
    }

    public void setRssi(short rssi) {
        if (rssi < 0) {
            LOG.warn("Illegal RSSI value " + ((int) rssi) + ", setting to RSSI_UNKNOWN");
            this.mRssi = (short) 0;
        } else {
            this.mRssi = rssi;
        }
    }

    public short getRssi() {
        return this.mRssi;
    }

    public void sendDeviceUpdateIntent(Context context) {
        sendDeviceUpdateIntent(context, DeviceUpdateSubject.UNKNOWN);
    }

    public void sendDeviceUpdateIntent(Context context, DeviceUpdateSubject subject) {
        Intent deviceUpdateIntent = new Intent(ACTION_DEVICE_CHANGED);
        deviceUpdateIntent.putExtra(EXTRA_DEVICE, this);
        deviceUpdateIntent.putExtra(EXTRA_UPDATE_SUBJECT, subject);
        LocalBroadcastManager.getInstance(context).sendBroadcast(deviceUpdateIntent);
    }

    @Override // android.os.Parcelable
    public int describeContents() {
        return 0;
    }

    public boolean equals(Object obj) {
        if (obj == this) {
            return true;
        }
        if (obj == null || !(obj instanceof GBDevice)) {
            return false;
        }
        return ((GBDevice) obj).getAddress().equals(this.mAddress);
    }

    public int hashCode() {
        return this.mAddress.hashCode() ^ 37;
    }

    public Object getExtraInfo(String key) {
        if (this.mExtraInfos == null) {
            return null;
        }
        return this.mExtraInfos.get(key);
    }

    public void setExtraInfo(String key, Object info) {
        if (this.mExtraInfos == null) {
            this.mExtraInfos = new HashMap<>();
        }
        this.mExtraInfos.put(key, info);
    }

    public void resetExtraInfos() {
        this.mExtraInfos = null;
    }

    public int getBatteryLevel() {
        return getBatteryLevel(0);
    }

    public int getBatteryLevel(int index) {
        return this.mBatteryLevel[index];
    }

    public void setBatteryLevel(int batteryLevel) {
        setBatteryLevel(batteryLevel, 0);
    }

    public void setBatteryLevel(int batteryLevel, int index) {
        if ((batteryLevel >= 0 && batteryLevel <= 100) || batteryLevel == -1) {
            this.mBatteryLevel[index] = batteryLevel;
        } else {
            LOG.error("Battery level musts be within range 0-100: " + batteryLevel);
        }
    }

    public void setBatteryVoltage(float batteryVoltage) {
        setBatteryVoltage(batteryVoltage, 0);
    }

    public void setBatteryVoltage(float batteryVoltage, int index) {
        if (batteryVoltage >= 0.0f || batteryVoltage == -1.0f) {
            this.mBatteryVoltage[index] = batteryVoltage;
        } else {
            LOG.error("Battery voltage must be > 0: " + batteryVoltage);
        }
    }

    public float getBatteryVoltage() {
        return getBatteryVoltage(0);
    }

    public float getBatteryVoltage(int index) {
        return this.mBatteryVoltage[index];
    }

    public BatteryState getBatteryState() {
        return getBatteryState(0);
    }

    public BatteryState getBatteryState(int index) {
        return this.mBatteryState[index];
    }

    public void setBatteryState(BatteryState mBatteryState) {
        setBatteryState(mBatteryState, 0);
    }

    public void setBatteryState(BatteryState mBatteryState, int index) {
        this.mBatteryState[index] = mBatteryState;
    }

    public int getBatteryIcon(int index) {
        return this.mBatteryIcons[index];
    }

    public void setBatteryIcon(int icon, int index) {
        this.mBatteryIcons[index] = icon;
    }

    public int getBatteryLabel(int index) {
        return this.mBatteryLabels[index];
    }

    public void setBatteryLabel(int label, int index) {
        this.mBatteryLabels[index] = label;
    }

    public int getEnabledDisabledIconResource() {
        if (isInitialized()) {
            return getDeviceCoordinator().getDefaultIconResource();
        }
        return getDeviceCoordinator().getDisabledIconResource();
    }

    public String toString() {
        return "Device " + getName() + ", " + getAddress() + ", " + this.mState;
    }

    public String getShortAddress() {
        String address = getAddress();
        if (address != null) {
            if (address.length() > 5) {
                return address.substring(address.length() - 5);
            }
            return address;
        }
        return "";
    }

    public boolean hasDeviceInfos() {
        return getDeviceInfos().size() > 0;
    }

    public ItemWithDetails getDeviceInfo(String name) {
        for (ItemWithDetails item : getDeviceInfos()) {
            if (name.equals(item.getName())) {
                return item;
            }
        }
        return null;
    }

    public List<ItemWithDetails> getDeviceInfos() {
        List<ItemWithDetails> result = new ArrayList<>();
        if (this.mDeviceInfos != null) {
            result.addAll(this.mDeviceInfos);
        }
        if (this.mName != null) {
            result.add(new GenericItem("DEVICE: ", this.mName));
        }
        if (this.mModel != null) {
            result.add(new GenericItem(DEVINFO_HW_VER, this.mModel));
        }
        if (this.mFirmwareVersion != null) {
            result.add(new GenericItem(DEVINFO_FW_VER, this.mFirmwareVersion));
        }
        if (this.mFirmwareVersion2 != null) {
            result.add(new GenericItem(DEVINFO_FW2_VER, this.mFirmwareVersion2));
        }
        if (this.mAddress != null) {
            result.add(new GenericItem(DEVINFO_ADDR, this.mAddress));
        }
        if (this.mAlias != null) {
            result.add(new GenericItem("ALIAS: ", this.mAlias));
        }
        if (this.mVolatileAddress != null) {
            result.add(new GenericItem(DEVINFO_ADDR2, this.mVolatileAddress));
        }
        Collections.sort(result);
        return result;
    }

    public void setDeviceInfos(List<ItemWithDetails> deviceInfos) {
        this.mDeviceInfos = deviceInfos;
    }

    public void addDeviceInfo(ItemWithDetails info) {
        if (this.mDeviceInfos == null) {
            this.mDeviceInfos = new ArrayList();
        } else {
            int index = this.mDeviceInfos.indexOf(info);
            if (index >= 0) {
                this.mDeviceInfos.set(index, info);
                return;
            }
        }
        this.mDeviceInfos.add(info);
    }

    public boolean removeDeviceInfo(ItemWithDetails info) {
        if (this.mDeviceInfos == null) {
            return false;
        }
        return this.mDeviceInfos.remove(info);
    }

    /* loaded from: classes6.dex */
    public enum State {
        NOT_CONNECTED(C1661R.string.not_connected),
        WAITING_FOR_RECONNECT(C1661R.string.waiting_for_reconnect),
        WAITING_FOR_SCAN(C1661R.string.device_state_waiting_scan),
        SCANNED(C1661R.string.state_scanned),
        CONNECTING(C1661R.string.connecting),
        CONNECTED(C1661R.string.connected, C1661R.string.connecting),
        INITIALIZING(C1661R.string.initializing, C1661R.string.connecting),
        AUTHENTICATION_REQUIRED(C1661R.string.authentication_required),
        AUTHENTICATING(C1661R.string.authenticating),
        INITIALIZED(C1661R.string.initialized, C1661R.string.connected);

        private int simpleStringId;
        private int stringId;

        State(int stringId, int simpleStringId) {
            this.stringId = stringId;
            this.simpleStringId = simpleStringId;
        }

        State(int stringId) {
            this(stringId, stringId);
        }

        public int getStringId() {
            return this.stringId;
        }

        public int getSimpleStringId() {
            return this.simpleStringId;
        }

        public boolean equalsOrHigherThan(State otherState) {
            return compareTo(otherState) >= 0;
        }
    }
}
