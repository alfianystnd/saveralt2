package id.icapps.savera.service.devices.huami.operations.update;

import android.bluetooth.BluetoothGatt;
import android.bluetooth.BluetoothGattCharacteristic;
import android.content.Context;
import android.net.Uri;
import id.icapps.savera.C1661R;
import id.icapps.savera.GBApplication;
import id.icapps.savera.deviceevents.GBDeviceEventDisplayMessage;
import id.icapps.savera.devices.huami.HuamiFWHelper;
import id.icapps.savera.devices.huami.HuamiService;
import id.icapps.savera.service.btle.BLETypeConversions;
import id.icapps.savera.service.btle.TransactionBuilder;
import id.icapps.savera.service.btle.actions.SetDeviceBusyAction;
import id.icapps.savera.service.btle.actions.SetProgressAction;
import id.icapps.savera.service.devices.huami.AbstractHuamiFirmwareInfo;
import id.icapps.savera.service.devices.huami.AbstractHuamiOperation;
import id.icapps.savera.service.devices.huami.HuamiFirmwareType;
import id.icapps.savera.service.devices.huami.HuamiSupport;
import id.icapps.savera.util.C2505GB;
import id.icapps.savera.util.Prefs;
import java.io.IOException;
import java.util.Arrays;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes4.dex */
public class UpdateFirmwareOperation extends AbstractHuamiOperation {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) UpdateFirmwareOperation.class);
    protected AbstractHuamiFirmwareInfo firmwareInfo;
    final BluetoothGattCharacteristic fwCControlChar;
    final BluetoothGattCharacteristic fwCDataChar;
    protected final Prefs prefs;
    protected final Uri uri;

    public UpdateFirmwareOperation(Uri uri, HuamiSupport support) {
        super(support);
        this.prefs = GBApplication.getPrefs();
        this.uri = uri;
        this.fwCControlChar = getCharacteristic(HuamiService.UUID_CHARACTERISTIC_FIRMWARE);
        this.fwCDataChar = getCharacteristic(HuamiService.UUID_CHARACTERISTIC_FIRMWARE_DATA);
    }

    @Override // id.icapps.savera.service.devices.miband.operations.AbstractMiBandOperation
    protected void enableNeededNotifications(TransactionBuilder builder, boolean enable) {
        builder.notify(this.fwCControlChar, enable);
    }

    @Override // id.icapps.savera.service.btle.AbstractBTLEOperation
    protected void doPerform() throws IOException {
        this.firmwareInfo = createFwInfo(this.uri, getContext());
        if (!this.firmwareInfo.isGenerallyCompatibleWith(getDevice())) {
            throw new IOException("Firmware is not compatible with the given device: " + getDevice().getAddress());
        }
        if (!sendFwInfo()) {
            displayMessage(getContext(), "Error sending firmware info, aborting.", 1, 3);
            done();
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    /* JADX WARN: Multi-variable type inference failed */
    public AbstractHuamiFirmwareInfo createFwInfo(Uri uri, Context context) throws IOException {
        HuamiFWHelper fwHelper = ((HuamiSupport) getSupport()).createFWHelper(uri, context);
        return fwHelper.getFirmwareInfo();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void done() {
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

    /* JADX INFO: Access modifiers changed from: package-private */
    public void operationFailed() {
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
        if (value.length != 3 && value.length != 11) {
            LOG.error("Notifications should be 3 or 11 bytes long.");
            ((HuamiSupport) getSupport()).logMessageContent(value);
            return;
        }
        boolean success = value[2] == 1;
        if (value[0] == 16 && success) {
            try {
                switch (value[1]) {
                    case 1:
                        sendFirmwareData(getFirmwareInfo());
                        break;
                    case 2:
                    default:
                        LOG.error("Unexpected response during firmware update: ");
                        ((HuamiSupport) getSupport()).logMessageContent(value);
                        operationFailed();
                        displayMessage(getContext(), getContext().getString(C1661R.string.updatefirmwareoperation_updateproblem_do_not_reboot), 1, 3);
                        done();
                        break;
                    case 3:
                        sendChecksum(getFirmwareInfo());
                        break;
                    case 4:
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
                    case 5:
                        LOG.info("Reboot command successfully sent.");
                        C2505GB.updateInstallNotification(getContext().getString(C1661R.string.updatefirmwareoperation_update_complete), false, 100, getContext());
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
        displayMessage(getContext(), getContext().getString(C1661R.string.updatefirmwareoperation_metadata_updateproblem), 1, 3);
        done();
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* JADX WARN: Multi-variable type inference failed */
    public void displayMessage(Context context, String message, int duration, int severity) {
        ((HuamiSupport) getSupport()).handleGBDeviceEvent(new GBDeviceEventDisplayMessage(message, duration, severity));
    }

    public boolean sendFwInfo() {
        try {
            TransactionBuilder builder = performInitialized("send firmware info");
            builder.add(new SetDeviceBusyAction(getDevice(), getContext().getString(C1661R.string.updating_firmware), getContext()));
            int fwSize = getFirmwareInfo().getSize();
            byte[] sizeBytes = BLETypeConversions.fromUint24(fwSize);
            int arraySize = 4;
            boolean isFirmwareCode = getFirmwareInfo().getFirmwareType() == HuamiFirmwareType.FIRMWARE;
            if (!isFirmwareCode) {
                arraySize = 4 + 1;
            }
            byte[] bytes = new byte[arraySize];
            int i = 0 + 1;
            bytes[0] = 1;
            int i2 = i + 1;
            bytes[i] = sizeBytes[0];
            int i3 = i2 + 1;
            bytes[i2] = sizeBytes[1];
            int i4 = i3 + 1;
            bytes[i3] = sizeBytes[2];
            if (!isFirmwareCode) {
                bytes[i4] = getFirmwareInfo().getFirmwareType().getValue();
            }
            builder.write(this.fwCControlChar, bytes);
            builder.queue(getQueue());
            return true;
        } catch (IOException e) {
            LOG.error("Error sending firmware info: " + e.getLocalizedMessage(), (Throwable) e);
            return false;
        }
    }

    /* JADX WARN: Multi-variable type inference failed */
    private boolean sendFirmwareData(AbstractHuamiFirmwareInfo info) {
        byte[] fwbytes = info.getBytes();
        int len = fwbytes.length;
        int packetLength = ((HuamiSupport) getSupport()).getMTU() - 3;
        int packets = len / packetLength;
        int firmwareProgress = 0;
        try {
            TransactionBuilder builder = performInitialized("send firmware packet");
            builder.write(this.fwCControlChar, getFirmwareStartCommand());
            for (int i = 0; i < packets; i++) {
                byte[] fwChunk = Arrays.copyOfRange(fwbytes, i * packetLength, (i * packetLength) + packetLength);
                builder.write(this.fwCDataChar, fwChunk);
                firmwareProgress += packetLength;
                int progressPercent = (int) ((firmwareProgress / len) * 100.0f);
                if (i > 0 && i % 100 == 0) {
                    builder.write(this.fwCControlChar, new byte[]{0});
                    builder.add(new SetProgressAction(getContext().getString(C1661R.string.updatefirmwareoperation_update_in_progress), true, progressPercent, getContext()));
                }
            }
            if (firmwareProgress < len) {
                byte[] lastChunk = Arrays.copyOfRange(fwbytes, packets * packetLength, len);
                builder.write(this.fwCDataChar, lastChunk);
            }
            builder.write(this.fwCControlChar, new byte[]{0});
            builder.queue(getQueue());
            return true;
        } catch (IOException ex) {
            LOG.error("Unable to send fw to device", (Throwable) ex);
            C2505GB.updateInstallNotification(getContext().getString(C1661R.string.updatefirmwareoperation_firmware_not_sent), false, 0, getContext());
            return false;
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void sendChecksum(AbstractHuamiFirmwareInfo firmwareInfo) throws IOException {
        TransactionBuilder builder = performInitialized("send firmware checksum");
        int crc16 = firmwareInfo.getCrc16();
        byte[] bytes = BLETypeConversions.fromUint16(crc16);
        builder.write(this.fwCControlChar, new byte[]{4, bytes[0], bytes[1]});
        builder.queue(getQueue());
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public AbstractHuamiFirmwareInfo getFirmwareInfo() {
        return this.firmwareInfo;
    }

    protected byte[] getFirmwareStartCommand() {
        return new byte[]{3};
    }
}
