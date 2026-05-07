package id.icapps.savera.service.devices.sony.wena3.protocol.packets.notification.defines;

/* loaded from: classes13.dex */
public class VibrationOptions {
    public final boolean continuous;
    public final int count;
    public final VibrationKind kind;

    public VibrationOptions(VibrationKind kind, int count, boolean continuous) {
        this.kind = kind;
        this.count = count;
        this.continuous = continuous;
    }
}
