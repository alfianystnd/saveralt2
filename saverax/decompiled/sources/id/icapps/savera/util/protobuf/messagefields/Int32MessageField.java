package id.icapps.savera.util.protobuf.messagefields;

import id.icapps.savera.util.protobuf.messagefields.MessageField;

/* loaded from: classes10.dex */
public class Int32MessageField extends VarintMessageField {
    public Int32MessageField(int fieldNumber, int value) {
        super(fieldNumber, value);
        this.fieldType = MessageField.FieldType.INT_32_BIT;
    }
}
