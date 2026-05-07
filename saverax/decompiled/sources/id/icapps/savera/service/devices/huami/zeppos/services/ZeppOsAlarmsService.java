package id.icapps.savera.service.devices.huami.zeppos.services;

import android.content.Intent;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import id.icapps.savera.database.DBHelper;
import id.icapps.savera.devices.DeviceCoordinator;
import id.icapps.savera.model.Alarm;
import id.icapps.savera.model.DeviceService;
import id.icapps.savera.service.btle.TransactionBuilder;
import id.icapps.savera.service.devices.huami.zeppos.AbstractZeppOsService;
import id.icapps.savera.service.devices.huami.zeppos.ZeppOsSupport;
import id.icapps.savera.util.AlarmUtils;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes9.dex */
public class ZeppOsAlarmsService extends AbstractZeppOsService {
    public static final byte CMD_CAPABILITIES_REQUEST = 1;
    public static final byte CMD_CAPABILITIES_RESPONSE = 2;
    public static final byte CMD_CREATE = 3;
    public static final byte CMD_CREATE_ACK = 4;
    public static final byte CMD_DELETE = 5;
    public static final byte CMD_DELETE_ACK = 6;
    public static final byte CMD_NOTIFY_CHANGE = 15;
    public static final byte CMD_REQUEST = 9;
    public static final byte CMD_RESPONSE = 10;
    public static final byte CMD_UPDATE = 7;
    public static final byte CMD_UPDATE_ACK = 8;
    public static final short ENDPOINT = 15;
    public static final int FLAG_ENABLED = 4;
    public static final int FLAG_SMART = 1;
    public static final int FLAG_UNKNOWN_2 = 2;
    public static final int IDX_FLAGS = 0;
    public static final int IDX_HOUR = 2;
    public static final int IDX_MINUTE = 3;
    public static final int IDX_POSITION = 1;
    public static final int IDX_REPETITION = 4;
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) ZeppOsAlarmsService.class);

    public ZeppOsAlarmsService(ZeppOsSupport support) {
        super(support, false);
    }

    @Override // id.icapps.savera.service.devices.huami.zeppos.AbstractZeppOsService
    public short getEndpoint() {
        return (short) 15;
    }

    @Override // id.icapps.savera.service.devices.huami.zeppos.AbstractZeppOsService
    public void handlePayload(byte[] payload) {
        switch (payload[0]) {
            case 4:
                LOG.info("Alarm create ACK, status = {}", Byte.valueOf(payload[1]));
                return;
            case 6:
                LOG.info("Alarm delete ACK, status = {}", Byte.valueOf(payload[1]));
                return;
            case 8:
                LOG.info("Alarm update ACK, status = {}", Byte.valueOf(payload[1]));
                return;
            case 10:
                LOG.info("Got alarms from band");
                decodeAndUpdateAlarms(payload);
                return;
            case 15:
                LOG.info("Alarms changed on band");
                requestAlarms();
                return;
            default:
                LOG.warn("Unexpected alarms payload byte {}", String.format("0x%02x", Byte.valueOf(payload[0])));
                return;
        }
    }

    private void requestAlarms() {
        try {
            TransactionBuilder builder = new TransactionBuilder("request alarms");
            requestAlarms(builder);
            builder.queue(getSupport().getQueue());
        } catch (Exception e) {
            LOG.error("Failed to request alarms", (Throwable) e);
        }
    }

    public void requestAlarms(TransactionBuilder builder) {
        LOG.info("Requesting alarms");
        write(builder, new byte[]{9});
    }

    public void sendAlarm(Alarm alarm, TransactionBuilder builder) {
        byte[] alarmMessage;
        DeviceCoordinator coordinator = getSupport().getDevice().getDeviceCoordinator();
        Calendar calendar = AlarmUtils.toCalendar(alarm);
        if (!alarm.getUnused()) {
            int alarmFlags = 0;
            if (alarm.getEnabled()) {
                alarmFlags = 4;
            }
            if (coordinator.supportsSmartWakeup(getSupport().getDevice(), alarm.getPosition()) && alarm.getSmartWakeup()) {
                alarmFlags |= 1;
            }
            alarmMessage = new byte[]{3, 1, (byte) alarmFlags, (byte) alarm.getPosition(), (byte) calendar.get(11), (byte) calendar.get(12), (byte) alarm.getRepetition(), 0, 0, 0, 0, 0};
        } else {
            alarmMessage = new byte[]{5, 1, (byte) alarm.getPosition()};
        }
        write(builder, alarmMessage);
    }

    private void decodeAndUpdateAlarms(byte[] payload) {
        int numAlarms = payload[1];
        if (payload.length != (numAlarms * 10) + 2) {
            LOG.warn("Unexpected payload length of {} for {} alarms", Integer.valueOf(payload.length), Integer.valueOf(numAlarms));
            return;
        }
        Map<Integer, Alarm> payloadAlarms = new HashMap<>();
        for (int i = 0; i < numAlarms; i++) {
            Alarm alarm = parseAlarm(payload, (i * 10) + 2);
            payloadAlarms.put(Integer.valueOf(alarm.getPosition()), alarm);
        }
        List<id.icapps.savera.entities.Alarm> dbAlarms = DBHelper.getAlarms(getSupport().getDevice());
        int numUpdatedAlarms = 0;
        for (id.icapps.savera.entities.Alarm alarm2 : dbAlarms) {
            int pos = alarm2.getPosition();
            Alarm updatedAlarm = payloadAlarms.get(Integer.valueOf(pos));
            boolean alarmNeedsUpdate = (updatedAlarm != null && alarm2.getUnused() == updatedAlarm.getUnused() && alarm2.getEnabled() == updatedAlarm.getEnabled() && alarm2.getSmartWakeup() == updatedAlarm.getSmartWakeup() && alarm2.getHour() == updatedAlarm.getHour() && alarm2.getMinute() == updatedAlarm.getMinute() && alarm2.getRepetition() == updatedAlarm.getRepetition()) ? false : true;
            if (alarmNeedsUpdate) {
                numUpdatedAlarms++;
                LOG.info("Updating alarm index={}, unused={}", Integer.valueOf(pos), Boolean.valueOf(updatedAlarm == null));
                alarm2.setUnused(updatedAlarm == null);
                if (updatedAlarm != null) {
                    alarm2.setEnabled(updatedAlarm.getEnabled());
                    alarm2.setSmartWakeup(updatedAlarm.getSmartWakeup());
                    alarm2.setHour(updatedAlarm.getHour());
                    alarm2.setMinute(updatedAlarm.getMinute());
                    alarm2.setRepetition(updatedAlarm.getRepetition());
                }
                DBHelper.store(alarm2);
            }
        }
        if (numUpdatedAlarms > 0) {
            Intent intent = new Intent(DeviceService.ACTION_SAVE_ALARMS);
            LocalBroadcastManager.getInstance(getContext()).sendBroadcast(intent);
        }
    }

    private Alarm parseAlarm(byte[] payload, int offset) {
        id.icapps.savera.entities.Alarm alarm = new id.icapps.savera.entities.Alarm();
        alarm.setUnused(false);
        alarm.setPosition(payload[offset + 1]);
        alarm.setEnabled((payload[offset + 0] & 4) > 0);
        alarm.setSmartWakeup((payload[offset + 0] & 1) > 0);
        alarm.setHour(payload[offset + 2]);
        alarm.setMinute(payload[offset + 3]);
        alarm.setRepetition(payload[offset + 4]);
        return alarm;
    }
}
