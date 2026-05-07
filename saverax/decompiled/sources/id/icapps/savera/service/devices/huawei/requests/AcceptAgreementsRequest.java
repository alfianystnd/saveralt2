package id.icapps.savera.service.devices.huawei.requests;

import id.icapps.savera.devices.huawei.HuaweiPacket;
import id.icapps.savera.devices.huawei.packets.DeviceConfig;
import id.icapps.savera.service.devices.huawei.HuaweiSupportProvider;
import id.icapps.savera.service.devices.huawei.requests.Request;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes10.dex */
public class AcceptAgreementsRequest extends Request {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) AcceptAgreementsRequest.class);

    public AcceptAgreementsRequest(HuaweiSupportProvider support) {
        super(support);
        this.serviceId = (byte) 1;
        this.commandId = (byte) 48;
    }

    @Override // id.icapps.savera.service.devices.huawei.requests.Request
    protected boolean requestSupported() {
        return this.supportProvider.getHuaweiCoordinator().supportsAcceptAgreement();
    }

    @Override // id.icapps.savera.service.devices.huawei.requests.Request
    protected List<byte[]> createRequest() throws Request.RequestCreationException {
        try {
            return new DeviceConfig.AcceptAgreement.Request(this.paramsProvider).serialize();
        } catch (HuaweiPacket.CryptoException e) {
            throw new Request.RequestCreationException(e);
        }
    }
}
