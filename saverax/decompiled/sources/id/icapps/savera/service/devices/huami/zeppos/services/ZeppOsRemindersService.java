package id.icapps.savera.service.devices.huami.zeppos.services;

import id.icapps.savera.database.DBHelper;
import id.icapps.savera.deviceevents.GBDeviceEventUpdatePreferences;
import id.icapps.savera.devices.DeviceCoordinator;
import id.icapps.savera.model.Reminder;
import id.icapps.savera.service.btle.BLETypeConversions;
import id.icapps.savera.service.btle.TransactionBuilder;
import id.icapps.savera.service.devices.huami.zeppos.AbstractZeppOsService;
import id.icapps.savera.service.devices.huami.zeppos.ZeppOsSupport;
import id.icapps.savera.util.Prefs;
import id.icapps.savera.util.StringUtils;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import p010j$.util.Objects;

/* loaded from: classes9.dex */
public class ZeppOsRemindersService extends AbstractZeppOsService {
    private static final byte CMD_CAPABILITIES_REQUEST = 1;
    private static final byte CMD_CAPABILITIES_RESPONSE = 2;
    private static final byte CMD_CREATE = 5;
    private static final byte CMD_CREATE_ACK = 6;
    private static final byte CMD_DELETE = 9;
    private static final byte CMD_DELETE_ACK = 10;
    private static final byte CMD_REQUEST = 3;
    private static final byte CMD_RESPONSE = 4;
    private static final byte CMD_UPDATE = 7;
    private static final byte CMD_UPDATE_ACK = 8;
    private static final short ENDPOINT = 56;
    private static final int FLAG_ENABLED = 1;
    private static final int FLAG_REPEAT_MONTH = 4096;
    private static final int FLAG_REPEAT_YEAR = 8192;
    private static final int FLAG_TEXT = 8;
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) ZeppOsRemindersService.class);
    private static final String PREF_CAPABILITY = "huami_2021_capability_reminders";
    private final Map<ZeppOsReminder, Integer> deviceReminders;

    public ZeppOsRemindersService(ZeppOsSupport support) {
        super(support, false);
        this.deviceReminders = new HashMap();
    }

    @Override // id.icapps.savera.service.devices.huami.zeppos.AbstractZeppOsService
    public short getEndpoint() {
        return ENDPOINT;
    }

    @Override // id.icapps.savera.service.devices.huami.zeppos.AbstractZeppOsService
    public void handlePayload(byte[] payload) {
        switch (payload[0]) {
            case 2:
                LOG.info("Reminder capability, version = {}", Byte.valueOf(payload[1]));
                if (payload[1] != 1) {
                    LOG.warn("Reminder unsupported version {}", Byte.valueOf(payload[1]));
                    return;
                }
                int numReminders = payload[2] & 255;
                GBDeviceEventUpdatePreferences eventUpdatePreferences = new GBDeviceEventUpdatePreferences(PREF_CAPABILITY, Integer.valueOf(numReminders));
                evaluateGBDeviceEvent(eventUpdatePreferences);
                return;
            case 3:
            case 5:
            case 7:
            case 9:
            default:
                LOG.warn("Unexpected reminders payload byte {}", String.format("0x%02x", Byte.valueOf(payload[0])));
                return;
            case 4:
                LOG.info("Got reminders from band");
                decodeAndUpdateReminders(payload);
                TransactionBuilder builder = getSupport().createTransactionBuilder("send reminders");
                sendReminders(builder);
                builder.queue(getSupport().getQueue());
                return;
            case 6:
                LOG.info("Reminder create ACK, status = {}", Byte.valueOf(payload[1]));
                return;
            case 8:
                LOG.info("Reminder update ACK, status = {}", Byte.valueOf(payload[1]));
                return;
            case 10:
                LOG.info("Reminder delete ACK, status = {}", Byte.valueOf(payload[1]));
                return;
        }
    }

    @Override // id.icapps.savera.service.devices.huami.zeppos.AbstractZeppOsService
    public void initialize(TransactionBuilder builder) {
        requestCapabilities(builder);
        requestReminders(builder);
    }

    private void requestCapabilities(TransactionBuilder builder) {
        write(builder, (byte) 1);
    }

    private void requestReminders(TransactionBuilder builder) {
        write(builder, (byte) 3);
    }

    public void sendReminders(TransactionBuilder builder) {
        List<? extends Reminder> reminders = DBHelper.getReminders(getSupport().getDevice());
        sendReminders(builder, reminders);
    }

    public void sendReminders(TransactionBuilder builder, List<? extends Reminder> reminders) {
        LOG.info("On Set Reminders: {}", Integer.valueOf(reminders.size()));
        int reminderSlotCount = getCoordinator().getReminderSlotCount(getSupport().getDevice());
        if (reminderSlotCount <= 0) {
            LOG.warn("Reminders not yet initialized");
            return;
        }
        Date currentDate = new Date();
        Set<ZeppOsReminder> allReminders = new HashSet<>();
        LinkedList<ZeppOsReminder> toDelete = new LinkedList<>();
        LinkedList<ZeppOsReminder> toSend = new LinkedList<>();
        Iterator<? extends Reminder> it = reminders.iterator();
        while (true) {
            if (!it.hasNext()) {
                break;
            }
            Reminder reminder = it.next();
            if (!currentDate.after(reminder.getDate())) {
                ZeppOsReminder newReminder = new ZeppOsReminder(reminder);
                allReminders.add(newReminder);
                if (!this.deviceReminders.containsKey(newReminder)) {
                    toSend.push(newReminder);
                }
            }
        }
        for (ZeppOsReminder reminder2 : this.deviceReminders.keySet()) {
            if (!allReminders.contains(reminder2)) {
                toDelete.add(reminder2);
            }
        }
        Iterator<ZeppOsReminder> it2 = toSend.iterator();
        while (it2.hasNext()) {
            ZeppOsReminder reminder3 = it2.next();
            if (!toDelete.isEmpty()) {
                ZeppOsReminder reminderToReplace = toDelete.pop();
                Integer position = this.deviceReminders.get(reminderToReplace);
                if (position == null) {
                    LOG.error("Failed to find position for {} - this should never happen", reminderToReplace);
                    requestReminders(builder);
                    return;
                } else {
                    LOG.debug("Updating reminder at position {}", position);
                    sendReminderToDevice(builder, position.intValue(), true, reminder3);
                    this.deviceReminders.remove(reminderToReplace);
                    this.deviceReminders.put(reminder3, position);
                }
            } else {
                int position2 = 0;
                while (true) {
                    if (position2 >= reminderSlotCount) {
                        break;
                    }
                    if (this.deviceReminders.containsValue(Integer.valueOf(position2))) {
                        position2++;
                    } else {
                        LOG.debug("Creating reminder at position {}", Integer.valueOf(position2));
                        sendReminderToDevice(builder, position2, false, reminder3);
                        this.deviceReminders.put(reminder3, Integer.valueOf(position2));
                        break;
                    }
                }
            }
        }
        Iterator<ZeppOsReminder> it3 = toDelete.iterator();
        while (it3.hasNext()) {
            Integer position3 = this.deviceReminders.remove(it3.next());
            if (position3 != null) {
                LOG.debug("Deleting reminder at position {}", position3);
                sendReminderToDevice(builder, position3.intValue(), true, null);
            }
        }
    }

    private void sendReminderToDevice(TransactionBuilder builder, int position, boolean update, ZeppOsReminder reminder) {
        DeviceCoordinator coordinator = getCoordinator();
        int reminderSlotCount = coordinator.getReminderSlotCount(getSupport().getDevice());
        if (position + 1 > reminderSlotCount) {
            LOG.error("Reminder for position {} is over the limit of {} reminders", Integer.valueOf(position), Integer.valueOf(reminderSlotCount));
            return;
        }
        if (reminder == null) {
            write(builder, new byte[]{9, (byte) (position & 255)});
            return;
        }
        ByteBuffer buf = ByteBuffer.allocate(reminder.getText().getBytes(StandardCharsets.UTF_8).length + 11 + 1);
        buf.order(ByteOrder.LITTLE_ENDIAN);
        buf.put(update ? (byte) 7 : (byte) 5);
        buf.put((byte) (position & 255));
        buf.putInt(reminder.getFlags());
        buf.putInt(reminder.getTimestamp());
        buf.put((byte) 0);
        buf.put(reminder.getText().getBytes(StandardCharsets.UTF_8));
        buf.put((byte) 0);
        write(builder, buf.array());
    }

    private void decodeAndUpdateReminders(byte[] payload) {
        int numReminders = payload[1] & 255;
        if (payload.length < (numReminders * 11) + 3) {
            LOG.warn("Unexpected payload length of {} for {} reminders", Integer.valueOf(payload.length), Integer.valueOf(numReminders));
            return;
        }
        LOG.debug("Got {} reminders from band", Integer.valueOf(numReminders));
        this.deviceReminders.clear();
        int i = 3;
        while (i < payload.length) {
            if (payload.length - i < 11) {
                LOG.error("Not enough bytes remaining to parse a reminder ({})", Integer.valueOf(payload.length - i));
                return;
            }
            int i2 = i + 1;
            int reminderPosition = payload[i] & 255;
            int reminderFlags = BLETypeConversions.toUint32(payload, i2);
            int i3 = i2 + 4;
            int reminderTimestamp = BLETypeConversions.toUint32(payload, i3);
            int i4 = i3 + 4 + 1;
            Date reminderDate = new Date(reminderTimestamp * 1000);
            String reminderText = StringUtils.untilNullTerminator(payload, i4);
            if (reminderText == null) {
                LOG.error("Failed to parse reminder text at pos {}", Integer.valueOf(i4));
                return;
            }
            ZeppOsReminder zeppOsReminder = new ZeppOsReminder(reminderFlags, reminderTimestamp, reminderText);
            this.deviceReminders.put(zeppOsReminder, Integer.valueOf(reminderPosition));
            int i5 = reminderText.length() + 1 + i4;
            LOG.info("Reminder[{}]: {}, {}, {}", Integer.valueOf(reminderPosition), String.format("0x%04x", Integer.valueOf(reminderFlags)), reminderDate, reminderText);
            i = i5;
        }
        int i6 = payload.length;
        if (i != i6) {
            LOG.error("Unexpected reminders payload trailer, {} bytes were not consumed", Integer.valueOf(payload.length - i));
        }
    }

    public static int getSlotCount(Prefs devicePrefs) {
        return devicePrefs.getInt(PREF_CAPABILITY, 0);
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: classes9.dex */
    public class ZeppOsReminder {
        final int flags;
        final String text;
        final int timestamp;

        private ZeppOsReminder(int flags, int timestamp, String text) {
            this.flags = flags;
            this.timestamp = timestamp;
            this.text = text;
        }

        private ZeppOsReminder(Reminder reminder) {
            this.flags = getReminderFlags(reminder);
            this.timestamp = (int) (reminder.getDate().getTime() / 1000);
            if (reminder.getMessage().length() > ZeppOsRemindersService.this.getCoordinator().getMaximumReminderMessageLength()) {
                ZeppOsRemindersService.LOG.warn("The reminder message length {} is longer than {}, will be truncated", Integer.valueOf(reminder.getMessage().length()), Integer.valueOf(ZeppOsRemindersService.this.getCoordinator().getMaximumReminderMessageLength()));
                this.text = StringUtils.truncate(reminder.getMessage(), ZeppOsRemindersService.this.getCoordinator().getMaximumReminderMessageLength());
            } else {
                this.text = reminder.getMessage();
            }
        }

        public int getFlags() {
            return this.flags;
        }

        public int getTimestamp() {
            return this.timestamp;
        }

        public String getText() {
            return this.text;
        }

        private int getReminderFlags(Reminder reminder) {
            Calendar cal = BLETypeConversions.createCalendar();
            cal.setTime(reminder.getDate());
            switch (reminder.getRepetition()) {
                case 0:
                    return 9;
                case 1:
                    int reminderFlags = 9 | 4064;
                    return reminderFlags;
                case 2:
                    int dayOfWeek = BLETypeConversions.dayOfWeekToRawBytes(cal) - 1;
                    int reminderFlags2 = 9 | (32 << dayOfWeek);
                    return reminderFlags2;
                case 3:
                    int reminderFlags3 = 9 | 4096;
                    return reminderFlags3;
                case 4:
                    int reminderFlags4 = 9 | 8192;
                    return reminderFlags4;
                default:
                    ZeppOsRemindersService.LOG.warn("Unknown repetition for reminder {}, defaulting to once", reminder.getReminderId());
                    return 9;
            }
        }

        public boolean equals(Object o) {
            if (this == o) {
                return true;
            }
            if (!(o instanceof ZeppOsReminder)) {
                return false;
            }
            ZeppOsReminder that = (ZeppOsReminder) o;
            return this.flags == that.flags && this.timestamp == that.timestamp && Objects.equals(this.text, that.text);
        }

        public int hashCode() {
            return Objects.hash(Integer.valueOf(this.flags), Integer.valueOf(this.timestamp), this.text);
        }
    }
}
