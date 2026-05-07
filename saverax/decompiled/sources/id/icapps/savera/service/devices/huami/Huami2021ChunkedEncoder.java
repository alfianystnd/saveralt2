package id.icapps.savera.service.devices.huami;

import android.bluetooth.BluetoothGattCharacteristic;
import id.icapps.savera.service.btle.TransactionBuilder;
import id.icapps.savera.util.CheckSums;
import id.icapps.savera.util.CryptoUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes9.dex */
public class Huami2021ChunkedEncoder {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) Huami2021ChunkedEncoder.class);
    private final BluetoothGattCharacteristic characteristicChunked2021Write;
    private volatile int encryptedSequenceNr;
    private final boolean force2021Protocol;
    private volatile int mMTU;
    private volatile byte[] sharedSessionKey;
    private byte writeHandle;

    public Huami2021ChunkedEncoder(BluetoothGattCharacteristic characteristicChunked2021Write, boolean force2021Protocol, int mMTU) {
        this.mMTU = 23;
        this.characteristicChunked2021Write = characteristicChunked2021Write;
        this.force2021Protocol = force2021Protocol;
        this.mMTU = mMTU;
    }

    public synchronized void setEncryptionParameters(int encryptedSequenceNr, byte[] sharedSessionKey) {
        this.encryptedSequenceNr = encryptedSequenceNr;
        this.sharedSessionKey = sharedSessionKey;
    }

    public synchronized void setMTU(int mMTU) {
        this.mMTU = mMTU;
    }

    public synchronized void write(TransactionBuilder builder, short type, byte[] data, boolean extended_flags, boolean encrypt) {
        int remaining;
        byte[] data2;
        if (encrypt) {
            if (this.sharedSessionKey == null) {
                LOG.error("Can't encrypt without the shared session key");
                return;
            }
        }
        this.writeHandle = (byte) (this.writeHandle + 1);
        int remaining2 = data.length;
        int length = data.length;
        byte count = 0;
        int header_size = 10;
        if (extended_flags) {
            header_size = 10 + 1;
        }
        if (extended_flags && encrypt) {
            byte[] messagekey = new byte[16];
            for (int i = 0; i < 16; i++) {
                messagekey[i] = (byte) (this.sharedSessionKey[i] ^ this.writeHandle);
            }
            int encrypted_length = length + 8;
            int overflow = encrypted_length % 16;
            if (overflow > 0) {
                encrypted_length += 16 - overflow;
            }
            byte[] encryptable_payload = new byte[encrypted_length];
            System.arraycopy(data, 0, encryptable_payload, 0, length);
            encryptable_payload[length] = (byte) (this.encryptedSequenceNr & 255);
            encryptable_payload[length + 1] = (byte) ((this.encryptedSequenceNr >> 8) & 255);
            encryptable_payload[length + 2] = (byte) ((this.encryptedSequenceNr >> 16) & 255);
            encryptable_payload[length + 3] = (byte) ((this.encryptedSequenceNr >> 24) & 255);
            this.encryptedSequenceNr++;
            int checksum = CheckSums.getCRC32(encryptable_payload, 0, length + 4);
            encryptable_payload[length + 4] = (byte) (checksum & 255);
            encryptable_payload[length + 5] = (byte) ((checksum >> 8) & 255);
            encryptable_payload[length + 6] = (byte) ((checksum >> 16) & 255);
            encryptable_payload[length + 7] = (byte) ((checksum >> 24) & 255);
            remaining = encrypted_length;
            try {
                data2 = CryptoUtils.encryptAES(encryptable_payload, messagekey);
            } catch (Exception e) {
                LOG.error("error while encrypting", (Throwable) e);
                return;
            }
        } else {
            remaining = remaining2;
            data2 = data;
        }
        while (remaining > 0) {
            int MAX_CHUNKLENGTH = (this.mMTU - 3) - header_size;
            int copybytes = Math.min(remaining, MAX_CHUNKLENGTH);
            byte[] chunk = new byte[copybytes + header_size];
            byte flags = 0;
            if (encrypt) {
                flags = (byte) (0 | 8);
            }
            if (count == 0) {
                flags = (byte) (flags | 1);
                int i2 = 4;
                if (extended_flags) {
                    i2 = 4 + 1;
                }
                int i3 = i2 + 1;
                chunk[i2] = (byte) (length & 255);
                int i4 = i3 + 1;
                chunk[i3] = (byte) ((length >> 8) & 255);
                int i5 = i4 + 1;
                chunk[i4] = (byte) ((length >> 16) & 255);
                int i6 = i5 + 1;
                chunk[i5] = (byte) ((length >> 24) & 255);
                chunk[i6] = (byte) (type & 255);
                chunk[i6 + 1] = (byte) ((type >> 8) & 255);
            }
            if (remaining <= MAX_CHUNKLENGTH) {
                flags = (byte) (flags | 6);
            }
            chunk[0] = 3;
            chunk[1] = flags;
            if (!extended_flags) {
                chunk[2] = this.writeHandle;
                chunk[3] = count;
            } else {
                chunk[2] = 0;
                chunk[3] = this.writeHandle;
                chunk[4] = count;
            }
            System.arraycopy(data2, data2.length - remaining, chunk, header_size, copybytes);
            builder.write(this.characteristicChunked2021Write, chunk);
            remaining -= copybytes;
            header_size = 4;
            if (extended_flags) {
                header_size = 4 + 1;
            }
            count = (byte) (count + 1);
        }
    }
}
