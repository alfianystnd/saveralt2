package id.icapps.savera.service.devices.cmfwatchpro;

import android.bluetooth.BluetoothGattCharacteristic;
import id.icapps.savera.devices.zetime.ZeTimeConstants;
import id.icapps.savera.service.btle.BLETypeConversions;
import id.icapps.savera.service.btle.TransactionBuilder;
import id.icapps.savera.util.C2505GB;
import id.icapps.savera.util.CryptoUtils;
import java.io.ByteArrayOutputStream;
import java.lang.reflect.Array;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.security.GeneralSecurityException;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.zip.CRC32;
import org.apache.commons.lang3.ArrayUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes6.dex */
public class CmfCharacteristic {
    private static final byte[] AES_IV = {80, 81, 82, ZeTimeConstants.CMD_DELETE_STEP_COUNT, ZeTimeConstants.CMD_GET_STEP_COUNT, ZeTimeConstants.CMD_DELETE_SLEEP_DATA, ZeTimeConstants.CMD_GET_SLEEP_DATA, 87, ZeTimeConstants.CMD_CALORIES_TYPE, ZeTimeConstants.CMD_GET_HEARTRATE_EXDATA, 98, 99, 100, 101, 102, 90};
    private static final byte PAYLOAD_HEADER = -11;
    private final BluetoothGattCharacteristic bluetoothGattCharacteristic;
    private final UUID characteristicUUID;
    private final Handler handler;
    private byte[] sessionKey;
    private final Logger LOG = LoggerFactory.getLogger((Class<?>) CmfCharacteristic.class);
    private int mtu = 247;
    private final Map<CmfCommand, ChunkBuffer> chunkBuffers = new HashMap();

    /* loaded from: classes6.dex */
    public interface Handler {
        void onCommand(CmfCommand cmfCommand, byte[] bArr);
    }

    public CmfCharacteristic(BluetoothGattCharacteristic bluetoothGattCharacteristic, Handler handler) {
        this.bluetoothGattCharacteristic = bluetoothGattCharacteristic;
        this.characteristicUUID = bluetoothGattCharacteristic.getUuid();
        this.handler = handler;
    }

    public UUID getCharacteristicUUID() {
        return this.characteristicUUID;
    }

    public void setSessionKey(byte[] sessionKey) {
        this.sessionKey = sessionKey;
    }

    public void setMtu(int mtu) {
        this.mtu = mtu;
    }

    public void sendCommand(TransactionBuilder builder, CmfCommand cmd, byte[] payload) {
        byte[][] chunks;
        boolean encrypted = shouldEncrypt(cmd);
        if (encrypted) {
            chunks = makeChunksEncrypted(payload);
        } else {
            chunks = makeChunksPlaintext(payload);
        }
        if (chunks == null) {
            return;
        }
        this.LOG.debug("Send command: cmd={}{}", cmd, payload.length > 0 ? " payload=" + C2505GB.hexdump(payload) : "");
        for (int i = 0; i < chunks.length; i++) {
            byte[] chunk = chunks[i];
            ByteBuffer buf = ByteBuffer.allocate(chunk.length + 11).order(ByteOrder.BIG_ENDIAN);
            buf.put((byte) -11);
            buf.putShort((short) chunk.length);
            buf.putShort((short) cmd.getCmd1());
            buf.putShort((short) chunks.length);
            buf.putShort((short) (i + 1));
            buf.putShort((short) cmd.getCmd2());
            buf.put(chunk);
            builder.write(this.bluetoothGattCharacteristic, buf.array());
        }
    }

    private byte[][] makeChunksPlaintext(byte[] payload) {
        int chunkSize = this.mtu - 20;
        int numChunks = (int) Math.ceil(payload.length / chunkSize);
        byte[][] chunks = new byte[numChunks];
        CRC32 crc = new CRC32();
        for (int i = 0; i < numChunks; i++) {
            int startIdx = i * chunkSize;
            int endIdx = Math.min(startIdx + chunkSize, payload.length);
            byte[] chunk = ArrayUtils.subarray(payload, startIdx, endIdx);
            crc.reset();
            crc.update(chunk, 0, chunk.length);
            chunks[i] = ArrayUtils.addAll(chunk, BLETypeConversions.fromUint32((int) crc.getValue()));
        }
        return chunks;
    }

    private byte[][] makeChunksEncrypted(byte[] payload) {
        if (payload.length == 0) {
            return (byte[][]) Array.newInstance((Class<?>) Byte.TYPE, 1, 0);
        }
        int maxEncryptedPayloadSize = ((this.mtu - 11) / 16) * 16;
        int maxPayloadSize = (maxEncryptedPayloadSize - 4) - 1;
        int numChunks = (int) Math.ceil(payload.length / maxPayloadSize);
        byte[][] chunks = new byte[numChunks];
        if (numChunks != 1) {
            this.LOG.debug("Splitting payload into {} chunks of {} bytes", Integer.valueOf(numChunks), Integer.valueOf(maxPayloadSize));
        }
        CRC32 crc = new CRC32();
        for (int i = 0; i < numChunks; i++) {
            int startIdx = i * maxPayloadSize;
            int endIdx = Math.min(startIdx + maxPayloadSize, payload.length);
            byte[] chunk = ArrayUtils.subarray(payload, startIdx, endIdx);
            crc.reset();
            crc.update(chunk, 0, chunk.length);
            byte[] payloadToEncrypt = ArrayUtils.addAll(chunk, BLETypeConversions.fromUint32((int) crc.getValue()));
            try {
                chunks[i] = CryptoUtils.encryptAES_CBC_Pad(payloadToEncrypt, this.sessionKey, AES_IV);
            } catch (GeneralSecurityException e) {
                this.LOG.error("Failed to encrypt chunk", (Throwable) e);
                return null;
            }
        }
        return chunks;
    }

    private boolean shouldEncrypt(CmfCommand cmd) {
        switch (cmd) {
            case AUTH_PAIR_REQUEST:
            case AUTH_PAIR_REPLY:
            case DATA_CHUNK_WRITE_AGPS:
            case DATA_CHUNK_WRITE_WATCHFACE:
                return false;
            default:
                return true;
        }
    }

    /* JADX WARN: Can't wrap try/catch for region: R(8:8|(4:(3:10|11|(1:13)(3:14|15|16))|82|83|(2:85|(2:87|88)(1:90))(2:91|16))|76|77|78|79|80|81) */
    /* JADX WARN: Code restructure failed: missing block: B:94:0x00fb, code lost:
    
        r0 = e;
     */
    /* JADX WARN: Code restructure failed: missing block: B:97:0x00fe, code lost:
    
        r0 = e;
     */
    /* JADX WARN: Removed duplicated region for block: B:70:0x0136  */
    /* JADX WARN: Removed duplicated region for block: B:73:0x0140  */
    /* JADX WARN: Removed duplicated region for block: B:75:? A[RETURN, SYNTHETIC] */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    public void onCharacteristicChanged(byte[] r26) {
        /*
            Method dump skipped, instructions count: 646
            To view this dump add '--comments-level debug' option
        */
        throw new UnsupportedOperationException("Method not decompiled: id.icapps.savera.service.devices.cmfwatchpro.CmfCharacteristic.onCharacteristicChanged(byte[]):void");
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: classes6.dex */
    public static class ChunkBuffer {
        private final ByteArrayOutputStream baos;
        private int expectedChunk;

        private ChunkBuffer() {
            this.expectedChunk = 1;
            this.baos = new ByteArrayOutputStream();
        }
    }
}
