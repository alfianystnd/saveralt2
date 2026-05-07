package id.icapps.savera.util.protobuf.messagefields;

import id.icapps.savera.util.protobuf.ProtobufUtils;
import id.icapps.savera.util.protobuf.messagefields.MessageField;
import java.io.ByteArrayOutputStream;
import java.io.IOException;

/* loaded from: classes10.dex */
public class StringMessageField extends MessageField {
    String fieldValueString;

    public StringMessageField(int fieldNumber, String value) {
        super(fieldNumber, MessageField.FieldType.LENGTH_DELIMITED);
        this.fieldValueString = value;
    }

    @Override // id.icapps.savera.util.protobuf.messagefields.MessageField
    public void encode(ByteArrayOutputStream os) throws IOException {
        os.write(getStartBytes());
        os.write(ProtobufUtils.encode_varint(this.fieldValueString.length()));
        os.write(this.fieldValueString.getBytes());
    }
}
