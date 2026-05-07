package id.icapps.savera.service.devices.huawei.requests;

import id.icapps.savera.devices.huawei.HuaweiPacket;
import id.icapps.savera.devices.huawei.packets.DeviceConfig;
import id.icapps.savera.service.devices.huawei.HuaweiSupportProvider;
import id.icapps.savera.service.devices.huawei.requests.Request;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes10.dex */
public class GetDeviceStatusRequest extends Request {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) GetDeviceStatusRequest.class);
    private boolean askStatus;
    public byte status;

    public GetDeviceStatusRequest(HuaweiSupportProvider support, boolean askStatus) {
        super(support);
        this.serviceId = (byte) 1;
        this.commandId = (byte) 22;
        this.askStatus = askStatus;
    }

    @Override // id.icapps.savera.service.devices.huawei.requests.Request
    protected List<byte[]> createRequest() throws Request.RequestCreationException {
        try {
            return new DeviceConfig.DeviceStatus.Request(this.paramsProvider, this.askStatus).serialize();
        } catch (HuaweiPacket.CryptoException e) {
            throw new Request.RequestCreationException(e);
        }
    }

    @Override // id.icapps.savera.service.devices.huawei.requests.Request
    protected void processResponse() throws Request.ResponseParseException {
        LOG.debug("handle Device Status");
        if (!(this.receivedPacket instanceof DeviceConfig.DeviceStatus.Response)) {
            throw new Request.ResponseTypeMismatchException(this.receivedPacket, DeviceConfig.DeviceStatus.Response.class);
        }
        this.status = ((DeviceConfig.DeviceStatus.Response) this.receivedPacket).status;
    }
}
