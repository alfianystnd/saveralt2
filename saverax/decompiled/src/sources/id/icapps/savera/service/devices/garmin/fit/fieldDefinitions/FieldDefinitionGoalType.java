package id.icapps.savera.service.devices.garmin.fit.fieldDefinitions;

import id.icapps.savera.service.devices.garmin.fit.FieldDefinition;
import id.icapps.savera.service.devices.garmin.fit.baseTypes.BaseType;
import java.nio.ByteBuffer;

/* loaded from: classes17.dex */
public class FieldDefinitionGoalType extends FieldDefinition {
    public FieldDefinitionGoalType(int localNumber, int size, BaseType baseType, String name) {
        super(localNumber, size, baseType, name, 1, 0);
    }

    @Override // id.icapps.savera.service.devices.garmin.fit.FieldDefinition, id.icapps.savera.service.devices.garmin.fit.FieldInterface
    public Object decode(ByteBuffer byteBuffer) {
        int raw = ((Integer) this.baseType.decode(byteBuffer, this.scale, this.offset)).intValue();
        return Type.fromId(raw);
    }

    @Override // id.icapps.savera.service.devices.garmin.fit.FieldDefinition, id.icapps.savera.service.devices.garmin.fit.FieldInterface
    public void encode(ByteBuffer byteBuffer, Object o) {
        if (o instanceof Type) {
            this.baseType.encode(byteBuffer, Integer.valueOf(((Type) o).getId()), this.scale, this.offset);
        } else {
            this.baseType.encode(byteBuffer, o, this.scale, this.offset);
        }
    }

    /* loaded from: classes17.dex */
    public enum Type {
        steps(4);


        /* renamed from: id, reason: collision with root package name */
        private final int f202id;

        Type(int i) {
            this.f202id = i;
        }

        public static Type fromId(int id2) {
            for (Type type : values()) {
                if (id2 == type.getId()) {
                    return type;
                }
            }
            return null;
        }

        public int getId() {
            return this.f202id;
        }
    }
}
