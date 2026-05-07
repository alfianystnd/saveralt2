package id.icapps.savera.devices.huawei;

import id.icapps.savera.devices.huawei.HuaweiConstants;
import id.icapps.savera.devices.huawei.HuaweiCrypto;
import id.icapps.savera.devices.huawei.HuaweiPacket;
import id.icapps.savera.util.StringUtils;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import p010j$.util.Objects;

/* loaded from: classes15.dex */
public class HuaweiTLV {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) HuaweiTLV.class);
    protected List<TLV> valueMap = new ArrayList();

    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        HuaweiTLV huaweiTLV = (HuaweiTLV) o;
        return Objects.equals(this.valueMap, huaweiTLV.valueMap);
    }

    /* loaded from: classes15.dex */
    public static class TLV {
        private final byte tag;
        private final byte[] value;

        public TLV(byte tag, byte[] value) {
            this.tag = tag;
            this.value = value;
        }

        public byte getTag() {
            return this.tag;
        }

        public byte[] getValue() {
            return this.value;
        }

        public int length() {
            return VarInt.getVarIntSize(this.value.length) + 1 + this.value.length;
        }

        public byte[] serialize() {
            return ByteBuffer.allocate(length()).put(this.tag).put(VarInt.putVarIntValue(this.value.length)).put(this.value).array();
        }

        public String toString() {
            return "{tag: " + Integer.toHexString(this.tag & 255) + " - Value: " + StringUtils.bytesToHex(this.value) + "} - ";
        }

        public boolean equals(Object o) {
            if (this == o) {
                return true;
            }
            if (o == null || getClass() != o.getClass()) {
                return false;
            }
            TLV tlv = (TLV) o;
            return this.tag == tlv.tag && Arrays.equals(this.value, tlv.value);
        }
    }

    public int length() {
        int length = 0;
        for (TLV tlv : this.valueMap) {
            length += tlv.length();
        }
        return length;
    }

    public HuaweiTLV parse(byte[] buffer, int offset, int length) {
        if (buffer == null) {
            return null;
        }
        int parsed = 0;
        while (parsed < length) {
            byte tag = buffer[offset + parsed];
            int parsed2 = parsed + 1;
            if (parsed2 == length && tag == 0) {
                break;
            }
            VarInt varInt = new VarInt(buffer, offset + parsed2);
            int size = varInt.dValue;
            int parsed3 = parsed2 + varInt.size;
            byte[] value = new byte[size];
            System.arraycopy(buffer, offset + parsed3, value, 0, size);
            put(tag, value);
            parsed = parsed3 + size;
        }
        LOG.debug("Parsed TLV: " + this);
        return this;
    }

    public HuaweiTLV parse(byte[] buffer) {
        if (buffer == null) {
            return null;
        }
        return parse(buffer, 0, buffer.length);
    }

    public byte[] serialize() {
        int length = length();
        if (length == 0) {
            return new byte[0];
        }
        ByteBuffer buffer = ByteBuffer.allocate(length);
        for (TLV entry : this.valueMap) {
            buffer.put(entry.serialize());
        }
        LOG.debug("Serialized TLV: " + this);
        return buffer.array();
    }

    public HuaweiTLV put(int tag) {
        byte[] value = new byte[0];
        this.valueMap.add(new TLV((byte) tag, value));
        return this;
    }

    public HuaweiTLV put(int tag, byte[] value) {
        if (value == null) {
            return this;
        }
        this.valueMap.add(new TLV((byte) tag, value));
        return this;
    }

    public HuaweiTLV put(int tag, byte value) {
        return put(tag, new byte[]{value});
    }

    public HuaweiTLV put(int i, boolean z) {
        return put(i, new byte[]{z ? (byte) 1 : (byte) 0});
    }

    public HuaweiTLV put(int tag, Long value) {
        return put(tag, ByteBuffer.allocate(8).putLong(value.longValue()).array());
    }

    public HuaweiTLV put(int tag, Double value) {
        return put(tag, ByteBuffer.allocate(8).order(ByteOrder.LITTLE_ENDIAN).putDouble(value.doubleValue()).array());
    }

    public HuaweiTLV put(int tag, int value) {
        return put(tag, ByteBuffer.allocate(4).putInt(value).array());
    }

    public HuaweiTLV put(int tag, short value) {
        return put(tag, ByteBuffer.allocate(2).putShort(value).array());
    }

    public HuaweiTLV put(int tag, String value) {
        if (value == null) {
            return this;
        }
        return put(tag, value.getBytes(StandardCharsets.UTF_8));
    }

    public HuaweiTLV put(int tag, HuaweiTLV value) {
        if (value == null) {
            return this;
        }
        return put(tag, value.serialize());
    }

    public List<TLV> get() {
        return this.valueMap;
    }

    public byte[] getBytes(int tag) throws HuaweiPacket.MissingTagException {
        for (TLV item : this.valueMap) {
            if (item.getTag() == ((byte) tag)) {
                return item.getValue();
            }
        }
        throw new HuaweiPacket.MissingTagException(tag);
    }

    public Byte getByte(int tag) throws HuaweiPacket.MissingTagException {
        return Byte.valueOf(getBytes(tag)[0]);
    }

    public Boolean getBoolean(int tag) throws HuaweiPacket.MissingTagException {
        return Boolean.valueOf(getBytes(tag)[0] == 1);
    }

    public Integer getInteger(int tag) throws HuaweiPacket.MissingTagException {
        return Integer.valueOf(ByteBuffer.wrap(getBytes(tag)).getInt());
    }

    public Integer getInteger(int tag, Integer defaultResult) {
        try {
            return getInteger(tag);
        } catch (HuaweiPacket.MissingTagException e) {
            return defaultResult;
        }
    }

    public Short getShort(int tag) throws HuaweiPacket.MissingTagException {
        return Short.valueOf(ByteBuffer.wrap(getBytes(tag)).getShort());
    }

    public String getString(int tag) throws HuaweiPacket.MissingTagException {
        return new String(getBytes(tag), StandardCharsets.UTF_8);
    }

    public HuaweiTLV getObject(int tag) throws HuaweiPacket.MissingTagException {
        byte[] bytes = getBytes(tag);
        return new HuaweiTLV().parse(bytes, 0, bytes.length);
    }

    public List<HuaweiTLV> getObjects(int tag) {
        List<HuaweiTLV> returnValue = new ArrayList<>();
        for (TLV tlv : this.valueMap) {
            if (tlv.getTag() == ((byte) tag)) {
                returnValue.add(new HuaweiTLV().parse(tlv.getValue()));
            }
        }
        return returnValue;
    }

    public boolean contains(int tag) {
        for (TLV item : this.valueMap) {
            if (item.getTag() == ((byte) tag)) {
                return true;
            }
        }
        return false;
    }

    public byte[] remove(int tag) {
        TLV foundItem = null;
        for (TLV item : this.valueMap) {
            if (item.getTag() == ((byte) tag)) {
                foundItem = item;
            }
        }
        if (foundItem != null) {
            this.valueMap.remove(foundItem);
            return foundItem.getValue();
        }
        return null;
    }

    public String toString() {
        if (this.valueMap.isEmpty()) {
            return "Empty";
        }
        StringBuilder msg = new StringBuilder();
        for (TLV entry : this.valueMap) {
            msg.append(entry.toString());
        }
        return msg.substring(0, msg.length() - 3);
    }

    public static HuaweiTLV encryptRaw(HuaweiPacket.ParamsProvider paramsProvider, byte[] data) throws HuaweiCrypto.CryptoException {
        byte[] key = paramsProvider.getSecretKey();
        byte[] nonce = paramsProvider.getIv();
        byte[] encryptedTLV = HuaweiCrypto.encrypt(paramsProvider.getEncryptMethod() == 1 || paramsProvider.getDeviceSupportType() == 4, data, key, nonce);
        return new HuaweiTLV().put(124, (byte) 1).put(HuaweiConstants.CryptoTags.initVector, nonce).put(HuaweiConstants.CryptoTags.cipherText, encryptedTLV);
    }

    public HuaweiTLV encrypt(HuaweiPacket.ParamsProvider paramsProvider) throws HuaweiCrypto.CryptoException {
        byte[] serializedTLV = serialize();
        return encryptRaw(paramsProvider, serializedTLV);
    }

    public byte[] decryptRaw(HuaweiPacket.ParamsProvider paramsProvider) throws HuaweiCrypto.CryptoException, HuaweiPacket.MissingTagException {
        byte[] key = paramsProvider.getSecretKey();
        boolean z = true;
        if (paramsProvider.getEncryptMethod() != 1 && paramsProvider.getDeviceSupportType() != 4) {
            z = false;
        }
        return HuaweiCrypto.decrypt(z, getBytes(HuaweiConstants.CryptoTags.cipherText), key, getBytes(HuaweiConstants.CryptoTags.initVector));
    }

    public void decrypt(HuaweiPacket.ParamsProvider paramsProvider) throws HuaweiCrypto.CryptoException, HuaweiPacket.MissingTagException {
        byte[] decryptedTLV = decryptRaw(paramsProvider);
        this.valueMap = new ArrayList();
        parse(decryptedTLV);
    }
}
