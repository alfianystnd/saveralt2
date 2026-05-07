package id.icapps.savera.service.devices.withingssteelhr.communication.datastructures;

import java.nio.ByteBuffer;
import java.util.Date;

/* loaded from: classes6.dex */
public class LiveWorkoutPauseState extends WithingsStructure {
    private int lengthInSeconds;
    private Date starttime;
    private byte yetunknown;

    public Date getStarttime() {
        return this.starttime;
    }

    public int getLengthInSeconds() {
        return this.lengthInSeconds;
    }

    @Override // id.icapps.savera.service.devices.withingssteelhr.communication.datastructures.WithingsStructure
    public short getLength() {
        return (short) 13;
    }

    @Override // id.icapps.savera.service.devices.withingssteelhr.communication.datastructures.WithingsStructure
    protected void fillinTypeSpecificData(ByteBuffer buffer) {
    }

    @Override // id.icapps.savera.service.devices.withingssteelhr.communication.datastructures.WithingsStructure
    protected void fillFromRawDataAsBuffer(ByteBuffer rawDataBuffer) {
        this.yetunknown = rawDataBuffer.get();
        long timestampInSeconds = rawDataBuffer.getInt() & 4294967295L;
        if (timestampInSeconds > 0) {
            this.starttime = new Date(1000 * timestampInSeconds);
        }
        this.lengthInSeconds = rawDataBuffer.getInt();
    }

    @Override // id.icapps.savera.service.devices.withingssteelhr.communication.datastructures.WithingsStructure
    public short getType() {
        return WithingsStructureType.LIVE_WORKOUT_PAUSE_STATE;
    }
}
