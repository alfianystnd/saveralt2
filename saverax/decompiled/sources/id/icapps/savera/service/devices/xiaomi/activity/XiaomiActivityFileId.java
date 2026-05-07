package id.icapps.savera.service.devices.xiaomi.activity;

import id.icapps.savera.util.DateTimeUtils;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import org.apache.commons.lang3.builder.CompareToBuilder;

/* loaded from: classes8.dex */
public class XiaomiActivityFileId implements Comparable<XiaomiActivityFileId> {
    static final /* synthetic */ boolean $assertionsDisabled = false;
    private final int detailType;
    private final int subtype;
    private final Date timestamp;
    private final int timezone;
    private final int type;
    private final int version;

    public XiaomiActivityFileId(Date timestamp, int timezone, int type, int subtype, int detailType, int version) {
        this.timestamp = timestamp;
        this.timezone = timezone;
        this.type = type;
        this.subtype = subtype;
        this.detailType = detailType;
        this.version = version;
    }

    public Date getTimestamp() {
        return this.timestamp;
    }

    public int getTimezone() {
        return this.timezone;
    }

    public Type getType() {
        return Type.fromCode(this.type);
    }

    public int getTypeCode() {
        return this.type;
    }

    public Subtype getSubtype() {
        return Subtype.fromCode(getType(), this.subtype);
    }

    public int getSubtypeCode() {
        return this.subtype;
    }

    public DetailType getDetailType() {
        return DetailType.fromCode(this.detailType);
    }

    public int getDetailTypeCode() {
        return this.detailType;
    }

    public int getVersion() {
        return this.version;
    }

    public byte[] toBytes() {
        ByteBuffer buf = ByteBuffer.allocate(7).order(ByteOrder.LITTLE_ENDIAN);
        buf.putInt((int) (this.timestamp.getTime() / 1000));
        buf.put((byte) this.timezone);
        buf.put((byte) this.version);
        buf.put((byte) ((this.type << 7) | (this.subtype << 2) | this.detailType));
        return buf.array();
    }

    public static XiaomiActivityFileId from(byte[] bytes) {
        if (bytes.length != 7) {
            throw new AssertionError();
        }
        return from(ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN));
    }

    public static XiaomiActivityFileId from(ByteBuffer buf) {
        int ts = buf.getInt();
        int tz = buf.get();
        int version = buf.get();
        int flags = buf.get();
        int type = (flags >> 7) & 1;
        int subtype = (flags & 127) >> 2;
        int detailType = flags & 3;
        return new XiaomiActivityFileId(new Date(ts * 1000), tz, type, subtype, detailType, version);
    }

    public String toString() {
        Type typeName = Type.fromCode(this.type);
        Subtype subtypeName = Subtype.fromCode(typeName, this.subtype);
        DetailType detailTypeName = DetailType.fromCode(this.detailType);
        return getClass().getSimpleName() + "{timestamp=" + DateTimeUtils.formatIso8601(this.timestamp) + ", timezone=" + this.timezone + ", type=" + typeName + String.format("(0x%02X)", Integer.valueOf(this.type)) + ", subtype=" + subtypeName + String.format("(0x%02X)", Integer.valueOf(this.subtype)) + ", detailType=" + detailTypeName + String.format("(0x%02X)", Integer.valueOf(this.detailType)) + ", version=" + this.version + "}";
    }

    @Override // java.lang.Comparable
    public int compareTo(XiaomiActivityFileId o) {
        return new CompareToBuilder().append(this.timestamp, o.timestamp).append(this.timezone, o.timezone).append(this.type, o.type).append(this.subtype, o.subtype).append(getDetailType().getFetchOrder(), o.getDetailType().getFetchOrder()).append(this.version, o.version).build().intValue();
    }

    public String getFilename() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd'T'HHmmss", Locale.US);
        return String.format(Locale.ROOT, "xiaomi_%s_%02X_%02X_%02X_v%d.bin", sdf.format(getTimestamp()), Integer.valueOf(getTypeCode()), Integer.valueOf(getSubtypeCode()), Integer.valueOf(getDetailTypeCode()), Integer.valueOf(getVersion()));
    }

    /* loaded from: classes8.dex */
    public enum Type {
        UNKNOWN(-1),
        ACTIVITY(0),
        SPORTS(1);

        private final int code;

        Type(int code) {
            this.code = code;
        }

        public int getCode() {
            return this.code;
        }

        public static Type fromCode(int code) {
            for (Type type : values()) {
                if (type.getCode() == code) {
                    return type;
                }
            }
            return UNKNOWN;
        }
    }

    /* loaded from: classes8.dex */
    public enum Subtype {
        UNKNOWN(Type.UNKNOWN, -1),
        ACTIVITY_DAILY(Type.ACTIVITY, 0),
        ACTIVITY_SLEEP_STAGES(Type.ACTIVITY, 3),
        ACTIVITY_MANUAL_SAMPLES(Type.ACTIVITY, 6),
        ACTIVITY_SLEEP(Type.ACTIVITY, 8),
        SPORTS_OUTDOOR_RUNNING(Type.SPORTS, 1),
        SPORTS_OUTDOOR_WALKING_V1(Type.SPORTS, 2),
        SPORTS_INDOOR_CYCLING(Type.SPORTS, 7),
        SPORTS_FREESTYLE(Type.SPORTS, 8),
        SPORTS_POOL_SWIMMING(Type.SPORTS, 9),
        SPORTS_HIIT(Type.SPORTS, 16),
        SPORTS_ELLIPTICAL(Type.SPORTS, 11),
        SPORTS_OUTDOOR_WALKING_V2(Type.SPORTS, 22),
        SPORTS_OUTDOOR_CYCLING(Type.SPORTS, 23);

        private final int code;
        private final Type type;

        Subtype(Type type, int code) {
            this.type = type;
            this.code = code;
        }

        public int getCode() {
            return this.code;
        }

        public static Subtype fromCode(Type type, int code) {
            for (Subtype subtype : values()) {
                if (subtype.type == type && subtype.getCode() == code) {
                    return subtype;
                }
            }
            return UNKNOWN;
        }
    }

    /* loaded from: classes8.dex */
    public enum DetailType {
        UNKNOWN(-1),
        DETAILS(0),
        SUMMARY(1),
        GPS_TRACK(2);

        private final int code;

        DetailType(int code) {
            this.code = code;
        }

        public int getCode() {
            return this.code;
        }

        public int getFetchOrder() {
            switch (ordinal()) {
                case 1:
                    return 1;
                case 2:
                    return 0;
                case 3:
                    return 2;
                default:
                    return 3;
            }
        }

        public static DetailType fromCode(int code) {
            for (DetailType detailType : values()) {
                if (detailType.getCode() == code) {
                    return detailType;
                }
            }
            return UNKNOWN;
        }
    }
}
