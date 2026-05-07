package id.icapps.savera.service.devices.huami.zeppos;

import android.location.Location;
import androidx.constraintlayout.core.motion.utils.TypedValues;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import com.google.gson.JsonSerializationContext;
import com.google.gson.JsonSerializer;
import id.icapps.savera.devices.hplus.HPlusWeatherCode;
import id.icapps.savera.devices.huami.HuamiWeatherConditions;
import id.icapps.savera.model.ActivitySummaryEntries;
import id.icapps.savera.model.DeviceService;
import id.icapps.savera.model.Weather;
import id.icapps.savera.model.WeatherSpec;
import id.icapps.savera.service.devices.pebble.webview.CurrentPosition;
import java.lang.reflect.Type;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TimeZone;
import net.e175.klaus.solarpositioning.DeltaT;
import net.e175.klaus.solarpositioning.SPA;
import net.e175.klaus.solarpositioning.SunriseTransitSet;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import p010j$.time.LocalDate;
import p010j$.time.format.DateTimeFormatter;
import p010j$.util.DesugarDate;
import p010j$.util.GregorianCalendarRetargetClass;

/* loaded from: classes10.dex */
public class ZeppOsWeather {
    public static final int CLOUDY = 2;
    public static final int DENSE_FOG = 32;
    public static final int DUST = 29;
    public static final int EXTRAORDINARY_RAINSTORM = 12;
    public static final int FOG = 18;
    public static final int FREEZING_RAIN = 19;
    public static final int HAIL = 5;
    public static final int HEAVY_RAIN = 9;
    public static final int HEAVY_RAINSTORM = 11;
    public static final int HEAVY_RAIN_TO_RAINSTORM = 23;
    public static final int HEAVY_SNOW = 16;
    public static final int HEAVY_SNOW_TO_SNOWSTORM = 28;
    public static final int HEAVY_TO_SEVERE_STORM = 25;
    public static final int LIGHT_RAIN = 7;
    public static final int LIGHT_SNOW = 14;
    public static final int LIGHT_TO_MODERATE_RAIN = 21;
    public static final int LIGHT_TO_MODERATE_SNOW = 26;
    public static final int MODERATE_RAIN = 8;
    public static final int MODERATE_SNOW = 15;
    public static final int MODERATE_TO_HEAVY_RAIN = 22;
    public static final int MODERATE_TO_HEAVY_SNOW = 27;
    public static final int RAINSTORM = 10;
    public static final int RAINSTORM_TO_HEAVY_RAIN = 24;
    public static final int RAIN_WITH_SUN = 3;
    public static final int SANDSTORM = 20;
    public static final int SAND_BLOWING = 30;
    public static final int SLEET = 6;
    public static final int SNOW = 33;
    public static final int SNOWSTORM = 17;
    public static final int SNOW_SHOWER_WITH_SOME_SUN = 13;
    public static final int SOME_CLOUDS = 1;
    public static final int STRONG_SANDSTORM = 31;
    public static final int SUNNY = 0;
    public static final int THUNDERSTORM = 4;
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) ZeppOsWeather.class);
    private static final Gson GSON = new GsonBuilder().serializeNulls().setDateFormat("yyyy-MM-dd'T'HH:mm:ssZ").registerTypeAdapter(LocalDate.class, new LocalDateSerializer()).registerTypeAdapter(ForecastResponse.class, new ForecastResponse.Serializer()).registerTypeAdapter(MoonRiseSet.class, new MoonRiseSet.Serializer()).registerTypeAdapter(Range.class, new Range.Serializer()).registerTypeAdapter(IndexResponse.class, new IndexResponse.Serializer()).registerTypeAdapter(IndexEntry.class, new IndexEntry.Serializer()).registerTypeAdapter(CurrentResponse.class, new CurrentResponse.Serializer()).registerTypeAdapter(CurrentWeatherModel.class, new CurrentWeatherModel.Serializer()).registerTypeAdapter(AqiModel.class, new AqiModel.Serializer()).registerTypeAdapter(UnitValue.class, new UnitValue.Serializer()).registerTypeAdapter(HourlyResponse.class, new HourlyResponse.Serializer()).registerTypeAdapter(AlertsResponse.class, new AlertsResponse.Serializer()).registerTypeAdapter(TideResponse.class, new TideResponse.Serializer()).registerTypeAdapter(TideDataEntry.class, new TideDataEntry.Serializer()).registerTypeAdapter(TideTableEntry.class, new TideTableEntry.Serializer()).registerTypeAdapter(TideHourlyEntry.class, new TideHourlyEntry.Serializer()).create();

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    public static Response handleHttpRequest(String path, Map<String, String> query) {
        char c;
        WeatherSpec weatherSpec = Weather.getInstance().getWeatherSpec();
        if (weatherSpec == null) {
            LOG.error("No weather in weather instance");
            return new ErrorResponse(HPlusWeatherCode.SLEET, -2001, "Not found");
        }
        switch (path.hashCode()) {
            case -1744936152:
                if (path.equals("/weather/index")) {
                    c = 1;
                    break;
                }
                c = 65535;
                break;
            case -1302891360:
                if (path.equals("/weather/tide")) {
                    c = 5;
                    break;
                }
                c = 65535;
                break;
            case 985126875:
                if (path.equals("/weather/forecast/hourly")) {
                    c = 3;
                    break;
                }
                c = 65535;
                break;
            case 1510716161:
                if (path.equals("/weather/alerts")) {
                    c = 4;
                    break;
                }
                c = 65535;
                break;
            case 1588349444:
                if (path.equals("/weather/v2/forecast")) {
                    c = 0;
                    break;
                }
                c = 65535;
                break;
            case 1632221775:
                if (path.equals("/weather/current")) {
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
                int forecastDays = getQueryNum(query, "days", 10);
                return new ForecastResponse(weatherSpec, forecastDays);
            case 1:
                int indexDays = getQueryNum(query, "days", 3);
                return new IndexResponse(weatherSpec, indexDays);
            case 2:
                return new CurrentResponse(weatherSpec);
            case 3:
                int hours = getQueryNum(query, ActivitySummaryEntries.UNIT_HOURS, 72);
                return new HourlyResponse(weatherSpec, hours);
            case 4:
                return new AlertsResponse(weatherSpec);
            case 5:
                int tideDays = getQueryNum(query, "days", 10);
                return new TideResponse(weatherSpec, tideDays);
            default:
                LOG.error("Unknown weather path {}", path);
                return new ErrorResponse(HPlusWeatherCode.SLEET, -2001, "Not found");
        }
    }

    private static int getQueryNum(Map<String, String> query, String key, int defaultValue) {
        String daysStr = query.get(key);
        if (daysStr != null) {
            return Integer.parseInt(daysStr);
        }
        return defaultValue;
    }

    /* loaded from: classes10.dex */
    private static class RawJsonStringResponse extends Response {
        private final String content;

        public RawJsonStringResponse(String content) {
            this.content = content;
        }

        @Override // id.icapps.savera.service.devices.huami.zeppos.ZeppOsWeather.Response
        public String toJson() {
            return this.content;
        }
    }

    /* loaded from: classes10.dex */
    public static class ErrorResponse extends Response {
        private final int errorCode;
        private final int httpStatusCode;
        private final String message;

        public ErrorResponse(int httpStatusCode, int errorCode, String message) {
            this.httpStatusCode = httpStatusCode;
            this.errorCode = errorCode;
            this.message = message;
        }

        @Override // id.icapps.savera.service.devices.huami.zeppos.ZeppOsWeather.Response
        public int getHttpStatusCode() {
            return this.httpStatusCode;
        }

        public int getErrorCode() {
            return this.errorCode;
        }

        public String getMessage() {
            return this.message;
        }
    }

    /* loaded from: classes10.dex */
    public static abstract class Response {
        public int getHttpStatusCode() {
            return 200;
        }

        public String toJson() {
            return ZeppOsWeather.GSON.toJson(this);
        }
    }

    /* loaded from: classes10.dex */
    public static class ForecastResponse extends Response {
        public Date pubTime;
        public List<String> humidity = new ArrayList();
        public List<Range> temperature = new ArrayList();
        public List<Range> weather = new ArrayList();
        public List<Range> windDirection = new ArrayList();
        public List<Range> sunRiseSet = new ArrayList();
        public List<Range> windSpeed = new ArrayList();
        public MoonRiseSet moonRiseSet = new MoonRiseSet();
        public List<Object> airQualities = new ArrayList();

        public ForecastResponse(WeatherSpec weatherSpec, int days) {
            int actualDays;
            int i;
            WeatherSpec weatherSpec2 = weatherSpec;
            int actualDays2 = Math.min(weatherSpec2.forecasts.size(), days - 1);
            this.pubTime = new Date(weatherSpec2.timestamp * 1000);
            Calendar calendar = GregorianCalendar.getInstance();
            calendar.setTime(this.pubTime);
            Location lastKnownLocation = new CurrentPosition().getLastKnownLocation();
            GregorianCalendar sunriseDate = new GregorianCalendar();
            sunriseDate.setTime(calendar.getTime());
            this.temperature.add(new Range(weatherSpec2.todayMinTemp - 273, weatherSpec2.todayMaxTemp - 273));
            String currentWeatherCode = String.valueOf(ZeppOsWeather.mapToZeppOsWeatherCode(weatherSpec2.currentConditionCode));
            this.weather.add(new Range(currentWeatherCode, currentWeatherCode));
            if (weatherSpec2.sunRise != 0 && weatherSpec2.sunSet != 0) {
                this.sunRiseSet.add(getSunriseSunset(new Date(weatherSpec2.sunRise * 1000), new Date(weatherSpec2.sunSet * 1000)));
            } else if (weatherSpec.getLocation() != null) {
                this.sunRiseSet.add(getSunriseSunset(sunriseDate, weatherSpec.getLocation()));
            } else {
                this.sunRiseSet.add(getSunriseSunset(sunriseDate, lastKnownLocation));
            }
            sunriseDate.add(5, 1);
            this.windDirection.add(new Range(weatherSpec2.windDirection, weatherSpec2.windDirection));
            this.windSpeed.add(new Range(Math.round(weatherSpec2.windSpeed), Math.round(weatherSpec2.windSpeed)));
            this.moonRiseSet.add(weatherSpec2.moonRise, weatherSpec2.moonSet, weatherSpec2.moonPhase);
            int i2 = 0;
            while (i2 < actualDays2) {
                WeatherSpec.Daily forecast = weatherSpec2.forecasts.get(i2);
                this.temperature.add(new Range(forecast.minTemp - 273, forecast.maxTemp - 273));
                String weatherCode = String.valueOf(ZeppOsWeather.mapToZeppOsWeatherCode(forecast.conditionCode));
                this.weather.add(new Range(weatherCode, weatherCode));
                if (forecast.sunRise == 0 || forecast.sunSet == 0) {
                    actualDays = actualDays2;
                    i = i2;
                    this.sunRiseSet.add(getSunriseSunset(sunriseDate, lastKnownLocation));
                } else {
                    i = i2;
                    actualDays = actualDays2;
                    this.sunRiseSet.add(getSunriseSunset(new Date(forecast.sunRise * 1000), new Date(forecast.sunSet * 1000)));
                }
                sunriseDate.add(5, 1);
                if (forecast.windDirection != -1) {
                    this.windDirection.add(new Range(forecast.windDirection, forecast.windDirection));
                } else {
                    this.windDirection.add(new Range(0, 0));
                }
                if (forecast.windSpeed != -1.0f) {
                    this.windSpeed.add(new Range(Math.round(forecast.windSpeed), Math.round(forecast.windSpeed)));
                } else {
                    this.windSpeed.add(new Range(0, 0));
                }
                this.moonRiseSet.add(forecast.moonRise, forecast.moonSet, forecast.moonPhase);
                i2 = i + 1;
                weatherSpec2 = weatherSpec;
                actualDays2 = actualDays;
            }
        }

        private Range getSunriseSunset(GregorianCalendar date, Location location) {
            SunriseTransitSet sunriseTransitSet = SPA.calculateSunriseTransitSet(GregorianCalendarRetargetClass.toZonedDateTime(date), location.getLatitude(), location.getLongitude(), DeltaT.estimate(GregorianCalendarRetargetClass.toZonedDateTime(date).toLocalDate()));
            if (sunriseTransitSet.getSunrise() != null && sunriseTransitSet.getSunset() != null) {
                return getSunriseSunset(DesugarDate.from(sunriseTransitSet.getSunrise().toInstant()), DesugarDate.from(sunriseTransitSet.getSunset().toInstant()));
            }
            return getSunriseSunset(new Date(), new Date());
        }

        private Range getSunriseSunset(Date sunRise, Date sunSet) {
            SimpleDateFormat sunRiseSetSdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.ROOT);
            sunRiseSetSdf.setTimeZone(TimeZone.getDefault());
            String from = sunRiseSetSdf.format(sunRise);
            String to = sunRiseSetSdf.format(sunSet);
            return new Range(from, to);
        }

        /* loaded from: classes10.dex */
        public static class Serializer implements JsonSerializer<ForecastResponse> {
            @Override // com.google.gson.JsonSerializer
            public JsonElement serialize(ForecastResponse obj, Type type, JsonSerializationContext context) {
                JsonObject object = new JsonObject();
                object.add("pubTime", context.serialize(obj.pubTime));
                object.add("humidity", context.serialize(obj.humidity));
                object.add("temperature", context.serialize(obj.temperature));
                object.add(DeviceService.EXTRA_WEATHER, context.serialize(obj.weather));
                object.add("windDirection", context.serialize(obj.windDirection));
                object.add("sunRiseSet", context.serialize(obj.sunRiseSet));
                object.add("windSpeed", context.serialize(obj.windSpeed));
                object.add("moonRiseSet", context.serialize(obj.moonRiseSet));
                object.add("airQualities", context.serialize(obj.airQualities));
                return object;
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: classes10.dex */
    public static class MoonRiseSet {
        public List<String> moonPhaseValue;
        public List<Range> moonRise;

        private MoonRiseSet() {
            this.moonPhaseValue = new ArrayList();
            this.moonRise = new ArrayList();
        }

        /* loaded from: classes10.dex */
        public static class Serializer implements JsonSerializer<MoonRiseSet> {
            @Override // com.google.gson.JsonSerializer
            public JsonElement serialize(MoonRiseSet obj, Type type, JsonSerializationContext context) {
                JsonObject object = new JsonObject();
                object.add("moonPhaseValue", context.serialize(obj.moonPhaseValue));
                object.add("moonRise", context.serialize(obj.moonRise));
                return object;
            }
        }

        public void add(int rise, int set, int phase) {
            this.moonPhaseValue.add(String.valueOf(phase));
            SimpleDateFormat moonRiseSetSdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.ROOT);
            moonRiseSetSdf.setTimeZone(TimeZone.getDefault());
            String from = moonRiseSetSdf.format(new Date(rise * 1000));
            String to = moonRiseSetSdf.format(new Date(set * 1000));
            this.moonRise.add(new Range(from, to));
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: classes10.dex */
    public static class Range {
        public String from;

        /* renamed from: to */
        public String f681to;

        public Range(String from, String to) {
            this.from = from;
            this.f681to = to;
        }

        public Range(int from, int to) {
            this.from = String.valueOf(from);
            this.f681to = String.valueOf(to);
        }

        /* loaded from: classes10.dex */
        public static class Serializer implements JsonSerializer<Range> {
            @Override // com.google.gson.JsonSerializer
            public JsonElement serialize(Range obj, Type type, JsonSerializationContext context) {
                JsonObject object = new JsonObject();
                object.add(TypedValues.TransitionType.S_FROM, context.serialize(obj.from));
                object.add(TypedValues.TransitionType.S_TO, context.serialize(obj.f681to));
                return object;
            }
        }
    }

    /* loaded from: classes10.dex */
    public static class IndexResponse extends Response {
        public List<IndexEntry> dataList = new ArrayList();
        public Date pubTime;

        public IndexResponse(WeatherSpec weatherSpec, int days) {
            this.pubTime = new Date(weatherSpec.timestamp * 1000);
        }

        /* loaded from: classes10.dex */
        public static class Serializer implements JsonSerializer<IndexResponse> {
            @Override // com.google.gson.JsonSerializer
            public JsonElement serialize(IndexResponse obj, Type type, JsonSerializationContext context) {
                JsonObject object = new JsonObject();
                object.add("pubTime", context.serialize(obj.pubTime));
                object.add("dataList", context.serialize(obj.dataList));
                return object;
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: classes10.dex */
    public static class IndexEntry {
        public String cwi;
        public LocalDate date;

        /* renamed from: fi */
        public String f680fi;
        public String osi;
        public Object pai;
        public String uvi;

        private IndexEntry() {
        }

        /* loaded from: classes10.dex */
        public static class Serializer implements JsonSerializer<IndexEntry> {
            @Override // com.google.gson.JsonSerializer
            public JsonElement serialize(IndexEntry obj, Type type, JsonSerializationContext context) {
                JsonObject object = new JsonObject();
                object.add("date", context.serialize(obj.date));
                object.add("osi", context.serialize(obj.osi));
                object.add("uvi", context.serialize(obj.uvi));
                object.add("pai", context.serialize(obj.pai));
                object.add("cwi", context.serialize(obj.cwi));
                object.add("fi", context.serialize(obj.f680fi));
                return object;
            }
        }
    }

    /* loaded from: classes10.dex */
    public static class CurrentResponse extends Response {
        public AqiModel aqiModel;
        public CurrentWeatherModel currentWeatherModel;

        public CurrentResponse(WeatherSpec weatherSpec) {
            this.currentWeatherModel = new CurrentWeatherModel(weatherSpec);
            this.aqiModel = new AqiModel(weatherSpec);
        }

        /* loaded from: classes10.dex */
        public static class Serializer implements JsonSerializer<CurrentResponse> {
            @Override // com.google.gson.JsonSerializer
            public JsonElement serialize(CurrentResponse obj, Type type, JsonSerializationContext context) {
                JsonObject object = new JsonObject();
                object.add("currentWeatherModel", context.serialize(obj.currentWeatherModel));
                object.add("aqiModel", context.serialize(obj.aqiModel));
                return object;
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: classes10.dex */
    public static class CurrentWeatherModel {
        public UnitValue humidity;
        public UnitValue pressure;
        public Date pubTime;
        public UnitValue temperature;
        public String uvIndex;
        public UnitValue visibility;
        public String weather;
        public Wind wind;

        public CurrentWeatherModel(WeatherSpec weatherSpec) {
            this.humidity = new UnitValue(Unit.PERCENTAGE, weatherSpec.currentHumidity);
            this.pressure = new UnitValue(Unit.PRESSURE_MB, Math.round(weatherSpec.pressure));
            this.pubTime = new Date(weatherSpec.timestamp * 1000);
            this.temperature = new UnitValue(Unit.TEMPERATURE_C, weatherSpec.currentTemp - 273);
            this.uvIndex = String.valueOf(Math.round(weatherSpec.uvIndex));
            this.visibility = new UnitValue(Unit.KM, Math.round(weatherSpec.visibility / 1000.0f));
            this.weather = String.valueOf(ZeppOsWeather.mapToZeppOsWeatherCode(weatherSpec.currentConditionCode));
            this.wind = new Wind(weatherSpec.windDirection, Math.round(weatherSpec.windSpeed));
        }

        /* loaded from: classes10.dex */
        public static class Serializer implements JsonSerializer<CurrentWeatherModel> {
            @Override // com.google.gson.JsonSerializer
            public JsonElement serialize(CurrentWeatherModel obj, Type type, JsonSerializationContext context) {
                JsonObject object = new JsonObject();
                object.add("humidity", context.serialize(obj.humidity));
                object.add("pressure", context.serialize(obj.pressure));
                object.add("pubTime", context.serialize(obj.pubTime));
                object.add("temperature", context.serialize(obj.temperature));
                object.add("uvIndex", context.serialize(obj.uvIndex));
                object.add("visibility", context.serialize(obj.visibility));
                object.add(DeviceService.EXTRA_WEATHER, context.serialize(obj.weather));
                object.add("wind", context.serialize(obj.wind));
                return object;
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: classes10.dex */
    public static class AqiModel {
        public String aqi;

        /* renamed from: co */
        public String f678co;
        public String no2;

        /* renamed from: o3 */
        public String f679o3;
        public String pm10;
        public String pm25;
        public Date pubTime;
        public String so2;

        public AqiModel(WeatherSpec weatherSpec) {
            if (weatherSpec.airQuality == null) {
                return;
            }
            this.aqi = String.valueOf(weatherSpec.airQuality.aqi);
            this.f678co = String.format(Locale.ROOT, "%.1f", Float.valueOf(weatherSpec.airQuality.coAqi));
            this.no2 = String.format(Locale.ROOT, "%.1f", Float.valueOf(weatherSpec.airQuality.no2Aqi));
            this.f679o3 = String.format(Locale.ROOT, "%.1f", Float.valueOf(weatherSpec.airQuality.o3Aqi));
            this.pm10 = String.valueOf(Math.round(weatherSpec.airQuality.pm10Aqi));
            this.pm25 = String.valueOf(Math.round(weatherSpec.airQuality.pm25Aqi));
            this.pubTime = new Date(weatherSpec.timestamp * 1000);
            this.so2 = String.format(Locale.ROOT, "%.1f", Float.valueOf(weatherSpec.airQuality.so2Aqi));
        }

        /* loaded from: classes10.dex */
        public static class Serializer implements JsonSerializer<AqiModel> {
            @Override // com.google.gson.JsonSerializer
            public JsonElement serialize(AqiModel obj, Type type, JsonSerializationContext context) {
                JsonObject object = new JsonObject();
                object.add("aqi", context.serialize(obj.aqi));
                object.add("co", context.serialize(obj.f678co));
                object.add("no2", context.serialize(obj.no2));
                object.add("o3", context.serialize(obj.f679o3));
                object.add("pm10", context.serialize(obj.pm10));
                object.add("pm25", context.serialize(obj.pm25));
                object.add("pubTime", context.serialize(obj.pubTime));
                object.add("so2", context.serialize(obj.so2));
                return object;
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: classes10.dex */
    public static class TideResponse extends Response {
        public String poiKey;
        public String poiName;
        public Date pubTime;
        public List<TideDataEntry> tideData = new ArrayList();

        public TideResponse(WeatherSpec weatherSpec, int tideDays) {
            this.pubTime = new Date(weatherSpec.timestamp * 1000);
            Calendar pubTimeDate = Calendar.getInstance();
            pubTimeDate.setTime(this.pubTime);
            LocalDate tideDate = LocalDate.m678of(pubTimeDate.get(1), pubTimeDate.get(2) + 1, pubTimeDate.get(5));
            int i = 0;
            while (i < tideDays) {
                TideDataEntry tideDataEntry = new TideDataEntry();
                tideDataEntry.date = tideDate;
                this.tideData.add(tideDataEntry);
                i++;
                tideDate = tideDate.plusDays(1L);
            }
        }

        /* loaded from: classes10.dex */
        public static class Serializer implements JsonSerializer<TideResponse> {
            @Override // com.google.gson.JsonSerializer
            public JsonElement serialize(TideResponse obj, Type type, JsonSerializationContext context) {
                JsonObject object = new JsonObject();
                object.add("pubTime", context.serialize(obj.pubTime));
                object.add("poiName", context.serialize(obj.poiName));
                object.add("poiKey", context.serialize(obj.poiKey));
                object.add("tideData", context.serialize(obj.tideData));
                return object;
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: classes10.dex */
    public static class TideDataEntry {
        public LocalDate date;
        public List<TideHourlyEntry> tideHourly;
        public List<TideTableEntry> tideTable;

        private TideDataEntry() {
            this.tideTable = new ArrayList();
            this.tideHourly = new ArrayList();
        }

        /* loaded from: classes10.dex */
        public static class Serializer implements JsonSerializer<TideDataEntry> {
            @Override // com.google.gson.JsonSerializer
            public JsonElement serialize(TideDataEntry obj, Type type, JsonSerializationContext context) {
                JsonObject object = new JsonObject();
                object.add("date", context.serialize(obj.date));
                object.add("tideTable", context.serialize(obj.tideTable));
                object.add("tideHourly", context.serialize(obj.tideHourly));
                return object;
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: classes10.dex */
    public static class TideTableEntry {
        public Date fxTime;
        public String height;
        public String type;

        private TideTableEntry() {
        }

        /* loaded from: classes10.dex */
        public static class Serializer implements JsonSerializer<TideTableEntry> {
            @Override // com.google.gson.JsonSerializer
            public JsonElement serialize(TideTableEntry obj, Type type, JsonSerializationContext context) {
                JsonObject object = new JsonObject();
                object.add("fxTime", context.serialize(obj.fxTime));
                object.add("height", context.serialize(obj.height));
                object.add("type", context.serialize(obj.type));
                return object;
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: classes10.dex */
    public static class TideHourlyEntry {
        public Date fxTime;
        public String height;

        private TideHourlyEntry() {
        }

        /* loaded from: classes10.dex */
        public static class Serializer implements JsonSerializer<TideHourlyEntry> {
            @Override // com.google.gson.JsonSerializer
            public JsonElement serialize(TideHourlyEntry obj, Type type, JsonSerializationContext context) {
                JsonObject object = new JsonObject();
                object.add("fxTime", context.serialize(obj.fxTime));
                object.add("height", context.serialize(obj.height));
                return object;
            }
        }
    }

    /* loaded from: classes10.dex */
    private enum Unit {
        PRESSURE_MB("mb"),
        PERCENTAGE(ActivitySummaryEntries.UNIT_PERCENTAGE),
        TEMPERATURE_C("℃"),
        WIND_DEGREES("°"),
        KM(ActivitySummaryEntries.UNIT_KILOMETERS),
        KPH("km/h");

        private final String value;

        Unit(String value) {
            this.value = value;
        }

        public String getValue() {
            return this.value;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: classes10.dex */
    public static class UnitValue {
        public String unit;
        public String value;

        public UnitValue(Unit unit, String value) {
            this.unit = unit.getValue();
            this.value = value;
        }

        public UnitValue(Unit unit, int value) {
            this.unit = unit.getValue();
            this.value = String.valueOf(value);
        }

        /* loaded from: classes10.dex */
        public static class Serializer implements JsonSerializer<UnitValue> {
            @Override // com.google.gson.JsonSerializer
            public JsonElement serialize(UnitValue obj, Type type, JsonSerializationContext context) {
                JsonObject object = new JsonObject();
                object.add("unit", context.serialize(obj.unit));
                object.add("value", context.serialize(obj.value));
                return object;
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: classes10.dex */
    public static class Wind {
        public UnitValue direction;
        public UnitValue speed;

        public Wind(int direction, int speed) {
            this.direction = new UnitValue(Unit.WIND_DEGREES, direction);
            this.speed = new UnitValue(Unit.KPH, Math.round(speed));
        }
    }

    /* loaded from: classes10.dex */
    public static class HourlyResponse extends Response {
        public Date pubTime;
        public List<String> weather = new ArrayList();
        public List<String> temperature = new ArrayList();
        public List<String> humidity = new ArrayList();
        public List<Date> fxTime = new ArrayList();
        public List<String> windDirection = new ArrayList();
        public List<String> windSpeed = new ArrayList();
        public List<String> windScale = new ArrayList();

        public HourlyResponse(WeatherSpec weatherSpec, int hours) {
            this.pubTime = new Date(weatherSpec.timestamp * 1000);
            if (weatherSpec.hourly == null || weatherSpec.hourly.isEmpty()) {
                Calendar fxTimeCalendar = Calendar.getInstance();
                fxTimeCalendar.setTime(this.pubTime);
                fxTimeCalendar.set(12, 0);
                fxTimeCalendar.set(13, 0);
                fxTimeCalendar.set(14, 0);
                fxTimeCalendar.add(10, 1);
                for (int i = 0; i < hours; i++) {
                    this.weather.add(String.valueOf(ZeppOsWeather.mapToZeppOsWeatherCode(weatherSpec.currentConditionCode)));
                    this.temperature.add(String.valueOf(weatherSpec.currentTemp - 273));
                    this.humidity.add(String.valueOf(weatherSpec.currentHumidity));
                    this.fxTime.add(fxTimeCalendar.getTime());
                    this.windDirection.add(String.valueOf(weatherSpec.windDirection));
                    this.windSpeed.add(String.valueOf(Math.round(weatherSpec.windSpeed)));
                    this.windScale.add("1-2");
                    fxTimeCalendar.add(10, 1);
                }
                return;
            }
            int i2 = 0;
            Iterator<WeatherSpec.Hourly> it = weatherSpec.hourly.iterator();
            while (it.hasNext()) {
                WeatherSpec.Hourly hourly = it.next();
                if (hourly.timestamp >= weatherSpec.timestamp) {
                    this.weather.add(String.valueOf(ZeppOsWeather.mapToZeppOsWeatherCode(hourly.conditionCode)));
                    this.temperature.add(String.valueOf(hourly.temp - 273));
                    this.humidity.add(String.valueOf(hourly.humidity));
                    this.fxTime.add(new Date(hourly.timestamp * 1000));
                    this.windDirection.add(String.valueOf(hourly.windDirection));
                    this.windSpeed.add(String.valueOf(Math.round(hourly.windSpeed)));
                    this.windScale.add(hourly.windSpeedAsBeaufort() + "-" + hourly.windSpeedAsBeaufort());
                    i2++;
                    if (i2 >= hours) {
                        return;
                    }
                }
            }
        }

        /* loaded from: classes10.dex */
        public static class Serializer implements JsonSerializer<HourlyResponse> {
            @Override // com.google.gson.JsonSerializer
            public JsonElement serialize(HourlyResponse obj, Type type, JsonSerializationContext context) {
                JsonObject object = new JsonObject();
                object.add("pubTime", context.serialize(obj.pubTime));
                object.add(DeviceService.EXTRA_WEATHER, context.serialize(obj.weather));
                object.add("temperature", context.serialize(obj.temperature));
                object.add("humidity", context.serialize(obj.humidity));
                object.add("fxTime", context.serialize(obj.fxTime));
                object.add("windDirection", context.serialize(obj.windDirection));
                object.add("windSpeed", context.serialize(obj.windSpeed));
                object.add("windScale", context.serialize(obj.windScale));
                return object;
            }
        }
    }

    /* loaded from: classes10.dex */
    public static class AlertsResponse extends Response {
        public List<Object> alerts = new ArrayList();

        public AlertsResponse(WeatherSpec weatherSpec) {
        }

        /* loaded from: classes10.dex */
        public static class Serializer implements JsonSerializer<AlertsResponse> {
            @Override // com.google.gson.JsonSerializer
            public JsonElement serialize(AlertsResponse obj, Type type, JsonSerializationContext context) {
                JsonObject object = new JsonObject();
                object.add("alerts", context.serialize(obj.alerts));
                return object;
            }
        }
    }

    /* loaded from: classes10.dex */
    private static class LocalDateSerializer implements JsonSerializer<LocalDate> {
        private LocalDateSerializer() {
        }

        @Override // com.google.gson.JsonSerializer
        public JsonElement serialize(LocalDate src, Type typeOfSrc, JsonSerializationContext context) {
            return new JsonPrimitive(src.format(DateTimeFormatter.ISO_LOCAL_DATE));
        }
    }

    public static int mapToZeppOsWeatherCode(int openWeatherMapCondition) {
        switch (openWeatherMapCondition) {
            case 511:
                return 19;
            case 731:
            case 751:
                return 30;
            case 741:
                return 32;
            case 761:
            case 762:
                return 29;
            default:
                return HuamiWeatherConditions.mapToAmazfitBipWeatherCode(openWeatherMapCondition) & 255;
        }
    }
}
