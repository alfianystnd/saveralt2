package no.nordicsemi.android.dfu;

import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothGatt;
import android.bluetooth.BluetoothGattCharacteristic;
import android.bluetooth.BluetoothGattDescriptor;
import android.bluetooth.BluetoothGattService;
import android.content.Intent;
import android.os.Build;
import android.util.Log;
import ch.qos.logback.core.CoreConstants;
import id.icapps.savera.devices.qhybrid.PackageConfigHelper;
import java.io.InputStream;
import java.lang.reflect.Method;
import java.util.UUID;
import no.nordicsemi.android.dfu.DfuCallback;
import no.nordicsemi.android.dfu.internal.ArchiveInputStream;
import no.nordicsemi.android.dfu.internal.exception.DeviceDisconnectedException;
import no.nordicsemi.android.dfu.internal.exception.DfuException;
import no.nordicsemi.android.dfu.internal.exception.UploadAbortedException;
import no.nordicsemi.android.dfu.internal.scanner.BootloaderScannerFactory;

/* JADX INFO: Access modifiers changed from: package-private */
/* loaded from: classes19.dex */
public abstract class BaseDfuImpl implements DfuService {
    static final int INDICATIONS = 2;
    private static final int MAX_PACKET_SIZE_DEFAULT = 20;
    static final int NOTIFICATIONS = 1;
    private static final String TAG = "DfuImpl";
    boolean mAborted;
    private int mCurrentMtu;
    int mError;
    int mFileType;
    InputStream mFirmwareStream;
    BluetoothGatt mGatt;
    int mImageSizeInBytes;
    int mInitPacketSizeInBytes;
    InputStream mInitPacketStream;
    boolean mPaused;
    DfuProgressInfo mProgressInfo;
    boolean mRequestCompleted;
    boolean mResetRequestSent;
    DfuBaseService mService;
    static final UUID GENERIC_ATTRIBUTE_SERVICE_UUID = new UUID(26392574038016L, -9223371485494954757L);
    static final UUID SERVICE_CHANGED_UUID = new UUID(46200963207168L, -9223371485494954757L);
    static final UUID CLIENT_CHARACTERISTIC_CONFIG = new UUID(45088566677504L, -9223371485494954757L);
    private static final char[] HEX_ARRAY = "0123456789ABCDEF".toCharArray();
    final Object mLock = new Object();
    byte[] mReceivedData = null;
    byte[] mBuffer = new byte[20];
    boolean mConnected = true;

    /* loaded from: classes19.dex */
    protected class BaseBluetoothGattCallback extends DfuCallback.DfuGattCallback {
        /* JADX INFO: Access modifiers changed from: protected */
        public BaseBluetoothGattCallback() {
        }

        @Override // no.nordicsemi.android.dfu.DfuCallback.DfuGattCallback
        public void onDisconnected() {
            BaseDfuImpl.this.mConnected = false;
            BaseDfuImpl.this.notifyLock();
        }

        @Override // android.bluetooth.BluetoothGattCallback
        public void onCharacteristicChanged(BluetoothGatt gatt, BluetoothGattCharacteristic characteristic, byte[] value) {
        }

        @Override // android.bluetooth.BluetoothGattCallback
        public void onCharacteristicRead(BluetoothGatt gatt, BluetoothGattCharacteristic characteristic, byte[] value, int status) {
            if (status == 0) {
                BaseDfuImpl.this.mService.sendLogBroadcast(5, "Read Response received from " + characteristic.getUuid() + ", value (0x): " + parse(value));
                BaseDfuImpl.this.mReceivedData = value;
                BaseDfuImpl.this.mRequestCompleted = true;
            } else {
                BaseDfuImpl.this.loge("Characteristic read error: " + status);
                BaseDfuImpl.this.mError = status | 16384;
            }
            BaseDfuImpl.this.notifyLock();
        }

        @Override // android.bluetooth.BluetoothGattCallback
        public void onDescriptorRead(BluetoothGatt gatt, BluetoothGattDescriptor descriptor, int status, byte[] value) {
            if (status == 0) {
                UUID uuid = descriptor.getUuid();
                UUID parentUuid = descriptor.getCharacteristic().getUuid();
                BaseDfuImpl.this.mReceivedData = value;
                if (BaseDfuImpl.CLIENT_CHARACTERISTIC_CONFIG.equals(uuid)) {
                    BaseDfuImpl.this.mService.sendLogBroadcast(5, "Read Response received from descr." + parentUuid + ", value (0x): " + parse(value));
                    if (BaseDfuImpl.SERVICE_CHANGED_UUID.equals(parentUuid)) {
                        BaseDfuImpl.this.mRequestCompleted = true;
                    } else {
                        BaseDfuImpl.this.loge("Unknown descriptor read");
                    }
                }
            } else {
                BaseDfuImpl.this.loge("Descriptor read error: " + status);
                BaseDfuImpl.this.mError = status | 16384;
            }
            BaseDfuImpl.this.notifyLock();
        }

