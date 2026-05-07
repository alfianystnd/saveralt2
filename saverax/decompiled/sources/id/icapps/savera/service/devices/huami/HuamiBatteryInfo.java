package id.icapps.savera.service.devices.huami;

import id.icapps.savera.deviceevents.GBDeviceEventBatteryInfo;
import id.icapps.savera.devices.miband.MiBandDateConverter;
import id.icapps.savera.model.BatteryState;
import id.icapps.savera.service.btle.BLETypeConversions;
import id.icapps.savera.service.devices.miband.AbstractInfo;
import java.util.GregorianCalendar;

/* loaded from: classes9.dex */
public class HuamiBatteryInfo extends AbstractInfo {
    public static final byte DEVICE_BATTERY_CHARGING = 1;
    public static final byte DEVICE_BATTERY_NORMAL = 0;

    public HuamiBatteryInfo(byte[] data) {
        super(data);
    }

    public int getLevelInPercent() {
        if (this.mData.length >= 2) {
            return this.mData[1];
        }
        return 50;
    }

    public BatteryState getState() {
        if (this.mData.length >= 3) {
            int value = this.mData[2];
            switch (value) {
                case 0:
                    return BatteryState.BATTERY_NORMAL;
                case 1:
                    return BatteryState.BATTERY_CHARGING;
            }
        }
        return BatteryState.UNKNOWN;
    }

    public int getLastChargeLevelInParcent() {
        if (this.mData.length >= 20) {
            return this.mData[19];
        }
        return 50;
    }

    public GregorianCalendar getLastChargeTime() {
        GregorianCalendar lastCharge = MiBandDateConverter.createCalendar();
        if (this.mData.length >= 18) {
            GregorianCalendar lastCharge2 = BLETypeConversions.rawBytesToCalendar(new byte[]{this.mData[10], this.mData[11], this.mData[12], this.mData[13], this.mData[14], this.mData[15], this.mData[16], this.mData[17]});
            return lastCharge2;
        }
        return lastCharge;
    }

    public int getNumCharges() {
        return -1;
    }

    public GBDeviceEventBatteryInfo toDeviceEvent() {
        GBDeviceEventBatteryInfo deviceEventBatteryInfo = new GBDeviceEventBatteryInfo();
        deviceEventBatteryInfo.level = (short) getLevelInPercent();
        deviceEventBatteryInfo.state = getState();
        deviceEventBatteryInfo.lastChargeTime = getLastChargeTime();
        deviceEventBatteryInfo.numCharges = getNumCharges();
        return deviceEventBatteryInfo;
    }
}
