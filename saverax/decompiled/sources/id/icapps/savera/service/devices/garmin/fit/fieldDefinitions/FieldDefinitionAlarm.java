package id.icapps.savera.service.devices.garmin.fit.fieldDefinitions;

import id.icapps.savera.service.devices.garmin.fit.FieldDefinition;
import id.icapps.savera.service.devices.garmin.fit.baseTypes.BaseType;
import java.nio.ByteBuffer;
import java.util.Calendar;

/* loaded from: classes17.dex */
public class FieldDefinitionAlarm extends FieldDefinition {
    public FieldDefinitionAlarm(int localNumber, int size, BaseType baseType, String name) {
        super(localNumber, size, baseType, name, 1, 0);
    }

    @Override // id.icapps.savera.service.devices.garmin.fit.FieldDefinition, id.icapps.savera.service.devices.garmin.fit.FieldInterface
    public Object decode(ByteBuffer byteBuffer) {
        int raw = ((Integer) this.baseType.decode(byteBuffer, this.scale, this.offset)).intValue();
        Calendar calendar = Calendar.getInstance();
        calendar.set(11, Math.round(raw / 60));
        calendar.set(12, raw % 60);
        return calendar;
    }

    @Override // id.icapps.savera.service.devices.garmin.fit.FieldDefinition, id.icapps.savera.service.devices.garmin.fit.FieldInterface
    public void encode(ByteBuffer byteBuffer, Object o) {
        if (o instanceof Calendar) {
            this.baseType.encode(byteBuffer, Integer.valueOf((((Calendar) o).get(11) * 60) + ((Calendar) o).get(12)), this.scale, this.offset);
        } else {
            this.baseType.encode(byteBuffer, o, this.scale, this.offset);
        }
    }
}
