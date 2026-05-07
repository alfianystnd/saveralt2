package id.icapps.savera.service.devices.huawei.requests;

import id.icapps.savera.devices.huawei.HuaweiPacket;
import id.icapps.savera.devices.huawei.packets.Ephemeris;
import id.icapps.savera.service.devices.huawei.HuaweiSupportProvider;
import id.icapps.savera.service.devices.huawei.requests.Request;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes10.dex */
public class SendEphemerisFileStatusRequest extends Request {
    private final Logger LOG;
    private final byte status;

    public SendEphemerisFileStatusRequest(HuaweiSupportProvider support, byte status) {
        super(support);
        this.LOG = LoggerFactory.getLogger((Class<?>) SendEphemerisFileStatusRequest.class);
        this.serviceId = (byte) 31;
        this.commandId = (byte) 3;
        this.status = status;
    }

    @Override // id.icapps.savera.service.devices.huawei.requests.Request
    protected List<byte[]> createRequest() throws Request.RequestCreationException {
        try {
            return new Ephemeris.FileStatus.Request(this.paramsProvider, this.status).serialize();
        } catch (HuaweiPacket.CryptoException e) {
            throw new Request.RequestCreationException(e);
        }
    }

    @Override // id.icapps.savera.service.devices.huawei.requests.Request
    protected void processResponse() throws Request.ResponseParseException {
        if (!(this.receivedPacket instanceof Ephemeris.FileStatus.Response)) {
            throw new Request.ResponseTypeMismatchException(this.receivedPacket, Ephemeris.FileStatus.Response.class);
        }
        this.LOG.info("Ephemeris FileStatus Response code: {}", Integer.valueOf(((Ephemeris.FileStatus.Response) this.receivedPacket).responseCode));
    }
}
