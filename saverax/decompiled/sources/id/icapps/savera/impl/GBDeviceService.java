package id.icapps.savera.impl;

import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.location.Location;
import android.net.Uri;
import android.os.Bundle;
import android.provider.ContactsContract;
import id.icapps.savera.C1661R;
import id.icapps.savera.GBApplication;
import id.icapps.savera.capabilities.loyaltycards.LoyaltyCard;
import id.icapps.savera.deviceevents.GBDeviceEventCameraRemote;
import id.icapps.savera.model.Alarm;
import id.icapps.savera.model.CalendarEventSpec;
import id.icapps.savera.model.CallSpec;
import id.icapps.savera.model.CannedMessagesSpec;
import id.icapps.savera.model.Contact;
import id.icapps.savera.model.DeviceService;
import id.icapps.savera.model.MusicSpec;
import id.icapps.savera.model.MusicStateSpec;
import id.icapps.savera.model.NavigationInfoSpec;
import id.icapps.savera.model.NotificationSpec;
import id.icapps.savera.model.Reminder;
import id.icapps.savera.model.WeatherSpec;
import id.icapps.savera.model.WorldClock;
import id.icapps.savera.service.DeviceCommunicationService;
import id.icapps.savera.util.JavaExtensions;
import id.icapps.savera.util.RtlUtils;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes6.dex */
public class GBDeviceService implements DeviceService {
    protected final Context mContext;
    private final GBDevice mDevice;
    private final Class<? extends Service> mServiceClass;
    public static final String[] transliterationExtras = {DeviceService.EXTRA_NOTIFICATION_SENDER, DeviceService.EXTRA_NOTIFICATION_SUBJECT, DeviceService.EXTRA_NOTIFICATION_TITLE, DeviceService.EXTRA_NOTIFICATION_BODY, DeviceService.EXTRA_NOTIFICATION_SOURCENAME, DeviceService.EXTRA_CALL_DISPLAYNAME, DeviceService.EXTRA_CALL_SOURCENAME, DeviceService.EXTRA_MUSIC_ARTIST, DeviceService.EXTRA_MUSIC_ALBUM, DeviceService.EXTRA_MUSIC_TRACK, DeviceService.EXTRA_CALENDAREVENT_TITLE, DeviceService.EXTRA_CALENDAREVENT_DESCRIPTION, DeviceService.EXTRA_CALENDAREVENT_LOCATION, DeviceService.EXTRA_CALENDAREVENT_CALNAME};
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) GBDeviceService.class);

    public GBDeviceService(Context context) {
        this(context, null);
    }

    public GBDeviceService(Context context, GBDevice device) {
        this.mContext = context;
        this.mDevice = device;
        this.mServiceClass = DeviceCommunicationService.class;
    }

    @Override // id.icapps.savera.model.DeviceService
    public DeviceService forDevice(GBDevice device) {
        return new GBDeviceService(this.mContext, device);
    }

    public GBDevice getDevice() {
        return this.mDevice;
    }

    protected Intent createIntent() {
        return new Intent(this.mContext, this.mServiceClass);
    }

    protected void invokeService(Intent intent) {
        if (RtlUtils.rtlSupport()) {
            for (String extra : transliterationExtras) {
                if (intent.hasExtra(extra)) {
                    intent.putExtra(extra, RtlUtils.fixRtl(intent.getStringExtra(extra)));
                }
            }
        }
        if (this.mDevice != null) {
            intent.putExtra(GBDevice.EXTRA_DEVICE, this.mDevice);
        }
        try {
            this.mContext.startService(intent);
        } catch (IllegalStateException e) {
            LOG.error("IllegalStateException during startService (" + intent.getAction() + ")");
        }
    }

    protected void stopService(Intent intent) {
        this.mContext.stopService(intent);
    }

    @Override // id.icapps.savera.model.DeviceService
    public void connect() {
        connect(false);
    }

    @Override // id.icapps.savera.model.DeviceService
    public void connect(boolean firstTime) {
        Intent intent = createIntent().setAction(DeviceService.ACTION_CONNECT).putExtra(DeviceService.EXTRA_CONNECT_FIRST_TIME, firstTime);
        invokeService(intent);
    }

    @Override // id.icapps.savera.model.DeviceService
    public void disconnect() {
        Intent intent = createIntent().setAction(DeviceService.ACTION_DISCONNECT);
        invokeService(intent);
    }

    @Override // id.icapps.savera.model.DeviceService
    public void quit() {
        Intent intent = createIntent();
        stopService(intent);
    }

    @Override // id.icapps.savera.model.DeviceService
    public void requestDeviceInfo() {
        Intent intent = createIntent().setAction(DeviceService.ACTION_REQUEST_DEVICEINFO);
        invokeService(intent);
    }

    @Override // id.icapps.savera.devices.EventHandler
    public void onNotification(NotificationSpec notificationSpec) {
        String messagePrivacyMode = GBApplication.getPrefs().getString("pref_message_privacy_mode", GBApplication.getContext().getString(C1661R.string.p_message_privacy_mode_off));
        boolean hideMessageDetails = messagePrivacyMode.equals(GBApplication.getContext().getString(C1661R.string.p_message_privacy_mode_complete));
        boolean hideMessageBodyOnly = messagePrivacyMode.equals(GBApplication.getContext().getString(C1661R.string.p_message_privacy_mode_bodyonly));
        String str = null;
        Intent putExtra = createIntent().setAction(DeviceService.ACTION_NOTIFICATION).putExtra(DeviceService.EXTRA_NOTIFICATION_FLAGS, notificationSpec.flags).putExtra(DeviceService.EXTRA_NOTIFICATION_PHONENUMBER, hideMessageDetails ? null : notificationSpec.phoneNumber).putExtra(DeviceService.EXTRA_NOTIFICATION_SENDER, hideMessageDetails ? null : (String) JavaExtensions.coalesce(notificationSpec.sender, getContactDisplayNameByNumber(notificationSpec.phoneNumber))).putExtra(DeviceService.EXTRA_NOTIFICATION_SUBJECT, hideMessageDetails ? null : notificationSpec.subject).putExtra(DeviceService.EXTRA_NOTIFICATION_TITLE, hideMessageDetails ? null : notificationSpec.title);
        if (!hideMessageDetails && !hideMessageBodyOnly) {
            str = notificationSpec.body;
        }
        Intent intent = putExtra.putExtra(DeviceService.EXTRA_NOTIFICATION_BODY, str).putExtra(DeviceService.EXTRA_NOTIFICATION_ID, notificationSpec.getId()).putExtra(DeviceService.EXTRA_NOTIFICATION_KEY, notificationSpec.key).putExtra(DeviceService.EXTRA_NOTIFICATION_TYPE, notificationSpec.type).putExtra(DeviceService.EXTRA_NOTIFICATION_ACTIONS, notificationSpec.attachedActions).putExtra(DeviceService.EXTRA_NOTIFICATION_SOURCENAME, notificationSpec.sourceName).putExtra(DeviceService.EXTRA_NOTIFICATION_PEBBLE_COLOR, notificationSpec.pebbleColor).putExtra(DeviceService.EXTRA_NOTIFICATION_SOURCEAPPID, notificationSpec.sourceAppId).putExtra(DeviceService.EXTRA_NOTIFICATION_ICONID, notificationSpec.iconId).putExtra(DeviceService.EXTRA_NOTIFICATION_DNDSUPPRESSED, notificationSpec.dndSuppressed);
        invokeService(intent);
    }

    @Override // id.icapps.savera.devices.EventHandler
    public void onDeleteNotification(int id2) {
        Intent intent = createIntent().setAction(DeviceService.ACTION_DELETE_NOTIFICATION).putExtra(DeviceService.EXTRA_NOTIFICATION_ID, id2);
        invokeService(intent);
    }

    @Override // id.icapps.savera.devices.EventHandler
    public void onSetTime() {
        Intent intent = createIntent().setAction(DeviceService.ACTION_SETTIME);
        invokeService(intent);
    }

    @Override // id.icapps.savera.devices.EventHandler
    public void onSetAlarms(ArrayList<? extends Alarm> alarms) {
        Intent intent = createIntent().setAction(DeviceService.ACTION_SET_ALARMS).putExtra(DeviceService.EXTRA_ALARMS, alarms);
        invokeService(intent);
    }

    @Override // id.icapps.savera.devices.EventHandler
    public void onSetCallState(CallSpec callSpec) {
        Context context = GBApplication.getContext();
        String currentPrivacyMode = GBApplication.getPrefs().getString("pref_call_privacy_mode", GBApplication.getContext().getString(C1661R.string.p_call_privacy_mode_off));
        if (currentPrivacyMode.equals(context.getString(C1661R.string.p_call_privacy_mode_name))) {
            callSpec.name = callSpec.number;
        } else if (currentPrivacyMode.equals(context.getString(C1661R.string.p_call_privacy_mode_complete))) {
            callSpec.number = null;
            callSpec.name = null;
        } else if (currentPrivacyMode.equals(context.getString(C1661R.string.p_call_privacy_mode_number))) {
            callSpec.name = (String) JavaExtensions.coalesce(callSpec.name, getContactDisplayNameByNumber(callSpec.number));
            if (callSpec.name != null && !callSpec.name.equals(callSpec.number)) {
                callSpec.number = null;
            }
        } else {
            callSpec.name = (String) JavaExtensions.coalesce(callSpec.name, getContactDisplayNameByNumber(callSpec.number));
        }
        Intent intent = createIntent().setAction(DeviceService.ACTION_CALLSTATE).putExtra(DeviceService.EXTRA_CALL_PHONENUMBER, callSpec.number).putExtra(DeviceService.EXTRA_CALL_DISPLAYNAME, callSpec.name).putExtra(DeviceService.EXTRA_CALL_SOURCENAME, callSpec.sourceName).putExtra(DeviceService.EXTRA_CALL_SOURCEAPPID, callSpec.sourceAppId).putExtra(DeviceService.EXTRA_CALL_COMMAND, callSpec.command).putExtra(DeviceService.EXTRA_CALL_DNDSUPPRESSED, callSpec.dndSuppressed);
        invokeService(intent);
    }

    @Override // id.icapps.savera.devices.EventHandler
    public void onSetCannedMessages(CannedMessagesSpec cannedMessagesSpec) {
        Intent intent = createIntent().setAction(DeviceService.ACTION_SETCANNEDMESSAGES).putExtra(DeviceService.EXTRA_CANNEDMESSAGES_TYPE, cannedMessagesSpec.type).putExtra(DeviceService.EXTRA_CANNEDMESSAGES, cannedMessagesSpec.cannedMessages);
        invokeService(intent);
    }

    @Override // id.icapps.savera.devices.EventHandler
    public void onSetMusicState(MusicStateSpec stateSpec) {
        Intent intent = createIntent().setAction(DeviceService.ACTION_SETMUSICSTATE).putExtra(DeviceService.EXTRA_MUSIC_REPEAT, stateSpec.repeat).putExtra(DeviceService.EXTRA_MUSIC_RATE, stateSpec.playRate).putExtra(DeviceService.EXTRA_MUSIC_STATE, stateSpec.state).putExtra(DeviceService.EXTRA_MUSIC_SHUFFLE, stateSpec.shuffle).putExtra(DeviceService.EXTRA_MUSIC_POSITION, stateSpec.position);
        invokeService(intent);
    }

    @Override // id.icapps.savera.devices.EventHandler
    public void onSetPhoneVolume(float volume) {
        Intent intent = createIntent().setAction(DeviceService.ACTION_SET_PHONE_VOLUME).putExtra(DeviceService.EXTRA_PHONE_VOLUME, volume);
        invokeService(intent);
    }

    @Override // id.icapps.savera.devices.EventHandler
    public void onChangePhoneSilentMode(int ringerMode) {
        Intent intent = createIntent().setAction(DeviceService.ACTION_SET_PHONE_SILENT_MODE).putExtra(DeviceService.EXTRA_PHONE_RINGER_MODE, ringerMode);
        invokeService(intent);
    }

    @Override // id.icapps.savera.devices.EventHandler
    public void onSetReminders(ArrayList<? extends Reminder> reminders) {
        Intent intent = createIntent().setAction(DeviceService.ACTION_SET_REMINDERS).putExtra(DeviceService.EXTRA_REMINDERS, reminders);
        invokeService(intent);
    }

    @Override // id.icapps.savera.devices.EventHandler
    public void onSetLoyaltyCards(ArrayList<LoyaltyCard> cards) {
        Intent intent = createIntent().setAction(DeviceService.ACTION_SET_LOYALTY_CARDS).putExtra(DeviceService.EXTRA_LOYALTY_CARDS, cards);
        invokeService(intent);
    }

    @Override // id.icapps.savera.devices.EventHandler
    public void onSetWorldClocks(ArrayList<? extends WorldClock> clocks) {
        Intent intent = createIntent().setAction(DeviceService.ACTION_SET_WORLD_CLOCKS).putExtra(DeviceService.EXTRA_WORLD_CLOCKS, clocks);
        invokeService(intent);
    }

    @Override // id.icapps.savera.devices.EventHandler
    public void onSetContacts(ArrayList<? extends Contact> contacts) {
        Intent intent = createIntent().setAction(DeviceService.ACTION_SET_CONTACTS).putExtra(DeviceService.EXTRA_CONTACTS, contacts);
        invokeService(intent);
    }

    @Override // id.icapps.savera.devices.EventHandler
    public void onSetMusicInfo(MusicSpec musicSpec) {
        Intent intent = createIntent().setAction(DeviceService.ACTION_SETMUSICINFO).putExtra(DeviceService.EXTRA_MUSIC_ARTIST, musicSpec.artist).putExtra(DeviceService.EXTRA_MUSIC_ALBUM, musicSpec.album).putExtra(DeviceService.EXTRA_MUSIC_TRACK, musicSpec.track).putExtra(DeviceService.EXTRA_MUSIC_DURATION, musicSpec.duration).putExtra(DeviceService.EXTRA_MUSIC_TRACKCOUNT, musicSpec.trackCount).putExtra(DeviceService.EXTRA_MUSIC_TRACKNR, musicSpec.trackNr);
        invokeService(intent);
    }

    @Override // id.icapps.savera.devices.EventHandler
    public void onSetNavigationInfo(NavigationInfoSpec navigationInfoSpec) {
        Intent intent = createIntent().setAction(DeviceService.ACTION_SETNAVIGATIONINFO).putExtra(DeviceService.EXTRA_NAVIGATION_INSTRUCTION, navigationInfoSpec.instruction).putExtra(DeviceService.EXTRA_NAVIGATION_NEXT_ACTION, navigationInfoSpec.nextAction).putExtra(DeviceService.EXTRA_NAVIGATION_DISTANCE_TO_TURN, navigationInfoSpec.distanceToTurn).putExtra(DeviceService.EXTRA_NAVIGATION_ETA, navigationInfoSpec.ETA);
        invokeService(intent);
    }

    @Override // id.icapps.savera.devices.EventHandler
    public void onInstallApp(Uri uri) {
        Intent intent = createIntent().setAction(DeviceService.ACTION_INSTALL).putExtra("uri", uri);
        invokeService(intent);
    }

    @Override // id.icapps.savera.devices.EventHandler
    public void onAppInfoReq() {
        Intent intent = createIntent().setAction(DeviceService.ACTION_REQUEST_APPINFO);
        invokeService(intent);
    }

    @Override // id.icapps.savera.devices.EventHandler
    public void onAppStart(UUID uuid, boolean start) {
        Intent intent = createIntent().setAction(DeviceService.ACTION_STARTAPP).putExtra(DeviceService.EXTRA_APP_UUID, uuid).putExtra(DeviceService.EXTRA_APP_START, start);
        invokeService(intent);
    }

    @Override // id.icapps.savera.devices.EventHandler
    public void onAppDownload(UUID uuid) {
        Intent intent = createIntent().setAction(DeviceService.ACTION_DOWNLOADAPP).putExtra(DeviceService.EXTRA_APP_UUID, uuid);
        invokeService(intent);
    }

    @Override // id.icapps.savera.devices.EventHandler
    public void onAppDelete(UUID uuid) {
        Intent intent = createIntent().setAction(DeviceService.ACTION_DELETEAPP).putExtra(DeviceService.EXTRA_APP_UUID, uuid);
        invokeService(intent);
    }

    @Override // id.icapps.savera.devices.EventHandler
    public void onAppConfiguration(UUID uuid, String config, Integer id2) {
        Intent intent = createIntent().setAction(DeviceService.ACTION_APP_CONFIGURE).putExtra(DeviceService.EXTRA_APP_UUID, uuid).putExtra(DeviceService.EXTRA_APP_CONFIG, config);
        if (id2 != null) {
            intent.putExtra(DeviceService.EXTRA_APP_CONFIG_ID, id2);
        }
        invokeService(intent);
    }

    /* JADX WARN: Multi-variable type inference failed */
    @Override // id.icapps.savera.devices.EventHandler
    public void onAppReorder(UUID[] uuidArr) {
        Intent intent = createIntent().setAction(DeviceService.ACTION_APP_REORDER).putExtra(DeviceService.EXTRA_APP_UUID, (Serializable) uuidArr);
        invokeService(intent);
    }

    @Override // id.icapps.savera.devices.EventHandler
    public void onFetchRecordedData(int dataTypes) {
        Intent intent = createIntent().setAction(DeviceService.ACTION_FETCH_RECORDED_DATA).putExtra(DeviceService.EXTRA_RECORDED_DATA_TYPES, dataTypes);
        invokeService(intent);
    }

    @Override // id.icapps.savera.devices.EventHandler
    public void onReset(int flags) {
        Intent intent = createIntent().setAction(DeviceService.ACTION_RESET).putExtra(DeviceService.EXTRA_RESET_FLAGS, flags);
        invokeService(intent);
    }

    @Override // id.icapps.savera.devices.EventHandler
    public void onHeartRateTest() {
        Intent intent = createIntent().setAction(DeviceService.ACTION_HEARTRATE_TEST);
        invokeService(intent);
    }

    @Override // id.icapps.savera.devices.EventHandler
    public void onFindDevice(boolean start) {
        Intent intent = createIntent().setAction(DeviceService.ACTION_FIND_DEVICE).putExtra(DeviceService.EXTRA_FIND_START, start);
        invokeService(intent);
    }

    @Override // id.icapps.savera.devices.EventHandler
    public void onFindPhone(boolean start) {
        Intent intent = createIntent().setAction(DeviceService.ACTION_PHONE_FOUND).putExtra(DeviceService.EXTRA_FIND_START, start);
        invokeService(intent);
    }

    @Override // id.icapps.savera.devices.EventHandler
    public void onSetConstantVibration(int intensity) {
        Intent intent = createIntent().setAction(DeviceService.ACTION_SET_CONSTANT_VIBRATION).putExtra(DeviceService.EXTRA_VIBRATION_INTENSITY, intensity);
        invokeService(intent);
    }

    @Override // id.icapps.savera.devices.EventHandler
    public void onScreenshotReq() {
        Intent intent = createIntent().setAction(DeviceService.ACTION_REQUEST_SCREENSHOT);
        invokeService(intent);
    }

    @Override // id.icapps.savera.devices.EventHandler
    public void onEnableRealtimeSteps(boolean enable) {
        Intent intent = createIntent().setAction(DeviceService.ACTION_ENABLE_REALTIME_STEPS).putExtra(DeviceService.EXTRA_BOOLEAN_ENABLE, enable);
        invokeService(intent);
    }

    @Override // id.icapps.savera.devices.EventHandler
    public void onEnableHeartRateSleepSupport(boolean enable) {
        Intent intent = createIntent().setAction(DeviceService.ACTION_ENABLE_HEARTRATE_SLEEP_SUPPORT).putExtra(DeviceService.EXTRA_BOOLEAN_ENABLE, enable);
        invokeService(intent);
    }

    @Override // id.icapps.savera.devices.EventHandler
    public void onSetHeartRateMeasurementInterval(int seconds) {
        Intent intent = createIntent().setAction(DeviceService.ACTION_SET_HEARTRATE_MEASUREMENT_INTERVAL).putExtra(DeviceService.EXTRA_INTERVAL_SECONDS, seconds);
        invokeService(intent);
    }

    @Override // id.icapps.savera.devices.EventHandler
    public void onEnableRealtimeHeartRateMeasurement(boolean enable) {
        Intent intent = createIntent().setAction(DeviceService.ACTION_ENABLE_REALTIME_HEARTRATE_MEASUREMENT).putExtra(DeviceService.EXTRA_BOOLEAN_ENABLE, enable);
        invokeService(intent);
    }

    @Override // id.icapps.savera.devices.EventHandler
    public void onAddCalendarEvent(CalendarEventSpec calendarEventSpec) {
        Intent intent = createIntent().setAction(DeviceService.ACTION_ADD_CALENDAREVENT).putExtra(DeviceService.EXTRA_CALENDAREVENT_ID, calendarEventSpec.f609id).putExtra(DeviceService.EXTRA_CALENDAREVENT_TYPE, calendarEventSpec.type).putExtra(DeviceService.EXTRA_CALENDAREVENT_TIMESTAMP, calendarEventSpec.timestamp).putExtra(DeviceService.EXTRA_CALENDAREVENT_DURATION, calendarEventSpec.durationInSeconds).putExtra(DeviceService.EXTRA_CALENDAREVENT_ALLDAY, calendarEventSpec.allDay).putExtra(DeviceService.EXTRA_CALENDAREVENT_REMINDERS, calendarEventSpec.reminders).putExtra(DeviceService.EXTRA_CALENDAREVENT_TITLE, calendarEventSpec.title).putExtra(DeviceService.EXTRA_CALENDAREVENT_DESCRIPTION, calendarEventSpec.description).putExtra(DeviceService.EXTRA_CALENDAREVENT_CALNAME, calendarEventSpec.calName).putExtra(DeviceService.EXTRA_CALENDAREVENT_COLOR, calendarEventSpec.color).putExtra(DeviceService.EXTRA_CALENDAREVENT_LOCATION, calendarEventSpec.location);
        invokeService(intent);
    }

    @Override // id.icapps.savera.devices.EventHandler
    public void onDeleteCalendarEvent(byte type, long id2) {
        Intent intent = createIntent().setAction(DeviceService.ACTION_DELETE_CALENDAREVENT).putExtra(DeviceService.EXTRA_CALENDAREVENT_TYPE, type).putExtra(DeviceService.EXTRA_CALENDAREVENT_ID, id2);
        invokeService(intent);
    }

    @Override // id.icapps.savera.devices.EventHandler
    public void onSendConfiguration(String config) {
        Intent intent = createIntent().setAction(DeviceService.ACTION_SEND_CONFIGURATION).putExtra(DeviceService.EXTRA_CONFIG, config);
        invokeService(intent);
    }

    @Override // id.icapps.savera.devices.EventHandler
    public void onReadConfiguration(String config) {
        Intent intent = createIntent().setAction(DeviceService.ACTION_READ_CONFIGURATION).putExtra(DeviceService.EXTRA_CONFIG, config);
        invokeService(intent);
    }

    @Override // id.icapps.savera.devices.EventHandler
    public void onTestNewFunction() {
        Intent intent = createIntent().setAction(DeviceService.ACTION_TEST_NEW_FUNCTION);
        invokeService(intent);
    }

    @Override // id.icapps.savera.devices.EventHandler
    public void onSendWeather(ArrayList<WeatherSpec> weatherSpecs) {
        Intent intent = createIntent().setAction(DeviceService.ACTION_SEND_WEATHER).putExtra(DeviceService.EXTRA_WEATHER, weatherSpecs);
        invokeService(intent);
    }

    private String getContactDisplayNameByNumber(String number) {
        Uri uri = Uri.withAppendedPath(ContactsContract.PhoneLookup.ENTERPRISE_CONTENT_FILTER_URI, Uri.encode(number));
        String name = number;
        if (number == null || number.equals("")) {
            return name;
        }
        try {
            Cursor contactLookup = this.mContext.getContentResolver().query(uri, null, null, null, null);
            if (contactLookup != null) {
                try {
                    if (contactLookup.getCount() > 0) {
                        contactLookup.moveToNext();
                        name = contactLookup.getString(contactLookup.getColumnIndex("display_name"));
                    }
                } finally {
                }
            }
            if (contactLookup != null) {
                contactLookup.close();
            }
        } catch (SecurityException e) {
        }
        return name;
    }

    @Override // id.icapps.savera.devices.EventHandler
    public void onSetFmFrequency(float frequency) {
        Intent intent = createIntent().setAction(DeviceService.ACTION_SET_FM_FREQUENCY).putExtra(DeviceService.EXTRA_FM_FREQUENCY, frequency);
        invokeService(intent);
    }

    @Override // id.icapps.savera.devices.EventHandler
    public void onSetLedColor(int color) {
        Intent intent = createIntent().setAction(DeviceService.ACTION_SET_LED_COLOR).putExtra(DeviceService.EXTRA_LED_COLOR, color);
        invokeService(intent);
    }

    @Override // id.icapps.savera.devices.EventHandler
    public void onPowerOff() {
        Intent intent = createIntent().setAction(DeviceService.ACTION_POWER_OFF);
        invokeService(intent);
    }

    @Override // id.icapps.savera.devices.EventHandler
    public void onSetGpsLocation(Location location) {
        Intent intent = createIntent().setAction(DeviceService.ACTION_SET_GPS_LOCATION);
        intent.putExtra(DeviceService.EXTRA_GPS_LOCATION, location);
        invokeService(intent);
    }

    @Override // id.icapps.savera.devices.EventHandler
    public void onSleepAsAndroidAction(String action, Bundle extras) {
        Intent intent = createIntent().setAction(DeviceService.ACTION_SLEEP_AS_ANDROID);
        intent.putExtra(DeviceService.EXTRA_SLEEP_AS_ANDROID_ACTION, action);
        if (extras != null) {
            intent.putExtras(extras);
        }
        invokeService(intent);
    }

    @Override // id.icapps.savera.devices.EventHandler
    public void onCameraStatusChange(GBDeviceEventCameraRemote.Event event, String filename) {
        Intent intent = createIntent().setAction(DeviceService.ACTION_CAMERA_STATUS_CHANGE);
        intent.putExtra("event", GBDeviceEventCameraRemote.eventToInt(event));
        if (event == GBDeviceEventCameraRemote.Event.TAKE_PICTURE) {
            intent.putExtra(DeviceService.EXTRA_CAMERA_FILENAME, filename);
        }
        invokeService(intent);
    }
}
