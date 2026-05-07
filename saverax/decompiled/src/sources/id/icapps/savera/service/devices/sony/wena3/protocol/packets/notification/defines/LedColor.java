package id.icapps.savera.service.devices.sony.wena3.protocol.packets.notification.defines;

import android.content.Context;
import id.icapps.savera.R;
import id.icapps.savera.model.AbstractNotificationPattern;

/* loaded from: classes13.dex */
public enum LedColor implements AbstractNotificationPattern {
    NONE(0, R.string.prefs_wena3_led_none),
    RED(1, R.string.red),
    YELLOW(2, R.string.yellow),
    GREEN(3, R.string.green),
    CYAN(4, R.string.cyan),
    BLUE(5, R.string.blue),
    PURPLE(6, R.string.purple),
    WHITE(7, R.string.white);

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
