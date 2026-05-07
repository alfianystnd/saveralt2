package no.nordicsemi.android.dfu;

import android.bluetooth.BluetoothGatt;
import android.bluetooth.BluetoothGattCharacteristic;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;
import android.preference.PreferenceManager;
import java.io.IOException;
import java.util.UUID;
import java.util.zip.CRC32;
import no.nordicsemi.android.dfu.BaseDfuImpl;
import no.nordicsemi.android.dfu.internal.exception.DeviceDisconnectedException;
import no.nordicsemi.android.dfu.internal.exception.DfuException;
import no.nordicsemi.android.dfu.internal.exception.HexFileValidationException;
import no.nordicsemi.android.dfu.internal.exception.UploadAbortedException;

/* JADX INFO: Access modifiers changed from: package-private */
/* loaded from: classes19.dex */
public abstract class BaseCustomDfuImpl extends BaseDfuImpl {
    boolean mFirmwareUploadInProgress;
    private boolean mInitPacketInProgress;
    int mPacketsBeforeNotification;
    private int mPacketsSentSinceNotification;
    boolean mRemoteErrorOccurred;

    protected abstract UUID getControlPointCharacteristicUUID();

    protected abstract UUID getDfuServiceUUID();

    protected abstract UUID getPacketCharacteristicUUID();

    /* loaded from: classes19.dex */
    class BaseCustomBluetoothCallback extends BaseDfuImpl.BaseBluetoothGattCallback {
        /* JADX INFO: Access modifiers changed from: package-private */
        public BaseCustomBluetoothCallback() {
            super();
        }

        protected void onPacketCharacteristicWrite() {
        }

        @Override // android.bluetooth.BluetoothGattCallback
        public void onCharacteristicWrite(BluetoothGatt gatt, BluetoothGattCharacteristic characteristic, int status) {
            if (status == 0) {
                UUID uuid = characteristic.getUuid();
                if (uuid.equals(BaseCustomDfuImpl.this.getPacketCharacteristicUUID())) {
                    if (BaseCustomDfuImpl.this.mInitPacketInProgress) {
                        BaseCustomDfuImpl.this.mService.sendLogBroadcast(5, "Data written to " + uuid);
                        BaseCustomDfuImpl.this.mInitPacketInProgress = false;
                    } else if (BaseCustomDfuImpl.this.mFirmwareUploadInProgress) {
                        BaseCustomDfuImpl.this.mPacketsSentSinceNotification++;
                        boolean notificationExpected = BaseCustomDfuImpl.this.mPacketsBeforeNotification > 0 && BaseCustomDfuImpl.this.mPacketsSentSinceNotification >= BaseCustomDfuImpl.this.mPacketsBeforeNotification;
                        boolean lastPacketTransferred = BaseCustomDfuImpl.this.mProgressInfo.isComplete();
                        boolean lastObjectPacketTransferred = BaseCustomDfuImpl.this.mProgressInfo.isObjectComplete();
                        if (notificationExpected) {
                            return;
                        }
                        if (lastPacketTransferred || lastObjectPacketTransferred) {
                            BaseCustomDfuImpl.this.mFirmwareUploadInProgress = false;
                            BaseCustomDfuImpl.this.notifyLock();
                            return;
                        }
                        try {
                            BaseCustomDfuImpl.this.waitIfPaused();
                            if (!BaseCustomDfuImpl.this.mAborted && BaseCustomDfuImpl.this.mError == 0 && !BaseCustomDfuImpl.this.mRemoteErrorOccurred && !BaseCustomDfuImpl.this.mResetRequestSent) {
                                int available = BaseCustomDfuImpl.this.mProgressInfo.getAvailableObjectSizeIsBytes();
                                byte[] buffer = BaseCustomDfuImpl.this.mBuffer;
                                if (available < buffer.length) {
                                    buffer = new byte[available];
                                }
                                int size = BaseCustomDfuImpl.this.mFirmwareStream.read(buffer);
                                BaseCustomDfuImpl.this.writePacket(gatt, characteristic, buffer, size);
                                return;
                            }
                            BaseCustomDfuImpl.this.mFirmwareUploadInProgress = false;
                            BaseCustomDfuImpl.this.mService.sendLogBroadcast(15, "Upload terminated");
                            BaseCustomDfuImpl.this.notifyLock();
                            return;
                        } catch (HexFileValidationException e) {
                            BaseCustomDfuImpl.this.loge("Invalid HEX file");
                            BaseCustomDfuImpl.this.mError = 4099;
                        } catch (IOException e2) {
                            BaseCustomDfuImpl.this.loge("Error while reading the input stream", e2);
                            BaseCustomDfuImpl.this.mError = 4100;
                        }
                    } else {
                        BaseCustomDfuImpl.this.mService.sendLogBroadcast(5, "Data written to " + uuid);
                        onPacketCharacteristicWrite();
                    }
                } else {
                    BaseCustomDfuImpl.this.mService.sendLogBroadcast(5, "Data written to " + uuid);
                    BaseCustomDfuImpl.this.mRequestCompleted = true;
                }
            } else if (BaseCustomDfuImpl.this.mResetRequestSent) {
                BaseCustomDfuImpl.this.mRequestCompleted = true;
            } else {
                BaseCustomDfuImpl.this.loge("Characteristic write error: " + status);
                BaseCustomDfuImpl.this.mError = status | 16384;
            }
            BaseCustomDfuImpl.this.notifyLock();
        }

