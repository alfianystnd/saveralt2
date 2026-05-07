package id.icapps.savera.service.devices.miband.operations;

import android.bluetooth.BluetoothGatt;
import android.bluetooth.BluetoothGattCharacteristic;
import android.content.Context;
import android.net.Uri;
import id.icapps.savera.C1661R;
import id.icapps.savera.GBApplication;
import id.icapps.savera.deviceevents.GBDeviceEventDisplayMessage;
import id.icapps.savera.devices.miband.MiBandFWHelper;
import id.icapps.savera.devices.miband.MiBandService;
import id.icapps.savera.service.btle.TransactionBuilder;
import id.icapps.savera.service.btle.actions.PlainAction;
import id.icapps.savera.service.btle.actions.SetDeviceBusyAction;
import id.icapps.savera.service.btle.actions.SetProgressAction;
import id.icapps.savera.service.devices.miband.AbstractMiFirmwareInfo;
import id.icapps.savera.service.devices.miband.MiBandSupport;
import id.icapps.savera.util.C2505GB;
import id.icapps.savera.util.CheckSums;
import id.icapps.savera.util.Prefs;
import java.io.IOException;
import java.util.Arrays;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes17.dex */
public class UpdateFirmwareOperation extends AbstractMiBand1Operation {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) UpdateFirmwareOperation.class);
    private boolean firmwareInfoSent;
    final Prefs prefs;
    private UpdateCoordinator updateCoordinator;
    private final Uri uri;

    /* loaded from: classes17.dex */
    enum State {
        INITIAL,
        SEND_FW2,
        SEND_FW1,
        FINISHED,
        UNKNOWN
    }

    public UpdateFirmwareOperation(Uri uri, MiBandSupport support) {
        super(support);
        this.firmwareInfoSent = false;
        this.prefs = GBApplication.getPrefs();
        this.uri = uri;
    }

    @Override // id.icapps.savera.service.devices.miband.operations.AbstractMiBandOperation
    protected void enableNeededNotifications(TransactionBuilder builder, boolean enable) {
    }

    /* JADX WARN: Multi-variable type inference failed */
    @Override // id.icapps.savera.service.btle.AbstractBTLEOperation
    protected void doPerform() throws IOException {
        MiBandFWHelper mFwHelper = new MiBandFWHelper(this.uri, getContext());
        AbstractMiFirmwareInfo firmwareInfo = mFwHelper.getFirmwareInfo();
        if (!firmwareInfo.isGenerallyCompatibleWith(getDevice())) {
            throw new IOException("Firmware is not compatible with the given device: " + getDevice().getAddress());
        }
        if (((MiBandSupport) getSupport()).supportsHeartRate()) {
            this.updateCoordinator = prepareFirmwareInfo1S(firmwareInfo);
        } else {
            this.updateCoordinator = prepareFirmwareInfo(mFwHelper.getFw(), mFwHelper.getFirmwareVersion());
        }
        this.updateCoordinator.initNextOperation();
        if (!this.updateCoordinator.sendFwInfo()) {
            displayMessage(getContext(), "Error sending firmware info, aborting.", 1, 3);
            done();
        }
    }

    private void done() {
        LOG.info("Operation done.");
        this.updateCoordinator = null;
        operationFinished();
        unsetBusy();
    }

    @Override // id.icapps.savera.service.btle.AbstractBTLEOperation, id.icapps.savera.service.btle.GattCallback
    public boolean onCharacteristicChanged(BluetoothGatt gatt, BluetoothGattCharacteristic characteristic) {
        UUID characteristicUUID = characteristic.getUuid();
        if (MiBandService.UUID_CHARACTERISTIC_NOTIFICATION.equals(characteristicUUID)) {
            handleNotificationNotif(characteristic.getValue());
            return false;
        }
        super.onCharacteristicChanged(gatt, characteristic);
        return false;
    }

    /* JADX WARN: Multi-variable type inference failed */
    private void handleNotificationNotif(byte[] value) {
        if (value.length != 1) {
            LOG.error("Notifications should be 1 byte long.");
            ((MiBandSupport) getSupport()).logMessageContent(value);
            return;
        }
        if (this.updateCoordinator == null) {
            LOG.error("received notification when updateCoordinator is null, ignoring (notification content follows):");
            ((MiBandSupport) getSupport()).logMessageContent(value);
            return;
        }
        switch (value[0]) {
            case 1:
                displayMessage(getContext(), getContext().getString(C1661R.string.updatefirmwareoperation_updateproblem_do_not_reboot), 1, 3);
                C2505GB.updateInstallNotification(getContext().getString(C1661R.string.updatefirmwareoperation_write_failed), false, 0, getContext());
                done();
                return;
            case 2:
                if (this.updateCoordinator.initNextOperation()) {
                    displayMessage(getContext(), "Heart Rate Firmware successfully updated, now updating Mi Band Firmware", 1, 1);
                    if (!this.updateCoordinator.sendFwInfo()) {
                        displayMessage(getContext(), "Error sending firmware info, aborting.", 1, 3);
                        done();
                        return;
                    }
                    return;
                }
                if (this.updateCoordinator.needsReboot()) {
                    displayMessage(getContext(), getContext().getString(C1661R.string.updatefirmwareoperation_update_complete_rebooting), 1, 1);
                    C2505GB.updateInstallNotification(getContext().getString(C1661R.string.updatefirmwareoperation_update_complete), false, 100, getContext());
                    ((MiBandSupport) getSupport()).onReset(1);
                } else {
                    LOG.error("BUG: Successful firmware update without reboot???");
                }
                done();
                return;
            case 11:
                displayMessage(getContext(), getContext().getString(C1661R.string.updatefirmwareoperation_metadata_updateproblem), 1, 3);
                this.firmwareInfoSent = false;
                done();
                return;
            case 12:
                if (this.firmwareInfoSent) {
                    displayMessage(getContext(), "Firmware metadata successfully sent.", 1, 1);
                    if (!this.updateCoordinator.sendFwData()) {
                        displayMessage(getContext(), getContext().getString(C1661R.string.updatefirmwareoperation_updateproblem_do_not_reboot), 1, 3);
                        done();
                    }
                    this.firmwareInfoSent = false;
                    return;
                }
                LOG.warn("firmwareInfoSent is false -- not sending firmware data even though we got meta data success notification");
                return;
            default:
                ((MiBandSupport) getSupport()).logMessageContent(value);
                return;
        }
    }

    /* JADX WARN: Multi-variable type inference failed */
    private void displayMessage(Context context, String message, int duration, int severity) {
        ((MiBandSupport) getSupport()).handleGBDeviceEvent(new GBDeviceEventDisplayMessage(message, duration, severity));
    }

    /* JADX WARN: Multi-variable type inference failed */
    private UpdateCoordinator prepareFirmwareInfo(byte[] fwBytes, int newFwVersion) throws IOException {
        int newFwSize = fwBytes.length;
        String mMac = getDevice().getAddress();
        String[] mMacOctets = mMac.split(":");
        int currentFwVersion = ((MiBandSupport) getSupport()).getDeviceInfo().getFirmwareVersion();
        int checksum = ((Integer.decode("0x" + mMacOctets[4]).intValue() << 8) | Integer.decode("0x" + mMacOctets[5]).intValue()) ^ CheckSums.getCRC16(fwBytes);
        byte[] fwInfo = prepareFirmwareUpdateA(currentFwVersion, newFwVersion, newFwSize, checksum);
        return new SingleUpdateCoordinator(fwInfo, fwBytes, true);
    }

    /* JADX WARN: Multi-variable type inference failed */
    private UpdateCoordinator prepareFirmwareInfo1S(AbstractMiFirmwareInfo info) {
        if (info.isSingleMiBandFirmware()) {
            throw new IllegalArgumentException("preparing single fw not allowed for 1S");
        }
        int fw2Version = info.getSecond().getFirmwareVersion();
        int fw1Version = info.getFirst().getFirmwareVersion();
        String[] mMacOctets = getDevice().getAddress().split(":");
        int encodedMac = (Integer.decode("0x" + mMacOctets[4]).intValue() << 8) | Integer.decode("0x" + mMacOctets[5]).intValue();
        byte[] fw2Bytes = info.getSecond().getFirmwareBytes();
        int fw2Checksum = CheckSums.getCRC16(fw2Bytes) ^ encodedMac;
        byte[] fw1Bytes = info.getFirst().getFirmwareBytes();
        int fw1Checksum = encodedMac ^ CheckSums.getCRC16(fw1Bytes);
        int fw1OldVersion = ((MiBandSupport) getSupport()).getDeviceInfo().getFirmwareVersion();
        int fw2OldVersion = ((MiBandSupport) getSupport()).getDeviceInfo().getHeartrateFirmwareVersion();
        if (!info.isSingleMiBandFirmware()) {
            LOG.info("is multi Mi Band firmware, sending fw2 (hr) first");
            byte[] fw2Info = prepareFirmwareInfo(fw2Bytes, fw2OldVersion, fw2Version, fw2Checksum, 1, true);
            byte[] fw1Info = prepareFirmwareInfo(fw1Bytes, fw1OldVersion, fw1Version, fw1Checksum, 0, true);
            return new DoubleUpdateCoordinator(fw1Info, fw1Bytes, fw2Info, fw2Bytes, true);
        }
        LOG.info("is single Mi Band firmware");
        byte[] fw1Info2 = prepareFirmwareInfo(fw1Bytes, fw1OldVersion, fw1Version, fw1Checksum, 0, true);
        return new SingleUpdateCoordinator(fw1Info2, fw1Bytes, true);
    }

    private byte[] prepareFirmwareInfo(byte[] fwBytes, int currentFwVersion, int newFwVersion, int checksum, int something, boolean reboot) {
        switch (something) {
            case -2:
                byte[] fwInfo = prepareFirmwareUpdateB(currentFwVersion, newFwVersion, fwBytes.length, checksum, 0);
                return fwInfo;
            case -1:
                byte[] fwInfo2 = prepareFirmwareUpdateA(currentFwVersion, newFwVersion, fwBytes.length, checksum);
                return fwInfo2;
            default:
                byte[] fwInfo3 = prepareFirmwareUpdateB(currentFwVersion, newFwVersion, fwBytes.length, checksum, something);
                return fwInfo3;
        }
    }

    private byte[] prepareFirmwareUpdateA(int currentFwVersion, int newFwVersion, int newFwSize, int checksum) {
        byte[] fwInfo = {7, (byte) currentFwVersion, (byte) (currentFwVersion >> 8), (byte) (currentFwVersion >> 16), (byte) (currentFwVersion >> 24), (byte) newFwVersion, (byte) (newFwVersion >> 8), (byte) (newFwVersion >> 16), (byte) (newFwVersion >> 24), (byte) newFwSize, (byte) (newFwSize >> 8), (byte) checksum, (byte) (checksum >> 8)};
        return fwInfo;
    }

    private byte[] prepareFirmwareUpdateB(int currentFwVersion, int newFwVersion, int newFwSize, int checksum, int something) {
        byte[] fwInfo = {7, (byte) currentFwVersion, (byte) (currentFwVersion >> 8), (byte) (currentFwVersion >> 16), (byte) (currentFwVersion >> 24), (byte) newFwVersion, (byte) (newFwVersion >> 8), (byte) (newFwVersion >> 16), (byte) (newFwVersion >> 24), (byte) newFwSize, (byte) (newFwSize >> 8), (byte) checksum, (byte) (checksum >> 8), (byte) something};
        return fwInfo;
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX WARN: Multi-variable type inference failed */
    public boolean sendFirmwareData(byte[] fwbytes) {
        int len = fwbytes.length;
        int packets = len / 20;
        BluetoothGattCharacteristic characteristicControlPoint = getCharacteristic(MiBandService.UUID_CHARACTERISTIC_CONTROL_POINT);
        BluetoothGattCharacteristic characteristicFWData = getCharacteristic(MiBandService.UUID_CHARACTERISTIC_FIRMWARE_DATA);
        int firmwareProgress = 0;
        char c = 0;
        try {
            TransactionBuilder builder = performInitialized("send firmware packet");
            if (GBApplication.getDeviceSpecificSharedPrefs(getDevice().getAddress()).getBoolean("low_latency_fw_update", true)) {
                ((MiBandSupport) getSupport()).setLowLatency(builder);
            }
            int i = 0;
            while (i < packets) {
                byte[] fwChunk = Arrays.copyOfRange(fwbytes, i * 20, (i * 20) + 20);
                builder.write(characteristicFWData, fwChunk);
                firmwareProgress += 20;
                int progressPercent = (int) ((firmwareProgress / len) * 100.0f);
                if (i > 0 && i % 50 == 0) {
                    byte[] bArr = new byte[1];
                    bArr[c] = 11;
                    builder.write(characteristicControlPoint, bArr);
                    builder.add(new SetProgressAction(getContext().getString(C1661R.string.updatefirmwareoperation_update_in_progress), true, progressPercent, getContext()));
                }
                i++;
                c = 0;
            }
            if (firmwareProgress < len) {
                builder.write(characteristicFWData, Arrays.copyOfRange(fwbytes, packets * 20, len));
            }
            byte[] lastChunk = {11};
            builder.write(characteristicControlPoint, lastChunk);
            builder.queue(getQueue());
            return true;
        } catch (IOException ex) {
            LOG.error("Unable to send fw to MI", (Throwable) ex);
            C2505GB.updateInstallNotification(getContext().getString(C1661R.string.updatefirmwareoperation_firmware_not_sent), false, 0, getContext());
            return false;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: classes17.dex */
    public abstract class UpdateCoordinator {
        private final boolean reboot;

        public abstract byte[] getFirmwareBytes();

        abstract byte[] getFirmwareInfo();

        public abstract boolean initNextOperation();

        public UpdateCoordinator(boolean needsReboot) {
            this.reboot = needsReboot;
        }

        public boolean sendFwInfo() {
            try {
                TransactionBuilder builder = UpdateFirmwareOperation.this.performInitialized("send firmware info");
                builder.add(new SetDeviceBusyAction(UpdateFirmwareOperation.this.getDevice(), UpdateFirmwareOperation.this.getContext().getString(C1661R.string.updating_firmware), UpdateFirmwareOperation.this.getContext()));
                builder.add(new FirmwareInfoSentAction());
                builder.write(UpdateFirmwareOperation.this.getCharacteristic(MiBandService.UUID_CHARACTERISTIC_CONTROL_POINT), getFirmwareInfo());
                builder.queue(UpdateFirmwareOperation.this.getQueue());
                return true;
            } catch (IOException e) {
                UpdateFirmwareOperation.LOG.error("Error sending firmware info: " + e.getLocalizedMessage(), (Throwable) e);
                return false;
            }
        }

        public boolean sendFwData() {
            return UpdateFirmwareOperation.this.sendFirmwareData(getFirmwareBytes());
        }

        public boolean needsReboot() {
            return this.reboot;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: classes17.dex */
    public class SingleUpdateCoordinator extends UpdateCoordinator {
        private final byte[] fwData;
        private final byte[] fwInfo;

        public SingleUpdateCoordinator(byte[] fwInfo, byte[] fwData, boolean reboot) {
            super(reboot);
            this.fwInfo = fwInfo;
            this.fwData = fwData;
        }

        @Override // id.icapps.savera.service.devices.miband.operations.UpdateFirmwareOperation.UpdateCoordinator
        public byte[] getFirmwareInfo() {
            return this.fwInfo;
        }

        @Override // id.icapps.savera.service.devices.miband.operations.UpdateFirmwareOperation.UpdateCoordinator
        public byte[] getFirmwareBytes() {
            return this.fwData;
        }

        @Override // id.icapps.savera.service.devices.miband.operations.UpdateFirmwareOperation.UpdateCoordinator
        public boolean initNextOperation() {
            return false;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: classes17.dex */
    public class DoubleUpdateCoordinator extends UpdateCoordinator {
        private byte[] currentFwData;
        private byte[] currentFwInfo;
        private final byte[] fw1Data;
        private final byte[] fw1Info;
        private final byte[] fw2Data;
        private final byte[] fw2Info;
        private State state;

        public DoubleUpdateCoordinator(byte[] fw1Info, byte[] fw1Data, byte[] fw2Info, byte[] fw2Data, boolean reboot) {
            super(reboot);
            this.state = State.INITIAL;
            this.fw1Info = fw1Info;
            this.fw1Data = fw1Data;
            this.fw2Info = fw2Info;
            this.fw2Data = fw2Data;
            this.currentFwInfo = fw2Info;
            this.currentFwData = fw2Data;
        }

        @Override // id.icapps.savera.service.devices.miband.operations.UpdateFirmwareOperation.UpdateCoordinator
        public byte[] getFirmwareInfo() {
            return this.currentFwInfo;
        }

        @Override // id.icapps.savera.service.devices.miband.operations.UpdateFirmwareOperation.UpdateCoordinator
        public byte[] getFirmwareBytes() {
            return this.currentFwData;
        }

        @Override // id.icapps.savera.service.devices.miband.operations.UpdateFirmwareOperation.UpdateCoordinator
        public boolean initNextOperation() {
            switch (this.state) {
                case INITIAL:
                    this.currentFwInfo = this.fw2Info;
                    this.currentFwData = this.fw2Data;
                    this.state = State.SEND_FW2;
                    return true;
                case SEND_FW2:
                    this.currentFwInfo = this.fw1Info;
                    this.currentFwData = this.fw1Data;
                    this.state = State.SEND_FW1;
                    return (this.fw1Info == null || this.fw1Data == null) ? false : true;
                case SEND_FW1:
                    this.currentFwInfo = null;
                    this.currentFwData = null;
                    this.state = State.FINISHED;
                    return false;
                default:
                    this.state = State.UNKNOWN;
                    return false;
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: classes17.dex */
    public class FirmwareInfoSentAction extends PlainAction {
        private FirmwareInfoSentAction() {
        }

        @Override // id.icapps.savera.service.btle.BtLEAction
        public boolean run(BluetoothGatt gatt) {
            if (UpdateFirmwareOperation.this.isOperationRunning()) {
                UpdateFirmwareOperation.this.firmwareInfoSent = true;
            }
            return true;
        }
    }
}
