package id.icapps.savera.service.serial;

import android.location.Location;
import id.icapps.savera.GBApplication;
import id.icapps.savera.deviceevents.GBDeviceEvent;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.Alarm;
import id.icapps.savera.model.CalendarEventSpec;
import id.icapps.savera.model.CannedMessagesSpec;
import id.icapps.savera.model.NotificationSpec;
import id.icapps.savera.model.Reminder;
import id.icapps.savera.model.WeatherSpec;
import id.icapps.savera.model.WorldClock;
import id.icapps.savera.util.preferences.DevicePrefs;
import java.util.ArrayList;
import java.util.UUID;

/* loaded from: classes16.dex */
public abstract class GBDeviceProtocol {
    public static final int RESET_FLAGS_FACTORY_RESET = 2;
    public static final int RESET_FLAGS_REBOOT = 1;
    private GBDevice mDevice;

    /* JADX INFO: Access modifiers changed from: protected */
    public GBDeviceProtocol(GBDevice device) {
        this.mDevice = device;
    }

    public byte[] encodeNotification(NotificationSpec notificationSpec) {
        return null;
    }

    public byte[] encodeDeleteNotification(int id2) {
        return null;
    }

    public byte[] encodeSetTime() {
        return null;
    }

    public byte[] encodeSetCallState(String number, String name, int command) {
        return null;
    }

    public byte[] encodeSetCannedMessages(CannedMessagesSpec cannedMessagesSpec) {
        return null;
    }

    public byte[] encodeSetMusicInfo(String artist, String album, String track, int duration, int trackCount, int trackNr) {
        return null;
    }

    public byte[] encodeVolume(float volume) {
        return null;
    }

    public byte[] encodeSetMusicState(byte state, int position, int playRate, byte shuffle, byte repeat) {
        return null;
    }

    public byte[] encodeFirmwareVersionReq() {
        return null;
    }

    public byte[] encodeAppInfoReq() {
        return null;
    }

    public byte[] encodeScreenshotReq() {
        return null;
    }

    public byte[] encodeAppDelete(UUID uuid) {
        return null;
    }

    public byte[] encodeAppStart(UUID uuid, boolean start) {
        return null;
    }

    public byte[] encodeAppReorder(UUID[] uuids) {
        return null;
    }

    public byte[] encodeSynchronizeActivityData() {
        return null;
    }

    public byte[] encodeReset(int flags) {
        return null;
    }

    public byte[] encodeFindDevice(boolean start) {
        return null;
    }

    public byte[] encodeFindPhone(boolean start) {
        return null;
    }

    public byte[] encodeEnableRealtimeSteps(boolean enable) {
        return null;
    }

    public byte[] encodeEnableHeartRateSleepSupport(boolean enable) {
        return null;
    }

    public byte[] encodeEnableRealtimeHeartRateMeasurement(boolean enable) {
        return null;
    }

    public byte[] encodeAddCalendarEvent(CalendarEventSpec calendarEventSpec) {
        return null;
    }

    public byte[] encodeDeleteCalendarEvent(byte type, long id2) {
        return null;
    }

    public byte[] encodeSendConfiguration(String config) {
        return null;
    }

    public byte[] encodeTestNewFunction() {
        return null;
    }

    public GBDeviceEvent[] decodeResponse(byte[] responseData) {
        return null;
    }

    public GBDevice getDevice() {
        return this.mDevice;
    }

    public byte[] encodeSendWeather(WeatherSpec weatherSpec) {
        return null;
    }

    public byte[] encodeLedColor(int color) {
        return null;
    }

    public byte[] encodePowerOff() {
        return null;
    }

    public byte[] encodeSetAlarms(ArrayList<? extends Alarm> alarms) {
        return null;
    }

    public byte[] encodeReminders(ArrayList<? extends Reminder> reminders) {
        return null;
    }

    public byte[] encodeWorldClocks(ArrayList<? extends WorldClock> clocks) {
        return null;
    }

    public byte[] encodeFmFrequency(float frequency) {
        return null;
    }

    public byte[] encodeGpsLocation(Location location) {
        return null;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public DevicePrefs getDevicePrefs() {
        return GBApplication.getDevicePrefs(getDevice());
    }
}
