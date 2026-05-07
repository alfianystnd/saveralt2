package id.icapps.savera.devices.huawei;

import com.bumptech.glide.load.Key;
import id.icapps.savera.devices.colmi.ColmiR0xConstants;
import id.icapps.savera.devices.hplus.HPlusConstants;
import id.icapps.savera.devices.huawei.packets.P2P;
import id.icapps.savera.devices.makibeshr3.MakibesHR3Constants;
import id.icapps.savera.devices.pebble.PebbleColor;
import id.icapps.savera.devices.zetime.ZeTimeConstants;
import id.icapps.savera.service.devices.sony.headphones.protocol.Message;
import id.icapps.savera.util.C2505GB;
import id.icapps.savera.util.CryptoUtils;
import java.io.UnsupportedEncodingException;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.InvalidAlgorithmParameterException;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.spec.InvalidKeySpecException;
import java.util.Arrays;
import javax.crypto.BadPaddingException;
import javax.crypto.IllegalBlockSizeException;
import javax.crypto.NoSuchPaddingException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes15.dex */
public class HuaweiCrypto {
    public static final long ENCRYPTION_COUNTER_MAX = -1;
    protected byte authAlgo;
    protected byte authMode;
    protected int authVersion;
    protected int deviceSupportType;
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) HuaweiCrypto.class);
    public static final byte[] SECRET_KEY_1_v1 = {ZeTimeConstants.CMD_PREAMBLE, MakibesHR3Constants.CMD_SET_SEDENTARY_REMINDER, 106, MakibesHR3Constants.CMD_SET_PHOTOGRAPH_MODE, 109, 119, 113, P2P.f534id, 99, 108, 118, 57, HPlusConstants.DATA_STATS, 55, 56, MakibesHR3Constants.CMD_SET_PHOTOGRAPH_MODE};
    public static final byte[] SECRET_KEY_2_v1 = {98, 49, 48, 106, 103, 102, 100, 57, MakibesHR3Constants.CMD_SET_PHOTOGRAPH_MODE, 55, 118, 115, MakibesHR3Constants.CMD_SET_SEDENTARY_REMINDER, 100, ZeTimeConstants.CMD_GET_HEARTRATE_EXDATA, 57};
    public static final byte[] SECRET_KEY_1_v23 = {ZeTimeConstants.CMD_DELETE_SLEEP_DATA, ZeTimeConstants.CMD_DELETE_STEP_COUNT, -122, -4, 99, 32, 7, -86, -122, 73, HPlusConstants.CMD_SET_ALLDAY_HRM, 34, -72, 106, PebbleColor.Purple, ZeTimeConstants.CMD_AUTO_HEARTRATE};
    public static final byte[] SECRET_KEY_2_v23 = {HPlusConstants.DATA_STATS, 7, -101, PebbleColor.MidnightGreen, MakibesHR3Constants.CMD_SET_LOST_REMINDER, -120, 109, Message.MESSAGE_TRAILER, PebbleColor.SunsetOrange, ZeTimeConstants.CMD_GET_HEARTRATE_EXDATA, 55, 9, ZeTimeConstants.CMD_PREAMBLE, 34, Byte.MIN_VALUE, 0};
    public static final byte[] DIGEST_SECRET_v1 = {ZeTimeConstants.CMD_REQUEST, -5, 108, 36, 3, HPlusConstants.CMD_SET_WEATHER_STATE, PebbleColor.PictonBlue, ZeTimeConstants.CMD_DELETE_SLEEP_DATA, ColmiR0xConstants.CMD_PACKET_SIZE, 56, -119, -118, PebbleColor.MintGreen, PebbleColor.MediumAquamarine, 63, ColmiR0xConstants.CMD_MANUAL_HEART_RATE};
    public static final byte[] DIGEST_SECRET_v2 = {MakibesHR3Constants.CMD_SET_DATE_TIME, -84, PebbleColor.MediumAquamarine, -9, 106, PebbleColor.VividCerulean, 9, MakibesHR3Constants.CMD_85, MakibesHR3Constants.RPRT_REVERSE_FIND_DEVICE, -65, -27, 38, 26, -85, -51, MakibesHR3Constants.CMD_78};
    public static final byte[] DIGEST_SECRET_v3 = {-100, 39, 99, -87, PebbleColor.Green, PebbleColor.JazzberryJam, P2P.f534id, 118, 109, PebbleColor.VividViolet, -1, ZeTimeConstants.CMD_GET_HEARTRATE_EXDATA, 24, 32, 5, ZeTimeConstants.CMD_DELETE_STEP_COUNT};
    public static final byte[] MESSAGE_RESPONSE = {1, 16};
    public static final byte[] MESSAGE_CHALLENGE = {1, 0};

    /* loaded from: classes15.dex */
    public static class CryptoException extends Exception {
        CryptoException(Exception e) {
            super(e);
        }
    }

    public HuaweiCrypto(int authVersion) {
        this.authVersion = authVersion;
    }

    public HuaweiCrypto(int authVersion, byte authAlgo, int deviceSupportType, byte authMode) {
        this(authVersion);
        this.deviceSupportType = deviceSupportType;
        this.authAlgo = authAlgo;
        this.authMode = authMode;
    }

    public static byte[] generateNonce() {
        byte[] returnValue = new byte[16];
        new SecureRandom().nextBytes(returnValue);
        return returnValue;
    }

    private byte[] getDigestSecret() {
        if (this.authVersion == 1) {
            byte[] digest = (byte[]) DIGEST_SECRET_v1.clone();
            return digest;
        }
        if (this.authVersion == 2) {
            byte[] digest2 = (byte[]) DIGEST_SECRET_v2.clone();
            return digest2;
        }
        byte[] digest3 = DIGEST_SECRET_v3;
        return (byte[]) digest3.clone();
    }

    public byte[] computeDigest(byte[] message, byte[] nonce) throws NoSuchAlgorithmException, InvalidKeyException {
        byte[] digestSecret = getDigestSecret();
        byte[] msgToDigest = ByteBuffer.allocate(message.length + 16).put(digestSecret).put(message).array();
        byte[] digestStep1 = CryptoUtils.calcHmacSha256(msgToDigest, nonce);
        byte[] challenge = ByteBuffer.allocate(64).put(CryptoUtils.calcHmacSha256(digestStep1, nonce)).put(digestStep1).array();
        return challenge;
    }

    public byte[] computeDigestHiChainLite(byte[] message, byte[] key, byte[] nonce) throws NoSuchAlgorithmException, InvalidKeyException, InvalidKeySpecException, UnsupportedEncodingException {
        byte[] digestStep1;
        byte[] hashKey = CryptoUtils.digest(C2505GB.hexdump(key).getBytes(Key.STRING_CHARSET_NAME));
        byte[] digestSecret = getDigestSecret();
        for (int i = 0; i < digestSecret.length; i++) {
            digestSecret[i] = (byte) (((hashKey[i] & 255) ^ (digestSecret[i] & 255)) & 255);
        }
        byte[] msgToDigest = ByteBuffer.allocate(18).put(digestSecret).put(message).array();
        if (this.authAlgo == 1) {
            digestStep1 = CryptoUtils.pbkdf2Sha256(C2505GB.hexdump(msgToDigest), C2505GB.hexdump(nonce), 1000, 256);
        } else {
            digestStep1 = CryptoUtils.calcHmacSha256(msgToDigest, nonce);
        }
        byte[] challenge = ByteBuffer.allocate(64).put(CryptoUtils.calcHmacSha256(digestStep1, nonce)).put(digestStep1).array();
        return challenge;
    }

    public byte[] digestChallenge(byte[] secretKey, byte[] nonce) throws NoSuchAlgorithmException, InvalidKeyException, InvalidKeySpecException, UnsupportedEncodingException {
        if (this.authMode == 2) {
            if (secretKey == null) {
                return null;
            }
            if (this.authVersion == 2) {
                byte[] key = ByteBuffer.allocate(18).put(secretKey).put(MESSAGE_CHALLENGE).array();
                byte[] challenge = ByteBuffer.allocate(64).put(CryptoUtils.calcHmacSha256(key, nonce)).put(key).array();
                return challenge;
            }
            return computeDigestHiChainLite(MESSAGE_CHALLENGE, secretKey, nonce);
        }
        return computeDigest(MESSAGE_CHALLENGE, nonce);
    }

    public byte[] digestResponse(byte[] secretKey, byte[] nonce) throws NoSuchAlgorithmException, InvalidKeyException, InvalidKeySpecException, UnsupportedEncodingException {
        if (this.authMode == 2) {
            if (secretKey == null) {
                return null;
            }
            if (this.authVersion == 2) {
                byte[] key = ByteBuffer.allocate(18).put(secretKey).put(MESSAGE_RESPONSE).array();
                byte[] challenge = ByteBuffer.allocate(64).put(CryptoUtils.calcHmacSha256(key, nonce)).put(key).array();
                return challenge;
            }
            return computeDigestHiChainLite(MESSAGE_RESPONSE, secretKey, nonce);
        }
        return computeDigest(MESSAGE_RESPONSE, nonce);
    }

    public static ByteBuffer initializationVector(long counter) {
        long counter2;
        if (counter == -1) {
            counter2 = 1;
        } else {
            counter2 = counter + 1;
        }
        ByteBuffer ivCounter = ByteBuffer.allocate(16);
        ivCounter.put(generateNonce(), 0, 12);
        ivCounter.put(ByteBuffer.allocate(8).putLong(counter2).array(), 4, 4);
        ivCounter.rewind();
        return ivCounter;
    }

    public byte[] createSecretKey(String macAddress) throws NoSuchAlgorithmException {
        byte[] secret_key_1 = SECRET_KEY_1_v23;
        byte[] secret_key_2 = SECRET_KEY_2_v23;
        if (this.authVersion == 1) {
            secret_key_1 = SECRET_KEY_1_v1;
            secret_key_2 = SECRET_KEY_2_v1;
        }
        byte[] macAddressKey = (macAddress.replace(":", "") + "0000").getBytes(StandardCharsets.UTF_8);
        byte[] mixedSecretKey = new byte[16];
        for (int i = 0; i < 16; i++) {
            mixedSecretKey[i] = (byte) ((((secret_key_1[i] & 255) << 4) ^ (secret_key_2[i] & 255)) & 255);
        }
        byte[] mixedSecretKeyHash = CryptoUtils.digest(mixedSecretKey);
        byte[] finalMixedKey = new byte[16];
        for (int i2 = 0; i2 < 16; i2++) {
            finalMixedKey[i2] = (byte) ((((mixedSecretKeyHash[i2] & 255) >> 6) ^ (macAddressKey[i2] & 255)) & 255);
        }
        byte[] finalMixedKeyHash = CryptoUtils.digest(finalMixedKey);
        return Arrays.copyOfRange(finalMixedKeyHash, 0, 16);
    }

    public byte[] encryptBondingKey(byte encryptMethod, byte[] data, byte[] encryptionKey, byte[] iv) throws NoSuchAlgorithmException, InvalidAlgorithmParameterException, NoSuchPaddingException, IllegalBlockSizeException, BadPaddingException, InvalidKeyException, IllegalArgumentException {
        if (encryptMethod == 1) {
            return CryptoUtils.encryptAES_GCM_NoPad(data, encryptionKey, iv, null);
        }
        return CryptoUtils.encryptAES_CBC_Pad(data, encryptionKey, iv);
    }

    public byte[] decryptBondingKey(byte encryptMethod, byte[] data, byte[] key, byte[] iv) throws NoSuchAlgorithmException, InvalidAlgorithmParameterException, NoSuchPaddingException, IllegalBlockSizeException, BadPaddingException, InvalidKeyException, IllegalArgumentException {
        if (encryptMethod == 1) {
            return CryptoUtils.decryptAES_GCM_NoPad(data, key, iv, null);
        }
        return CryptoUtils.decryptAES_CBC_Pad(data, key, iv);
    }

    public byte[] decryptPinCode(byte encryptMethod, byte[] message, byte[] iv) throws CryptoException {
        byte[] secretKey = getDigestSecret();
        try {
            if (encryptMethod == 1) {
                return CryptoUtils.decryptAES_GCM_NoPad(message, secretKey, iv, null);
            }
            return CryptoUtils.decryptAES_CBC_Pad(message, secretKey, iv);
        } catch (Exception e) {
            throw new CryptoException(e);
        }
    }

    public static byte[] encrypt(boolean useGCM, byte[] message, byte[] key, byte[] iv) throws CryptoException {
        try {
            if (useGCM) {
                return CryptoUtils.encryptAES_GCM_NoPad(message, key, iv, null);
            }
            return CryptoUtils.encryptAES_CBC_Pad(message, key, iv);
        } catch (IllegalArgumentException | InvalidAlgorithmParameterException | InvalidKeyException | NoSuchAlgorithmException | BadPaddingException | IllegalBlockSizeException | NoSuchPaddingException e) {
            throw new CryptoException(e);
        }
    }

    public static byte[] decrypt(boolean useGCM, byte[] message, byte[] key, byte[] iv) throws CryptoException {
        try {
            if (useGCM) {
                return CryptoUtils.decryptAES_GCM_NoPad(message, key, iv, null);
            }
            return CryptoUtils.decryptAES_CBC_Pad(message, key, iv);
        } catch (IllegalArgumentException | InvalidAlgorithmParameterException | InvalidKeyException | NoSuchAlgorithmException | BadPaddingException | IllegalBlockSizeException | NoSuchPaddingException e) {
            throw new CryptoException(e);
        }
    }
}
