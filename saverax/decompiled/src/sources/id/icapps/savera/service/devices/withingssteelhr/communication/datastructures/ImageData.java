package id.icapps.savera.service.devices.withingssteelhr.communication.datastructures;

import java.nio.ByteBuffer;

/* loaded from: classes6.dex */
public class ImageData extends WithingsStructure {
    byte[] imageData;

    public void setImageData(byte[] imageData) {
        this.imageData = imageData;
    }

    @Override // id.icapps.savera.service.devices.withingssteelhr.communication.datastructures.WithingsStructure
    public short getLength() {
        if (this.imageData != null) {
            return (short) (this.imageData.length + 1 + 4);
        }
        return (short) 5;
    }

    @Override // id.icapps.savera.service.devices.withingssteelhr.communication.datastructures.WithingsStructure
    protected void fillinTypeSpecificData(ByteBuffer buffer) {
        if (this.imageData != null) {
            addByteArrayWithLengthByte(buffer, this.imageData);
        } else {
            addByteArrayWithLengthByte(buffer, new byte[0]);
        }
    }

    @Override // id.icapps.savera.service.devices.withingssteelhr.communication.datastructures.WithingsStructure
    public short getType() {
        return WithingsStructureType.IMAGE_DATA;
    }
}
