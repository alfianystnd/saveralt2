package id.icapps.savera.service.devices.huawei.requests;

import id.icapps.savera.devices.huawei.HuaweiPacket;
import id.icapps.savera.devices.huawei.packets.DeviceConfig;
import id.icapps.savera.service.devices.huawei.HuaweiSupportProvider;
import id.icapps.savera.service.devices.huawei.requests.Request;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes10.dex */
public class GetBondParamsRequest extends Request {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) GetBondParamsRequest.class);

    public GetBondParamsRequest(HuaweiSupportProvider support) {
        super(support);
        this.serviceId = (byte) 1;
        this.commandId = (byte) 15;
    }

    @Override // id.icapps.savera.service.devices.huawei.requests.Request
    protected List<byte[]> createRequest() throws Request.RequestCreationException {
        try {
            return new DeviceConfig.BondParams.Request(this.paramsProvider, this.supportProvider.getSerial(), this.supportProvider.getMacAddress()).serialize();
        } catch (HuaweiPacket.CryptoException e) {
            throw new Request.RequestCreationException(e);
        }
    }

    @Override // id.icapps.savera.service.devices.huawei.requests.Request
    protected void processResponse() throws Request.ResponseParseException {
        LOG.debug("handle BondParams");
        if (!(this.receivedPacket instanceof DeviceConfig.BondParams.Response)) {
            throw new Request.ResponseTypeMismatchException(this.receivedPacket, DeviceConfig.BondParams.Response.class);
        }
        this.paramsProvider.setEncryptionCounter(((DeviceConfig.BondParams.Response) this.receivedPacket).encryptionCounter);
        if (this.paramsProvider.getAuthMode() != 2 && ((DeviceConfig.BondParams.Response) this.receivedPacket).status == 1) {
            stopChain(this);
        }
    }
}
