package id.icapps.savera.service.devices.huawei.requests;

import id.icapps.savera.devices.huawei.HuaweiPacket;
import id.icapps.savera.devices.huawei.packets.Weather;
import id.icapps.savera.model.WeatherSpec;
import id.icapps.savera.service.devices.huawei.HuaweiSupportProvider;
import id.icapps.savera.service.devices.huawei.requests.Request;
import java.util.ArrayList;
import java.util.List;

/* loaded from: classes10.dex */
public class SendWeatherForecastRequest extends Request {
    Weather.Settings weatherSettings;
    WeatherSpec weatherSpec;

    public SendWeatherForecastRequest(HuaweiSupportProvider support, Weather.Settings weatherSettings, WeatherSpec weatherSpec) {
        super(support);
        this.serviceId = (byte) 15;
        this.commandId = (byte) 8;
        this.weatherSettings = weatherSettings;
        this.weatherSpec = weatherSpec;
    }

    @Override // id.icapps.savera.service.devices.huawei.requests.Request
    protected List<byte[]> createRequest() throws Request.RequestCreationException {
        int hourlyCount = Math.min(this.weatherSpec.hourly.size(), 24);
        int dayCount = Math.min(this.weatherSpec.forecasts.size() + 1, 8);
        ArrayList<Weather.WeatherForecastData.TimeData> timeDataArrayList = new ArrayList<>(hourlyCount);
        ArrayList<Weather.WeatherForecastData.DayData> dayDataArrayList = new ArrayList<>(dayCount);
        for (int i = 0; i < hourlyCount; i++) {
            WeatherSpec.Hourly hourly = this.weatherSpec.hourly.get(i);
            Weather.WeatherForecastData.TimeData timeData = new Weather.WeatherForecastData.TimeData();
            timeData.timestamp = hourly.timestamp;
            timeData.icon = this.supportProvider.openWeatherMapConditionCodeToHuaweiIcon(hourly.conditionCode);
            timeData.temperature = Byte.valueOf((byte) (hourly.temp - 273));
            timeDataArrayList.add(timeData);
        }
        Weather.WeatherForecastData.DayData today = new Weather.WeatherForecastData.DayData();
        today.timestamp = this.weatherSpec.timestamp;
        today.icon = this.supportProvider.openWeatherMapConditionCodeToHuaweiIcon(this.weatherSpec.currentConditionCode);
        today.highTemperature = Byte.valueOf((byte) (this.weatherSpec.todayMaxTemp - 273));
        today.lowTemperature = Byte.valueOf((byte) (this.weatherSpec.todayMinTemp - 273));
        today.sunriseTime = Integer.valueOf(this.weatherSpec.sunRise);
        today.sunsetTime = Integer.valueOf(this.weatherSpec.sunSet);
        today.moonRiseTime = Integer.valueOf(this.weatherSpec.moonRise);
        today.moonSetTime = Integer.valueOf(this.weatherSpec.moonSet);
        today.moonPhase = Weather.degreesToMoonPhase(this.weatherSpec.moonPhase);
        dayDataArrayList.add(today);
        for (int i2 = 0; i2 < dayCount - 1; i2++) {
            WeatherSpec.Daily daily = this.weatherSpec.forecasts.get(i2);
            Weather.WeatherForecastData.DayData dayData = new Weather.WeatherForecastData.DayData();
            dayData.timestamp = this.weatherSpec.timestamp + ((i2 + 1) * 86400);
            dayData.icon = this.supportProvider.openWeatherMapConditionCodeToHuaweiIcon(daily.conditionCode);
            dayData.highTemperature = Byte.valueOf((byte) (daily.maxTemp - 273));
            dayData.lowTemperature = Byte.valueOf((byte) (daily.minTemp - 273));
            dayData.sunriseTime = Integer.valueOf(daily.sunRise);
            dayData.sunsetTime = Integer.valueOf(daily.sunSet);
            dayData.moonRiseTime = Integer.valueOf(daily.moonRise);
            dayData.moonSetTime = Integer.valueOf(daily.moonSet);
            dayData.moonPhase = Weather.degreesToMoonPhase(daily.moonPhase);
            dayDataArrayList.add(dayData);
        }
        try {
            return new Weather.WeatherForecastData.Request(this.paramsProvider, this.weatherSettings, timeDataArrayList, dayDataArrayList).serialize();
        } catch (HuaweiPacket.CryptoException e) {
            throw new Request.RequestCreationException(e);
        }
    }
}
