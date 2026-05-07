package id.icapps.savera.util.protobuf.messagefields;

import id.icapps.savera.util.protobuf.ProtobufUtils;
import id.icapps.savera.util.protobuf.messagefields.MessageField;
import java.io.ByteArrayOutputStream;
import java.io.IOException;

/* loaded from: classes10.dex */
public class NestedMessageField extends MessageField {
    MessageField[] children;

    public NestedMessageField(int fieldNumber, MessageField... children) {
        super(fieldNumber, MessageField.FieldType.LENGTH_DELIMITED);
        this.children = children;
    }

    @Override // id.icapps.savera.util.protobuf.messagefields.MessageField
    public void encode(ByteArrayOutputStream os) throws IOException {
        ByteArrayOutputStream childStream = new ByteArrayOutputStream();
        for (MessageField child : this.children) {
            child.encode(childStream);
        }
        os.write(getStartBytes());
        os.write(ProtobufUtils.encode_varint(childStream.size()));
        os.write(childStream.toByteArray());
    }
}
