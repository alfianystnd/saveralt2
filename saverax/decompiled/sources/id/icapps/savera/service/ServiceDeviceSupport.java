package id.icapps.savera.service;

import android.bluetooth.BluetoothAdapter;
import android.content.Context;
import android.location.Location;
import android.net.Uri;
import android.os.Bundle;
import id.icapps.savera.capabilities.loyaltycards.LoyaltyCard;
import id.icapps.savera.deviceevents.GBDeviceEventCameraRemote;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.Alarm;
import id.icapps.savera.model.CalendarEventSpec;
import id.icapps.savera.model.CallSpec;
import id.icapps.savera.model.CannedMessagesSpec;
import id.icapps.savera.model.Contact;
import id.icapps.savera.model.MusicSpec;
import id.icapps.savera.model.MusicStateSpec;
import id.icapps.savera.model.NavigationInfoSpec;
import id.icapps.savera.model.NotificationSpec;
import id.icapps.savera.model.Reminder;
import id.icapps.savera.model.WeatherSpec;
import id.icapps.savera.model.WorldClock;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes14.dex */
public class ServiceDeviceSupport implements DeviceSupport {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) ServiceDeviceSupport.class);
    private static final long THROTTLING_THRESHOLD = 1000;
    private final DeviceSupport delegate;
    private final EnumSet<Flags> flags;
    private String lastNotificationKind;
    private long lastNotificationTime = 0;

    /* loaded from: classes14.dex */
    public enum Flags {
        THROTTLING,
        BUSY_CHECKING
    }

    public ServiceDeviceSupport(DeviceSupport delegate, EnumSet<Flags> flags) {
        this.delegate = delegate;
        this.flags = flags;
    }

    @Override // id.icapps.savera.service.DeviceSupport
    public void setContext(GBDevice gbDevice, BluetoothAdapter btAdapter, Context context) {
        this.delegate.setContext(gbDevice, btAdapter, context);
    }

    @Override // id.icapps.savera.service.DeviceSupport
    public boolean isConnected() {
        return this.delegate.isConnected();
    }

    @Override // id.icapps.savera.service.DeviceSupport
    public boolean connectFirstTime() {
        return this.delegate.connectFirstTime();
    }

    @Override // id.icapps.savera.service.DeviceSupport
    public boolean connect() {
        return this.delegate.connect();
    }

    @Override // id.icapps.savera.service.DeviceSupport
    public void setAutoReconnect(boolean enable) {
        this.delegate.setAutoReconnect(enable);
    }

    @Override // id.icapps.savera.service.DeviceSupport
    public boolean getAutoReconnect() {
        return this.delegate.getAutoReconnect();
    }

    @Override // id.icapps.savera.service.DeviceSupport
    public void setScanReconnect(boolean enable) {
        this.delegate.setScanReconnect(enable);
    }

    @Override // id.icapps.savera.service.DeviceSupport
    public boolean getScanReconnect() {
        return this.delegate.getScanReconnect();
    }

    @Override // id.icapps.savera.service.DeviceSupport
    public void dispose() {
        this.delegate.dispose();
    }

    @Override // id.icapps.savera.service.DeviceSupport
    public GBDevice getDevice() {
        return this.delegate.getDevice();
    }

    @Override // id.icapps.savera.service.DeviceSupport
    public BluetoothAdapter getBluetoothAdapter() {
        return this.delegate.getBluetoothAdapter();
    }

    @Override // id.icapps.savera.service.DeviceSupport
    public Context getContext() {
        return this.delegate.getContext();
    }

    @Override // id.icapps.savera.service.DeviceSupport
    public String customStringFilter(String inputString) {
        return this.delegate.customStringFilter(inputString);
    }

    @Override // id.icapps.savera.service.DeviceSupport
    public boolean useAutoConnect() {
        return this.delegate.useAutoConnect();
    }

    private boolean checkBusy(String notificationKind) {
        if (!this.flags.contains(Flags.BUSY_CHECKING) || !getDevice().isBusy()) {
            return false;
        }
        LOG.info("Ignoring " + notificationKind + " because we're busy with " + getDevice().getBusyTask());
        return true;
    }

    private boolean checkThrottle(String notificationKind) {
        if (!this.flags.contains(Flags.THROTTLING)) {
            return false;
        }
        long currentTime = System.currentTimeMillis();
        if (currentTime - this.lastNotificationTime < 1000 && notificationKind != null && notificationKind.equals(this.lastNotificationKind)) {
            LOG.info("Ignoring " + notificationKind + " because of throttling threshold reached");
            return true;
        }
        this.lastNotificationTime = currentTime;
        this.lastNotificationKind = notificationKind;
        return false;
    }

    @Override // id.icapps.savera.devices.EventHandler
    public void onNotification(NotificationSpec notificationSpec) {
        if (checkBusy("generic notification") || checkThrottle("generic notification")) {
            return;
        }
        this.delegate.onNotification(notificationSpec);
    }

    @Override // id.icapps.savera.devices.EventHandler
    public void onDeleteNotification(int id2) {
        this.delegate.onDeleteNotification(id2);
    }

    @Override // id.icapps.savera.devices.EventHandler
    public void onSetTime() {
        if (checkBusy("set time") || checkThrottle("set time")) {
            return;
        }
        this.delegate.onSetTime();
    }

    @Override // id.icapps.savera.devices.EventHandler
    public void onSetCallState(CallSpec callSpec) {
        if (checkBusy("set call state")) {
            return;
        }
        this.delegate.onSetCallState(callSpec);
    }

    @Override // id.icapps.savera.devices.EventHandler
    public void onSetCannedMessages(CannedMessagesSpec cannedMessagesSpec) {
        if (checkBusy("set canned messages")) {
            return;
        }
        this.delegate.onSetCannedMessages(cannedMessagesSpec);
    }

    @Override // id.icapps.savera.devices.EventHandler
    public void onSetMusicState(MusicStateSpec stateSpec) {
        if (checkBusy("set music state")) {
            return;
        }
        this.delegate.onSetMusicState(stateSpec);
    }

    @Override // id.icapps.savera.devices.EventHandler
    public void onSetMusicInfo(MusicSpec musicSpec) {
        if (checkBusy("set music info")) {
            return;
        }
        this.delegate.onSetMusicInfo(musicSpec);
    }

    @Override // id.icapps.savera.devices.EventHandler
    public void onSetPhoneVolume(float volume) {
        if (checkBusy("set phone volume")) {
            return;
        }
        this.delegate.onSetPhoneVolume(volume);
    }

    @Override // id.icapps.savera.devices.EventHandler
    public void onChangePhoneSilentMode(int ringerMode) {
        if (checkBusy("change phone silent mode")) {
            return;
        }
        this.delegate.onChangePhoneSilentMode(ringerMode);
    }

    @Override // id.icapps.savera.devices.EventHandler
    public void onSetNavigationInfo(NavigationInfoSpec navigationInfoSpec) {
        if (checkBusy("set navigation info")) {
            return;
        }
        this.delegate.onSetNavigationInfo(navigationInfoSpec);
    }

    @Override // id.icapps.savera.devices.EventHandler
    public void onInstallApp(Uri uri) {
        if (checkBusy("install app")) {
            return;
        }
        this.delegate.onInstallApp(uri);
    }

    @Override // id.icapps.savera.devices.EventHandler
    public void onAppInfoReq() {
        if (checkBusy("app info request")) {
            return;
        }
        this.delegate.onAppInfoReq();
    }

    @Override // id.icapps.savera.devices.EventHandler
    public void onAppStart(UUID uuid, boolean start) {
        if (checkBusy("app start")) {
            return;
        }
        this.delegate.onAppStart(uuid, start);
    }

    @Override // id.icapps.savera.devices.EventHandler
    public void onAppDownload(UUID uuid) {
        if (checkBusy("app download")) {
            return;
        }
        this.delegate.onAppDownload(uuid);
    }

    @Override // id.icapps.savera.devices.EventHandler
    public void onAppDelete(UUID uuid) {
        if (checkBusy("app delete")) {
            return;
        }
        this.delegate.onAppDelete(uuid);
    }

    @Override // id.icapps.savera.devices.EventHandler
    public void onAppConfiguration(UUID uuid, String config, Integer id2) {
        if (checkBusy("app configuration")) {
            return;
        }
        this.delegate.onAppConfiguration(uuid, config, id2);
    }

    @Override // id.icapps.savera.devices.EventHandler
    public void onAppReorder(UUID[] uuids) {
        if (checkBusy("app reorder")) {
            return;
        }
        this.delegate.onAppReorder(uuids);
    }

    @Override // id.icapps.savera.devices.EventHandler
    public void onFetchRecordedData(int dataTypes) {
        if (checkBusy("fetch activity data")) {
            return;
        }
        this.delegate.onFetchRecordedData(dataTypes);
    }

    @Override // id.icapps.savera.devices.EventHandler
    public void onReset(int flags) {
        if (checkBusy("reset")) {
            return;
        }
        this.delegate.onReset(flags);
    }

    @Override // id.icapps.savera.devices.EventHandler
    public void onHeartRateTest() {
        if (checkBusy("heartrate")) {
            return;
        }
        this.delegate.onHeartRateTest();
    }

    @Override // id.icapps.savera.devices.EventHandler
    public void onFindDevice(boolean start) {
        if (checkBusy("find device")) {
            return;
        }
        this.delegate.onFindDevice(start);
    }

    @Override // id.icapps.savera.devices.EventHandler
    public void onFindPhone(boolean start) {
        if (checkBusy("phone found")) {
            return;
        }
        this.delegate.onFindPhone(start);
    }

    @Override // id.icapps.savera.devices.EventHandler
    public void onSetConstantVibration(int intensity) {
        if (checkBusy("set constant vibration")) {
            return;
        }
        this.delegate.onSetConstantVibration(intensity);
    }

    @Override // id.icapps.savera.devices.EventHandler
    public void onScreenshotReq() {
        if (checkBusy("request screenshot")) {
            return;
        }
        this.delegate.onScreenshotReq();
    }

    @Override // id.icapps.savera.devices.EventHandler
    public void onSetAlarms(ArrayList<? extends Alarm> alarms) {
        if (checkBusy("set alarms")) {
            return;
        }
        this.delegate.onSetAlarms(alarms);
    }

    @Override // id.icapps.savera.devices.EventHandler
    public void onSetReminders(ArrayList<? extends Reminder> reminders) {
        if (checkBusy("set reminders")) {
            return;
        }
        this.delegate.onSetReminders(reminders);
    }

    @Override // id.icapps.savera.devices.EventHandler
    public void onSetContacts(ArrayList<? extends Contact> contacts) {
        if (checkBusy("set contacts")) {
            return;
        }
        this.delegate.onSetContacts(contacts);
    }

    @Override // id.icapps.savera.devices.EventHandler
    public void onSetLoyaltyCards(ArrayList<LoyaltyCard> cards) {
        if (checkBusy("set loyalty cards")) {
            return;
        }
        this.delegate.onSetLoyaltyCards(cards);
    }

    @Override // id.icapps.savera.devices.EventHandler
    public void onSetWorldClocks(ArrayList<? extends WorldClock> clocks) {
        if (checkBusy("set world clocks")) {
            return;
        }
        this.delegate.onSetWorldClocks(clocks);
    }

    @Override // id.icapps.savera.devices.EventHandler
    public void onEnableRealtimeSteps(boolean enable) {
        if (checkBusy("enable realtime steps: " + enable)) {
            return;
        }
        this.delegate.onEnableRealtimeSteps(enable);
    }

    @Override // id.icapps.savera.devices.EventHandler
    public void onEnableHeartRateSleepSupport(boolean enable) {
        if (checkBusy("enable heart rate sleep support: " + enable)) {
            return;
        }
        this.delegate.onEnableHeartRateSleepSupport(enable);
    }

    @Override // id.icapps.savera.devices.EventHandler
    public void onSetHeartRateMeasurementInterval(int seconds) {
        if (checkBusy("set heart rate measurement interval: " + seconds + "s")) {
            return;
        }
        this.delegate.onSetHeartRateMeasurementInterval(seconds);
    }

    @Override // id.icapps.savera.devices.EventHandler
    public void onEnableRealtimeHeartRateMeasurement(boolean enable) {
        if (checkBusy("enable realtime heart rate measurement: " + enable)) {
            return;
        }
        this.delegate.onEnableRealtimeHeartRateMeasurement(enable);
    }

    @Override // id.icapps.savera.devices.EventHandler
    public void onAddCalendarEvent(CalendarEventSpec calendarEventSpec) {
        if (checkBusy("add calendar event")) {
            return;
        }
        this.delegate.onAddCalendarEvent(calendarEventSpec);
    }

    @Override // id.icapps.savera.devices.EventHandler
    public void onDeleteCalendarEvent(byte type, long id2) {
        if (checkBusy("delete calendar event")) {
            return;
        }
        this.delegate.onDeleteCalendarEvent(type, id2);
    }

    @Override // id.icapps.savera.devices.EventHandler
    public void onSendConfiguration(String config) {
        if (checkBusy("send configuration: " + config)) {
            return;
        }
        this.delegate.onSendConfiguration(config);
    }

    @Override // id.icapps.savera.devices.EventHandler
    public void onReadConfiguration(String config) {
        if (checkBusy("read configuration: " + config)) {
            return;
        }
        this.delegate.onReadConfiguration(config);
    }

    @Override // id.icapps.savera.devices.EventHandler
    public void onTestNewFunction() {
        if (checkBusy("test new function event")) {
            return;
        }
        this.delegate.onTestNewFunction();
    }

    @Override // id.icapps.savera.devices.EventHandler
    public void onSendWeather(ArrayList<WeatherSpec> weatherSpecs) {
        if (checkBusy("send weather events")) {
            return;
        }
        this.delegate.onSendWeather(weatherSpecs);
    }

    @Override // id.icapps.savera.devices.EventHandler
    public void onSetFmFrequency(float frequency) {
        if (checkBusy("set frequency event")) {
            return;
        }
        this.delegate.onSetFmFrequency(frequency);
    }

    @Override // id.icapps.savera.devices.EventHandler
    public void onSetLedColor(int color) {
        if (checkBusy("set led color event")) {
            return;
        }
        this.delegate.onSetLedColor(color);
    }

    @Override // id.icapps.savera.devices.EventHandler
    public void onPowerOff() {
        if (checkBusy("power off event")) {
            return;
        }
        this.delegate.onPowerOff();
    }

    @Override // id.icapps.savera.devices.EventHandler
    public void onSetGpsLocation(Location location) {
        if (checkBusy("set gps location")) {
            return;
        }
        this.delegate.onSetGpsLocation(location);
    }

    @Override // id.icapps.savera.devices.EventHandler
    public void onSleepAsAndroidAction(String action, Bundle extras) {
        if (checkBusy("sleep as android")) {
            return;
        }
        this.delegate.onSleepAsAndroidAction(action, extras);
    }

    @Override // id.icapps.savera.devices.EventHandler
    public void onCameraStatusChange(GBDeviceEventCameraRemote.Event event, String filename) {
        if (checkBusy("camera status")) {
            return;
        }
        this.delegate.onCameraStatusChange(event, filename);
    }
}
