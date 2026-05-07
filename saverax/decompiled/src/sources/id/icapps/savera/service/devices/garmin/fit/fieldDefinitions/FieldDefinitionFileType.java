package id.icapps.savera.service.devices.garmin.fit.fieldDefinitions;

import id.icapps.savera.service.devices.garmin.FileType;
import id.icapps.savera.service.devices.garmin.fit.FieldDefinition;
import id.icapps.savera.service.devices.garmin.fit.baseTypes.BaseType;
import java.nio.ByteBuffer;

/* loaded from: classes17.dex */
public class FieldDefinitionFileType extends FieldDefinition {
    public FieldDefinitionFileType(int localNumber, int size, BaseType baseType, String name) {
        super(localNumber, size, baseType, name, 1, 0);
    }

    @Override // id.icapps.savera.service.devices.garmin.fit.FieldDefinition, id.icapps.savera.service.devices.garmin.fit.FieldInterface
    public Object decode(ByteBuffer byteBuffer) {
        int raw = ((Integer) this.baseType.decode(byteBuffer, this.scale, this.offset)).intValue();
        FileType.FILETYPE fileType = FileType.FILETYPE.fromDataTypeSubType(128, raw);
        return fileType == null ? Integer.valueOf(raw) : fileType;
    }

    @Override // id.icapps.savera.service.devices.garmin.fit.FieldDefinition, id.icapps.savera.service.devices.garmin.fit.FieldInterface
    public void encode(ByteBuffer byteBuffer, Object o) {
        if (o instanceof FileType.FILETYPE) {
            this.baseType.encode(byteBuffer, Integer.valueOf(((FileType.FILETYPE) o).getSubType()), this.scale, this.offset);
        } else {
            this.baseType.encode(byteBuffer, o, this.scale, this.offset);
        }
    }
}
