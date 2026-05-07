package no.nordicsemi.android.dfu;

import android.bluetooth.BluetoothGatt;
import android.bluetooth.BluetoothGattCharacteristic;
import android.bluetooth.BluetoothGattService;
import android.content.Intent;
import java.io.InputStream;
import java.util.Locale;
import java.util.UUID;
import no.nordicsemi.android.dfu.BaseCustomDfuImpl;
import no.nordicsemi.android.dfu.BaseDfuImpl;
import no.nordicsemi.android.dfu.internal.ArchiveInputStream;
import no.nordicsemi.android.dfu.internal.exception.DeviceDisconnectedException;
import no.nordicsemi.android.dfu.internal.exception.DfuException;
import no.nordicsemi.android.dfu.internal.exception.RemoteDfuException;
import no.nordicsemi.android.dfu.internal.exception.RemoteDfuExtendedErrorException;
import no.nordicsemi.android.dfu.internal.exception.UnknownResponseException;
import no.nordicsemi.android.dfu.internal.exception.UploadAbortedException;
import no.nordicsemi.android.error.SecureDfuError;

/* JADX INFO: Access modifiers changed from: package-private */
/* loaded from: classes19.dex */
public class SecureDfuImpl extends BaseCustomDfuImpl {
    private static final int DFU_STATUS_SUCCESS = 1;
    private static final int MAX_ATTEMPTS = 3;
    private static final int OBJECT_COMMAND = 1;
    private static final int OBJECT_DATA = 2;
    private static final int OP_CODE_CALCULATE_CHECKSUM_KEY = 3;
    private static final int OP_CODE_CREATE_KEY = 1;
    private static final int OP_CODE_EXECUTE_KEY = 4;
    private static final int OP_CODE_PACKET_RECEIPT_NOTIF_REQ_KEY = 2;
    private static final int OP_CODE_RESPONSE_CODE_KEY = 96;
    private static final int OP_CODE_SELECT_OBJECT_KEY = 6;
    private final SecureBluetoothCallback mBluetoothCallback;
    private BluetoothGattCharacteristic mControlPointCharacteristic;
    private BluetoothGattCharacteristic mPacketCharacteristic;
    private long prepareObjectDelay;
    static final UUID DEFAULT_DFU_SERVICE_UUID = new UUID(279658205548544L, -9223371485494954757L);
    static final UUID DEFAULT_DFU_CONTROL_POINT_UUID = new UUID(-8157989241631715488L, -6937650605005804976L);
    static final UUID DEFAULT_DFU_PACKET_UUID = new UUID(-8157989237336748192L, -6937650605005804976L);
    static UUID DFU_SERVICE_UUID = DEFAULT_DFU_SERVICE_UUID;
    static UUID DFU_CONTROL_POINT_UUID = DEFAULT_DFU_CONTROL_POINT_UUID;
    static UUID DFU_PACKET_UUID = DEFAULT_DFU_PACKET_UUID;
    private static final byte[] OP_CODE_CREATE_COMMAND = {1, 1, 0, 0, 0, 0};
    private static final byte[] OP_CODE_CREATE_DATA = {1, 2, 0, 0, 0, 0};
    private static final byte[] OP_CODE_PACKET_RECEIPT_NOTIF_REQ = {2, 0, 0};
    private static final byte[] OP_CODE_CALCULATE_CHECKSUM = {3};
    private static final byte[] OP_CODE_EXECUTE = {4};
    private static final byte[] OP_CODE_SELECT_OBJECT = {6, 0};

    /* JADX INFO: Access modifiers changed from: protected */
    /* loaded from: classes19.dex */
    public class SecureBluetoothCallback extends BaseCustomDfuImpl.BaseCustomBluetoothCallback {
        protected SecureBluetoothCallback() {
            super();
        }

