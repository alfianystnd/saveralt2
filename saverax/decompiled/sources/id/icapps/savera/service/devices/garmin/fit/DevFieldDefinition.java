package id.icapps.savera.service.devices.garmin.fit;

import id.icapps.savera.service.devices.garmin.GarminByteBufferReader;
import id.icapps.savera.service.devices.garmin.fit.baseTypes.BaseType;
import java.nio.ByteBuffer;

/* loaded from: classes7.dex */
public class DevFieldDefinition {
    private BaseType baseType;
    private final int developerDataIndex;
    private final int fieldDefinitionNumber;
    private String name;
    private final int size;
    public final ByteBuffer valueHolder;

    public DevFieldDefinition(int fieldDefinitionNumber, int size, int developerDataIndex, String name) {
        this.fieldDefinitionNumber = fieldDefinitionNumber;
        this.size = size;
        this.developerDataIndex = developerDataIndex;
        this.name = name;
        this.valueHolder = ByteBuffer.allocate(size);
    }

    public static DevFieldDefinition parseIncoming(GarminByteBufferReader garminByteBufferReader) {
        int number = garminByteBufferReader.readByte();
        int size = garminByteBufferReader.readByte();
        int developerDataIndex = garminByteBufferReader.readByte();
        return new DevFieldDefinition(number, size, developerDataIndex, "");
    }

    public BaseType getBaseType() {
        return this.baseType;
    }

    public void setBaseType(BaseType baseType) {
        this.baseType = baseType;
    }

    public int getDeveloperDataIndex() {
        return this.developerDataIndex;
    }

    public int getFieldDefinitionNumber() {
        return this.fieldDefinitionNumber;
    }

    public int getSize() {
        return this.size;
    }

    public String getName() {
        return this.name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
