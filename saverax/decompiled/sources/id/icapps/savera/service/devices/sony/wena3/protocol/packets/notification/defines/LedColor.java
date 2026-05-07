package id.icapps.savera.service.devices.sony.wena3.protocol.packets.notification.defines;

import android.content.Context;
import id.icapps.savera.C1661R;
import id.icapps.savera.model.AbstractNotificationPattern;

/* loaded from: classes13.dex */
public enum LedColor implements AbstractNotificationPattern {
    NONE(0, C1661R.string.prefs_wena3_led_none),
    RED(1, C1661R.string.red),
    YELLOW(2, C1661R.string.yellow),
    GREEN(3, C1661R.string.green),
    CYAN(4, C1661R.string.cyan),
    BLUE(5, C1661R.string.blue),
    PURPLE(6, C1661R.string.purple),
    WHITE(7, C1661R.string.white);

    private final int stringId;
    public final byte value;

    LedColor(int value, int stringId) {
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
