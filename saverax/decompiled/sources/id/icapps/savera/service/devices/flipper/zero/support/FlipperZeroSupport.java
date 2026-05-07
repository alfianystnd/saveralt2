package id.icapps.savera.service.devices.flipper.zero.support;

import android.bluetooth.BluetoothGatt;
import android.bluetooth.BluetoothGattCharacteristic;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import androidx.core.content.ContextCompat;
import id.icapps.savera.deviceevents.GBDeviceEventBatteryInfo;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.BatteryState;
import id.icapps.savera.service.btle.GattCharacteristic;
import id.icapps.savera.service.btle.GattService;
import id.icapps.savera.service.btle.TransactionBuilder;
import id.icapps.savera.service.btle.actions.SetDeviceStateAction;
import id.icapps.savera.service.btle.profiles.IntentListener;
import id.icapps.savera.service.btle.profiles.battery.BatteryInfo;
import id.icapps.savera.service.btle.profiles.battery.BatteryInfoProfile;
import id.icapps.savera.util.C2505GB;
import id.icapps.savera.util.protobuf.messagefields.MessageField;
import id.icapps.savera.util.protobuf.messagefields.NestedMessageField;
import id.icapps.savera.util.protobuf.messagefields.RootMessageField;
import id.icapps.savera.util.protobuf.messagefields.StringMessageField;
import id.icapps.savera.util.protobuf.messagefields.VarintMessageField;
import java.io.IOException;
import java.util.UUID;

