package id.icapps.savera.service.devices.huawei.requests;

import id.icapps.savera.devices.huawei.HuaweiPacket;
import id.icapps.savera.devices.huawei.packets.DeviceConfig;
import id.icapps.savera.service.devices.huawei.HuaweiSupportProvider;
import id.icapps.savera.service.devices.huawei.requests.Request;
import java.util.ArrayList;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes10.dex */
public class GetSupportedServicesRequest extends Request {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) GetSupportedServicesRequest.class);
    private final byte[] knownSupportedServices;

    public GetSupportedServicesRequest(HuaweiSupportProvider support) {
        super(support);
        this.serviceId = (byte) 1;
        this.commandId = (byte) 2;
        this.knownSupportedServices = DeviceConfig.SupportedServices.knownSupportedServices;
    }

    @Override // id.icapps.savera.service.devices.huawei.requests.Request
    protected List<byte[]> createRequest() throws Request.RequestCreationException {
        try {
            return new DeviceConfig.SupportedServices.Request(this.paramsProvider, this.knownSupportedServices).serialize();
        } catch (HuaweiPacket.CryptoException e) {
            throw new Request.RequestCreationException(e);
        }
    }

    @Override // id.icapps.savera.service.devices.huawei.requests.Request
    protected void processResponse() throws Request.ResponseParseException {
        LOG.debug("handle Supported Services");
        if (!(this.receivedPacket instanceof DeviceConfig.SupportedServices.Response)) {
            throw new Request.ResponseTypeMismatchException(this.receivedPacket, DeviceConfig.SupportedServices.Response.class);
        }
        byte[] supportedServices = ((DeviceConfig.SupportedServices.Response) this.receivedPacket).supportedServices;
        List<Byte> activatedServices = new ArrayList<>();
        for (int i = 0; i < supportedServices.length; i++) {
            if (supportedServices[i] == 1) {
                activatedServices.add(Byte.valueOf(this.knownSupportedServices[i]));
            }
        }
        GetSupportedCommandsRequest supportedCommandsReq = new GetSupportedCommandsRequest(this.supportProvider, activatedServices);
        nextRequest(supportedCommandsReq);
    }
}
