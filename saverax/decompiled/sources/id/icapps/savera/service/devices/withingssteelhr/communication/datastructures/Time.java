package id.icapps.savera.service.devices.withingssteelhr.communication.datastructures;

import java.nio.ByteBuffer;
import java.util.TimeZone;
import p010j$.time.Instant;
import p010j$.time.ZoneId;
import p010j$.time.zone.ZoneOffsetTransition;
import p010j$.time.zone.ZoneRules;

/* loaded from: classes6.dex */
public class Time extends WithingsStructure {
    private Instant nextDaylightSavingTransition;
    private int nextDaylightSavingTransitionOffsetInSeconds;
    private Instant now = Instant.now();
    private int timeOffsetInSeconds;

    public Time() {
        TimeZone timezone = TimeZone.getDefault();
        this.timeOffsetInSeconds = timezone.getOffset(this.now.toEpochMilli()) / 1000;
        ZoneId zoneId = ZoneId.systemDefault();
        ZoneRules zoneRules = zoneId.getRules();
        ZoneOffsetTransition nextTransition = zoneRules.nextTransition(Instant.now());
        long nextTransitionTs = 0;
        if (nextTransition != null) {
            nextTransitionTs = nextTransition.getDateTimeBefore().atZone2(zoneId).toEpochSecond();
            this.nextDaylightSavingTransitionOffsetInSeconds = nextTransition.getOffsetAfter().getTotalSeconds();
        }
        this.nextDaylightSavingTransition = Instant.ofEpochSecond(nextTransitionTs);
    }

    public Instant getNow() {
        return this.now;
    }

    public void setNow(Instant now) {
        this.now = now;
    }

    public int getTimeOffsetInSeconds() {
        return this.timeOffsetInSeconds;
    }

    public void setTimeOffsetInSeconds(int TimeOffsetInSeconds) {
        this.timeOffsetInSeconds = TimeOffsetInSeconds;
    }

    public Instant getNextDaylightSavingTransition() {
        return this.nextDaylightSavingTransition;
    }

    public void setNextDaylightSavingTransition(Instant nextDaylightSavingTransition) {
        this.nextDaylightSavingTransition = nextDaylightSavingTransition;
    }

    public int getNextDaylightSavingTransitionOffsetInSeconds() {
        return this.nextDaylightSavingTransitionOffsetInSeconds;
    }

    public void setNextDaylightSavingTransitionOffsetInSeconds(int nextDaylightSavingTransitionOffsetInSeconds) {
        this.nextDaylightSavingTransitionOffsetInSeconds = nextDaylightSavingTransitionOffsetInSeconds;
    }

    @Override // id.icapps.savera.service.devices.withingssteelhr.communication.datastructures.WithingsStructure
    public short getType() {
        return (short) 1281;
    }

    @Override // id.icapps.savera.service.devices.withingssteelhr.communication.datastructures.WithingsStructure
    public short getLength() {
        return (short) 20;
    }

    @Override // id.icapps.savera.service.devices.withingssteelhr.communication.datastructures.WithingsStructure
    protected void fillinTypeSpecificData(ByteBuffer rawDataBuffer) {
        rawDataBuffer.putInt((int) this.now.getEpochSecond());
        rawDataBuffer.putInt(this.timeOffsetInSeconds);
        rawDataBuffer.putInt((int) this.nextDaylightSavingTransition.getEpochSecond());
        rawDataBuffer.putInt(this.nextDaylightSavingTransitionOffsetInSeconds);
    }
}
