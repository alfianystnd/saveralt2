package id.icapps.savera.service.devices.sony.wena3.protocol.packets.settings;

import id.icapps.savera.service.devices.sony.wena3.protocol.Wena3Packetable;
import id.icapps.savera.service.devices.sony.wena3.protocol.packets.settings.defines.VibrationStrength;

/* loaded from: classes9.dex */
public class VibrationSetting implements Wena3Packetable {
    public final boolean smartVibration;
    public final VibrationStrength strength;

    public VibrationSetting(boolean smartVibration, VibrationStrength strength) {
        this.smartVibration = smartVibration;
        this.strength = strength;
    }

    @Override // id.icapps.savera.service.devices.sony.wena3.protocol.Wena3Packetable
    public byte[] toByteArray() {
        return new byte[]{8, (byte) this.strength.ordinal(), this.smartVibration ? (byte) 1 : (byte) 0};
    }
}
