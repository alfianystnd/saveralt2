package id.icapps.savera.service.devices.huami.operations.init;

import android.bluetooth.BluetoothGatt;
import android.bluetooth.BluetoothGattCharacteristic;
import android.content.SharedPreferences;
import id.icapps.savera.C1661R;
import id.icapps.savera.GBApplication;
import id.icapps.savera.activities.devicesettings.DeviceSettingsPreferenceConst;
import id.icapps.savera.devices.hplus.HPlusConstants;
import id.icapps.savera.devices.huami.HuamiService;
import id.icapps.savera.devices.huawei.packets.P2P;
import id.icapps.savera.devices.liveview.LiveviewConstants;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.service.btle.AbstractBTLEOperation;
import id.icapps.savera.service.btle.TransactionBuilder;
import id.icapps.savera.service.btle.actions.SetDeviceStateAction;
import id.icapps.savera.service.devices.casio.Casio2C2DSupport;
import id.icapps.savera.service.devices.huami.HuamiSupport;
import id.icapps.savera.util.C2505GB;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.util.Arrays;
import java.util.UUID;
import javax.crypto.BadPaddingException;
import javax.crypto.Cipher;
import javax.crypto.IllegalBlockSizeException;
import javax.crypto.NoSuchPaddingException;
import javax.crypto.spec.SecretKeySpec;
import org.apache.commons.lang3.ArrayUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes8.dex */
public class InitOperation extends AbstractBTLEOperation<HuamiSupport> {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) InitOperation.class);
    private final byte authFlags;
    protected final TransactionBuilder builder;
    private final byte cryptFlags;
    protected final HuamiSupport huamiSupport;
    private final boolean needsAuth;

    public InitOperation(boolean needsAuth, byte authFlags, byte cryptFlags, HuamiSupport support, TransactionBuilder builder) {
        super(support);
        this.huamiSupport = support;
        this.needsAuth = needsAuth;
        this.authFlags = authFlags;
        this.cryptFlags = cryptFlags;
        this.builder = builder;
        builder.setCallback(this);
    }

    @Override // id.icapps.savera.service.btle.AbstractBTLEOperation
    protected void doPerform() {
        this.huamiSupport.enableNotifications(this.builder, true);
        if (this.needsAuth) {
            this.builder.add(new SetDeviceStateAction(getDevice(), GBDevice.State.AUTHENTICATING, getContext()));
            byte[] sendKey = ArrayUtils.addAll(new byte[]{1, this.authFlags}, getSecretKey());
            this.builder.write(getCharacteristic(HuamiService.UUID_CHARACTERISTIC_AUTH), sendKey);
        } else {
            this.builder.add(new SetDeviceStateAction(getDevice(), GBDevice.State.INITIALIZING, getContext()));
            this.builder.write(getCharacteristic(HuamiService.UUID_CHARACTERISTIC_AUTH), requestAuthNumber());
        }
    }

    private byte[] requestAuthNumber() {
        if (this.cryptFlags == 0) {
            return new byte[]{2, this.authFlags};
        }
        return new byte[]{(byte) (this.cryptFlags | 2), this.authFlags, 2, 1, 0};
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public byte[] getSecretKey() {
        byte[] authKeyBytes = {48, 49, 50, HPlusConstants.DATA_STATS, P2P.f534id, HPlusConstants.CMD_SET_ALLDAY_HRM, 54, 55, 56, 57, 64, 65, LiveviewConstants.MSG_GETSCREENMODE, 67, 68, Casio2C2DSupport.FEATURE_SETTING_FOR_USER_PROFILE};
        SharedPreferences sharedPrefs = GBApplication.getDeviceSpecificSharedPrefs(getDevice().getAddress());
        String authKey = sharedPrefs.getString(DeviceSettingsPreferenceConst.PREF_AUTH_KEY, null);
        if (authKey != null && !authKey.isEmpty()) {
            byte[] srcBytes = authKey.trim().getBytes();
            if (authKey.length() == 34 && authKey.startsWith("0x")) {
                srcBytes = C2505GB.hexStringToByteArray(authKey.substring(2));
            }
            System.arraycopy(srcBytes, 0, authKeyBytes, 0, Math.min(srcBytes.length, 16));
        }
        return authKeyBytes;
    }

    @Override // id.icapps.savera.service.btle.AbstractBTLEOperation
    public TransactionBuilder performInitialized(String taskName) {
        throw new UnsupportedOperationException("This IS the initialization class, you cannot call this method");
    }

    @Override // id.icapps.savera.service.btle.AbstractBTLEOperation, id.icapps.savera.service.btle.GattCallback
    public boolean onCharacteristicChanged(BluetoothGatt gatt, BluetoothGattCharacteristic characteristic) {
        byte[] value;
        UUID characteristicUUID = characteristic.getUuid();
        if (!HuamiService.UUID_CHARACTERISTIC_AUTH.equals(characteristicUUID)) {
            LOG.info("Unhandled characteristic changed: {}", characteristicUUID);
            return super.onCharacteristicChanged(gatt, characteristic);
        }
        try {
            value = characteristic.getValue();
            this.huamiSupport.logMessageContent(value);
        } catch (Exception e) {
            C2505GB.toast(getContext(), "Error authenticating Huami device", 1, 3, e);
        }
        if (value[0] != 16) {
            LOG.warn("Got a non-response: {}", C2505GB.hexdump(value));
            return super.onCharacteristicChanged(gatt, characteristic);
        }
        if (value[1] == 1 && value[2] == 1) {
            TransactionBuilder builder = createTransactionBuilder("Sending the secret key to the device");
            builder.write(characteristic, requestAuthNumber());
            this.huamiSupport.performImmediately(builder);
        } else if ((value[1] & 15) != 2 || value[2] != 1) {
            if ((value[1] & 15) == 3) {
                if (value[2] == 1) {
                    TransactionBuilder builder2 = createTransactionBuilder("Authenticated, now initialize phase 2");
                    builder2.add(new SetDeviceStateAction(getDevice(), GBDevice.State.INITIALIZING, getContext()));
                    builder2.setCallback(null);
                    this.huamiSupport.enableFurtherNotifications(builder2, true);
                    this.huamiSupport.requestDeviceInfo(builder2);
                    this.huamiSupport.phase2Initialize(builder2);
                    this.huamiSupport.phase3Initialize(builder2);
                    this.huamiSupport.setInitialized(builder2);
                    this.huamiSupport.performImmediately(builder2);
                } else if (value[2] == 4) {
                    LOG.error("Authentication failed, disconnecting");
                    C2505GB.toast(getContext(), C1661R.string.authentication_failed_check_key, 1, 2);
                    GBDevice device = getDevice();
                    if (device != null) {
                        GBApplication.deviceService(device).disconnect();
                    }
                } else {
                    return super.onCharacteristicChanged(gatt, characteristic);
                }
            } else {
                return super.onCharacteristicChanged(gatt, characteristic);
            }
        } else {
            byte[] eValue = handleAESAuth(value, getSecretKey());
            byte[] responseValue = ArrayUtils.addAll(new byte[]{(byte) (this.cryptFlags | 3), this.authFlags}, eValue);
            TransactionBuilder builder3 = createTransactionBuilder("Sending the encrypted random key to the device");
            builder3.write(characteristic, responseValue);
            this.huamiSupport.setCurrentTimeWithService(builder3);
            this.huamiSupport.performImmediately(builder3);
        }
        return true;
    }

    private byte[] handleAESAuth(byte[] value, byte[] secretKey) throws InvalidKeyException, NoSuchPaddingException, NoSuchAlgorithmException, BadPaddingException, IllegalBlockSizeException {
        byte[] mValue = Arrays.copyOfRange(value, 3, 19);
        Cipher ecipher = Cipher.getInstance("AES/ECB/NoPadding");
        SecretKeySpec newKey = new SecretKeySpec(secretKey, "AES");
        ecipher.init(1, newKey);
        return ecipher.doFinal(mValue);
    }
}
