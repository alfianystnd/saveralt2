package id.icapps.savera.service.devices.garmin.messages;

import id.icapps.savera.service.devices.garmin.GarminTimeUtils;
import id.icapps.savera.service.devices.garmin.messages.GFDIMessage;
import java.util.TimeZone;
import p010j$.time.Instant;
import p010j$.time.ZoneId;
import p010j$.time.zone.ZoneOffsetTransition;
import p010j$.time.zone.ZoneRules;

/* loaded from: classes8.dex */
public class CurrentTimeRequestMessage extends GFDIMessage {
    private final int referenceID;

    public CurrentTimeRequestMessage(int referenceID, GFDIMessage.GarminMessage garminMessage) {
        this.garminMessage = garminMessage;
        this.referenceID = referenceID;
        this.statusMessage = null;
    }

    public static CurrentTimeRequestMessage parseIncoming(GFDIMessage.MessageReader reader, GFDIMessage.GarminMessage garminMessage) {
        int referenceID = reader.readInt();
        return new CurrentTimeRequestMessage(referenceID, garminMessage);
    }

    @Override // id.icapps.savera.service.devices.garmin.messages.GFDIMessage
    protected boolean generateOutgoing() {
        Instant now = Instant.now();
        ZoneRules zoneRules = ZoneId.systemDefault().getRules();
        int dstOffset = (int) zoneRules.getDaylightSavings(now).getSeconds();
        int timeZoneOffset = TimeZone.getDefault().getOffset(now.toEpochMilli()) / 1000;
        int garminTimestamp = GarminTimeUtils.unixTimeToGarminTimestamp((int) now.getEpochSecond());
        ZoneOffsetTransition nextTransitionStart = zoneRules.nextTransition(now);
        int nextTransitionStartsTs = (int) nextTransitionStart.toEpochSecond();
        int nextTransitionEndsTs = (int) zoneRules.nextTransition(nextTransitionStart.getInstant()).toEpochSecond();
        LOG.info("Processing current time request #{}: time={}, DST={}, ofs={}", Integer.valueOf(this.referenceID), Integer.valueOf(garminTimestamp), Integer.valueOf(dstOffset), Integer.valueOf(timeZoneOffset));
        MessageWriter writer = new MessageWriter(this.response);
        writer.writeShort(0);
        writer.writeShort(GFDIMessage.GarminMessage.RESPONSE.getId());
        writer.writeShort(this.garminMessage.getId());
        writer.writeByte(GFDIMessage.Status.ACK.ordinal());
        writer.writeInt(this.referenceID);
        writer.writeInt(garminTimestamp);
        writer.writeInt(timeZoneOffset);
        writer.writeInt(GarminTimeUtils.unixTimeToGarminTimestamp(nextTransitionEndsTs));
        writer.writeInt(GarminTimeUtils.unixTimeToGarminTimestamp(nextTransitionStartsTs));
        return true;
    }
}
