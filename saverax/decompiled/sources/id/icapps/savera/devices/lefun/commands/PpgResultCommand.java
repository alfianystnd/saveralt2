package id.icapps.savera.devices.lefun.commands;

import java.nio.ByteBuffer;

/* loaded from: classes15.dex */
public class PpgResultCommand extends BaseCommand {
    private byte[] ppgData;
    private byte ppgType;

    public int getPpgType() {
        return getLowestSetBitIndex(this.ppgType);
    }

    public byte[] getPpgData() {
        return this.ppgData;
    }

    @Override // id.icapps.savera.devices.lefun.commands.BaseCommand
    protected void deserializeParams(byte id2, ByteBuffer params) {
        int dataLength;
        validateId(id2, (byte) 16);
        int paramsLength = params.limit() - params.position();
        if (paramsLength < 1) {
            throwUnexpectedLength();
        }
        this.ppgType = params.get();
        int typeIndex = getPpgType();
        switch (typeIndex) {
            case 0:
            case 2:
                dataLength = 1;
                break;
            case 1:
                dataLength = 2;
                break;
            default:
                throw new IllegalArgumentException("Unknown PPG type");
        }
        if (paramsLength != dataLength + 1) {
            throwUnexpectedLength();
        }
        this.ppgData = new byte[dataLength];
        params.get(this.ppgData);
    }

    @Override // id.icapps.savera.devices.lefun.commands.BaseCommand
    protected byte serializeParams(ByteBuffer params) {
        throw new UnsupportedOperationException();
    }
}
