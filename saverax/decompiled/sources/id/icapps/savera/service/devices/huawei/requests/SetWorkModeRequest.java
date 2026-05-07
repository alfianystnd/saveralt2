package id.icapps.savera.service.devices.huawei.requests;

import id.icapps.savera.GBApplication;
import id.icapps.savera.devices.huawei.HuaweiConstants;
import id.icapps.savera.devices.huawei.HuaweiPacket;
import id.icapps.savera.devices.huawei.packets.WorkMode;
import id.icapps.savera.service.devices.huawei.HuaweiSupportProvider;
import id.icapps.savera.service.devices.huawei.requests.Request;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes10.dex */
public class SetWorkModeRequest extends Request {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) SetWorkModeRequest.class);

    public SetWorkModeRequest(HuaweiSupportProvider support) {
        super(support);
        this.serviceId = (byte) 38;
        this.commandId = (byte) 2;
    }

    @Override // id.icapps.savera.service.devices.huawei.requests.Request
    protected List<byte[]> createRequest() throws Request.RequestCreationException {
        String workModeString = GBApplication.getDeviceSpecificSharedPrefs(this.supportProvider.getDevice().getAddress()).getString(HuaweiConstants.PREF_HUAWEI_WORKMODE, "auto");
        boolean workMode = workModeString.equals("auto");
        try {
            return new WorkMode.SwitchStatusRequest(this.paramsProvider, workMode).serialize();
        } catch (HuaweiPacket.CryptoException e) {
            throw new Request.RequestCreationException(e);
        }
    }

    @Override // id.icapps.savera.service.devices.huawei.requests.Request
    protected void processResponse() {
        LOG.debug("handle Set WorkMode");
    }
}
