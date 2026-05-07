package id.icapps.savera.service.devices.withingssteelhr.communication.datastructures;

import java.nio.ByteBuffer;

/* loaded from: classes6.dex */
public class ActivitySampleMovement extends WithingsStructure {
    private int asc;
    private int desc;
    private int distance;
    private short steps;

    public short getSteps() {
        return this.steps;
    }

    public void setSteps(short steps) {
        this.steps = steps;
    }

    public int getDistance() {
        return this.distance;
    }

    public void setDistance(int distance) {
        this.distance = distance;
    }

    @Override // id.icapps.savera.service.devices.withingssteelhr.communication.datastructures.WithingsStructure
    public short getLength() {
        return (short) 18;
    }

    @Override // id.icapps.savera.service.devices.withingssteelhr.communication.datastructures.WithingsStructure
    protected void fillinTypeSpecificData(ByteBuffer buffer) {
        buffer.putShort(this.steps);
        buffer.putInt(this.distance);
        buffer.putInt(this.asc);
        buffer.putInt(this.desc);
    }

    @Override // id.icapps.savera.service.devices.withingssteelhr.communication.datastructures.WithingsStructure
    public void fillFromRawDataAsBuffer(ByteBuffer rawDataBuffer) {
        this.steps = rawDataBuffer.getShort();
        this.distance = rawDataBuffer.getInt();
        this.asc = rawDataBuffer.getInt();
        this.desc = rawDataBuffer.getInt();
    }

    @Override // id.icapps.savera.service.devices.withingssteelhr.communication.datastructures.WithingsStructure
    public short getType() {
        return WithingsStructureType.ACTIVITY_SAMPLE_MOVEMENT;
    }
}
