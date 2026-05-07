package id.icapps.savera.service.devices.sony.headphones.protocol.impl.p008v1.params;

import android.content.Context;
import java.util.Locale;

/* loaded from: classes10.dex */
public enum NoiseCancellingOptimizerStatus {
    NOT_RUNNING(0),
    WEARING_CONDITION(1),
    ATMOSPHERIC_PRESSURE(2),
    ANALYZING(16),
    FINISHED(17);

    private final byte code;

    NoiseCancellingOptimizerStatus(int code) {
        this.code = (byte) code;
    }

    public byte getCode() {
        return this.code;
    }

    public String i18n(Context context) {
        String stringName = String.format("sony_anc_optimizer_status_%s", name().toLowerCase(Locale.ROOT));
        int stringId = context.getResources().getIdentifier(stringName, "string", context.getPackageName());
        return context.getString(stringId);
    }

    public static NoiseCancellingOptimizerStatus fromCode(byte code) {
        for (NoiseCancellingOptimizerStatus audioCodec : values()) {
            if (audioCodec.code == code) {
                return audioCodec;
            }
        }
        return null;
    }
}
