package id.icapps.savera.service.devices.sony.wena3.protocol.packets.settings;

import id.icapps.savera.service.devices.sony.wena3.protocol.Wena3Packetable;

/* loaded from: classes9.dex */
public class DayStartHourSetting implements Wena3Packetable {
    public final int dayStartHour;

    public DayStartHourSetting(int dayStartHour) {
        this.dayStartHour = dayStartHour;
    }

    @Override // id.icapps.savera.service.devices.sony.wena3.protocol.Wena3Packetable
    public byte[] toByteArray() {
        return new byte[]{22, (byte) this.dayStartHour};
    }
}
