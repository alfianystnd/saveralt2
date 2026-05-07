package id.icapps.savera.service.devices.garmin.fit.fieldDefinitions;

import id.icapps.savera.service.devices.garmin.fit.FieldDefinition;
import id.icapps.savera.service.devices.garmin.fit.baseTypes.BaseType;
import java.nio.ByteBuffer;

/* loaded from: classes17.dex */
public class FieldDefinitionWeatherAqi extends FieldDefinition {

    /* loaded from: classes17.dex */
    public enum AQI_LEVELS {
        GOOD,
        MODERATE,
        UNHEALTHY_SENSITIVE,
        UNHEALTHY,
        VERY_UNHEALTHY,
        HAZARDOUS
    }

    public FieldDefinitionWeatherAqi(int localNumber, int size, BaseType baseType, String name) {
        super(localNumber, size, baseType, name, 1, 0);
    }

    @Override // id.icapps.savera.service.devices.garmin.fit.FieldDefinition, id.icapps.savera.service.devices.garmin.fit.FieldInterface
    public Object decode(ByteBuffer byteBuffer) {
        int idx = ((Integer) this.baseType.decode(byteBuffer, this.scale, this.offset)).intValue();
        return AQI_LEVELS.values()[idx];
    }

    @Override // id.icapps.savera.service.devices.garmin.fit.FieldDefinition, id.icapps.savera.service.devices.garmin.fit.FieldInterface
    public void encode(ByteBuffer byteBuffer, Object o) {
        if (o instanceof AQI_LEVELS) {
            this.baseType.encode(byteBuffer, Integer.valueOf(((AQI_LEVELS) o).ordinal()), this.scale, this.offset);
        } else {
            this.baseType.encode(byteBuffer, Integer.valueOf(aqiAbsoluteValueToIndex(((Integer) o).intValue())), this.scale, this.offset);
        }
    }

    private int aqiAbsoluteValueToIndex(int rawValue) {
        if (rawValue == -1) {
            return rawValue;
        }
        if (rawValue < 20) {
            return AQI_LEVELS.GOOD.ordinal();
        }
        if (rawValue < 50) {
            return AQI_LEVELS.MODERATE.ordinal();
        }
        if (rawValue < 100) {
            return AQI_LEVELS.UNHEALTHY_SENSITIVE.ordinal();
        }
        if (rawValue < 150) {
            return AQI_LEVELS.UNHEALTHY.ordinal();
        }
        if (rawValue < 250) {
            return AQI_LEVELS.VERY_UNHEALTHY.ordinal();
        }
        return AQI_LEVELS.HAZARDOUS.ordinal();
    }
}
