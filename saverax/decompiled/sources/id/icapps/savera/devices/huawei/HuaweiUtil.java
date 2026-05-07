package id.icapps.savera.devices.huawei;

import java.nio.ByteBuffer;
import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes15.dex */
public class HuaweiUtil {
    static final /* synthetic */ boolean $assertionsDisabled = false;
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) HuaweiUtil.class);

    public static byte[] timeToByte(String time) {
        Calendar calendar = Calendar.getInstance();
        DateFormat df = new SimpleDateFormat("HH:mm", Locale.ENGLISH);
        try {
            Date t = df.parse(time);
            if (t == null) {
                throw new AssertionError();
            }
            calendar.setTime(t);
            return new byte[]{(byte) calendar.get(11), (byte) calendar.get(12)};
        } catch (ParseException e) {
            LOG.error("Time conversion error: " + e);
            return null;
        }
    }

    public static byte[] getTimeAndZoneId(Calendar now) {
        int zoneRawOffset = (now.get(15) + now.get(16)) / 1000;
        byte[] id2 = now.getTimeZone().getID().getBytes();
        return ByteBuffer.allocate(id2.length + 6).putInt((int) (now.getTimeInMillis() / 1000)).put((byte) (zoneRawOffset < 0 ? ((-zoneRawOffset) / 3600) + 128 : zoneRawOffset / 3600)).put((byte) ((zoneRawOffset / 60) % 60)).put(id2).array();
    }
}
