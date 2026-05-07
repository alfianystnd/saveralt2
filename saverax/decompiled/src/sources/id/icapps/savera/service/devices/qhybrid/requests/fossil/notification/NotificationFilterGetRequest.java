package id.icapps.savera.service.devices.qhybrid.requests.fossil.notification;

import id.icapps.savera.service.devices.qhybrid.adapter.fossil.FossilWatchAdapter;
import id.icapps.savera.service.devices.qhybrid.file.FileHandle;
import id.icapps.savera.service.devices.qhybrid.requests.fossil.file.FileGetRequest;

/* loaded from: classes8.dex */
public class NotificationFilterGetRequest extends FileGetRequest {
    public NotificationFilterGetRequest(FossilWatchAdapter adapter) {
        super(FileHandle.NOTIFICATION_FILTER, adapter);
    }

    @Override // id.icapps.savera.service.devices.qhybrid.requests.fossil.file.FileGetRequest
    public void handleFileData(byte[] fileData) {
    }
}
