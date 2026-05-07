package id.icapps.savera.service.devices.sony.wena3.protocol.packets.notification.defines;

import android.content.Context;
import id.icapps.savera.C1661R;
import id.icapps.savera.model.AbstractNotificationPattern;

/* loaded from: classes13.dex */
public enum VibrationKind implements AbstractNotificationPattern {
    NONE(0, C1661R.string.prefs_wena3_vibration_none),
    CONTINUOUS(1, C1661R.string.prefs_wena3_vibration_continuous),
    BASIC(2, C1661R.string.prefs_wena3_vibration_basic),
    RAPID(3, C1661R.string.prefs_wena3_vibration_rapid),
    TRIPLE(4, C1661R.string.prefs_wena3_vibration_triple),
    STEP_UP(5, C1661R.string.prefs_wena3_vibration_step_up),
    STEP_DOWN(6, C1661R.string.prefs_wena3_vibration_step_down),
    WARNING(7, C1661R.string.prefs_wena3_vibration_warning),
    SIREN(8, C1661R.string.prefs_wena3_vibration_siren),
    SHORT(9, C1661R.string.prefs_wena3_vibration_short);

    private final int stringId;
    public final byte value;

    VibrationKind(int value, int stringId) {
        this.value = (byte) value;
        this.stringId = stringId;
    }

    @Override // id.icapps.savera.model.AbstractNotificationPattern
    public String getUserReadableName(Context context) {
        return context.getString(this.stringId);
    }

    @Override // id.icapps.savera.model.AbstractNotificationPattern
    public String getValue() {
        return name();
    }
}
