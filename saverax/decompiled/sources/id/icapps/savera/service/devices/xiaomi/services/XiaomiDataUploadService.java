package id.icapps.savera.service.devices.xiaomi.services;

import com.google.protobuf.ByteString;
import id.icapps.savera.proto.xiaomi.XiaomiProto;
import id.icapps.savera.service.btle.BLETypeConversions;
import id.icapps.savera.service.devices.xiaomi.XiaomiCharacteristic;
import id.icapps.savera.service.devices.xiaomi.XiaomiSupport;
import id.icapps.savera.util.CheckSums;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import p010j$.util.Objects;

/* loaded from: classes6.dex */
public class XiaomiDataUploadService extends AbstractXiaomiService {
    public static final int CMD_UPLOAD_START = 0;
    public static final int COMMAND_TYPE = 22;
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) XiaomiDataUploadService.class);
    public static final byte TYPE_FIRMWARE = 32;
    public static final byte TYPE_NOTIFICATION_ICON = 50;
    public static final byte TYPE_WATCHFACE = 16;
    private Callback callback;
    private int chunkSize;
    private byte[] currentBytes;
    private byte currentType;

    /* loaded from: classes6.dex */
    public interface Callback {
        void onUploadFinish(boolean z);

        void onUploadProgress(int i);
    }

    public XiaomiDataUploadService(XiaomiSupport support) {
        super(support);
    }

    @Override // id.icapps.savera.service.devices.xiaomi.services.AbstractXiaomiService
    public void handleCommand(XiaomiProto.Command cmd) {
        switch (cmd.getSubtype()) {
            case 0:
                XiaomiProto.DataUploadAck dataUploadAck = cmd.getDataUpload().getDataUploadAck();
                LOG.debug("Got upload start, unknown2={}, resumePosition={}", Integer.valueOf(dataUploadAck.getUnknown2()), Integer.valueOf(dataUploadAck.getResumePosition()));
                if (dataUploadAck.getUnknown2() != 0 || dataUploadAck.getResumePosition() != 0) {
                    LOG.warn("Unexpected response");
                    onUploadFinish(false);
                    return;
                }
                if (dataUploadAck.hasChunkSize()) {
                    this.chunkSize = dataUploadAck.getChunkSize();
                } else {
                    this.chunkSize = 2048;
                }
                LOG.debug("Using chunk size of {} bytes", Integer.valueOf(this.chunkSize));
                doUpload(this.currentType, this.currentBytes);
                return;
            default:
                LOG.warn("Unknown data upload command {}", Integer.valueOf(cmd.getSubtype()));
                return;
        }
    }

    public void setCallback(Callback callback) {
        if (callback != null && this.currentBytes != null) {
            LOG.warn("Already uploading {} for another callback, refusing new callback", Byte.valueOf(this.currentType));
        } else {
            this.callback = callback;
        }
    }

    public void requestUpload(byte type, byte[] bytes) {
        if (this.currentBytes != null) {
            LOG.warn("Already uploading {}, refusing upload of {}", Byte.valueOf(this.currentType), Byte.valueOf(type));
            return;
        }
        LOG.debug("Requesting upload for {} bytes of type {}", Integer.valueOf(bytes.length), Byte.valueOf(type));
        this.currentType = type;
        this.currentBytes = bytes;
        getSupport().sendCommand("request upload", XiaomiProto.Command.newBuilder().setType(22).setSubtype(0).setDataUpload(XiaomiProto.DataUpload.newBuilder().setDataUploadRequest(XiaomiProto.DataUploadRequest.newBuilder().setType(type).setMd5Sum(ByteString.copyFrom((byte[]) Objects.requireNonNull(CheckSums.md5(bytes)))).setSize(bytes.length))).build());
    }

    private void doUpload(short type, byte[] bytes) {
        LOG.debug("Doing upload for {} bytes of type {}", Integer.valueOf(bytes.length), Short.valueOf(type));
        ByteBuffer buf1 = ByteBuffer.allocate(bytes.length + 22).order(ByteOrder.LITTLE_ENDIAN);
        byte[] md5 = CheckSums.md5(bytes);
        int i = 0;
        if (md5 == null) {
            onUploadFinish(false);
            return;
        }
        buf1.put((byte) 0);
        buf1.put((byte) type);
        buf1.put(md5);
        buf1.putInt(bytes.length);
        buf1.put(bytes);
        int i2 = 4;
        ByteBuffer buf2 = ByteBuffer.allocate(buf1.capacity() + 4).order(ByteOrder.LITTLE_ENDIAN);
        buf2.put(buf1.array());
        buf2.putInt(CheckSums.getCRC32(buf1.array()));
        byte[] payload = buf2.array();
        int partSize = this.chunkSize - 4;
        final int totalParts = (int) Math.ceil(payload.length / partSize);
        int i3 = 0;
        while (i3 * partSize < payload.length) {
            final int currentPart = i3 + 1;
            int startIndex = i3 * partSize;
            int endIndex = Math.min(currentPart * partSize, payload.length);
            Logger logger = LOG;
            Integer valueOf = Integer.valueOf(currentPart);
            Integer valueOf2 = Integer.valueOf(totalParts);
            Integer valueOf3 = Integer.valueOf(startIndex);
            Integer valueOf4 = Integer.valueOf(endIndex);
            Object[] objArr = new Object[i2];
            objArr[i] = valueOf;
            objArr[1] = valueOf2;
            objArr[2] = valueOf3;
            objArr[3] = valueOf4;
            logger.debug("Uploading part {} of {}, from {} to {}", objArr);
            byte[] chunkToSend = new byte[(endIndex + 4) - startIndex];
            BLETypeConversions.writeUint16(chunkToSend, i, totalParts);
            BLETypeConversions.writeUint16(chunkToSend, 2, currentPart);
            System.arraycopy(payload, startIndex, chunkToSend, 4, endIndex - startIndex);
            getSupport().getConnectionSpecificSupport().sendDataChunk("upload part " + currentPart + " of " + totalParts, chunkToSend, new XiaomiCharacteristic.SendCallback() { // from class: id.icapps.savera.service.devices.xiaomi.services.XiaomiDataUploadService.1
                @Override // id.icapps.savera.service.devices.xiaomi.XiaomiCharacteristic.SendCallback
                public void onSend() {
                    int progressPercent = Math.round((currentPart * 100.0f) / totalParts);
                    XiaomiDataUploadService.LOG.debug("Data upload progress: {}/{} parts sent ({}% done)", Integer.valueOf(currentPart), Integer.valueOf(totalParts), Integer.valueOf(progressPercent));
                    if (currentPart >= totalParts) {
                        XiaomiDataUploadService.this.onUploadFinish(true);
                    } else if (XiaomiDataUploadService.this.callback != null) {
                        XiaomiDataUploadService.this.callback.onUploadProgress(progressPercent);
                    }
                }

                @Override // id.icapps.savera.service.devices.xiaomi.XiaomiCharacteristic.SendCallback
                public void onNack() {
                    XiaomiDataUploadService.LOG.warn("NACK received while uploading part {}/{}", Integer.valueOf(currentPart), Integer.valueOf(totalParts));
                }
            });
            i3++;
            i = 0;
            i2 = 4;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onUploadFinish(boolean success) {
        this.currentType = (byte) 0;
        this.currentBytes = null;
        if (this.callback != null) {
            this.callback.onUploadFinish(success);
        }
    }
}
