package id.icapps.savera.service.devices.garmin.fit;

import id.icapps.savera.service.devices.garmin.GarminByteBufferReader;
import id.icapps.savera.service.devices.garmin.fit.baseTypes.BaseType;
import id.icapps.savera.service.devices.garmin.fit.fieldDefinitions.FieldDefinitionTimestamp;
import id.icapps.savera.service.devices.garmin.messages.MessageWriter;
import java.nio.ByteBuffer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes7.dex */
public class FieldDefinition implements FieldInterface {
    protected static final Logger LOG = LoggerFactory.getLogger((Class<?>) FieldDefinition.class);
    protected final BaseType baseType;
    private final String name;
    private final int number;
    protected final int offset;
    protected final int scale;
    private final int size;

    public FieldDefinition(int number, int size, BaseType baseType, String name, int scale, int offset) {
        this.number = number;
        this.size = size;
        this.baseType = baseType;
        this.name = name;
        this.scale = scale;
        this.offset = offset;
    }

    public FieldDefinition(int number, int size, BaseType baseType, String name) {
        this(number, size, baseType, name, 1, 0);
    }

    public static FieldDefinition parseIncoming(GarminByteBufferReader garminByteBufferReader, GlobalFITMessage globalFITMessage) {
        int number = garminByteBufferReader.readByte();
        int size = garminByteBufferReader.readByte();
        int baseTypeIdentifier = garminByteBufferReader.readByte();
        BaseType baseType = BaseType.fromIdentifier(baseTypeIdentifier);
        FieldDefinition global = globalFITMessage.getFieldDefinition(number, size);
        if (global != null) {
            if (global.getBaseType().equals(baseType)) {
                return global;
            }
            LOG.warn("Global is of type {}, but message declares {}", global.getBaseType(), baseType);
        }
        if (number == 253 && size == 4 && baseType.equals(BaseType.UINT32)) {
            return new FieldDefinitionTimestamp(number, size, baseType, "253_timestamp");
        }
        return new FieldDefinition(number, size, baseType, "");
    }

    public int getNumber() {
        return this.number;
    }

    public int getSize() {
        return this.size;
    }

    public BaseType getBaseType() {
        return this.baseType;
    }

    public String getName() {
        return this.name;
    }

    public void generateOutgoingPayload(MessageWriter writer) {
        writer.writeByte(this.number);
        writer.writeByte(this.size);
        writer.writeByte(this.baseType.getIdentifier());
    }

    @Override // id.icapps.savera.service.devices.garmin.fit.FieldInterface
    public Object decode(ByteBuffer byteBuffer) {
        return this.baseType.decode(byteBuffer, this.scale, this.offset);
    }

    @Override // id.icapps.savera.service.devices.garmin.fit.FieldInterface
    public void encode(ByteBuffer byteBuffer, Object o) {
        this.baseType.encode(byteBuffer, o, this.scale, this.offset);
    }

    @Override // id.icapps.savera.service.devices.garmin.fit.FieldInterface
    public void invalidate(ByteBuffer byteBuffer) {
        this.baseType.invalidate(byteBuffer);
    }
}