/* loaded from: classes9.dex */
public class FlipperZeroSupport extends FlipperZeroBaseSupport {
    private BatteryInfoProfile batteryInfoProfile = new BatteryInfoProfile(this);
    private final String UUID_SERIAL_SERVICE = "8fe5b3d5-2e7f-4a98-2a48-7acc60fe0000";
    private final String UUID_SERIAL_CHARACTERISTIC_WRITE = "19ed82ae-ed21-4c9d-4145-228e62fe0000";
    private final String UUID_SERIAL_CHARACTERISTIC_RESPONSE = "19ed82ae-ed21-4c9d-4145-228e61fe0000";
    private final String COMMAND_PLAY_FILE = "id.icapps.savera.flipper.zero.PLAY_FILE";
    private final String ACTION_PLAY_DONE = "id.icapps.savera.flipper.zero.PLAY_DONE";
    private final int REQUEST_ID_OPEN_APP = 16;
    private final int REQUEST_ID_EXIT_APP = 47;
    private final int REQUEST_ID_LOAD_FILE = 48;
    private final int REQUEST_ID_PRESS_BUTTON = 49;
    private final int REQUEST_ID_RELEASE_BUTTON = 50;
    private int messageId = 0;
    BroadcastReceiver receiver = new BroadcastReceiver() { // from class: id.icapps.savera.service.devices.flipper.zero.support.FlipperZeroSupport.1
        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, final Intent intent) {
            new Thread(new Runnable() { // from class: id.icapps.savera.service.devices.flipper.zero.support.FlipperZeroSupport.1.1
                @Override // java.lang.Runnable
                public void run() {
                    if ("id.icapps.savera.flipper.zero.PLAY_FILE".equals(intent.getAction())) {
                        FlipperZeroSupport.this.handlePlaySubGHZ(intent);
                    }
                }
            }).start();
        }
    };
    boolean recevierRegistered = false;

    /* JADX INFO: Access modifiers changed from: private */
    public void handlePlaySubGHZ(Intent intent) {
        String appName = intent.getExtras().getString("EXTRA_APP_NAME", "Sub-GHz");
        String filePath = intent.getStringExtra("EXTRA_FILE_PATH");
        if (filePath == null) {
            C2505GB.log("missing EXTRA_FILE_PATH in intent", 3, null);
            return;
        }
        if (filePath.isEmpty()) {
            C2505GB.log("empty EXTRA_FILE_PATH in intent", 3, null);
            return;
        }
        String buttonName = intent.getExtras().getString("EXTRA_BUTTON_NAME", "center");
        long millis = intent.getExtras().getInt("EXTRA_DURATION", 1000);
        C2505GB.toast(String.format("playing %s file", appName), 0, 1);
        playFile(appName, filePath, buttonName, millis);
        Intent response = new Intent("id.icapps.savera.flipper.zero.PLAY_DONE");
        getContext().sendBroadcast(response);
    }

    public FlipperZeroSupport() {
        this.batteryInfoProfile.addListener(new IntentListener() { // from class: id.icapps.savera.service.devices.flipper.zero.support.FlipperZeroSupport.2
            @Override // id.icapps.savera.service.btle.profiles.IntentListener
            public void notify(Intent intent) {
                BatteryInfo info = (BatteryInfo) intent.getParcelableExtra(BatteryInfoProfile.EXTRA_BATTERY_INFO);
                GBDeviceEventBatteryInfo batteryEvent = new GBDeviceEventBatteryInfo();
                batteryEvent.state = BatteryState.BATTERY_NORMAL;
                batteryEvent.level = info.getPercentCharged();
                FlipperZeroSupport.this.evaluateGBDeviceEvent(batteryEvent);
            }
        });
        addSupportedService(GattService.UUID_SERVICE_BATTERY_SERVICE);
        addSupportedService(GattService.UUID_SERVICE_DEVICE_INFORMATION);
        addSupportedProfile(this.batteryInfoProfile);
        addSupportedService(UUID.fromString("8fe5b3d5-2e7f-4a98-2a48-7acc60fe0000"));
    }

    @Override // id.icapps.savera.service.btle.AbstractBTLEDeviceSupport
    protected TransactionBuilder initializeDevice(TransactionBuilder builder) {
        if (!this.recevierRegistered) {
            ContextCompat.registerReceiver(getContext(), this.receiver, new IntentFilter("id.icapps.savera.flipper.zero.PLAY_FILE"), 2);
            this.recevierRegistered = true;
        }
        builder.add(new SetDeviceStateAction(getDevice(), GBDevice.State.INITIALIZING, getContext()));
        builder.read(getCharacteristic(GattCharacteristic.UUID_CHARACTERISTIC_FIRMWARE_REVISION_STRING));
        this.batteryInfoProfile.requestBatteryInfo(builder);
        this.batteryInfoProfile.enableNotify(builder, true);
        return builder.notify(getCharacteristic(UUID.fromString("19ed82ae-ed21-4c9d-4145-228e61fe0000")), true).requestMtu(512).add(new SetDeviceStateAction(getDevice(), GBDevice.State.INITIALIZED, getContext()));
    }

    @Override // id.icapps.savera.service.btle.AbstractBTLEDeviceSupport, id.icapps.savera.service.btle.GattCallback
    public boolean onCharacteristicRead(BluetoothGatt gatt, BluetoothGattCharacteristic characteristic, int status) {
        if (characteristic.getUuid().equals(GattCharacteristic.UUID_CHARACTERISTIC_FIRMWARE_REVISION_STRING)) {
            String revision = characteristic.getStringValue(0);
            getDevice().setFirmwareVersion(revision);
            getDevice().sendDeviceUpdateIntent(getContext());
        }
        return super.onCharacteristicRead(gatt, characteristic, status);
    }

    @Override // id.icapps.savera.service.btle.AbstractBTLEDeviceSupport, id.icapps.savera.service.DeviceSupport
    public void dispose() {
        super.dispose();
        if (this.recevierRegistered) {
            getContext().unregisterReceiver(this.receiver);
            this.recevierRegistered = false;
        }
    }

    private void sendSerialData(byte[] data) {
        new TransactionBuilder("send serial data").write(getCharacteristic(UUID.fromString("19ed82ae-ed21-4c9d-4145-228e62fe0000")), data).queue(getQueue());
    }

    private RootMessageField createMainRequest(int requestFieldNumber, MessageField... children) {
        int i = this.messageId;
        this.messageId = i + 1;
        return new RootMessageField(new VarintMessageField(1, i), new NestedMessageField(requestFieldNumber, children));
    }

    private void sendMainRequest(int requestFieldNumber, MessageField... children) throws IOException {
        RootMessageField root = createMainRequest(requestFieldNumber, children);
        sendSerialData(root.encodeToBytes());
    }

    private void openApp(String appName) throws IOException {
        sendMainRequest(16, new StringMessageField(1, appName), new StringMessageField(2, "RPC"));
    }

    private void openSubGhzApp() throws IOException {
        openApp("Sub-GHz");
    }

    private void appLoadFile(String filePath) throws IOException {
        sendMainRequest(48, new StringMessageField(1, filePath));
    }

    private void appButtonPress(String button) throws IOException {
        sendMainRequest(49, new StringMessageField(1, button));
    }

    private void appButtonRelease() throws IOException {
        sendMainRequest(50, new MessageField[0]);
    }

    private void appExitRequest() throws IOException {
        sendMainRequest(47, new MessageField[0]);
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onTestNewFunction() {
        try {
            openApp("Infrared");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void playFile(String appName, String filePath, String buttonName, long durationMillis) {
        try {
            openApp(appName);
            Thread.sleep(1000L);
            appLoadFile(filePath);
            Thread.sleep(500L);
            appButtonPress(buttonName);
            Thread.sleep(durationMillis);
            appButtonRelease();
            Thread.sleep(100L);
            appExitRequest();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onFetchRecordedData(int dataTypes) {
        onTestNewFunction();
    }
}
