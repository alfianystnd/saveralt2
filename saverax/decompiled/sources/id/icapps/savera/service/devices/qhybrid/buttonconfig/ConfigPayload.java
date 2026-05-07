package id.icapps.savera.service.devices.qhybrid.buttonconfig;

import androidx.core.app.NotificationCompat;
import id.icapps.savera.devices.colmi.ColmiR0xConstants;
import id.icapps.savera.devices.hplus.HPlusConstants;
import id.icapps.savera.devices.liveview.LiveviewConstants;
import id.icapps.savera.devices.makibeshr3.MakibesHR3Constants;
import id.icapps.savera.devices.pebble.PebbleColor;
import id.icapps.savera.devices.zetime.ZeTimeConstants;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.Arrays;

/* loaded from: classes12.dex */
public enum ConfigPayload {
    FORWARD_TO_PHONE("forward to phone", new byte[]{1, 1, 12, 0}, new byte[]{1, 0, 1, 1, 12, HPlusConstants.DATA_VERSION1, 0, 0, 0, 1, 0, 6, 0, 1, 1, 1, 3, 0, 2, 1, 15, 0, -117, 0, 0, MakibesHR3Constants.CMD_SET_DATE_TIME, 0, 1, 8, 1, 20, 0, 1, 0, -2, 8, 0, MakibesHR3Constants.CMD_SET_DATE_TIME, 0, 2, 1, 0, -65, -43, ZeTimeConstants.CMD_GET_STEP_COUNT, -47}),
    FORWARD_TO_PHONE_MULTI("forward to phone (multifunction)", new byte[]{1, 6, 18, 0}, new byte[]{1, 0, 1, 6, 18, 99, 0, 0, 0, 1, 0, 6, 0, 1, 1, 1, 3, 0, 5, 1, 29, 0, MakibesHR3Constants.CMD_85, 1, -10, 0, 0, MakibesHR3Constants.CMD_85, 1, LiveviewConstants.MSG_GETSCREENMODE, 2, 0, MakibesHR3Constants.CMD_85, 1, 67, 3, 0, MakibesHR3Constants.CMD_85, 1, 68, 4, 0, 8, 1, 30, 0, 1, 0, 2, 13, 0, -116, 1, -51, 0, 1, MakibesHR3Constants.CMD_SET_DATE_TIME, 0, 1, 1, 0, 3, 13, 0, -116, 1, HPlusConstants.CMD_FACTORY_RESET, 0, 1, MakibesHR3Constants.CMD_SET_DATE_TIME, 0, 1, 1, 0, 4, 13, 0, -116, 1, -75, 0, 1, MakibesHR3Constants.CMD_SET_DATE_TIME, 0, 1, 1, 0, -2, 8, 0, MakibesHR3Constants.CMD_SET_DATE_TIME, 0, 2, 1, 0, HPlusConstants.INCOMING_CALL_STATE_DISABLED_THRESHOLD, ZeTimeConstants.CMD_GET_SLEEP_DATA, HPlusConstants.CMD_SET_BLOOD, ZeTimeConstants.CMD_REMINDERS}),
    STOPWATCH(NotificationCompat.CATEGORY_STOPWATCH, new byte[]{2, 1, 32, 1}, new byte[]{1, 0, 2, 1, 32, 32, 0, 0, 0, 1, 1, 7, 0, 3, 0, 0, 7, 1, 0, 1, 1, 8, 0, MakibesHR3Constants.RPRT_SOFTWARE, 0, 1, 1, 0, 15, PebbleColor.Black, HPlusConstants.CMD_SET_WEATHER_STATE, 42}),
    DATE("show date", new byte[]{1, 1, 20, 0}, new byte[]{1, 0, 1, 1, 20, HPlusConstants.CMD_SET_GENDER, 0, 0, 0, 1, 0, 6, 0, 2, 0, 0, 7, 0, 1, 1, 22, 0, -119, 5, 1, 7, -80, 0, 0, -80, 0, 0, -80, 0, 0, 8, 1, 80, 0, 1, 0, -48, -119, PebbleColor.MediumAquamarine, 110}),
    LAST_NOTIFICATION("show last notification", new byte[]{1, 1, 24, 0}, new byte[]{1, 0, 1, 1, 24, ColmiR0xConstants.CMD_PACKET_SIZE, 0, 0, 0, 1, 0, 8, 0, 4, 0, 0, 7, 2, 1, 0, 1, 1, 22, 0, -119, 5, 1, 7, -80, 2, 0, -80, 2, 0, -80, 2, 0, 8, 1, 80, 0, 1, 0, 107, -99, ZeTimeConstants.CMD_DELETE_SLEEP_DATA, 58}),
    SECOND_TIMEZONE("show second timezone", new byte[]{1, 1, 22, 0}, new byte[]{1, 0, 1, 1, 22, ColmiR0xConstants.CMD_PACKET_SIZE, 0, 0, 0, 1, 0, 8, 0, 4, 0, 0, 7, 2, 2, 0, 1, 1, 22, 0, -119, 5, 1, 7, -80, 1, 0, -80, 1, 0, -80, 1, 0, 8, 1, 80, 0, 1, 0, 61, 7, 40, 1});

    private byte[] data;
    private String description;
    private byte[] header;

    public static ConfigPayload fromId(short id2) throws RuntimeException {
        for (ConfigPayload payload : values()) {
            ByteBuffer buffer = ByteBuffer.wrap(payload.header);
            buffer.order(ByteOrder.LITTLE_ENDIAN);
            if (id2 == buffer.getShort(1)) {
                return payload;
            }
        }
        throw new RuntimeException("app " + ((int) id2) + " not found");
    }

    public byte[] getHeader() {
        return this.header;
    }

    public byte[] getData() {
        return this.data;
    }

    public String getDescription() {
        return this.description;
    }

    public boolean equals(ConfigPayload p1, ConfigPayload p2) {
        return Arrays.equals(p1.getData(), p2.getData());
    }

    ConfigPayload(String description, byte[] header, byte[] data) {
        this.description = description;
        this.header = header;
        this.data = data;
    }
}
