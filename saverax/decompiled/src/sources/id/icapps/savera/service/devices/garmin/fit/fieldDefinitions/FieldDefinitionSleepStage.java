package id.icapps.savera.service.devices.garmin.fit.fieldDefinitions;

import id.icapps.savera.service.devices.garmin.fit.FieldDefinition;
import id.icapps.savera.service.devices.garmin.fit.baseTypes.BaseType;
import java.nio.ByteBuffer;

/* loaded from: classes17.dex */
public class FieldDefinitionSleepStage extends FieldDefinition {
    public FieldDefinitionSleepStage(int localNumber, int size, BaseType baseType, String name) {
        super(localNumber, size, baseType, name, 1, 0);
    }

    @Override // id.icapps.savera.service.devices.garmin.fit.FieldDefinition, id.icapps.savera.service.devices.garmin.fit.FieldInterface
    public Object decode(ByteBuffer byteBuffer) {
        int raw = ((Integer) this.baseType.decode(byteBuffer, this.scale, this.offset)).intValue();
        return SleepStage.fromId(raw);
    }

    @Override // id.icapps.savera.service.devices.garmin.fit.FieldDefinition, id.icapps.savera.service.devices.garmin.fit.FieldInterface
    public void encode(ByteBuffer byteBuffer, Object o) {
        if (o instanceof SleepStage) {
            this.baseType.encode(byteBuffer, Integer.valueOf(((SleepStage) o).getId()), this.scale, this.offset);
        } else {
            this.baseType.encode(byteBuffer, o, this.scale, this.offset);
        }
    }

    /* loaded from: classes17.dex */
    public enum SleepStage {
        UNMEASURABLE(0),
        AWAKE(1),
        LIGHT(2),
        DEEP(3),
        REM(4);


        /* renamed from: id, reason: collision with root package name */
        private final int f205id;

        SleepStage(int i) {
            this.f205id = i;
        }

        public static SleepStage fromId(int id2) {
            for (SleepStage stage : values()) {
                if (id2 == stage.getId()) {
                    return stage;
                }
            }
            return null;
        }

        public int getId() {
            return this.f205id;
        }
    }
}
