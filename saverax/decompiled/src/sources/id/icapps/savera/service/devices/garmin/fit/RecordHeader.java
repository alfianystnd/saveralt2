package id.icapps.savera.service.devices.garmin.fit;

/* loaded from: classes7.dex */
public class RecordHeader {
    static final /* synthetic */ boolean $assertionsDisabled = false;
    private final boolean definition;
    private final boolean developerData;
    private final int localMessageType;
    private final Integer timeOffset;

    public RecordHeader(boolean definition, boolean developerData, int localMessageType, Integer timeOffset) {
        this.definition = definition;
        this.developerData = developerData;
        this.localMessageType = localMessageType;
        this.timeOffset = timeOffset;
    }

    public RecordHeader(byte header) {
        if ((header & 128) == 128) {
            this.definition = false;
            this.developerData = false;
            this.localMessageType = (header >> 5) & 3;
            this.timeOffset = Integer.valueOf(header & 31);
            return;
        }
        this.definition = (header & 64) == 64;
        this.developerData = (header & 32) == 32;
        this.localMessageType = header & 15;
        this.timeOffset = null;
    }

    public int getLocalMessageType() {
        return this.localMessageType;
    }

    public Integer getTimeOffset() {
        return this.timeOffset;
    }

    public boolean isCompressedTimestamp() {
        return this.timeOffset != null;
    }

    public boolean isDeveloperData() {
        return this.developerData;
    }

    public boolean isDefinition() {
        return this.definition;
    }

    public byte generateOutgoingDefinitionPayload() {
        if (!this.definition && !this.developerData) {
            if (this.timeOffset == null) {
                throw new AssertionError();
            }
            return (byte) (this.timeOffset.intValue() | (((byte) this.localMessageType) << 5));
        }
        byte base = (byte) this.localMessageType;
        if (this.definition) {
            base = (byte) (base | 64);
        }
        if (this.developerData) {
            return (byte) (base | 32);
        }
        return base;
    }

    public byte generateOutgoingDataPayload() {
        if (!this.definition && !this.developerData && this.timeOffset != null) {
            return (byte) (this.timeOffset.intValue() | (((byte) this.localMessageType) << 5));
        }
        byte base = (byte) this.localMessageType;
        if (this.developerData) {
            return (byte) (base | 32);
        }
        return base;
    }

    public String toString() {
        return "Local Message: " + this.localMessageType;
    }
}
