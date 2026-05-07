package id.icapps.savera.util.protobuf.messagefields;

import id.icapps.savera.util.protobuf.messagefields.MessageField;

/* loaded from: classes10.dex */
public class Int64MessageField extends VarintMessageField {
    public Int64MessageField(int fieldNumber, int value) {
        super(fieldNumber, value);
        this.fieldType = MessageField.FieldType.INT_64_BIT;
    }
}