        /* JADX INFO: Access modifiers changed from: package-private */
        public void handlePacketReceiptNotification(BluetoothGatt gatt, BluetoothGattCharacteristic characteristic, byte[] value) {
            if (!BaseCustomDfuImpl.this.mFirmwareUploadInProgress) {
                handleNotification(gatt, characteristic, value);
                return;
            }
            BluetoothGattCharacteristic packetCharacteristic = gatt.getService(BaseCustomDfuImpl.this.getDfuServiceUUID()).getCharacteristic(BaseCustomDfuImpl.this.getPacketCharacteristicUUID());
            try {
                BaseCustomDfuImpl.this.mPacketsSentSinceNotification = 0;
                BaseCustomDfuImpl.this.waitIfPaused();
                if (!BaseCustomDfuImpl.this.mAborted && BaseCustomDfuImpl.this.mError == 0 && !BaseCustomDfuImpl.this.mRemoteErrorOccurred && !BaseCustomDfuImpl.this.mResetRequestSent) {
                    boolean lastPacketTransferred = BaseCustomDfuImpl.this.mProgressInfo.isComplete();
                    boolean lastObjectPacketTransferred = BaseCustomDfuImpl.this.mProgressInfo.isObjectComplete();
                    if (!lastPacketTransferred && !lastObjectPacketTransferred) {
                        int available = BaseCustomDfuImpl.this.mProgressInfo.getAvailableObjectSizeIsBytes();
                        byte[] buffer = BaseCustomDfuImpl.this.mBuffer;
                        if (available < buffer.length) {
                            buffer = new byte[available];
                        }
                        int size = BaseCustomDfuImpl.this.mFirmwareStream.read(buffer);
                        BaseCustomDfuImpl.this.writePacket(gatt, packetCharacteristic, buffer, size);
                        return;
                    }
                    BaseCustomDfuImpl.this.mFirmwareUploadInProgress = false;
                    BaseCustomDfuImpl.this.notifyLock();
                    return;
                }
                BaseCustomDfuImpl.this.mFirmwareUploadInProgress = false;
                BaseCustomDfuImpl.this.mService.sendLogBroadcast(15, "Upload terminated");
            } catch (HexFileValidationException e) {
                BaseCustomDfuImpl.this.loge("Invalid HEX file");
                BaseCustomDfuImpl.this.mError = 4099;
            } catch (IOException e2) {
                BaseCustomDfuImpl.this.loge("Error while reading the input stream", e2);
                BaseCustomDfuImpl.this.mError = 4100;
            }
        }

