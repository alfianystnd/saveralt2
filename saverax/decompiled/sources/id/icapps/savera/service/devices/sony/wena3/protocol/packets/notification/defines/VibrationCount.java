package id.icapps.savera.service.devices.sony.wena3.protocol.packets.notification.defines;

import android.content.Context;
import id.icapps.savera.C1661R;
import id.icapps.savera.model.AbstractNotificationPattern;

/* loaded from: classes13.dex */
public enum VibrationCount implements AbstractNotificationPattern {
    INDEFINITE(0, C1661R.string.prefs_wena3_notification_vibration_repetition_0),
    ONCE(1, C1661R.string.prefs_wena3_notification_vibration_repetition_1),
    TWICE(2, C1661R.string.prefs_wena3_notification_vibration_repetition_2),
    THREE(3, C1661R.string.prefs_wena3_notification_vibration_repetition_3),
    FOUR(4, C1661R.string.prefs_wena3_notification_vibration_repetition_4);

    public int stringId;
    public int value;

    VibrationCount(int value, int stringId) {
        this.value = value;
        this.stringId = stringId;
    }

    @Override // id.icapps.savera.model.AbstractNotificationPattern
    public String getUserReadableName(Context context) {
        return context.getString(this.stringId);
    }

    @Override // id.icapps.savera.model.AbstractNotificationPattern
    public String getValue() {
        return String.valueOf(this.value);
    }
}
