package id.icapps.savera.service.devices.withingssteelhr.communication.datastructures;

import java.nio.ByteBuffer;

/* loaded from: classes6.dex */
public class ImageMetaData extends WithingsStructure {
    private byte height;
    private byte unknown = 0;
    private byte width;

    public byte getWidth() {
        return this.width;
    }

    public void setWidth(byte width) {
        this.width = width;
    }

    public byte getHeight() {
        return this.height;
    }

    public void setHeight(byte height) {
        this.height = height;
    }

    @Override // id.icapps.savera.service.devices.withingssteelhr.communication.datastructures.WithingsStructure
    public short getLength() {
        return (short) 7;
    }

    @Override // id.icapps.savera.service.devices.withingssteelhr.communication.datastructures.WithingsStructure
    protected void fillinTypeSpecificData(ByteBuffer buffer) {
        buffer.put(this.unknown);
        buffer.put(this.width);
        buffer.put(this.height);
    }

    @Override // id.icapps.savera.service.devices.withingssteelhr.communication.datastructures.WithingsStructure
    public void fillFromRawDataAsBuffer(ByteBuffer rawDataBuffer) {
        this.unknown = rawDataBuffer.get();
        this.width = rawDataBuffer.get();
        this.height = rawDataBuffer.get();
    }

    @Override // id.icapps.savera.service.devices.withingssteelhr.communication.datastructures.WithingsStructure
    public short getType() {
        return WithingsStructureType.IMAGE_META_DATA;
    }
}