        /* JADX INFO: Access modifiers changed from: package-private */
        public void handleNotification(BluetoothGatt gatt, BluetoothGattCharacteristic characteristic, byte[] value) {
            BaseCustomDfuImpl.this.mService.sendLogBroadcast(5, "Notification received from " + characteristic.getUuid() + ", value (0x): " + parse(value));
            BaseCustomDfuImpl.this.mReceivedData = value;
            BaseCustomDfuImpl.this.mFirmwareUploadInProgress = false;
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public BaseCustomDfuImpl(Intent intent, DfuBaseService service) {
        super(intent, service);
        int numberOfPackets;
        if (intent.hasExtra(DfuBaseService.EXTRA_PACKET_RECEIPT_NOTIFICATIONS_ENABLED)) {
            boolean packetReceiptNotificationEnabled = intent.getBooleanExtra(DfuBaseService.EXTRA_PACKET_RECEIPT_NOTIFICATIONS_ENABLED, Build.VERSION.SDK_INT < 23);
            int numberOfPackets2 = intent.getIntExtra(DfuBaseService.EXTRA_PACKET_RECEIPT_NOTIFICATIONS_VALUE, 12);
            this.mPacketsBeforeNotification = packetReceiptNotificationEnabled ? (numberOfPackets2 < 0 || numberOfPackets2 > 65535) ? 12 : numberOfPackets2 : 0;
            return;
        }
        SharedPreferences preferences = PreferenceManager.getDefaultSharedPreferences(service);
        boolean packetReceiptNotificationEnabled2 = preferences.getBoolean(DfuSettingsConstants.SETTINGS_PACKET_RECEIPT_NOTIFICATION_ENABLED, Build.VERSION.SDK_INT < 23);
        String value = preferences.getString(DfuSettingsConstants.SETTINGS_NUMBER_OF_PACKETS, String.valueOf(12));
        try {
            numberOfPackets = Integer.parseInt(value);
            if (numberOfPackets < 0 || numberOfPackets > 65535) {
                numberOfPackets = 12;
            }
        } catch (NumberFormatException e) {
            numberOfPackets = 12;
        }
        this.mPacketsBeforeNotification = packetReceiptNotificationEnabled2 ? numberOfPackets : 0;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public void writeInitData(BluetoothGattCharacteristic characteristic, CRC32 crc32) throws DfuException, DeviceDisconnectedException, UploadAbortedException {
        try {
            byte[] data = this.mBuffer;
            while (true) {
                int size = this.mInitPacketStream.read(data, 0, data.length);
                if (size != -1) {
                    writeInitPacket(characteristic, data, size);
                    if (crc32 != null) {
                        crc32.update(data, 0, size);
                    }
                } else {
                    return;
                }
            }
        } catch (IOException e) {
            loge("Error while reading Init packet file", e);
            throw new DfuException("Error while reading Init packet file", 4098);
        }
    }

    private void writeInitPacket(BluetoothGattCharacteristic characteristic, byte[] buffer, int size) throws DeviceDisconnectedException, DfuException, UploadAbortedException {
        if (this.mAborted) {
            throw new UploadAbortedException();
        }
        byte[] locBuffer = buffer;
        if (buffer.length != size) {
            locBuffer = new byte[size];
            System.arraycopy(buffer, 0, locBuffer, 0, size);
        }
        this.mReceivedData = null;
        this.mError = 0;
        this.mInitPacketInProgress = true;
        logi("Sending init packet (size: " + locBuffer.length + ", value: 0x" + parse(locBuffer) + ")");
        this.mService.sendLogBroadcast(1, "Writing to characteristic " + characteristic.getUuid() + " value (0x): " + parse(locBuffer));
        if (Build.VERSION.SDK_INT >= 33) {
            this.mService.sendLogBroadcast(0, "gatt.writeCharacteristic(" + characteristic.getUuid() + ", value=0x" + parse(locBuffer) + ", WRITE_TYPE_NO_RESPONSE)");
            this.mGatt.writeCharacteristic(characteristic, locBuffer, 1);
        } else {
            characteristic.setWriteType(1);
            characteristic.setValue(locBuffer);
            this.mService.sendLogBroadcast(0, "gatt.writeCharacteristic(" + characteristic.getUuid() + ")");
            this.mGatt.writeCharacteristic(characteristic);
        }
        try {
            synchronized (this.mLock) {
                while (true) {
                    if ((!this.mInitPacketInProgress || !this.mConnected || this.mError != 0) && !this.mPaused) {
                        break;
                    } else {
                        this.mLock.wait();
                    }
                }
            }
        } catch (InterruptedException e) {
            loge("Sleeping interrupted", e);
        }
        if (!this.mConnected) {
            throw new DeviceDisconnectedException("Unable to write Init DFU Parameters: device disconnected");
        }
        if (this.mError != 0) {
            throw new DfuException("Unable to write Init DFU Parameters", this.mError);
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public void uploadFirmwareImage(BluetoothGattCharacteristic packetCharacteristic) throws DeviceDisconnectedException, DfuException, UploadAbortedException {
        if (this.mAborted) {
            throw new UploadAbortedException();
        }
        this.mReceivedData = null;
        this.mError = 0;
        this.mFirmwareUploadInProgress = true;
        this.mPacketsSentSinceNotification = 0;
        try {
            int available = this.mProgressInfo.getAvailableObjectSizeIsBytes();
            byte[] buffer = this.mBuffer;
            if (available < buffer.length) {
                buffer = new byte[available];
            }
            int size = this.mFirmwareStream.read(buffer);
            this.mService.sendLogBroadcast(1, "Sending firmware to characteristic " + packetCharacteristic.getUuid() + "...");
            writePacket(this.mGatt, packetCharacteristic, buffer, size);
            try {
                synchronized (this.mLock) {
                    while (true) {
                        if ((!this.mFirmwareUploadInProgress || this.mReceivedData != null || !this.mConnected || this.mError != 0) && !this.mPaused) {
                            break;
                        } else {
                            this.mLock.wait();
                        }
                    }
                }
            } catch (InterruptedException e) {
                loge("Sleeping interrupted", e);
            }
            if (!this.mConnected) {
                throw new DeviceDisconnectedException("Uploading Firmware Image failed: device disconnected");
            }
            if (this.mError != 0) {
                throw new DfuException("Uploading Firmware Image failed", this.mError);
            }
        } catch (HexFileValidationException e2) {
            throw new DfuException("HEX file not valid", 4099);
        } catch (IOException e3) {
            throw new DfuException("Error while reading file", 4100);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void writePacket(BluetoothGatt gatt, BluetoothGattCharacteristic characteristic, byte[] buffer, int size) {
        byte[] locBuffer = buffer;
        if (size <= 0) {
            return;
        }
        if (buffer.length != size) {
            locBuffer = new byte[size];
            System.arraycopy(buffer, 0, locBuffer, 0, size);
        }
        this.mProgressInfo.addBytesSent(size);
        if (Build.VERSION.SDK_INT >= 33) {
            gatt.writeCharacteristic(characteristic, locBuffer, 1);
            return;
        }
        characteristic.setWriteType(1);
        characteristic.setValue(locBuffer);
        gatt.writeCharacteristic(characteristic);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public void finalize(Intent intent, boolean forceRefresh) {
        boolean keepBond = intent.getBooleanExtra(DfuBaseService.EXTRA_KEEP_BOND, false);
        this.mService.refreshDeviceCache(this.mGatt, forceRefresh || !keepBond);
        this.mService.close(this.mGatt);
        if (this.mGatt.getDevice().getBondState() == 12) {
            boolean restoreBond = intent.getBooleanExtra(DfuBaseService.EXTRA_RESTORE_BOND, false);
            if (restoreBond || !keepBond) {
                removeBond();
                this.mService.waitFor(2000L);
            }
            if (restoreBond && (this.mFileType & 4) > 0 && !createBond()) {
                logw("Creating bond failed");
            }
        }
        if (this.mProgressInfo.isLastPart()) {
            this.mProgressInfo.setProgress(-6);
            return;
        }
        logi("Starting service that will upload application");
        Intent newIntent = new Intent();
        newIntent.fillIn(intent, 24);
        newIntent.putExtra(DfuBaseService.EXTRA_FILE_MIME_TYPE, DfuBaseService.MIME_TYPE_ZIP);
        newIntent.putExtra(DfuBaseService.EXTRA_FILE_TYPE, 4);
        newIntent.putExtra(DfuBaseService.EXTRA_PART_CURRENT, this.mProgressInfo.getCurrentPart() + 1);
        newIntent.putExtra(DfuBaseService.EXTRA_PARTS_TOTAL, this.mProgressInfo.getTotalParts());
        restartService(newIntent, true);
    }
}
