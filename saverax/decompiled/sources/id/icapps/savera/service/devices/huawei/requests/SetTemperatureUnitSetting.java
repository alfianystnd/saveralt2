package id.icapps.savera.service.devices.huawei.requests;

import id.icapps.savera.GBApplication;
import id.icapps.savera.activities.devicesettings.DeviceSettingsPreferenceConst;
import id.icapps.savera.devices.huawei.HuaweiPacket;
import id.icapps.savera.devices.huawei.packets.LocaleConfig;
import id.icapps.savera.service.devices.huawei.HuaweiSupportProvider;
import id.icapps.savera.service.devices.huawei.requests.Request;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes10.dex */
public class SetTemperatureUnitSetting extends Request {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) SetLanguageSettingRequest.class);

    public SetTemperatureUnitSetting(HuaweiSupportProvider support) {
        super(support);
        this.serviceId = (byte) 12;
        this.commandId = (byte) 5;
    }

    @Override // id.icapps.savera.service.devices.huawei.requests.Request
    protected List<byte[]> createRequest() throws Request.RequestCreationException {
        try {
            return new LocaleConfig.SetTemperatureUnitSetting(this.paramsProvider, GBApplication.getDeviceSpecificSharedPrefs(getDevice().getAddress()).getString(DeviceSettingsPreferenceConst.PREF_TEMPERATURE_SCALE_CF, "").equals("f") ? (byte) 1 : (byte) 0).serialize();
        } catch (HuaweiPacket.CryptoException e) {
            throw new Request.RequestCreationException(e);
        }
    }

    @Override // id.icapps.savera.service.devices.huawei.requests.Request
    protected void processResponse() {
        LOG.debug("handle Set Temperature unit");
    }
}
