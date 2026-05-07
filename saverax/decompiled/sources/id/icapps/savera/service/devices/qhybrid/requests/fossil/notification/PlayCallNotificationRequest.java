package id.icapps.savera.service.devices.qhybrid.requests.fossil.notification;

import id.icapps.savera.service.devices.qhybrid.adapter.fossil.FossilWatchAdapter;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;

/* loaded from: classes8.dex */
public class PlayCallNotificationRequest extends PlayNotificationRequest {
    private static final int MESSAGE_ID_CALL = 1;

    private static int notificationFlags(boolean callStart, boolean quickReplies, int dndSuppressed) {
        int flags;
        if (callStart && quickReplies) {
            flags = 56;
        } else if (callStart) {
            flags = 24;
        } else {
            flags = 2;
        }
        return flags | dndSuppressed;
    }

    public PlayCallNotificationRequest(String number, boolean callStart, boolean quickReplies, int dndSuppressed, FossilWatchAdapter adapter) {
        super(callStart ? NotificationType.INCOMING_CALL : NotificationType.DISMISS_NOTIFICATION, notificationFlags(callStart, quickReplies, dndSuppressed), ByteBuffer.wrap(new byte[]{Byte.MIN_VALUE, 0, 89, -73}).order(ByteOrder.LITTLE_ENDIAN).getInt(), number, "Incoming Call", 1, adapter);
    }
}
