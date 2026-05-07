package id.icapps.savera.service.devices.domyos;

import android.bluetooth.BluetoothGatt;
import android.bluetooth.BluetoothGattCharacteristic;
import android.content.Intent;
import id.icapps.savera.deviceevents.GBDeviceEventVersionInfo;
import id.icapps.savera.devices.pebble.PebbleColor;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.service.btle.AbstractBTLEDeviceSupport;
import id.icapps.savera.service.btle.GattService;
import id.icapps.savera.service.btle.TransactionBuilder;
import id.icapps.savera.service.btle.actions.SetDeviceStateAction;
import id.icapps.savera.service.btle.profiles.IntentListener;
import id.icapps.savera.service.btle.profiles.deviceinfo.DeviceInfo;
import id.icapps.savera.service.btle.profiles.deviceinfo.DeviceInfoProfile;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes12.dex */
public class DomyosT540Support extends AbstractBTLEDeviceSupport {
    private final DeviceInfoProfile<DomyosT540Support> deviceInfoProfile;
    private final byte[] last_data;
    private int last_time;
    private int start_time;
    private final GBDeviceEventVersionInfo versionCmd;
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) DomyosT540Support.class);
    private static final UUID UUUD_SERVICE_DOMYOS = UUID.fromString("49535343-FE7D-4AE5-8FA9-9FAFD205E455");
    private static final UUID UUUD_CHARACTERISTICS_WRITE = UUID.fromString("49535343-8841-43F4-A8D4-ECBE34729BB3");
    private static final UUID UUUD_CHARACTERISTICS_NOTIFY = UUID.fromString("49535343-1E4D-4BD9-BA61-23C647249616");
    private static final byte[] COMMAND_STOP = {-16, PebbleColor.IslamicGreen, 0, -72};
    private static final byte[] COMMAND_START = {-16, PebbleColor.IslamicGreen, 1, -71};
    private static final byte[] COMMAND_SET_PARAMETERS = {-16, -83, -1, -1, 0, 0, -1, -1, -1, -1, -1, -1, -1, 0, 0, -1, -1, -1, 1, -1, -1, -1, 0};
    private static final byte[] COMMAND_INIT_DISPLAY = {-16, PebbleColor.VividCerulean, 2, 0, 8, -1, 1, 0, 0, 0, 1, 0, 0, 0, 1, 0, 0, 1, 1, 0, 0, 1, 1, 0, 0, 1, PebbleColor.Green};
    private static final byte[] COMMAND_REQUEST_DATA = {-16, -84, -100};

    public DomyosT540Support() {
        super(LOG);
        this.versionCmd = new GBDeviceEventVersionInfo();
        this.start_time = 0;
        this.last_time = 0;
        addSupportedService(GattService.UUID_SERVICE_GENERIC_ACCESS);
        addSupportedService(GattService.UUID_SERVICE_GENERIC_ATTRIBUTE);
        addSupportedService(GattService.UUID_SERVICE_DEVICE_INFORMATION);
        addSupportedService(UUUD_SERVICE_DOMYOS);
        this.deviceInfoProfile = new DeviceInfoProfile<>(this);
        IntentListener mListener = new IntentListener() { // from class: id.icapps.savera.service.devices.domyos.DomyosT540Support.1
            @Override // id.icapps.savera.service.btle.profiles.IntentListener
            public void notify(Intent intent) {
                DeviceInfo deviceInfo;
                String s = intent.getAction();
                if (s.equals(DeviceInfoProfile.ACTION_DEVICE_INFO) && (deviceInfo = (DeviceInfo) intent.getParcelableExtra(DeviceInfoProfile.EXTRA_DEVICE_INFO)) != null) {
                    DomyosT540Support.this.handleDeviceInfo(deviceInfo);
                }
            }
        };
        this.deviceInfoProfile.addListener(mListener);
        addSupportedProfile(this.deviceInfoProfile);
        this.last_data = new byte[26];
    }

    @Override // id.icapps.savera.service.btle.AbstractBTLEDeviceSupport
    protected TransactionBuilder initializeDevice(TransactionBuilder builder) {
        builder.add(new SetDeviceStateAction(getDevice(), GBDevice.State.INITIALIZING, getContext()));
        requestDeviceInfo(builder);
        enableNotifications(builder, true);
        setParameters(builder, 1.0f, 0.0f, true);
        writeChunked(builder, COMMAND_INIT_DISPLAY);
        setInitialized(builder);
        writeChunked(builder, COMMAND_REQUEST_DATA);
        return builder;
    }

    private void requestDeviceInfo(TransactionBuilder builder) {
        LOG.debug("Requesting Device Info!");
        this.deviceInfoProfile.requestDeviceInfo(builder);
    }

    private void enableNotifications(TransactionBuilder builder, boolean enable) {
        builder.notify(getCharacteristic(UUUD_CHARACTERISTICS_NOTIFY), enable);
    }

    private void setInitialized(TransactionBuilder builder) {
        builder.add(new SetDeviceStateAction(getDevice(), GBDevice.State.INITIALIZED, getContext()));
    }

    private void setDisplayValues(TransactionBuilder builder, int elapsedTime, int kCal, int heartRate, float incline, float speed, float distance) {
        ByteBuffer buffer = ByteBuffer.allocate(27);
        buffer.order(ByteOrder.BIG_ENDIAN);
        buffer.putShort((short) -3893);
        buffer.put((byte) 3);
        buffer.put((byte) (elapsedTime / 60));
        buffer.put((byte) (elapsedTime % 60));
        buffer.put((byte) -1);
        buffer.put((byte) 1);
        buffer.putShort((short) kCal);
        buffer.put((byte) 0);
        buffer.put((byte) 1);
        buffer.putShort((short) heartRate);
        buffer.put((byte) 0);
        buffer.put((byte) 1);
        buffer.putShort((short) (incline * 10.0f));
        buffer.put((byte) 1);
        buffer.put((byte) 1);
        buffer.putShort((short) (speed * 10.0f));
        buffer.put((byte) 1);
        buffer.put((byte) 1);
        buffer.putShort((short) (10.0f * distance));
        buffer.put((byte) 1);
        buffer.put((byte) 0);
        byte[] cmdSetDisplayValues = buffer.array();
        cmdSetDisplayValues[cmdSetDisplayValues.length - 1] = getChecksum(cmdSetDisplayValues);
        writeChunked(builder, cmdSetDisplayValues);
    }

    private void setParameters(TransactionBuilder transactionBuilder, float f, float f2, boolean z) {
        byte[] bArr = (byte[]) COMMAND_SET_PARAMETERS.clone();
        int i = (int) (f * 10.0f);
        int i2 = (int) (10.0f * f2);
        bArr[4] = (byte) (i >> 8);
        bArr[5] = (byte) (i & 255);
        bArr[13] = (byte) (i2 >> 8);
        bArr[14] = (byte) (i2 & 255);
        bArr[18] = z ? (byte) 1 : (byte) 0;
        bArr[bArr.length - 1] = getChecksum(bArr);
        writeChunked(transactionBuilder, bArr);
    }

    void writeChunked(TransactionBuilder builder, byte[] data) {
        int remaining = data.length;
        byte count = 0;
        while (remaining > 0) {
            int copybytes = Math.min(remaining, 20);
            byte[] chunk = new byte[copybytes];
            System.arraycopy(data, count * 20, chunk, 0, copybytes);
            builder.write(getCharacteristic(UUUD_CHARACTERISTICS_WRITE), chunk);
            remaining -= copybytes;
            count = (byte) (count + 1);
        }
        builder.wait(100);
    }

    private byte getChecksum(byte[] command) {
        byte checksum = 0;
        for (byte b : command) {
            checksum = (byte) (checksum + b);
        }
        return checksum;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleDeviceInfo(DeviceInfo info) {
        this.versionCmd.hwVersion = info.getHardwareRevision();
        this.versionCmd.fwVersion = info.getFirmwareRevision();
        handleGBDeviceEvent(this.versionCmd);
    }

    @Override // id.icapps.savera.service.DeviceSupport
    public boolean useAutoConnect() {
        return false;
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onFindDevice(boolean z) {
        byte[] bArr = {-16, -81, z ? (byte) 1 : (byte) 0, 0};
        bArr[3] = getChecksum(bArr);
        BluetoothGattCharacteristic characteristic = getCharacteristic(UUUD_CHARACTERISTICS_WRITE);
        TransactionBuilder transactionBuilder = new TransactionBuilder("beep");
        transactionBuilder.write(characteristic, bArr);
        transactionBuilder.queue(getQueue());
    }

    /* JADX WARN: Removed duplicated region for block: B:28:0x00da  */
    /* JADX WARN: Removed duplicated region for block: B:31:0x0104  */
    @Override // id.icapps.savera.service.btle.AbstractBTLEDeviceSupport, id.icapps.savera.service.btle.GattCallback
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    public boolean onCharacteristicChanged(android.bluetooth.BluetoothGatt r27, android.bluetooth.BluetoothGattCharacteristic r28) {
        /*
            Method dump skipped, instructions count: 485
            To view this dump add '--comments-level debug' option
        */
        throw new UnsupportedOperationException("Method not decompiled: id.icapps.savera.service.devices.domyos.DomyosT540Support.onCharacteristicChanged(android.bluetooth.BluetoothGatt, android.bluetooth.BluetoothGattCharacteristic):boolean");
    }

    @Override // id.icapps.savera.service.btle.AbstractBTLEDeviceSupport, id.icapps.savera.service.btle.GattCallback
    public boolean onCharacteristicRead(BluetoothGatt gatt, BluetoothGattCharacteristic characteristic, int status) {
        if (super.onCharacteristicRead(gatt, characteristic, status)) {
            return true;
        }
        UUID characteristicUUID = characteristic.getUuid();
        LOG.info("Unhandled characteristic read: " + characteristicUUID);
        return false;
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onTestNewFunction() {
        TransactionBuilder builder = new TransactionBuilder("xxx");
        builder.queue(getQueue());
    }

    @Override // id.icapps.savera.service.btle.AbstractBTLEDeviceSupport
    public boolean getImplicitCallbackModify() {
        return true;
    }

    @Override // id.icapps.savera.service.btle.AbstractBTLEDeviceSupport
    public boolean getSendWriteRequestResponse() {
        return false;
    }
}
