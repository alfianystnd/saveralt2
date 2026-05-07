package id.icapps.savera.service.devices.huawei.requests;

import id.icapps.savera.devices.huawei.HuaweiPacket;
import id.icapps.savera.devices.huawei.packets.FileUpload;
import id.icapps.savera.service.devices.huawei.HuaweiSupportProvider;
import id.icapps.savera.service.devices.huawei.requests.Request;
import java.util.List;

/* loaded from: classes10.dex */
public class SendFileUploadComplete extends Request {
    byte fileId;

    public SendFileUploadComplete(HuaweiSupportProvider support, byte fileId) {
        super(support);
        this.fileId = (byte) 0;
        this.serviceId = (byte) 40;
        this.commandId = (byte) 7;
        this.fileId = fileId;
        this.addToResponse = false;
    }

    @Override // id.icapps.savera.service.devices.huawei.requests.Request
    protected List<byte[]> createRequest() throws Request.RequestCreationException {
        try {
            return new FileUpload.FileUploadResult.Request(this.paramsProvider, this.fileId).serialize();
        } catch (HuaweiPacket.CryptoException e) {
            throw new Request.RequestCreationException(e);
        }
    }
}
