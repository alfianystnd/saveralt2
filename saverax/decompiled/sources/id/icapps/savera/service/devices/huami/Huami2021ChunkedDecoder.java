package id.icapps.savera.service.devices.huami;

import id.icapps.savera.util.C2505GB;
import id.icapps.savera.util.CryptoUtils;
import java.nio.ByteBuffer;
import org.apache.commons.lang3.ArrayUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes9.dex */
public class Huami2021ChunkedDecoder {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) Huami2021ChunkedDecoder.class);
    private Byte currentHandle;
    private int currentLength;
    private int currentType;
    private final boolean force2021Protocol;
    private Huami2021Handler huami2021Handler;
    private byte lastCount;
    private byte lastHandle;
    ByteBuffer reassemblyBuffer;
    private volatile byte[] sharedSessionKey;

    public Huami2021ChunkedDecoder(Huami2021Handler huami2021Handler, boolean force2021Protocol) {
        this.huami2021Handler = huami2021Handler;
        this.force2021Protocol = force2021Protocol;
    }

    public void setEncryptionParameters(byte[] sharedSessionKey) {
        this.sharedSessionKey = sharedSessionKey;
    }

    public void setHuami2021Handler(Huami2021Handler huami2021Handler) {
        this.huami2021Handler = huami2021Handler;
    }

    public byte getLastHandle() {
        return this.lastHandle;
    }

    public byte getLastCount() {
        return this.lastCount;
    }

    public boolean decode(byte[] data) {
        int i;
        int i2 = 0 + 1;
        if (data[0] != 3) {
            LOG.warn("Ignoring non-chunked payload");
            return false;
        }
        int i3 = i2 + 1;
        byte flags = data[i2];
        boolean encrypted = (flags & 8) == 8;
        boolean firstChunk = (flags & 1) == 1;
        boolean lastChunk = (flags & 2) == 2;
        boolean needsAck = (flags & 4) == 4;
        if (this.force2021Protocol) {
            i3++;
        }
        int i4 = i3 + 1;
        byte handle = data[i3];
        if (this.currentHandle != null && this.currentHandle.byteValue() != handle) {
            LOG.warn("ignoring handle {}, expected {}", Byte.valueOf(handle), this.currentHandle);
            return false;
        }
        this.lastHandle = handle;
        int i5 = i4 + 1;
        this.lastCount = data[i4];
        if (!firstChunk) {
            i = i5;
        } else {
            int i6 = i5 + 1;
            int i7 = i6 + 1;
            int i8 = (data[i5] & 255) | ((data[i6] & 255) << 8);
            int i9 = i7 + 1;
            int i10 = i9 + 1;
            int full_length = i8 | ((data[i7] & 255) << 16) | ((data[i9] & 255) << 24);
            this.currentLength = full_length;
            if (encrypted) {
                int encrypted_length = full_length + 8;
                int overflow = encrypted_length % 16;
                if (overflow > 0) {
                    encrypted_length += 16 - overflow;
                }
                full_length = encrypted_length;
            }
            this.reassemblyBuffer = ByteBuffer.allocate(full_length);
            int i11 = i10 + 1;
            this.currentType = ((data[i11] & 255) << 8) | (data[i10] & 255);
            this.currentHandle = Byte.valueOf(handle);
            i = i11 + 1;
        }
        this.reassemblyBuffer.put(data, i, data.length - i);
        if (lastChunk) {
            byte[] buf = this.reassemblyBuffer.array();
            if (encrypted) {
                if (this.sharedSessionKey == null) {
                    LOG.warn("Got encrypted message, but there's no shared session key");
                    this.currentHandle = null;
                    this.currentType = 0;
                    return false;
                }
                byte[] messagekey = new byte[16];
                int j = 0;
                for (int i12 = 16; j < i12; i12 = 16) {
                    messagekey[j] = (byte) (this.sharedSessionKey[j] ^ handle);
                    j++;
                }
                try {
                    buf = ArrayUtils.subarray(CryptoUtils.decryptAES(buf, messagekey), 0, this.currentLength);
                } catch (Exception e) {
                    LOG.warn("error decrypting " + e);
                    this.currentHandle = null;
                    this.currentType = 0;
                    return false;
                }
            }
            LOG.debug("{} data {}: {}", encrypted ? "Decrypted" : "Plaintext", String.format("0x%04x", Integer.valueOf(this.currentType)), C2505GB.hexdump(buf));
            try {
                this.huami2021Handler.handle2021Payload((short) this.currentType, buf);
            } catch (Exception e2) {
                LOG.error("Failed to handle payload", (Throwable) e2);
            }
            this.currentHandle = null;
            this.currentType = 0;
        }
        return needsAck;
    }
}
