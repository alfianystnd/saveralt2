package id.icapps.savera.service.devices.sony.wena3.protocol.logic;

import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.service.devices.sony.wena3.protocol.packets.activity.ActivitySyncDataPacket;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes13.dex */
public class ActivitySyncPacketProcessor {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) ActivitySyncPacketProcessor.class);
    private static final int MAX_SEQ_NO = 127;
    private static final int RESET_SEQ_NO = 255;
    private ActivityPacketParser currentParser = null;
    private final List<ActivityPacketParser> parsers = new ArrayList();
    private int currentSeqNo = 255;
    private boolean haveHeader = false;

    public void registerParser(ActivityPacketParser parser) {
        this.parsers.add(parser);
    }

    public void receivePacket(ActivitySyncDataPacket packet, GBDevice device) {
        if (packet.sequenceNo == 255) {
            LOG.info("Initial packet received, off we go with a sync!");
            this.currentSeqNo = 255;
            resetAll();
        }
        if (packet.sequenceNo != this.currentSeqNo) {
            LOG.error("There was packet loss (skip " + this.currentSeqNo + " to " + packet.sequenceNo + ")");
            finalizeCurrentParserIfNeeded(device);
            return;
        }
        if (this.currentSeqNo == 127 || this.currentSeqNo == 255) {
            this.currentSeqNo = 0;
        } else {
            this.currentSeqNo++;
        }
        if (!packet.isCrcValid) {
            LOG.error("Received packet has invalid CRC");
            return;
        }
        switch (packet.type) {
            case HEADER:
                this.haveHeader = true;
                finalizeCurrentParserIfNeeded(device);
                Iterator<ActivityPacketParser> it = this.parsers.iterator();
                while (true) {
                    if (it.hasNext()) {
                        ActivityPacketParser parser = it.next();
                        if (parser.parseHeader(packet, device)) {
                            this.currentParser = parser;
                        }
                    }
                }
                if (this.currentParser == null) {
                    LOG.warn("No parsers can understand " + packet);
                    return;
                }
                return;
            case DATA:
                if (this.currentParser != null) {
                    this.currentParser.parsePacket(packet, device);
                    return;
                } else if (!this.haveHeader) {
                    LOG.warn("DATA arrived before HEADER: dropped " + packet);
                    return;
                } else {
                    LOG.warn("No parser known: dropped data packet " + packet);
                    return;
                }
            case FINISH:
                LOG.info("End of transmission received");
                finalizeCurrentParserIfNeeded(device);
                return;
            default:
                return;
        }
    }

    public void resetAll() {
        this.currentParser = null;
        for (ActivityPacketParser parser : this.parsers) {
            parser.reset();
        }
    }

    private void finalizeCurrentParserIfNeeded(GBDevice device) {
        if (this.currentParser != null) {
            this.currentParser.finishReceiving(device);
            this.currentParser = null;
        }
        this.haveHeader = false;
    }
}
