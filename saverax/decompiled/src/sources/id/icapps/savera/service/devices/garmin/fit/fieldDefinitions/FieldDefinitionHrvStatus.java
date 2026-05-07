package id.icapps.savera.service.devices.garmin.fit.fieldDefinitions;

import id.icapps.savera.service.devices.garmin.fit.FieldDefinition;
import id.icapps.savera.service.devices.garmin.fit.baseTypes.BaseType;
import java.nio.ByteBuffer;

/* loaded from: classes17.dex */
public class FieldDefinitionHrvStatus extends FieldDefinition {
    public FieldDefinitionHrvStatus(int localNumber, int size, BaseType baseType, String name) {
        super(localNumber, size, baseType, name, 1, 0);
    }

    @Override // id.icapps.savera.service.devices.garmin.fit.FieldDefinition, id.icapps.savera.service.devices.garmin.fit.FieldInterface
    public Object decode(ByteBuffer byteBuffer) {
        int raw = ((Integer) this.baseType.decode(byteBuffer, this.scale, this.offset)).intValue();
        return HrvStatus.fromId(raw);
    }

    @Override // id.icapps.savera.service.devices.garmin.fit.FieldDefinition, id.icapps.savera.service.devices.garmin.fit.FieldInterface
    public void encode(ByteBuffer byteBuffer, Object o) {
        if (o instanceof HrvStatus) {
            this.baseType.encode(byteBuffer, Integer.valueOf(((HrvStatus) o).getId()), this.scale, this.offset);
        } else {
            this.baseType.encode(byteBuffer, o, this.scale, this.offset);
        }
    }

    /* loaded from: classes17.dex */
    public enum HrvStatus {
        NONE(0),
        POOR(1),
        LOW(2),
        UNBALANCED(3),
        BALANCED(4);


        /* renamed from: id, reason: collision with root package name */
        private final int f203id;

        HrvStatus(int i) {
            this.f203id = i;
        }

        public static HrvStatus fromId(int id2) {
            for (HrvStatus stage : values()) {
                if (id2 == stage.getId()) {
                    return stage;
                }
            }
            return null;
        }

        public int getId() {
            return this.f203id;
        }
    }
}
