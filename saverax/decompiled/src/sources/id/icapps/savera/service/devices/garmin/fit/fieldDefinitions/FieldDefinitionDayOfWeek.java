package id.icapps.savera.service.devices.garmin.fit.fieldDefinitions;

import id.icapps.savera.service.devices.garmin.fit.FieldDefinition;
import id.icapps.savera.service.devices.garmin.fit.baseTypes.BaseType;
import j$.time.DayOfWeek;
import j$.time.Instant;
import j$.time.ZoneId;
import java.nio.ByteBuffer;

/* loaded from: classes17.dex */
public class FieldDefinitionDayOfWeek extends FieldDefinition {
    public FieldDefinitionDayOfWeek(int localNumber, int size, BaseType baseType, String name) {
        super(localNumber, size, baseType, name, 1, 0);
    }

    @Override // id.icapps.savera.service.devices.garmin.fit.FieldDefinition, id.icapps.savera.service.devices.garmin.fit.FieldInterface
    public Object decode(ByteBuffer byteBuffer) {
        int raw = ((Integer) this.baseType.decode(byteBuffer, this.scale, this.offset)).intValue();
        return DayOfWeek.of(raw == 0 ? 7 : raw);
    }

    @Override // id.icapps.savera.service.devices.garmin.fit.FieldDefinition, id.icapps.savera.service.devices.garmin.fit.FieldInterface
    public void encode(ByteBuffer byteBuffer, Object o) {
        if (o instanceof DayOfWeek) {
            this.baseType.encode(byteBuffer, Integer.valueOf(((DayOfWeek) o).getValue() % 7), this.scale, this.offset);
        } else {
            this.baseType.encode(byteBuffer, Integer.valueOf(Instant.ofEpochSecond(((Integer) o).intValue()).atZone(ZoneId.systemDefault()).getDayOfWeek().getValue() % 7), this.scale, this.offset);
        }
    }
}
