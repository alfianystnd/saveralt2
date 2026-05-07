package id.icapps.savera.deviceevents;

import ch.qos.logback.core.CoreConstants;
import java.util.UUID;

/* loaded from: classes8.dex */
public class GBDeviceEventAppMessage extends GBDeviceEvent {
    public UUID appUUID;

    /* renamed from: id, reason: collision with root package name */
    public int f28id;
    public String message;
    public int type;
    public static int TYPE_APPMESSAGE = 0;
    public static int TYPE_ACK = 1;
    public static int TYPE_NACK = 2;

    @Override // id.icapps.savera.deviceevents.GBDeviceEvent
    public String toString() {
        return "GBDeviceEventAppMessage{type=" + this.type + ", appUUID=" + this.appUUID + ", message='" + this.message + CoreConstants.SINGLE_QUOTE_CHAR + ", id=" + this.f28id + CoreConstants.CURLY_RIGHT;
    }
}
