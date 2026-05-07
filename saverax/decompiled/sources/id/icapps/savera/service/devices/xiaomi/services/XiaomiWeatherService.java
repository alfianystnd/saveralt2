package id.icapps.savera.service.devices.xiaomi.services;

import android.text.TextUtils;
import ch.qos.logback.core.CoreConstants;
import id.icapps.savera.C1661R;
import id.icapps.savera.GBApplication;
import id.icapps.savera.activities.SettingsActivity;
import id.icapps.savera.devices.xiaomi.XiaomiWeatherConditions;
import id.icapps.savera.model.ActivitySummaryEntries;
import id.icapps.savera.model.Weather;
import id.icapps.savera.model.WeatherSpec;
import id.icapps.savera.proto.xiaomi.XiaomiProto;
import id.icapps.savera.service.devices.xiaomi.XiaomiPreferences;
import id.icapps.savera.service.devices.xiaomi.XiaomiSupport;
import id.icapps.savera.util.Prefs;
import id.icapps.savera.util.StringUtils;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import kotlin.time.DurationKt;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes6.dex */
public class XiaomiWeatherService extends AbstractXiaomiService {
    private static final int CMD_ADD_LOCATION = 7;
    private static final int CMD_GET_LOCATIONS = 5;
    private static final int CMD_GET_WEATHER_PREFS = 9;
    private static final int CMD_REMOVE_LOCATIONS = 8;
    private static final int CMD_REQUEST_CONDITIONS_FOR_LOCATION = 3;
    private static final int CMD_SET_CURRENT_WEATHER = 0;
    private static final int CMD_SET_LOCATIONS = 6;
    private static final int CMD_SET_WEATHER_PREFS = 10;
    private static final int CMD_UPDATE_DAILY_FORECAST = 1;
    private static final int CMD_UPDATE_HOURLY_FORECAST = 2;
    public static final int COMMAND_TYPE = 10;
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) XiaomiWeatherService.class);
    private static final int TEMPERATURE_SCALE_CELSIUS = 1;
    private static final int TEMPERATURE_SCALE_FAHRENHEIT = 2;
    private final Set<XiaomiProto.WeatherLocation> cachedWeatherLocations;

    public XiaomiWeatherService(XiaomiSupport support) {
        super(support);
        this.cachedWeatherLocations = new HashSet();
    }

    @Override // id.icapps.savera.service.devices.xiaomi.services.AbstractXiaomiService
    public void initialize() {
        setMeasurementSystem();
        getSupport().sendCommand("get weather locations", 10, 5);
    }

    @Override // id.icapps.savera.service.devices.xiaomi.services.AbstractXiaomiService
    public void handleCommand(XiaomiProto.Command cmd) {
        if (cmd.hasStatus() && cmd.getStatus() != 0) {
            LOG.warn("Received Weather command {} with status code {}", Integer.valueOf(cmd.getSubtype()), Integer.valueOf(cmd.getStatus()));
        }
        switch (cmd.getSubtype()) {
            case 1:
                if (!cmd.hasStatus()) {
                    LOG.warn("Received unexpected response to daily forecast update");
                    return;
                }
                switch (cmd.getStatus()) {
                    case 0:
                        LOG.debug("Successfully sent daily forecast update");
                        return;
                    case 1:
                        LOG.warn("Daily forecasts not supported by device");
                        return;
                    default:
                        LOG.error("Unexpected status code {} in response to daily forecast update", Integer.valueOf(cmd.getStatus()));
                        return;
                }
            case 2:
                if (!cmd.hasStatus()) {
                    LOG.warn("Received unexpected response to hourly forecast update");
                    return;
                }
                switch (cmd.getStatus()) {
                    case 0:
                        LOG.debug("Successfully sent hourly forecast update");
                        return;
                    case 1:
                        LOG.warn("Hourly forecasts not supported by device");
                        return;
                    default:
                        LOG.error("Unexpected status code {} in response to hourly forecast update", Integer.valueOf(cmd.getStatus()));
                        return;
                }
            case 3:
                onConditionRequestReceived(cmd);
                return;
            case 4:
            case 9:
            default:
                LOG.warn("Unhandled weather service command {}", Integer.valueOf(cmd.getSubtype()));
                LOG.debug("Unhandled command content: {}", cmd);
                return;
            case 5:
                onWeatherLocationsReceived(cmd);
                return;
            case 6:
                if (!cmd.hasStatus()) {
                    LOG.warn("Received unexpected response after setting locations");
                    return;
                }
                switch (cmd.getStatus()) {
                    case 0:
                        LOG.debug("Successfully updated location list");
                        return;
                    case 1:
                        LOG.warn("Device reported that setting the location list is not supported!");
                        return;
                    default:
                        LOG.error("Received status code {} for setting location list", Integer.valueOf(cmd.getStatus()));
                        return;
                }
            case 7:
                if (!cmd.hasStatus()) {
                    LOG.warn("Unexpected response to add location command");
                    return;
                }
                switch (cmd.getStatus()) {
                    case 0:
                        LOG.debug("Successfully added weather location");
                        return;
                    case 1:
                        LOG.debug("Adding single weather location not supported on this device");
                        return;
                    case 2:
                    default:
                        LOG.warn("Unexpected status code {} in response to adding single weather location", Integer.valueOf(cmd.getStatus()));
                        return;
                    case 3:
                        LOG.debug("Failed to add single weather location; this location may have already been added");
                        return;
                }
            case 8:
                if (!cmd.hasStatus()) {
                    LOG.warn("Unexpected response to remove locations command");
                    return;
                }
                switch (cmd.getStatus()) {
                    case 0:
                        LOG.debug("Successfully removed weather locations");
                        return;
                    case 1:
                        LOG.debug("Removing weather locations not supported on this device");
                        return;
                    default:
                        LOG.warn("Unexpected status code {} in response to removing weather locations", Integer.valueOf(cmd.getStatus()));
                        return;
                }
            case 10:
                if (!cmd.hasStatus()) {
                    LOG.warn("Received unexpected response after setting weather preferences");
                    return;
                }
                switch (cmd.getStatus()) {
                    case 0:
                        LOG.debug("Successfully updated weather-related preferences");
                        return;
                    case 1:
                        LOG.warn("Weather-related preferences are not supported on this device");
                        return;
                    default:
                        LOG.debug("Unexpected status code {} received in response to weather prefs update request", Integer.valueOf(cmd.getStatus()));
                        return;
                }
        }
    }

    @Override // id.icapps.savera.service.devices.xiaomi.services.AbstractXiaomiService
    public boolean onSendConfiguration(String config, Prefs prefs) {
        char c;
        switch (config.hashCode()) {
            case -820369390:
                if (config.equals(SettingsActivity.PREF_MEASUREMENT_SYSTEM)) {
                    c = 0;
                    break;
                }
            default:
                c = 65535;
                break;
        }
        switch (c) {
            case 0:
                setMeasurementSystem();
                return true;
            default:
                return false;
        }
    }

    private static XiaomiProto.WeatherMetadata getWeatherMetaFromSpec(WeatherSpec weatherSpec) {
        String location = StringUtils.ensureNotNull(weatherSpec.location);
        return XiaomiProto.WeatherMetadata.newBuilder().setPublicationTimestamp(unixTimestampToISOWithColons(weatherSpec.timestamp)).setCityName("").setLocationName(location).setLocationKey(getLocationKey(location)).setIsCurrentLocation(weatherSpec.isCurrentLocation == 1).build();
    }

    private static XiaomiProto.WeatherLocation getWeatherLocationFromSpec(WeatherSpec weatherSpec) {
        return XiaomiProto.WeatherLocation.newBuilder().setCode(getLocationKey(weatherSpec.location)).setName(StringUtils.ensureNotNull(weatherSpec.location)).build();
    }

    private static String getLocationKey(String locationName) {
        return String.format(Locale.ROOT, "accu:%d", Integer.valueOf(Math.abs(StringUtils.ensureNotNull(locationName).hashCode()) % DurationKt.NANOS_IN_MILLIS));
    }

    private static XiaomiProto.WeatherUnitValue buildUnitValue(int value, String unit) {
        return XiaomiProto.WeatherUnitValue.newBuilder().setUnit(unit).setValue(value).build();
    }

    private void addWeatherLocation(XiaomiProto.WeatherLocation location) {
        LOG.debug("Adding weather location: code={}, name={}", location.getCode(), location.getName());
        getSupport().sendCommand("add weather location", XiaomiProto.Command.newBuilder().setType(10).setSubtype(7).setWeather(XiaomiProto.Weather.newBuilder().setLocation(location)).build());
    }

    private void addWeatherLocationFromSpec(WeatherSpec spec) {
        addWeatherLocation(getWeatherLocationFromSpec(spec));
    }

    public void sendCurrentConditions(WeatherSpec weatherSpec) {
        LOG.debug("Sending current weather conditions for {}", weatherSpec.location);
        int i = 0;
        XiaomiProto.Command.Builder subtype = XiaomiProto.Command.newBuilder().setType(10).setSubtype(0);
        XiaomiProto.Weather.Builder newBuilder = XiaomiProto.Weather.newBuilder();
        XiaomiProto.WeatherCurrent.Builder uv = XiaomiProto.WeatherCurrent.newBuilder().setMetadata(getWeatherMetaFromSpec(weatherSpec)).setWeatherCondition(XiaomiWeatherConditions.convertOwmConditionToXiaomi(weatherSpec.currentConditionCode)).setTemperature(buildUnitValue(weatherSpec.currentTemp - 273, "℃")).setHumidity(buildUnitValue(weatherSpec.currentHumidity, ActivitySummaryEntries.UNIT_PERCENTAGE)).setWind(buildUnitValue(weatherSpec.windSpeedAsBeaufort(), Integer.toString(weatherSpec.windDirection))).setUv(buildUnitValue(Math.round(weatherSpec.uvIndex), ""));
        if (weatherSpec.airQuality != null && weatherSpec.airQuality.aqi >= 0) {
            i = weatherSpec.airQuality.aqi;
        }
        XiaomiProto.Command command = subtype.setWeather(newBuilder.setCurrent(uv.setAqi(buildUnitValue(i, "Unknown")).setWarning(XiaomiProto.WeatherWarnings.newBuilder()).setPressure(weatherSpec.pressure * 100.0f))).build();
        getSupport().sendCommand("set current weather", command);
    }

    public void sendDailyForecast(WeatherSpec weatherSpec) {
        XiaomiProto.ForecastEntries.Builder entryListBuilder = XiaomiProto.ForecastEntries.newBuilder();
        int daysToSend = Math.min(6, weatherSpec.forecasts.size());
        entryListBuilder.addEntry(XiaomiProto.ForecastEntry.newBuilder().setAqi(buildUnitValue((weatherSpec.airQuality == null || weatherSpec.airQuality.aqi < 0) ? 0 : weatherSpec.airQuality.aqi, "Unknown")).setTemperatureRange(XiaomiProto.WeatherRange.newBuilder().setFrom(weatherSpec.todayMinTemp - 273).setTo(weatherSpec.todayMaxTemp - 273)).setConditionRange(XiaomiProto.WeatherRange.newBuilder().setFrom(XiaomiWeatherConditions.convertOwmConditionToXiaomi(weatherSpec.currentConditionCode)).setTo(XiaomiWeatherConditions.convertOwmConditionToXiaomi(weatherSpec.currentConditionCode))).setTemperatureSymbol("℃").setSunriseSunset(XiaomiProto.WeatherSunriseSunset.newBuilder().setSunrise(weatherSpec.sunRise != 0 ? unixTimestampToISOWithColons(weatherSpec.sunRise) : "").setSunset(weatherSpec.sunSet != 0 ? unixTimestampToISOWithColons(weatherSpec.sunSet) : "")));
        for (WeatherSpec.Daily currentEntry : weatherSpec.forecasts.subList(0, daysToSend)) {
            entryListBuilder.addEntry(XiaomiProto.ForecastEntry.newBuilder().setAqi(buildUnitValue((currentEntry.airQuality == null || currentEntry.airQuality.aqi < 0) ? 0 : currentEntry.airQuality.aqi, "Unknown")).setConditionRange(XiaomiProto.WeatherRange.newBuilder().setFrom(XiaomiWeatherConditions.convertOwmConditionToXiaomi(currentEntry.conditionCode)).setTo(XiaomiWeatherConditions.convertOwmConditionToXiaomi(currentEntry.conditionCode))).setTemperatureRange(XiaomiProto.WeatherRange.newBuilder().setTo(currentEntry.maxTemp - 273).setFrom(currentEntry.minTemp - 273)).setTemperatureSymbol("℃").setSunriseSunset(XiaomiProto.WeatherSunriseSunset.newBuilder().setSunrise(currentEntry.sunRise != 0 ? unixTimestampToISOWithColons(currentEntry.sunRise) : "").setSunset(currentEntry.sunSet != 0 ? unixTimestampToISOWithColons(currentEntry.sunSet) : "")));
        }
        LOG.debug("Sending daily forecast with {} days of info", Integer.valueOf(entryListBuilder.getEntryCount()));
        XiaomiProto.Command command = XiaomiProto.Command.newBuilder().setType(10).setSubtype(1).setWeather(XiaomiProto.Weather.newBuilder().setForecast(XiaomiProto.WeatherForecast.newBuilder().setMetadata(getWeatherMetaFromSpec(weatherSpec)).setEntries(entryListBuilder))).build();
        getSupport().sendCommand("set daily forecast", command);
    }

    public void sendHourlyForecast(WeatherSpec weatherSpec) {
        XiaomiProto.ForecastEntries.Builder entriesBuilder = XiaomiProto.ForecastEntries.newBuilder();
        int hoursToSend = Math.min(23, weatherSpec.hourly.size());
        for (WeatherSpec.Hourly hourly : weatherSpec.hourly.subList(0, hoursToSend)) {
            entriesBuilder.addEntry(XiaomiProto.ForecastEntry.newBuilder().setAqi(buildUnitValue(0, "Unknown")).setTemperatureRange(XiaomiProto.WeatherRange.newBuilder().setFrom(0).setTo(hourly.temp - 273)).setConditionRange(XiaomiProto.WeatherRange.newBuilder().setFrom(0).setTo(XiaomiWeatherConditions.convertOwmConditionToXiaomi(hourly.conditionCode))).setTemperatureSymbol("℃").setWind(buildUnitValue(hourly.windSpeedAsBeaufort(), Integer.toString(hourly.windDirection))));
        }
        LOG.debug("Sending hourly forecast with {} hours of info", Integer.valueOf(entriesBuilder.getEntryCount()));
        XiaomiProto.Command command = XiaomiProto.Command.newBuilder().setType(10).setSubtype(2).setWeather(XiaomiProto.Weather.newBuilder().setForecast(XiaomiProto.WeatherForecast.newBuilder().setMetadata(getWeatherMetaFromSpec(weatherSpec)).setEntries(entriesBuilder))).build();
        getSupport().sendCommand("update hourly forecast", command);
    }

    private boolean supportsMultipleWeatherLocations() {
        return getDevicePrefs().getBoolean(XiaomiPreferences.FEAT_MULTIPLE_WEATHER_LOCATIONS, false);
    }

    public void onSendWeather(List<WeatherSpec> weatherSpecList) {
        if (supportsMultipleWeatherLocations()) {
            sendWeatherSpecList(weatherSpecList);
        } else if (!weatherSpecList.isEmpty() && weatherSpecList.get(0) != null) {
            WeatherSpec specToSend = weatherSpecList.get(0);
            addWeatherLocationFromSpec(specToSend);
            sendWeatherSpec(specToSend);
        }
    }

    private void sendWeatherSpecList(List<WeatherSpec> weatherSpecs) {
        List<WeatherSpec> specsToSend = weatherSpecs.subList(0, Math.min(5, weatherSpecs.size()));
        List<XiaomiProto.WeatherLocation> weatherLocations = new ArrayList<>(specsToSend.size());
        LOG.debug("Updating weather for {} location(s): {}", Integer.valueOf(specsToSend.size()), extractWeatherSpecLocations(specsToSend));
        for (WeatherSpec spec : specsToSend) {
            XiaomiProto.WeatherLocation location = getWeatherLocationFromSpec(spec);
            if (!this.cachedWeatherLocations.contains(location)) {
                addWeatherLocation(location);
                this.cachedWeatherLocations.add(location);
            }
            weatherLocations.add(location);
        }
        getSupport().sendCommand("set weather locations order", XiaomiProto.Command.newBuilder().setType(10).setSubtype(6).setWeather(XiaomiProto.Weather.newBuilder().setLocations(XiaomiProto.WeatherLocations.newBuilder().addAllLocation(weatherLocations))).build());
        for (WeatherSpec spec2 : specsToSend) {
            sendWeatherSpec(spec2);
        }
        getSupport().sendCommand("request weather locations", 10, 5);
    }

    private void sendWeatherSpec(WeatherSpec weatherSpec) {
        LOG.debug("Send weather for location {}", weatherSpec.location);
        sendCurrentConditions(weatherSpec);
        sendDailyForecast(weatherSpec);
        sendHourlyForecast(weatherSpec);
    }

    private void setMeasurementSystem() {
        String metricScale = getSupport().getContext().getString(C1661R.string.p_unit_metric);
        String imperialScale = getSupport().getContext().getString(C1661R.string.p_unit_imperial);
        String measurementSystem = GBApplication.getPrefs().getString(SettingsActivity.PREF_MEASUREMENT_SYSTEM, metricScale);
        LOG.info("Setting measurement system to {}", measurementSystem);
        int unitValue = 1;
        if (measurementSystem.equals(imperialScale)) {
            unitValue = 2;
        } else if (!measurementSystem.equals(metricScale)) {
            LOG.warn("Unknown measurement system, defaulting to celsius");
        }
        getSupport().sendCommand("set temperature scale", XiaomiProto.Command.newBuilder().setType(10).setSubtype(10).setWeather(XiaomiProto.Weather.newBuilder().setPrefs(XiaomiProto.WeatherPrefs.newBuilder().setTemperatureScale(unitValue))).build());
    }

    private void onConditionRequestReceived(XiaomiProto.Command command) {
        if (command.hasStatus() && command.getStatus() != 0) {
            LOG.warn("Received request for conditions with unexpected status code {}", Integer.valueOf(command.getStatus()));
            return;
        }
        if (command.hasWeather() && command.getWeather().hasLocation()) {
            String locationKey = command.getWeather().getLocation().getCode();
            String locationName = command.getWeather().getLocation().getName();
            if (!TextUtils.isEmpty(locationKey) && !TextUtils.isEmpty(locationName)) {
                LOG.debug("Received request for conditions (location key = {}, name = {})", locationKey, locationName);
                List<WeatherSpec> knownWeathers = Weather.getInstance().getWeatherSpecs();
                for (WeatherSpec spec : knownWeathers) {
                    if (TextUtils.equals(spec.location, locationName)) {
                        sendWeatherSpec(spec);
                        return;
                    }
                }
            } else {
                LOG.debug("Received request for conditions at current location");
            }
        }
        if (Weather.getInstance().getWeatherSpec() == null) {
            LOG.warn("Not sending weather conditions: active weather spec is null!");
        } else {
            sendWeatherSpec(Weather.getInstance().getWeatherSpec());
        }
    }

    private static String[] weatherLocationsToStringArray(Collection<XiaomiProto.WeatherLocation> locations) {
        List<String> result = new ArrayList<>();
        for (XiaomiProto.WeatherLocation l : locations) {
            result.add(String.format("{code=%s, name=%s}", l.getCode(), l.getName()));
        }
        return (String[]) result.toArray(new String[0]);
    }

    private static String[] extractWeatherSpecLocations(Collection<WeatherSpec> specs) {
        List<String> result = new ArrayList<>();
        for (WeatherSpec spec : specs) {
            result.add(StringUtils.ensureNotNull(spec.location));
        }
        return (String[]) result.toArray(new String[0]);
    }

    private void onWeatherLocationsReceived(XiaomiProto.Command cmd) {
        if (cmd.hasStatus() && cmd.getStatus() == 1) {
            LOG.warn("Multiple weather locations not supported by this device");
            getSupport().setFeatureSupported(XiaomiPreferences.FEAT_MULTIPLE_WEATHER_LOCATIONS, false);
            onSendWeather(Weather.getInstance().getWeatherSpecs());
            return;
        }
        if (cmd.hasStatus() && cmd.getStatus() != 0) {
            LOG.warn("Received unexpected status code for configured weather locations request: {}", Integer.valueOf(cmd.getStatus()));
            return;
        }
        getSupport().setFeatureSupported(XiaomiPreferences.FEAT_MULTIPLE_WEATHER_LOCATIONS, true);
        if (!cmd.hasWeather() || !cmd.getWeather().hasLocations()) {
            LOG.warn("Received unexpected payload in response to configured weather locations request");
            LOG.debug("Unexpected weather locations command: {}", cmd);
        }
        List<XiaomiProto.WeatherLocation> retrievedLocations = cmd.getWeather().getLocations().getLocationList();
        LOG.debug("Received {} weather locations: {}", Integer.valueOf(retrievedLocations.size()), weatherLocationsToStringArray(retrievedLocations));
        Set<XiaomiProto.WeatherLocation> duplicateLocations = new HashSet<>();
        for (XiaomiProto.WeatherLocation l : retrievedLocations) {
            if (Collections.frequency(retrievedLocations, l) > 1) {
                duplicateLocations.add(l);
            }
        }
        if (!duplicateLocations.isEmpty()) {
            LOG.debug("Removing {} locations which were found as duplicates: {}", Integer.valueOf(duplicateLocations.size()), weatherLocationsToStringArray(duplicateLocations));
            getSupport().sendCommand("remove duplicate weather locations", XiaomiProto.Command.newBuilder().setType(10).setSubtype(8).setWeather(XiaomiProto.Weather.newBuilder().setLocations(XiaomiProto.WeatherLocations.newBuilder().addAllLocation(duplicateLocations))).build());
        }
        Set<XiaomiProto.WeatherLocation> specLocations = new HashSet<>();
        for (WeatherSpec s : Weather.getInstance().getWeatherSpecs()) {
            specLocations.add(getWeatherLocationFromSpec(s));
        }
        Set<XiaomiProto.WeatherLocation> locationsMissingSpec = new HashSet<>();
        for (XiaomiProto.WeatherLocation l2 : retrievedLocations) {
            if (!specLocations.contains(l2)) {
                locationsMissingSpec.add(l2);
            }
        }
        if (!locationsMissingSpec.isEmpty()) {
            LOG.debug("Removing {} weather locations for which a weather spec is not found cached: {}", Integer.valueOf(locationsMissingSpec.size()), weatherLocationsToStringArray(locationsMissingSpec));
            getSupport().sendCommand("remove non-cached weather locations", XiaomiProto.Command.newBuilder().setType(10).setSubtype(8).setWeather(XiaomiProto.Weather.newBuilder().setLocations(XiaomiProto.WeatherLocations.newBuilder().addAllLocation(locationsMissingSpec))).build());
        }
        Set<XiaomiProto.WeatherLocation> presentLocations = new HashSet<>();
        for (XiaomiProto.WeatherLocation l3 : retrievedLocations) {
            if (specLocations.contains(l3) && Collections.frequency(retrievedLocations, l3) == 1) {
                presentLocations.add(l3);
            }
        }
        LOG.debug("Caching {} weather locations: {}", Integer.valueOf(presentLocations.size()), weatherLocationsToStringArray(presentLocations));
        this.cachedWeatherLocations.clear();
        this.cachedWeatherLocations.addAll(presentLocations);
    }

    public static String unixTimestampToISOWithColons(int timestamp) {
        return new StringBuilder(new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ssZ", Locale.US).format(new Date(timestamp * 1000))).insert(22, CoreConstants.COLON_CHAR).toString();
    }
}
