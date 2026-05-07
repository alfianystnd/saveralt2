package id.icapps.savera.service.devices.idasen;

import android.bluetooth.BluetoothGatt;
import android.bluetooth.BluetoothGattCharacteristic;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import id.icapps.savera.GBApplication;
import id.icapps.savera.activities.devicesettings.DeviceSettingsPreferenceConst;
import id.icapps.savera.devices.idasen.IdasenConstants;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.service.btle.AbstractBTLEDeviceSupport;
import id.icapps.savera.service.btle.BLETypeConversions;
import id.icapps.savera.service.btle.TransactionBuilder;
import id.icapps.savera.service.btle.actions.SetDeviceStateAction;
import id.icapps.savera.service.devices.idasen.IdasenDeviceSupport;
import id.icapps.savera.util.GB;
import j$.util.Objects;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.HashMap;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes3.dex */
public class IdasenDeviceSupport extends AbstractBTLEDeviceSupport {
    public static final String COMMAND_DOWN = "id.icapps.savera.idasen.command.DOWN";
    public static final String COMMAND_GET_DESK_VALUES = "id.icapps.savera.idasen.command.GET_DESK_VALUES";
    public static final String COMMAND_SET_HEIGHT = "id.icapps.savera.idasen.command.SET_HEIGHT";
    public static final String COMMAND_UP = "id.icapps.savera.idasen.command.UP";
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) IdasenDeviceSupport.class);
    public static final String TARGET_HEIGHT = "TARGET_HEIGHT";
    public static final String TARGET_POS_MID = "TARGET_POS_MID";
    public static final String TARGET_POS_SIT = "TARGET_POS_SIT";
    public static final String TARGET_POS_STAND = "TARGET_POS_STAND";
    BroadcastReceiver commandReceiver;
    public float deskHeight;
    public float deskSpeed;
    public float mid_height;
    public float sit_height;
    public float stand_height;

    public IdasenDeviceSupport() {
        super(LOG);
        this.commandReceiver = new AnonymousClass1();
        addSupportedService(IdasenConstants.CHARACTERISTIC_SVC_HEIGHT);
        addSupportedService(IdasenConstants.CHARACTERISTIC_SVC_COMMAND);
        addSupportedService(IdasenConstants.CHARACTERISTIC_SVC_REF_HEIGHT);
        addSupportedService(IdasenConstants.CHARACTERISTIC_SVC_DPG);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: id.icapps.savera.service.devices.idasen.IdasenDeviceSupport$1, reason: invalid class name */
    /* loaded from: classes3.dex */
    public class AnonymousClass1 extends BroadcastReceiver {
        AnonymousClass1() {
        }

        /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            char c;
            String act = intent.getAction();
            String str = (String) Objects.requireNonNull(act);
            switch (str.hashCode()) {
                case -1135682249:
                    if (str.equals(IdasenDeviceSupport.COMMAND_GET_DESK_VALUES)) {
                        c = 2;
                        break;
                    }
                    c = 65535;
                    break;
                case -212841373:
                    if (str.equals(IdasenDeviceSupport.COMMAND_UP)) {
                        c = 0;
                        break;
                    }
                    c = 65535;
                    break;
                case 961924492:
                    if (str.equals(IdasenDeviceSupport.COMMAND_SET_HEIGHT)) {
                        c = 3;
                        break;
                    }
                    c = 65535;
                    break;
                case 1617366122:
                    if (str.equals(IdasenDeviceSupport.COMMAND_DOWN)) {
                        c = 1;
                        break;
                    }
                    c = 65535;
                    break;
                default:
                    c = 65535;
                    break;
            }
            switch (c) {
                case 0:
                    IdasenDeviceSupport.this.sendCommand("cmd", IdasenConstants.CHARACTERISTIC_COMMAND, IdasenConstants.CMD_UP);
                    return;
                case 1:
                    IdasenDeviceSupport.this.sendCommand("cmd", IdasenConstants.CHARACTERISTIC_COMMAND, IdasenConstants.CMD_DOWN);
                    return;
                case 2:
                    IdasenDeviceSupport.this.readCharacteristic("IdasenGetHeight", IdasenConstants.CHARACTERISTIC_HEIGHT);
                    return;
                case 3:
                    HashMap<String, Float> mPositionsMap = new HashMap<>();
                    SharedPreferences prefs = GBApplication.getDeviceSpecificSharedPrefs(IdasenDeviceSupport.this.getDevice().getAddress());
                    IdasenDeviceSupport.this.stand_height = Float.parseFloat(prefs.getString(DeviceSettingsPreferenceConst.PREF_IDASEN_STAND_HEIGHT, "0.0")) / 100.0f;
                    IdasenDeviceSupport.this.mid_height = Float.parseFloat(prefs.getString(DeviceSettingsPreferenceConst.PREF_IDASEN_MID_HEIGHT, "0.0")) / 100.0f;
                    IdasenDeviceSupport.this.sit_height = Float.parseFloat(prefs.getString(DeviceSettingsPreferenceConst.PREF_IDASEN_SIT_HEIGHT, "0.0")) / 100.0f;
                    mPositionsMap.put(IdasenDeviceSupport.TARGET_POS_SIT, Float.valueOf(IdasenDeviceSupport.this.sit_height));
                    mPositionsMap.put(IdasenDeviceSupport.TARGET_POS_STAND, Float.valueOf(IdasenDeviceSupport.this.stand_height));
                    mPositionsMap.put(IdasenDeviceSupport.TARGET_POS_MID, Float.valueOf(IdasenDeviceSupport.this.mid_height));
                    IdasenDeviceSupport.this.sendCommand("cmd", IdasenConstants.CHARACTERISTIC_COMMAND, IdasenConstants.CMD_WAKEUP);
                    IdasenDeviceSupport.this.sendCommand("cmd", IdasenConstants.CHARACTERISTIC_COMMAND, IdasenConstants.CMD_STOP);
                    final BluetoothGattCharacteristic characteristic = IdasenDeviceSupport.this.getCharacteristic(IdasenConstants.CHARACTERISTIC_REF_HEIGHT);
                    String targetHeightKey = intent.getStringExtra(IdasenDeviceSupport.TARGET_HEIGHT);
                    float targetHeight = mPositionsMap.get(targetHeightKey).floatValue();
                    ByteBuffer setHeightBB = ByteBuffer.allocate(2);
                    setHeightBB.order(ByteOrder.LITTLE_ENDIAN);
                    setHeightBB.putShort(0, (short) ((targetHeight - 0.62d) * 10000.0d));
                    final byte[] setHeightRequest = setHeightBB.array();
                    new Thread(new Runnable() { // from class: id.icapps.savera.service.devices.idasen.IdasenDeviceSupport$1$$ExternalSyntheticLambda0
                        @Override // java.lang.Runnable
                        public final void run() {
                            IdasenDeviceSupport.AnonymousClass1.this.m702x4320bca2(characteristic, setHeightRequest);
                        }
                    }).start();
                    return;
                default:
                    return;
            }
        }

        /* JADX INFO: Access modifiers changed from: package-private */
        /* renamed from: lambda$onReceive$0$id-icapps-savera-service-devices-idasen-IdasenDeviceSupport$1, reason: not valid java name */
        public /* synthetic */ void m702x4320bca2(BluetoothGattCharacteristic characteristic, byte[] setHeightRequest) {
            int cutOff = 100;
            do {
                TransactionBuilder builder = new TransactionBuilder("height");
                builder.write(characteristic, setHeightRequest);
                builder.queue(IdasenDeviceSupport.this.getQueue());
                try {
                    Thread.sleep(300L);
                } catch (InterruptedException e) {
                    GB.log("error", 3, e);
                }
                cutOff--;
                if (IdasenDeviceSupport.this.deskSpeed == 0.0f) {
                    break;
                }
            } while (cutOff != 0);
            if (cutOff == 0) {
                IdasenDeviceSupport.LOG.warn("desk controller did not reach the desired height in time");
            }
        }
    }

    @Override // id.icapps.savera.service.DeviceSupport
    public boolean useAutoConnect() {
        return true;
    }

    @Override // id.icapps.savera.service.btle.AbstractBTLEDeviceSupport, id.icapps.savera.service.DeviceSupport
    public void dispose() {
        super.dispose();
        LocalBroadcastManager.getInstance(getContext()).unregisterReceiver(this.commandReceiver);
    }

    @Override // id.icapps.savera.service.btle.AbstractBTLEDeviceSupport
    protected TransactionBuilder initializeDevice(TransactionBuilder builder) {
        builder.add(new SetDeviceStateAction(getDevice(), GBDevice.State.INITIALIZING, getContext()));
        builder.notify(getCharacteristic(IdasenConstants.CHARACTERISTIC_HEIGHT), true);
        sendCommand("dpg", IdasenConstants.CHARACTERISTIC_DPG, IdasenConstants.CMD_DPG_WAKEUP_PREP);
        sendCommand("dpg", IdasenConstants.CHARACTERISTIC_DPG, IdasenConstants.CMD_DPG_WAKEUP);
        sendCommand("dpg", IdasenConstants.CHARACTERISTIC_COMMAND, IdasenConstants.CMD_WAKEUP);
        initBroadcast();
        builder.add(new SetDeviceStateAction(getDevice(), GBDevice.State.INITIALIZED, getContext()));
        return builder;
    }

    @Override // id.icapps.savera.service.btle.AbstractBTLEDeviceSupport, id.icapps.savera.service.btle.GattCallback
    public boolean onCharacteristicRead(BluetoothGatt gatt, BluetoothGattCharacteristic characteristic, int status) {
        if (characteristic.getUuid().equals(IdasenConstants.CHARACTERISTIC_HEIGHT)) {
            getDeskValues(characteristic);
            announceDeskValues();
            return true;
        }
        return super.onCharacteristicRead(gatt, characteristic, status);
    }

    @Override // id.icapps.savera.service.btle.AbstractBTLEDeviceSupport, id.icapps.savera.service.btle.GattCallback
    public boolean onCharacteristicChanged(BluetoothGatt gatt, BluetoothGattCharacteristic characteristic) {
        if (characteristic.getUuid().equals(IdasenConstants.CHARACTERISTIC_HEIGHT)) {
            getDeskValues(characteristic);
            announceDeskValues();
            return true;
        }
        return super.onCharacteristicChanged(gatt, characteristic);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void readCharacteristic(String taskName, UUID charac) {
        BluetoothGattCharacteristic characteristic = getCharacteristic(charac);
        TransactionBuilder builder = new TransactionBuilder(taskName);
        builder.read(characteristic);
        builder.queue(getQueue());
    }

    private void initBroadcast() {
        LocalBroadcastManager broadcastManager = LocalBroadcastManager.getInstance(getContext());
        IntentFilter filter = new IntentFilter();
        filter.addAction(COMMAND_UP);
        filter.addAction(COMMAND_DOWN);
        filter.addAction(COMMAND_SET_HEIGHT);
        filter.addAction(COMMAND_GET_DESK_VALUES);
        broadcastManager.registerReceiver(this.commandReceiver, filter);
    }

    private void getDeskValues(BluetoothGattCharacteristic characteristic) {
        byte[] value = characteristic.getValue();
        ByteBuffer buf = ByteBuffer.wrap(value).order(ByteOrder.LITTLE_ENDIAN);
        int hh = BLETypeConversions.toUnsigned(buf.getShort());
        this.deskHeight = (hh / 10000.0f) + 0.62f;
        this.deskSpeed = buf.getShort() / 10000.0f;
    }

    private void announceDeskValues() {
        Intent intent = new Intent(IdasenConstants.ACTION_REALTIME_DESK_VALUES).putExtra(IdasenConstants.EXTRA_DESK_HEIGHT, this.deskHeight).putExtra(IdasenConstants.EXTRA_DESK_SPEED, this.deskSpeed);
        LocalBroadcastManager.getInstance(getContext()).sendBroadcast(intent);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void sendCommand(String taskName, UUID charac, byte[] contents) {
        TransactionBuilder builder = new TransactionBuilder(taskName);
        BluetoothGattCharacteristic characteristic = getCharacteristic(charac);
        if (characteristic != null) {
            builder.write(characteristic, contents);
            builder.queue(getQueue());
        }
    }
}