        @Override // no.nordicsemi.android.dfu.BaseDfuImpl.BaseBluetoothGattCallback, android.bluetooth.BluetoothGattCallback
        public void onCharacteristicChanged(BluetoothGatt gatt, BluetoothGattCharacteristic characteristic, byte[] value) {
            if (value.length < 3) {
                SecureDfuImpl.this.loge("Empty response: " + parse(value));
                SecureDfuImpl.this.mError = DfuBaseService.ERROR_INVALID_RESPONSE;
                SecureDfuImpl.this.notifyLock();
                return;
            }
            int responseType = value[0] & 255;
            if (responseType == 96) {
                int requestType = value[1] & 255;
                switch (requestType) {
                    case 3:
                        int offset = characteristic.getIntValue(20, 3).intValue();
                        int remoteCrc = characteristic.getIntValue(20, 7).intValue();
                        int localCrc = (int) (((ArchiveInputStream) SecureDfuImpl.this.mFirmwareStream).getCrc32() & 4294967295L);
                        if (localCrc == remoteCrc) {
                            SecureDfuImpl.this.mProgressInfo.setBytesReceived(offset);
                        } else if (SecureDfuImpl.this.mFirmwareUploadInProgress) {
                            SecureDfuImpl.this.mFirmwareUploadInProgress = false;
                            SecureDfuImpl.this.notifyLock();
                            return;
                        }
                        handlePacketReceiptNotification(gatt, characteristic, value);
                        break;
                    default:
                        if (!SecureDfuImpl.this.mRemoteErrorOccurred) {
                            int status = value[2] & 255;
                            if (status != 1) {
                                SecureDfuImpl.this.mRemoteErrorOccurred = true;
                            }
                            handleNotification(gatt, characteristic, value);
                            break;
                        }
                        break;
                }
            } else {
                SecureDfuImpl.this.loge("Invalid response: " + parse(value));
                SecureDfuImpl.this.mError = DfuBaseService.ERROR_INVALID_RESPONSE;
            }
            SecureDfuImpl.this.notifyLock();
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public SecureDfuImpl(Intent intent, DfuBaseService service) {
        super(intent, service);
        this.mBluetoothCallback = new SecureBluetoothCallback();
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

    @Override // no.nordicsemi.android.dfu.BaseDfuImpl, no.nordicsemi.android.dfu.DfuService
    public boolean initialize(Intent intent, BluetoothGatt gatt, int fileType, InputStream firmwareStream, InputStream initPacketStream) throws DfuException, DeviceDisconnectedException, UploadAbortedException {
        if (initPacketStream == null) {
            this.mService.sendLogBroadcast(20, "The Init packet is required by this version DFU Bootloader");
            this.mService.terminateConnection(gatt, DfuBaseService.ERROR_INIT_PACKET_REQUIRED);
            return false;
        }
        return super.initialize(intent, gatt, fileType, firmwareStream, initPacketStream);
    }

    @Override // no.nordicsemi.android.dfu.DfuCallback
    public BaseDfuImpl.BaseBluetoothGattCallback getGattCallback() {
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

    /* JADX WARN: Can't wrap try/catch for region: R(9:5|6|(6:11|(1:13)|14|15|16|17)|25|(0)|14|15|16|17) */
    /* JADX WARN: Code restructure failed: missing block: B:20:0x006d, code lost:
    
        r5 = move-exception;
     */
    /* JADX WARN: Code restructure failed: missing block: B:22:0x0074, code lost:
    
        if (r11.mProgressInfo.isLastPart() == false) goto L20;
     */
    /* JADX WARN: Code restructure failed: missing block: B:23:0x0076, code lost:
    
        r11.mRemoteErrorOccurred = false;
        logw("Sending SD+BL failed. Trying to send App only");
        r11.mService.sendLogBroadcast(15, "Invalid system components. Trying to send application");
        r11.mFileType = 4;
        r6 = (no.nordicsemi.android.dfu.internal.ArchiveInputStream) r11.mFirmwareStream;
        r6.setContentType(r11.mFileType);
        r7 = r6.getApplicationInit();
        r11.mInitPacketStream = new java.io.ByteArrayInputStream(r7);
        r11.mInitPacketSizeInBytes = r7.length;
        r11.mImageSizeInBytes = r6.applicationImageSize();
        r11.mProgressInfo.init(r11.mImageSizeInBytes, 2, 2);
        sendInitPacket(r1, false);
     */
    /* JADX WARN: Code restructure failed: missing block: B:24:0x00ce, code lost:
    
        throw r5;
     */
    /* JADX WARN: Removed duplicated region for block: B:13:0x0064 A[Catch: RemoteDfuException -> 0x00cf, UnknownResponseException -> 0x0174, UploadAbortedException -> 0x0190, TRY_LEAVE, TryCatch #2 {RemoteDfuException -> 0x00cf, blocks: (B:6:0x0044, B:8:0x0058, B:13:0x0064, B:21:0x006e, B:23:0x0076, B:24:0x00ce, B:16:0x00b2), top: B:5:0x0044 }] */
    @Override // no.nordicsemi.android.dfu.DfuService
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    public void performDfu(android.content.Intent r12) throws no.nordicsemi.android.dfu.internal.exception.DfuException, no.nordicsemi.android.dfu.internal.exception.DeviceDisconnectedException, no.nordicsemi.android.dfu.internal.exception.UploadAbortedException {
        /*
            Method dump skipped, instructions count: 402
            To view this dump add '--comments-level debug' option
        */
        throw new UnsupportedOperationException("Method not decompiled: no.nordicsemi.android.dfu.SecureDfuImpl.performDfu(android.content.Intent):void");
    }

    /* JADX WARN: Removed duplicated region for block: B:22:0x0131  */
    /* JADX WARN: Removed duplicated region for block: B:56:0x029e  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    private void sendInitPacket(android.bluetooth.BluetoothGatt r23, boolean r24) throws no.nordicsemi.android.dfu.internal.exception.RemoteDfuException, no.nordicsemi.android.dfu.internal.exception.DeviceDisconnectedException, no.nordicsemi.android.dfu.internal.exception.DfuException, no.nordicsemi.android.dfu.internal.exception.UploadAbortedException, no.nordicsemi.android.dfu.internal.exception.UnknownResponseException {
        /*
            Method dump skipped, instructions count: 690
            To view this dump add '--comments-level debug' option
        */
        throw new UnsupportedOperationException("Method not decompiled: no.nordicsemi.android.dfu.SecureDfuImpl.sendInitPacket(android.bluetooth.BluetoothGatt, boolean):void");
    }

    /* JADX WARN: Code restructure failed: missing block: B:29:0x038e, code lost:
    
        if (r27.mPacketsBeforeNotification > 1) goto L88;
     */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    private void sendFirmware(android.bluetooth.BluetoothGatt r28) throws no.nordicsemi.android.dfu.internal.exception.RemoteDfuException, no.nordicsemi.android.dfu.internal.exception.DeviceDisconnectedException, no.nordicsemi.android.dfu.internal.exception.DfuException, no.nordicsemi.android.dfu.internal.exception.UploadAbortedException, no.nordicsemi.android.dfu.internal.exception.UnknownResponseException {
        /*
            Method dump skipped, instructions count: 1320
            To view this dump add '--comments-level debug' option
        */
        throw new UnsupportedOperationException("Method not decompiled: no.nordicsemi.android.dfu.SecureDfuImpl.sendFirmware(android.bluetooth.BluetoothGatt):void");
    }

    private int getStatusCode(byte[] response, int request) throws UnknownResponseException {
        if (response == null || response.length < 3 || response[0] != 96 || response[1] != request || (response[2] != 1 && response[2] != 2 && response[2] != 3 && response[2] != 4 && response[2] != 5 && response[2] != 7 && response[2] != 8 && response[2] != 10 && response[2] != 11)) {
            throw new UnknownResponseException("Invalid response received", response, 96, request);
        }
        return response[2];
    }

    private void setNumberOfPackets(byte[] data, int value) {
        data[1] = (byte) (value & 255);
        data[2] = (byte) ((value >> 8) & 255);
    }

    private void setObjectSize(byte[] data, int value) {
        data[2] = (byte) (value & 255);
        data[3] = (byte) ((value >> 8) & 255);
        data[4] = (byte) ((value >> 16) & 255);
        data[5] = (byte) ((value >> 24) & 255);
    }

    private void setPacketReceiptNotifications(int number) throws DfuException, DeviceDisconnectedException, UploadAbortedException, UnknownResponseException, RemoteDfuException {
        if (!this.mConnected) {
            throw new DeviceDisconnectedException("Unable to read Checksum: device disconnected");
        }
        logi("Sending the number of packets before notifications (Op Code = 2, Value = " + number + ")");
        setNumberOfPackets(OP_CODE_PACKET_RECEIPT_NOTIF_REQ, number);
        writeOpCode(this.mControlPointCharacteristic, OP_CODE_PACKET_RECEIPT_NOTIF_REQ);
        byte[] response = readNotificationResponse();
        int status = getStatusCode(response, 2);
        if (status == 11) {
            throw new RemoteDfuExtendedErrorException("Sending the number of packets failed", response[3]);
        }
        if (status != 1) {
            throw new RemoteDfuException("Sending the number of packets failed", status);
        }
    }

    private void writeOpCode(BluetoothGattCharacteristic characteristic, byte[] value) throws DeviceDisconnectedException, DfuException, UploadAbortedException {
        writeOpCode(characteristic, value, false);
    }

    private void writeCreateRequest(int type, int size) throws DeviceDisconnectedException, DfuException, UploadAbortedException, RemoteDfuException, UnknownResponseException {
        if (!this.mConnected) {
            throw new DeviceDisconnectedException("Unable to create object: device disconnected");
        }
        byte[] data = type == 1 ? OP_CODE_CREATE_COMMAND : OP_CODE_CREATE_DATA;
        setObjectSize(data, size);
        writeOpCode(this.mControlPointCharacteristic, data);
        byte[] response = readNotificationResponse();
        int status = getStatusCode(response, 1);
        if (status == 11) {
            throw new RemoteDfuExtendedErrorException("Creating Command object failed", response[3]);
        }
        if (status != 1) {
            throw new RemoteDfuException("Creating Command object failed", status);
        }
    }

    private ObjectInfo selectObject(int type) throws DeviceDisconnectedException, DfuException, UploadAbortedException, RemoteDfuException, UnknownResponseException {
        if (!this.mConnected) {
            throw new DeviceDisconnectedException("Unable to read object info: device disconnected");
        }
        OP_CODE_SELECT_OBJECT[1] = (byte) type;
        writeOpCode(this.mControlPointCharacteristic, OP_CODE_SELECT_OBJECT);
        byte[] response = readNotificationResponse();
        int status = getStatusCode(response, 6);
        if (status == 11) {
            throw new RemoteDfuExtendedErrorException("Selecting object failed", response[3]);
        }
        if (status != 1) {
            throw new RemoteDfuException("Selecting object failed", status);
        }
        ObjectInfo info = new ObjectInfo();
        info.maxSize = unsignedBytesToInt(response, 3);
        info.offset = unsignedBytesToInt(response, 7);
        info.CRC32 = unsignedBytesToInt(response, 11);
        return info;
    }

    private ObjectChecksum readChecksum() throws DeviceDisconnectedException, DfuException, UploadAbortedException, RemoteDfuException, UnknownResponseException {
        if (!this.mConnected) {
            throw new DeviceDisconnectedException("Unable to read Checksum: device disconnected");
        }
        writeOpCode(this.mControlPointCharacteristic, OP_CODE_CALCULATE_CHECKSUM);
        byte[] response = readNotificationResponse();
        int status = getStatusCode(response, 3);
        if (status == 11) {
            throw new RemoteDfuExtendedErrorException("Receiving Checksum failed", response[3]);
        }
        if (status != 1) {
            throw new RemoteDfuException("Receiving Checksum failed", status);
        }
        ObjectChecksum checksum = new ObjectChecksum();
        checksum.offset = unsignedBytesToInt(response, 3);
        checksum.CRC32 = unsignedBytesToInt(response, 7);
        return checksum;
    }

    private int unsignedBytesToInt(byte[] array, int offset) {
        return (array[offset] & 255) + ((array[offset + 1] & 255) << 8) + ((array[offset + 2] & 255) << 16) + ((array[offset + 3] & 255) << 24);
    }

    private void writeExecute() throws DfuException, DeviceDisconnectedException, UploadAbortedException, UnknownResponseException, RemoteDfuException {
        if (!this.mConnected) {
            throw new DeviceDisconnectedException("Unable to read Checksum: device disconnected");
        }
        writeOpCode(this.mControlPointCharacteristic, OP_CODE_EXECUTE);
        byte[] response = readNotificationResponse();
        int status = getStatusCode(response, 4);
        if (status == 11) {
            throw new RemoteDfuExtendedErrorException("Executing object failed", response[3]);
        }
        if (status != 1) {
            throw new RemoteDfuException("Executing object failed", status);
        }
    }

    private void writeExecute(boolean allowRetry) throws DfuException, DeviceDisconnectedException, UploadAbortedException, UnknownResponseException, RemoteDfuException {
        try {
            writeExecute();
        } catch (RemoteDfuException e) {
            if (allowRetry && e.getErrorNumber() == 5) {
                logw(e.getMessage() + ": " + SecureDfuError.parse(517));
                if (this.mFileType == 1) {
                    logw("Are you sure your new SoftDevice is API compatible with the updated one? If not, update the bootloader as well");
                }
                this.mService.sendLogBroadcast(15, String.format(Locale.US, "Remote DFU error: %s. SD busy? Retrying...", SecureDfuError.parse(517)));
                logi("SD busy? Retrying...");
                logi("Executing data object (Op Code = 4)");
                writeExecute();
                return;
            }
            throw e;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: classes19.dex */
    public static class ObjectInfo extends ObjectChecksum {
        int maxSize;

        private ObjectInfo() {
            super();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: classes19.dex */
    public static class ObjectChecksum {
        int CRC32;
        int offset;

        private ObjectChecksum() {
        }
    }
}
