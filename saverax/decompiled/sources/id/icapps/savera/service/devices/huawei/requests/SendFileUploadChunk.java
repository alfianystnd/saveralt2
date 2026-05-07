package id.icapps.savera.service.devices.huawei.requests;

import id.icapps.savera.devices.huawei.HuaweiPacket;
import id.icapps.savera.devices.huawei.packets.FileUpload;
import id.icapps.savera.service.devices.huawei.HuaweiSupportProvider;
import id.icapps.savera.service.devices.huawei.HuaweiUploadManager;
import id.icapps.savera.service.devices.huawei.requests.Request;
import java.util.List;

/* loaded from: classes10.dex */
public class SendFileUploadChunk extends Request {
    HuaweiUploadManager huaweiUploadManager;

    public SendFileUploadChunk(HuaweiSupportProvider support, HuaweiUploadManager watchfaceManager) {
        super(support);
        this.huaweiUploadManager = watchfaceManager;
        this.serviceId = (byte) 40;
        this.commandId = (byte) 6;
        this.addToResponse = false;
    }

    @Override // id.icapps.savera.service.devices.huawei.requests.Request
    protected List<byte[]> createRequest() throws Request.RequestCreationException {
        try {
            return new FileUpload.FileNextChunkSend(this.paramsProvider).serializeFileChunk(this.huaweiUploadManager.getFileUploadInfo().getCurrentChunk(), this.huaweiUploadManager.getFileUploadInfo().getCurrentUploadPosition(), this.huaweiUploadManager.getFileUploadInfo().getUnitSize(), this.huaweiUploadManager.getFileUploadInfo().getFileId(), this.huaweiUploadManager.getFileUploadInfo().isEncrypted());
        } catch (HuaweiPacket.SerializeException e) {
            throw new Request.RequestCreationException(e.getMessage());
        }
    }
}
