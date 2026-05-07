package id.icapps.savera.service.devices.garmin.fit;

import id.icapps.savera.service.devices.garmin.GarminByteBufferReader;
import id.icapps.savera.service.devices.garmin.fit.baseTypes.BaseType;
import id.icapps.savera.service.devices.garmin.messages.MessageWriter;
import id.icapps.savera.util.ArrayUtils;
import id.icapps.savera.util.GBToStringBuilder;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.Iterator;
import java.util.List;
import org.apache.commons.lang3.StringUtils;

/* loaded from: classes7.dex */
public class RecordData {
    public Long computedTimestamp = null;
    private final List<FieldData> fieldDataList;
    private final GlobalFITMessage globalFITMessage;
    private final RecordDefinition recordDefinition;
    private final RecordHeader recordHeader;
    protected ByteBuffer valueHolder;

    public RecordData(RecordDefinition recordDefinition, RecordHeader recordHeader) {
        if (recordDefinition.getFieldDefinitions() == null) {
            throw new IllegalArgumentException("Cannot create record data without FieldDefinitions " + recordDefinition);
        }
        this.fieldDataList = new ArrayList();
        this.recordDefinition = recordDefinition;
        this.recordHeader = recordHeader;
        this.globalFITMessage = recordDefinition.getGlobalFITMessage();
        int totalSize = 0;
        for (FieldDefinition fieldDef : recordDefinition.getFieldDefinitions()) {
            this.fieldDataList.add(new FieldData(fieldDef, totalSize));
            totalSize += fieldDef.getSize();
        }
        if (recordDefinition.getDevFieldDefinitions() != null) {
            for (DevFieldDefinition fieldDef2 : recordDefinition.getDevFieldDefinitions()) {
                FieldDefinition temp = new FieldDefinition(fieldDef2.getFieldDefinitionNumber(), fieldDef2.getSize(), fieldDef2.getBaseType(), fieldDef2.getName());
                this.fieldDataList.add(new FieldData(temp, totalSize));
                totalSize += fieldDef2.getSize();
            }
        }
        this.valueHolder = ByteBuffer.allocate(totalSize);
        this.valueHolder.order(recordDefinition.getByteOrder());
        for (FieldData fieldData : this.fieldDataList) {
            fieldData.invalidate();
        }
    }

    public GlobalFITMessage getGlobalFITMessage() {
        return this.globalFITMessage;
    }

    public RecordDefinition getRecordDefinition() {
        return this.recordDefinition;
    }

    public Long parseDataMessage(GarminByteBufferReader garminByteBufferReader, Long currentTimestamp) {
        garminByteBufferReader.setByteOrder(this.valueHolder.order());
        this.computedTimestamp = currentTimestamp;
        Long referenceTimestamp = null;
        for (FieldData fieldData : this.fieldDataList) {
            Long runningTimestamp = fieldData.parseDataMessage(garminByteBufferReader);
            if (runningTimestamp != null) {
                this.computedTimestamp = runningTimestamp;
                referenceTimestamp = runningTimestamp;
            }
        }
        return referenceTimestamp;
    }

    public void generateOutgoingDataPayload(MessageWriter writer) {
        writer.writeByte(this.recordHeader.generateOutgoingDataPayload());
        writer.writeBytes(this.valueHolder.array());
    }

    public void setFieldByNumber(int number, Object... value) {
        boolean found = false;
        Iterator<FieldData> it = this.fieldDataList.iterator();
        while (true) {
            if (!it.hasNext()) {
                break;
            }
            FieldData fieldData = it.next();
            if (fieldData.getNumber() == number) {
                fieldData.encode(value);
                found = true;
                break;
            }
        }
        if (!found) {
            throw new IllegalArgumentException("Unknown field number " + number);
        }
    }

    public void setFieldByName(String name, Object... value) {
        boolean found = false;
        Iterator<FieldData> it = this.fieldDataList.iterator();
        while (true) {
            if (!it.hasNext()) {
                break;
            }
            FieldData fieldData = it.next();
            if (fieldData.getName().equals(name)) {
                fieldData.encode(value);
                found = true;
                break;
            }
        }
        if (!found) {
            throw new IllegalArgumentException("Unknown field name " + name);
        }
    }

    public Object getFieldByNumber(int number) {
        for (FieldData fieldData : this.fieldDataList) {
            if (fieldData.getNumber() == number) {
                return fieldData.decode();
            }
        }
        return null;
    }

    public Object getFieldByName(String name) {
        for (FieldData fieldData : this.fieldDataList) {
            if (fieldData.getName().equals(name)) {
                return fieldData.decode();
            }
        }
        return null;
    }

    public int[] getFieldsNumbers() {
        int[] arr = new int[this.fieldDataList.size()];
        int count = 0;
        for (FieldData fieldData : this.fieldDataList) {
            int number = fieldData.getNumber();
            arr[count] = number;
            count++;
        }
        return arr;
    }

