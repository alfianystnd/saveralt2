package id.icapps.savera.devices.xiaomi;

import androidx.constraintlayout.core.motion.utils.TypedValues;
import cyanogenmod.externalviews.ExternalViewProviderService;

/* loaded from: classes11.dex */
public class XiaomiWeatherConditions {
    public static final byte BLIZZARD = 17;
    public static final byte CLEAR_SKY = 0;
    public static final byte CLOUDY = 1;
    public static final byte DOWNPOUR = 11;
    public static final byte DOWNPOUR_TO_HEAVY_RAINSTORM = 25;
    public static final byte DUST = 29;
    public static final byte FREEZING_RAIN = 19;
    public static final byte HAIL = 5;
    public static final byte HEAVY_RAINFALL = 9;
    public static final byte HEAVY_RAINSTORM = 12;
    public static final byte HEAVY_RAIN_TO_RAINSTORM = 23;
    public static final byte HEAVY_SNOW = 16;
    public static final byte HEAVY_SNOW_TO_BLIZZARD = 28;
    public static final byte LIGHT_RAIN = 7;
    public static final byte LIGHT_SNOW = 14;
    public static final byte LIGHT_TO_MODERATE_RAIN = 21;
    public static final byte LIGHT_TO_MODERATE_SNOW = 26;
    public static final byte MIST = 18;
    public static final byte MODERATE_FOG = 32;
    public static final byte MODERATE_RAIN = 8;
    public static final byte MODERATE_SNOW = 15;
    public static final byte MODERATE_TO_HEAVY_RAIN = 22;
    public static final byte MODERATE_TO_HEAVY_SNOW = 27;
    public static final byte OVERCAST = 2;
    public static final byte RAINSTORM = 10;
    public static final byte RAINSTORM_TO_DOWNPOUR = 24;
    public static final byte SANDSTORM = 20;
    public static final byte SHOWER = 3;
    public static final byte SLEET = 6;
    public static final byte SNOW = 33;
    public static final byte SNOW_SHOWERS = 13;
    public static final byte STRONG_SANDSTORM = 31;
    public static final byte THUNDERSTORM = 4;
    public static final byte WINDY = 30;

    public static byte convertOwmConditionToXiaomi(int openWeatherMapCondition) {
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
                return (byte) 7;
            case 501:
                return (byte) 8;
            case 502:
                return (byte) 10;
            case 503:
                return (byte) 11;
            case 504:
                return (byte) 12;
            case 511:
                return (byte) 19;
            case 520:
            case 521:
                return (byte) 3;
            case 522:
            case 531:
                return (byte) 9;
            case 600:
                return (byte) 14;
            case 601:
                return (byte) 15;
            case TypedValues.MotionType.TYPE_QUANTIZE_MOTION_PHASE /* 602 */:
                return (byte) 16;
            case TypedValues.MotionType.TYPE_QUANTIZE_INTERPOLATOR_TYPE /* 611 */:
            case TypedValues.MotionType.TYPE_QUANTIZE_INTERPOLATOR_ID /* 612 */:
                return (byte) 6;
            case 615:
            case 616:
                return (byte) 13;
            case 620:
            case 621:
                return (byte) 16;
            case 622:
                return (byte) 17;
            case TypedValues.TransitionType.TYPE_FROM /* 701 */:
            case 711:
            case 721:
            case 731:
            case 741:
                return (byte) 18;
            case 751:
                return (byte) 20;
            case 761:
            case 762:
            case 771:
                return (byte) 29;
            case 781:
            case 900:
                return (byte) 30;
            case ExternalViewProviderService.Provider.DEFAULT_WINDOW_FLAGS /* 800 */:
                return (byte) 0;
            case 801:
            case 802:
            case 803:
            case 804:
                return (byte) 2;
            case 901:
                return (byte) 30;
            case TypedValues.Custom.TYPE_COLOR /* 902 */:
            case 956:
            case 957:
            case 958:
            case 959:
            case 960:
            case 961:
            case 962:
                return (byte) 30;
            case TypedValues.Custom.TYPE_STRING /* 903 */:
            case TypedValues.Custom.TYPE_BOOLEAN /* 904 */:
                return (byte) 0;
            case TypedValues.Custom.TYPE_DIMENSION /* 905 */:
                return (byte) 30;
            case TypedValues.Custom.TYPE_REFERENCE /* 906 */:
                return (byte) 5;
            case 951:
            case 952:
            case 953:
            case 954:
            case 955:
                return (byte) 0;
            default:
                return (byte) 0;
        }
    }
}
