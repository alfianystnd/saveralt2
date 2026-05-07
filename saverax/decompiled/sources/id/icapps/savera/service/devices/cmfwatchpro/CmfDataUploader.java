package id.icapps.savera.service.devices.cmfwatchpro;

import android.net.Uri;
import id.icapps.savera.C1661R;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.service.btle.TransactionBuilder;
import id.icapps.savera.service.btle.actions.SetProgressAction;
import id.icapps.savera.service.devices.cmfwatchpro.CmfCharacteristic;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.Random;
import org.apache.commons.lang3.ArrayUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes6.dex */
public class CmfDataUploader implements CmfCharacteristic.Handler {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) CmfWatchProSupport.class);
    private CmfFwHelper fwHelper;
    private final CmfWatchProSupport mSupport;

    public CmfDataUploader(CmfWatchProSupport support) {
        this.mSupport = support;
    }

    @Override // id.icapps.savera.service.devices.cmfwatchpro.CmfCharacteristic.Handler
    public void onCommand(CmfCommand cmd, byte[] payload) {
        switch (cmd) {
            case DATA_TRANSFER_WATCHFACE_INIT_1_REPLY:
                if (payload[0] != 1) {
                    LOG.warn("Got unexpected transfer init 1 reply {}", Byte.valueOf(payload[0]));
                    this.fwHelper = null;
                    return;
                }
                ByteBuffer buf = ByteBuffer.allocate(9).order(ByteOrder.BIG_ENDIAN);
                buf.put(CmfWatchProSupport.f655A5);
                buf.putInt(this.fwHelper.getBytes().length);
                buf.putInt(new Random().nextInt());
                this.mSupport.sendData("transfer watchface init 2 request", CmfCommand.DATA_TRANSFER_WATCHFACE_INIT_2_REQUEST, buf.array());
                return;
            case DATA_TRANSFER_AGPS_INIT_REPLY:
            case DATA_TRANSFER_WATCHFACE_INIT_2_REPLY:
                if (payload[0] != 1) {
                    LOG.warn("Got unexpected transfer 2 init reply {}", Byte.valueOf(payload[0]));
                    this.fwHelper = null;
                    return;
                } else {
                    setDeviceBusy();
                    updateProgress(0, true);
                    return;
                }
            case DATA_TRANSFER_WATCHFACE_FINISH_ACK_1:
                handleAck1(CmfCommand.DATA_TRANSFER_WATCHFACE_FINISH_ACK_2, payload);
                return;
            case DATA_TRANSFER_AGPS_FINISH_ACK_1:
                handleAck1(CmfCommand.DATA_TRANSFER_AGPS_FINISH_ACK_2, payload);
                return;
            case DATA_CHUNK_REQUEST_AGPS:
                if (this.fwHelper == null || !this.fwHelper.isAgps()) {
                    LOG.warn("We are not sending AGPS - refusing request");
                    return;
                } else {
                    handleChunkRequest(CmfCommand.DATA_CHUNK_REQUEST_AGPS, payload);
                    return;
                }
            case DATA_CHUNK_REQUEST_WATCHFACE:
                if (this.fwHelper == null || !this.fwHelper.isWatchface()) {
                    LOG.warn("We are not sending a watchface - refusing request");
                    return;
                } else {
                    handleChunkRequest(CmfCommand.DATA_CHUNK_WRITE_WATCHFACE, payload);
                    return;
                }
            default:
                LOG.warn("Got unknown data command {}", cmd);
                return;
        }
    }

    public void onInstallApp(Uri uri) {
        if (this.fwHelper != null) {
            LOG.warn("Already installing {}", this.fwHelper.getUri());
            return;
        }
        this.fwHelper = new CmfFwHelper(uri, this.mSupport.getContext());
        if (!this.fwHelper.isValid()) {
            LOG.warn("Uri {} is not valid", uri);
            this.fwHelper = null;
        } else if (this.fwHelper.isWatchface()) {
            this.mSupport.sendData("transfer watchface init request", CmfCommand.DATA_TRANSFER_WATCHFACE_INIT_1_REQUEST, CmfWatchProSupport.f655A5);
        } else {
            LOG.warn("Unsupported fwHelper for {}", this.fwHelper.getUri());
            this.fwHelper = null;
        }
    }

    private void handleChunkRequest(CmfCommand commandReply, byte[] payload) {
        ByteBuffer buf = ByteBuffer.wrap(payload).order(ByteOrder.BIG_ENDIAN);
        int offset = buf.getInt();
        int length = buf.getInt();
        int progress = buf.get();
        LOG.debug("Got chunk request: offset={}, length={}, progress={}", Integer.valueOf(offset), Integer.valueOf(length), Integer.valueOf(progress));
        TransactionBuilder builder = this.mSupport.createTransactionBuilder("send chunk offset " + offset);
        updateProgress(builder, progress, true);
        this.mSupport.sendData("transfer watchface init request", commandReply, ArrayUtils.subarray(this.fwHelper.getBytes(), offset, offset + length));
    }

    private void handleAck1(CmfCommand commandReply, byte[] payload) {
        if (payload[0] != 1) {
            LOG.warn("Got unexpected transfer finish reply {}", Byte.valueOf(payload[0]));
            this.fwHelper = null;
        }
        LOG.debug("Got transfer finish ack 1");
        unsetDeviceBusy();
        updateProgress(100, false);
        this.mSupport.sendData("transfer finish", commandReply, CmfWatchProSupport.f655A5);
    }

    private void updateProgress(int progressPercent, boolean ongoing) {
        TransactionBuilder builder = this.mSupport.createTransactionBuilder("update data upload progress to " + progressPercent);
        updateProgress(builder, progressPercent, ongoing);
        builder.queue(this.mSupport.getQueue());
    }

    private void updateProgress(TransactionBuilder builder, int progressPercent, boolean ongoing) {
        int uploadMessage;
        if (this.fwHelper != null && this.fwHelper.isWatchface()) {
            uploadMessage = C1661R.string.uploading_watchface;
        } else {
            uploadMessage = C1661R.string.updating_firmware;
        }
        builder.add(new SetProgressAction(this.mSupport.getContext().getString(uploadMessage), ongoing, progressPercent, this.mSupport.getContext()));
    }

    private void setDeviceBusy() {
        GBDevice device = this.mSupport.getDevice();
        device.setBusyTask(this.mSupport.getContext().getString(C1661R.string.updating_firmware));
        device.sendDeviceUpdateIntent(this.mSupport.getContext());
    }

    private void unsetDeviceBusy() {
        GBDevice device = this.mSupport.getDevice();
        if (device != null && device.isConnected()) {
            if (device.isBusy()) {
                device.unsetBusyTask();
                device.sendDeviceUpdateIntent(this.mSupport.getContext());
            }
            device.sendDeviceUpdateIntent(this.mSupport.getContext());
        }
    }
}
