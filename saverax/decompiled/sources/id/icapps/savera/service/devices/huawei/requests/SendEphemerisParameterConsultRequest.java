package id.icapps.savera.service.devices.huawei.requests;

import id.icapps.savera.devices.huawei.HuaweiPacket;
import id.icapps.savera.devices.huawei.packets.Ephemeris;
import id.icapps.savera.service.devices.huawei.HuaweiSupportProvider;
import id.icapps.savera.service.devices.huawei.requests.Request;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes10.dex */
public class SendEphemerisParameterConsultRequest extends Request {
    private Logger LOG;

    public SendEphemerisParameterConsultRequest(HuaweiSupportProvider support) {
        super(support);
        this.LOG = LoggerFactory.getLogger((Class<?>) SendEphemerisParameterConsultRequest.class);
        this.serviceId = (byte) 31;
        this.commandId = (byte) 2;
    }

    @Override // id.icapps.savera.service.devices.huawei.requests.Request
    protected List<byte[]> createRequest() throws Request.RequestCreationException {
        try {
            return new Ephemeris.ParameterConsult.Request(this.paramsProvider).serialize();
        } catch (HuaweiPacket.CryptoException e) {
            throw new Request.RequestCreationException(e);
        }
    }

    @Override // id.icapps.savera.service.devices.huawei.requests.Request
    protected void processResponse() throws Request.ResponseParseException {
        if (!(this.receivedPacket instanceof Ephemeris.ParameterConsult.Response)) {
            throw new Request.ResponseTypeMismatchException(this.receivedPacket, Ephemeris.ParameterConsult.Response.class);
        }
        Ephemeris.ParameterConsult.Response resp = (Ephemeris.ParameterConsult.Response) this.receivedPacket;
        this.supportProvider.getHuaweiEphemerisManager().handleParameterConsultResponse(resp.consultDeviceTime, resp.downloadVersion, resp.downloadTag);
    }
}
