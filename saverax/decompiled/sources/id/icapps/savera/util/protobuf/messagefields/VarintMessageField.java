package id.icapps.savera.util.protobuf.messagefields;

import id.icapps.savera.util.protobuf.ProtobufUtils;
import id.icapps.savera.util.protobuf.messagefields.MessageField;
import java.io.ByteArrayOutputStream;
import java.io.IOException;

/* loaded from: classes10.dex */
public class VarintMessageField extends MessageField {
    int fieldValueInt;

    public VarintMessageField(int fieldNumber, int value) {
        super(fieldNumber, MessageField.FieldType.VARINT);
        this.fieldValueInt = value;
    }

    @Override // id.icapps.savera.util.protobuf.messagefields.MessageField
    public void encode(ByteArrayOutputStream os) throws IOException {
        os.write(getStartBytes());
        os.write(ProtobufUtils.encode_varint(this.fieldValueInt));
    }
}
