package id.icapps.savera.service.devices.huawei.requests;

import id.icapps.savera.devices.huawei.HuaweiPacket;
import id.icapps.savera.devices.huawei.packets.GpsAndTime;
import id.icapps.savera.service.devices.huawei.HuaweiSupportProvider;
import id.icapps.savera.service.devices.huawei.requests.Request;
import java.util.List;

/* loaded from: classes10.dex */
public class GetGpsParameterRequest extends Request {
    public GetGpsParameterRequest(HuaweiSupportProvider support) {
        super(support);
        this.serviceId = (byte) 24;
        this.commandId = (byte) 1;
    }

    @Override // id.icapps.savera.service.devices.huawei.requests.Request
    protected List<byte[]> createRequest() throws Request.RequestCreationException {
        try {
            return new GpsAndTime.GpsParameters.Request(this.paramsProvider).serialize();
        } catch (HuaweiPacket.CryptoException e) {
            throw new Request.RequestCreationException(e);
        }
    }

    @Override // id.icapps.savera.service.devices.huawei.requests.Request
    protected void processResponse() throws Request.ResponseParseException {
        if (!(this.receivedPacket instanceof GpsAndTime.GpsParameters.Response)) {
            throw new Request.ResponseTypeMismatchException(this.receivedPacket, GpsAndTime.GpsParameters.Response.class);
        }
        this.supportProvider.setGpsParametersResponse((GpsAndTime.GpsParameters.Response) this.receivedPacket);
    }
}
