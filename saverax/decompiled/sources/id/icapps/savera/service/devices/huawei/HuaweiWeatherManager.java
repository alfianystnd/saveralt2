package id.icapps.savera.service.devices.huawei;

import androidx.constraintlayout.core.motion.utils.TypedValues;
import cyanogenmod.externalviews.ExternalViewProviderService;
import id.icapps.savera.devices.huawei.HuaweiPacket;
import id.icapps.savera.devices.huawei.packets.Weather;
import id.icapps.savera.model.WeatherSpec;
import id.icapps.savera.service.devices.huawei.requests.Request;
import id.icapps.savera.service.devices.huawei.requests.SendGpsAndTimeToDeviceRequest;
import id.icapps.savera.service.devices.huawei.requests.SendWeatherCurrentRequest;
import id.icapps.savera.service.devices.huawei.requests.SendWeatherDeviceRequest;
import id.icapps.savera.service.devices.huawei.requests.SendWeatherExtendedSupportRequest;
import id.icapps.savera.service.devices.huawei.requests.SendWeatherForecastRequest;
import id.icapps.savera.service.devices.huawei.requests.SendWeatherStartRequest;
import id.icapps.savera.service.devices.huawei.requests.SendWeatherSunMoonSupportRequest;
import id.icapps.savera.service.devices.huawei.requests.SendWeatherSupportRequest;
import id.icapps.savera.service.devices.huawei.requests.SendWeatherUnitRequest;
import id.icapps.savera.util.C2505GB;
import id.icapps.savera.util.DateTimeUtils;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Date;
import java.util.Iterator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes3.dex */
public class HuaweiWeatherManager {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) HuaweiWeatherManager.class);
    private final HuaweiSupportProvider supportProvider;
    private final Request.RequestCallback errorHandler = new Request.RequestCallback() { // from class: id.icapps.savera.service.devices.huawei.HuaweiWeatherManager.1
        @Override // id.icapps.savera.service.devices.huawei.requests.Request.RequestCallback
        public void handleException(Request.ResponseParseException e) {
            HuaweiWeatherManager.this.handleException(e);
        }
    };
    private final Request.RequestCallback lastHandler = new Request.RequestCallback() { // from class: id.icapps.savera.service.devices.huawei.HuaweiWeatherManager.2
        @Override // id.icapps.savera.service.devices.huawei.requests.Request.RequestCallback
        public void call() {
            synchronized (this) {
                HuaweiWeatherManager.this.syncInProgress = false;
            }
        }

        @Override // id.icapps.savera.service.devices.huawei.requests.Request.RequestCallback
        public void handleException(Request.ResponseParseException e) {
            HuaweiWeatherManager.this.handleException(e);
        }
    };
    private boolean syncInProgress = false;

    public HuaweiWeatherManager(HuaweiSupportProvider supportProvider) {
        this.supportProvider = supportProvider;
    }

    public Weather.WeatherIcon openWeatherMapConditionCodeToHuaweiIcon(int conditionCode) {
        switch (conditionCode) {
            case 500:
                return Weather.WeatherIcon.LIGHT_RAIN;
            case 501:
                return Weather.WeatherIcon.RAIN;
            case 502:
                return Weather.WeatherIcon.HEAVY_RAIN;
            case 503:
                return Weather.WeatherIcon.RAIN_STORM;
            case 504:
                return Weather.WeatherIcon.SEVERE_RAIN_STORMS;
            case 511:
                return Weather.WeatherIcon.FREEZING_RAIN;
            case 600:
                return Weather.WeatherIcon.LIGHT_SNOW;
            case 601:
                return Weather.WeatherIcon.SNOW;
            case TypedValues.MotionType.TYPE_QUANTIZE_MOTION_PHASE /* 602 */:
                return Weather.WeatherIcon.HEAVY_SNOW;
            case TypedValues.MotionType.TYPE_QUANTIZE_INTERPOLATOR_TYPE /* 611 */:
                return Weather.WeatherIcon.SLEET;
            case TypedValues.TransitionType.TYPE_FROM /* 701 */:
            case 741:
                return Weather.WeatherIcon.FOG;
            case 721:
                return Weather.WeatherIcon.HAZY;
            case 751:
                return Weather.WeatherIcon.SAND;
            case 761:
                return Weather.WeatherIcon.DUST;
            case ExternalViewProviderService.Provider.DEFAULT_WINDOW_FLAGS /* 800 */:
                return Weather.WeatherIcon.SUNNY;
            case 801:
            case 802:
                return Weather.WeatherIcon.CLOUDY;
            case 803:
            case 804:
                return Weather.WeatherIcon.OVERCAST;
            default:
                if (conditionCode >= 200 && conditionCode < 300) {
                    return Weather.WeatherIcon.THUNDERSTORMS;
                }
                if (conditionCode >= 300 && conditionCode < 400) {
                    return Weather.WeatherIcon.LIGHT_RAIN;
                }
                if (conditionCode >= 500 && conditionCode < 600) {
                    return Weather.WeatherIcon.RAIN;
                }
                if (conditionCode >= 600 && conditionCode < 700) {
                    return Weather.WeatherIcon.SNOW;
                }
                return Weather.WeatherIcon.UNKNOWN;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleException(Request.ResponseParseException e) {
        LOG.error("Error in weather sending", (Throwable) e);
        synchronized (this) {
            this.syncInProgress = false;
        }
    }

    private boolean timeOutOfDateInterval(int check, Date start, Date end) {
        return ((long) check) * 1000 <= start.getTime() || ((long) check) * 1000 > end.getTime();
    }

    private void fixupWeather(WeatherSpec weatherSpec) {
        Date currentDay = DateTimeUtils.dayStart(DateTimeUtils.todayUTC());
        Date nextDay = DateTimeUtils.shiftByDays(currentDay, 1);
        if (timeOutOfDateInterval(weatherSpec.sunRise, currentDay, nextDay)) {
            LOG.warn("Sun rise for today out of bounds: {}", DateTimeUtils.parseTimeStamp(weatherSpec.sunRise));
            weatherSpec.sunRise = 0;
        }
        if (timeOutOfDateInterval(weatherSpec.sunSet, currentDay, nextDay)) {
            LOG.warn("Sun set for today out of bounds: {}", DateTimeUtils.parseTimeStamp(weatherSpec.sunSet));
            weatherSpec.sunSet = 0;
        }
        if (timeOutOfDateInterval(weatherSpec.moonRise, currentDay, nextDay)) {
            LOG.warn("Moon rise for today out of bounds: {}", DateTimeUtils.parseTimeStamp(weatherSpec.moonRise));
            weatherSpec.moonRise = 0;
        }
        if (timeOutOfDateInterval(weatherSpec.moonSet, currentDay, nextDay)) {
            LOG.warn("Moon set for today out of bounds: {}", DateTimeUtils.parseTimeStamp(weatherSpec.moonSet));
            weatherSpec.moonSet = 0;
        }
        Iterator<WeatherSpec.Daily> it = weatherSpec.forecasts.iterator();
        while (it.hasNext()) {
            WeatherSpec.Daily point = it.next();
            Date currentDay2 = nextDay;
            nextDay = DateTimeUtils.shiftByDays(currentDay2, 1);
            if (timeOutOfDateInterval(point.sunRise, currentDay2, nextDay)) {
                LOG.warn("Sun rise for {} out of bounds: {}", currentDay2, DateTimeUtils.parseTimeStamp(point.sunRise));
                point.sunRise = 0;
            }
            if (timeOutOfDateInterval(point.sunSet, currentDay2, nextDay)) {
                LOG.warn("Sun set for {} out of bounds: {}", currentDay2, DateTimeUtils.parseTimeStamp(point.sunSet));
                point.sunSet = 0;
            }
            if (timeOutOfDateInterval(point.moonRise, currentDay2, nextDay)) {
                LOG.warn("Moon rise for {} out of bounds: {}", currentDay2, DateTimeUtils.parseTimeStamp(point.moonRise));
                point.moonRise = 0;
            }
            if (timeOutOfDateInterval(point.moonSet, currentDay2, nextDay)) {
                LOG.warn("Moon set for {} out of bounds: {}", currentDay2, DateTimeUtils.parseTimeStamp(point.moonSet));
                point.moonSet = 0;
            }
        }
    }

    public void sendWeather(WeatherSpec weatherSpec) {
        if (!this.supportProvider.getHuaweiCoordinator().supportsWeather()) {
            LOG.error("onSendWeather called while weather is not supported.");
            return;
        }
        synchronized (this) {
            if (this.syncInProgress) {
                LOG.warn("Weather sync already in progress, ignoring next one");
                return;
            }
            this.syncInProgress = true;
            fixupWeather(weatherSpec);
            Weather.Settings weatherSettings = new Weather.Settings();
            weatherSettings.uvIndexSupported = this.supportProvider.getHuaweiCoordinator().supportsWeatherUvIndex();
            Request weatherStartRequest = new SendWeatherStartRequest(this.supportProvider, weatherSettings);
            weatherStartRequest.setFinalizeReq(this.errorHandler);
            weatherStartRequest.setupTimeoutUntilNext(1000);
            Request lastRequest = weatherStartRequest;
            if (this.supportProvider.getHuaweiCoordinator().supportsWeatherUnit()) {
                SendWeatherUnitRequest weatherUnitRequest = new SendWeatherUnitRequest(this.supportProvider);
                weatherUnitRequest.setFinalizeReq(this.errorHandler);
                lastRequest.nextRequest(weatherUnitRequest);
                lastRequest = weatherUnitRequest;
            }
            SendWeatherSupportRequest weatherSupportRequest = new SendWeatherSupportRequest(this.supportProvider, weatherSettings);
            weatherSupportRequest.setFinalizeReq(this.errorHandler);
            lastRequest.nextRequest(weatherSupportRequest);
            Request lastRequest2 = weatherSupportRequest;
            if (this.supportProvider.getHuaweiCoordinator().supportsWeatherExtended()) {
                SendWeatherExtendedSupportRequest weatherExtendedSupportRequest = new SendWeatherExtendedSupportRequest(this.supportProvider, weatherSettings);
                weatherExtendedSupportRequest.setFinalizeReq(this.errorHandler);
                lastRequest2.nextRequest(weatherExtendedSupportRequest);
                lastRequest2 = weatherExtendedSupportRequest;
            }
            if (this.supportProvider.getHuaweiCoordinator().supportsWeatherMoonRiseSet()) {
                SendWeatherSunMoonSupportRequest weatherSunMoonSupportRequest = new SendWeatherSunMoonSupportRequest(this.supportProvider, weatherSettings);
                weatherSunMoonSupportRequest.setFinalizeReq(this.errorHandler);
                lastRequest2.nextRequest(weatherSunMoonSupportRequest);
                lastRequest2 = weatherSunMoonSupportRequest;
            }
            SendWeatherCurrentRequest sendWeatherCurrentRequest = new SendWeatherCurrentRequest(this.supportProvider, weatherSettings, weatherSpec);
            sendWeatherCurrentRequest.setFinalizeReq(this.errorHandler);
            lastRequest2.nextRequest(sendWeatherCurrentRequest);
            SendGpsAndTimeToDeviceRequest sendGpsAndTimeToDeviceRequest = new SendGpsAndTimeToDeviceRequest(this.supportProvider);
            sendGpsAndTimeToDeviceRequest.setFinalizeReq(this.errorHandler);
            sendWeatherCurrentRequest.nextRequest(sendGpsAndTimeToDeviceRequest);
            Request lastRequest3 = sendGpsAndTimeToDeviceRequest;
            if (this.supportProvider.getHuaweiCoordinator().supportsWeatherForecasts()) {
                SendWeatherForecastRequest sendWeatherForecastRequest = new SendWeatherForecastRequest(this.supportProvider, weatherSettings, weatherSpec);
                sendWeatherForecastRequest.setFinalizeReq(this.errorHandler);
                lastRequest3.nextRequest(sendWeatherForecastRequest);
                lastRequest3 = sendWeatherForecastRequest;
            }
            lastRequest3.setFinalizeReq(this.lastHandler);
            try {
                weatherStartRequest.doPerform();
            } catch (IOException e) {
                C2505GB.toast(this.supportProvider.getContext(), "Failed to send weather", 0, 3, e);
                LOG.error("Failed to send weather", (Throwable) e);
            }
        }
    }

    public void handleAsyncMessage(HuaweiPacket response) {
        if (response.getTlv().getInteger(127, -1).intValue() == 100010) {
            ArrayList<WeatherSpec> specs = new ArrayList<>(id.icapps.savera.model.Weather.getInstance().getWeatherSpecs());
            sendWeather(specs.get(0));
            return;
        }
        try {
            SendWeatherDeviceRequest sendWeatherDeviceRequest = new SendWeatherDeviceRequest(this.supportProvider);
            sendWeatherDeviceRequest.doPerform();
        } catch (IOException e) {
            LOG.error("Could not send weather device request", (Throwable) e);
        }
    }
}
