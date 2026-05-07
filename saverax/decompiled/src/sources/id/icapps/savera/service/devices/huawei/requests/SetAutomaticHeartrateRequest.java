package id.icapps.savera.service.devices.huawei.requests;

import id.icapps.savera.GBApplication;
import id.icapps.savera.activities.devicesettings.DeviceSettingsPreferenceConst;
import id.icapps.savera.devices.huawei.HuaweiPacket;
import id.icapps.savera.devices.huawei.packets.FitnessData;
import id.icapps.savera.service.devices.huawei.HuaweiSupportProvider;
import id.icapps.savera.service.devices.huawei.requests.Request;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes10.dex */
public class SetAutomaticHeartrateRequest extends Request {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) SetAutomaticHeartrateRequest.class);

    public SetAutomaticHeartrateRequest(HuaweiSupportProvider support) {
        super(support);
        this.serviceId = (byte) 7;
        this.commandId = (byte) 23;
        this.addToResponse = false;
    }

    @Override // id.icapps.savera.service.devices.huawei.requests.Request
    protected List<byte[]> createRequest() throws Request.RequestCreationException {
        boolean automaticHeartrateEnabled = GBApplication.getDeviceSpecificSharedPrefs(this.supportProvider.getDevice().getAddress()).getBoolean(DeviceSettingsPreferenceConst.PREF_HEARTRATE_AUTOMATIC_ENABLE, false);
        if (automaticHeartrateEnabled) {
            LOG.info("Attempting to enable automatic heartrate");
        } else {
            LOG.info("Attempting to disable automatic heartrate");
        }
        try {
            return new FitnessData.EnableAutomaticHeartrate.Request(this.paramsProvider, automaticHeartrateEnabled).serialize();
        } catch (HuaweiPacket.CryptoException e) {
            throw new Request.RequestCreationException(e);
        }
    }
}
