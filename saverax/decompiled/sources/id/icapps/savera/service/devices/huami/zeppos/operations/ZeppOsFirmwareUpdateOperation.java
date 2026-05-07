package id.icapps.savera.service.devices.huami.zeppos.operations;

import android.bluetooth.BluetoothGatt;
import android.bluetooth.BluetoothGattCharacteristic;
import android.net.Uri;
import id.icapps.savera.C1661R;
import id.icapps.savera.deviceevents.GBDeviceEventDisplayMessage;
import id.icapps.savera.devices.DeviceCoordinator;
import id.icapps.savera.devices.huami.HuamiService;
import id.icapps.savera.devices.huami.zeppos.ZeppOsCoordinator;
import id.icapps.savera.devices.huami.zeppos.ZeppOsFwHelper;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.service.btle.BLETypeConversions;
import id.icapps.savera.service.btle.TransactionBuilder;
import id.icapps.savera.service.btle.actions.SetDeviceBusyAction;
import id.icapps.savera.service.btle.actions.SetProgressAction;
import id.icapps.savera.service.devices.huami.HuamiFirmwareType;
import id.icapps.savera.service.devices.huami.zeppos.ZeppOsSupport;
import id.icapps.savera.service.devices.miband.operations.AbstractMiBandOperation;
import id.icapps.savera.util.ArrayUtils;
import id.icapps.savera.util.C2505GB;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes15.dex */
public class ZeppOsFirmwareUpdateOperation extends AbstractMiBandOperation<ZeppOsSupport> {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) ZeppOsFirmwareUpdateOperation.class);
    private final BluetoothGattCharacteristic fwCControlChar;
    private final BluetoothGattCharacteristic fwCDataChar;
    private ZeppOsFwHelper fwHelper;
    protected int mChunkLength;
    private RandomAccessFile raf;
    private final Uri uri;

    public ZeppOsFirmwareUpdateOperation(Uri uri, ZeppOsSupport support) {
        super(support);
        this.mChunkLength = -1;
        this.uri = uri;
        this.fwCControlChar = getCharacteristic(HuamiService.UUID_CHARACTERISTIC_FIRMWARE);
        this.fwCDataChar = getCharacteristic(HuamiService.UUID_CHARACTERISTIC_FIRMWARE_DATA);
    }

    @Override // id.icapps.savera.service.devices.miband.operations.AbstractMiBandOperation
    protected void enableNeededNotifications(TransactionBuilder builder, boolean enable) {
        builder.notify(this.fwCControlChar, enable);
    }

    @Override // id.icapps.savera.service.devices.miband.operations.AbstractMiBandOperation
    protected void enableOtherNotifications(TransactionBuilder builder, boolean enable) {
        builder.notify(getCharacteristic(HuamiService.UUID_CHARACTERISTIC_CHUNKEDTRANSFER_2021_READ), enable);
    }

    @Override // id.icapps.savera.service.btle.AbstractBTLEOperation
    protected void doPerform() throws IOException {
        GBDevice device = getDevice();
        DeviceCoordinator coordinator = device.getDeviceCoordinator();
        if (!(coordinator instanceof ZeppOsCoordinator)) {
            throw new IOException("Not a Zepp OS coordinator for " + getDevice().getAddress());
        }
        this.fwHelper = new ZeppOsFwHelper(this.uri, getContext(), ((ZeppOsCoordinator) coordinator).getDeviceBluetoothName(), ((ZeppOsCoordinator) coordinator).getDeviceSources());
        if (!this.fwHelper.isValid()) {
            throw new IOException("Firmware is not valid for: " + getDevice().getAddress());
        }
        this.raf = new RandomAccessFile(this.fwHelper.getFile(), "r");
        if (!requestParameters()) {
            displayErrorMessage("Error requesting parameters, aborting.");
            done();
        }
    }

    protected void done() {
        LOG.info("Operation done.");
        operationFinished();
        unsetBusy();
    }

    @Override // id.icapps.savera.service.btle.AbstractBTLEOperation, id.icapps.savera.service.btle.GattCallback
    public boolean onCharacteristicWrite(BluetoothGatt gatt, BluetoothGattCharacteristic characteristic, int status) {
        if (status != 0) {
            operationFailed();
        }
        return super.onCharacteristicWrite(gatt, characteristic, status);
    }

    void operationFailed() {
        C2505GB.updateInstallNotification(getContext().getString(C1661R.string.updatefirmwareoperation_write_failed), false, 0, getContext());
    }

    @Override // id.icapps.savera.service.btle.AbstractBTLEOperation, id.icapps.savera.service.btle.GattCallback
    public boolean onCharacteristicChanged(BluetoothGatt gatt, BluetoothGattCharacteristic characteristic) {
        UUID characteristicUUID = characteristic.getUuid();
        if (this.fwCControlChar.getUuid().equals(characteristicUUID)) {
            handleNotificationNotif(characteristic.getValue());
            return true;
        }
        super.onCharacteristicChanged(gatt, characteristic);
        return false;
    }

    /* JADX WARN: Multi-variable type inference failed */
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
                        sendFirmwareDataChunk(0);
                        break;
                    case -44:
                        int offset = (value[2] & 255) | ((value[3] & 255) << 8) | ((value[4] & 255) << 16) | ((value[5] & 255) << 24);
                        LOG.info("update progress " + offset + " bytes");
                        sendFirmwareDataChunk(offset);
                        break;
                    case -43:
                        sendFinalize();
                        break;
                    case -42:
                        if (this.fwHelper.getFirmwareType() == HuamiFirmwareType.FIRMWARE) {
                            TransactionBuilder builder = performInitialized("reboot");
                            ((ZeppOsSupport) getSupport()).sendReboot(builder);
                            builder.queue(getQueue());
                            break;
                        } else {
                            C2505GB.updateInstallNotification(getContext().getString(C1661R.string.updatefirmwareoperation_update_complete), false, 100, getContext());
                            done();
                            break;
                        }
                    case 5:
                        LOG.info("Reboot command successfully sent.");
                        C2505GB.updateInstallNotification(getContext().getString(C1661R.string.updatefirmwareoperation_update_complete), false, 100, getContext());
                        done();
                        break;
                    default:
                        LOG.error("Unexpected response during firmware update: ");
                        ((ZeppOsSupport) getSupport()).logMessageContent(value);
                        operationFailed();
                        displayErrorMessage(getContext().getString(C1661R.string.updatefirmwareoperation_updateproblem_do_not_reboot));
                        done();
                        break;
                }
            } catch (Exception e) {
                displayErrorMessage(getContext().getString(C1661R.string.updatefirmwareoperation_updateproblem_do_not_reboot));
                done();
            }
        } else {
            LOG.error("Unexpected notification during firmware update: ");
            operationFailed();
            ((ZeppOsSupport) getSupport()).logMessageContent(value);
            int errorMessage = C1661R.string.updatefirmwareoperation_metadata_updateproblem;
            if (value[0] == 16 && value[1] == -45 && value[2] == 71) {
                errorMessage = C1661R.string.updatefirmwareoperation_updateproblem_free_space;
            } else if (value[0] == 16 && value[1] == -46 && value[2] == 34) {
                errorMessage = C1661R.string.updatefirmwareoperation_updateproblem_low_battery;
            }
            displayErrorMessage(getContext().getString(errorMessage));
            done();
        }
        if (ArrayUtils.startsWith(value, new byte[]{16, -42, 1})) {
            if (this.fwHelper.getFirmwareType() == HuamiFirmwareType.APP) {
                try {
                    TransactionBuilder builder2 = performInitialized("request display items and apps");
                    ((ZeppOsSupport) getSupport()).requestDisplayItems(builder2);
                    ((ZeppOsSupport) getSupport()).requestApps(builder2);
                    builder2.queue(getQueue());
                    return;
                } catch (IOException e2) {
                    LOG.error("Failed to request display items after app install", (Throwable) e2);
                    return;
                }
            }
            if (this.fwHelper.getFirmwareType() == HuamiFirmwareType.WATCHFACE) {
                try {
                    TransactionBuilder builder3 = performInitialized("request watchfaces and apps");
                    ((ZeppOsSupport) getSupport()).requestWatchfaces(builder3);
                    ((ZeppOsSupport) getSupport()).requestApps(builder3);
                    builder3.queue(getQueue());
                } catch (IOException e3) {
                    LOG.error("Failed to request watchfaces after watchface install", (Throwable) e3);
                }
            }
        }
    }

    /* JADX WARN: Multi-variable type inference failed */
    private void displayErrorMessage(String message) {
        ((ZeppOsSupport) getSupport()).handleGBDeviceEvent(new GBDeviceEventDisplayMessage(message, 1, 3));
    }

    public void sendFwInfo() {
        try {
            TransactionBuilder builder = performInitialized("send firmware info");
            builder.add(new SetDeviceBusyAction(getDevice(), getContext().getString(C1661R.string.updating_firmware), getContext()));
            builder.write(this.fwCControlChar, buildFirmwareInfoCommand());
            builder.queue(getQueue());
        } catch (IOException e) {
            LOG.error("Error sending firmware info: " + e.getLocalizedMessage(), (Throwable) e);
        }
    }

    protected byte[] buildFirmwareInfoCommand() {
        int fwSize = this.fwHelper.getSize();
        int crc32 = this.fwHelper.getCrc32();
        byte[] sizeBytes = BLETypeConversions.fromUint32(fwSize);
        byte[] chunkSizeBytes = BLETypeConversions.fromUint16(this.mChunkLength);
        byte[] crcBytes = BLETypeConversions.fromUint32(crc32);
        return new byte[]{-46, this.fwHelper.getFirmwareType().getValue(), sizeBytes[0], sizeBytes[1], sizeBytes[2], sizeBytes[3], crcBytes[0], crcBytes[1], crcBytes[2], crcBytes[3], chunkSizeBytes[0], chunkSizeBytes[1], 0, -1};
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
    private void sendFirmwareDataChunk(int offset) {
        int len;
        int len2 = this.fwHelper.getSize();
        int remaining = len2 - offset;
        int packetLength = ((ZeppOsSupport) getSupport()).getMTU() - 3;
        int chunkLength = remaining < this.mChunkLength ? remaining : this.mChunkLength;
        int packets = chunkLength / packetLength;
        int chunkProgress = 0;
        if (remaining <= 0) {
            try {
                sendTransferComplete();
                return;
            } catch (IOException e) {
                e = e;
            }
        } else {
            try {
                TransactionBuilder builder = performInitialized("send firmware packets");
                int i = 0;
                while (i < packets) {
                    try {
                        len = len2;
                        int remaining2 = remaining;
                        try {
                            this.raf.seek(offset + (i * packetLength));
                            byte[] fwChunk = new byte[packetLength];
                            this.raf.read(fwChunk);
                            builder.write(this.fwCDataChar, fwChunk);
                            chunkProgress += packetLength;
                            i++;
                            len2 = len;
                            remaining = remaining2;
                        } catch (IOException e2) {
                            e = e2;
                        }
                    } catch (IOException e3) {
                        e = e3;
                    }
                }
                len = len2;
                if (chunkProgress < chunkLength) {
                    this.raf.seek(offset + (packets * packetLength));
                    byte[] lastChunk = new byte[chunkLength - chunkProgress];
                    this.raf.read(lastChunk);
                    builder.write(this.fwCDataChar, lastChunk);
                }
                int progressPercent = (int) (((offset + chunkLength) / len) * 100.0f);
                try {
                    builder.add(new SetProgressAction(getContext().getString(C1661R.string.updatefirmwareoperation_update_in_progress), true, progressPercent, getContext()));
                    builder.queue(getQueue());
                    return;
                } catch (IOException e4) {
                    e = e4;
                }
            } catch (IOException e5) {
                e = e5;
            }
        }
        LOG.error("Unable to send fw to device", (Throwable) e);
        C2505GB.updateInstallNotification(getContext().getString(C1661R.string.updatefirmwareoperation_firmware_not_sent), false, 0, getContext());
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
