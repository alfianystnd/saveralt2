package id.icapps.savera.model;

import id.icapps.savera.devices.EventHandler;
import id.icapps.savera.impl.GBDevice;

/* loaded from: classes15.dex */
public interface DeviceService extends EventHandler {
    public static final String ACTION_ADD_CALENDAREVENT = "id.icapps.savera.devices.action.add_calendarevent";
    public static final String ACTION_APP_CONFIGURE = "id.icapps.savera.devices.action.app_configure";
    public static final String ACTION_APP_REORDER = "id.icapps.savera.devices.action.app_reorder";
    public static final String ACTION_CALLSTATE = "id.icapps.savera.devices.action.callstate";
    public static final String ACTION_CAMERA_STATUS_CHANGE = "id.icapps.savera.devices.action.camera_status_change";
    public static final String ACTION_CONNECT = "id.icapps.savera.devices.action.connect";
    public static final String ACTION_DELETEAPP = "id.icapps.savera.devices.action.deleteapp";
    public static final String ACTION_DELETE_CALENDAREVENT = "id.icapps.savera.devices.action.delete_calendarevent";
    public static final String ACTION_DELETE_NOTIFICATION = "id.icapps.savera.devices.action.delete_notification";
    public static final String ACTION_DISCONNECT = "id.icapps.savera.devices.action.disconnect";
    public static final String ACTION_DOWNLOADAPP = "id.icapps.savera.devices.action.downloadapp";
    public static final String ACTION_ENABLE_HEARTRATE_SLEEP_SUPPORT = "id.icapps.savera.devices.action.enable_heartrate_sleep_support";
    public static final String ACTION_ENABLE_REALTIME_HEARTRATE_MEASUREMENT = "id.icapps.savera.devices.action.realtime_hr_measurement";
    public static final String ACTION_ENABLE_REALTIME_STEPS = "id.icapps.savera.devices.action.enable_realtime_steps";
    public static final String ACTION_FETCH_RECORDED_DATA = "id.icapps.savera.devices.action.fetch_activity_data";
    public static final String ACTION_FIND_DEVICE = "id.icapps.savera.devices.action.find_device";
    public static final String ACTION_HEARTRATE_TEST = "id.icapps.savera.devices.action.heartrate_test";
    public static final String ACTION_INSTALL = "id.icapps.savera.devices.action.install";
    public static final String ACTION_NOTIFICATION = "id.icapps.savera.devices.action.notification";
    public static final String ACTION_PHONE_FOUND = "id.icapps.savera.devices.action.phone_found";
    public static final String ACTION_POWER_OFF = "id.icapps.savera.devices.action.power_off";
    public static final String ACTION_READ_CONFIGURATION = "id.icapps.savera.devices.action.read_configuration";
    public static final String ACTION_REALTIME_SAMPLES = "id.icapps.savera.devices.action.realtime_samples";
    public static final String ACTION_REQUEST_APPINFO = "id.icapps.savera.devices.action.request_appinfo";
    public static final String ACTION_REQUEST_DEVICEINFO = "id.icapps.savera.devices.action.request_deviceinfo";
    public static final String ACTION_REQUEST_SCREENSHOT = "id.icapps.savera.devices.action.request_screenshot";
    public static final String ACTION_RESET = "id.icapps.savera.devices.action.reset";
    public static final String ACTION_SAVE_ALARMS = "id.icapps.savera.devices.action.save_alarms";
    public static final String ACTION_SAVE_REMINDERS = "id.icapps.savera.devices.action.save_reminders";
    public static final String ACTION_SEND_CONFIGURATION = "id.icapps.savera.devices.action.send_configuration";
    public static final String ACTION_SEND_WEATHER = "id.icapps.savera.devices.action.send_weather";
    public static final String ACTION_SETCANNEDMESSAGES = "id.icapps.savera.devices.action.setcannedmessages";
    public static final String ACTION_SETMUSICINFO = "id.icapps.savera.devices.action.setmusicinfo";
    public static final String ACTION_SETMUSICSTATE = "id.icapps.savera.devices.action.setmusicstate";
    public static final String ACTION_SETNAVIGATIONINFO = "id.icapps.savera.devices.action.setnavigationinfo";
    public static final String ACTION_SETTIME = "id.icapps.savera.devices.action.settime";
    public static final String ACTION_SET_ALARMS = "id.icapps.savera.devices.action.set_alarms";
    public static final String ACTION_SET_CONSTANT_VIBRATION = "id.icapps.savera.devices.action.set_constant_vibration";
    public static final String ACTION_SET_CONTACTS = "id.icapps.savera.devices.action.set_contacts";
    public static final String ACTION_SET_FM_FREQUENCY = "id.icapps.savera.devices.action.set_fm_frequency";
    public static final String ACTION_SET_GPS_LOCATION = "id.icapps.savera.devices.action.set_gps_location";
    public static final String ACTION_SET_HEARTRATE_MEASUREMENT_INTERVAL = "id.icapps.savera.devices.action.set_heartrate_measurement_intervarl";
    public static final String ACTION_SET_LED_COLOR = "id.icapps.savera.devices.action.set_led_color";
    public static final String ACTION_SET_LOYALTY_CARDS = "id.icapps.savera.devices.action.set_loyalty_cards";
    public static final String ACTION_SET_PHONE_SILENT_MODE = "id.icapps.savera.devices.action.set_phone_silent_mode";
    public static final String ACTION_SET_PHONE_VOLUME = "id.icapps.savera.devices.action.set_phone_volume";
    public static final String ACTION_SET_REMINDERS = "id.icapps.savera.devices.action.set_reminders";
    public static final String ACTION_SET_WORLD_CLOCKS = "id.icapps.savera.devices.action.set_world_clocks";
    public static final String ACTION_SLEEP_AS_ANDROID = ".action.sleep_as_android";
    public static final String ACTION_STARTAPP = "id.icapps.savera.devices.action.startapp";
    public static final String ACTION_TEST_NEW_FUNCTION = "id.icapps.savera.devices.action.test_new_function";
    public static final String EXTRA_ALARMS = "alarms";
    public static final String EXTRA_APP_CONFIG = "app_config";
    public static final String EXTRA_APP_CONFIG_ID = "app_config_id";
    public static final String EXTRA_APP_START = "app_start";
    public static final String EXTRA_APP_UUID = "app_uuid";
    public static final String EXTRA_BOOLEAN_ENABLE = "enable_realtime_steps";
    public static final String EXTRA_CALENDAREVENT_ALLDAY = "calendarevent_allday";
    public static final String EXTRA_CALENDAREVENT_CALNAME = "calendarevent_calname";
    public static final String EXTRA_CALENDAREVENT_COLOR = "calendarevent_color";
    public static final String EXTRA_CALENDAREVENT_DESCRIPTION = "calendarevent_description";
    public static final String EXTRA_CALENDAREVENT_DURATION = "calendarevent_duration";
    public static final String EXTRA_CALENDAREVENT_ID = "calendarevent_id";
    public static final String EXTRA_CALENDAREVENT_LOCATION = "calendarevent_location";
    public static final String EXTRA_CALENDAREVENT_REMINDERS = "calendarevent_reminders";
    public static final String EXTRA_CALENDAREVENT_TIMESTAMP = "calendarevent_timestamp";
    public static final String EXTRA_CALENDAREVENT_TITLE = "calendarevent_title";
    public static final String EXTRA_CALENDAREVENT_TYPE = "calendarevent_type";
    public static final String EXTRA_CALL_COMMAND = "call_command";
    public static final String EXTRA_CALL_DISPLAYNAME = "call_displayname";
    public static final String EXTRA_CALL_DNDSUPPRESSED = "call_dndsuppressed";
    public static final String EXTRA_CALL_PHONENUMBER = "call_phonenumber";
    public static final String EXTRA_CALL_SOURCEAPPID = "call_sourceappid";
    public static final String EXTRA_CALL_SOURCENAME = "call_sourcename";
    public static final String EXTRA_CAMERA_EVENT = "event";
    public static final String EXTRA_CAMERA_FILENAME = "filename";
    public static final String EXTRA_CANNEDMESSAGES = "cannedmessages";
    public static final String EXTRA_CANNEDMESSAGES_TYPE = "cannedmessages_type";
    public static final String EXTRA_CONFIG = "config";
    public static final String EXTRA_CONNECT_FIRST_TIME = "connect_first_time";
    public static final String EXTRA_CONTACTS = "contacts";
    public static final String EXTRA_FIND_START = "find_start";
    public static final String EXTRA_FM_FREQUENCY = "fm_frequency";
    public static final String EXTRA_GPS_LOCATION = "gps_location";

