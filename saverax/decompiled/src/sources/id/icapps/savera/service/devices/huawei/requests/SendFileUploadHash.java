package id.icapps.savera.service.devices.huawei.requests;

import id.icapps.savera.devices.huawei.HuaweiPacket;
import id.icapps.savera.devices.huawei.packets.FileUpload;
import id.icapps.savera.service.devices.huawei.HuaweiSupportProvider;
import id.icapps.savera.service.devices.huawei.HuaweiUploadManager;
import id.icapps.savera.service.devices.huawei.requests.Request;
import java.util.List;

/* loaded from: classes10.dex */
public class SendFileUploadHash extends Request {
    HuaweiUploadManager huaweiUploadManager;

    public SendFileUploadHash(HuaweiSupportProvider support, HuaweiUploadManager huaweiUploadManager) {
        super(support);
        this.huaweiUploadManager = huaweiUploadManager;
        this.serviceId = (byte) 40;
        this.commandId = (byte) 3;
        this.addToResponse = false;
    }

    @Override // id.icapps.savera.service.devices.huawei.requests.Request
    protected List<byte[]> createRequest() throws Request.RequestCreationException {
        try {
            return new FileUpload.FileHashSend.Request(this.paramsProvider, this.huaweiUploadManager.getFileUploadInfo().getFileSHA256(), this.huaweiUploadManager.getFileUploadInfo().getFileId()).serialize();
        } catch (HuaweiPacket.CryptoException e) {
            throw new Request.RequestCreationException(e);
        }
    }
}
