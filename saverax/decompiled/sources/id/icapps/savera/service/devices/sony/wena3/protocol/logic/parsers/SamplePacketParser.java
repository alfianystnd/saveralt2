package id.icapps.savera.service.devices.sony.wena3.protocol.logic.parsers;

import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.service.devices.sony.wena3.protocol.logic.ActivityPacketParser;
import id.icapps.savera.service.devices.sony.wena3.protocol.packets.activity.ActivitySyncDataPacket;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes12.dex */
abstract class SamplePacketParser<Sample> implements ActivityPacketParser {
    static final /* synthetic */ boolean $assertionsDisabled = false;
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) SamplePacketParser.class);
    public List<Sample> accumulator = new ArrayList();
    private State currentState = State.READY;
    private final int headerMarker;

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: classes12.dex */
    public enum State {
        READY,
        RECEIVING,
        FINISHED
    }

    abstract boolean canTakeSampleFromBuffer(ByteBuffer byteBuffer);

    abstract Sample takeSampleFromBuffer(ByteBuffer byteBuffer);

    abstract boolean tryExtractingMetadataFromHeaderBuffer(ByteBuffer byteBuffer);

    public SamplePacketParser(int headerMarker) {
        this.headerMarker = headerMarker;
        reset();
    }

    @Override // id.icapps.savera.service.devices.sony.wena3.protocol.logic.ActivityPacketParser
    public void reset() {
        this.accumulator = new ArrayList();
        this.currentState = State.READY;
    }

    @Override // id.icapps.savera.service.devices.sony.wena3.protocol.logic.ActivityPacketParser
    public boolean parseHeader(ActivitySyncDataPacket packet, GBDevice sourceDevice) {
        if (!packet.isCrcValid) {
            throw new AssertionError();
        }
        if (packet.type != ActivitySyncDataPacket.PacketType.HEADER) {
            throw new AssertionError();
        }
        ByteBuffer buf = packet.dataBuffer();
        int type = buf.get();
        if (type != this.headerMarker) {
            LOG.debug("Received ASDP with marker " + type + ", not expected type");
            return false;
        }
        if (this.currentState != State.READY || !tryExtractingMetadataFromHeaderBuffer(buf)) {
            return false;
        }
        this.currentState = State.RECEIVING;
        LOG.info("Ready to receive packets");
        return true;
    }

    @Override // id.icapps.savera.service.devices.sony.wena3.protocol.logic.ActivityPacketParser
    public void parsePacket(ActivitySyncDataPacket packet, GBDevice sourceDevice) {
        if (this.currentState != State.RECEIVING) {
            throw new AssertionError();
        }
        if (!packet.isCrcValid) {
            throw new AssertionError();
        }
        if (packet.type != ActivitySyncDataPacket.PacketType.DATA) {
            throw new AssertionError();
        }
        ByteBuffer buf = packet.dataBuffer();
        while (canTakeSampleFromBuffer(buf)) {
            this.accumulator.add(takeSampleFromBuffer(buf));
        }
        LOG.info("Accumulated " + this.accumulator.size() + " samples");
    }

    @Override // id.icapps.savera.service.devices.sony.wena3.protocol.logic.ActivityPacketParser
    public void finishReceiving(GBDevice device) {
        if (this.currentState != State.RECEIVING) {
            throw new AssertionError();
        }
        this.currentState = State.FINISHED;
        reset();
    }
}