        @Override // android.bluetooth.BluetoothGattCallback
        public void onDescriptorWrite(BluetoothGatt gatt, BluetoothGattDescriptor descriptor, int status) {
            if (status == 0) {
                UUID uuid = descriptor.getUuid();
                UUID parentUuid = descriptor.getCharacteristic().getUuid();
                if (BaseDfuImpl.CLIENT_CHARACTERISTIC_CONFIG.equals(uuid)) {
                    BaseDfuImpl.this.mService.sendLogBroadcast(5, "Data written to descr." + parentUuid);
                    if (BaseDfuImpl.SERVICE_CHANGED_UUID.equals(parentUuid)) {
                        BaseDfuImpl.this.mService.sendLogBroadcast(1, "Indications enabled for " + parentUuid);
                    } else {
                        BaseDfuImpl.this.mService.sendLogBroadcast(1, "Notifications enabled for " + parentUuid);
                    }
                }
                BaseDfuImpl.this.mRequestCompleted = true;
            } else {
                BaseDfuImpl.this.loge("Descriptor write error: " + status);
                BaseDfuImpl.this.mError = status | 16384;
            }
            BaseDfuImpl.this.notifyLock();
        }

        @Override // android.bluetooth.BluetoothGattCallback
        public void onMtuChanged(BluetoothGatt gatt, int mtu, int status) {
            if (status == 0) {
                BaseDfuImpl.this.mService.sendLogBroadcast(5, "MTU changed to: " + mtu);
                if (mtu - 3 > BaseDfuImpl.this.mBuffer.length) {
                    BaseDfuImpl.this.mBuffer = new byte[mtu - 3];
                }
                BaseDfuImpl.this.logi("MTU changed to: " + mtu);
            } else {
                BaseDfuImpl.this.logw("Changing MTU failed: " + status + " (mtu: " + mtu + ")");
                if (status == 4 && BaseDfuImpl.this.mCurrentMtu > 23 && BaseDfuImpl.this.mCurrentMtu - 3 > BaseDfuImpl.this.mBuffer.length) {
                    BaseDfuImpl.this.mBuffer = new byte[BaseDfuImpl.this.mCurrentMtu - 3];
                    BaseDfuImpl.this.logi("MTU restored to: " + BaseDfuImpl.this.mCurrentMtu);
                }
            }
            BaseDfuImpl.this.mRequestCompleted = true;
            BaseDfuImpl.this.notifyLock();
        }

        @Override // android.bluetooth.BluetoothGattCallback
        public void onPhyUpdate(BluetoothGatt gatt, int txPhy, int rxPhy, int status) {
            if (status != 0) {
                BaseDfuImpl.this.logw("Updating PHY failed: " + status + " (txPhy: " + txPhy + ", rxPhy: " + rxPhy + ")");
            } else {
                BaseDfuImpl.this.mService.sendLogBroadcast(5, "PHY updated (TX: " + phyToString(txPhy) + ", RX: " + phyToString(rxPhy) + ")");
                BaseDfuImpl.this.logi("PHY updated (TX: " + phyToString(txPhy) + ", RX: " + phyToString(rxPhy) + ")");
            }
        }

        @Override // android.bluetooth.BluetoothGattCallback
        public void onCharacteristicChanged(BluetoothGatt gatt, BluetoothGattCharacteristic characteristic) {
            onCharacteristicChanged(gatt, characteristic, characteristic.getValue());
        }

        @Override // android.bluetooth.BluetoothGattCallback
        public void onCharacteristicRead(BluetoothGatt gatt, BluetoothGattCharacteristic characteristic, int status) {
            onCharacteristicRead(gatt, characteristic, characteristic.getValue(), status);
        }

        @Override // android.bluetooth.BluetoothGattCallback
        public void onDescriptorRead(BluetoothGatt gatt, BluetoothGattDescriptor descriptor, int status) {
            onDescriptorRead(gatt, descriptor, status, descriptor.getValue());
        }

