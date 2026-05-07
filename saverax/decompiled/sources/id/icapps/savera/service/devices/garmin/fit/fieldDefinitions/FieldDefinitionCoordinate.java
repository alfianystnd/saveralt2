package id.icapps.savera.service.devices.garmin.fit.fieldDefinitions;

import id.icapps.savera.service.devices.garmin.fit.FieldDefinition;
import id.icapps.savera.service.devices.garmin.fit.baseTypes.BaseType;
import java.nio.ByteBuffer;

/* loaded from: classes17.dex */
public class FieldDefinitionCoordinate extends FieldDefinition {
    final double conversionFactor;

    public FieldDefinitionCoordinate(int localNumber, int size, BaseType baseType, String name) {
        super(localNumber, size, baseType, name, 1, 0);
        this.conversionFactor = 8.381903171539307E-8d;
    }

    @Override // id.icapps.savera.service.devices.garmin.fit.FieldDefinition, id.icapps.savera.service.devices.garmin.fit.FieldInterface
    public Object decode(ByteBuffer byteBuffer) {
        Object rawValue = this.baseType.decode(byteBuffer, 1.0d, 0);
        if (rawValue == null) {
            return null;
        }
        return Double.valueOf(((Long) rawValue).longValue() * 8.381903171539307E-8d);
    }

    @Override // id.icapps.savera.service.devices.garmin.fit.FieldDefinition, id.icapps.savera.service.devices.garmin.fit.FieldInterface
    public void encode(ByteBuffer byteBuffer, Object o) {
        this.baseType.encode(byteBuffer, Integer.valueOf((int) Math.round(((Double) o).doubleValue() / 8.381903171539307E-8d)), 1.0d, 0);
    }
}
