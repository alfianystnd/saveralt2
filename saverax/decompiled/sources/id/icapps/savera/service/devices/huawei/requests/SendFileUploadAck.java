package id.icapps.savera.service.devices.huawei.requests;

import id.icapps.savera.devices.huawei.HuaweiPacket;
import id.icapps.savera.devices.huawei.packets.FileUpload;
import id.icapps.savera.service.devices.huawei.HuaweiSupportProvider;
import id.icapps.savera.service.devices.huawei.requests.Request;
import java.util.List;

/* loaded from: classes10.dex */
public class SendFileUploadAck extends Request {
    byte fileType;
    byte noEncryption;

    public SendFileUploadAck(HuaweiSupportProvider support, byte noEncryption, byte fileType) {
        super(support);
        this.noEncryption = (byte) 0;
        this.fileType = (byte) 1;
        this.serviceId = (byte) 40;
        this.commandId = (byte) 4;
        this.noEncryption = noEncryption;
        this.fileType = fileType;
        this.addToResponse = false;
    }

    @Override // id.icapps.savera.service.devices.huawei.requests.Request
    protected List<byte[]> createRequest() throws Request.RequestCreationException {
        try {
            return new FileUpload.FileUploadConsultAck.Request(this.paramsProvider, this.noEncryption, this.fileType).serialize();
        } catch (HuaweiPacket.CryptoException e) {
            throw new Request.RequestCreationException(e);
        }
    }
}
