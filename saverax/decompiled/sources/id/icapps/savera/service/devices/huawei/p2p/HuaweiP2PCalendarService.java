package id.icapps.savera.service.devices.huawei.p2p;

import android.os.Handler;
import android.os.Looper;
import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import cyanogenmod.providers.ThemesContract;
import id.icapps.savera.C1661R;
import id.icapps.savera.GBApplication;
import id.icapps.savera.activities.devicesettings.DeviceSettingsPreferenceConst;
import id.icapps.savera.devices.huawei.HuaweiPacket;
import id.icapps.savera.devices.huawei.HuaweiTLV;
import id.icapps.savera.externalevents.opentracks.Track;
import id.icapps.savera.model.CalendarEventSpec;
import id.icapps.savera.service.devices.huawei.HuaweiP2PManager;
import id.icapps.savera.service.devices.huawei.HuaweiUploadManager;
import id.icapps.savera.service.devices.huawei.requests.SendFileUploadInfo;
import id.icapps.savera.util.calendar.CalendarEvent;
import id.icapps.savera.util.calendar.CalendarManager;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.charset.CharsetDecoder;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicBoolean;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes7.dex */
public class HuaweiP2PCalendarService extends HuaweiBaseP2PService {
    public static final String MODULE = "hw.unitedevice.calendarapp";
    private final Logger LOG;
    private final Handler handler;
    private final AtomicBoolean isRegistered;
    private List<CalendarEvent> lastCalendarEvents;
    private final Runnable syncCallback;

    public HuaweiP2PCalendarService(HuaweiP2PManager manager) {
        super(manager);
        this.LOG = LoggerFactory.getLogger((Class<?>) HuaweiP2PCalendarService.class);
        this.isRegistered = new AtomicBoolean(false);
        this.handler = new Handler(Looper.getMainLooper());
        this.syncCallback = new Runnable() { // from class: id.icapps.savera.service.devices.huawei.p2p.HuaweiP2PCalendarService.1
            @Override // java.lang.Runnable
            public void run() {
                HuaweiP2PCalendarService.this.sendCalendarCmd((byte) 1, (byte) 1, null);
            }
        };
        this.lastCalendarEvents = null;
        this.LOG.info("HuaweiP2PCalendarService");
    }

    public static HuaweiP2PCalendarService getRegisteredInstance(HuaweiP2PManager manager) {
        return (HuaweiP2PCalendarService) manager.getRegisteredService(MODULE);
    }

    @Override // id.icapps.savera.service.devices.huawei.p2p.HuaweiBaseP2PService
    public String getModule() {
        return MODULE;
    }

    @Override // id.icapps.savera.service.devices.huawei.p2p.HuaweiBaseP2PService
    public String getPackage() {
        if (this.manager.getSupportProvider().getHuaweiCoordinator().supportsExternalCalendarService()) {
            return "com.huawei.ohos.calendar";
        }
        return "in.huawei.calendar";
    }

    @Override // id.icapps.savera.service.devices.huawei.p2p.HuaweiBaseP2PService
    public String getFingerprint() {
        if (this.manager.getSupportProvider().getHuaweiCoordinator().supportsExternalCalendarService()) {
            return "com.huawei.ohos.calendar_BCgpfcWNSKWgvxsSILxooQZyAmKYsFQnMTibnfrKQqK9M0ABtXH+GbsOscsnVvVc5qIDiFEyEOYMSF7gJ7Vb5Mc=";
        }
        return "SystemApp";
    }

    @Override // id.icapps.savera.service.devices.huawei.p2p.HuaweiBaseP2PService
    public void registered() {
        this.isRegistered.set(true);
        startSynchronization();
    }

    @Override // id.icapps.savera.service.devices.huawei.p2p.HuaweiBaseP2PService
    public void unregister() {
        this.isRegistered.set(false);
        this.handler.removeCallbacks(this.syncCallback);
    }

    private void startSynchronization() {
        sendCalendarCmd((byte) 2, (byte) 1, null);
        sendCalendarCmd((byte) 1, (byte) 1, null);
    }

    public void restartSynchronization() {
        if (this.isRegistered.get()) {
            scheduleUpdate(2000L);
        }
    }

