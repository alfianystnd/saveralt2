package id.icapps.savera.service.devices.sony.wena3.protocol.packets.status;

import id.icapps.savera.deviceevents.GBDeviceEventBatteryInfo;

/* loaded from: classes5.dex */
public class BatteryLevelInfo {
    public final int batteryPercentage;

    public BatteryLevelInfo(byte[] packet) {
        this.batteryPercentage = Integer.valueOf(packet[0]).intValue();
    }

    public GBDeviceEventBatteryInfo toDeviceEvent() {
        GBDeviceEventBatteryInfo deviceEventBatteryInfo = new GBDeviceEventBatteryInfo();
        deviceEventBatteryInfo.level = this.batteryPercentage;
        return deviceEventBatteryInfo;
    }
}
