package id.icapps.savera.service.devices.supercars;

import android.bluetooth.BluetoothGatt;
import android.bluetooth.BluetoothGattCharacteristic;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import id.icapps.savera.deviceevents.GBDeviceEventBatteryInfo;
import id.icapps.savera.devices.supercars.SuperCarsConstants;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.BatteryState;
import id.icapps.savera.service.btle.AbstractBTLEDeviceSupport;
import id.icapps.savera.service.btle.TransactionBuilder;
import id.icapps.savera.service.btle.actions.SetDeviceStateAction;
import id.icapps.savera.util.CryptoUtils;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes11.dex */
public class SuperCarsSupport extends AbstractBTLEDeviceSupport {
    public static final String COMMAND_DRIVE_CONTROL = "id.icapps.savera.supercars.command.DRIVE_CONTROL";
    public static final String EXTRA_DIRECTION = "EXTRA_DIRECTION";
    public static final String EXTRA_LIGHT = "EXTRA_LIGHT";
    public static final String EXTRA_MOVEMENT = "EXTRA_MOVEMENT";
    public static final String EXTRA_SPEED = "EXTRA_SPEED";
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) SuperCarsSupport.class);
    BroadcastReceiver commandReceiver;

    public SuperCarsSupport() {
        super(LOG);
        this.commandReceiver = new BroadcastReceiver() { // from class: id.icapps.savera.service.devices.supercars.SuperCarsSupport.1
            @Override // android.content.BroadcastReceiver
            public void onReceive(Context context, Intent intent) {
                if (intent.getAction().equals(SuperCarsSupport.COMMAND_DRIVE_CONTROL)) {
                    SuperCarsSupport.this.queueDataToBLE((SuperCarsConstants.Speed) intent.getSerializableExtra(SuperCarsSupport.EXTRA_SPEED), (SuperCarsConstants.Movement) intent.getSerializableExtra(SuperCarsSupport.EXTRA_MOVEMENT), (SuperCarsConstants.Light) intent.getSerializableExtra(SuperCarsSupport.EXTRA_LIGHT), (SuperCarsConstants.Direction) intent.getSerializableExtra(SuperCarsSupport.EXTRA_DIRECTION));
                }
            }
        };
        addSupportedService(SuperCarsConstants.SERVICE_UUID_FFF);
    }

    @Override // id.icapps.savera.service.btle.AbstractBTLEDeviceSupport
    protected TransactionBuilder initializeDevice(TransactionBuilder builder) {
        builder.add(new SetDeviceStateAction(getDevice(), GBDevice.State.INITIALIZING, getContext()));
        builder.notify(getCharacteristic(SuperCarsConstants.CHARACTERISTIC_UUID_FFF4), true);
        builder.setCallback(this);
        LocalBroadcastManager broadcastManager = LocalBroadcastManager.getInstance(getContext());
        IntentFilter filter = new IntentFilter();
        filter.addAction(COMMAND_DRIVE_CONTROL);
        broadcastManager.registerReceiver(this.commandReceiver, filter);
        getDevice().setFirmwareVersion("N/A");
        getDevice().setFirmwareVersion2("N/A");
        builder.add(new SetDeviceStateAction(getDevice(), GBDevice.State.INITIALIZED, getContext()));
        LOG.debug("Connected to: " + this.gbDevice.getName());
        return builder;
    }

    @Override // id.icapps.savera.service.btle.AbstractBTLEDeviceSupport, id.icapps.savera.service.btle.GattCallback
    public boolean onCharacteristicChanged(BluetoothGatt gatt, BluetoothGattCharacteristic characteristic) {
        if (super.onCharacteristicChanged(gatt, characteristic)) {
            return true;
        }
        UUID characteristicUUID = characteristic.getUuid();
        byte[] byte_data = characteristic.getValue();
        LOG.debug("got characteristics: " + characteristicUUID);
        if (SuperCarsConstants.CHARACTERISTIC_UUID_FFF4.equals(characteristicUUID)) {
            byte[] decoded_data = decryptData(byte_data);
            if (decoded_data.length == 16) {
                GBDeviceEventBatteryInfo batteryEvent = new GBDeviceEventBatteryInfo();
                batteryEvent.state = BatteryState.BATTERY_NORMAL;
                int level = decoded_data[4];
                batteryEvent.level = level;
                evaluateGBDeviceEvent(batteryEvent);
            }
        }
        return true;
    }

    private byte[] decryptData(byte[] data) {
        byte[] decodedResult = new byte[0];
        try {
            byte[] decodedResult2 = CryptoUtils.decryptAES(data, SuperCarsConstants.aes_key);
            return decodedResult2;
        } catch (Exception e) {
            LOG.error("Error while decoding received data: " + e);
            return decodedResult;
        }
    }

    private byte[] encryptData(byte[] data) {
        byte[] encodedResult = new byte[0];
        try {
            byte[] encodedResult2 = CryptoUtils.encryptAES(data, SuperCarsConstants.aes_key);
            return encodedResult2;
        } catch (Exception e) {
            LOG.error("Error while encoding data to be sent: " + e);
            return encodedResult;
        }
    }

    @Override // id.icapps.savera.service.DeviceSupport
    public boolean useAutoConnect() {
        return false;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void queueDataToBLE(SuperCarsConstants.Speed speed, SuperCarsConstants.Movement movement, SuperCarsConstants.Light light, SuperCarsConstants.Direction direction) {
        byte[] command = craft_packet(speed, direction, movement, light);
        TransactionBuilder builder = new TransactionBuilder("send data");
        BluetoothGattCharacteristic writeCharacteristic = getCharacteristic(SuperCarsConstants.CHARACTERISTIC_UUID_FFF1);
        builder.write(writeCharacteristic, encryptData(command));
        builder.queue(getQueue());
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    /* JADX WARN: Code restructure failed: missing block: B:17:0x005d, code lost:
    
        return r0;
     */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    private byte[] craft_packet(id.icapps.savera.devices.supercars.SuperCarsConstants.Speed r5, id.icapps.savera.devices.supercars.SuperCarsConstants.Direction r6, id.icapps.savera.devices.supercars.SuperCarsConstants.Movement r7, id.icapps.savera.devices.supercars.SuperCarsConstants.Light r8) {
        /*
            r4 = this;
            r0 = 16
            byte[] r0 = new byte[r0]
            r0 = {x007e: FILL_ARRAY_DATA , data: [0, 67, 84, 76, 0, 0, 0, 0, 1, 0, 0, 0, 0, 0, 0, 0} // fill-array
            int[] r1 = id.icapps.savera.service.devices.supercars.SuperCarsSupport.AnonymousClass2.$SwitchMap$id$icapps$savera$devices$supercars$SuperCarsConstants$Movement
            int r2 = r7.ordinal()
            r1 = r1[r2]
            r2 = 1
            switch(r1) {
                case 1: goto L18;
                case 2: goto L14;
                default: goto L13;
            }
        L13:
            goto L1c
        L14:
            r1 = 5
            r0[r1] = r2
            goto L1c
        L18:
            r1 = 4
            r0[r1] = r2
        L1c:
            int[] r1 = id.icapps.savera.service.devices.supercars.SuperCarsSupport.AnonymousClass2.$SwitchMap$id$icapps$savera$devices$supercars$SuperCarsConstants$Direction
            int r3 = r6.ordinal()
            r1 = r1[r3]
            switch(r1) {
                case 1: goto L2c;
                case 2: goto L28;
                default: goto L27;
            }
        L27:
            goto L30
        L28:
            r1 = 7
            r0[r1] = r2
            goto L30
        L2c:
            r1 = 6
            r0[r1] = r2
        L30:
            int[] r1 = id.icapps.savera.service.devices.supercars.SuperCarsSupport.AnonymousClass2.$SwitchMap$id$icapps$savera$devices$supercars$SuperCarsConstants$Light
            int r3 = r8.ordinal()
            r1 = r1[r3]
            r3 = 8
            switch(r1) {
                case 1: goto L41;
                case 2: goto L3e;
                default: goto L3d;
            }
        L3d:
            goto L45
        L3e:
            r0[r3] = r2
            goto L45
        L41:
            r1 = 0
            r0[r3] = r1
        L45:
            int[] r1 = id.icapps.savera.service.devices.supercars.SuperCarsSupport.AnonymousClass2.$SwitchMap$id$icapps$savera$devices$supercars$SuperCarsConstants$Speed
            int r2 = r5.ordinal()
            r1 = r1[r2]
            r2 = 9
            switch(r1) {
                case 1: goto L58;
                case 2: goto L53;
                default: goto L52;
            }
        L52:
            goto L5d
        L53:
            r1 = 100
            r0[r2] = r1
            goto L5d
        L58:
            r1 = 80
            r0[r2] = r1
        L5d:
            return r0
        */
        throw new UnsupportedOperationException("Method not decompiled: id.icapps.savera.service.devices.supercars.SuperCarsSupport.craft_packet(id.icapps.savera.devices.supercars.SuperCarsConstants$Speed, id.icapps.savera.devices.supercars.SuperCarsConstants$Direction, id.icapps.savera.devices.supercars.SuperCarsConstants$Movement, id.icapps.savera.devices.supercars.SuperCarsConstants$Light):byte[]");
    }

    @Override // id.icapps.savera.service.btle.AbstractBTLEDeviceSupport, id.icapps.savera.service.DeviceSupport
    public void dispose() {
        super.dispose();
        LocalBroadcastManager.getInstance(getContext()).unregisterReceiver(this.commandReceiver);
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
