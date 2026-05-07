package id.icapps.savera.service.devices.huami.operations.update;

import android.net.Uri;
import id.icapps.savera.C1661R;
import id.icapps.savera.service.btle.BLETypeConversions;
import id.icapps.savera.service.btle.TransactionBuilder;
import id.icapps.savera.service.btle.actions.SetDeviceBusyAction;
import id.icapps.savera.service.btle.actions.SetProgressAction;
import id.icapps.savera.service.devices.huami.AbstractHuamiFirmwareInfo;
import id.icapps.savera.service.devices.huami.HuamiFirmwareInfo;
import id.icapps.savera.service.devices.huami.HuamiFirmwareType;
import id.icapps.savera.service.devices.huami.HuamiSupport;
import id.icapps.savera.util.ArrayUtils;
import id.icapps.savera.util.C2505GB;
import java.io.IOException;
import java.util.Arrays;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes4.dex */
public class UpdateFirmwareOperation2020 extends UpdateFirmwareOperation {
    public static final byte COMMAND_COMPLETE_TRANSFER = -43;
    public static final byte COMMAND_FINALIZE_UPDATE = -42;
    public static final byte COMMAND_REQUEST_PARAMETERS = -48;
    public static final byte COMMAND_SEND_FIRMWARE_INFO = -46;
    public static final byte COMMAND_START_TRANSFER = -45;
    public static final byte COMMAND_UNKNOWN_D1 = -47;
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) UpdateFirmwareOperation2020.class);
    public static final byte REPLY_ERROR_FREE_SPACE = 71;
    public static final byte REPLY_ERROR_LOW_BATTERY = 34;
    public static final byte REPLY_UPDATE_PROGRESS = -44;
    protected int mChunkLength;

    public UpdateFirmwareOperation2020(Uri uri, HuamiSupport support) {
        super(uri, support);
        this.mChunkLength = -1;
    }

    @Override // id.icapps.savera.service.devices.huami.operations.update.UpdateFirmwareOperation, id.icapps.savera.service.btle.AbstractBTLEOperation
    protected void doPerform() throws IOException {
        this.firmwareInfo = createFwInfo(this.uri, getContext());
        if (!this.firmwareInfo.isGenerallyCompatibleWith(getDevice())) {
            throw new IOException("Firmware is not compatible with the given device: " + getDevice().getAddress());
        }
        if (!requestParameters()) {
            displayMessage(getContext(), "Error requesting parameters, aborting.", 1, 3);
            done();
        }
    }

    /* JADX WARN: Multi-variable type inference failed */
    @Override // id.icapps.savera.service.devices.huami.operations.update.UpdateFirmwareOperation
    protected void handleNotificationNotif(byte[] value) {
        boolean success = value[2] == 1 || (value[1] == -44 && value.length >= 6);
        if (value[0] == 16 && success) {
            try {
                switch (value[1]) {
                    case -48:
                        this.mChunkLength = (value[4] & 255) | ((value[5] & 255) << 8);
                        LOG.info("got chunk length of " + this.mChunkLength);
                        sendFwInfo();
                        break;
                    case -46:
                        sendTransferStart();
                        break;
                    case -45:
                        sendFirmwareDataChunk(getFirmwareInfo(), 0);
                        break;
                    case -44:
                        int offset = (value[2] & 255) | ((value[3] & 255) << 8) | ((value[4] & 255) << 16) | ((value[5] & 255) << 24);
                        LOG.info("update progress " + offset + " bytes");
                        sendFirmwareDataChunk(getFirmwareInfo(), offset);
                        break;
                    case -43:
                        sendFinalize();
                        break;
                    case -42:
                        if (getFirmwareInfo().getFirmwareType() == HuamiFirmwareType.FIRMWARE) {
                            TransactionBuilder builder = performInitialized("reboot");
                            ((HuamiSupport) getSupport()).sendReboot(builder);
                            builder.queue(getQueue());
                            break;
                        } else {
                            C2505GB.updateInstallNotification(getContext().getString(C1661R.string.updatefirmwareoperation_update_complete), false, 100, getContext());
                            done();
                            break;
                        }
                    case 3:
                        sendChecksum(getFirmwareInfo());
                        break;
                    case 5:
                        LOG.info("Reboot command successfully sent.");
                        C2505GB.updateInstallNotification(getContext().getString(C1661R.string.updatefirmwareoperation_update_complete), false, 100, getContext());
                        done();
                        break;
                    default:
                        LOG.error("Unexpected response during firmware update: ");
                        ((HuamiSupport) getSupport()).logMessageContent(value);
                        operationFailed();
                        displayMessage(getContext(), getContext().getString(C1661R.string.updatefirmwareoperation_updateproblem_do_not_reboot), 1, 3);
                        done();
                        break;
                }
                return;
            } catch (Exception e) {
                displayMessage(getContext(), getContext().getString(C1661R.string.updatefirmwareoperation_updateproblem_do_not_reboot), 1, 3);
                done();
                return;
            }
        }
        LOG.error("Unexpected notification during firmware update: ");
        operationFailed();
        ((HuamiSupport) getSupport()).logMessageContent(value);
        int errorMessage = C1661R.string.updatefirmwareoperation_metadata_updateproblem;
        if (value[0] == 16 && value[1] == -45 && value[2] == 71) {
            errorMessage = C1661R.string.updatefirmwareoperation_updateproblem_free_space;
        } else if (value[0] == 16 && value[1] == -46 && value[2] == 34) {
            errorMessage = C1661R.string.updatefirmwareoperation_updateproblem_low_battery;
        }
        displayMessage(getContext(), getContext().getString(errorMessage), 1, 3);
        done();
    }

    /* JADX WARN: Multi-variable type inference failed */
    @Override // id.icapps.savera.service.devices.huami.operations.update.UpdateFirmwareOperation
    public boolean sendFwInfo() {
        try {
            TransactionBuilder builder = performInitialized("send firmware info");
            builder.add(new SetDeviceBusyAction(getDevice(), getContext().getString(C1661R.string.updating_firmware), getContext()));
            int fwSize = getFirmwareInfo().getSize();
            byte[] sizeBytes = BLETypeConversions.fromUint32(fwSize);
            byte[] bytes = buildFirmwareInfoCommand();
            if (getFirmwareInfo().getFirmwareType() == HuamiFirmwareType.WATCHFACE) {
                byte[] fwBytes = this.firmwareInfo.getBytes();
                if (ArrayUtils.startsWith(fwBytes, HuamiFirmwareInfo.UIHH_HEADER)) {
                    ((HuamiSupport) getSupport()).writeToConfiguration(builder, new byte[]{57, 0, sizeBytes[0], sizeBytes[1], sizeBytes[2], sizeBytes[3], fwBytes[18], fwBytes[19], fwBytes[20], fwBytes[21]});
                }
            }
            builder.write(this.fwCControlChar, bytes);
            builder.queue(getQueue());
            return true;
        } catch (IOException e) {
            LOG.error("Error sending firmware info: " + e.getLocalizedMessage(), (Throwable) e);
            return false;
        }
    }

    protected byte[] buildFirmwareInfoCommand() {
        int fwSize = getFirmwareInfo().getSize();
        byte[] sizeBytes = BLETypeConversions.fromUint32(fwSize);
        int crc32 = this.firmwareInfo.getCrc32();
        byte[] chunkSizeBytes = BLETypeConversions.fromUint16(this.mChunkLength);
        byte[] crcBytes = BLETypeConversions.fromUint32(crc32);
        return new byte[]{-46, getFirmwareInfo().getFirmwareType().getValue(), sizeBytes[0], sizeBytes[1], sizeBytes[2], sizeBytes[3], crcBytes[0], crcBytes[1], crcBytes[2], crcBytes[3], chunkSizeBytes[0], chunkSizeBytes[1], 0, 0, 1, sizeBytes[0], sizeBytes[1], sizeBytes[2], sizeBytes[3]};
    }

    public boolean requestParameters() {
        try {
            TransactionBuilder builder = performInitialized("get update capabilities");
            byte[] bytes = {-48};
            builder.write(this.fwCControlChar, bytes);
            builder.queue(getQueue());
            return true;
        } catch (IOException e) {
            LOG.error("Error sending firmware info: " + e.getLocalizedMessage(), (Throwable) e);
            return false;
        }
    }

    /* JADX WARN: Multi-variable type inference failed */
    private boolean sendFirmwareDataChunk(AbstractHuamiFirmwareInfo info, int offset) {
        byte[] fwbytes = info.getBytes();
        int len = fwbytes.length;
        int remaining = len - offset;
        int packetLength = ((HuamiSupport) getSupport()).getMTU() - 3;
        int chunkLength = this.mChunkLength;
        if (remaining < this.mChunkLength) {
            chunkLength = remaining;
        }
        int packets = chunkLength / packetLength;
        int chunkProgress = 0;
        try {
            if (remaining <= 0) {
                sendTransferComplete();
                return true;
            }
            TransactionBuilder builder = performInitialized("send firmware packets");
            for (int i = 0; i < packets; i++) {
                byte[] fwChunk = Arrays.copyOfRange(fwbytes, (i * packetLength) + offset, (i * packetLength) + offset + packetLength);
                builder.write(this.fwCDataChar, fwChunk);
                chunkProgress += packetLength;
            }
            if (chunkProgress < chunkLength) {
                byte[] lastChunk = Arrays.copyOfRange(fwbytes, (packets * packetLength) + offset, (packets * packetLength) + offset + (chunkLength - chunkProgress));
                builder.write(this.fwCDataChar, lastChunk);
            }
            int progressPercent = (int) (((offset + chunkLength) / len) * 100.0f);
            builder.add(new SetProgressAction(getContext().getString(C1661R.string.updatefirmwareoperation_update_in_progress), true, progressPercent, getContext()));
            builder.queue(getQueue());
            return true;
        } catch (IOException ex) {
            LOG.error("Unable to send fw to device", (Throwable) ex);
            C2505GB.updateInstallNotification(getContext().getString(C1661R.string.updatefirmwareoperation_firmware_not_sent), false, 0, getContext());
            return false;
        }
    }

    protected void sendTransferStart() throws IOException {
        TransactionBuilder builder = performInitialized("transfer complete");
        builder.write(this.fwCControlChar, new byte[]{-45, 1});
        builder.queue(getQueue());
    }

    protected void sendTransferComplete() throws IOException {
        TransactionBuilder builder = performInitialized("transfer complete");
        builder.write(this.fwCControlChar, new byte[]{-43});
        builder.queue(getQueue());
    }

    protected void sendFinalize() throws IOException {
        TransactionBuilder builder = performInitialized("finalize firmware");
        builder.write(this.fwCControlChar, new byte[]{-42});
        builder.queue(getQueue());
    }
}
