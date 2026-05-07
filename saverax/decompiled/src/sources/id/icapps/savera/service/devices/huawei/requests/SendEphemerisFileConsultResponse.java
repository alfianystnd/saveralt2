package id.icapps.savera.service.devices.huawei.requests;

import id.icapps.savera.devices.huawei.HuaweiPacket;
import id.icapps.savera.devices.huawei.packets.EphemerisFileUpload;
import id.icapps.savera.service.devices.huawei.HuaweiSupportProvider;
import id.icapps.savera.service.devices.huawei.requests.Request;
import java.util.List;

/* loaded from: classes10.dex */
public class SendEphemerisFileConsultResponse extends Request {
    final int responseCode;

    public SendEphemerisFileConsultResponse(HuaweiSupportProvider support, int responseCode) {
        super(support);
        this.serviceId = (byte) 28;
        this.commandId = (byte) 2;
        this.responseCode = responseCode;
        this.addToResponse = false;
    }

    @Override // id.icapps.savera.service.devices.huawei.requests.Request
    protected List<byte[]> createRequest() throws Request.RequestCreationException {
        try {
            return new EphemerisFileUpload.FileConsult.FileConsultResponse(this.paramsProvider, this.responseCode).serialize();
        } catch (HuaweiPacket.CryptoException e) {
            throw new Request.RequestCreationException(e);
        }
    }
}
