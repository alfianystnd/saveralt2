package id.icapps.savera.service.devices.huami.zeppos.operations;

import id.icapps.savera.C1661R;
import id.icapps.savera.service.btle.AbstractBTLEOperation;
import id.icapps.savera.service.btle.TransactionBuilder;
import id.icapps.savera.service.btle.actions.SetProgressAction;
import id.icapps.savera.service.devices.huami.zeppos.ZeppOsSupport;
import id.icapps.savera.service.devices.huami.zeppos.services.ZeppOsAgpsService;
import id.icapps.savera.service.devices.huami.zeppos.services.ZeppOsConfigService;
import id.icapps.savera.service.devices.huami.zeppos.services.ZeppOsFileTransferService;
import id.icapps.savera.service.devices.miband.operations.OperationStatus;
import id.icapps.savera.util.C2505GB;
import java.io.IOException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes15.dex */
public class ZeppOsAgpsUpdateOperation extends AbstractBTLEOperation<ZeppOsSupport> implements ZeppOsFileTransferService.Callback, ZeppOsAgpsService.Callback {
    private static final String AGPS_UPDATE_FILE = "uih.bin";
    private static final String AGPS_UPDATE_URL = "agps://upgrade";
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) ZeppOsAgpsUpdateOperation.class);
    private final ZeppOsAgpsService agpsService;
    private final ZeppOsConfigService configService;
    private final ZeppOsAgpsFile file;
    private final byte[] fileBytes;
    private final ZeppOsFileTransferService fileTransferService;

    public ZeppOsAgpsUpdateOperation(ZeppOsSupport support, ZeppOsAgpsFile file, ZeppOsAgpsService agpsService, ZeppOsFileTransferService fileTransferService, ZeppOsConfigService configService) {
        super(support);
        this.file = file;
        this.fileBytes = file.getUihhBytes();
        this.agpsService = agpsService;
        this.fileTransferService = fileTransferService;
        this.configService = configService;
    }

    @Override // id.icapps.savera.service.btle.AbstractBTLEOperation
    protected void doPerform() throws IOException {
        this.agpsService.setCallback(this);
        this.agpsService.startUpload(this.file.getUihhBytes().length);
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
        LOG.info("Finished file upload operation, success={}", Boolean.valueOf(success));
        this.agpsService.startUpdate();
    }

    @Override // id.icapps.savera.service.devices.huami.zeppos.services.ZeppOsFileTransferService.Callback
    public void onFileUploadProgress(int progress) {
        LOG.trace("File upload operation progress: {}", Integer.valueOf(progress));
        int progressPercent = (int) ((progress / (this.fileBytes.length * 2)) * 100.0f);
        updateProgress(progressPercent);
    }

    @Override // id.icapps.savera.service.devices.huami.zeppos.services.ZeppOsFileTransferService.Callback
    public void onFileDownloadFinish(String url, String filename, byte[] data) {
        LOG.warn("Received unexpected file: url={} filename={} length={}", url, filename, Integer.valueOf(data.length));
    }

    @Override // id.icapps.savera.service.devices.huami.zeppos.services.ZeppOsAgpsService.Callback
    public void onAgpsUploadStartResponse(boolean success) {
        if (!success) {
            onFinish(false);
        } else {
            this.fileTransferService.sendFile(AGPS_UPDATE_URL, AGPS_UPDATE_FILE, this.fileBytes, this);
        }
    }

    @Override // id.icapps.savera.service.devices.huami.zeppos.services.ZeppOsAgpsService.Callback
    public void onAgpsProgressResponse(int size, int progress) {
        int progressPercent = (int) (((size + progress) / (size * 2)) * 100.0f);
        updateProgress(progressPercent);
    }

    @Override // id.icapps.savera.service.devices.huami.zeppos.services.ZeppOsAgpsService.Callback
    public void onAgpsUpdateFinishResponse(boolean success) {
        if (success) {
            try {
                TransactionBuilder builder = performInitialized("request agps config");
                this.configService.requestConfig(builder, ZeppOsConfigService.ConfigGroup.AGPS);
                builder.queue(getQueue());
            } catch (Exception e) {
                LOG.error("Failed to request agps config", (Throwable) e);
            }
        }
        onFinish(success);
    }

    private void updateProgress(int progressPercent) {
        try {
            TransactionBuilder builder = performInitialized("send agps update progress");
            builder.add(new SetProgressAction(getContext().getString(C1661R.string.updatefirmwareoperation_update_in_progress), true, progressPercent, getContext()));
            builder.queue(getQueue());
        } catch (Exception e) {
            LOG.error("Failed to update progress notification", (Throwable) e);
        }
    }

    private void onFinish(boolean success) {
        String notificationMessage;
        LOG.info("Finished agps update operation, success={}", Boolean.valueOf(success));
        this.agpsService.setCallback(null);
        if (success) {
            notificationMessage = getContext().getString(C1661R.string.updatefirmwareoperation_update_complete);
        } else {
            notificationMessage = getContext().getString(C1661R.string.updatefirmwareoperation_write_failed);
        }
        C2505GB.updateInstallNotification(notificationMessage, false, 100, getContext());
        operationFinished();
    }
}
