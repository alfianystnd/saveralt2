package ru.gelin.android.weather.notification;

import android.os.Parcel;
import android.os.Parcelable;
import androidx.constraintlayout.core.motion.utils.TypedValues;
import ch.qos.logback.core.CoreConstants;
import cyanogenmod.externalviews.ExternalViewProviderService;
import id.icapps.savera.model.WeatherSpec;
import kotlin.text.Typography;
import org.apache.commons.lang3.CharUtils;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes17.dex */
public class ParcelableWeather2 implements Parcelable {
    public JSONObject reconstructedOWMForecast;
    public WeatherSpec weatherSpec;
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) ParcelableWeather2.class);
    public static final Parcelable.Creator<ParcelableWeather2> CREATOR = new Parcelable.Creator<ParcelableWeather2>() { // from class: ru.gelin.android.weather.notification.ParcelableWeather2.1
        @Override // android.os.Parcelable.Creator
        public ParcelableWeather2 createFromParcel(Parcel in) {
            return new ParcelableWeather2(in);
        }

        @Override // android.os.Parcelable.Creator
        public ParcelableWeather2[] newArray(int size) {
            return new ParcelableWeather2[size];
        }
    };

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: classes17.dex */
    public enum WindDirection {
        N,
        NNE,
        NE,
        ENE,
        E,
        ESE,
        SE,
        SSE,
        S,
        SSW,
        SW,
        WSW,
        W,
        WNW,
        NW,
        NNW
    }

    /* JADX WARN: Can't wrap try/catch for region: R(25:13|(2:15|(23:17|18|19|20|21|22|23|24|25|26|27|28|29|30|31|32|33|34|35|36|37|39|40)(1:59))(1:61)|60|18|19|20|21|22|23|24|25|26|27|28|29|30|31|32|33|34|35|36|37|39|40) */
    /* JADX WARN: Code restructure failed: missing block: B:41:0x01cf, code lost:
    
        r0 = e;
     */
    /* JADX WARN: Code restructure failed: missing block: B:42:0x021a, code lost:
    
        ru.gelin.android.weather.notification.ParcelableWeather2.LOG.error("error while construction JSON", (java.lang.Throwable) r0);
     */
    /* JADX WARN: Code restructure failed: missing block: B:45:0x01d1, code lost:
    
        r0 = e;
     */
    /* JADX WARN: Code restructure failed: missing block: B:46:0x01d2, code lost:
    
        r39 = r6;
     */
    /* JADX WARN: Code restructure failed: missing block: B:48:0x01d7, code lost:
    
        r0 = e;
     */
    /* JADX WARN: Code restructure failed: missing block: B:49:0x01d8, code lost:
    
        r39 = r6;
     */
    /* JADX WARN: Code restructure failed: missing block: B:51:0x01df, code lost:
    
        r0 = e;
     */
    /* JADX WARN: Code restructure failed: missing block: B:52:0x01e0, code lost:
    
        r39 = r6;
     */
    /* JADX WARN: Code restructure failed: missing block: B:54:0x01eb, code lost:
    
        r0 = e;
     */
    /* JADX WARN: Code restructure failed: missing block: B:55:0x01ec, code lost:
    
        r39 = r6;
     */
    /* JADX WARN: Code restructure failed: missing block: B:57:0x01f9, code lost:
    
        r0 = e;
     */
    /* JADX WARN: Code restructure failed: missing block: B:58:0x01fa, code lost:
    
        r39 = r6;
     */
    /* JADX WARN: Unreachable blocks removed: 2, instructions: 2 */
    /* JADX WARN: Unreachable blocks removed: 2, instructions: 9 */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    private ParcelableWeather2(android.os.Parcel r43) {
        /*
            Method dump skipped, instructions count: 682
            To view this dump add '--comments-level debug' option
        */
        throw new UnsupportedOperationException("Method not decompiled: ru.gelin.android.weather.notification.ParcelableWeather2.<init>(android.os.Parcel):void");
    }

    @Override // android.os.Parcelable
    public int describeContents() {
        return 0;
    }

    @Override // android.os.Parcelable
    public void writeToParcel(Parcel dest, int flags) {
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    private int weatherConditionTypesToOpenWeatherMapIds(String weather_condition_type) {
        char c;
        switch (weather_condition_type.hashCode()) {
            case -2075029791:
                if (weather_condition_type.equals("RAIN_EXTREME")) {
                    c = 21;
                    break;
                }
                c = 65535;
                break;
            case -1768893150:
                if (weather_condition_type.equals("THUNDERSTORM_DRIZZLE_HEAVY")) {
                    c = '\t';
                    break;
                }
                c = 65535;
                break;
            case -1765074575:
                if (weather_condition_type.equals("THUNDERSTORM_DRIZZLE_LIGHT")) {
                    c = 7;
                    break;
                }
                c = 65535;
                break;
            case -1673670418:
                if (weather_condition_type.equals("TROPICAL_STORM")) {
                    c = '*';
                    break;
                }
                c = 65535;
                break;
            case -1656481612:
                if (weather_condition_type.equals("DRIZZLE")) {
                    c = 11;
                    break;
                }
                c = 65535;
                break;
            case -1294753167:
                if (weather_condition_type.equals("HURRICANE")) {
                    c = '+';
                    break;
                }
                c = 65535;
                break;
            case -906419033:
                if (weather_condition_type.equals("DRIZZLE_RAIN_HEAVY")) {
                    c = 15;
                    break;
                }
                c = 65535;
                break;
            case -902600458:
                if (weather_condition_type.equals("DRIZZLE_RAIN_LIGHT")) {
                    c = CharUtils.f879CR;
                    break;
                }
                c = 65535;
                break;
            case -860845219:
                if (weather_condition_type.equals("RAIN_SHOWER_HEAVY")) {
                    c = 25;
                    break;
                }
                c = 65535;
                break;
            case -857026644:
                if (weather_condition_type.equals("RAIN_SHOWER_LIGHT")) {
                    c = 23;
                    break;
                }
                c = 65535;
                break;
            case -824570796:
                if (weather_condition_type.equals("CLOUDS_OVERCAST")) {
                    c = CoreConstants.LEFT_PARENTHESIS_CHAR;
                    break;
                }
                c = 65535;
                break;
            case -662370916:
                if (weather_condition_type.equals("CLOUDS_SCATTERED")) {
                    c = Typography.amp;
                    break;
                }
                c = 65535;
                break;
            case -650880139:
                if (weather_condition_type.equals("RAIN_SHOWER")) {
                    c = 24;
                    break;
                }
                c = 65535;
                break;
            case -419282123:
                if (weather_condition_type.equals("TORNADO")) {
                    c = CoreConstants.RIGHT_PARENTHESIS_CHAR;
                    break;
                }
                c = 65535;
                break;
            case -354093482:
                if (weather_condition_type.equals("CLOUDS_BROKEN")) {
                    c = CoreConstants.SINGLE_QUOTE_CHAR;
                    break;
                }
                c = 65535;
                break;
            case -194089418:
                if (weather_condition_type.equals("THUNDERSTORM_RAIN_HEAVY")) {
                    c = 2;
                    break;
                }
                c = 65535;
                break;
            case -190270843:
                if (weather_condition_type.equals("THUNDERSTORM_RAIN_LIGHT")) {
                    c = 0;
                    break;
                }
                c = 65535;
                break;
            case -161940826:
                if (weather_condition_type.equals("SNOW_SHOWER")) {
                    c = 30;
                    break;
                }
                c = 65535;
                break;
            case -59990790:
                if (weather_condition_type.equals("THUNDERSTORM_DRIZZLE")) {
                    c = '\b';
                    break;
                }
                c = 65535;
                break;
            case 69790:
                if (weather_condition_type.equals("FOG")) {
                    c = '#';
                    break;
                }
                c = 65535;
                break;
            case 71725:
                if (weather_condition_type.equals("HOT")) {
                    c = CoreConstants.DASH_CHAR;
                    break;
                }
                c = 65535;
                break;
            case 2074340:
                if (weather_condition_type.equals("COLD")) {
                    c = CoreConstants.COMMA_CHAR;
                    break;
                }
                c = 65535;
                break;
            case 2209756:
                if (weather_condition_type.equals("HAIL")) {
                    c = '/';
                    break;
                }
                c = 65535;
                break;
            case 2210276:
                if (weather_condition_type.equals("HAZE")) {
                    c = '!';
                    break;
                }
                c = 65535;
                break;
            case 2366717:
                if (weather_condition_type.equals("MIST")) {
                    c = 31;
                    break;
                }
                c = 65535;
                break;
            case 2507668:
                if (weather_condition_type.equals("RAIN")) {
                    c = 18;
                    break;
                }
                c = 65535;
                break;
            case 2550147:
                if (weather_condition_type.equals("SNOW")) {
                    c = 27;
                    break;
                }
                c = 65535;
                break;
            case 78984891:
                if (weather_condition_type.equals("SLEET")) {
                    c = 29;
                    break;
                }
                c = 65535;
                break;
            case 79024463:
                if (weather_condition_type.equals("SMOKE")) {
                    c = ' ';
                    break;
                }
                c = 65535;
                break;
            case 82598225:
                if (weather_condition_type.equals("WINDY")) {
                    c = '.';
                    break;
                }
                c = 65535;
                break;
            case 132586844:
                if (weather_condition_type.equals("DRIZZLE_HEAVY")) {
                    c = '\f';
                    break;
                }
                c = 65535;
                break;
            case 133333589:
                if (weather_condition_type.equals("DRIZZLE_SHOWER")) {
                    c = 16;
                    break;
                }
                c = 65535;
                break;
            case 136405419:
                if (weather_condition_type.equals("DRIZZLE_LIGHT")) {
                    c = '\n';
                    break;
                }
                c = 65535;
                break;
            case 188710039:
                if (weather_condition_type.equals("CLOUDS_FEW")) {
                    c = CoreConstants.PERCENT_CHAR;
                    break;
                }
                c = 65535;
                break;
            case 261609195:
                if (weather_condition_type.equals("SNOW_HEAVY")) {
                    c = 28;
                    break;
                }
                c = 65535;
                break;
            case 265427770:
                if (weather_condition_type.equals("SNOW_LIGHT")) {
                    c = 26;
                    break;
                }
                c = 65535;
                break;
            case 308778254:
                if (weather_condition_type.equals("THUNDERSTORM_RAIN")) {
                    c = 1;
                    break;
                }
                c = 65535;
                break;
            case 359665129:
                if (weather_condition_type.equals("RAIN_VERY_HEAVY")) {
                    c = 20;
                    break;
                }
                c = 65535;
                break;
            case 370520543:
                if (weather_condition_type.equals("RAIN_FREEZING")) {
                    c = 22;
                    break;
                }
                c = 65535;
                break;
            case 383094568:
                if (weather_condition_type.equals("THUNDERSTORM_RAGGED")) {
                    c = 6;
                    break;
                }
                c = 65535;
                break;
            case 442315397:
                if (weather_condition_type.equals("THUNDERSTORM")) {
                    c = 4;
                    break;
                }
                c = 65535;
                break;
            case 959143820:
                if (weather_condition_type.equals("CLOUDS_CLEAR")) {
                    c = '$';
                    break;
                }
                c = 65535;
                break;
            case 973067885:
                if (weather_condition_type.equals("THUNDERSTORM_HEAVY")) {
                    c = 5;
                    break;
                }
                c = 65535;
                break;
            case 974402623:
                if (weather_condition_type.equals("DRIZZLE_RAIN")) {
                    c = 14;
                    break;
                }
                c = 65535;
                break;
            case 976886460:
                if (weather_condition_type.equals("THUNDERSTORM_LIGHT")) {
                    c = 3;
                    break;
                }
                c = 65535;
                break;
            case 1215668284:
                if (weather_condition_type.equals("RAIN_HEAVY")) {
                    c = 19;
                    break;
                }
                c = 65535;
                break;
            case 1219486859:
                if (weather_condition_type.equals("RAIN_LIGHT")) {
                    c = 17;
                    break;
                }
                c = 65535;
                break;
            case 1265897180:
                if (weather_condition_type.equals("SAND_WHIRLS")) {
                    c = '\"';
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
                return 200;
            case 1:
                return 201;
            case 2:
                return 202;
            case 3:
                return 210;
            case 4:
                return 211;
            case 5:
                return 212;
            case 6:
                return 221;
            case 7:
                return 230;
            case '\b':
                return 231;
            case '\t':
                return 232;
            case '\n':
                return 300;
            case 11:
                return 301;
            case '\f':
                return 302;
            case '\r':
                return 310;
            case 14:
                return 311;
            case 15:
                return 312;
            case 16:
                return 321;
            case 17:
                return 500;
            case 18:
                return 501;
            case 19:
                return 502;
            case 20:
                return 503;
            case 21:
                return 504;
            case 22:
                return 511;
            case 23:
                return 520;
            case 24:
                return 521;
            case 25:
                return 522;
            case 26:
                return 600;
            case 27:
                return 601;
            case 28:
                return TypedValues.MotionType.TYPE_QUANTIZE_MOTION_PHASE;
            case 29:
                return TypedValues.MotionType.TYPE_QUANTIZE_INTERPOLATOR_TYPE;
            case 30:
                return 621;
            case 31:
                return TypedValues.TransitionType.TYPE_FROM;
            case ' ':
                return 711;
            case '!':
                return 721;
            case '\"':
                return 731;
            case '#':
                return 741;
            case '$':
                return ExternalViewProviderService.Provider.DEFAULT_WINDOW_FLAGS;
            case '%':
                return 801;
            case '&':
                return 802;
            case '\'':
                return 803;
            case '(':
                return 804;
            case ')':
                return 900;
            case '*':
                return 901;
            case '+':
                return TypedValues.Custom.TYPE_COLOR;
            case ',':
                return TypedValues.Custom.TYPE_STRING;
            case '-':
                return TypedValues.Custom.TYPE_BOOLEAN;
            case '.':
                return TypedValues.Custom.TYPE_DIMENSION;
            case '/':
                return TypedValues.Custom.TYPE_REFERENCE;
            default:
                return 3200;
        }
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    private int getSpeedInKMH(int speed, String incomingUnit) {
        char c;
        float kmhSpeed = 0.0f;
        switch (incomingUnit.hashCode()) {
            case 74627:
                if (incomingUnit.equals("KPH")) {
                    c = 2;
                    break;
                }
                c = 65535;
                break;
            case 76549:
                if (incomingUnit.equals("MPH")) {
                    c = 1;
                    break;
                }
                c = 65535;
                break;
            case 76560:
                if (incomingUnit.equals("MPS")) {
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
                kmhSpeed = speed * 3.6f;
                break;
            case 1:
                kmhSpeed = speed * 1.6093f;
                break;
            case 2:
                kmhSpeed = speed;
                break;
        }
        return Math.round(kmhSpeed);
    }

    private int mapDirToDeg(String dir) {
        return Math.round(WindDirection.valueOf(dir).ordinal() * 22.5f);
    }
}
