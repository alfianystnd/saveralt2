package id.icapps.savera.service.devices.withingssteelhr.communication.datastructures;

import java.nio.ByteBuffer;

/* loaded from: classes6.dex */
public class Locale extends WithingsStructure {
    private String locale;

    public Locale(String locale) {
        this.locale = "en";
        this.locale = locale;
    }

    @Override // id.icapps.savera.service.devices.withingssteelhr.communication.datastructures.WithingsStructure
    public short getLength() {
        return (short) ((this.locale != null ? this.locale.getBytes().length : 0) + 1 + 4);
    }

    @Override // id.icapps.savera.service.devices.withingssteelhr.communication.datastructures.WithingsStructure
    protected void fillinTypeSpecificData(ByteBuffer rawDataBuffer) {
        addStringAsBytesWithLengthByte(rawDataBuffer, this.locale);
    }

    @Override // id.icapps.savera.service.devices.withingssteelhr.communication.datastructures.WithingsStructure
    public short getType() {
        return WithingsStructureType.LOCALE;
    }
}
