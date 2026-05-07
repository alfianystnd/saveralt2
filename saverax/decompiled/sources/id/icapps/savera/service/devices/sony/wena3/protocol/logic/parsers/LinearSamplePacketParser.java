package id.icapps.savera.service.devices.sony.wena3.protocol.logic.parsers;

import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.service.devices.sony.wena3.protocol.util.TimeUtil;
import java.nio.ByteBuffer;
import java.util.Date;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes12.dex */
abstract class LinearSamplePacketParser<Sample> extends SamplePacketParser<Sample> {
    static final /* synthetic */ boolean $assertionsDisabled = false;
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) LinearSamplePacketParser.class);
    private int msBetweenSamples;
    public Date startDate;

    @Override // id.icapps.savera.service.devices.sony.wena3.protocol.logic.parsers.SamplePacketParser
    abstract boolean canTakeSampleFromBuffer(ByteBuffer byteBuffer);

    @Override // id.icapps.savera.service.devices.sony.wena3.protocol.logic.parsers.SamplePacketParser
    abstract Sample takeSampleFromBuffer(ByteBuffer byteBuffer);

    public LinearSamplePacketParser(int headerMarker, int sampleDistanceInMs) {
        super(headerMarker);
        this.msBetweenSamples = 0;
        this.startDate = null;
        this.msBetweenSamples = sampleDistanceInMs;
        reset();
    }

    @Override // id.icapps.savera.service.devices.sony.wena3.protocol.logic.parsers.SamplePacketParser, id.icapps.savera.service.devices.sony.wena3.protocol.logic.ActivityPacketParser
    public void finishReceiving(GBDevice device) {
        Date estimatedEndDate = new Date(this.startDate.getTime() + (this.accumulator.size() * this.msBetweenSamples));
        LOG.info("Finished collecting " + this.accumulator.size() + " samples over " + this.startDate + " ~ " + estimatedEndDate);
        super.finishReceiving(device);
    }

    @Override // id.icapps.savera.service.devices.sony.wena3.protocol.logic.parsers.SamplePacketParser
    boolean tryExtractingMetadataFromHeaderBuffer(ByteBuffer buffer) {
        if (buffer.remaining() < 4) {
            LOG.error("Received ASDP header is too short");
            return false;
        }
        this.startDate = TimeUtil.wenaTimeToDate(buffer.getInt());
        return true;
    }

    public Date timestampOfSampleAtIndex(int index) {
        if (this.startDate != null) {
            return index == 0 ? this.startDate : new Date(this.startDate.getTime() + (this.msBetweenSamples * index));
        }
        throw new AssertionError();
    }
}