        /* JADX INFO: Access modifiers changed from: protected */
        public int getInt(byte[] value, int offset) {
            return (value[offset] & 255) | ((value[offset + 1] & 255) << 8) | ((value[offset + 2] & 255) << 16) | ((value[offset + 3] & 255) << 24);
        }

        /* JADX INFO: Access modifiers changed from: protected */
        public String parse(byte[] data) {
            int length;
            if (data == null || (length = data.length) == 0) {
                return "";
            }
            char[] out = new char[(length * 3) - 1];
            for (int j = 0; j < length; j++) {
                int v = data[j] & 255;
                out[j * 3] = BaseDfuImpl.HEX_ARRAY[v >>> 4];
                out[(j * 3) + 1] = BaseDfuImpl.HEX_ARRAY[v & 15];
                if (j != length - 1) {
                    out[(j * 3) + 2] = CoreConstants.DASH_CHAR;
                }
            }
            return new String(out);
        }

        private String phyToString(int phy) {
            switch (phy) {
                case 1:
                    return "LE 1M";
                case 2:
                    return "LE 2M";
                case 3:
                    return "LE Coded";
                default:
                    return "UNKNOWN (" + phy + ")";
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public BaseDfuImpl(Intent intent, DfuBaseService service) {
        this.mService = service;
        this.mProgressInfo = service.mProgressInfo;
    }

    @Override // no.nordicsemi.android.dfu.DfuService
    public void release() {
        this.mService = null;
    }

    @Override // no.nordicsemi.android.dfu.DfuController
    public void pause() {
        this.mPaused = true;
    }

    @Override // no.nordicsemi.android.dfu.DfuController
    public void resume() {
        this.mPaused = false;
        notifyLock();
    }

    @Override // no.nordicsemi.android.dfu.DfuController
    public void abort() {
        this.mPaused = false;
        this.mAborted = true;
        notifyLock();
    }

    @Override // no.nordicsemi.android.dfu.DfuCallback
    public void onBondStateChanged(int state) {
        this.mRequestCompleted = true;
        notifyLock();
    }

    @Override // no.nordicsemi.android.dfu.DfuService
    public boolean initialize(Intent intent, BluetoothGatt gatt, int fileType, InputStream firmwareStream, InputStream initPacketStream) throws DfuException, DeviceDisconnectedException, UploadAbortedException {
        int size;
        BluetoothGattService genericAttributeService;
        BluetoothGattCharacteristic serviceChangedCharacteristic;
        this.mGatt = gatt;
        this.mFileType = fileType;
        this.mFirmwareStream = firmwareStream;
        this.mInitPacketStream = initPacketStream;
        int currentPart = intent.getIntExtra(DfuBaseService.EXTRA_PART_CURRENT, 1);
        int totalParts = intent.getIntExtra(DfuBaseService.EXTRA_PARTS_TOTAL, 1);
        this.mCurrentMtu = intent.getIntExtra(DfuBaseService.EXTRA_CURRENT_MTU, 23);
        if (fileType > 4) {
            logw("DFU target does not support (SD/BL)+App update, splitting into 2 parts");
            this.mService.sendLogBroadcast(15, "Sending system components");
            this.mFileType &= -5;
            totalParts = 2;
            ArchiveInputStream zhis = (ArchiveInputStream) this.mFirmwareStream;
            zhis.setContentType(this.mFileType);
        }
        if (currentPart == 2) {
            this.mService.sendLogBroadcast(15, "Sending application");
        }
        int size2 = 0;
        if (initPacketStream != null) {
            try {
                if (initPacketStream.markSupported()) {
                    initPacketStream.reset();
                }
                size2 = initPacketStream.available();
            } catch (Exception e) {
            }
        }
        this.mInitPacketSizeInBytes = size2;
        try {
            if (firmwareStream.markSupported()) {
                if (firmwareStream instanceof ArchiveInputStream) {
                    ((ArchiveInputStream) firmwareStream).fullReset();
                } else {
                    firmwareStream.reset();
                }
            }
            size = firmwareStream.available();
        } catch (Exception e2) {
            size = 0;
        }
        this.mImageSizeInBytes = size;
        this.mProgressInfo.init(size, currentPart, totalParts);
        if (gatt.getDevice().getBondState() == 12 && (genericAttributeService = gatt.getService(GENERIC_ATTRIBUTE_SERVICE_UUID)) != null && (serviceChangedCharacteristic = genericAttributeService.getCharacteristic(SERVICE_CHANGED_UUID)) != null) {
            boolean serviceChangedIndicationsEnabled = isServiceChangedCCCDEnabled();
            if (!serviceChangedIndicationsEnabled) {
                enableCCCD(serviceChangedCharacteristic, 2);
            }
            logi("Service Changed indications enabled");
            this.mService.sendLogBroadcast(10, "Service Changed indications enabled");
        }
        return true;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public void notifyLock() {
        synchronized (this.mLock) {
            this.mLock.notifyAll();
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public void waitIfPaused() {
        try {
            synchronized (this.mLock) {
                while (this.mPaused) {
                    this.mLock.wait();
                }
            }
        } catch (InterruptedException e) {
            loge("Sleeping interrupted", e);
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public void enableCCCD(BluetoothGattCharacteristic characteristic, int type) throws DeviceDisconnectedException, DfuException, UploadAbortedException {
        BluetoothGatt gatt = this.mGatt;
        String debugString = type == 1 ? PackageConfigHelper.DB_TABLE : "indications";
        if (!this.mConnected) {
            throw new DeviceDisconnectedException("Unable to set " + debugString + " state: device disconnected");
        }
        if (this.mAborted) {
            throw new UploadAbortedException();
        }
        this.mRequestCompleted = false;
        this.mReceivedData = null;
        this.mError = 0;
        BluetoothGattDescriptor descriptor = characteristic.getDescriptor(CLIENT_CHARACTERISTIC_CONFIG);
        logi("Enabling " + debugString + "...");
        this.mService.sendLogBroadcast(1, "Enabling " + debugString + " for " + characteristic.getUuid());
        this.mService.sendLogBroadcast(0, "gatt.setCharacteristicNotification(" + characteristic.getUuid() + ", true)");
        gatt.setCharacteristicNotification(characteristic, true);
        this.mService.sendLogBroadcast(0, "gatt.writeDescriptor(" + descriptor.getUuid() + (type == 1 ? ", value=0x01-00)" : ", value=0x02-00)"));
        if (Build.VERSION.SDK_INT >= 33) {
            gatt.writeDescriptor(descriptor, type == 1 ? BluetoothGattDescriptor.ENABLE_NOTIFICATION_VALUE : BluetoothGattDescriptor.ENABLE_INDICATION_VALUE);
        } else {
            descriptor.setValue(type == 1 ? BluetoothGattDescriptor.ENABLE_NOTIFICATION_VALUE : BluetoothGattDescriptor.ENABLE_INDICATION_VALUE);
            gatt.writeDescriptor(descriptor);
        }
        try {
            synchronized (this.mLock) {
                while (true) {
                    if ((this.mRequestCompleted || !this.mConnected || this.mError != 0) && !this.mPaused) {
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
            throw new DeviceDisconnectedException("Unable to set " + debugString + " state: device disconnected");
        }
        if (this.mError != 0) {
            throw new DfuException("Unable to set " + debugString + " state", this.mError);
        }
    }

    private boolean isServiceChangedCCCDEnabled() throws DeviceDisconnectedException, DfuException, UploadAbortedException {
        BluetoothGattCharacteristic serviceChangedCharacteristic;
        BluetoothGattDescriptor descriptor;
        if (!this.mConnected) {
            throw new DeviceDisconnectedException("Unable to read Service Changed CCCD: device disconnected");
        }
        if (this.mAborted) {
            throw new UploadAbortedException();
        }
        BluetoothGatt gatt = this.mGatt;
        BluetoothGattService genericAttributeService = gatt.getService(GENERIC_ATTRIBUTE_SERVICE_UUID);
        if (genericAttributeService == null || (serviceChangedCharacteristic = genericAttributeService.getCharacteristic(SERVICE_CHANGED_UUID)) == null || (descriptor = serviceChangedCharacteristic.getDescriptor(CLIENT_CHARACTERISTIC_CONFIG)) == null) {
            return false;
        }
        this.mRequestCompleted = false;
        this.mReceivedData = null;
        this.mError = 0;
        logi("Reading Service Changed CCCD value...");
        this.mService.sendLogBroadcast(1, "Reading Service Changed CCCD value...");
        this.mService.sendLogBroadcast(0, "gatt.readDescriptor(" + descriptor.getUuid() + ")");
        gatt.readDescriptor(descriptor);
        try {
            synchronized (this.mLock) {
                while (true) {
                    if ((this.mRequestCompleted || !this.mConnected || this.mError != 0) && !this.mPaused) {
                        break;
                    }
                    this.mLock.wait();
                }
            }
        } catch (InterruptedException e) {
            loge("Sleeping interrupted", e);
        }
        if (!this.mConnected) {
            throw new DeviceDisconnectedException("Unable to read Service Changed CCCD: device disconnected");
        }
        if (this.mError != 0) {
            throw new DfuException("Unable to read Service Changed CCCD", this.mError);
        }
        byte[] value = this.mReceivedData;
        return value != null && value.length == 2 && value[0] == BluetoothGattDescriptor.ENABLE_INDICATION_VALUE[0] && value[1] == BluetoothGattDescriptor.ENABLE_INDICATION_VALUE[1];
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public void writeOpCode(BluetoothGattCharacteristic characteristic, byte[] value, boolean reset) throws DeviceDisconnectedException, DfuException, UploadAbortedException {
        if (this.mAborted) {
            throw new UploadAbortedException();
        }
        this.mReceivedData = null;
        this.mError = 0;
        this.mRequestCompleted = false;
        this.mResetRequestSent = reset;
        this.mService.sendLogBroadcast(1, "Writing to characteristic " + characteristic.getUuid() + ", value (0x): " + parse(value));
        if (Build.VERSION.SDK_INT >= 33) {
            this.mService.sendLogBroadcast(0, "gatt.writeCharacteristic(" + characteristic.getUuid() + ", value=0x" + parse(value) + ", WRITE_TYPE_DEFAULT)");
            this.mGatt.writeCharacteristic(characteristic, value, 2);
        } else {
            characteristic.setWriteType(2);
            characteristic.setValue(value);
            this.mService.sendLogBroadcast(0, "gatt.writeCharacteristic(" + characteristic.getUuid() + ")");
            this.mGatt.writeCharacteristic(characteristic);
        }
        try {
            synchronized (this.mLock) {
                while (true) {
                    if ((this.mRequestCompleted || !this.mConnected || this.mError != 0) && !this.mPaused) {
                        break;
                    } else {
                        this.mLock.wait();
                    }
                }
            }
        } catch (InterruptedException e) {
            loge("Sleeping interrupted", e);
        }
        if (!this.mResetRequestSent && !this.mConnected) {
            throw new DeviceDisconnectedException("Unable to write Op Code " + ((int) value[0]) + ": device disconnected");
        }
        if (!this.mResetRequestSent && this.mError != 0) {
            throw new DfuException("Unable to write Op Code " + ((int) value[0]), this.mError);
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public boolean createBond() {
        BluetoothDevice device = this.mGatt.getDevice();
        this.mRequestCompleted = false;
        this.mService.sendLogBroadcast(1, "Starting pairing...");
        this.mService.sendLogBroadcast(0, "gatt.getDevice().createBond()");
        boolean result = device.createBond();
        try {
            synchronized (this.mLock) {
                while (result) {
                    if (this.mRequestCompleted || this.mAborted) {
                        break;
                    }
                    this.mLock.wait();
                }
            }
        } catch (InterruptedException e) {
            loge("Sleeping interrupted", e);
        }
        return result;
    }

    private boolean createBondApi18(BluetoothDevice device) {
        try {
            Method createBond = device.getClass().getMethod("createBond", new Class[0]);
            this.mService.sendLogBroadcast(0, "gatt.getDevice().createBond() (hidden)");
            return ((Boolean) createBond.invoke(device, new Object[0])).booleanValue();
        } catch (Exception e) {
            Log.w(TAG, "An exception occurred while creating bond", e);
            return false;
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public boolean removeBond() {
        BluetoothDevice device = this.mGatt.getDevice();
        if (device.getBondState() == 10) {
            return true;
        }
        this.mService.sendLogBroadcast(1, "Removing bond information...");
        boolean result = false;
        try {
            Method removeBond = device.getClass().getMethod("removeBond", new Class[0]);
            this.mRequestCompleted = false;
            this.mService.sendLogBroadcast(0, "gatt.getDevice().removeBond() (hidden)");
            result = ((Boolean) removeBond.invoke(device, new Object[0])).booleanValue();
            try {
                synchronized (this.mLock) {
                    while (!this.mRequestCompleted && !this.mAborted) {
                        this.mLock.wait();
                    }
                }
            } catch (InterruptedException e) {
                loge("Sleeping interrupted", e);
            }
        } catch (Exception e2) {
            Log.w(TAG, "An exception occurred while removing bond information", e2);
        }
        return result;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public boolean isBonded() {
        BluetoothDevice device = this.mGatt.getDevice();
        return device.getBondState() == 12;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public void requestMtu(int mtu) throws DeviceDisconnectedException, UploadAbortedException {
        if (Build.HARDWARE.equals("ums512_25c10")) {
            if (mtu == 516) {
                logw("MTU request forced");
            } else {
                logw("MTU request disabled for this device. See https://github.com/NordicSemiconductor/Android-DFU-Library/issues/339");
                return;
            }
        }
        if (this.mAborted) {
            throw new UploadAbortedException();
        }
        this.mRequestCompleted = false;
        this.mService.sendLogBroadcast(1, "Requesting new MTU...");
        this.mService.sendLogBroadcast(0, "gatt.requestMtu(" + mtu + ")");
        if (!this.mGatt.requestMtu(mtu)) {
            return;
        }
        try {
            synchronized (this.mLock) {
                while (true) {
                    if ((this.mRequestCompleted || !this.mConnected || this.mError != 0) && !this.mPaused) {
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
            throw new DeviceDisconnectedException("Unable to read Service Changed CCCD: device disconnected");
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public byte[] readNotificationResponse() throws DeviceDisconnectedException, DfuException, UploadAbortedException {
        try {
            synchronized (this.mLock) {
                while (true) {
                    if ((this.mReceivedData != null || !this.mConnected || this.mError != 0 || this.mAborted) && !this.mPaused) {
                        break;
                    }
                    this.mLock.wait();
                }
            }
        } catch (InterruptedException e) {
            loge("Sleeping interrupted", e);
        }
        if (this.mAborted) {
            throw new UploadAbortedException();
        }
        if (!this.mConnected) {
            throw new DeviceDisconnectedException("Unable to write Op Code: device disconnected");
        }
        if (this.mError != 0) {
            throw new DfuException("Unable to write Op Code", this.mError);
        }
        return this.mReceivedData;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public void restartService(Intent intent, boolean scanForBootloader) {
        String newAddress = null;
        if (scanForBootloader) {
            long delay = intent.getLongExtra(DfuBaseService.EXTRA_SCAN_DELAY, 0L);
            long timeout = intent.getLongExtra(DfuBaseService.EXTRA_SCAN_TIMEOUT, DfuServiceInitiator.DEFAULT_SCAN_TIMEOUT);
            this.mService.sendLogBroadcast(1, "Scanning for the DFU Bootloader... (timeout " + timeout + " ms)");
            if (delay > 0) {
                this.mService.waitFor(delay);
            }
            newAddress = BootloaderScannerFactory.getScanner(this.mGatt.getDevice().getAddress()).searchUsing(this.mService.getDeviceSelector(), timeout);
            logi("Scanning for new address finished with: " + newAddress);
            if (newAddress != null) {
                this.mService.sendLogBroadcast(5, "DFU Bootloader found with address " + newAddress);
            } else {
                this.mService.sendLogBroadcast(5, "DFU Bootloader not found. Trying the same address...");
            }
        }
        if (newAddress != null) {
            intent.putExtra(DfuBaseService.EXTRA_DEVICE_ADDRESS, newAddress);
        }
        intent.putExtra("no.nordicsemi.android.dfu.extra.EXTRA_DFU_ATTEMPT", 0);
        boolean foregroundService = intent.getBooleanExtra(DfuBaseService.EXTRA_FOREGROUND_SERVICE, true);
        if (foregroundService && Build.VERSION.SDK_INT >= 26) {
            this.mService.startForegroundService(intent);
        } else {
            this.mService.startService(intent);
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public String parse(byte[] data) {
        int length;
        if (data == null || (length = data.length) == 0) {
            return "";
        }
        char[] out = new char[(length * 3) - 1];
        for (int j = 0; j < length; j++) {
            int v = data[j] & 255;
            out[j * 3] = HEX_ARRAY[v >>> 4];
            out[(j * 3) + 1] = HEX_ARRAY[v & 15];
            if (j != length - 1) {
                out[(j * 3) + 2] = CoreConstants.DASH_CHAR;
            }
        }
        return new String(out);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public void loge(String message) {
        Log.e(TAG, message);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public void loge(String message, Throwable e) {
        Log.e(TAG, message, e);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public void logw(String message) {
        if (DfuBaseService.DEBUG) {
            Log.w(TAG, message);
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public void logi(String message) {
        if (DfuBaseService.DEBUG) {
            Log.i(TAG, message);
        }
    }
}
