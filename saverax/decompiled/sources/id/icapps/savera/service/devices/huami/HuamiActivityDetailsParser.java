package id.icapps.savera.service.devices.huami;

import id.icapps.savera.GBException;
import id.icapps.savera.entities.BaseActivitySummary;
import id.icapps.savera.model.ActivityPoint;
import id.icapps.savera.model.ActivityTrack;
import id.icapps.savera.model.GPSCoordinate;
import id.icapps.savera.service.btle.BLETypeConversions;
import id.icapps.savera.util.C2505GB;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.concurrent.TimeUnit;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes9.dex */
public class HuamiActivityDetailsParser extends AbstractHuamiActivityDetailsParser {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) HuamiActivityDetailsParser.class);
    private static final byte TYPE_GPS = 0;
    private static final byte TYPE_HR = 1;
    private static final byte TYPE_PAUSE = 2;
    private static final byte TYPE_RESUME = 3;
    private static final byte TYPE_SPEED4 = 4;
    private static final byte TYPE_SPEED5 = 5;
    private static final byte TYPE_SPEED6 = 6;
    private static final byte TYPE_SWIMMING = 8;
    private final ActivityTrack activityTrack = new ActivityTrack();
    private int baseAltitude;
    private final Date baseDate;
    private long baseLatitude;
    private long baseLongitude;
    private ActivityPoint lastActivityPoint;
    private boolean skipCounterByte;

    public void setSkipCounterByte(boolean skipCounterByte) {
        this.skipCounterByte = skipCounterByte;
    }

    public HuamiActivityDetailsParser(BaseActivitySummary summary) {
        this.baseLongitude = summary.getBaseLongitude().intValue();
        this.baseLatitude = summary.getBaseLatitude().intValue();
        this.baseAltitude = summary.getBaseAltitude().intValue();
        this.baseDate = summary.getStartTime();
        this.activityTrack.setUser(summary.getUser());
        this.activityTrack.setDevice(summary.getDevice());
        this.activityTrack.setName(createActivityName(summary));
    }

    @Override // id.icapps.savera.service.devices.huami.AbstractHuamiActivityDetailsParser
    public ActivityTrack parse(byte[] bytes) throws GBException {
        int i;
        byte type;
        int i2;
        int i3 = 0;
        long totalTimeOffset = 0;
        int lastTimeOffset = 0;
        while (i3 < bytes.length) {
            try {
                if (this.skipCounterByte && i3 % 17 == 0) {
                    i3++;
                }
                i = i3 + 1;
                try {
                    type = bytes[i3];
                    i2 = i + 1;
                } catch (IndexOutOfBoundsException e) {
                    ex = e;
                }
            } catch (IndexOutOfBoundsException e2) {
                ex = e2;
            }
            try {
                int timeOffset = BLETypeConversions.toUnsigned(bytes[i]);
                if (lastTimeOffset <= timeOffset) {
                    timeOffset -= lastTimeOffset;
                    lastTimeOffset += timeOffset;
                } else {
                    lastTimeOffset = timeOffset;
                }
                totalTimeOffset += timeOffset;
                switch (type) {
                    case 0:
                        i3 = i2 + consumeGPSAndUpdateBaseLocation(bytes, i2, totalTimeOffset);
                        break;
                    case 1:
                        i3 = i2 + consumeHeartRate(bytes, i2, totalTimeOffset);
                        break;
                    case 2:
                        i3 = i2 + consumePause(bytes, i2);
                        break;
                    case 3:
                        i3 = i2 + consumeResume(bytes, i2);
                        break;
                    case 4:
                        i3 = i2 + consumeSpeed4(bytes, i2);
                        break;
                    case 5:
                        i3 = i2 + consumeSpeed5(bytes, i2);
                        break;
                    case 6:
                        i3 = i2 + consumeSpeed6(bytes, i2);
                        break;
                    case 7:
                    default:
                        LOG.warn("unknown packet type" + ((int) type));
                        i3 = i2 + 6;
                        break;
                    case 8:
                        i3 = i2 + consumeSwimming(bytes, i2);
                        break;
                }
            } catch (IndexOutOfBoundsException e3) {
                ex = e3;
                throw new GBException("Error parsing activity details: " + ex.getMessage(), ex);
            }
        }
        fixupMissingTimestamps(this.activityTrack);
        return this.activityTrack;
    }

    private void fixupMissingTimestamps(ActivityTrack activityTrack) {
        int pointer = 0;
        try {
            List<ActivityPoint> activityPointList = new ArrayList<>();
            for (List<ActivityPoint> segment : activityTrack.getSegments()) {
                activityPointList.addAll(segment);
            }
            Date gpsStartTime = null;
            List<ActivityPoint> entriesToFixUp = new ArrayList<>();
            while (true) {
                if (pointer >= activityPointList.size() - 1) {
                    break;
                }
                ActivityPoint activityPoint = activityPointList.get(pointer);
                if (activityPoint.getLocation() == null) {
                    pointer++;
                } else if (activityPoint.getTime().equals(activityPointList.get(pointer + 1).getTime())) {
                    entriesToFixUp.add(activityPoint);
                    pointer++;
                } else {
                    entriesToFixUp.add(activityPoint);
                    gpsStartTime = activityPointList.get(pointer + 1).getTime();
                    break;
                }
            }
            if (gpsStartTime != null) {
                long differenceInSec = TimeUnit.SECONDS.convert(Math.abs(gpsStartTime.getTime() - this.baseDate.getTime()), TimeUnit.MILLISECONDS);
                double multiplier = differenceInSec / entriesToFixUp.size();
                for (int j = 0; j < entriesToFixUp.size(); j++) {
                    long timeOffsetSeconds = Math.round(j * multiplier);
                    entriesToFixUp.get(j).setTime(makeAbsolute(timeOffsetSeconds));
                }
            }
        } catch (Exception ex) {
            LOG.warn("Error cleaning activity details", (Throwable) ex);
        }
    }

    private int consumeGPSAndUpdateBaseLocation(byte[] bytes, int offset, long timeOffset) {
        int i = 0 + 1;
        int i2 = i + 1;
        int longitudeDelta = BLETypeConversions.toInt16(bytes[offset + 0], bytes[offset + i]);
        int i3 = i2 + 1;
        int i4 = i3 + 1;
        int latitudeDelta = BLETypeConversions.toInt16(bytes[offset + i2], bytes[offset + i3]);
        int i5 = i4 + 1;
        int i6 = i5 + 1;
        int altitudeDelta = BLETypeConversions.toInt16(bytes[offset + i4], bytes[offset + i5]);
        this.baseLongitude += longitudeDelta;
        this.baseLatitude += latitudeDelta;
        if (this.baseAltitude != -20000) {
            this.baseAltitude += altitudeDelta;
        }
        GPSCoordinate coordinate = new GPSCoordinate(convertHuamiValueToDecimalDegrees(this.baseLongitude), convertHuamiValueToDecimalDegrees(this.baseLatitude), this.baseAltitude);
        ActivityPoint ap = getActivityPointFor(timeOffset, coordinate);
        ap.setLocation(coordinate);
        add(ap);
        return i6;
    }

    private int consumeHeartRate(byte[] bytes, int offset, long timeOffsetSeconds) {
        int v1 = BLETypeConversions.toUint16(bytes[offset]);
        int v2 = BLETypeConversions.toUint16(bytes[offset + 1]);
        int v3 = BLETypeConversions.toUint16(bytes[offset + 2]);
        int v4 = BLETypeConversions.toUint16(bytes[offset + 3]);
        int v5 = BLETypeConversions.toUint16(bytes[offset + 4]);
        int v6 = BLETypeConversions.toUint16(bytes[offset + 5]);
        if (v2 == 0 && v3 == 0 && v4 == 0 && v5 == 0 && v6 == 0) {
            LOG.info("detected heart rate in 'new' version format");
            ActivityPoint ap = getActivityPointFor(timeOffsetSeconds);
            ap.setHeartRate(v1);
            add(ap);
            return 6;
        }
        ActivityPoint ap2 = getActivityPointFor(v1);
        ap2.setHeartRate(v2);
        add(ap2);
        ActivityPoint ap3 = getActivityPointFor(v3);
        ap3.setHeartRate(v4);
        add(ap3);
        ActivityPoint ap4 = getActivityPointFor(v5);
        ap4.setHeartRate(v6);
        add(ap4);
        return 6;
    }

    private ActivityPoint getActivityPointFor(long timeOffsetSeconds) {
        Date time = makeAbsolute(timeOffsetSeconds);
        if (this.lastActivityPoint != null && this.lastActivityPoint.getTime().equals(time)) {
            return this.lastActivityPoint;
        }
        return new ActivityPoint(time);
    }

    private ActivityPoint getActivityPointFor(long timeOffsetSeconds, GPSCoordinate gpsCoordinate) {
        Date time = makeAbsolute(timeOffsetSeconds);
        if (this.lastActivityPoint != null && this.lastActivityPoint.getTime().equals(time)) {
            if (this.lastActivityPoint.getLocation() != null && !this.lastActivityPoint.getLocation().equals(gpsCoordinate)) {
                return new ActivityPoint(time);
            }
            return this.lastActivityPoint;
        }
        return new ActivityPoint(time);
    }

    private Date makeAbsolute(long timeOffsetSeconds) {
        return new Date(this.baseDate.getTime() + (1000 * timeOffsetSeconds));
    }

    private void add(ActivityPoint ap) {
        if (ap != this.lastActivityPoint) {
            this.lastActivityPoint = ap;
            this.activityTrack.addTrackPoint(ap);
        } else {
            LOG.info("skipping point!");
        }
    }

    private int consumePause(byte[] bytes, int offset) {
        LOG.debug("got pause packet: " + C2505GB.hexdump(bytes, offset, 6));
        return 6;
    }

    private int consumeResume(byte[] bytes, int offset) {
        LOG.debug("got resume package: " + C2505GB.hexdump(bytes, offset, 6));
        return 6;
    }

    private int consumeSpeed4(byte[] bytes, int offset) {
        LOG.debug("got packet type 4 (speed): " + C2505GB.hexdump(bytes, offset, 6));
        return 6;
    }

    private int consumeSpeed5(byte[] bytes, int offset) {
        LOG.debug("got packet type 5 (speed): " + C2505GB.hexdump(bytes, offset, 6));
        return 6;
    }

    private int consumeSpeed6(byte[] bytes, int offset) {
        LOG.debug("got packet type 6 (speed): " + C2505GB.hexdump(bytes, offset, 6));
        return 6;
    }

    private int consumeSwimming(byte[] bytes, int offset) {
        LOG.debug("got packet type 8 (swimming?): " + C2505GB.hexdump(bytes, offset, 6));
        return 6;
    }
}
