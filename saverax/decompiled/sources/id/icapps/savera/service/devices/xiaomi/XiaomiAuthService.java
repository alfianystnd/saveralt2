package id.icapps.savera.service.devices.xiaomi;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Build;
import com.google.protobuf.ByteString;
import id.icapps.savera.C1661R;
import id.icapps.savera.GBApplication;
import id.icapps.savera.activities.devicesettings.DeviceSettingsPreferenceConst;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.proto.xiaomi.XiaomiProto;
import id.icapps.savera.service.devices.xiaomi.services.AbstractXiaomiService;
import id.icapps.savera.util.C2505GB;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.security.GeneralSecurityException;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Arrays;
import java.util.Locale;
import javax.crypto.Cipher;
import javax.crypto.Mac;
import javax.crypto.SecretKey;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import org.apache.commons.lang3.ArrayUtils;
import org.apache.commons.lang3.StringUtils;
import org.bouncycastle.shaded.crypto.CryptoException;
import org.bouncycastle.shaded.crypto.engines.AESEngine;
import org.bouncycastle.shaded.crypto.modes.CCMBlockCipher;
import org.bouncycastle.shaded.crypto.params.AEADParameters;
import org.bouncycastle.shaded.crypto.params.KeyParameter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes12.dex */
public class XiaomiAuthService extends AbstractXiaomiService {
    public static final int CMD_AUTH = 27;
    public static final int CMD_NONCE = 26;
    public static final int CMD_SEND_USERID = 5;
    public static final int COMMAND_TYPE = 1;
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) XiaomiAuthService.class);
    private boolean checkDecryptionMac;
    private final byte[] decryptionKey;
    private final byte[] decryptionNonce;
    private boolean encryptionInitialized;
    private final byte[] encryptionKey;
    private final byte[] encryptionNonce;
    private final byte[] nonce;
    private final byte[] secretKey;

    public XiaomiAuthService(XiaomiSupport support) {
        super(support);
        this.encryptionInitialized = false;
        this.checkDecryptionMac = true;
        this.secretKey = new byte[16];
        this.nonce = new byte[16];
        this.encryptionKey = new byte[16];
        this.decryptionKey = new byte[16];
        this.encryptionNonce = new byte[4];
        this.decryptionNonce = new byte[4];
    }

    public boolean isEncryptionInitialized() {
        return this.encryptionInitialized;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void startEncryptedHandshake() {
        this.encryptionInitialized = false;
        System.arraycopy(getSecretKey(getSupport().getDevice()), 0, this.secretKey, 0, 16);
        new SecureRandom().nextBytes(this.nonce);
        getSupport().sendCommand("auth step 1", buildNonceCommand(this.nonce));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void startClearTextHandshake() {
        XiaomiProto.Auth auth = XiaomiProto.Auth.newBuilder().setUserId(getUserId(getSupport().getDevice())).build();
        XiaomiProto.Command command = XiaomiProto.Command.newBuilder().setType(1).setSubtype(5).setAuth(auth).build();
        getSupport().sendCommand("auth step 1", command);
    }

    @Override // id.icapps.savera.service.devices.xiaomi.services.AbstractXiaomiService
    public void setContext(Context context) {
        super.setContext(context);
        this.checkDecryptionMac = getCoordinator().checkDecryptionMac();
    }

    @Override // id.icapps.savera.service.devices.xiaomi.services.AbstractXiaomiService
    public void handleCommand(XiaomiProto.Command cmd) {
        if (cmd.getType() != 1) {
            throw new IllegalArgumentException("Not an auth command");
        }
        switch (cmd.getSubtype()) {
            case 5:
            case 27:
                if (cmd.getSubtype() == 27 || cmd.getAuth().getStatus() == 1) {
                    this.encryptionInitialized = cmd.getSubtype() == 27;
                    LOG.info("Authenticated, further communications are {}", this.encryptionInitialized ? "encrypted" : "in plaintext");
                    getSupport().getDevice().setState(GBDevice.State.INITIALIZED);
                    getSupport().getDevice().sendDeviceUpdateIntent(getSupport().getContext(), GBDevice.DeviceUpdateSubject.DEVICE_STATE);
                    getSupport().onAuthSuccess();
                    return;
                }
                LOG.warn("Authentication failed, subtype={}, status={}", Integer.valueOf(cmd.getSubtype()), Integer.valueOf(cmd.getStatus()));
                C2505GB.toast(getSupport().getContext(), C1661R.string.authentication_failed_check_key, 1, 2);
                GBDevice device = getSupport().getDevice();
                if (device != null) {
                    GBApplication.deviceService(device).disconnect();
                    return;
                }
                return;
            case 26:
                LOG.debug("Got watch nonce");
                XiaomiProto.Command command = handleWatchNonce(cmd.getAuth().getWatchNonce());
                if (command == null) {
                    C2505GB.toast(getSupport().getContext(), C1661R.string.authentication_failed_check_key, 1, 2);
                    LOG.error("handleWatchNonce returned null, disconnecting");
                    GBDevice device2 = getSupport().getDevice();
                    if (device2 != null) {
                        GBApplication.deviceService(device2).disconnect();
                        return;
                    }
                    return;
                }
                getSupport().sendCommand("auth step 2", command);
                return;
            default:
                LOG.warn("Unknown auth payload subtype {}", Integer.valueOf(cmd.getSubtype()));
                return;
        }
    }

    public byte[] encrypt(byte[] arr, int i) {
        ByteBuffer packetNonce = ByteBuffer.allocate(12).order(ByteOrder.LITTLE_ENDIAN).put(this.encryptionNonce).putInt(0).putInt(i);
        try {
            return encrypt(this.encryptionKey, packetNonce.array(), arr);
        } catch (CryptoException e) {
            throw new RuntimeException("failed to encrypt", e);
        }
    }

    public byte[] decrypt(byte[] arr) {
        ByteBuffer packetNonce = ByteBuffer.allocate(12).order(ByteOrder.LITTLE_ENDIAN);
        packetNonce.put(this.decryptionNonce);
        packetNonce.putInt(0);
        packetNonce.putInt(0);
        try {
            return decrypt(this.decryptionKey, packetNonce.array(), arr, this.checkDecryptionMac);
        } catch (CryptoException e) {
            throw new RuntimeException("failed to decrypt", e);
        }
    }

    private XiaomiProto.Command handleWatchNonce(XiaomiProto.WatchNonce watchNonce) {
        byte[] step2hmac = computeAuthStep3Hmac(this.secretKey, this.nonce, watchNonce.getNonce().toByteArray());
        System.arraycopy(step2hmac, 0, this.decryptionKey, 0, 16);
        System.arraycopy(step2hmac, 16, this.encryptionKey, 0, 16);
        System.arraycopy(step2hmac, 32, this.decryptionNonce, 0, 4);
        System.arraycopy(step2hmac, 36, this.encryptionNonce, 0, 4);
        LOG.debug("decryptionKey: {}", C2505GB.hexdump(this.decryptionKey));
        LOG.debug("encryptionKey: {}", C2505GB.hexdump(this.encryptionKey));
        LOG.debug("decryptionNonce: {}", C2505GB.hexdump(this.decryptionNonce));
        LOG.debug("encryptionNonce: {}", C2505GB.hexdump(this.encryptionNonce));
        byte[] decryptionConfirmation = hmacSHA256(this.decryptionKey, ArrayUtils.addAll(watchNonce.getNonce().toByteArray(), this.nonce));
        if (!Arrays.equals(decryptionConfirmation, watchNonce.getHmac().toByteArray())) {
            LOG.warn("Watch hmac mismatch");
            return null;
        }
        XiaomiProto.AuthDeviceInfo authDeviceInfo = XiaomiProto.AuthDeviceInfo.newBuilder().setUnknown1(0).setPhoneApiLevel(Build.VERSION.SDK_INT).setPhoneName(Build.MODEL).setUnknown3(224).setRegion(Locale.getDefault().getLanguage().substring(0, 2).toUpperCase(Locale.ROOT)).build();
        byte[] encryptedNonces = hmacSHA256(this.encryptionKey, ArrayUtils.addAll(this.nonce, watchNonce.getNonce().toByteArray()));
        byte[] encryptedDeviceInfo = encrypt(authDeviceInfo.toByteArray(), 0);
        XiaomiProto.AuthStep3 authStep3 = XiaomiProto.AuthStep3.newBuilder().setEncryptedNonces(ByteString.copyFrom(encryptedNonces)).setEncryptedDeviceInfo(ByteString.copyFrom(encryptedDeviceInfo)).build();
        XiaomiProto.Command.Builder cmd = XiaomiProto.Command.newBuilder();
        cmd.setType(1);
        cmd.setSubtype(27);
        XiaomiProto.Auth.Builder auth = XiaomiProto.Auth.newBuilder();
        auth.setAuthStep3(authStep3);
        return cmd.setAuth(auth.build()).build();
    }

    public static XiaomiProto.Command buildNonceCommand(byte[] nonce) {
        XiaomiProto.PhoneNonce.Builder phoneNonce = XiaomiProto.PhoneNonce.newBuilder();
        phoneNonce.setNonce(ByteString.copyFrom(nonce));
        XiaomiProto.Auth.Builder auth = XiaomiProto.Auth.newBuilder();
        auth.setPhoneNonce(phoneNonce.build());
        XiaomiProto.Command.Builder command = XiaomiProto.Command.newBuilder();
        command.setType(1);
        command.setSubtype(26);
        command.setAuth(auth.build());
        return command.build();
    }

    public static byte[] computeAuthStep3Hmac(byte[] secretKey, byte[] phoneNonce, byte[] watchNonce) {
        byte[] miwearAuthBytes = "miwear-auth".getBytes();
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(ArrayUtils.addAll(phoneNonce, watchNonce), "HmacSHA256"));
            byte[] hmacKeyBytes = mac.doFinal(secretKey);
            SecretKeySpec key = new SecretKeySpec(hmacKeyBytes, "HmacSHA256");
            mac.init(key);
            byte[] output = new byte[64];
            byte[] tmp = new byte[0];
            byte b = 1;
            int i = 0;
            while (i < output.length) {
                mac.update(tmp);
                mac.update(miwearAuthBytes);
                mac.update(b);
                tmp = mac.doFinal();
                int j = 0;
                while (j < tmp.length && i < output.length) {
                    output[i] = tmp[j];
                    j++;
                    i++;
                }
                int j2 = b + 1;
                b = (byte) j2;
            }
            return output;
        } catch (InvalidKeyException | NoSuchAlgorithmException e) {
            throw new IllegalStateException("Failed to initialize hmac for auth step 2", e);
        }
    }

    protected static byte[] getSecretKey(GBDevice device) {
        byte[] srcBytes;
        byte[] authKeyBytes = new byte[16];
        SharedPreferences sharedPrefs = GBApplication.getDeviceSpecificSharedPrefs(device.getAddress());
        String authKey = sharedPrefs.getString(DeviceSettingsPreferenceConst.PREF_AUTH_KEY, "").trim();
        if (StringUtils.isNotBlank(authKey)) {
            if (authKey.length() == 34 && authKey.startsWith("0x")) {
                srcBytes = C2505GB.hexStringToByteArray(authKey.trim().substring(2));
            } else {
                srcBytes = C2505GB.hexStringToByteArray(authKey.trim());
            }
            System.arraycopy(srcBytes, 0, authKeyBytes, 0, Math.min(srcBytes.length, 16));
        }
        return authKeyBytes;
    }

    protected static String getUserId(GBDevice device) {
        SharedPreferences sharedPrefs = GBApplication.getDeviceSpecificSharedPrefs(device.getAddress());
        String authKey = sharedPrefs.getString(DeviceSettingsPreferenceConst.PREF_AUTH_KEY, null);
        if (StringUtils.isNotBlank(authKey)) {
            return authKey;
        }
        return "0000000000";
    }

    protected static byte[] hmacSHA256(byte[] key, byte[] input) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(key, "HmacSHA256"));
            return mac.doFinal(input);
        } catch (Exception e) {
            throw new RuntimeException("Failed to hmac", e);
        }
    }

    public static byte[] encrypt(byte[] key, byte[] nonce, byte[] payload) throws CryptoException {
        CCMBlockCipher cipher = createBlockCipher(true, new SecretKeySpec(key, "AES"), 32, nonce);
        byte[] out = new byte[cipher.getOutputSize(payload.length)];
        int outBytes = cipher.processBytes(payload, 0, payload.length, out, 0);
        cipher.doFinal(out, outBytes);
        return out;
    }

    public static byte[] decrypt(byte[] key, byte[] nonce, byte[] encryptedPayload, boolean checkMac) throws CryptoException {
        int macSizeBits = checkMac ? 32 : 0;
        int actualEncryptedLength = encryptedPayload.length;
        if (!checkMac) {
            actualEncryptedLength -= 4;
        }
        CCMBlockCipher cipher = createBlockCipher(false, new SecretKeySpec(key, "AES"), macSizeBits, nonce);
        byte[] decrypted = new byte[cipher.getOutputSize(actualEncryptedLength)];
        cipher.doFinal(decrypted, cipher.processBytes(encryptedPayload, 0, actualEncryptedLength, decrypted, 0));
        return decrypted;
    }

    public static CCMBlockCipher createBlockCipher(boolean forEncrypt, SecretKey secretKey, int macSizeBits, byte[] nonce) {
        AESEngine aesFastEngine = new AESEngine();
        aesFastEngine.init(forEncrypt, new KeyParameter(secretKey.getEncoded()));
        CCMBlockCipher blockCipher = new CCMBlockCipher(aesFastEngine);
        blockCipher.init(forEncrypt, new AEADParameters(new KeyParameter(secretKey.getEncoded()), macSizeBits, nonce, null));
        return blockCipher;
    }

    public byte[] encryptV2(byte[] message) {
        try {
            return ctrCrypt(1, this.encryptionKey, this.encryptionKey, message);
        } catch (GeneralSecurityException ex) {
            throw new RuntimeException("failed to encrypt message", ex);
        }
    }

    public byte[] decryptV2(byte[] ciphertext) {
        try {
            return ctrCrypt(2, this.decryptionKey, this.decryptionKey, ciphertext);
        } catch (GeneralSecurityException ex) {
            throw new RuntimeException("failed to decrypt message", ex);
        }
    }

    public byte[] ctrCrypt(int op, byte[] key, byte[] iv, byte[] message) throws GeneralSecurityException {
        Cipher cipher = Cipher.getInstance("AES/CTR/NoPadding");
        cipher.init(op, new SecretKeySpec(key, "AES"), new IvParameterSpec(iv));
        return cipher.doFinal(message);
    }
}
