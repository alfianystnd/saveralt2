package id.icapps.savera.service.devices.huawei.requests;

import id.icapps.savera.C1661R;
import id.icapps.savera.GBApplication;
import id.icapps.savera.activities.SettingsActivity;
import id.icapps.savera.activities.devicesettings.DeviceSettingsPreferenceConst;
import id.icapps.savera.devices.huawei.HuaweiPacket;
import id.icapps.savera.devices.huawei.packets.LocaleConfig;
import id.icapps.savera.service.devices.huawei.HuaweiSupportProvider;
import id.icapps.savera.service.devices.huawei.requests.Request;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes10.dex */
public class SetLanguageSettingRequest extends Request {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) SetLanguageSettingRequest.class);

    public SetLanguageSettingRequest(HuaweiSupportProvider support) {
        super(support);
        this.serviceId = (byte) 12;
        this.commandId = (byte) 1;
    }

    @Override // id.icapps.savera.service.devices.huawei.requests.Request
    protected boolean requestSupported() {
        return this.supportProvider.getHuaweiCoordinator().supportsLanguageSetting();
    }

    @Override // id.icapps.savera.service.devices.huawei.requests.Request
    protected List<byte[]> createRequest() throws Request.RequestCreationException {
        String str;
        String string = GBApplication.getDeviceSpecificSharedPrefs(this.supportProvider.getDevice().getAddress()).getString(DeviceSettingsPreferenceConst.PREF_LANGUAGE, "auto");
        if (string != null && !string.equals("auto")) {
            str = string.replace("_", "-");
        } else {
            String language = Locale.getDefault().getLanguage();
            String country = Locale.getDefault().getCountry();
            if (country.equals("")) {
                country = language;
            }
            str = language + "-" + country.toUpperCase();
        }
        LOG.debug("localeString: " + str);
        String string2 = GBApplication.getPrefs().getString(SettingsActivity.PREF_MEASUREMENT_SYSTEM, getContext().getString(C1661R.string.p_unit_metric));
        LOG.debug("measurementString: " + string2);
        try {
            return new LocaleConfig.SetLanguageSetting(this.paramsProvider, str.getBytes(StandardCharsets.UTF_8), !string2.equals("metric") ? (byte) 1 : (byte) 0).serialize();
        } catch (HuaweiPacket.CryptoException e) {
            throw new Request.RequestCreationException(e);
        }
    }

    @Override // id.icapps.savera.service.devices.huawei.requests.Request
    protected void processResponse() {
        LOG.debug("handle Set Locale");
    }
}
