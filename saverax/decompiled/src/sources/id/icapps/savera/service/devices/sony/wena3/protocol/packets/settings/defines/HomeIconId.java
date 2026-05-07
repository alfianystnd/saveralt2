package id.icapps.savera.service.devices.sony.wena3.protocol.packets.settings.defines;

import com.google.android.material.internal.ViewUtils;

/* loaded from: classes14.dex */
public enum HomeIconId {
    TIMER(256),
    ALARM(512),
    CLOCK(ViewUtils.EDGE_TO_EDGE_FLAGS),
    ALEXA(1024),
    WENA_PAY(1280),
    QRIO_LOCK(1536),
    EDY(1792),
    NOTIFICATION_COUNT(2048),
    SCHEDULE(2304),
    PEDOMETER(2560),
    SLEEP(2816),
    HEART_RATE(3072),
    VO2MAX(3328),
    STRESS(3584),
    ENERGY(3840),
    SUICA(4096),
    CALORIES(4352),
    RIIIVER(4608),
    MUSIC(4864),
    CAMERA(5120);

    public final short value;

    HomeIconId(int value) {
        this.value = (short) value;
    }
}
