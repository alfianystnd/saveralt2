package id.icapps.savera.devices.nut;

import id.icapps.savera.util.C2505GB;
import java.math.BigInteger;
import java.util.AbstractMap;
import java.util.Arrays;
import java.util.Map;
import org.apache.commons.lang3.ArrayUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes6.dex */
public class NutKey {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) NutKey.class);

    public static byte[] hexStringToByteArrayNut(String encoded) {
        if (encoded.startsWith("0x")) {
            encoded = encoded.substring(2);
        }
        if (encoded.length() % 2 != 0) {
            throw new IllegalArgumentException("Input string must contain an even number of characters");
        }
        byte[] result = new byte[encoded.length() / 2];
        char[] enc = encoded.toCharArray();
        for (int i = 0; i < enc.length; i += 2) {
            result[i / 2] = (byte) Integer.parseInt(String.valueOf(enc[i]) + enc[i + 1], 16);
        }
        return result;
    }

    public static String bytesToHex2(byte[] bytes) {
        char[] hexChars = new char[bytes.length * 3];
        for (int j = 0; j < bytes.length; j++) {
            hexChars[j * 3] = C2505GB.HEX_CHARS[(bytes[j] & 255) >>> 4];
            hexChars[(j * 3) + 1] = C2505GB.HEX_CHARS[bytes[j] & 255 & 15];
            hexChars[(j * 3) + 2] = StringUtils.SPACE.toCharArray()[0];
        }
        return new String(hexChars).toLowerCase();
    }

    public static byte[] passwordGeneration(String mac, byte[] challenge, BigInteger key1, BigInteger key2) {
        BigInteger result1;
        BigInteger result2;
        if (challenge[0] != 1) {
            throw new IllegalArgumentException("Challenge must be given with the preamble");
        }
        byte[] mac_as_bytes = macAsByteArray(mac);
        byte[] correct_challenge = new byte[challenge.length - 1];
        System.arraycopy(challenge, 1, correct_challenge, 0, challenge.length - 1);
        ArrayUtils.reverse(correct_challenge);
        BigInteger c = new BigInteger(1, mac_as_bytes).add(new BigInteger(1, correct_challenge));
        BigInteger max64 = BigInteger.ONE.add(BigInteger.ONE).pow(64).subtract(BigInteger.ONE);
        BigInteger tmp1 = key2.xor(max64);
        if (c.compareTo(tmp1) > 0) {
            result1 = c.add(key1).subtract(tmp1);
        } else {
            result1 = key1;
        }
        if (key2.remainder(BigInteger.ONE.add(BigInteger.ONE)).compareTo(BigInteger.ONE) == 0) {
            result2 = key2.add(c);
        } else {
            BigInteger result22 = BigInteger.ONE;
            result2 = key2.multiply(result22.add(BigInteger.ONE)).add(c);
        }
        return byteArraysConcatReverseWithPad(result1.toByteArray(), result2.toByteArray());
    }

    public static Map.Entry<BigInteger, BigInteger> reversePasswordGeneration(byte[] challenge, byte[] response, String deviceMac) {
        byte[] original1 = new byte[8];
        byte[] original2 = new byte[8];
        if (response[0] != 2) {
            throw new IllegalArgumentException("Response always begins with 0x02");
        }
        byte[] cleanResponse = new byte[16];
        System.arraycopy(response, 1, cleanResponse, 0, cleanResponse.length);
        byte[] cleanChall = new byte[4];
        System.arraycopy(challenge, 1, cleanChall, 0, cleanChall.length);
        byteArraysDeConcatReverseWithPad(cleanResponse, original1, original2);
        BigInteger a = new BigInteger(1, macAsByteArray(deviceMac));
        byte[] cleanChallTmp = (byte[]) cleanChall.clone();
        ArrayUtils.reverse(cleanChallTmp);
        BigInteger b = new BigInteger(1, cleanChallTmp);
        BigInteger c = a.add(b);
        BigInteger max64 = BigInteger.ONE.add(BigInteger.ONE).pow(64).subtract(BigInteger.ONE);
        BigInteger key1a = new BigInteger(1, original1);
        BigInteger key2a = new BigInteger(1, original2).subtract(c);
        BigInteger key2b = new BigInteger(1, original2).multiply(BigInteger.ONE.add(BigInteger.ONE)).subtract(c);
        byte[] key1a2aresult = passwordGeneration(deviceMac, challenge, key1a, key2a);
        LOG.debug("Result1a2a:02 %s\n", bytesToHex2(key1a2aresult));
        if (Arrays.equals(key1a2aresult, cleanResponse)) {
            LOG.debug("Found key1a & key2a are correct, DONE!");
            return new AbstractMap.SimpleEntry(key1a, key2a);
        }
        byte[] key1a2bresult = passwordGeneration(deviceMac, challenge, key1a, key2b);
        LOG.debug("Result1a2b:02 %s\n", bytesToHex2(key1a2bresult));
        if (Arrays.equals(key1a2bresult, cleanResponse)) {
            LOG.debug("Found key1a & key2b are correct, DONE!");
            return new AbstractMap.SimpleEntry(key1a, key2b);
        }
        BigInteger key1b2a = c.add(key2a.xor(max64)).add(new BigInteger(1, original1));
        byte[] key1b2aresult = passwordGeneration(deviceMac, challenge, key1b2a, key2a);
        LOG.debug("Result1b2a:02 %s\n", bytesToHex2(key1b2aresult));
        if (Arrays.equals(key1b2aresult, cleanResponse)) {
            LOG.debug("Found key1b2a & key2b are correct, DONE!");
            return new AbstractMap.SimpleEntry(key1b2a, key2b);
        }
        BigInteger key1b2b = c.add(key2b.xor(max64)).add(new BigInteger(1, original1));
        byte[] key1b2bresult = passwordGeneration(deviceMac, challenge, key1b2b, key2b);
        LOG.debug("Result1b2b:02 %s\n", bytesToHex2(key1b2bresult));
        if (Arrays.equals(key1b2bresult, cleanResponse)) {
            LOG.debug("Found key1b2b & key2b are correct, DONE!");
            return new AbstractMap.SimpleEntry(key1b2b, key2b);
        }
        LOG.warn("Input might be incorrect, a correct key was not found");
        return null;
    }

    public static byte[] macAsByteArray(String address) {
        return hexStringToByteArrayNut(address.replace(":", ""));
    }

    public static byte[] byteArraysConcatReverseWithPad(byte[] arr1, byte[] arr2) {
        byte[] result = new byte[16];
        for (int i = 0; i < Math.min(arr2.length, 8); i++) {
            result[(7 - (8 - Math.min(arr2.length, 8))) - i] = arr2[Math.max(arr2.length - 8, 0) + i];
        }
        for (int i2 = 0; i2 < Math.min(arr1.length, 8); i2++) {
            result[(15 - (8 - Math.min(arr1.length, 8))) - i2] = arr1[Math.max(arr1.length - 8, 0) + i2];
        }
        return result;
    }

    public static void byteArraysDeConcatReverseWithPad(byte[] input, byte[] dest1, byte[] dest2) {
        if (input.length != 16) {
            throw new IllegalArgumentException("Input must be 16 bytes!");
        }
        for (int i = 0; i < 8; i++) {
            dest2[7 - i] = input[i];
        }
        for (int i2 = 8; i2 < 16; i2++) {
            dest1[15 - i2] = input[i2];
        }
    }
}
