package id.icapps.savera.service.devices.huami.zeppos;

import id.icapps.savera.entities.BaseActivitySummary;
import id.icapps.savera.model.ActivityPoint;
import id.icapps.savera.model.ActivityTrack;
import id.icapps.savera.model.GPSCoordinate;
import id.icapps.savera.service.devices.huami.AbstractHuamiActivityDetailsParser;
import java.nio.ByteBuffer;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import org.apache.commons.lang3.ArrayUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import p010j$.util.DesugarTimeZone;

/* loaded from: classes10.dex */
public class ZeppOsActivityDetailsParser extends AbstractHuamiActivityDetailsParser {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) ZeppOsActivityDetailsParser.class);
    private static final SimpleDateFormat SDF = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS", Locale.US);
    private double altitude;
    private ActivityPoint lastActivityPoint;
    private long latitude;
    private long longitude;
    private Date timestamp;
    private long offset = 0;
    private final ActivityTrack activityTrack = new ActivityTrack();

    static {
        SDF.setTimeZone(DesugarTimeZone.getTimeZone("UTC"));
    }

    public ZeppOsActivityDetailsParser(BaseActivitySummary summary) {
        this.timestamp = summary.getStartTime();
        this.longitude = summary.getBaseLongitude().intValue();
        this.latitude = summary.getBaseLatitude().intValue();
        this.altitude = summary.getBaseAltitude().intValue();
        this.activityTrack.setUser(summary.getUser());
        this.activityTrack.setDevice(summary.getDevice());
        this.activityTrack.setName(createActivityName(summary));
    }

    /* JADX WARN: Failed to find 'out' block for switch in B:11:0x007d. Please report as an issue. */
    /* JADX WARN: Multi-variable type inference failed */
    /* JADX WARN: Removed duplicated region for block: B:16:0x00b3 A[SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:20:0x000f A[SYNTHETIC] */
    @Override // id.icapps.savera.service.devices.huami.AbstractHuamiActivityDetailsParser
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    public id.icapps.savera.model.ActivityTrack parse(byte[] r11) throws id.icapps.savera.GBException {
        /*
            Method dump skipped, instructions count: 302
            To view this dump add '--comments-level debug' option
        */
        throw new UnsupportedOperationException("Method not decompiled: id.icapps.savera.service.devices.huami.zeppos.ZeppOsActivityDetailsParser.parse(byte[]):id.icapps.savera.model.ActivityTrack");
    }

    private void consumeTimestamp(ByteBuffer buf) {
        buf.getInt();
        this.timestamp = new Date(buf.getLong());
        this.offset = 0L;
    }

    private void consumeTimestampOffset(ByteBuffer buf) {
        this.offset = buf.getShort();
    }

    private void consumeGpsCoords(ByteBuffer buf) {
        buf.get(new byte[6]);
        this.longitude = buf.getInt();
        this.latitude = buf.getInt();
        buf.get(new byte[6]);
        addNewGpsCoordinates();
        convertHuamiValueToDecimalDegrees(this.longitude);
        convertHuamiValueToDecimalDegrees(this.latitude);
    }

    private void consumeGpsDelta(ByteBuffer buf) {
        consumeTimestampOffset(buf);
        short longitudeDelta = buf.getShort();
        short latitudeDelta = buf.getShort();
        buf.getShort();
        this.longitude += longitudeDelta;
        this.latitude += latitudeDelta;
        if (this.lastActivityPoint == null) {
            String timestampStr = SDF.format(new Date(this.timestamp.getTime() + this.offset));
            LOG.warn("{}: Got GPS delta before GPS coords, ignoring", timestampStr);
        } else {
            addNewGpsCoordinates();
        }
    }

    private void consumeStatus(ByteBuffer buf) {
        consumeTimestampOffset(buf);
        int statusCode = buf.getShort();
        switch (statusCode) {
            case 1:
                return;
            case 2:
            case 3:
            default:
                String.format("unknown (0x%X)", Integer.valueOf(statusCode));
                LOG.warn("Unknown status code {}", String.format("0x%X", Integer.valueOf(statusCode)));
                return;
            case 4:
                this.activityTrack.startNewSegment();
                return;
            case 5:
                this.activityTrack.startNewSegment();
                return;
            case 6:
                return;
        }
    }

    private void consumeSpeed(ByteBuffer buf) {
        consumeTimestampOffset(buf);
        buf.getShort();
        buf.getShort();
        buf.getShort();
    }

    private void consumeAltitude(ByteBuffer buf) {
        consumeTimestampOffset(buf);
        this.altitude = (int) (buf.getInt() / 100.0f);
        ActivityPoint ap = getCurrentActivityPoint();
        if (ap != null) {
            GPSCoordinate newCoordinate = new GPSCoordinate(ap.getLocation().getLongitude(), ap.getLocation().getLatitude(), this.altitude);
            ap.setLocation(newCoordinate);
        }
    }

    private void consumeHeartRate(ByteBuffer buf) {
        consumeTimestampOffset(buf);
        int heartRate = buf.get() & 255;
        ActivityPoint ap = getCurrentActivityPoint();
        if (ap != null) {
            ap.setHeartRate(heartRate);
        }
    }

    private ActivityPoint getCurrentActivityPoint() {
        if (this.lastActivityPoint == null) {
            return null;
        }
        long currentTime = this.timestamp.getTime() + this.offset;
        if (currentTime - this.lastActivityPoint.getTime().getTime() > 500) {
            addNewGpsCoordinates();
            return this.lastActivityPoint;
        }
        return this.lastActivityPoint;
    }

    private void addNewGpsCoordinates() {
        GPSCoordinate coordinate = new GPSCoordinate(convertHuamiValueToDecimalDegrees(this.longitude), convertHuamiValueToDecimalDegrees(this.latitude), this.altitude);
        if (this.lastActivityPoint != null && this.lastActivityPoint.getLocation() != null && this.lastActivityPoint.getLocation().equals(coordinate)) {
            return;
        }
        ActivityPoint ap = new ActivityPoint(new Date(this.timestamp.getTime() + this.offset));
        ap.setLocation(coordinate);
        add(ap);
    }

    private void add(ActivityPoint ap) {
        if (ap == this.lastActivityPoint) {
            LOG.debug("skipping point!");
        } else {
            this.lastActivityPoint = ap;
            this.activityTrack.addTrackPoint(ap);
        }
    }

    private void trace(String format, Object... args) {
        Object[] argsWithDate = ArrayUtils.insert(0, args, SDF.format(new Date(this.timestamp.getTime() + this.offset)));
        LOG.debug("{}: " + format, argsWithDate);
    }

    /* loaded from: classes10.dex */
    private enum Type {
        TIMESTAMP(1, 12),
        GPS_COORDS(2, 20),
        GPS_DELTA(3, 8),
        STATUS(4, 4),
        SPEED(5, 8),
        ALTITUDE(7, 6),
        HEARTRATE(8, 3),
        STRENGTH_SET(15, 34);

        private final byte code;
        private final int expectedLength;

        Type(int code, int expectedLength) {
            this.code = (byte) code;
            this.expectedLength = expectedLength;
        }

        public byte getCode() {
            return this.code;
        }

        public int getExpectedLength() {
            return this.expectedLength;
        }

        public static Type fromCode(byte code) {
            for (Type type : values()) {
                if (type.getCode() == code) {
                    return type;
                }
            }
            return null;
        }
    }
}
