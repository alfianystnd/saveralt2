package id.icapps.savera.service.devices.huawei.requests;

import id.icapps.savera.GBApplication;
import id.icapps.savera.activities.devicesettings.DeviceSettingsPreferenceConst;
import id.icapps.savera.devices.huawei.HuaweiPacket;
import id.icapps.savera.devices.huawei.packets.DeviceConfig;
import id.icapps.savera.service.devices.huawei.HuaweiSupportProvider;
import id.icapps.savera.service.devices.huawei.requests.Request;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes10.dex */
public class SetWearLocationRequest extends Request {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) SetWearLocationRequest.class);

    public SetWearLocationRequest(HuaweiSupportProvider support) {
        super(support);
        this.serviceId = (byte) 1;
        this.commandId = (byte) 26;
    }

    @Override // id.icapps.savera.service.devices.huawei.requests.Request
    protected boolean requestSupported() {
        return this.supportProvider.getHuaweiCoordinator().supportsWearLocation(this.supportProvider.getDevice());
    }

    @Override // id.icapps.savera.service.devices.huawei.requests.Request
    protected List<byte[]> createRequest() throws Request.RequestCreationException {
        try {
            return new DeviceConfig.WearLocationRequest(this.paramsProvider, GBApplication.getDeviceSpecificSharedPrefs(this.supportProvider.getDevice().getAddress()).getString(DeviceSettingsPreferenceConst.PREF_WEARLOCATION, "left").equals("left") ? (byte) 1 : (byte) 0).serialize();
        } catch (HuaweiPacket.CryptoException e) {
            throw new Request.RequestCreationException(e);
        }
    }

    @Override // id.icapps.savera.service.devices.huawei.requests.Request
    protected void processResponse() {
        LOG.debug("handle Set Wear Location");
    }
}
