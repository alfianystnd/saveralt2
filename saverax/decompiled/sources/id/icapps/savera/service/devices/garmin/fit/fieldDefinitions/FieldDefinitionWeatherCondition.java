package id.icapps.savera.service.devices.garmin.fit.fieldDefinitions;

import androidx.constraintlayout.core.motion.utils.TypedValues;
import cyanogenmod.externalviews.ExternalViewProviderService;
import id.icapps.savera.service.devices.garmin.fit.FieldDefinition;
import id.icapps.savera.service.devices.garmin.fit.baseTypes.BaseType;
import java.nio.ByteBuffer;

/* loaded from: classes17.dex */
public class FieldDefinitionWeatherCondition extends FieldDefinition {

    /* loaded from: classes17.dex */
    public enum Condition {
        CLEAR,
        PARTLY_CLOUDY,
        MOSTLY_CLOUDY,
        RAIN,
        SNOW,
        WINDY,
        THUNDERSTORMS,
        WINTRY_MIX,
        FOG,
        UNK9,
        UNK10,
        HAZY,
        HAIL,
        SCATTERED_SHOWERS,
        SCATTERED_THUNDERSTORMS,
        UNKNOWN_PRECIPITATION,
        LIGHT_RAIN,
        HEAVY_RAIN,
        LIGHT_SNOW,
        HEAVY_SNOW,
        LIGHT_RAIN_SNOW,
        HEAVY_RAIN_SNOW,
        CLOUDY
    }

    public FieldDefinitionWeatherCondition(int localNumber, int size, BaseType baseType, String name) {
        super(localNumber, size, baseType, name, 1, 0);
    }

    @Override // id.icapps.savera.service.devices.garmin.fit.FieldDefinition, id.icapps.savera.service.devices.garmin.fit.FieldInterface
    public Object decode(ByteBuffer byteBuffer) {
        int idx = ((Integer) this.baseType.decode(byteBuffer, this.scale, this.offset)).intValue();
        return Condition.values()[idx];
    }

    @Override // id.icapps.savera.service.devices.garmin.fit.FieldDefinition, id.icapps.savera.service.devices.garmin.fit.FieldInterface
    public void encode(ByteBuffer byteBuffer, Object o) {
        if (o instanceof Condition) {
            this.baseType.encode(byteBuffer, Integer.valueOf(((Condition) o).ordinal()), this.scale, this.offset);
        } else {
            this.baseType.encode(byteBuffer, Integer.valueOf(openWeatherCodeToFitWeatherStatus(((Integer) o).intValue())), this.scale, this.offset);
        }
    }

    private int openWeatherCodeToFitWeatherStatus(int openWeatherCode) {
        switch (openWeatherCode) {
            case 200:
            case 201:
            case 202:
            case 210:
            case 211:
            case 212:
            case 230:
            case 231:
            case 232:
                return Condition.THUNDERSTORMS.ordinal();
            case 221:
                return Condition.SCATTERED_THUNDERSTORMS.ordinal();
            case 300:
            case 310:
            case 313:
                return Condition.LIGHT_RAIN.ordinal();
            case 301:
            case 311:
                return Condition.RAIN.ordinal();
            case 302:
            case 312:
            case 314:
                return Condition.HEAVY_RAIN.ordinal();
            case 321:
                return Condition.SCATTERED_SHOWERS.ordinal();
            case 500:
            case 520:
            case 521:
                return Condition.LIGHT_RAIN.ordinal();
            case 501:
            case 531:
                return Condition.RAIN.ordinal();
            case 502:
            case 503:
            case 504:
            case 522:
                return Condition.HEAVY_RAIN.ordinal();
            case 511:
                return Condition.UNKNOWN_PRECIPITATION.ordinal();
            case 600:
                return Condition.LIGHT_SNOW.ordinal();
            case 601:
            case 620:
            case 621:
                return Condition.SNOW.ordinal();
            case TypedValues.MotionType.TYPE_QUANTIZE_MOTION_PHASE /* 602 */:
            case 622:
                return Condition.HEAVY_SNOW.ordinal();
            case TypedValues.MotionType.TYPE_QUANTIZE_INTERPOLATOR_TYPE /* 611 */:
            case TypedValues.MotionType.TYPE_QUANTIZE_INTERPOLATOR_ID /* 612 */:
            case 613:
                return Condition.WINTRY_MIX.ordinal();
            case 615:
                return Condition.LIGHT_RAIN_SNOW.ordinal();
            case 616:
                return Condition.HEAVY_RAIN_SNOW.ordinal();
            case TypedValues.TransitionType.TYPE_FROM /* 701 */:
            case 711:
            case 721:
            case 731:
            case 751:
            case 761:
            case 762:
                return Condition.HAZY.ordinal();
            case 741:
                return Condition.FOG.ordinal();
            case 771:
            case 781:
                return Condition.WINDY.ordinal();
            case ExternalViewProviderService.Provider.DEFAULT_WINDOW_FLAGS /* 800 */:
                return Condition.CLEAR.ordinal();
            case 801:
            case 802:
                return Condition.PARTLY_CLOUDY.ordinal();
            case 803:
                return Condition.MOSTLY_CLOUDY.ordinal();
            case 804:
                return Condition.CLOUDY.ordinal();
            case 901:
                return Condition.THUNDERSTORMS.ordinal();
            case TypedValues.Custom.TYPE_REFERENCE /* 906 */:
                return Condition.HAIL.ordinal();
            default:
                return 255;
        }
    }
}
