package id.icapps.savera.impl;

import android.bluetooth.BluetoothDevice;
import android.os.Parcel;
import android.os.ParcelUuid;
import android.os.Parcelable;
import id.icapps.savera.C1661R;
import id.icapps.savera.GBApplication;
import id.icapps.savera.util.AndroidUtils;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes6.dex */
public class GBDeviceCandidate implements Parcelable, Cloneable {
    private BluetoothDevice device;
    private String deviceName;
    private Boolean isBonded;
    private short rssi;
    private ParcelUuid[] serviceUuids;
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) GBDeviceCandidate.class);
    public static final Parcelable.Creator<GBDeviceCandidate> CREATOR = new Parcelable.Creator<GBDeviceCandidate>() { // from class: id.icapps.savera.impl.GBDeviceCandidate.1
        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public GBDeviceCandidate createFromParcel(Parcel in) {
            return new GBDeviceCandidate(in);
        }

        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public GBDeviceCandidate[] newArray(int size) {
            return new GBDeviceCandidate[size];
        }
    };

    public GBDeviceCandidate(BluetoothDevice device, short rssi, ParcelUuid[] serviceUuids) {
        this.isBonded = null;
        this.device = device;
        this.rssi = rssi;
        this.serviceUuids = serviceUuids != null ? serviceUuids : new ParcelUuid[0];
    }

    private GBDeviceCandidate(Parcel in) {
        this.isBonded = null;
        this.device = (BluetoothDevice) in.readParcelable(getClass().getClassLoader());
        if (this.device == null) {
            throw new IllegalStateException("Unable to read state from Parcel");
        }
        this.rssi = (short) in.readInt();
        this.serviceUuids = AndroidUtils.toParcelUuids(in.readParcelableArray(getClass().getClassLoader()));
        this.deviceName = in.readString();
        int isBondedInt = in.readInt();
        if (isBondedInt != -1) {
            this.isBonded = Boolean.valueOf(isBondedInt == 1);
        }
    }

    @Override // android.os.Parcelable
    public void writeToParcel(Parcel parcel, int i) {
        parcel.writeParcelable(this.device, 0);
        parcel.writeInt(this.rssi);
        parcel.writeParcelableArray(this.serviceUuids, 0);
        parcel.writeString(this.deviceName);
        if (this.isBonded == null) {
            parcel.writeInt(-1);
        } else {
            parcel.writeInt(this.isBonded.booleanValue() ? 1 : 0);
        }
    }

    public BluetoothDevice getDevice() {
        return this.device;
    }

    public String getMacAddress() {
        return this.device != null ? this.device.getAddress() : GBApplication.getContext().getString(C1661R.string._unknown_);
    }

    private ParcelUuid[] mergeServiceUuids(ParcelUuid[] serviceUuids, ParcelUuid[] deviceUuids) {
        Set<ParcelUuid> uuids = new LinkedHashSet<>();
        if (serviceUuids != null) {
            uuids.addAll(Arrays.asList(serviceUuids));
        }
        if (deviceUuids != null) {
            uuids.addAll(Arrays.asList(deviceUuids));
        }
        return (ParcelUuid[]) uuids.toArray(new ParcelUuid[0]);
    }

    public void addUuids(ParcelUuid[] newUuids) {
        this.serviceUuids = mergeServiceUuids(this.serviceUuids, newUuids);
    }

    public void setRssi(short rssi) {
        this.rssi = rssi;
    }

    public boolean isBonded() {
        if (this.isBonded == null) {
            try {
                this.isBonded = Boolean.valueOf(this.device.getBondState() == 12);
            } catch (SecurityException e) {
                LOG.error("SecurityException on getBonded");
                this.isBonded = false;
            }
        }
        return this.isBonded.booleanValue();
    }

    public ParcelUuid[] getServiceUuids() {
        return this.serviceUuids;
    }

    public boolean supportsService(UUID aService) {
        ParcelUuid[] uuids = getServiceUuids();
        if (uuids == null || uuids.length == 0) {
            LOG.warn("no cached services available for " + this);
            return false;
        }
        for (ParcelUuid uuid : uuids) {
            if (uuid != null && aService.equals(uuid.getUuid())) {
                return true;
            }
        }
        return false;
    }

    public String getName() {
        if (isNameKnown()) {
            return this.deviceName;
        }
        return "(unknown)";
    }

    public void refreshNameIfUnknown() {
        if (isNameKnown()) {
            return;
        }
        try {
            Method method = this.device.getClass().getMethod("getAliasName", new Class[0]);
            this.deviceName = (String) method.invoke(this.device, new Object[0]);
        } catch (IllegalAccessException e) {
            LOG.warn("Could not get device alias for {}", this.device.getAddress());
        } catch (NoSuchMethodException e2) {
        } catch (InvocationTargetException e3) {
            LOG.warn("Could not get device alias for {}", this.device.getAddress());
        }
        if (this.deviceName == null || this.deviceName.isEmpty()) {
            try {
                this.deviceName = this.device.getName();
            } catch (SecurityException e4) {
                LOG.error("SecurityException on device.getName");
            }
        }
    }

    public boolean isNameKnown() {
        return (this.deviceName == null || this.deviceName.isEmpty()) ? false : true;
    }

    public short getRssi() {
        return this.rssi;
    }

    @Override // android.os.Parcelable
    public int describeContents() {
        return 0;
    }

    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        GBDeviceCandidate that = (GBDeviceCandidate) o;
        return this.device.getAddress().equals(that.device.getAddress());
    }

    public int hashCode() {
        return this.device.getAddress().hashCode() ^ 37;
    }

    public String toString() {
        return getName() + ": " + getMacAddress();
    }

    /* renamed from: clone, reason: merged with bridge method [inline-methods] */
    public GBDeviceCandidate m1174clone() {
        try {
            GBDeviceCandidate clone = (GBDeviceCandidate) super.clone();
            clone.device = this.device;
            clone.rssi = this.rssi;
            clone.serviceUuids = this.serviceUuids;
            clone.deviceName = this.deviceName;
            clone.isBonded = this.isBonded;
            return clone;
        } catch (CloneNotSupportedException e) {
            throw new RuntimeException(e);
        }
    }
}
