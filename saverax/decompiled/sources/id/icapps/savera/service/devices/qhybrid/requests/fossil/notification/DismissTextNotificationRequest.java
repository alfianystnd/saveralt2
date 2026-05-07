package id.icapps.savera.service.devices.qhybrid.requests.fossil.notification;

import id.icapps.savera.service.devices.qhybrid.adapter.fossil.FossilWatchAdapter;

/* loaded from: classes8.dex */
public class DismissTextNotificationRequest extends PlayNotificationRequest {
    public DismissTextNotificationRequest(int messageId, FossilWatchAdapter adapter) {
        super(NotificationType.DISMISS_NOTIFICATION, 2, "", "", "", messageId, adapter);
    }
}