    public void scheduleUpdate(long delay) {
        this.handler.removeCallbacks(this.syncCallback);
        if (this.isRegistered.get()) {
            this.handler.postDelayed(this.syncCallback, delay);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void sendCalendarCmd(final byte command, final byte commandData, final HuaweiP2PCallback callback) {
        sendPing(new HuaweiP2PCallback() { // from class: id.icapps.savera.service.devices.huawei.p2p.HuaweiP2PCalendarService.2
            @Override // id.icapps.savera.service.devices.huawei.p2p.HuaweiP2PCallback
            public void onResponse(int code, byte[] data) {
                if (((byte) code) != -54) {
                    return;
                }
                HuaweiP2PCalendarService.this.sendCommand(new byte[]{command, 1, 1, commandData}, callback);
            }
        });
    }

    public void onAddCalendarEvent(CalendarEventSpec calendarEventSpec) {
        this.LOG.info("onAddCalendarEvent {}", Long.valueOf(calendarEventSpec.f609id));
        scheduleUpdate(2000L);
    }

    public void onDeleteCalendarEvent(byte type, long id2) {
        this.LOG.info("onDeleteCalendarEvent {} {}", Byte.valueOf(type), Long.valueOf(id2));
        scheduleUpdate(2000L);
    }

    private String truncateToHexBytes(String str, int count) {
        if (str == null) {
            return "";
        }
        byte[] bytes = str.getBytes(StandardCharsets.UTF_8);
        if (bytes.length > count) {
            int len = ((int) Math.ceil(count / 2.0d)) + 1;
            ByteBuffer buffer = ByteBuffer.wrap(bytes, 0, len - 3);
            CharBuffer cb = CharBuffer.allocate(len);
            CharsetDecoder cd = StandardCharsets.UTF_8.newDecoder();
            cd.onMalformedInput(CodingErrorAction.IGNORE);
            cd.decode(buffer, cb, true);
            cd.flush(cb);
            return new String(cb.array(), 0, cb.position()) + "...";
        }
        return str;
    }

    private String getFileCalendarName() {
        long millis = System.currentTimeMillis();
        return String.format(Locale.ROOT, "calendar_data_%d.json", Long.valueOf(millis));
    }

    static <T> T valueOrEmpty(T val, T def) {
        return val != null ? val : def;
    }

    private JsonObject calendarEventToJson(CalendarEvent calendarEvent) {
        JsonObject jsonObject = new JsonObject();
        StringBuilder sb = new StringBuilder();
        Iterator<Long> it = calendarEvent.getRemindersAbsoluteTs().iterator();
        while (it.hasNext()) {
            sb.append(String.valueOf(((calendarEvent.getBegin() - it.next().longValue()) / 60) / 1000)).append(",");
        }
        String rrule = calendarEvent.getRrule();
        if (rrule == null) {
            rrule = "";
        }
        String str = String.valueOf(calendarEvent.getId()) + "_" + calendarEvent.getBegin();
        jsonObject.addProperty("account_name", truncateToHexBytes(calendarEvent.getCalAccountName(), 64));
        jsonObject.addProperty("account_type", truncateToHexBytes(calendarEvent.getCalAccountType(), 64));
        jsonObject.addProperty("all_day", Integer.valueOf(calendarEvent.isAllDay() ? 1 : 0));
        jsonObject.addProperty("calendar_color", Integer.valueOf(calendarEvent.getColor()));
        jsonObject.addProperty("calendar_displayName", truncateToHexBytes(calendarEvent.getCalName(), 64));
        jsonObject.addProperty("calendar_id", (String) valueOrEmpty(calendarEvent.getCalendarId(), "0"));
        jsonObject.addProperty(Track.DESCRIPTION, truncateToHexBytes(calendarEvent.getDescription(), 512));
        jsonObject.addProperty("dtend", Long.valueOf(calendarEvent.getEnd()));
        jsonObject.addProperty("dtstart", Long.valueOf(calendarEvent.getBegin()));
        jsonObject.addProperty("event_id", String.valueOf(calendarEvent.getId()));
        jsonObject.addProperty("event_location", truncateToHexBytes(calendarEvent.getLocation(), 256));
        jsonObject.addProperty("event_uuid", str);
        jsonObject.addProperty("has_alarm", Integer.valueOf(sb.length() == 0 ? 0 : 1));
        jsonObject.addProperty("minutes", sb.toString());
        jsonObject.addProperty("operation", (Number) 1);
        jsonObject.addProperty("rrule", (String) valueOrEmpty(rrule, ""));
        jsonObject.addProperty("state", (Number) (-1));
        jsonObject.addProperty(ThemesContract.ThemesColumns.TITLE, truncateToHexBytes(calendarEvent.getTitle(), 500));
        return jsonObject;
    }

    private JsonObject calendarDeletedEventToJson(CalendarEvent calendarEvent) {
        JsonObject ret = new JsonObject();
        String eventUUID = String.valueOf(calendarEvent.getId()) + "_" + calendarEvent.getBegin();
        ret.addProperty("account_name", "");
        ret.addProperty("account_type", "");
        ret.addProperty("all_day", (Number) 0);
        ret.addProperty("calendar_color", (Number) 0);
        ret.addProperty("calendar_displayName", "");
        ret.addProperty("calendar_id", "");
        ret.addProperty(Track.DESCRIPTION, "");
        ret.addProperty("dtend", (Number) 0);
        ret.addProperty("dtstart", (Number) 0);
        ret.addProperty("event_id", String.valueOf(calendarEvent.getId()));
        ret.addProperty("event_location", "");
        ret.addProperty("event_uuid", eventUUID);
        ret.addProperty("has_alarm", (Number) 0);
        ret.addProperty("minutes", "");
        ret.addProperty("operation", (Number) 2);
        ret.addProperty("rrule", "");
        ret.addProperty("state", (Number) 0);
        ret.addProperty(ThemesContract.ThemesColumns.TITLE, "");
        return ret;
    }

    private JsonArray getFullCalendarData() {
        CalendarManager upcomingEvents = new CalendarManager(this.manager.getSupportProvider().getContext(), this.manager.getSupportProvider().getDevice().getAddress());
        List<CalendarEvent> calendarEvents = upcomingEvents.getCalendarEventList();
        JsonArray events = new JsonArray();
        for (CalendarEvent calendarEvent : calendarEvents) {
            events.add(calendarEventToJson(calendarEvent));
        }
        this.lastCalendarEvents = calendarEvents;
        return events;
    }

    private JsonArray getUpdateCalendarData() {
        CalendarManager upcomingEvents = new CalendarManager(this.manager.getSupportProvider().getContext(), this.manager.getSupportProvider().getDevice().getAddress());
        List<CalendarEvent> calendarEvents = upcomingEvents.getCalendarEventList();
        List<CalendarEvent> newEvents = new ArrayList<>(calendarEvents);
        newEvents.removeAll(this.lastCalendarEvents);
        List<CalendarEvent> removedEvents = new ArrayList<>(this.lastCalendarEvents);
        removedEvents.removeAll(calendarEvents);
        JsonArray events = new JsonArray();
        for (CalendarEvent calendarEvent : newEvents) {
            events.add(calendarEventToJson(calendarEvent));
        }
        for (CalendarEvent calendarEvent2 : removedEvents) {
            events.add(calendarDeletedEventToJson(calendarEvent2));
        }
        this.lastCalendarEvents = calendarEvents;
        return events;
    }

    private byte[] getCalendarFileContent(String majorVersion, short minorVersion, JsonArray scheduleList) {
        JsonObject syncData = new JsonObject();
        syncData.addProperty("major", majorVersion);
        syncData.addProperty("minor", Short.valueOf(minorVersion));
        syncData.add("scheduleList", scheduleList);
        String data = new Gson().toJson((JsonElement) syncData);
        this.LOG.info(data);
        byte[] dataBytes = data.getBytes(StandardCharsets.UTF_8);
        ByteBuffer sendData = ByteBuffer.allocate(dataBytes.length + 8);
        sendData.putInt(minorVersion);
        sendData.putInt(dataBytes.length);
        sendData.put(dataBytes);
        return sendData.array();
    }

    private boolean sendCalendarFile(String majorVersion, short minorVersion, short scheduleCount) {
        JsonArray calendarData;
        this.LOG.info("Send calendar file upload info");
        HuaweiUploadManager huaweiUploadManager = this.manager.getSupportProvider().getUploadManager();
        if (majorVersion == null || majorVersion.isEmpty() || this.lastCalendarEvents == null || minorVersion == 0) {
            calendarData = getFullCalendarData();
            if (calendarData.isEmpty()) {
                if (minorVersion == 0 && majorVersion != null && !majorVersion.isEmpty()) {
                    return false;
                }
                minorVersion = 0;
            } else {
                minorVersion = (short) (minorVersion + 1);
            }
        } else {
            calendarData = getUpdateCalendarData();
            if (calendarData.isEmpty()) {
                return false;
            }
        }
        if (majorVersion == null || majorVersion.isEmpty()) {
            majorVersion = new String(this.manager.getSupportProvider().getAndroidId(), StandardCharsets.UTF_8);
        }
        byte[] data = getCalendarFileContent(majorVersion, minorVersion, calendarData);
        HuaweiUploadManager.FileUploadInfo fileInfo = new HuaweiUploadManager.FileUploadInfo();
        fileInfo.setFileType((byte) 7);
        fileInfo.setFileName(getFileCalendarName());
        fileInfo.setBytes(data);
        fileInfo.setSrcPackage(getModule());
        fileInfo.setDstPackage(getPackage());
        fileInfo.setSrcFingerprint(getLocalFingerprint());
        fileInfo.setDstFingerprint(getFingerprint());
        fileInfo.setEncrypted(true);
        fileInfo.setFileUploadCallback(new HuaweiUploadManager.FileUploadCallback() { // from class: id.icapps.savera.service.devices.huawei.p2p.HuaweiP2PCalendarService.3
            @Override // id.icapps.savera.service.devices.huawei.HuaweiUploadManager.FileUploadCallback
            public void onUploadStart() {
                HuaweiP2PCalendarService.this.manager.getSupportProvider().getDevice().setBusyTask(HuaweiP2PCalendarService.this.manager.getSupportProvider().getContext().getString(C1661R.string.updating_firmware));
                HuaweiP2PCalendarService.this.manager.getSupportProvider().getDevice().sendDeviceUpdateIntent(HuaweiP2PCalendarService.this.manager.getSupportProvider().getContext());
            }

            @Override // id.icapps.savera.service.devices.huawei.HuaweiUploadManager.FileUploadCallback
            public void onUploadProgress(int progress) {
            }

            @Override // id.icapps.savera.service.devices.huawei.HuaweiUploadManager.FileUploadCallback
            public void onUploadComplete() {
                if (HuaweiP2PCalendarService.this.manager.getSupportProvider().getDevice().isBusy()) {
                    HuaweiP2PCalendarService.this.manager.getSupportProvider().getDevice().unsetBusyTask();
                    HuaweiP2PCalendarService.this.manager.getSupportProvider().getDevice().sendDeviceUpdateIntent(HuaweiP2PCalendarService.this.manager.getSupportProvider().getContext());
                }
            }

            @Override // id.icapps.savera.service.devices.huawei.HuaweiUploadManager.FileUploadCallback
            public void onError(int code) {
            }
        });
        huaweiUploadManager.setFileUploadInfo(fileInfo);
        try {
            SendFileUploadInfo sendFileUploadInfo = new SendFileUploadInfo(this.manager.getSupportProvider(), huaweiUploadManager);
            sendFileUploadInfo.doPerform();
        } catch (IOException e) {
            this.LOG.error("Failed to send file upload info", (Throwable) e);
        }
        return true;
    }

    @Override // id.icapps.savera.service.devices.huawei.p2p.HuaweiBaseP2PService
    public void handleData(byte[] data) {
        try {
            byte commandId = data[0];
            if (commandId != 1) {
                if (commandId == 3) {
                    HuaweiTLV tlv = new HuaweiTLV();
                    tlv.parse(data, 1, data.length - 1);
                    this.LOG.info("calendarRequest");
                    if (tlv.contains(1)) {
                        this.LOG.info("eventId: {}", tlv.getString(1).trim());
                    }
                    if (tlv.contains(2)) {
                        this.LOG.info("calendarId: {}", tlv.getString(2).trim());
                    }
                    if (tlv.contains(3)) {
                        this.LOG.info("accountName: {}", tlv.getString(3).trim());
                    }
                    if (tlv.contains(4)) {
                        this.LOG.info("accountType: {}", tlv.getString(4).trim());
                    }
                    if (tlv.contains(5)) {
                        this.LOG.info("state: {}", tlv.getByte(5));
                    }
                    if (tlv.contains(6)) {
                        this.LOG.info("eventUuid: {}", tlv.getString(6).trim());
                    }
                    return;
                }
                this.LOG.info("Unknown command");
                return;
            }
            HuaweiTLV tlv2 = new HuaweiTLV();
            tlv2.parse(data, 1, data.length - 1);
            byte operateMode = -1;
            String majorVersion = null;
            short minorVersion = -1;
            short scheduleCount = -1;
            if (tlv2.contains(1)) {
                operateMode = tlv2.getByte(1).byteValue();
            }
            if (tlv2.contains(2)) {
                majorVersion = tlv2.getString(2).trim();
            }
            if (tlv2.contains(3)) {
                minorVersion = tlv2.getShort(3).shortValue();
            }
            if (tlv2.contains(4)) {
                scheduleCount = tlv2.getShort(4).shortValue();
            }
            this.LOG.info("Operate mode: {} Major: {} Minor: {} Schedule Count: {}", Byte.valueOf(operateMode), majorVersion, Short.valueOf(minorVersion), Short.valueOf(scheduleCount));
            boolean syncEnabled = GBApplication.getDeviceSpecificSharedPrefs(this.manager.getSupportProvider().getDevice().getAddress()).getBoolean(DeviceSettingsPreferenceConst.PREF_SYNC_CALENDAR, false);
            if (!syncEnabled) {
                sendCalendarCmd((byte) 1, (byte) 7, null);
                return;
            }
            if (operateMode != -1 && majorVersion != null && minorVersion != -1 && scheduleCount != -1) {
                if (operateMode == 3) {
                    sendCalendarCmd((byte) 1, (byte) 3, null);
                }
                if ((operateMode == 2 || operateMode == 3) && !this.manager.getSupportProvider().getHuaweiCoordinator().supportsExternalCalendarService() && !sendCalendarFile(majorVersion, minorVersion, scheduleCount)) {
                    sendCalendarCmd((byte) 1, (byte) 4, null);
                }
            }
        } catch (HuaweiPacket.MissingTagException e) {
            this.LOG.error("P2P handle packet: tag is missing");
        }
    }
}
