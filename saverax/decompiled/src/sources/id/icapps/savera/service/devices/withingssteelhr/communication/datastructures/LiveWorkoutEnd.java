package id.icapps.savera.service.devices.withingssteelhr.communication.datastructures;

import java.nio.ByteBuffer;
import java.util.Date;

/* loaded from: classes6.dex */
public class LiveWorkoutEnd extends WithingsStructure {
    private Date endtime;

    public Date getEndtime() {
        return this.endtime;
    }

    @Override // id.icapps.savera.service.devices.withingssteelhr.communication.datastructures.WithingsStructure
    public short getLength() {
        return (short) 8;
    }

    @Override // id.icapps.savera.service.devices.withingssteelhr.communication.datastructures.WithingsStructure
    protected void fillinTypeSpecificData(ByteBuffer buffer) {
    }

    @Override // id.icapps.savera.service.devices.withingssteelhr.communication.datastructures.WithingsStructure
    protected void fillFromRawDataAsBuffer(ByteBuffer rawDataBuffer) {
        long timestampInSeconds = rawDataBuffer.getInt() & 4294967295L;
        this.endtime = new Date(1000 * timestampInSeconds);
    }

    @Override // id.icapps.savera.service.devices.withingssteelhr.communication.datastructures.WithingsStructure
    public short getType() {
        return WithingsStructureType.LIVE_WORKOUT_END;
    }
}
