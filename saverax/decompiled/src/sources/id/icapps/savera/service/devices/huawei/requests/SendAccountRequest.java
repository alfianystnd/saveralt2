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
public class SendAccountRequest extends Request {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) SendAccountRequest.class);

    public SendAccountRequest(HuaweiSupportProvider support) {
        super(support);
        this.serviceId = (byte) 26;
        this.commandId = (byte) 1;
    }

    @Override // id.icapps.savera.service.devices.huawei.requests.Request
    protected List<byte[]> createRequest() throws Request.RequestCreationException {
        String account = GBApplication.getDeviceSpecificSharedPrefs(this.supportProvider.getDevice().getAddress()).getString(HuaweiConstants.PREF_HUAWEI_ACCOUNT, "").trim();
        try {
            return new AccountRelated.SendAccountToDevice.Request(this.paramsProvider, account).serialize();
        } catch (HuaweiPacket.CryptoException e) {
            throw new Request.RequestCreationException(e);
        }
    }

    @Override // id.icapps.savera.service.devices.huawei.requests.Request
    protected void processResponse() throws Request.ResponseParseException {
        LOG.debug("handle Send Account to Device");
    }
}
