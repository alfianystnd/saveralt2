package id.icapps.savera.service.devices.garmin.http;

import android.location.Location;
import androidx.constraintlayout.core.motion.utils.TypedValues;
import com.android.volley.toolbox.HttpHeaderParser;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import cyanogenmod.externalviews.ExternalViewProviderService;
import id.icapps.savera.model.Weather;
import id.icapps.savera.model.WeatherSpec;
import id.icapps.savera.service.btle.BLETypeConversions;
import id.icapps.savera.service.devices.pebble.webview.CurrentPosition;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.List;
import java.util.Map;
import lineageos.weather.util.WeatherUtils;
import net.e175.klaus.solarpositioning.DeltaT;
import net.e175.klaus.solarpositioning.SPA;
import net.e175.klaus.solarpositioning.SunriseTransitSet;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import p010j$.util.GregorianCalendarRetargetClass;

/* loaded from: classes4.dex */
public class WeatherHandler {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) WeatherHandler.class);
    private static final Gson GSON = new GsonBuilder().create();

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    public static GarminHttpResponse handleWeatherRequest(GarminHttpRequest request) {
        char c;
        Object weatherData;
        String path = request.getPath();
        Map<String, String> query = request.getQuery();
        WeatherSpec weatherSpec = Weather.getInstance().getWeatherSpec();
        if (weatherSpec == null) {
            LOG.warn("No weather in weather instance");
            return null;
        }
        switch (path.hashCode()) {
            case -1469278128:
                if (path.equals("/weather/v2/current")) {
                    c = 2;
                    break;
                }
                c = 65535;
                break;
            case 1002866961:
                if (path.equals("/weather/v2/forecast/day")) {
                    c = 0;
                    break;
                }
                c = 65535;
                break;
            case 1024237327:
                if (path.equals("/weather/v2/forecast/hour")) {
                    c = 1;
                    break;
                }
                c = 65535;
                break;
            default:
                c = 65535;
                break;
        }
        switch (c) {
            case 0:
                getQueryNum(query, "lat", 0);
                getQueryNum(query, "lon", 0);
                int duration = getQueryNum(query, "duration", 5);
                String tempUnit = getQueryString(query, "tempUnit", "CELSIUS");
                getQueryString(query, "provider", "dci");
                String speedUnit = getQueryString(query, "speedUnit", "KILOMETERS_PER_HOUR");
                List<WeatherForecastDay> ret = new ArrayList<>(duration);
                GregorianCalendar date = new GregorianCalendar();
                date.setTime(new Date(weatherSpec.timestamp * 1000));
                ret.add(new WeatherForecastDay(date, weatherSpec.todayAsDaily(), tempUnit, speedUnit));
                for (int i = 0; i < Math.min(duration, weatherSpec.forecasts.size()) - 1; i++) {
                    date.add(5, 1);
                    ret.add(new WeatherForecastDay(date, weatherSpec.forecasts.get(i), tempUnit, speedUnit));
                }
                weatherData = ret;
                break;
            case 1:
                getQueryNum(query, "lat", 0);
                getQueryNum(query, "lon", 0);
                int duration2 = getQueryNum(query, "duration", 13);
                String speedUnit2 = getQueryString(query, "speedUnit", "METERS_PER_SECOND");
                String tempUnit2 = getQueryString(query, "tempUnit", "CELSIUS");
                getQueryString(query, "provider", "dci");
                getQueryString(query, "timesOfInterest", "");
                List<WeatherForecastHour> ret2 = new ArrayList<>(duration2);
                for (int i2 = 0; i2 < Math.min(duration2, weatherSpec.hourly.size()); i2++) {
                    ret2.add(new WeatherForecastHour(weatherSpec.hourly.get(i2), tempUnit2, speedUnit2));
                }
                weatherData = ret2;
                break;
            case 2:
                getQueryNum(query, "lat", 0);
                getQueryNum(query, "lon", 0);
                String tempUnit3 = getQueryString(query, "tempUnit", "CELSIUS");
                String speedUnit3 = getQueryString(query, "speedUnit", "METERS_PER_SECOND");
                getQueryString(query, "provider", "dci");
                weatherData = new WeatherForecastCurrent(weatherSpec, tempUnit3, speedUnit3);
                break;
            default:
                LOG.warn("Unknown weather path {}", path);
                return null;
        }
        String json = GSON.toJson(weatherData);
        LOG.debug("Weather response: {}", json);
        GarminHttpResponse response = new GarminHttpResponse();
        response.setStatus(200);
        response.setBody(json.getBytes(StandardCharsets.UTF_8));
        response.getHeaders().put(HttpHeaderParser.HEADER_CONTENT_TYPE, "application/json");
        return response;
    }

    private static int getQueryNum(Map<String, String> query, String key, int defaultValue) {
        String str = query.get(key);
        if (str != null) {
            return Integer.parseInt(str);
        }
        return defaultValue;
    }

    private static String getQueryString(Map<String, String> query, String key, String defaultValue) {
        String str = query.get(key);
        if (str != null) {
            return str;
        }
        return defaultValue;
    }

    /* loaded from: classes4.dex */
    public static class WeatherForecastDay {
        public int dayOfWeek;
        public Integer epochSunrise;
        public Integer epochSunset;
        public WeatherValue high;
        public Integer humidity;
        public Integer icon;
        public WeatherValue low;
        public Integer precipProb;
        public Wind wind;
        public String description = "Unknown";
        public String summary = "Unknown";

        public WeatherForecastDay(GregorianCalendar date, WeatherSpec.Daily dailyForecast, String tempUnit, String speedUnit) {
            this.dayOfWeek = BLETypeConversions.dayOfWeekToRawBytes(date);
            this.high = WeatherHandler.getTemperature(dailyForecast.maxTemp, tempUnit);
            this.low = WeatherHandler.getTemperature(dailyForecast.minTemp, tempUnit);
            this.precipProb = Integer.valueOf(dailyForecast.precipProbability);
            this.icon = Integer.valueOf(WeatherHandler.mapToGarminCondition(dailyForecast.conditionCode));
            if (dailyForecast.sunRise != 0 && dailyForecast.sunSet != 0) {
                this.epochSunrise = Integer.valueOf(dailyForecast.sunRise);
                this.epochSunset = Integer.valueOf(dailyForecast.sunSet);
            } else {
                Location lastKnownLocation = new CurrentPosition().getLastKnownLocation();
                SunriseTransitSet sunriseTransitSet = SPA.calculateSunriseTransitSet(GregorianCalendarRetargetClass.toZonedDateTime(date), lastKnownLocation.getLatitude(), lastKnownLocation.getLongitude(), DeltaT.estimate(GregorianCalendarRetargetClass.toZonedDateTime(date).toLocalDate()));
                if (sunriseTransitSet.getSunrise() != null) {
                    this.epochSunrise = Integer.valueOf((int) sunriseTransitSet.getSunrise().toInstant().getEpochSecond());
                }
                if (sunriseTransitSet.getSunset() != null) {
                    this.epochSunset = Integer.valueOf((int) sunriseTransitSet.getSunset().toInstant().getEpochSecond());
                }
            }
            this.wind = new Wind(WeatherHandler.getSpeed(dailyForecast.windSpeed, speedUnit), dailyForecast.windDirection);
            this.humidity = Integer.valueOf(dailyForecast.humidity);
        }
    }

    /* loaded from: classes4.dex */
    public static class WeatherForecastHour {
        public Object airQuality;
        public Integer cloudCover;
        public String description = "Unknown";
        public WeatherValue dewPoint;
        public int epochSeconds;
        public WeatherValue feelsLikeTemperature;
        public Integer icon;
        public Integer precipProb;
        public WeatherValue pressure;
        public Integer relativeHumidity;
        public WeatherValue temp;
        public Float uvIndex;
        public WeatherValue visibility;
        public Wind wind;

        public WeatherForecastHour(WeatherSpec.Hourly hourlyForecast, String tempUnit, String speedUnit) {
            this.epochSeconds = hourlyForecast.timestamp;
            this.temp = WeatherHandler.getTemperature(hourlyForecast.temp, tempUnit);
            this.precipProb = Integer.valueOf(hourlyForecast.precipProbability);
            this.wind = new Wind(WeatherHandler.getSpeed(hourlyForecast.windSpeed, speedUnit), hourlyForecast.windDirection);
            this.icon = Integer.valueOf(WeatherHandler.mapToGarminCondition(hourlyForecast.conditionCode));
            this.uvIndex = Float.valueOf(hourlyForecast.uvIndex);
            this.relativeHumidity = Integer.valueOf(hourlyForecast.humidity);
        }
    }

    /* loaded from: classes4.dex */
    public static class WeatherForecastCurrent {
        public String description;
        public WeatherValue dewPoint;
        public Integer epochSeconds;
        public WeatherValue feelsLikeTemperature;
        public Integer icon;
        public String locationName;
        public WeatherValue pressure;
        public WeatherValue pressureChange = new WeatherValue(Float.valueOf(0.0f), "INCHES_OF_MERCURY");
        public Integer relativeHumidity;
        public WeatherValue temperature;
        public WeatherValue visibility;
        public Wind wind;

        public WeatherForecastCurrent(WeatherSpec weatherSpec, String tempUnit, String speedUnit) {
            this.epochSeconds = Integer.valueOf(weatherSpec.timestamp);
            this.temperature = WeatherHandler.getTemperature(weatherSpec.currentTemp, tempUnit);
            this.description = weatherSpec.currentCondition;
            this.icon = Integer.valueOf(WeatherHandler.mapToGarminCondition(weatherSpec.currentConditionCode));
            this.feelsLikeTemperature = WeatherHandler.getTemperature(weatherSpec.currentTemp, tempUnit);
            this.dewPoint = WeatherHandler.getTemperature(weatherSpec.dewPoint, tempUnit);
            this.relativeHumidity = Integer.valueOf(weatherSpec.currentHumidity);
            this.wind = new Wind(WeatherHandler.getSpeed(weatherSpec.windSpeed, speedUnit), weatherSpec.windDirection);
            this.locationName = weatherSpec.location;
            this.visibility = new WeatherValue(Float.valueOf(weatherSpec.visibility), "METER");
            this.pressure = new WeatherValue(Double.valueOf(weatherSpec.pressure * 0.02953d), "INCHES_OF_MERCURY");
        }
    }

    /* loaded from: classes4.dex */
    public static class WeatherValue {
        public String units;
        public Number value;

        public WeatherValue(Number value, String units) {
            this.value = value;
            this.units = units;
        }
    }

    /* loaded from: classes4.dex */
    public static class Wind {
        public Integer direction;
        public String directionString;
        public WeatherValue speed;

        public Wind(WeatherValue speed, int direction) {
            this.speed = speed;
            this.directionString = WeatherHandler.getWindDirection(direction);
            this.direction = Integer.valueOf(direction);
        }
    }

    public static String getWindDirection(int degrees) {
        int degrees2 = ((degrees % 360) + 360) % 360;
        String[] directions = {"N", "NE", "E", "SE", "S", "SW", "W", "NW"};
        int index = (int) Math.round((degrees2 % 360.0d) / 45.0d);
        return directions[index % 8];
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    public static WeatherValue getTemperature(int kelvin, String unit) {
        char c;
        switch (unit.hashCode()) {
            case -2081708919:
                if (unit.equals("KELVIN")) {
                    c = 1;
                    break;
                }
                c = 65535;
                break;
            case 347343446:
                if (unit.equals("FAHRENHEIT")) {
                    c = 0;
                    break;
                }
                c = 65535;
                break;
            case 1381349022:
                if (unit.equals("CELSIUS")) {
                    c = 2;
                    break;
                }
                c = 65535;
                break;
            default:
                c = 65535;
                break;
        }
        switch (c) {
            case 0:
                return new WeatherValue(Double.valueOf(WeatherUtils.celsiusToFahrenheit(kelvin - 273.15d)), "FAHRENHEIT");
            case 1:
                return new WeatherValue(Integer.valueOf(kelvin), "KELVIN");
            default:
                return new WeatherValue(Double.valueOf(kelvin - 273.15d), "CELSIUS");
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    public static WeatherValue getSpeed(float kmph, String unit) {
        char c;
        switch (unit.hashCode()) {
            case 1321707770:
                if (unit.equals("KILOMETERS_PER_HOUR")) {
                    c = 1;
                    break;
                }
                c = 65535;
                break;
            case 1478601547:
                if (unit.equals("METERS_PER_SECOND")) {
                    c = 0;
                    break;
                }
                c = 65535;
                break;
            default:
                c = 65535;
                break;
        }
        switch (c) {
            case 0:
                return new WeatherValue(Double.valueOf(kmph / 3.6d), "METERS_PER_SECOND");
            default:
                return new WeatherValue(Float.valueOf(kmph), "KILOMETERS_PER_HOUR");
        }
    }

    public static int mapToGarminCondition(int openWeatherMapCondition) {
        switch (openWeatherMapCondition) {
            case 200:
            case 201:
            case 202:
            case 210:
            case 211:
            case 212:
            case 221:
            case 230:
            case 231:
            case 232:
                return 27;
            case 300:
            case 301:
            case 302:
            case 310:
            case 311:
            case 312:
            case 313:
            case 314:
            case 321:
            case 500:
            case 501:
            case 502:
            case 503:
            case 504:
            case 520:
            case 521:
            case 522:
            case 531:
                return 17;
            case 511:
            case 615:
            case 616:
            case TypedValues.Custom.TYPE_REFERENCE /* 906 */:
                return 40;
            case 600:
            case 601:
            case TypedValues.MotionType.TYPE_QUANTIZE_MOTION_PHASE /* 602 */:
            case TypedValues.MotionType.TYPE_QUANTIZE_INTERPOLATOR_TYPE /* 611 */:
            case TypedValues.MotionType.TYPE_QUANTIZE_INTERPOLATOR_ID /* 612 */:
            case 620:
            case 621:
            case 622:
                return 38;
            case TypedValues.TransitionType.TYPE_FROM /* 701 */:
            case 711:
            case 721:
            case 731:
            case 741:
            case 751:
            case 761:
            case 762:
                return 47;
            case 771:
            case 781:
            case 900:
            case 901:
            case TypedValues.Custom.TYPE_COLOR /* 902 */:
            case 960:
            case 961:
            case 962:
                return 46;
            case ExternalViewProviderService.Provider.DEFAULT_WINDOW_FLAGS /* 800 */:
                return 5;
            case 801:
            case 802:
                return 8;
            case 803:
                return 15;
            case 804:
                return 15;
            case TypedValues.Custom.TYPE_BOOLEAN /* 904 */:
                return 5;
            case TypedValues.Custom.TYPE_DIMENSION /* 905 */:
            case 951:
            case 952:
            case 953:
            case 954:
            case 955:
            case 956:
            case 957:
            case 958:
            case 959:
                return 46;
            default:
                return 35;
        }
    }
}
