package id.icapps.savera.service.devices.huawei.requests;

import id.icapps.savera.devices.huawei.HuaweiPacket;
import id.icapps.savera.devices.huawei.packets.DeviceConfig;
import id.icapps.savera.service.devices.huawei.HuaweiSupportProvider;
import id.icapps.savera.service.devices.huawei.requests.Request;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes10.dex */
public class GetPincodeRequest extends Request {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) GetPincodeRequest.class);

    public GetPincodeRequest(HuaweiSupportProvider support) {
        super(support);
        this.serviceId = (byte) 1;
        this.commandId = (byte) 44;
    }

    @Override // id.icapps.savera.service.devices.huawei.requests.Request
    protected List<byte[]> createRequest() throws Request.RequestCreationException {
        try {
            return new DeviceConfig.PinCode.Request(this.paramsProvider).serialize();
        } catch (HuaweiPacket.CryptoException e) {
            throw new Request.RequestCreationException(e);
        }
    }

    @Override // id.icapps.savera.service.devices.huawei.requests.Request
    protected void processResponse() throws Request.ResponseParseException {
        LOG.debug("handle Pincode");
        if (!(this.receivedPacket instanceof DeviceConfig.PinCode.Response)) {
            throw new Request.ResponseTypeMismatchException(this.receivedPacket, DeviceConfig.PinCode.Response.class);
        }
        this.paramsProvider.setPinCode(((DeviceConfig.PinCode.Response) this.receivedPacket).pinCode);
    }
}
