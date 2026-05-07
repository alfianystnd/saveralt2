package id.icapps.savera.service.devices.qhybrid.requests.fossil.notification;

import id.icapps.savera.model.NotificationSpec;
import id.icapps.savera.service.devices.qhybrid.adapter.fossil.FossilWatchAdapter;

/* loaded from: classes8.dex */
public class PlayTextNotificationRequest extends PlayNotificationRequest {
    public PlayTextNotificationRequest(String packageName, String sender, NotificationSpec notificationSpec, FossilWatchAdapter adapter) {
        super(NotificationType.NOTIFICATION, notificationSpec.dndSuppressed | 2, packageName, sender, notificationSpec.body, notificationSpec.getId(), adapter);
    }

    public PlayTextNotificationRequest(String packageName, FossilWatchAdapter adapter) {
        super(NotificationType.NOTIFICATION, 2, packageName, adapter);
    }
}
