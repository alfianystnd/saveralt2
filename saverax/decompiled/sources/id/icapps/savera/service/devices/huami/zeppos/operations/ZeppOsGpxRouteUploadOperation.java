package id.icapps.savera.service.devices.huami.zeppos.operations;

import id.icapps.savera.C1661R;
import id.icapps.savera.service.btle.AbstractBTLEOperation;
import id.icapps.savera.service.btle.TransactionBuilder;
import id.icapps.savera.service.btle.actions.SetProgressAction;
import id.icapps.savera.service.devices.huami.zeppos.ZeppOsSupport;
import id.icapps.savera.service.devices.huami.zeppos.services.ZeppOsFileTransferService;
import id.icapps.savera.service.devices.miband.operations.OperationStatus;
import id.icapps.savera.util.C2505GB;
import java.io.IOException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes15.dex */
public class ZeppOsGpxRouteUploadOperation extends AbstractBTLEOperation<ZeppOsSupport> implements ZeppOsFileTransferService.Callback {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) ZeppOsGpxRouteUploadOperation.class);
    private final ZeppOsGpxRouteFile file;
    private final byte[] fileBytes;
    private final ZeppOsFileTransferService fileTransferService;

    public ZeppOsGpxRouteUploadOperation(ZeppOsSupport support, ZeppOsGpxRouteFile file, ZeppOsFileTransferService fileTransferService) {
        super(support);
        this.file = file;
        this.fileBytes = file.getEncodedBytes();
        this.fileTransferService = fileTransferService;
    }

    @Override // id.icapps.savera.service.btle.AbstractBTLEOperation
    protected void doPerform() throws IOException {
        this.fileTransferService.sendFile("sport://file_transfer?appId=7073283073&params={}", "track_" + this.file.getTimestamp() + ".dat", this.fileBytes, this);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.service.btle.AbstractBTLEOperation
    public void operationFinished() {
        this.operationStatus = OperationStatus.FINISHED;
        if (getDevice() != null && getDevice().isConnected()) {
            unsetBusy();
            getDevice().sendDeviceUpdateIntent(getContext());
        }
    }

    @Override // id.icapps.savera.service.devices.huami.zeppos.services.ZeppOsFileTransferService.Callback
    public void onFileUploadFinish(boolean success) {
        String notificationMessage;
        LOG.info("Finished gpx route upload operation, success={}", Boolean.valueOf(success));
        if (success) {
            notificationMessage = getContext().getString(C1661R.string.gpx_route_upload_complete);
        } else {
            notificationMessage = getContext().getString(C1661R.string.gpx_route_upload_failed);
        }
        C2505GB.updateInstallNotification(notificationMessage, false, 100, getContext());
        operationFinished();
    }

    @Override // id.icapps.savera.service.devices.huami.zeppos.services.ZeppOsFileTransferService.Callback
    public void onFileUploadProgress(int progress) {
        LOG.trace("Gpx route upload operation progress: {}", Integer.valueOf(progress));
        int progressPercent = (int) ((progress / this.fileBytes.length) * 100.0f);
        updateProgress(progressPercent);
    }

    @Override // id.icapps.savera.service.devices.huami.zeppos.services.ZeppOsFileTransferService.Callback
    public void onFileDownloadFinish(String url, String filename, byte[] data) {
        LOG.warn("Received unexpected file: url={} filename={} length={}", url, filename, Integer.valueOf(data.length));
    }

    private void updateProgress(int progressPercent) {
        try {
            TransactionBuilder builder = performInitialized("send gpx route upload progress");
            builder.add(new SetProgressAction(getContext().getString(C1661R.string.gpx_route_upload_in_progress), true, progressPercent, getContext()));
            builder.queue(getQueue());
        } catch (Exception e) {
            LOG.error("Failed to update progress notification", (Throwable) e);
        }
    }
}
