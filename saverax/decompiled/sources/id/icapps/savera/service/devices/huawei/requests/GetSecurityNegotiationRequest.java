package id.icapps.savera.service.devices.huawei.requests;

import android.os.Build;
import id.icapps.savera.devices.hplus.HPlusConstants;
import id.icapps.savera.devices.huawei.HuaweiPacket;
import id.icapps.savera.devices.huawei.packets.DeviceConfig;
import id.icapps.savera.service.devices.huawei.HuaweiSupportProvider;
import id.icapps.savera.service.devices.huawei.requests.Request;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes10.dex */
public class GetSecurityNegotiationRequest extends Request {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) GetSecurityNegotiationRequest.class);
    public int authType;

    public GetSecurityNegotiationRequest(HuaweiSupportProvider support) {
        super(support);
        this.authType = 0;
        this.serviceId = (byte) 1;
        this.commandId = HPlusConstants.DATA_STATS;
    }

    @Override // id.icapps.savera.service.devices.huawei.requests.Request
    protected List<byte[]> createRequest() throws Request.RequestCreationException {
        try {
            return new DeviceConfig.SecurityNegotiation.Request(this.paramsProvider, this.paramsProvider.getAuthMode(), this.supportProvider.getAndroidId(), Build.MODEL).serialize();
        } catch (HuaweiPacket.CryptoException e) {
            throw new Request.RequestCreationException(e);
        }
    }

    @Override // id.icapps.savera.service.devices.huawei.requests.Request
    protected void processResponse() {
        LOG.debug("handle Security and Negotiation");
        if (!(this.receivedPacket instanceof DeviceConfig.SecurityNegotiation.Response)) {
            return;
        }
        this.authType = ((DeviceConfig.SecurityNegotiation.Response) this.receivedPacket).authType;
    }
}
