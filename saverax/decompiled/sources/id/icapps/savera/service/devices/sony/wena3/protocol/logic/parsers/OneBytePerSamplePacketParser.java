package id.icapps.savera.service.devices.sony.wena3.protocol.logic.parsers;

import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.service.devices.sony.wena3.protocol.packets.activity.ActivitySyncDataPacket;
import java.nio.ByteBuffer;
import java.util.Date;

/* loaded from: classes12.dex */
public class OneBytePerSamplePacketParser extends LinearSamplePacketParser<Integer> {
    public static final int ONE_MINUTE_IN_MS = 60000;

    @Override // id.icapps.savera.service.devices.sony.wena3.protocol.logic.parsers.LinearSamplePacketParser, id.icapps.savera.service.devices.sony.wena3.protocol.logic.parsers.SamplePacketParser, id.icapps.savera.service.devices.sony.wena3.protocol.logic.ActivityPacketParser
    public /* bridge */ /* synthetic */ void finishReceiving(GBDevice gBDevice) {
        super.finishReceiving(gBDevice);
    }

    @Override // id.icapps.savera.service.devices.sony.wena3.protocol.logic.parsers.SamplePacketParser, id.icapps.savera.service.devices.sony.wena3.protocol.logic.ActivityPacketParser
    public /* bridge */ /* synthetic */ boolean parseHeader(ActivitySyncDataPacket activitySyncDataPacket, GBDevice gBDevice) {
        return super.parseHeader(activitySyncDataPacket, gBDevice);
    }

    @Override // id.icapps.savera.service.devices.sony.wena3.protocol.logic.parsers.SamplePacketParser, id.icapps.savera.service.devices.sony.wena3.protocol.logic.ActivityPacketParser
    public /* bridge */ /* synthetic */ void parsePacket(ActivitySyncDataPacket activitySyncDataPacket, GBDevice gBDevice) {
        super.parsePacket(activitySyncDataPacket, gBDevice);
    }

    @Override // id.icapps.savera.service.devices.sony.wena3.protocol.logic.parsers.SamplePacketParser, id.icapps.savera.service.devices.sony.wena3.protocol.logic.ActivityPacketParser
    public /* bridge */ /* synthetic */ void reset() {
        super.reset();
    }

    @Override // id.icapps.savera.service.devices.sony.wena3.protocol.logic.parsers.LinearSamplePacketParser
    public /* bridge */ /* synthetic */ Date timestampOfSampleAtIndex(int i) {
        return super.timestampOfSampleAtIndex(i);
    }

    public OneBytePerSamplePacketParser(int headerMarker, int sampleDistanceInMs) {
        super(headerMarker, sampleDistanceInMs);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    @Override // id.icapps.savera.service.devices.sony.wena3.protocol.logic.parsers.LinearSamplePacketParser, id.icapps.savera.service.devices.sony.wena3.protocol.logic.parsers.SamplePacketParser
    public Integer takeSampleFromBuffer(ByteBuffer buffer) {
        return Integer.valueOf(buffer.get() & 255);
    }

    @Override // id.icapps.savera.service.devices.sony.wena3.protocol.logic.parsers.LinearSamplePacketParser, id.icapps.savera.service.devices.sony.wena3.protocol.logic.parsers.SamplePacketParser
    boolean canTakeSampleFromBuffer(ByteBuffer buffer) {
        return buffer.remaining() > 0;
    }
}
