package id.icapps.savera.service.devices.xiaomi.activity.impl;

import java.nio.ByteBuffer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes13.dex */
public class XiaomiComplexActivityParser {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) XiaomiComplexActivityParser.class);
    private final ByteBuffer buf;
    private int currentGroup = -1;
    private int currentGroupBits;
    private int currentVal;
    private final byte[] header;

    public XiaomiComplexActivityParser(byte[] header, ByteBuffer buf) {
        this.header = header;
        this.buf = buf;
    }

    public void reset() {
        this.currentGroup = -1;
        this.currentGroupBits = 0;
        this.currentVal = 0;
    }

    public boolean nextGroup(int nBits) {
        this.currentGroup++;
        if (this.currentGroup >= this.header.length * 2) {
            LOG.error("Header too small for group {}", Integer.valueOf(this.currentGroup));
            consume(nBits);
            return false;
        }
        if ((getCurrentNibble() & 8) == 0) {
            return false;
        }
        this.currentGroupBits = nBits;
        this.currentVal = consume(nBits);
        return (getCurrentNibble() & 8) != 0;
    }

    private int consume(int nBits) {
        switch (nBits) {
            case 8:
                return this.buf.get() & 255;
            case 16:
                return this.buf.getShort() & 65535;
            case 32:
                return this.buf.getInt();
            default:
                throw new IllegalArgumentException("Unsupported number of bits " + nBits);
        }
    }

    private int getCurrentNibble() {
        int headerByte = this.currentGroup / 2;
        if (this.currentGroup % 2 == 0) {
            return (this.header[headerByte] & 240) >> 4;
        }
        return this.header[headerByte] & 15;
    }

    public boolean hasFirst() {
        return isValid(0);
    }

    public boolean hasSecond() {
        return isValid(1);
    }

    public boolean hasThird() {
        return isValid(2);
    }

    public boolean isValid(int idx) {
        if (idx < 0 || idx > 2) {
            throw new IllegalArgumentException("Invalid idx " + idx);
        }
        return (getCurrentNibble() & (1 << (2 - idx))) != 0;
    }

    public int get(int idx, int nBits) {
        int shift = (this.currentGroupBits - idx) - nBits;
        return (this.currentVal & (((1 << nBits) - 1) << shift)) >>> shift;
    }
}
