package no.nordicsemi.android.dfu;

import android.bluetooth.BluetoothGatt;
import android.bluetooth.BluetoothGattCharacteristic;
import android.bluetooth.BluetoothGattService;
import android.content.Intent;
import android.os.Build;
import java.util.UUID;
import no.nordicsemi.android.dfu.BaseCustomDfuImpl;
import no.nordicsemi.android.dfu.internal.exception.DeviceDisconnectedException;
import no.nordicsemi.android.dfu.internal.exception.DfuException;
import no.nordicsemi.android.dfu.internal.exception.UnknownResponseException;
import no.nordicsemi.android.dfu.internal.exception.UploadAbortedException;

/* JADX INFO: Access modifiers changed from: package-private */
/* loaded from: classes19.dex */
public class LegacyDfuImpl extends BaseCustomDfuImpl {
    private static final int DFU_STATUS_SUCCESS = 1;
    private static final int OP_CODE_ACTIVATE_AND_RESET_KEY = 5;
    private static final int OP_CODE_INIT_DFU_PARAMS_KEY = 2;
    private static final int OP_CODE_PACKET_RECEIPT_NOTIF_KEY = 17;
    private static final int OP_CODE_PACKET_RECEIPT_NOTIF_REQ_KEY = 8;
    private static final int OP_CODE_RECEIVE_FIRMWARE_IMAGE_KEY = 3;
    private static final int OP_CODE_RESET_KEY = 6;
    private static final int OP_CODE_RESPONSE_CODE_KEY = 16;
    private static final int OP_CODE_START_DFU_KEY = 1;
    private static final int OP_CODE_VALIDATE_KEY = 4;
    private final LegacyBluetoothCallback mBluetoothCallback;
    private BluetoothGattCharacteristic mControlPointCharacteristic;
    private boolean mImageSizeInProgress;
    private BluetoothGattCharacteristic mPacketCharacteristic;
    static final UUID DEFAULT_DFU_SERVICE_UUID = new UUID(23296205844446L, 1523193452336828707L);
    static final UUID DEFAULT_DFU_CONTROL_POINT_UUID = new UUID(23300500811742L, 1523193452336828707L);
    static final UUID DEFAULT_DFU_PACKET_UUID = new UUID(23304795779038L, 1523193452336828707L);
    static final UUID DEFAULT_DFU_VERSION_UUID = new UUID(23313385713630L, 1523193452336828707L);
    static UUID DFU_SERVICE_UUID = DEFAULT_DFU_SERVICE_UUID;
    static UUID DFU_CONTROL_POINT_UUID = DEFAULT_DFU_CONTROL_POINT_UUID;
    static UUID DFU_PACKET_UUID = DEFAULT_DFU_PACKET_UUID;
    static UUID DFU_VERSION_UUID = DEFAULT_DFU_VERSION_UUID;
    private static final byte[] OP_CODE_START_DFU = {1, 0};
    private static final byte[] OP_CODE_START_DFU_V1 = {1};
    private static final byte[] OP_CODE_INIT_DFU_PARAMS = {2};
    private static final byte[] OP_CODE_INIT_DFU_PARAMS_START = {2, 0};
    private static final byte[] OP_CODE_INIT_DFU_PARAMS_COMPLETE = {2, 1};
    private static final byte[] OP_CODE_RECEIVE_FIRMWARE_IMAGE = {3};
    private static final byte[] OP_CODE_VALIDATE = {4};
    private static final byte[] OP_CODE_ACTIVATE_AND_RESET = {5};
    private static final byte[] OP_CODE_RESET = {6};
    private static final byte[] OP_CODE_PACKET_RECEIPT_NOTIF_REQ = {8, 0, 0};

    /* JADX INFO: Access modifiers changed from: protected */
    /* loaded from: classes19.dex */
    public class LegacyBluetoothCallback extends BaseCustomDfuImpl.BaseCustomBluetoothCallback {
        protected LegacyBluetoothCallback() {
            super();
        }

        @Override // no.nordicsemi.android.dfu.BaseCustomDfuImpl.BaseCustomBluetoothCallback
        protected void onPacketCharacteristicWrite() {
            if (LegacyDfuImpl.this.mImageSizeInProgress) {
                LegacyDfuImpl.this.mImageSizeInProgress = false;
            }
        }

