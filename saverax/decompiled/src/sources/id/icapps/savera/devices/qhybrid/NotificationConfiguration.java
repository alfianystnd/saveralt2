package id.icapps.savera.devices.qhybrid;

import android.util.Log;
import id.icapps.savera.service.devices.qhybrid.requests.misfit.PlayNotificationRequest;
import java.io.Serializable;

/* loaded from: classes13.dex */
public class NotificationConfiguration implements Serializable {
    private String appName;
    private short hour;

    /* renamed from: id, reason: collision with root package name */
    private long f177id;
    private short min;
    private String packageName;
    private boolean respectSilentMode;
    private short subEye;
    private PlayNotificationRequest.VibrationType vibration;

    NotificationConfiguration(short min, short hour, String packageName, String appName, boolean respectSilentMode, PlayNotificationRequest.VibrationType vibration) {
        this.subEye = (short) -1;
        this.f177id = -1L;
        this.min = min;
        this.hour = hour;
        this.packageName = packageName;
        this.appName = appName;
        this.respectSilentMode = respectSilentMode;
        this.vibration = vibration;
    }

    public NotificationConfiguration(short min, short hour, short subEye, PlayNotificationRequest.VibrationType vibration) {
        this.subEye = (short) -1;
        this.f177id = -1L;
        this.min = min;
        this.hour = hour;
        this.subEye = subEye;
        this.vibration = vibration;
    }

    public NotificationConfiguration(short min, short hour, String packageName, String appName, boolean respectSilentMode, PlayNotificationRequest.VibrationType vibration, long id2) {
        this.subEye = (short) -1;
        this.f177id = -1L;
        this.min = min;
        this.hour = hour;
        this.packageName = packageName;
        this.appName = appName;
        this.respectSilentMode = respectSilentMode;
        this.vibration = vibration;
        this.f177id = id2;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public NotificationConfiguration(String packageName, String appName) {
        this.subEye = (short) -1;
        this.f177id = -1L;
        this.min = (short) -1;
        this.hour = (short) -1;
        this.packageName = packageName;
        this.appName = appName;
        this.respectSilentMode = false;
        this.vibration = PlayNotificationRequest.VibrationType.SINGLE_NORMAL;
        this.f177id = -1L;
    }

    public PlayNotificationRequest.VibrationType getVibration() {
        return this.vibration;
    }

    public void setVibration(PlayNotificationRequest.VibrationType vibration) {
        this.vibration = vibration;
    }

    public long getId() {
        return this.f177id;
    }

    public void setId(long id2) {
        this.f177id = id2;
    }

    public boolean getRespectSilentMode() {
        Log.d("Config", "respect: " + this.respectSilentMode);
        return this.respectSilentMode;
    }

    public void setRespectSilentMode(boolean respectSilentMode) {
        this.respectSilentMode = respectSilentMode;
    }

    public void setMin(short min) {
        this.min = min;
    }

    public void setHour(short hour) {
        this.hour = hour;
    }

    public void setPackageName(String packageName) {
        this.packageName = packageName;
    }

    public void setAppName(String appName) {
        this.appName = appName;
    }

    public short getMin() {
        return this.min;
    }

    public short getHour() {
        return this.hour;
    }

    public short getSubEye() {
        return this.subEye;
    }

    public void setSubEye(short subEye) {
        this.subEye = subEye;
    }

    public String getPackageName() {
        return this.packageName;
    }

    public String getAppName() {
        return this.appName;
    }
}
