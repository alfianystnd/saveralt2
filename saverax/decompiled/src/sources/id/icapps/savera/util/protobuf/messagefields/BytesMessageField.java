package id.icapps.savera.util.protobuf.messagefields;

import id.icapps.savera.util.protobuf.messagefields.MessageField;
import java.io.ByteArrayOutputStream;
import java.io.IOException;

/* loaded from: classes10.dex */
public class BytesMessageField extends MessageField {
    private byte[] fieldValueBytes;

    protected BytesMessageField(int fieldNumber, byte[] value) {
        super(fieldNumber, MessageField.FieldType.LENGTH_DELIMITED);
        this.fieldValueBytes = value;
    }

    @Override // id.icapps.savera.util.protobuf.messagefields.MessageField
    public void encode(ByteArrayOutputStream os) throws IOException {
    }
}