        @Override // no.nordicsemi.android.dfu.BaseDfuImpl.BaseBluetoothGattCallback, android.bluetooth.BluetoothGattCallback
        public void onCharacteristicChanged(BluetoothGatt gatt, BluetoothGattCharacteristic characteristic, byte[] value) {
            int responseType = value[0] & 255;
            if (responseType == 17) {
                LegacyDfuImpl.this.mProgressInfo.setBytesReceived(getInt(value, 1));
                handlePacketReceiptNotification(gatt, characteristic, value);
            } else if (!LegacyDfuImpl.this.mRemoteErrorOccurred) {
                int status = value[2] & 255;
                if (status != 1) {
                    LegacyDfuImpl.this.mRemoteErrorOccurred = true;
                }
                handleNotification(gatt, characteristic, value);
            }
            LegacyDfuImpl.this.notifyLock();
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public LegacyDfuImpl(Intent intent, DfuBaseService service) {
        super(intent, service);
        this.mBluetoothCallback = new LegacyBluetoothCallback();
    }

    @Override // no.nordicsemi.android.dfu.DfuService
    public boolean isClientCompatible(Intent intent, BluetoothGatt gatt) {
        BluetoothGattCharacteristic characteristic;
        BluetoothGattService dfuService = gatt.getService(DFU_SERVICE_UUID);
        if (dfuService == null || (characteristic = dfuService.getCharacteristic(DFU_CONTROL_POINT_UUID)) == null || characteristic.getDescriptor(CLIENT_CHARACTERISTIC_CONFIG) == null) {
            return false;
        }
        this.mControlPointCharacteristic = characteristic;
        this.mPacketCharacteristic = dfuService.getCharacteristic(DFU_PACKET_UUID);
        return this.mPacketCharacteristic != null;
    }

    @Override // no.nordicsemi.android.dfu.DfuCallback
    public BaseCustomDfuImpl.BaseCustomBluetoothCallback getGattCallback() {
        return this.mBluetoothCallback;
    }

    @Override // no.nordicsemi.android.dfu.BaseCustomDfuImpl
    protected UUID getControlPointCharacteristicUUID() {
        return DFU_CONTROL_POINT_UUID;
    }

    @Override // no.nordicsemi.android.dfu.BaseCustomDfuImpl
    protected UUID getPacketCharacteristicUUID() {
        return DFU_PACKET_UUID;
    }

    @Override // no.nordicsemi.android.dfu.BaseCustomDfuImpl
    protected UUID getDfuServiceUUID() {
        return DFU_SERVICE_UUID;
    }

    /* JADX WARN: Removed duplicated region for block: B:106:0x0730 A[Catch: RemoteDfuException -> 0x0762, UnknownResponseException -> 0x0766, UploadAbortedException -> 0x076e, TryCatch #20 {RemoteDfuException -> 0x0762, UnknownResponseException -> 0x0766, UploadAbortedException -> 0x076e, blocks: (B:88:0x0721, B:104:0x0726, B:105:0x072f, B:106:0x0730, B:107:0x073a, B:110:0x073c, B:111:0x0748, B:158:0x0749, B:159:0x0751, B:161:0x0759, B:163:0x0761), top: B:39:0x013c }] */
    /* JADX WARN: Removed duplicated region for block: B:121:0x025d A[Catch: UnknownResponseException -> 0x0238, UploadAbortedException -> 0x0242, RemoteDfuException -> 0x0398, TryCatch #4 {RemoteDfuException -> 0x0398, blocks: (B:119:0x0256, B:121:0x025d, B:123:0x0261, B:125:0x0265, B:171:0x0395, B:172:0x0397), top: B:118:0x0256 }] */
    /* JADX WARN: Removed duplicated region for block: B:172:0x0397 A[Catch: UnknownResponseException -> 0x0238, UploadAbortedException -> 0x0242, RemoteDfuException -> 0x0398, TRY_LEAVE, TryCatch #4 {RemoteDfuException -> 0x0398, blocks: (B:119:0x0256, B:121:0x025d, B:123:0x0261, B:125:0x0265, B:171:0x0395, B:172:0x0397), top: B:118:0x0256 }] */
    /* JADX WARN: Removed duplicated region for block: B:59:0x046a A[Catch: UnknownResponseException -> 0x0238, UploadAbortedException -> 0x0242, RemoteDfuException -> 0x045c, TRY_ENTER, TryCatch #0 {RemoteDfuException -> 0x045c, blocks: (B:59:0x046a, B:61:0x0475, B:62:0x04eb, B:65:0x0521, B:66:0x0528, B:67:0x04bb, B:69:0x052b, B:71:0x052f, B:76:0x053d, B:153:0x0458), top: B:40:0x013c }] */
    /* JADX WARN: Removed duplicated region for block: B:69:0x052b A[Catch: UnknownResponseException -> 0x0238, UploadAbortedException -> 0x0242, RemoteDfuException -> 0x045c, TryCatch #0 {RemoteDfuException -> 0x045c, blocks: (B:59:0x046a, B:61:0x0475, B:62:0x04eb, B:65:0x0521, B:66:0x0528, B:67:0x04bb, B:69:0x052b, B:71:0x052f, B:76:0x053d, B:153:0x0458), top: B:40:0x013c }] */
    /* JADX WARN: Removed duplicated region for block: B:76:0x053d A[Catch: UnknownResponseException -> 0x0238, UploadAbortedException -> 0x0242, RemoteDfuException -> 0x045c, TRY_ENTER, TRY_LEAVE, TryCatch #0 {RemoteDfuException -> 0x045c, blocks: (B:59:0x046a, B:61:0x0475, B:62:0x04eb, B:65:0x0521, B:66:0x0528, B:67:0x04bb, B:69:0x052b, B:71:0x052f, B:76:0x053d, B:153:0x0458), top: B:40:0x013c }] */
    /* JADX WARN: Removed duplicated region for block: B:82:0x0624 A[Catch: RemoteDfuException -> 0x0776, UnknownResponseException -> 0x0778, UploadAbortedException -> 0x077a, TryCatch #22 {RemoteDfuException -> 0x0776, UnknownResponseException -> 0x0778, UploadAbortedException -> 0x077a, blocks: (B:57:0x0466, B:77:0x0583, B:79:0x05a2, B:80:0x05b6, B:82:0x0624, B:84:0x06f2, B:112:0x0539, B:146:0x039c, B:150:0x03a6), top: B:145:0x039c }] */
    @Override // no.nordicsemi.android.dfu.DfuService
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    public void performDfu(android.content.Intent r30) throws no.nordicsemi.android.dfu.internal.exception.DfuException, no.nordicsemi.android.dfu.internal.exception.DeviceDisconnectedException, no.nordicsemi.android.dfu.internal.exception.UploadAbortedException {
        /*
            Method dump skipped, instructions count: 2157
            To view this dump add '--comments-level debug' option
        */
        throw new UnsupportedOperationException("Method not decompiled: no.nordicsemi.android.dfu.LegacyDfuImpl.performDfu(android.content.Intent):void");
    }

    private void setNumberOfPackets(byte[] data, int value) {
        data[1] = (byte) (value & 255);
        data[2] = (byte) ((value >> 8) & 255);
    }

    private void setImageSize(byte[] data, int size, int offset) {
        data[offset] = (byte) (size & 255);
        data[offset + 1] = (byte) ((size >> 8) & 255);
        data[offset + 2] = (byte) ((size >> 16) & 255);
        data[offset + 3] = (byte) ((size >> 24) & 255);
    }

    private int getStatusCode(byte[] response, int request) throws UnknownResponseException {
        if (response == null || response.length != 3 || response[0] != 16 || response[1] != request || response[2] < 1 || response[2] > 6) {
            throw new UnknownResponseException("Invalid response received", response, 16, request);
        }
        return response[2];
    }

    private int readVersion(BluetoothGattCharacteristic characteristic) {
        if (characteristic != null) {
            return characteristic.getIntValue(18, 0).intValue();
        }
        return 0;
    }

    private void writeOpCode(BluetoothGattCharacteristic characteristic, byte[] value) throws DeviceDisconnectedException, DfuException, UploadAbortedException {
        boolean reset = value[0] == 6 || value[0] == 5;
        writeOpCode(characteristic, value, reset);
    }

    private void writeImageSize(BluetoothGattCharacteristic characteristic, int imageSize) throws DeviceDisconnectedException, DfuException, UploadAbortedException {
        this.mReceivedData = null;
        this.mError = 0;
        this.mImageSizeInProgress = true;
        byte[] value = new byte[4];
        setImageSize(value, imageSize, 0);
        this.mService.sendLogBroadcast(1, "Writing to characteristic " + characteristic.getUuid() + ", value (0x): " + parse(value));
        if (Build.VERSION.SDK_INT >= 33) {
            this.mService.sendLogBroadcast(0, "gatt.writeCharacteristic(" + characteristic.getUuid() + ", value=" + parse(value) + ", WRITE_TYPE_NO_RESPONSE)");
            this.mGatt.writeCharacteristic(characteristic, value, 1);
        } else {
            characteristic.setWriteType(1);
            characteristic.setValue(value);
            this.mService.sendLogBroadcast(0, "gatt.writeCharacteristic(" + characteristic.getUuid() + ")");
            this.mGatt.writeCharacteristic(characteristic);
        }
        try {
            synchronized (this.mLock) {
                while (true) {
                    if ((!this.mImageSizeInProgress || !this.mConnected || this.mError != 0 || this.mAborted) && !this.mPaused) {
                        break;
                    } else {
                        this.mLock.wait();
                    }
                }
            }
        } catch (InterruptedException e) {
            loge("Sleeping interrupted", e);
        }
        if (this.mAborted) {
            throw new UploadAbortedException();
        }
        if (!this.mConnected) {
            throw new DeviceDisconnectedException("Unable to write Image Size: device disconnected");
        }
        if (this.mError != 0) {
            throw new DfuException("Unable to write Image Size", this.mError);
        }
    }

    private void writeImageSize(BluetoothGattCharacteristic characteristic, int softDeviceImageSize, int bootloaderImageSize, int appImageSize) throws DeviceDisconnectedException, DfuException, UploadAbortedException {
        this.mReceivedData = null;
        this.mError = 0;
        this.mImageSizeInProgress = true;
        byte[] value = new byte[12];
        setImageSize(value, softDeviceImageSize, 0);
        setImageSize(value, bootloaderImageSize, 4);
        setImageSize(value, appImageSize, 8);
        this.mService.sendLogBroadcast(1, "Writing to characteristic " + characteristic.getUuid() + ", value (0x): " + parse(value));
        if (Build.VERSION.SDK_INT >= 33) {
            this.mService.sendLogBroadcast(0, "gatt.writeCharacteristic(" + characteristic.getUuid() + ", value=" + parse(value) + ", WRITE_TYPE_NO_RESPONSE)");
            this.mGatt.writeCharacteristic(characteristic, value, 1);
        } else {
            characteristic.setWriteType(1);
            characteristic.setValue(value);
            this.mService.sendLogBroadcast(0, "gatt.writeCharacteristic(" + characteristic.getUuid() + ")");
            this.mGatt.writeCharacteristic(characteristic);
        }
        try {
            synchronized (this.mLock) {
                while (true) {
                    if ((!this.mImageSizeInProgress || !this.mConnected || this.mError != 0 || this.mAborted) && !this.mPaused) {
                        break;
                    } else {
                        this.mLock.wait();
                    }
                }
            }
        } catch (InterruptedException e) {
            loge("Sleeping interrupted", e);
        }
        if (this.mAborted) {
            throw new UploadAbortedException();
        }
        if (!this.mConnected) {
            throw new DeviceDisconnectedException("Unable to write Image Sizes: device disconnected");
        }
        if (this.mError != 0) {
            throw new DfuException("Unable to write Image Sizes", this.mError);
        }
    }

    private void resetAndRestart(BluetoothGatt gatt, Intent intent) throws DfuException, DeviceDisconnectedException, UploadAbortedException {
        this.mService.sendLogBroadcast(15, "Last upload interrupted. Restarting device...");
        this.mProgressInfo.setProgress(-5);
        logi("Sending Reset command (Op Code = 6)");
        writeOpCode(this.mControlPointCharacteristic, OP_CODE_RESET);
        this.mService.sendLogBroadcast(10, "Reset request sent");
        this.mService.waitUntilDisconnected();
        this.mService.sendLogBroadcast(5, "Disconnected by the remote device");
        BluetoothGattService gas = gatt.getService(GENERIC_ATTRIBUTE_SERVICE_UUID);
        boolean hasServiceChanged = (gas == null || gas.getCharacteristic(SERVICE_CHANGED_UUID) == null) ? false : true;
        this.mService.refreshDeviceCache(gatt, hasServiceChanged ? false : true);
        this.mService.close(gatt);
        logi("Restarting the service");
        Intent newIntent = new Intent();
        newIntent.fillIn(intent, 24);
        restartService(newIntent, false);
    }
}
