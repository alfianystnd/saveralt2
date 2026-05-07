package id.icapps.savera.service.devices.huami.zeppos.services;

import id.icapps.savera.deviceevents.GBDeviceEventUpdatePreferences;
import id.icapps.savera.model.CalendarEventSpec;
import id.icapps.savera.service.btle.BLETypeConversions;
import id.icapps.savera.service.btle.TransactionBuilder;
import id.icapps.savera.service.devices.huami.zeppos.AbstractZeppOsService;
import id.icapps.savera.service.devices.huami.zeppos.ZeppOsSupport;
import id.icapps.savera.util.StringUtils;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes9.dex */
public class ZeppOsCalendarService extends AbstractZeppOsService {
    public static final byte CMD_CAPABILITIES_REQUEST = 1;
    public static final byte CMD_CAPABILITIES_RESPONSE = 2;
    public static final byte CMD_CREATE_EVENT = 7;
    public static final byte CMD_CREATE_EVENT_ACK = 8;
    public static final byte CMD_DELETE_EVENT = 9;
    public static final byte CMD_DELETE_EVENT_ACK = 10;
    public static final byte CMD_EVENTS_REQUEST = 5;
    public static final byte CMD_EVENTS_RESPONSE = 6;
    public static final short ENDPOINT = 7;
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) ZeppOsCalendarService.class);
    public static final String PREF_VERSION = "zepp_os_calendar_version";
    private int version;

    public ZeppOsCalendarService(ZeppOsSupport support) {
        super(support, false);
        this.version = -1;
    }

    @Override // id.icapps.savera.service.devices.huami.zeppos.AbstractZeppOsService
    public short getEndpoint() {
        return (short) 7;
    }

    @Override // id.icapps.savera.service.devices.huami.zeppos.AbstractZeppOsService
    public void initialize(TransactionBuilder builder) {
        requestCapabilities(builder);
    }

    public void requestCapabilities(TransactionBuilder builder) {
        write(builder, (byte) 1);
    }

    @Override // id.icapps.savera.service.devices.huami.zeppos.AbstractZeppOsService
    public void handlePayload(byte[] payload) {
        switch (payload[0]) {
            case 2:
                this.version = payload[1];
                getSupport().evaluateGBDeviceEvent(new GBDeviceEventUpdatePreferences(PREF_VERSION, Integer.valueOf(this.version)));
                if (this.version != 1 && this.version != 3) {
                    LOG.warn("Unsupported calendar service version {}", Integer.valueOf(this.version));
                    return;
                } else {
                    LOG.info("Calendar service version={}", Integer.valueOf(this.version));
                    return;
                }
            case 6:
                LOG.info("Got calendar events from band");
                decodeAndUpdateCalendarEvents(payload);
                return;
            case 8:
                LOG.info("Calendar create event ACK, status = {}", Byte.valueOf(payload[1]));
                return;
            case 10:
                LOG.info("Calendar delete event ACK, status = {}", Byte.valueOf(payload[1]));
                return;
            default:
                LOG.warn("Unexpected calendar payload byte {}", String.format("0x%02x", Byte.valueOf(payload[0])));
                return;
        }
    }

    public void requestCalendarEvents() {
        LOG.info("Requesting calendar events from band");
        write("request calendar events", new byte[]{5, 0, 0});
    }

    public void addEvent(CalendarEventSpec calendarEventSpec) {
        if (calendarEventSpec.type != 0) {
            LOG.warn("Unsupported calendar event type {}", Byte.valueOf(calendarEventSpec.type));
            return;
        }
        LOG.info("Sending calendar event {} to band", Long.valueOf(calendarEventSpec.f609id));
        int length = calendarEventSpec.title != null ? 34 + calendarEventSpec.title.getBytes(StandardCharsets.UTF_8).length : 34;
        if (calendarEventSpec.description != null) {
            length += calendarEventSpec.description.getBytes(StandardCharsets.UTF_8).length;
        }
        if (this.version == 3) {
            if (calendarEventSpec.location != null) {
                length += calendarEventSpec.location.getBytes(StandardCharsets.UTF_8).length;
            }
            length++;
        }
        ByteBuffer buf = ByteBuffer.allocate(length);
        buf.order(ByteOrder.LITTLE_ENDIAN);
        buf.put((byte) 7);
        buf.putInt((int) calendarEventSpec.f609id);
        if (calendarEventSpec.title != null) {
            buf.put(calendarEventSpec.title.getBytes(StandardCharsets.UTF_8));
        }
        buf.put((byte) 0);
        if (calendarEventSpec.description != null) {
            buf.put(calendarEventSpec.description.getBytes(StandardCharsets.UTF_8));
        }
        buf.put((byte) 0);
        buf.putInt(calendarEventSpec.timestamp);
        buf.putInt(calendarEventSpec.timestamp + calendarEventSpec.durationInSeconds);
        if (calendarEventSpec.reminders != null && !calendarEventSpec.reminders.isEmpty()) {
            buf.putInt((int) (calendarEventSpec.reminders.get(0).longValue() / 1000));
        } else {
            buf.putInt(0);
        }
        buf.put((byte) 0);
        buf.put((byte) 0);
        buf.put((byte) 0);
        buf.put((byte) 0);
        buf.put((byte) -1);
        buf.put((byte) -1);
        buf.put((byte) -1);
        buf.put((byte) -1);
        buf.put(bool(calendarEventSpec.allDay));
        buf.put((byte) 0);
        buf.put((byte) -126);
        buf.put((byte) 0);
        buf.put((byte) 0);
        buf.put((byte) 0);
        buf.put((byte) 0);
        if (this.version == 3) {
            if (calendarEventSpec.location != null) {
                buf.put(calendarEventSpec.location.getBytes(StandardCharsets.UTF_8));
            }
            buf.put((byte) 0);
        }
        write("add calendar event", buf.array());
    }

    public void deleteEvent(byte type, long id2) {
        if (type != 0) {
            LOG.warn("Unsupported calendar event type {}", Byte.valueOf(type));
            return;
        }
        LOG.info("Deleting calendar event {} from band", Long.valueOf(id2));
        ByteBuffer buf = ByteBuffer.allocate(5);
        buf.order(ByteOrder.LITTLE_ENDIAN);
        buf.put((byte) 9);
        buf.putInt((int) id2);
        write("delete calendar event", buf.array());
    }

    private void decodeAndUpdateCalendarEvents(byte[] payload) {
        int numEvents = payload[1];
        if (payload.length < (numEvents * 34) + 1) {
            LOG.warn("Unexpected payload length of {} for {} calendar events", Integer.valueOf(payload.length), Integer.valueOf(numEvents));
            return;
        }
        int i = 3;
        while (i < payload.length) {
            if (payload.length - i < 34) {
                LOG.error("Not enough bytes remaining to parse a calendar event ({})", Integer.valueOf(payload.length - i));
                return;
            }
            int eventId = BLETypeConversions.toUint32(payload, i);
            int i2 = i + 4;
            String title = StringUtils.untilNullTerminator(payload, i2);
            if (title != null) {
                int i3 = i2 + title.length() + 1;
                String description = StringUtils.untilNullTerminator(payload, i3);
                if (description != null) {
                    int i4 = i3 + description.length() + 1;
                    BLETypeConversions.toUint32(payload, i4);
                    int i5 = i4 + 4;
                    BLETypeConversions.toUint32(payload, i5);
                    int i6 = i5 + 4;
                    BLETypeConversions.toUint32(payload, i6);
                    int i7 = i6 + 4 + 12;
                    if (payload[i7] == 1) {
                    }
                    i = i7 + 1 + 6;
                    LOG.info("Calendar Event {}: {}", Integer.valueOf(eventId), title);
                } else {
                    LOG.error("Failed to decode description");
                    return;
                }
            } else {
                LOG.error("Failed to decode title");
                return;
            }
        }
        if (i != payload.length) {
            LOG.error("Unexpected calendar events payload trailer, {} bytes were not consumed", Integer.valueOf(payload.length - i));
        }
    }
}
