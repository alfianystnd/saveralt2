package id.icapps.savera.service.devices.huawei.requests;

import id.icapps.savera.devices.huawei.HuaweiPacket;
import id.icapps.savera.devices.huawei.packets.FileUpload;
import id.icapps.savera.service.devices.huawei.HuaweiSupportProvider;
import id.icapps.savera.service.devices.huawei.HuaweiUploadManager;
import id.icapps.savera.service.devices.huawei.requests.Request;
import java.util.List;

/* loaded from: classes10.dex */
public class SendFileUploadInfo extends Request {
    HuaweiUploadManager huaweiUploadManager;

    public SendFileUploadInfo(HuaweiSupportProvider support, HuaweiUploadManager huaweiUploadManager) {
        super(support);
        this.huaweiUploadManager = huaweiUploadManager;
        this.serviceId = (byte) 40;
        this.commandId = (byte) 2;
        this.addToResponse = false;
    }

    @Override // id.icapps.savera.service.devices.huawei.requests.Request
    protected List<byte[]> createRequest() throws Request.RequestCreationException {
        try {
            return new FileUpload.FileInfoSend.Request(this.paramsProvider, this.huaweiUploadManager.getFileUploadInfo().getFileSize(), this.huaweiUploadManager.getFileUploadInfo().getFileName(), this.huaweiUploadManager.getFileUploadInfo().getFileType(), this.huaweiUploadManager.getFileUploadInfo().getSrcPackage(), this.huaweiUploadManager.getFileUploadInfo().getDstPackage(), this.huaweiUploadManager.getFileUploadInfo().getSrcFingerprint(), this.huaweiUploadManager.getFileUploadInfo().getDstFingerprint()).serialize();
        } catch (HuaweiPacket.CryptoException e) {
            throw new Request.RequestCreationException(e);
        }
    }
}
