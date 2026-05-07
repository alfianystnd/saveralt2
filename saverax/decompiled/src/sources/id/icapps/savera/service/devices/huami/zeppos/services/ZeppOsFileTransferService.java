package id.icapps.savera.service.devices.huami.zeppos.services;

import id.icapps.savera.devices.huami.HuamiService;
import id.icapps.savera.service.btle.BLETypeConversions;
import id.icapps.savera.service.btle.TransactionBuilder;
import id.icapps.savera.service.devices.huami.zeppos.AbstractZeppOsService;
import id.icapps.savera.service.devices.huami.zeppos.ZeppOsSupport;
import id.icapps.savera.util.CheckSums;
import id.icapps.savera.util.StringUtils;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.zip.DataFormatException;
import java.util.zip.Inflater;
import org.apache.commons.lang3.ArrayUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes9.dex */
public class ZeppOsFileTransferService extends AbstractZeppOsService {
    private static final byte CMD_CAPABILITIES_REQUEST = 1;
    private static final byte CMD_CAPABILITIES_RESPONSE = 2;
    private static final byte CMD_DATA_ACK = 17;
    private static final byte CMD_DATA_SEND = 16;
    private static final byte CMD_DATA_V3_ACK = 19;
    private static final byte CMD_DATA_V3_SEND = 18;
    private static final byte CMD_TRANSFER_REQUEST = 3;
    private static final byte CMD_TRANSFER_RESPONSE = 4;
    private static final short ENDPOINT = 13;
    private static final byte FLAG_CRC = 4;
    private static final byte FLAG_FIRST_CHUNK = 1;
    private static final byte FLAG_LAST_CHUNK = 2;
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) ZeppOsFileTransferService.class);
    private int mChunkSize;
    private final Map<Byte, FileTransferRequest> mSessionRequests;
    private int mVersion;

    /* loaded from: classes9.dex */
    public interface Callback {
        void onFileDownloadFinish(String str, String str2, byte[] bArr);

        void onFileUploadFinish(boolean z);

        void onFileUploadProgress(int i);
    }

    public ZeppOsFileTransferService(ZeppOsSupport support) {
        super(support, false);
        this.mSessionRequests = new HashMap();
        this.mVersion = -1;
        this.mChunkSize = -1;
    }

    @Override // id.icapps.savera.service.devices.huami.zeppos.AbstractZeppOsService
    public short getEndpoint() {
        return (short) 13;
    }

    @Override // id.icapps.savera.service.devices.huami.zeppos.AbstractZeppOsService
    public void handlePayload(byte[] payload) {
        switch (payload[0]) {
            case 2:
                this.mVersion = payload[1] & 255;
                if (this.mVersion != 1 && this.mVersion != 2 && this.mVersion != 3) {
                    LOG.error("Unsupported file transfer service version: {}", Integer.valueOf(this.mVersion));
                    return;
                }
                this.mChunkSize = BLETypeConversions.toUint16(payload, 2);
                LOG.info("Got file transfer service: version={}, chunkSize={}", Integer.valueOf(this.mVersion), Integer.valueOf(this.mChunkSize));
                if (this.mVersion == 3) {
                    TransactionBuilder builder = getSupport().createTransactionBuilder("enable file transfer v3 notifications");
                    builder.notify(getSupport().getCharacteristic(HuamiService.UUID_CHARACTERISTIC_ZEPP_OS_FILE_TRANSFER_V3), true);
                    builder.queue(getSupport().getQueue());
                    return;
                }
                return;
            case 3:
                handleFileTransferRequest(payload);
                return;
            case 4:
                byte session = payload[1];
                byte status = payload[2];
                int existingProgress = BLETypeConversions.toUint32(payload, 3);
                LOG.info("Band acknowledged file transfer request: session={}, status={}, existingProgress={}", Byte.valueOf(session), Byte.valueOf(status), Integer.valueOf(existingProgress));
                if (status != 0) {
                    LOG.error("Unexpected status from band for session {}, aborting", Byte.valueOf(session));
                    onUploadFinish(session, false);
                    return;
                }
                if (existingProgress != 0) {
                    LOG.info("Updating existing progress for session {} to {}", Byte.valueOf(session), Integer.valueOf(existingProgress));
                    FileTransferRequest request = this.mSessionRequests.get(Byte.valueOf(session));
                    if (request == null) {
                        LOG.error("No request found for session {}", Byte.valueOf(session));
                        return;
                    }
                    request.setProgress(existingProgress);
                }
                sendNextQueuedData(session);
                return;
            case 16:
                handleFileTransferData(payload);
                return;
            case 17:
                byte session2 = payload[1];
                byte status2 = payload[2];
                LOG.info("Band acknowledged file transfer data: session={}, status={}", Byte.valueOf(session2), Byte.valueOf(status2));
                if (status2 != 0) {
                    LOG.error("Unexpected status from band, aborting session {}", Byte.valueOf(session2));
                    onUploadFinish(session2, false);
                    return;
                } else {
                    sendNextQueuedData(session2);
                    return;
                }
            default:
                LOG.warn("Unexpected file transfer byte {}", String.format("0x%02x", Byte.valueOf(payload[0])));
                return;
        }
    }

    @Override // id.icapps.savera.service.devices.huami.zeppos.AbstractZeppOsService
    public void initialize(TransactionBuilder builder) {
        requestCapability(builder);
    }

    public void requestCapability(TransactionBuilder builder) {
        write(builder, new byte[]{1});
    }

    private void handleFileTransferRequest(byte[] payload) {
        boolean compressed;
        int pos = 1 + 1;
        byte session = payload[1];
        String url = StringUtils.untilNullTerminator(payload, pos);
        if (url == null) {
            LOG.error("Unable to parse url from transfer request");
            return;
        }
        int pos2 = pos + url.length() + 1;
        String filename = StringUtils.untilNullTerminator(payload, pos2);
        if (filename == null) {
            LOG.error("Unable to parse filename from transfer request");
            return;
        }
        int pos3 = pos2 + filename.length() + 1;
        int length = BLETypeConversions.toUint32(payload, pos3);
        int pos4 = pos3 + 4;
        int crc32 = BLETypeConversions.toUint32(payload, pos4);
        int pos5 = pos4 + 4;
        if (pos5 < payload.length) {
            Boolean compressedBoolean = booleanFromByte(payload[pos5]);
            if (compressedBoolean == null) {
                LOG.warn("Unknown compression type {}", Byte.valueOf(payload[pos5]));
                return;
            } else {
                boolean compressed2 = compressedBoolean.booleanValue();
                compressed = compressed2;
            }
        } else {
            compressed = false;
        }
        LOG.info("Got transfer request: session={}, url={}, filename={}, length={}, compressed={}", Byte.valueOf(session), url, filename, Integer.valueOf(length), Boolean.valueOf(compressed));
        FileTransferRequest request = new FileTransferRequest(url, filename, new byte[length], compressed, getSupport());
        request.setCrc32(crc32);
        if (this.mVersion < 3) {
            ByteBuffer buf = ByteBuffer.allocate(7).order(ByteOrder.LITTLE_ENDIAN);
            buf.order(ByteOrder.LITTLE_ENDIAN);
            buf.put((byte) 4);
            buf.put(session);
            buf.put((byte) 0);
            buf.putInt(0);
            write("send file transfer response", buf.array());
            this.mSessionRequests.put(Byte.valueOf(session), request);
            return;
        }
        LOG.error("Receiving files on V3 is not implemented");
    }

    private void handleFileTransferData(byte[] payload) {
        byte[] data;
        ByteBuffer buf = ByteBuffer.wrap(payload).order(ByteOrder.LITTLE_ENDIAN);
        buf.get();
        byte flags = buf.get();
        boolean firstPacket = flags == 1;
        boolean lastPacket = flags == 2;
        byte session = buf.get();
        byte index = buf.get();
        if ((flags & 1) != 0) {
            buf.getInt();
        }
        short size = buf.getShort();
        FileTransferRequest request = this.mSessionRequests.get(Byte.valueOf(session));
        if (request == null) {
            LOG.error("No request found for session {}", Byte.valueOf(session));
            return;
        }
        if (index == request.index) {
            if (firstPacket && request.getProgress() != 0) {
                LOG.warn("Got first packet, but progress is {}", Integer.valueOf(request.getProgress()));
                return;
            }
            buf.get(request.getBytes(), request.getProgress(), size);
            request.setIndex((byte) (index + 1));
            request.setProgress(request.getProgress() + size);
            LOG.debug("Got data for session={}, progress={}/{}", Byte.valueOf(session), Integer.valueOf(request.getProgress()), Integer.valueOf(request.getSize()));
            write("ack file data", new byte[]{17, session, 0});
            if (lastPacket) {
                this.mSessionRequests.remove(Byte.valueOf(session));
                if (request.isCompressed()) {
                    data = decompress(request.getBytes());
                    if (data == null) {
                        LOG.error("Failed to decompress bytes for session={}", Byte.valueOf(session));
                        return;
                    }
                } else {
                    data = request.getBytes();
                }
                int checksum = CheckSums.getCRC32(data);
                if (checksum != request.getCrc32()) {
                    LOG.warn("Checksum mismatch: expected {}, got {}", Integer.valueOf(request.getCrc32()), Integer.valueOf(checksum));
                    return;
                } else {
                    request.getCallback().onFileDownloadFinish(request.getUrl(), request.getFilename(), data);
                    return;
                }
            }
            return;
        }
        LOG.warn("Unexpected index {}, expected {}", Byte.valueOf(index), Byte.valueOf(request.index));
    }

    public static byte[] decompress(byte[] data) {
        Inflater inflater = new Inflater();
        byte[] output = new byte[data.length];
        inflater.setInput(data);
        try {
            try {
                inflater.inflate(output);
                return output;
            } catch (DataFormatException e) {
                LOG.error("Failed to decompress data", (Throwable) e);
                inflater.end();
                return null;
            }
        } finally {
            inflater.end();
        }
    }

    public void sendFile(String url, String filename, byte[] bytes, Callback callback) {
        if (this.mChunkSize < 0) {
            LOG.error("Service not initialized, refusing to send {}", url);
            callback.onFileUploadFinish(false);
            return;
        }
        LOG.info("Sending {} bytes to {}", Integer.valueOf(bytes.length), url);
        FileTransferRequest request = new FileTransferRequest(url, filename, bytes, false, callback);
        if (this.mVersion == 3 && !this.mSessionRequests.isEmpty()) {
            LOG.error("File transfer v3 only supports single session, not sending file");
            callback.onFileUploadFinish(false);
            return;
        }
        byte session = (byte) this.mSessionRequests.size();
        while (this.mSessionRequests.containsKey(Byte.valueOf(session))) {
            session = (byte) (session + 1);
        }
        int payloadSize = url.length() + 2 + 1 + filename.length() + 1 + 4 + 4;
        if (this.mVersion == 3) {
            payloadSize += 2;
        }
        ByteBuffer buf = ByteBuffer.allocate(payloadSize);
        buf.order(ByteOrder.LITTLE_ENDIAN);
        buf.put((byte) 3);
        buf.put(session);
        buf.put(url.getBytes(StandardCharsets.UTF_8));
        buf.put((byte) 0);
        buf.put(filename.getBytes(StandardCharsets.UTF_8));
        buf.put((byte) 0);
        buf.putInt(bytes.length);
        buf.putInt(request.getCrc32());
        if (this.mVersion == 3) {
            buf.put((byte) 0);
            buf.put((byte) 0);
        }
        write("send file upload request", buf.array());
        this.mSessionRequests.put(Byte.valueOf(session), request);
    }

    private void sendNextQueuedData(byte session) {
        FileTransferRequest request = this.mSessionRequests.get(Byte.valueOf(session));
        if (request == null) {
            LOG.error("No request found for session {}", Byte.valueOf(session));
            return;
        }
        if (request.getProgress() >= request.getSize()) {
            LOG.info("Sending {} finished", request.getUrl());
            onUploadFinish(session, true);
            return;
        }
        LOG.debug("Sending file data for session={}, progress={}, index={}", Byte.valueOf(session), Integer.valueOf(request.getProgress()), Byte.valueOf(request.getIndex()));
        if (this.mVersion < 3) {
            writeChunkV1(request, session);
        } else if (session != 0) {
            LOG.error("Sending non-zero session on v3 is not supported, got session={}", Byte.valueOf(session));
            this.mSessionRequests.remove(Byte.valueOf(session));
        } else {
            writeChunkV3(request);
        }
    }

    private void writeChunkV1(FileTransferRequest request, byte session) {
        ByteBuffer buf = ByteBuffer.allocate(this.mChunkSize + 10);
        buf.order(ByteOrder.LITTLE_ENDIAN);
        buf.put((byte) 16);
        byte flags = 0;
        if (request.getProgress() == 0) {
            flags = (byte) (0 | 1);
        }
        if (request.getProgress() + this.mChunkSize >= request.getSize()) {
            flags = (byte) (flags | 2);
        }
        buf.put(flags);
        buf.put(session);
        buf.put(request.getIndex());
        if ((flags & 1) > 0) {
            buf.put((byte) 0);
            buf.put((byte) 0);
            buf.put((byte) 0);
            buf.put((byte) 0);
        }
        byte[] payload = ArrayUtils.subarray(request.getBytes(), request.getProgress(), request.getProgress() + this.mChunkSize);
        buf.putShort((short) payload.length);
        buf.put(payload);
        request.setProgress(request.getProgress() + payload.length);
        request.setIndex((byte) (request.getIndex() + 1));
        request.getCallback().onFileUploadProgress(request.getProgress());
        write("send file data", buf.array());
    }

    private void writeChunkV3(FileTransferRequest request) {
        byte[] chunk = ArrayUtils.subarray(request.getBytes(), request.getProgress(), request.getProgress() + this.mChunkSize);
        byte flags = 0;
        if (request.getProgress() == 0) {
            flags = (byte) (0 | 1);
        }
        if (request.getProgress() + this.mChunkSize >= request.getSize()) {
            flags = (byte) (flags | 2);
        }
        int partSize = getSupport().getMTU() - 3;
        ByteBuffer buf = ByteBuffer.allocate(chunk.length + 5);
        buf.order(ByteOrder.LITTLE_ENDIAN);
        buf.put((byte) 18);
        buf.put(flags);
        buf.put(request.getIndex());
        buf.putShort((short) chunk.length);
        buf.put(chunk);
        byte[] payload = buf.array();
        TransactionBuilder builder = getSupport().createTransactionBuilder("send chunk v3");
        for (int i = 0; i < payload.length; i += partSize) {
            byte[] part = ArrayUtils.subarray(payload, i, i + partSize);
            builder.write(getSupport().getCharacteristic(HuamiService.UUID_CHARACTERISTIC_ZEPP_OS_FILE_TRANSFER_V3), part);
        }
        builder.queue(getSupport().getQueue());
        request.setProgress(request.getProgress() + chunk.length);
        request.setIndex((byte) (request.getIndex() + 1));
        request.getCallback().onFileUploadProgress(request.getProgress());
    }

    private void onUploadFinish(byte session, boolean success) {
        FileTransferRequest request = this.mSessionRequests.get(Byte.valueOf(session));
        if (request == null) {
            LOG.error("No request found for session {}", Byte.valueOf(session));
        } else {
            this.mSessionRequests.remove(Byte.valueOf(session));
            request.getCallback().onFileUploadFinish(success);
        }
    }

    public void onCharacteristicChanged(byte[] value) {
        if (value[0] != 19) {
            LOG.error("Got non-ack on file transfer characteristic");
            return;
        }
        byte status = value[1];
        byte chunkIndex = value[2];
        byte unk1 = value[3];
        LOG.info("Band acknowledged file transfer data: session={}, status={}, chunkIndex={}, unk1={}", (byte) 0, Byte.valueOf(status), Byte.valueOf(chunkIndex), Byte.valueOf(unk1));
        FileTransferRequest request = this.mSessionRequests.get((byte) 0);
        if (request == null) {
            LOG.error("No request found for v3 session {}", (Object) (byte) 0);
            return;
        }
        if (status == 0) {
            if (request.getIndex() - 1 != chunkIndex) {
                LOG.error("Got ack for unexpected chunk index {}, expected {}", Byte.valueOf(chunkIndex), Integer.valueOf(request.getIndex() - 1));
                onUploadFinish((byte) 0, false);
                return;
            } else {
                sendNextQueuedData((byte) 0);
                return;
            }
        }
        LOG.error("Unexpected status from band, aborting session {}", (Object) (byte) 0);
        onUploadFinish((byte) 0, false);
    }

    /* loaded from: classes9.dex */
    public static class FileTransferRequest {
        private final byte[] bytes;
        private final Callback callback;
        private final boolean compressed;
        private int crc32;
        private final String filename;
        private final String url;
        private int progress = 0;
        private byte index = 0;

        public FileTransferRequest(String url, String filename, byte[] bytes, boolean compressed, Callback callback) {
            this.url = url;
            this.filename = filename;
            this.bytes = bytes;
            this.compressed = compressed;
            this.callback = callback;
            this.crc32 = CheckSums.getCRC32(bytes);
        }

        public String getUrl() {
            return this.url;
        }

        public String getFilename() {
            return this.filename;
        }

        public byte[] getBytes() {
            return this.bytes;
        }

        public int getSize() {
            return this.bytes.length;
        }

        public boolean isCompressed() {
            return this.compressed;
        }

        public Callback getCallback() {
            return this.callback;
        }

        public int getProgress() {
            return this.progress;
        }

        public void setProgress(int progress) {
            this.progress = progress;
        }

        public byte getIndex() {
            return this.index;
        }

        public void setIndex(byte index) {
            this.index = index;
        }

        public int getCrc32() {
            return this.crc32;
        }

        public void setCrc32(int crc32) {
            this.crc32 = crc32;
        }
    }
}
