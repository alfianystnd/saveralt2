package id.icapps.savera.service.devices.soflow;

import android.bluetooth.BluetoothGatt;
import android.bluetooth.BluetoothGattCharacteristic;
import android.content.Intent;
import android.content.SharedPreferences;
import id.icapps.savera.GBApplication;
import id.icapps.savera.activities.devicesettings.DeviceSettingsPreferenceConst;
import id.icapps.savera.deviceevents.GBDeviceEventVersionInfo;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.service.btle.AbstractBTLEDeviceSupport;
import id.icapps.savera.service.btle.GattService;
import id.icapps.savera.service.btle.TransactionBuilder;
import id.icapps.savera.service.btle.actions.SetDeviceStateAction;
import id.icapps.savera.service.btle.profiles.IntentListener;
import id.icapps.savera.service.btle.profiles.deviceinfo.DeviceInfo;
import id.icapps.savera.service.btle.profiles.deviceinfo.DeviceInfoProfile;
import id.icapps.savera.util.C2505GB;
import id.icapps.savera.util.CryptoUtils;
import java.io.IOException;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes8.dex */
public class SoFlowSupport extends AbstractBTLEDeviceSupport {
    private byte[] aesKey;
    private final DeviceInfoProfile<SoFlowSupport> deviceInfoProfile;
    private final byte[] session;
    private final GBDeviceEventVersionInfo versionCmd;
    public static final UUID UUID_CHARACTERISICS_NOTIFICATION = UUID.fromString("60000002-0000-1000-8000-00805f9b34fb");
    public static final UUID UUID_CHARACTERISICS_WRITE = UUID.fromString("60000003-0000-1000-8000-00805f9b34fb");
    public static final byte[] COMMAND_REQUEST_SESSION = {6, 1, 1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0};
    public static final byte[] COMMAND_REQUEST_LOCK = {5, 14, 1, 1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0};
    public static final byte[] COMMAND_LOCK = {5, 12, 1, 1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0};
    public static final byte[] COMMAND_UNLOCK = {5, 1, 6, 48, 48, 48, 48, 48, 48, 0, 0, 0, 0, 0, 0, 0};
    public static final byte[] COMMAND_SET_LIGHT = {5, 71, 1, 1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0};
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) SoFlowSupport.class);

    public SoFlowSupport() {
        super(LOG);
        this.versionCmd = new GBDeviceEventVersionInfo();
        this.session = new byte[]{0, 0, 0, 0};
        addSupportedService(GattService.UUID_SERVICE_GENERIC_ACCESS);
        addSupportedService(GattService.UUID_SERVICE_GENERIC_ATTRIBUTE);
        addSupportedService(GattService.UUID_SERVICE_DEVICE_INFORMATION);
        addSupportedService(GattService.UUID_SERVICE_BATTERY_SERVICE);
        addSupportedService(UUID.fromString("60000001-0000-1000-8000-00805f9b34fb"));
        this.deviceInfoProfile = new DeviceInfoProfile<>(this);
        IntentListener mListener = new IntentListener() { // from class: id.icapps.savera.service.devices.soflow.SoFlowSupport$$ExternalSyntheticLambda0
            @Override // id.icapps.savera.service.btle.profiles.IntentListener
            public final void notify(Intent intent) {
                SoFlowSupport.this.m630x9ed4c7c7(intent);
            }
        };
        this.deviceInfoProfile.addListener(mListener);
        addSupportedProfile(this.deviceInfoProfile);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$new$0$id-icapps-savera-service-devices-soflow-SoFlowSupport */
    public /* synthetic */ void m630x9ed4c7c7(Intent intent) {
        String s = intent.getAction();
        if (DeviceInfoProfile.ACTION_DEVICE_INFO.equals(s)) {
            handleDeviceInfo((DeviceInfo) intent.getParcelableExtra(DeviceInfoProfile.EXTRA_DEVICE_INFO));
        }
    }

    @Override // id.icapps.savera.service.btle.AbstractBTLEDeviceSupport
    protected TransactionBuilder initializeDevice(TransactionBuilder builder) {
        this.aesKey = getSecretKey();
        builder.add(new SetDeviceStateAction(getDevice(), GBDevice.State.INITIALIZING, getContext()));
        requestDeviceInfo(builder);
        builder.notify(getCharacteristic(UUID_CHARACTERISICS_NOTIFICATION), true);
        writeEncrypted(builder, COMMAND_REQUEST_SESSION);
        setInitialized(builder);
        return builder;
    }

    private void requestDeviceInfo(TransactionBuilder builder) {
        LOG.debug("Requesting Device Info!");
        this.deviceInfoProfile.requestDeviceInfo(builder);
    }

    private void setInitialized(TransactionBuilder builder) {
        builder.add(new SetDeviceStateAction(getDevice(), GBDevice.State.INITIALIZED, getContext()));
    }

    private void writeEncrypted(TransactionBuilder builder, byte[] data) {
        try {
            LOG.debug("will encrypt " + C2505GB.hexdump(data));
            builder.write(getCharacteristic(UUID_CHARACTERISICS_WRITE), CryptoUtils.encryptAES(data, this.aesKey));
        } catch (Exception e) {
            LOG.error("error while encrypting data");
        }
    }

    @Override // id.icapps.savera.service.DeviceSupport
    public boolean useAutoConnect() {
        return false;
    }

    private void handleDeviceInfo(DeviceInfo info) {
        LOG.warn("Device info: " + info);
        this.versionCmd.hwVersion = info.getHardwareRevision();
        this.versionCmd.fwVersion = info.getFirmwareRevision();
        handleGBDeviceEvent(this.versionCmd);
    }

    protected byte[] getSecretKey() {
        SharedPreferences sharedPrefs = GBApplication.getDeviceSpecificSharedPrefs(getDevice().getAddress());
        String authKey = sharedPrefs.getString(DeviceSettingsPreferenceConst.PREF_AUTH_KEY, null);
        if (authKey == null || authKey.isEmpty()) {
            return null;
        }
        String authKey2 = authKey.trim();
        if (authKey2.length() == 34 && authKey2.startsWith("0x")) {
            byte[] authKeyBytes = C2505GB.hexStringToByteArray(authKey2.substring(2));
            return authKeyBytes;
        }
        if (authKey2.length() != 32) {
            return null;
        }
        byte[] authKeyBytes2 = C2505GB.hexStringToByteArray(authKey2);
        return authKeyBytes2;
    }

    @Override // id.icapps.savera.service.btle.AbstractBTLEDeviceSupport, id.icapps.savera.service.btle.GattCallback
    public boolean onCharacteristicChanged(BluetoothGatt gatt, BluetoothGattCharacteristic characteristic) {
        if (super.onCharacteristicChanged(gatt, characteristic)) {
            return true;
        }
        UUID characteristicUUID = characteristic.getUuid();
        if (UUID_CHARACTERISICS_NOTIFICATION.equals(characteristicUUID)) {
            try {
                byte[] data = CryptoUtils.decryptAES(characteristic.getValue(), this.aesKey);
                if (data[0] == 6 && data[1] == 1 && data[2] == 7) {
                    this.session[0] = data[3];
                    this.session[1] = data[4];
                    this.session[2] = data[5];
                    this.session[3] = data[6];
                    LOG.info("Got session");
                    COMMAND_LOCK[4] = this.session[0];
                    COMMAND_LOCK[5] = this.session[1];
                    COMMAND_LOCK[6] = this.session[2];
                    COMMAND_LOCK[7] = this.session[3];
                    COMMAND_REQUEST_LOCK[4] = this.session[0];
                    COMMAND_REQUEST_LOCK[5] = this.session[1];
                    COMMAND_REQUEST_LOCK[6] = this.session[2];
                    COMMAND_REQUEST_LOCK[7] = this.session[3];
                    COMMAND_SET_LIGHT[4] = this.session[0];
                    COMMAND_SET_LIGHT[5] = this.session[1];
                    COMMAND_SET_LIGHT[6] = this.session[2];
                    COMMAND_SET_LIGHT[7] = this.session[3];
                    COMMAND_UNLOCK[9] = this.session[0];
                    COMMAND_UNLOCK[10] = this.session[1];
                    COMMAND_UNLOCK[11] = this.session[2];
                    COMMAND_UNLOCK[12] = this.session[3];
                } else {
                    C2505GB.toast(C2505GB.hexdump(data), 5, 1);
                }
            } catch (Exception e) {
                LOG.error("error while decrypting");
            }
            return true;
        }
        LOG.info("Unhandled characteristic changed: " + characteristicUUID);
        return false;
    }

    @Override // id.icapps.savera.service.btle.AbstractBTLEDeviceSupport, id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSendConfiguration(String config) {
        try {
            TransactionBuilder builder = performInitialized("Sending configuration for option: " + config);
            if ("lock".equals(config)) {
                SharedPreferences sharedPrefs = GBApplication.getDeviceSpecificSharedPrefs(getDevice().getAddress());
                boolean lock = sharedPrefs.getBoolean("lock", false);
                if (lock) {
                    writeEncrypted(builder, COMMAND_LOCK);
                } else {
                    writeEncrypted(builder, COMMAND_UNLOCK);
                }
            }
            builder.queue(getQueue());
        } catch (IOException e) {
            C2505GB.toast("Error setting configuration", 1, 3, e);
        }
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
        try {
            TransactionBuilder builder = performInitialized("request unknown");
            writeEncrypted(builder, COMMAND_REQUEST_LOCK);
            builder.queue(getQueue());
        } catch (IOException e) {
            C2505GB.toast("Error setting configuration", 1, 3, e);
        }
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