    public Long getComputedTimestamp() {
        return this.computedTimestamp;
    }

    public String toString() {
        String fieldValueString;
        GBToStringBuilder tsb = new GBToStringBuilder(this);
        if (getClass().getName().equals(RecordData.class.getName())) {
            tsb.append(this.globalFITMessage.name());
        }
        if (getComputedTimestamp() != null) {
            tsb.append(new Date(getComputedTimestamp().longValue() * 1000));
        }
        for (FieldData fieldData : this.fieldDataList) {
            String fieldName = !StringUtils.isBlank(fieldData.getName()) ? fieldData.getName() : "unknown_" + fieldData.getNumber() + fieldData;
            Object o = fieldData.decode();
            if (o == null) {
                fieldValueString = null;
            } else if (o instanceof Object[]) {
                fieldValueString = "[" + StringUtils.join((Object[]) o, ",") + "]";
            } else {
                fieldValueString = o.toString();
            }
            tsb.append(fieldName, fieldValueString);
        }
        return tsb.build();
    }

    /* loaded from: classes7.dex */
    private class FieldData {
        private final int baseSize;
        private final FieldDefinition fieldDefinition;
        private final int position;
        private final int size;

        public FieldData(FieldDefinition fieldDefinition, int position) {
            this.fieldDefinition = fieldDefinition;
            this.position = position;
            this.size = fieldDefinition.getSize();
            this.baseSize = fieldDefinition.getBaseType().getSize();
        }

        /* JADX INFO: Access modifiers changed from: private */
        public String getName() {
            return this.fieldDefinition.getName();
        }

        /* JADX INFO: Access modifiers changed from: private */
        public int getNumber() {
            return this.fieldDefinition.getNumber();
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void invalidate() {
            goToPosition();
            if (BaseType.STRING.equals(this.fieldDefinition.getBaseType())) {
                for (int i = 0; i < this.size; i++) {
                    RecordData.this.valueHolder.put((byte) 0);
                }
                return;
            }
            for (int i2 = 0; i2 < this.size / this.baseSize; i2++) {
                this.fieldDefinition.invalidate(RecordData.this.valueHolder);
            }
        }

        private void goToPosition() {
            RecordData.this.valueHolder.position(this.position);
        }

        /* JADX INFO: Access modifiers changed from: private */
        public Long parseDataMessage(GarminByteBufferReader garminByteBufferReader) {
            goToPosition();
            RecordData.this.valueHolder.put(garminByteBufferReader.readBytes(this.size));
            if (this.fieldDefinition.getNumber() == 253) {
                return (Long) decode();
            }
            return null;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void encode(Object... objects) {
            if ((objects[0] instanceof boolean[]) || (objects[0] instanceof short[]) || (objects[0] instanceof int[]) || (objects[0] instanceof long[]) || (objects[0] instanceof float[]) || (objects[0] instanceof double[])) {
                throw new IllegalArgumentException("Array of primitive types not supported, box them to objects");
            }
            goToPosition();
            int slots = this.size / this.baseSize;
            int i = 0;
            int length = objects.length;
            int i2 = 0;
            while (i2 < length) {
                Object o = objects[i2];
                int i3 = i + 1;
                if (i >= slots) {
                    throw new IllegalArgumentException("Number of elements in array was too big for the field");
                }
                if (BaseType.STRING.equals(this.fieldDefinition.getBaseType())) {
                    byte[] bytes = ((String) o).getBytes(StandardCharsets.UTF_8);
                    RecordData.this.valueHolder.put(Arrays.copyOf(bytes, Math.min(this.size - 1, bytes.length)));
                    RecordData.this.valueHolder.put((byte) 0);
                    return;
                } else {
                    this.fieldDefinition.encode(RecordData.this.valueHolder, o);
                    i2++;
                    i = i3;
                }
            }
        }

        /* JADX INFO: Access modifiers changed from: private */
        public Object decode() {
            goToPosition();
            if (BaseType.STRING.equals(this.fieldDefinition.getBaseType())) {
                byte[] bytes = new byte[this.size];
                RecordData.this.valueHolder.get(bytes);
                int zero = ArrayUtils.indexOf((byte) 0, bytes);
                if (zero < 0) {
                    return new String(bytes, StandardCharsets.UTF_8);
                }
                return new String(bytes, 0, zero, StandardCharsets.UTF_8);
            }
            if (this.size > this.baseSize) {
                Object[] arr = new Object[this.size / this.baseSize];
                for (int i = 0; i < arr.length; i++) {
                    arr[i] = this.fieldDefinition.decode(RecordData.this.valueHolder);
                }
                return arr;
            }
            return this.fieldDefinition.decode(RecordData.this.valueHolder);
        }

        public String toString() {
            return "(" + this.fieldDefinition.getBaseType().name() + "/" + this.size + ")";
        }
    }
}
