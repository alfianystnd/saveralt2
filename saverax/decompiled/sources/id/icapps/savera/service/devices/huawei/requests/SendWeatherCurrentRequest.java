package id.icapps.savera.service.devices.huawei.requests;

import id.icapps.savera.C1661R;
import id.icapps.savera.GBApplication;
import id.icapps.savera.activities.SettingsActivity;
import id.icapps.savera.devices.huawei.HuaweiPacket;
import id.icapps.savera.devices.huawei.packets.Weather;
import id.icapps.savera.model.WeatherSpec;
import id.icapps.savera.service.devices.huawei.HuaweiSupportProvider;
import id.icapps.savera.service.devices.huawei.requests.Request;
import java.util.List;

/* loaded from: classes10.dex */
public class SendWeatherCurrentRequest extends Request {
    Weather.Settings settings;
    WeatherSpec weatherSpec;

    public SendWeatherCurrentRequest(HuaweiSupportProvider support, Weather.Settings settings, WeatherSpec weatherSpec) {
        super(support);
        this.serviceId = (byte) 15;
        this.commandId = (byte) 1;
        this.settings = settings;
        this.weatherSpec = weatherSpec;
    }

    @Override // id.icapps.savera.service.devices.huawei.requests.Request
    protected List<byte[]> createRequest() throws Request.RequestCreationException {
        Weather.HuaweiTemperatureFormat temperatureFormat;
        Short aqi;
        Weather.HuaweiTemperatureFormat temperatureFormat2 = Weather.HuaweiTemperatureFormat.CELSIUS;
        String unit = GBApplication.getPrefs().getString(SettingsActivity.PREF_MEASUREMENT_SYSTEM, GBApplication.getContext().getString(C1661R.string.p_unit_metric));
        if (!unit.equals(GBApplication.getContext().getString(C1661R.string.p_unit_imperial))) {
            temperatureFormat = temperatureFormat2;
        } else {
            Weather.HuaweiTemperatureFormat temperatureFormat3 = Weather.HuaweiTemperatureFormat.FAHRENHEIT;
            temperatureFormat = temperatureFormat3;
        }
        Short pm25 = null;
        try {
            if (this.weatherSpec.airQuality == null) {
                aqi = null;
            } else {
                pm25 = Short.valueOf((short) this.weatherSpec.airQuality.pm25);
                Short aqi2 = Short.valueOf((short) this.weatherSpec.airQuality.aqi);
                aqi = aqi2;
            }
            return new Weather.CurrentWeatherRequest(this.paramsProvider, this.settings, this.supportProvider.openWeatherMapConditionCodeToHuaweiIcon(this.weatherSpec.currentConditionCode), Byte.valueOf((byte) this.weatherSpec.windDirection), Byte.valueOf((byte) this.weatherSpec.windSpeedAsBeaufort()), Byte.valueOf((byte) (this.weatherSpec.todayMinTemp - 273)), Byte.valueOf((byte) (this.weatherSpec.todayMaxTemp - 273)), pm25, this.weatherSpec.location, Byte.valueOf((byte) (this.weatherSpec.currentTemp - 273)), temperatureFormat, aqi, Integer.valueOf(this.weatherSpec.timestamp), Float.valueOf(this.weatherSpec.uvIndex), GBApplication.DATABASE_NAME).serialize();
        } catch (HuaweiPacket.CryptoException e) {
            throw new Request.RequestCreationException(e);
        }
    }
}
