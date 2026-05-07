package id.icapps.savera.service.devices.garmin.fit;

import id.icapps.savera.service.devices.garmin.GarminByteBufferReader;
import id.icapps.savera.service.devices.garmin.fit.baseTypes.BaseType;
import id.icapps.savera.service.devices.garmin.messages.MessageWriter;
import java.nio.ByteOrder;
import java.util.ArrayList;
import java.util.List;

/* loaded from: classes7.dex */
public class RecordDefinition {
    private final ByteOrder byteOrder;
    private List<DevFieldDefinition> devFieldDefinitions;
    private List<FieldDefinition> fieldDefinitions;
    private final GlobalFITMessage globalFITMessage;
    private final RecordHeader recordHeader;

    public RecordDefinition(RecordHeader recordHeader, ByteOrder byteOrder, GlobalFITMessage globalFITMessage, List<FieldDefinition> fieldDefinitions, List<DevFieldDefinition> devFieldDefinitions) {
        this.recordHeader = recordHeader;
        this.byteOrder = byteOrder;
        this.globalFITMessage = globalFITMessage;
        this.fieldDefinitions = fieldDefinitions;
        this.devFieldDefinitions = devFieldDefinitions;
    }

    public static RecordDefinition parseIncoming(GarminByteBufferReader garminByteBufferReader, RecordHeader recordHeader) {
        if (!recordHeader.isDefinition()) {
            return null;
        }
        garminByteBufferReader.readByte();
        ByteOrder byteOrder = garminByteBufferReader.readByte() == 1 ? ByteOrder.BIG_ENDIAN : ByteOrder.LITTLE_ENDIAN;
        garminByteBufferReader.setByteOrder(byteOrder);
        int globalMesgNum = garminByteBufferReader.readShort();
        GlobalFITMessage globalFITMessage = GlobalFITMessage.fromNumber(globalMesgNum);
        RecordDefinition definitionMessage = new RecordDefinition(recordHeader, byteOrder, globalFITMessage, null, null);
        int numFields = garminByteBufferReader.readByte();
        List<FieldDefinition> fieldDefinitions = new ArrayList<>(numFields);
        for (int i = 0; i < numFields; i++) {
            fieldDefinitions.add(FieldDefinition.parseIncoming(garminByteBufferReader, globalFITMessage));
        }
        definitionMessage.setFieldDefinitions(fieldDefinitions);
        if (recordHeader.isDeveloperData()) {
            int numDevFields = garminByteBufferReader.readByte();
            List<DevFieldDefinition> devFieldDefinitions = new ArrayList<>(numDevFields);
            for (int i2 = 0; i2 < numDevFields; i2++) {
                devFieldDefinitions.add(DevFieldDefinition.parseIncoming(garminByteBufferReader));
            }
            definitionMessage.setDevFieldDefinitions(devFieldDefinitions);
        }
        return definitionMessage;
    }

    public GlobalFITMessage getGlobalFITMessage() {
        return this.globalFITMessage;
    }

    public ByteOrder getByteOrder() {
        return this.byteOrder;
    }

    public List<DevFieldDefinition> getDevFieldDefinitions() {
        return this.devFieldDefinitions;
    }

    public void setDevFieldDefinitions(List<DevFieldDefinition> devFieldDefinitions) {
        this.devFieldDefinitions = devFieldDefinitions;
    }

    public RecordHeader getRecordHeader() {
        return this.recordHeader;
    }

    public List<FieldDefinition> getFieldDefinitions() {
        return this.fieldDefinitions;
    }

    public void setFieldDefinitions(List<FieldDefinition> fieldDefinitions) {
        this.fieldDefinitions = fieldDefinitions;
    }

    public void generateOutgoingPayload(MessageWriter writer) {
        writer.writeByte(this.recordHeader.generateOutgoingDefinitionPayload());
        writer.writeByte(0);
        writer.writeByte(this.byteOrder != ByteOrder.LITTLE_ENDIAN ? 1 : 0);
        writer.setByteOrder(this.byteOrder);
        writer.writeShort(this.globalFITMessage.getNumber());
        if (this.fieldDefinitions != null) {
            writer.writeByte(this.fieldDefinitions.size());
            for (FieldDefinition fieldDefinition : this.fieldDefinitions) {
                fieldDefinition.generateOutgoingPayload(writer);
            }
        }
    }

    public String toString() {
        return System.lineSeparator() + this.recordHeader.toString() + " Global Message Number: " + this.globalFITMessage.name();
    }

    public void populateDevFields(RecordData recordData) {
        for (DevFieldDefinition devFieldDef : getDevFieldDefinitions()) {
            try {
                if (devFieldDef.getFieldDefinitionNumber() == ((Integer) recordData.getFieldByName("field_definition_number")).intValue() && devFieldDef.getDeveloperDataIndex() == ((Integer) recordData.getFieldByName("developer_data_index")).intValue()) {
                    BaseType baseType = BaseType.fromIdentifier(((Integer) recordData.getFieldByName("fit_base_type_id")).intValue());
                    devFieldDef.setBaseType(baseType);
                    devFieldDef.setName((String) recordData.getFieldByName("field_name"));
                }
            } catch (Exception e) {
            }
        }
    }
}
