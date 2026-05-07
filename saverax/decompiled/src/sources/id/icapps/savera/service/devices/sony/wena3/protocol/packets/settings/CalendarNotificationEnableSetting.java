package id.icapps.savera.service.devices.sony.wena3.protocol.packets.settings;

import id.icapps.savera.service.devices.sony.wena3.protocol.Wena3Packetable;

/* loaded from: classes9.dex */
public class CalendarNotificationEnableSetting implements Wena3Packetable {
    public final boolean enableCalendar;
    public final boolean enableNotifications;

    public CalendarNotificationEnableSetting(boolean enableCalendar, boolean enableNotifications) {
        this.enableCalendar = enableCalendar;
        this.enableNotifications = enableNotifications;
    }

    @Override // id.icapps.savera.service.devices.sony.wena3.protocol.Wena3Packetable
    public byte[] toByteArray() {
        return new byte[]{18, this.enableNotifications ? (byte) 1 : (byte) 0, this.enableCalendar ? (byte) 1 : (byte) 0};
    }
}
