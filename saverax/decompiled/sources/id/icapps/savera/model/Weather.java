package id.icapps.savera.model;

import androidx.constraintlayout.core.motion.utils.TypedValues;
import cyanogenmod.externalviews.ExternalViewProviderService;
import id.icapps.savera.devices.hplus.HPlusWeatherCode;
import id.icapps.savera.devices.qhybrid.PackageConfigHelper;
import id.icapps.savera.externalevents.opentracks.Track;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.ObjectStreamException;
import java.util.ArrayList;
import java.util.List;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes15.dex */
public class Weather {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) Weather.class);
    private static final Weather weather = new Weather();
    private File cacheFile;
    private final ArrayList<WeatherSpec> weatherSpecs = new ArrayList<>();
    private JSONObject reconstructedOWMForecast = null;

    private Weather() {
    }

    public WeatherSpec getWeatherSpec() {
        if (this.weatherSpecs.isEmpty()) {
            return null;
        }
        return this.weatherSpecs.get(0);
    }

    public List<WeatherSpec> getWeatherSpecs() {
        return this.weatherSpecs;
    }

    public void setWeatherSpec(List<WeatherSpec> newWeatherSpecs) {
        this.weatherSpecs.clear();
        this.weatherSpecs.addAll(newWeatherSpecs);
        saveToCache();
    }

    public JSONObject createReconstructedOWMWeatherReply() {
        WeatherSpec weatherSpec = getWeatherSpec();
        if (weatherSpec == null) {
            return null;
        }
        JSONObject jSONObject = new JSONObject();
        JSONArray weather2 = new JSONArray();
        JSONObject condition = new JSONObject();
        JSONObject main = new JSONObject();
        JSONObject wind = new JSONObject();
        try {
            condition.put(PackageConfigHelper.DB_ID, weatherSpec.currentConditionCode);
            condition.put("main", weatherSpec.currentCondition);
            condition.put(Track.DESCRIPTION, weatherSpec.currentCondition);
            condition.put("icon", mapToOpenWeatherMapIcon(weatherSpec.currentConditionCode));
            weather2.put(condition);
            main.put("temp", weatherSpec.currentTemp);
            main.put("humidity", weatherSpec.currentHumidity);
            main.put("temp_min", weatherSpec.todayMinTemp);
            main.put("temp_max", weatherSpec.todayMaxTemp);
            wind.put("speed", weatherSpec.windSpeed / 3.6f);
            wind.put("deg", weatherSpec.windDirection);
            jSONObject.put(DeviceService.EXTRA_WEATHER, weather2);
            jSONObject.put("main", main);
            jSONObject.put("name", weatherSpec.location);
            jSONObject.put("wind", wind);
            LOG.debug("Weather JSON for WEBVIEW: " + jSONObject.toString());
            return jSONObject;
        } catch (JSONException e) {
            LOG.error("Error while reconstructing OWM weather reply");
            return null;
        }
    }

    public JSONObject getReconstructedOWMForecast() {
        return this.reconstructedOWMForecast;
    }

    public void setReconstructedOWMForecast(JSONObject reconstructedOWMForecast) {
        this.reconstructedOWMForecast = reconstructedOWMForecast;
    }

    public static Weather getInstance() {
        return weather;
    }

    public static byte mapToPebbleCondition(int openWeatherMapCondition) {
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
                return (byte) 4;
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
                return (byte) 3;
            case 502:
            case 503:
            case 504:
            case 511:
            case 520:
            case 521:
            case 522:
            case 531:
                return (byte) 4;
            case 600:
            case 601:
            case 620:
                return (byte) 2;
            case TypedValues.MotionType.TYPE_QUANTIZE_MOTION_PHASE /* 602 */:
            case TypedValues.MotionType.TYPE_QUANTIZE_INTERPOLATOR_TYPE /* 611 */:
            case TypedValues.MotionType.TYPE_QUANTIZE_INTERPOLATOR_ID /* 612 */:
            case 621:
            case 622:
                return (byte) 5;
            case 615:
            case 616:
                return (byte) 8;
            case TypedValues.TransitionType.TYPE_FROM /* 701 */:
            case 711:
            case 721:
            case 731:
            case 741:
            case 751:
            case 761:
            case 762:
            case 771:
            case 781:
            case 900:
                return (byte) 6;
            case ExternalViewProviderService.Provider.DEFAULT_WINDOW_FLAGS /* 800 */:
                return (byte) 7;
            case 801:
            case 802:
            case 803:
            case 804:
                return (byte) 0;
            default:
                return (byte) 6;
        }
    }

    public static int mapToYahooCondition(int openWeatherMapCondition) {
        switch (openWeatherMapCondition) {
            case 200:
            case 201:
            case 202:
            case 210:
            case 211:
            case 230:
            case 231:
            case 232:
                return 4;
            case 212:
            case 221:
                return 3;
            case 300:
            case 301:
            case 302:
            case 310:
            case 311:
            case 312:
                return 9;
            case 313:
            case 314:
            case 321:
                return 11;
            case 500:
            case 501:
            case 502:
            case 503:
            case 504:
            case 511:
                return 10;
            case 520:
                return 40;
            case 521:
            case 522:
            case 531:
                return 12;
            case 600:
                return 7;
            case 601:
                return 16;
            case TypedValues.MotionType.TYPE_QUANTIZE_MOTION_PHASE /* 602 */:
                return 15;
            case TypedValues.MotionType.TYPE_QUANTIZE_INTERPOLATOR_TYPE /* 611 */:
            case TypedValues.MotionType.TYPE_QUANTIZE_INTERPOLATOR_ID /* 612 */:
                return 18;
            case 615:
            case 616:
                return 5;
            case 620:
                return 14;
            case 621:
                return 46;
            case 622:
            case TypedValues.TransitionType.TYPE_FROM /* 701 */:
            case 711:
                return 22;
            case 721:
                return 21;
            case 731:
                return 3200;
            case 741:
                return 20;
            case 751:
            case 761:
                return 19;
            case 762:
            case 771:
                return 3200;
            case 781:
            case 900:
                return 0;
            case ExternalViewProviderService.Provider.DEFAULT_WINDOW_FLAGS /* 800 */:
                return 32;
            case 801:
            case 802:
                return 34;
            case 803:
            case 804:
                return 44;
            case 901:
                return 1;
            case TypedValues.Custom.TYPE_COLOR /* 902 */:
            case 962:
                return 2;
            case TypedValues.Custom.TYPE_STRING /* 903 */:
                return 25;
            case TypedValues.Custom.TYPE_BOOLEAN /* 904 */:
                return 36;
            case TypedValues.Custom.TYPE_DIMENSION /* 905 */:
                return 24;
            case TypedValues.Custom.TYPE_REFERENCE /* 906 */:
                return 17;
            case 951:
            case 952:
            case 953:
            case 954:
            case 955:
                return 34;
            case 956:
            case 957:
                return 24;
            case 958:
            case 959:
            case 960:
            case 961:
                return 3200;
            default:
                return 3200;
        }
    }

    public static String mapToOpenWeatherMapIcon(int openWeatherMapCondition) {
        if (openWeatherMapCondition >= 200 && openWeatherMapCondition < 300) {
            return "11d";
        }
        if (openWeatherMapCondition >= 300 && openWeatherMapCondition < 500) {
            return "09d";
        }
        if (openWeatherMapCondition >= 500 && openWeatherMapCondition < 510) {
            return "10d";
        }
        if (openWeatherMapCondition >= 511 && openWeatherMapCondition < 600) {
            return "09d";
        }
        if (openWeatherMapCondition < 600 || openWeatherMapCondition >= 700) {
            if (openWeatherMapCondition >= 700 && openWeatherMapCondition < 800) {
                return "50d";
            }
            if (openWeatherMapCondition == 800) {
                return "01d";
            }
            if (openWeatherMapCondition == 801) {
                return "02d";
            }
            if (openWeatherMapCondition == 802) {
                return "03d";
            }
            if (openWeatherMapCondition != 803 && openWeatherMapCondition != 804) {
                return "02d";
            }
            return "04d";
        }
        return "13d";
    }

    public static int mapToOpenWeatherMapCondition(int yahooCondition) {
        switch (yahooCondition) {
            case 0:
                return 900;
            case 1:
                return 901;
            case 2:
                return 962;
            case 3:
                return 212;
            case 4:
                return 211;
            case 5:
            case 6:
                return 616;
            case 7:
                return 600;
            case 8:
            case 9:
                return 301;
            case 10:
                return 511;
            case 11:
            case 12:
                return 521;
            case 13:
            case 14:
                return 620;
            case 15:
            case 41:
            case 42:
            case 43:
            case 46:
                return TypedValues.MotionType.TYPE_QUANTIZE_MOTION_PHASE;
            case 16:
                return 601;
            case 17:
            case 35:
                return TypedValues.Custom.TYPE_REFERENCE;
            case 18:
                return TypedValues.MotionType.TYPE_QUANTIZE_INTERPOLATOR_TYPE;
            case 19:
                return 761;
            case 20:
                return 741;
            case 21:
                return 721;
            case 22:
                return 711;
            case 23:
            case 24:
                return TypedValues.Custom.TYPE_DIMENSION;
            case 25:
                return TypedValues.Custom.TYPE_STRING;
            case 26:
            case 27:
            case 28:
                return 804;
            case 29:
            case 30:
                return 801;
            case 31:
            case 32:
                return ExternalViewProviderService.Provider.DEFAULT_WINDOW_FLAGS;
            case 33:
            case 34:
                return 801;
            case 36:
                return TypedValues.Custom.TYPE_BOOLEAN;
            case 37:
            case 38:
            case 39:
                return 210;
            case 40:
                return 520;
            case 44:
                return 801;
            case 45:
            case 47:
                return 211;
            default:
                return -1;
        }
    }

    public static String getConditionString(int openWeatherMapCondition) {
        switch (openWeatherMapCondition) {
            case 200:
                return "thunderstorm with light rain";
            case 201:
                return "thunderstorm with rain";
            case 202:
                return "thunderstorm with heavy rain";
            case 210:
                return "light thunderstorm:";
            case 211:
                return "thunderstorm";
            case 212:
                return "heavy thunderstorm";
            case 221:
                return "ragged thunderstorm";
            case 230:
                return "thunderstorm with light drizzle";
            case 231:
                return "thunderstorm with drizzle";
            case 232:
                return "thunderstorm with heavy drizzle";
            case 300:
                return "light intensity drizzle";
            case 301:
                return "drizzle";
            case 302:
                return "heavy intensity drizzle";
            case 310:
                return "light intensity drizzle rain";
            case 311:
                return "drizzle rain";
            case 312:
                return "heavy intensity drizzle rain";
            case 313:
                return "shower rain and drizzle";
            case 314:
                return "heavy shower rain and drizzle";
            case 321:
                return "shower drizzle";
            case 500:
                return "light rain";
            case 501:
                return "moderate rain";
            case 502:
                return "heavy intensity rain";
            case 503:
                return "very heavy rain";
            case 504:
                return "extreme rain";
            case 511:
                return "freezing rain";
            case 520:
                return "light intensity shower rain";
            case 521:
                return "shower rain";
            case 522:
                return "heavy intensity shower rain";
            case 531:
                return "ragged shower rain";
            case 600:
                return "light snow";
            case 601:
                return "snow";
            case TypedValues.MotionType.TYPE_QUANTIZE_MOTION_PHASE /* 602 */:
                return "heavy snow";
            case TypedValues.MotionType.TYPE_QUANTIZE_INTERPOLATOR_TYPE /* 611 */:
                return "sleet";
            case TypedValues.MotionType.TYPE_QUANTIZE_INTERPOLATOR_ID /* 612 */:
                return "shower sleet";
            case 615:
                return "light rain and snow";
            case 616:
                return "rain and snow";
            case 620:
                return "light shower snow";
            case 621:
                return "shower snow";
            case 622:
                return "heavy shower snow";
            case TypedValues.TransitionType.TYPE_FROM /* 701 */:
                return "mist";
            case 711:
                return "smoke";
            case 721:
                return "haze";
            case 731:
                return "sandcase dust whirls";
            case 741:
                return "fog";
            case 751:
                return "sand";
            case 761:
                return "dust";
            case 762:
                return "volcanic ash";
            case 771:
                return "squalls";
            case 781:
                return "tornado";
            case ExternalViewProviderService.Provider.DEFAULT_WINDOW_FLAGS /* 800 */:
                return "clear sky";
            case 801:
                return "few clouds";
            case 802:
                return "scattered clouds";
            case 803:
                return "broken clouds";
            case 804:
                return "overcast clouds";
            case 900:
                return "tornado";
            case 901:
                return "tropical storm";
            case TypedValues.Custom.TYPE_COLOR /* 902 */:
                return "hurricane";
            case TypedValues.Custom.TYPE_STRING /* 903 */:
                return "cold";
            case TypedValues.Custom.TYPE_BOOLEAN /* 904 */:
                return "hot";
            case TypedValues.Custom.TYPE_DIMENSION /* 905 */:
                return "windy";
            case TypedValues.Custom.TYPE_REFERENCE /* 906 */:
                return "hail";
            case 951:
                return "calm";
            case 952:
                return "light breeze";
            case 953:
                return "gentle breeze";
            case 954:
                return "moderate breeze";
            case 955:
                return "fresh breeze";
            case 956:
                return "strong breeze";
            case 957:
                return "high windcase  near gale";
            case 958:
                return "gale";
            case 959:
                return "severe gale";
            case 960:
                return "storm";
            case 961:
                return "violent storm";
            case 962:
                return "hurricane";
            default:
                return "";
        }
    }

    public static byte mapToZeTimeConditionOld(int openWeatherMapCondition) {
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
            case 771:
            case 781:
            case 900:
            case 901:
            case TypedValues.Custom.TYPE_COLOR /* 902 */:
            case 960:
            case 961:
            case 962:
                return (byte) 6;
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
            case 511:
            case 520:
            case 521:
            case 522:
            case 531:
            case TypedValues.Custom.TYPE_REFERENCE /* 906 */:
                return (byte) 4;
            case 600:
            case 601:
            case TypedValues.MotionType.TYPE_QUANTIZE_MOTION_PHASE /* 602 */:
            case TypedValues.MotionType.TYPE_QUANTIZE_INTERPOLATOR_TYPE /* 611 */:
            case TypedValues.MotionType.TYPE_QUANTIZE_INTERPOLATOR_ID /* 612 */:
            case 615:
            case 616:
            case 620:
            case 621:
            case 622:
            case TypedValues.Custom.TYPE_STRING /* 903 */:
                return (byte) 5;
            case TypedValues.TransitionType.TYPE_FROM /* 701 */:
            case 711:
            case 721:
            case 731:
            case 741:
            case 751:
            case 761:
            case 762:
                return (byte) 1;
            case ExternalViewProviderService.Provider.DEFAULT_WINDOW_FLAGS /* 800 */:
            case TypedValues.Custom.TYPE_BOOLEAN /* 904 */:
                return (byte) 2;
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
                return (byte) 3;
            default:
                return (byte) 0;
        }
    }

    public static byte mapToZeTimeCondition(int openWeatherMapCondition) {
        switch (openWeatherMapCondition) {
            case 200:
            case 201:
            case 202:
            case 230:
            case 231:
            case 232:
                return (byte) 20;
            case 210:
                return (byte) 22;
            case 211:
            case 212:
            case 221:
                return (byte) 3;
            case 300:
            case 301:
            case 302:
            case 310:
            case 311:
            case 312:
            case 313:
            case 314:
            case 321:
                return (byte) 7;
            case 500:
            case 501:
            case 502:
            case 503:
            case 504:
            case 520:
            case 521:
            case 522:
            case 531:
            case TypedValues.Custom.TYPE_REFERENCE /* 906 */:
                return (byte) 8;
            case 511:
                return (byte) 6;
            case 600:
            case 601:
                return (byte) 11;
            case TypedValues.MotionType.TYPE_QUANTIZE_MOTION_PHASE /* 602 */:
                return (byte) 24;
            case TypedValues.MotionType.TYPE_QUANTIZE_INTERPOLATOR_TYPE /* 611 */:
            case TypedValues.MotionType.TYPE_QUANTIZE_INTERPOLATOR_ID /* 612 */:
                return (byte) 12;
            case 615:
            case 616:
                return (byte) 4;
            case 620:
            case 621:
            case 622:
                return (byte) 23;
            case TypedValues.TransitionType.TYPE_FROM /* 701 */:
            case 711:
            case 721:
            case 731:
            case 741:
            case 751:
            case 761:
            case 762:
                return (byte) 13;
            case 771:
            case TypedValues.Custom.TYPE_COLOR /* 902 */:
            case 960:
            case 961:
            case 962:
                return (byte) 2;
            case 781:
            case 900:
                return (byte) 0;
            case ExternalViewProviderService.Provider.DEFAULT_WINDOW_FLAGS /* 800 */:
                return (byte) 19;
            case 801:
            case 802:
            case 803:
                return (byte) 17;
            case 804:
                return (byte) 15;
            case 901:
                return (byte) 1;
            case TypedValues.Custom.TYPE_BOOLEAN /* 904 */:
                return (byte) 21;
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
                return (byte) 14;
            default:
                return (byte) 5;
        }
    }

    public static byte mapToCmfCondition(int openWeatherMapCondition) {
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
                return (byte) 9;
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
                return (byte) 4;
            case 511:
            case 615:
            case 616:
            case TypedValues.Custom.TYPE_REFERENCE /* 906 */:
                return (byte) 14;
            case 600:
            case 601:
            case TypedValues.MotionType.TYPE_QUANTIZE_MOTION_PHASE /* 602 */:
            case TypedValues.MotionType.TYPE_QUANTIZE_INTERPOLATOR_TYPE /* 611 */:
            case TypedValues.MotionType.TYPE_QUANTIZE_INTERPOLATOR_ID /* 612 */:
            case 620:
            case 621:
            case 622:
                return (byte) 5;
            case TypedValues.TransitionType.TYPE_FROM /* 701 */:
            case 711:
            case 721:
            case 731:
            case 741:
            case 751:
            case 761:
            case 762:
                return (byte) 6;
            case 771:
            case 781:
            case 900:
            case 901:
            case TypedValues.Custom.TYPE_COLOR /* 902 */:
            case 960:
            case 961:
            case 962:
                return (byte) 21;
            case ExternalViewProviderService.Provider.DEFAULT_WINDOW_FLAGS /* 800 */:
                return (byte) 1;
            case 801:
            case 802:
                return (byte) 26;
            case 803:
                return (byte) 2;
            case 804:
                return (byte) 3;
            case TypedValues.Custom.TYPE_BOOLEAN /* 904 */:
                return (byte) 19;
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
                return (byte) 21;
            default:
                return (byte) 20;
        }
    }

    public static byte mapToFitProCondition(int openWeatherMapCondition) {
        switch (openWeatherMapCondition) {
            case 100:
                return (byte) 1;
            case 101:
            case 102:
            case 103:
                return (byte) 3;
            case 104:
                return (byte) 2;
            case 200:
            case 201:
            case 202:
            case 203:
            case 204:
                return (byte) 15;
            case 205:
            case 206:
            case 207:
            case 208:
                return (byte) 16;
            case 209:
            case 210:
            case 211:
                return (byte) 17;
            case 212:
                return (byte) 18;
            case 231:
                return (byte) 19;
            case 300:
            case 301:
            case 302:
            case 303:
                return (byte) 7;
            case 304:
            case 313:
                return (byte) 13;
            case 305:
            case 309:
                return (byte) 4;
            case 306:
            case 314:
            case HPlusWeatherCode.RAIN /* 399 */:
                return (byte) 5;
            case 307:
            case 308:
            case 310:
            case 311:
            case 312:
            case 315:
            case 316:
            case 317:
            case 318:
                return (byte) 6;
            case 400:
            case HPlusWeatherCode.SNOW_FLURRY /* 407 */:
                return (byte) 8;
            case 401:
            case HPlusWeatherCode.LIGHT_TO_MODERATE_SNOW /* 408 */:
            case HPlusWeatherCode.SNOW /* 499 */:
                return (byte) 9;
            case 402:
            case 403:
            case HPlusWeatherCode.MODERATE_TO_HEAVY_SNOW /* 409 */:
            case HPlusWeatherCode.HEAVY_SNOW_TO_SNOWSTORM /* 410 */:
                return (byte) 10;
            case HPlusWeatherCode.SLEET /* 404 */:
            case HPlusWeatherCode.RAIN_AND_SNOW /* 405 */:
            case HPlusWeatherCode.SHOWER_SNOW /* 406 */:
                return (byte) 11;
            case 500:
            case 501:
            case 502:
            case 509:
            case 510:
            case 511:
            case 512:
            case 513:
            case 514:
            case HPlusWeatherCode.EXTRA_HEAVY_FOG /* 515 */:
                return (byte) 12;
            case 503:
            case 504:
            case 507:
            case 508:
                return (byte) 14;
            default:
                return (byte) 3;
        }
    }

    public void setCacheFile(File cacheDir, boolean enabled) {
        this.cacheFile = new File(cacheDir, "weatherCache.bin");
        if (enabled) {
            LOG.info("Setting weather cache file to {}", this.cacheFile.getPath());
            if (this.cacheFile.isFile() && this.weatherSpecs.isEmpty()) {
                try {
                    ObjectInputStream o = new ObjectInputStream(new FileInputStream(this.cacheFile));
                    try {
                        ArrayList<WeatherSpec> cachedSpecs = (ArrayList) o.readObject();
                        this.weatherSpecs.addAll(cachedSpecs);
                        o.close();
                        return;
                    } catch (Throwable th) {
                        try {
                            o.close();
                        } catch (Throwable th2) {
                            th.addSuppressed(th2);
                        }
                        throw th;
                    }
                } catch (ObjectStreamException e) {
                    LOG.error("Failed to deserialize weather from cache", (Throwable) e);
                    return;
                } catch (IOException e2) {
                    LOG.error("Failed to read weather cache file", (Throwable) e2);
                    this.cacheFile = null;
                    return;
                } catch (Throwable e3) {
                    LOG.error("Failed to read weather from cache", e3);
                    return;
                }
            }
            if (!this.weatherSpecs.isEmpty()) {
                saveToCache();
                return;
            }
            return;
        }
        if (this.cacheFile.isFile()) {
            LOG.info("Deleting weather cache file {}", this.cacheFile.getPath());
            try {
                this.cacheFile.delete();
            } catch (Throwable e4) {
                LOG.error("Failed to delete cache file", e4);
                this.cacheFile = null;
            }
        }
    }

    public void saveToCache() {
        if (this.weatherSpecs.isEmpty() || this.cacheFile == null) {
            return;
        }
        LOG.info("Loading weather from cache {}", this.cacheFile.getPath());
        try {
            ObjectOutputStream o = new ObjectOutputStream(new FileOutputStream(this.cacheFile));
            try {
                o.writeObject(this.weatherSpecs);
                o.close();
            } finally {
            }
        } catch (Throwable e) {
            LOG.error("Failed to save weather to cache", e);
        }
    }
}
