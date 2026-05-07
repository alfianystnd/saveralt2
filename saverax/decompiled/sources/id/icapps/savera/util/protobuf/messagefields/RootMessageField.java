package id.icapps.savera.util.protobuf.messagefields;

/* loaded from: classes10.dex */
public class RootMessageField extends NestedMessageField {
    public RootMessageField(MessageField... children) {
        super(0, children);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.util.protobuf.messagefields.MessageField
    public byte[] getStartBytes() {
        return new byte[0];
    }
}
