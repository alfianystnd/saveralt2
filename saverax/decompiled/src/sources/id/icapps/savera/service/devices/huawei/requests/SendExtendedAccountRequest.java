package id.icapps.savera.service.devices.huawei.requests;

import id.icapps.savera.GBApplication;
import id.icapps.savera.devices.huawei.HuaweiConstants;
import id.icapps.savera.devices.huawei.HuaweiPacket;
import id.icapps.savera.devices.huawei.packets.AccountRelated;
import id.icapps.savera.service.devices.huawei.HuaweiSupportProvider;
import id.icapps.savera.service.devices.huawei.requests.Request;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes10.dex */
public class SendExtendedAccountRequest extends Request {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) SendExtendedAccountRequest.class);

    public SendExtendedAccountRequest(HuaweiSupportProvider support) {
        super(support);
        this.serviceId = (byte) 26;
        this.commandId = (byte) 5;
    }

    @Override // id.icapps.savera.service.devices.huawei.requests.Request
    protected boolean requestSupported() {
        return this.supportProvider.getHuaweiCoordinator().supportsAccountJudgment() && this.supportProvider.getHuaweiCoordinator().supportsAccountSwitch();
    }

    @Override // id.icapps.savera.service.devices.huawei.requests.Request
    protected List<byte[]> createRequest() throws Request.RequestCreationException {
        String account = GBApplication.getDeviceSpecificSharedPrefs(this.supportProvider.getDevice().getAddress()).getString(HuaweiConstants.PREF_HUAWEI_ACCOUNT, "").trim();
        try {
            return new AccountRelated.SendExtendedAccountToDevice.Request(this.paramsProvider, this.supportProvider.getHuaweiCoordinator().supportsDiffAccountPairingOptimization(), account).serialize();
        } catch (HuaweiPacket.CryptoException e) {
            throw new Request.RequestCreationException(e);
        }
    }

    @Override // id.icapps.savera.service.devices.huawei.requests.Request
    protected void processResponse() throws Request.ResponseParseException {
        LOG.debug("handle Send Extended Account to Device");
    }
}
