package id.icapps.savera.service.devices.huami.zeppos.services;

import id.icapps.savera.service.btle.BLETypeConversions;
import id.icapps.savera.service.devices.huami.zeppos.AbstractZeppOsService;
import id.icapps.savera.service.devices.huami.zeppos.ZeppOsSupport;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes9.dex */
public class ZeppOsAgpsService extends AbstractZeppOsService {
    private static final byte CMD_UPDATE_FINISH_RESPONSE = 7;
    private static final byte CMD_UPDATE_PROGRESS_RESPONSE = 6;
    private static final byte CMD_UPDATE_START_REQUEST = 5;
    private static final byte CMD_UPDATE_START_UPLOAD_REQUEST = 3;
    private static final byte CMD_UPDATE_START_UPLOAD_RESPONSE = 4;
    private static final short ENDPOINT = 66;
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) ZeppOsAgpsService.class);
    private Callback mCallback;

    /* loaded from: classes9.dex */
    public interface Callback {
        void onAgpsProgressResponse(int i, int i2);

        void onAgpsUpdateFinishResponse(boolean z);

        void onAgpsUploadStartResponse(boolean z);
    }

    public ZeppOsAgpsService(ZeppOsSupport support) {
        super(support, false);
        this.mCallback = null;
    }

    @Override // id.icapps.savera.service.devices.huami.zeppos.AbstractZeppOsService
    public short getEndpoint() {
        return ENDPOINT;
    }

    @Override // id.icapps.savera.service.devices.huami.zeppos.AbstractZeppOsService
    public void handlePayload(byte[] payload) {
        switch (payload[0]) {
            case 4:
                byte uploadStatus = payload[1];
                LOG.info("Got agps start upload status = {}", Byte.valueOf(uploadStatus));
                if (this.mCallback != null) {
                    this.mCallback.onAgpsUploadStartResponse(uploadStatus == 1);
                    return;
                }
                return;
            case 5:
            default:
                LOG.warn("Unexpected agps byte {}", String.format("0x%02x", Byte.valueOf(payload[0])));
                return;
            case 6:
                int size = BLETypeConversions.toUint32(payload, 1);
                int progress = BLETypeConversions.toUint32(payload, 5);
                LOG.info("Got agps progress = {}/{}", Integer.valueOf(progress), Integer.valueOf(size));
                if (this.mCallback != null) {
                    this.mCallback.onAgpsProgressResponse(size, progress);
                    return;
                }
                return;
            case 7:
                byte finishStatus = payload[1];
                LOG.info("Got agps update finish status = {}", Byte.valueOf(finishStatus));
                if (this.mCallback != null) {
                    this.mCallback.onAgpsUpdateFinishResponse(finishStatus == 1);
                    return;
                }
                return;
        }
    }

    public void startUpload(int size) {
        ByteBuffer buf = ByteBuffer.allocate(5).order(ByteOrder.LITTLE_ENDIAN).put((byte) 3).putInt(size);
        write("start upload request", buf.array());
    }

    public void startUpdate() {
        write("start update request", (byte) 5);
    }

    public void setCallback(Callback callback) {
        this.mCallback = callback;
    }
}
