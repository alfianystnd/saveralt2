package id.icapps.savera.devices.lefun.commands;

import java.nio.ByteBuffer;

/* loaded from: classes15.dex */
public class GetPpgDataCommand extends BaseCommand {
    private short currentRecord;
    private byte day;
    private byte hour;
    private byte minute;
    private byte month;
    private byte[] ppgData;
    private byte ppgType;
    private byte second;
    private short totalRecords;
    private byte year;

    public int getPpgType() {
        return getLowestSetBitIndex(this.ppgType);
    }

    public void setPpgType(int type) {
        if (type < 0 || type > 2) {
            throw new IllegalArgumentException("Invalid PPG type");
        }
        this.ppgType = (byte) (1 << type);
    }

    public short getTotalRecords() {
        return this.totalRecords;
    }

    public short getCurrentRecord() {
        return this.currentRecord;
    }

    public byte getYear() {
        return this.year;
    }

    public byte getMonth() {
        return this.month;
    }

    public byte getDay() {
        return this.day;
    }

    public byte getHour() {
        return this.hour;
    }

    public byte getMinute() {
        return this.minute;
    }

    public byte getSecond() {
        return this.second;
    }

    public byte[] getPpgData() {
        return this.ppgData;
    }

    @Override // id.icapps.savera.devices.lefun.commands.BaseCommand
    protected void deserializeParams(byte id2, ByteBuffer params) {
        int dataLength;
        validateId(id2, (byte) 17);
        int paramsLength = params.limit() - params.position();
        if (paramsLength < 9) {
            throwUnexpectedLength();
        }
        this.ppgType = params.get();
        this.totalRecords = params.get();
        this.currentRecord = params.get();
        this.year = params.get();
        this.month = params.get();
        this.day = params.get();
        this.hour = params.get();
        this.minute = params.get();
        this.second = params.get();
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
        if (paramsLength < dataLength + 9) {
            throwUnexpectedLength();
        }
        this.ppgData = new byte[dataLength];
        params.get(this.ppgData);
        if (paramsLength == dataLength + 11) {
            this.totalRecords = (short) (this.totalRecords | (params.get() << 8));
            this.currentRecord = (short) (this.currentRecord | (params.get() << 8));
        } else if (paramsLength > dataLength + 11) {
            throwUnexpectedLength();
        }
    }

    @Override // id.icapps.savera.devices.lefun.commands.BaseCommand
    protected byte serializeParams(ByteBuffer params) {
        params.put(this.ppgType);
        return (byte) 17;
    }
}
