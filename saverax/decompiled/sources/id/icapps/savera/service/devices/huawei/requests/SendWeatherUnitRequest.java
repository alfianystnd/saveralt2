package id.icapps.savera.service.devices.huawei.requests;

import id.icapps.savera.C1661R;
import id.icapps.savera.GBApplication;
import id.icapps.savera.activities.SettingsActivity;
import id.icapps.savera.devices.huawei.HuaweiPacket;
import id.icapps.savera.devices.huawei.packets.Weather;
import id.icapps.savera.service.devices.huawei.HuaweiSupportProvider;
import id.icapps.savera.service.devices.huawei.requests.Request;
import java.util.List;

/* loaded from: classes10.dex */
public class SendWeatherUnitRequest extends Request {
    public SendWeatherUnitRequest(HuaweiSupportProvider support) {
        super(support);
        this.serviceId = (byte) 15;
        this.commandId = (byte) 5;
    }

    @Override // id.icapps.savera.service.devices.huawei.requests.Request
    protected List<byte[]> createRequest() throws Request.RequestCreationException {
        Weather.HuaweiTemperatureFormat temperatureFormat = Weather.HuaweiTemperatureFormat.CELSIUS;
        String unit = GBApplication.getPrefs().getString(SettingsActivity.PREF_MEASUREMENT_SYSTEM, GBApplication.getContext().getString(C1661R.string.p_unit_metric));
        if (unit.equals(GBApplication.getContext().getString(C1661R.string.p_unit_imperial))) {
            temperatureFormat = Weather.HuaweiTemperatureFormat.FAHRENHEIT;
        }
        try {
            return new Weather.WeatherUnitRequest(this.paramsProvider, temperatureFormat).serialize();
        } catch (HuaweiPacket.CryptoException e) {
            throw new Request.RequestCreationException(e);
        }
    }
}
