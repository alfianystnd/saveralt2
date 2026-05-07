package id.icapps.savera.service.devices.withingssteelhr.communication.datastructures;

import java.nio.ByteBuffer;

/* loaded from: classes6.dex */
public class GetActivitySamples extends WithingsStructure {
    public short maxSampleCount;
    public long timestampFrom;

    public GetActivitySamples(long timestampFrom, short maxSampleCount) {
        this.timestampFrom = timestampFrom;
        this.maxSampleCount = maxSampleCount;
    }

    @Override // id.icapps.savera.service.devices.withingssteelhr.communication.datastructures.WithingsStructure
    public short getLength() {
        return (short) 10;
    }

    @Override // id.icapps.savera.service.devices.withingssteelhr.communication.datastructures.WithingsStructure
    protected void fillinTypeSpecificData(ByteBuffer buffer) {
        buffer.putInt((int) (this.timestampFrom & 4294967295L));
        buffer.putShort(this.maxSampleCount);
    }

    @Override // id.icapps.savera.service.devices.withingssteelhr.communication.datastructures.WithingsStructure
    public short getType() {
        return (short) 1286;
    }
}
