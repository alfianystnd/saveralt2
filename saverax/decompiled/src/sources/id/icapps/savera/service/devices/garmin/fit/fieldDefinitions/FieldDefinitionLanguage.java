package id.icapps.savera.service.devices.garmin.fit.fieldDefinitions;

import id.icapps.savera.service.devices.garmin.fit.FieldDefinition;
import id.icapps.savera.service.devices.garmin.fit.baseTypes.BaseType;
import java.nio.ByteBuffer;

/* loaded from: classes17.dex */
public class FieldDefinitionLanguage extends FieldDefinition {
    public FieldDefinitionLanguage(int localNumber, int size, BaseType baseType, String name) {
        super(localNumber, size, baseType, name, 1, 0);
    }

    @Override // id.icapps.savera.service.devices.garmin.fit.FieldDefinition, id.icapps.savera.service.devices.garmin.fit.FieldInterface
    public Object decode(ByteBuffer byteBuffer) {
        int raw = ((Integer) this.baseType.decode(byteBuffer, this.scale, this.offset)).intValue();
        return Language.fromId(raw);
    }

    @Override // id.icapps.savera.service.devices.garmin.fit.FieldDefinition, id.icapps.savera.service.devices.garmin.fit.FieldInterface
    public void encode(ByteBuffer byteBuffer, Object o) {
        if (o instanceof Language) {
            this.baseType.encode(byteBuffer, Integer.valueOf(((Language) o).getId()), this.scale, this.offset);
        } else {
            this.baseType.encode(byteBuffer, o, this.scale, this.offset);
        }
    }

    /* loaded from: classes17.dex */
    public enum Language {
        english(0),
        italian(2);


        /* renamed from: id, reason: collision with root package name */
        private final int f204id;

        Language(int i) {
            this.f204id = i;
        }

        public static Language fromId(int id2) {
            for (Language language : values()) {
                if (id2 == language.getId()) {
                    return language;
                }
            }
            return null;
        }

        public int getId() {
            return this.f204id;
        }
    }
}
