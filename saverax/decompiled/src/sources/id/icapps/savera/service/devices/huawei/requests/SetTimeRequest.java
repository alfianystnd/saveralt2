package id.icapps.savera.service.devices.huawei.requests;

import id.icapps.savera.devices.huawei.HuaweiPacket;
import id.icapps.savera.devices.huawei.packets.DeviceConfig;
import id.icapps.savera.service.devices.huawei.HuaweiSupportProvider;
import id.icapps.savera.service.devices.huawei.requests.Request;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes10.dex */
public class SetTimeRequest extends Request {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) SetTimeRequest.class);
    private boolean checkTime;

    public SetTimeRequest(HuaweiSupportProvider support, boolean syncTime) {
        super(support);
        this.serviceId = (byte) 1;
        this.commandId = (byte) 5;
        this.checkTime = syncTime;
    }

    @Override // id.icapps.savera.service.devices.huawei.requests.Request
    protected List<byte[]> createRequest() throws Request.RequestCreationException {
        try {
            return new DeviceConfig.TimeRequest(this.paramsProvider).serialize();
        } catch (HuaweiPacket.CryptoException e) {
            throw new Request.RequestCreationException(e);
        }
    }

    @Override // id.icapps.savera.service.devices.huawei.requests.Request
    protected void processResponse() throws Request.ResponseTypeMismatchException {
        LOG.debug("handle Set Time");
        if (!(this.receivedPacket instanceof DeviceConfig.TimeRequest.Response)) {
            throw new Request.ResponseTypeMismatchException(this.receivedPacket, DeviceConfig.TimeRequest.Response.class);
        }
        int deviceTime = ((DeviceConfig.TimeRequest.Response) this.receivedPacket).deviceTime;
        int systemTime = (int) (System.currentTimeMillis() / 1000);
        int diff = Math.abs(systemTime - deviceTime);
        LOG.debug("systemTime: {} deviceTime: {} diff: {}", Integer.valueOf(systemTime), Integer.valueOf(deviceTime), Integer.valueOf(diff));
        if (this.checkTime && diff > 0) {
            SetTimeRequest setTimeReq = new SetTimeRequest(this.supportProvider, false);
            setTimeReq.nextRequest(this.nextRequest);
            nextRequest(setTimeReq);
        }
    }
}
