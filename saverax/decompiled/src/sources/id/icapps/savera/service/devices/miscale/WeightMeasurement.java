package id.icapps.savera.service.devices.miscale;

import id.icapps.savera.service.btle.BLETypeConversions;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.Calendar;
import java.util.Date;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes5.dex */
public class WeightMeasurement {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) WeightMeasurement.class);
    private Date timestamp;
    private float weightKg;

    public Date getTimestamp() {
        return this.timestamp;
    }

    public float getWeightKg() {
        return this.weightKg;
    }

    private WeightMeasurement(Date timestamp, float weightKg) {
        LOG.debug("Measurement: timestamp={}, weightKg={}", timestamp, String.format("%.2f", Float.valueOf(weightKg)));
        this.timestamp = timestamp;
        this.weightKg = weightKg;
    }

    public static WeightMeasurement decode(ByteBuffer buf) {
        if (buf.remaining() < 10) {
            return null;
        }
        buf.order(ByteOrder.LITTLE_ENDIAN);
        byte flags = buf.get();
        boolean stabilized = testBit(flags, 5) && !testBit(flags, 7);
        if (!stabilized) {
            return null;
        }
        float weightKg = weightToKg(buf.getShort(), flags);
        byte[] timestamp = new byte[7];
        buf.get(timestamp);
        Calendar calendar = BLETypeConversions.rawBytesToCalendar(timestamp);
        return new WeightMeasurement(calendar.getTime(), weightKg);
    }

    public static float weightToKg(float weight, byte flags) {
        boolean isLbs = testBit(flags, 0);
        boolean isJin = testBit(flags, 4);
        if (isLbs) {
            return (weight / 100.0f) * 0.45359236f;
        }
        if (isJin) {
            return (weight / 100.0f) * 0.5f;
        }
        return weight / 200.0f;
    }

    private static boolean testBit(byte value, int offset) {
        return ((value >> offset) & 1) == 1;
    }
}