    @Deprecated
    public static final String EXTRA_HEART_RATE_VALUE = "hr_value";
    public static final String EXTRA_INTERVAL_SECONDS = "interval_seconds";
    public static final String EXTRA_LED_COLOR = "led_color";
    public static final String EXTRA_LOYALTY_CARDS = "loyalty_cards";
    public static final String EXTRA_MUSIC_ALBUM = "music_album";
    public static final String EXTRA_MUSIC_ARTIST = "music_artist";
    public static final String EXTRA_MUSIC_DURATION = "music_duration";
    public static final String EXTRA_MUSIC_POSITION = "music_position";
    public static final String EXTRA_MUSIC_RATE = "music_rate";
    public static final String EXTRA_MUSIC_REPEAT = "music_repeat";
    public static final String EXTRA_MUSIC_SHUFFLE = "music_shuffle";
    public static final String EXTRA_MUSIC_STATE = "music_state";
    public static final String EXTRA_MUSIC_TRACK = "music_track";
    public static final String EXTRA_MUSIC_TRACKCOUNT = "music_trackcount";
    public static final String EXTRA_MUSIC_TRACKNR = "music_tracknr";
    public static final String EXTRA_NAVIGATION_DISTANCE_TO_TURN = "navigation_distance_to_turn";
    public static final String EXTRA_NAVIGATION_ETA = "navigation_eta";
    public static final String EXTRA_NAVIGATION_INSTRUCTION = "navigation_instruction";
    public static final String EXTRA_NAVIGATION_NEXT_ACTION = "navigation_next_action";
    public static final String EXTRA_NOTIFICATION_ACTIONS = "notification_actions";
    public static final String EXTRA_NOTIFICATION_BODY = "notification_body";
    public static final String EXTRA_NOTIFICATION_DNDSUPPRESSED = "notification_dndsuppressed";
    public static final String EXTRA_NOTIFICATION_FLAGS = "notification_flags";
    public static final String EXTRA_NOTIFICATION_ICONID = "notification_iconid";
    public static final String EXTRA_NOTIFICATION_ID = "notification_id";
    public static final String EXTRA_NOTIFICATION_KEY = "notification_key";
    public static final String EXTRA_NOTIFICATION_PEBBLE_COLOR = "notification_pebble_color";
    public static final String EXTRA_NOTIFICATION_PHONENUMBER = "notification_phonenumber";
    public static final String EXTRA_NOTIFICATION_SENDER = "notification_sender";
    public static final String EXTRA_NOTIFICATION_SOURCEAPPID = "notification_sourceappid";
    public static final String EXTRA_NOTIFICATION_SOURCENAME = "notification_sourcename";
    public static final String EXTRA_NOTIFICATION_SUBJECT = "notification_subject";
    public static final String EXTRA_NOTIFICATION_TITLE = "notification_title";
    public static final String EXTRA_NOTIFICATION_TYPE = "notification_type";
    public static final String EXTRA_PHONE_RINGER_MODE = "ringer_mode";
    public static final String EXTRA_PHONE_VOLUME = "phone_volume";
    public static final String EXTRA_REALTIME_SAMPLE = "realtime_sample";

    @Deprecated
    public static final String EXTRA_REALTIME_STEPS = "realtime_steps";
    public static final String EXTRA_RECORDED_DATA_TYPES = "data_types";
    public static final String EXTRA_REMINDERS = "reminders";
    public static final String EXTRA_RESET_FLAGS = "reset_flags";
    public static final String EXTRA_SLEEP_AS_ANDROID_ACTION = "sleepasandroid_action";
    public static final String EXTRA_TIMESTAMP = "timestamp";
    public static final String EXTRA_URI = "uri";
    public static final String EXTRA_VIBRATION_INTENSITY = "vibration_intensity";
    public static final String EXTRA_WEATHER = "weather";
    public static final String EXTRA_WORLD_CLOCKS = "world_clocks";
    public static final String PREFIX = "id.icapps.savera.devices";

    void connect();

    void connect(boolean z);

    void disconnect();

    DeviceService forDevice(GBDevice gBDevice);

    void quit();

    void requestDeviceInfo();
}
