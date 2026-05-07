package id.icapps.savera.service.devices.pebble;

import android.util.Base64;
import android.util.Pair;
import cyanogenmod.providers.DataUsageContract;
import id.icapps.savera.C1661R;
import id.icapps.savera.GBApplication;
import id.icapps.savera.activities.SettingsActivity;
import id.icapps.savera.deviceevents.GBDeviceEvent;
import id.icapps.savera.deviceevents.GBDeviceEventAppInfo;
import id.icapps.savera.deviceevents.GBDeviceEventAppManagement;
import id.icapps.savera.deviceevents.GBDeviceEventAppMessage;
import id.icapps.savera.deviceevents.GBDeviceEventCallControl;
import id.icapps.savera.deviceevents.GBDeviceEventMusicControl;
import id.icapps.savera.deviceevents.GBDeviceEventNotificationControl;
import id.icapps.savera.deviceevents.GBDeviceEventScreenshot;
import id.icapps.savera.deviceevents.GBDeviceEventSendBytes;
import id.icapps.savera.deviceevents.GBDeviceEventVersionInfo;
import id.icapps.savera.devices.hplus.HPlusConstants;
import id.icapps.savera.devices.huawei.HuaweiConstants;
import id.icapps.savera.devices.liveview.LiveviewConstants;
import id.icapps.savera.devices.pebble.PebbleCoordinator;
import id.icapps.savera.devices.zetime.ZeTimeConstants;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.impl.GBDeviceApp;
import id.icapps.savera.model.ActivityUser;
import id.icapps.savera.model.CalendarEventSpec;
import id.icapps.savera.model.CannedMessagesSpec;
import id.icapps.savera.model.NotificationSpec;
import id.icapps.savera.model.NotificationType;
import id.icapps.savera.model.Weather;
import id.icapps.savera.model.WeatherSpec;
import id.icapps.savera.service.serial.GBDeviceProtocol;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.SimpleTimeZone;
import java.util.UUID;
import org.apache.commons.lang3.StringUtils;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes8.dex */
public class PebbleProtocol extends GBDeviceProtocol {
    private static final byte APPLICATIONMESSAGE_ACK = -1;
    private static final byte APPLICATIONMESSAGE_NACK = Byte.MAX_VALUE;
    private static final byte APPLICATIONMESSAGE_PUSH = 1;
    private static final byte APPLICATIONMESSAGE_REQUEST = 2;
    private static final byte APPMANAGER_GETAPPBANKSTATUS = 1;
    private static final byte APPMANAGER_GETUUIDS = 5;
    private static final byte APPMANAGER_REFRESHAPP = 3;
    private static final byte APPMANAGER_REMOVEAPP = 2;
    private static final int APPMANAGER_RES_SUCCESS = 1;
    private static final byte APPRUNSTATE_START = 1;
    private static final byte APPRUNSTATE_STOP = 2;
    private static final byte BLOBDB_APP = 2;
    private static final byte BLOBDB_APPGLANCE = 11;
    private static final byte BLOBDB_APPSETTINGS = 9;
    private static final byte BLOBDB_CANNED_MESSAGES = 6;
    private static final byte BLOBDB_CLEAR = 5;
    private static final byte BLOBDB_DATABASEFULL = 7;
    private static final byte BLOBDB_DATASTALE = 8;
    private static final byte BLOBDB_DELETE = 4;
    private static final byte BLOBDB_GENERALFAILURE = 2;
    private static final byte BLOBDB_INSERT = 1;
    private static final byte BLOBDB_INVALIDDATA = 5;
    private static final byte BLOBDB_INVALIDDATABASEID = 4;
    private static final byte BLOBDB_INVALIDOPERATION = 3;
    private static final byte BLOBDB_KEYDOESNOTEXIST = 6;
    private static final byte BLOBDB_NOTIFICATION = 4;
    private static final byte BLOBDB_PIN = 1;
    private static final byte BLOBDB_PREFERENCES = 7;
    private static final byte BLOBDB_REMINDER = 3;
    private static final byte BLOBDB_SUCCESS = 1;
    private static final byte BLOBDB_WEATHER = 5;
    private static final byte DATALOG_ACK = -123;
    private static final byte DATALOG_CLOSE = 3;
    private static final byte DATALOG_NACK = -122;
    private static final byte DATALOG_OPENSESSION = 1;
    private static final byte DATALOG_REPORTSESSIONS = -124;
    private static final byte DATALOG_SENDDATA = 2;
    private static final byte DATALOG_TIMEOUT = 7;
    private static final short ENDPOINT_APP = 2004;
    private static final short ENDPOINT_APPFETCH = 6001;
    static final short ENDPOINT_APPLICATIONMESSAGE = 48;
    private static final short ENDPOINT_APPLOGS = 2006;
    private static final short ENDPOINT_APPMANAGER = 6000;
    private static final short ENDPOINT_APPREORDER = -21555;
    private static final short ENDPOINT_APPRUNSTATE = 52;
    private static final short ENDPOINT_AUDIOSTREAM = 10000;
    private static final short ENDPOINT_BLOBDB = -20005;
    private static final short ENDPOINT_DATALOG = 6778;
    private static final short ENDPOINT_EXTENSIBLENOTIFS = 3010;
    private static final short ENDPOINT_FCTREG = 5001;
    private static final short ENDPOINT_FIRMWAREVERSION = 16;
    private static final short ENDPOINT_LAUNCHER = 49;
    private static final short ENDPOINT_LOGDUMP = 2002;
    private static final short ENDPOINT_LOGS = 2000;
    private static final short ENDPOINT_MUSICCONTROL = 32;
    private static final short ENDPOINT_NOTIFICATION = 3000;
    private static final short ENDPOINT_NOTIFICATIONACTION = 11440;
    private static final short ENDPOINT_PHONECONTROL = 33;
    private static final short ENDPOINT_PHONEVERSION = 17;
    private static final short ENDPOINT_PING = 2001;
    private static final short ENDPOINT_PUTBYTES = -16657;
    private static final short ENDPOINT_RESET = 2003;
    private static final short ENDPOINT_RESOURCE = 4000;
    private static final short ENDPOINT_RUNKEEPER = 7000;
    private static final short ENDPOINT_SCREENSHOT = 8000;
    private static final short ENDPOINT_SYSREG = 5000;
    private static final short ENDPOINT_SYSTEMMESSAGE = 18;
    private static final short ENDPOINT_TIME = 11;
    private static final short ENDPOINT_VOICECONTROL = 11000;
    private static final byte FIRMWAREVERSION_GETVERSION = 0;
    private static final long GB_UUID_MASK = 5145208928029927168L;
    private static final byte LENGTH_UUID = 16;
    private static final byte MUSICCONTROL_GETNOWPLAYING = 8;
    private static final byte MUSICCONTROL_NEXT = 4;
    private static final byte MUSICCONTROL_PAUSE = 2;
    private static final byte MUSICCONTROL_PLAY = 3;
    private static final byte MUSICCONTROL_PLAYPAUSE = 1;
    private static final byte MUSICCONTROL_PREVIOUS = 5;
    private static final byte MUSICCONTROL_SETMUSICINFO = 16;
    private static final byte MUSICCONTROL_SETPLAYSTATE = 17;
    private static final byte MUSICCONTROL_STATE_FASTWORWARDING = 3;
    private static final byte MUSICCONTROL_STATE_PAUSED = 0;
    private static final byte MUSICCONTROL_STATE_PLAYING = 1;
    private static final byte MUSICCONTROL_STATE_REWINDING = 2;
    private static final byte MUSICCONTROL_STATE_UNKNOWN = 4;
    private static final byte MUSICCONTROL_VOLUMEDOWN = 7;
    private static final byte MUSICCONTROL_VOLUMEUP = 6;
    private static final byte NOTIFICATIONACTION_ACK = 0;
    private static final byte NOTIFICATIONACTION_INVOKE = 2;
    private static final byte NOTIFICATIONACTION_NACK = 1;
    private static final byte NOTIFICATIONACTION_RESPONSE = 17;
    private static final byte NOTIFICATION_EMAIL = 0;
    private static final byte NOTIFICATION_FACEBOOK = 3;
    private static final byte NOTIFICATION_SMS = 1;
    private static final byte NOTIFICATION_TWITTER = 2;
    private static final byte PHONECONTROL_ANSWER = 1;
    private static final byte PHONECONTROL_END = 9;
    private static final byte PHONECONTROL_GETSTATE = 3;
    private static final byte PHONECONTROL_HANGUP = 2;
    private static final byte PHONECONTROL_INCOMINGCALL = 4;
    private static final byte PHONECONTROL_MISSEDCALL = 6;
    private static final byte PHONECONTROL_OUTGOINGCALL = 5;
    private static final byte PHONECONTROL_RING = 7;
    private static final byte PHONECONTROL_START = 8;
    private static final byte PHONEVERSION_APPVERSION_MAGIC = 2;
    private static final byte PHONEVERSION_APPVERSION_MAJOR = 2;
    private static final byte PHONEVERSION_APPVERSION_MINOR = 3;
    private static final byte PHONEVERSION_APPVERSION_PATCH = 0;
    private static final int PHONEVERSION_REMOTE_CAPS_ACCEL = 512;
    private static final int PHONEVERSION_REMOTE_CAPS_BTLE = 128;
    private static final int PHONEVERSION_REMOTE_CAPS_COMPASS = 2048;
    private static final int PHONEVERSION_REMOTE_CAPS_GPS = 64;
    private static final int PHONEVERSION_REMOTE_CAPS_GYRO = 1024;
    private static final int PHONEVERSION_REMOTE_CAPS_REARCAMERA = 256;
    private static final int PHONEVERSION_REMOTE_CAPS_SMS = 32;
    private static final int PHONEVERSION_REMOTE_CAPS_TELEPHONY = 16;
    private static final byte PHONEVERSION_REMOTE_OS_ANDROID = 2;
    private static final byte PHONEVERSION_REMOTE_OS_IOS = 1;
    private static final byte PHONEVERSION_REMOTE_OS_LINUX = 4;
    private static final byte PHONEVERSION_REMOTE_OS_OSX = 3;
    private static final byte PHONEVERSION_REMOTE_OS_UNKNOWN = 0;
    private static final byte PHONEVERSION_REMOTE_OS_WINDOWS = 5;
    private static final byte PHONEVERSION_REQUEST = 0;
    private static final int PHONEVERSION_SESSION_CAPS_GAMMARAY = Integer.MIN_VALUE;
    private static final byte PING_PING = 0;
    private static final byte PING_PONG = 1;
    private static final byte PUTBYTES_ABORT = 4;
    private static final byte PUTBYTES_COMMIT = 3;
    private static final byte PUTBYTES_COMPLETE = 5;
    private static final byte PUTBYTES_INIT = 1;
    private static final byte PUTBYTES_SEND = 2;
    public static final byte PUTBYTES_TYPE_BINARY = 5;
    public static final byte PUTBYTES_TYPE_FILE = 6;
    public static final byte PUTBYTES_TYPE_FIRMWARE = 1;
    public static final byte PUTBYTES_TYPE_RECOVERY = 2;
    public static final byte PUTBYTES_TYPE_RESOURCES = 4;
    public static final byte PUTBYTES_TYPE_SYSRESOURCES = 3;
    public static final byte PUTBYTES_TYPE_WORKER = 7;
    private static final byte RESET_REBOOT = 0;
    private static final byte SCREENSHOT_TAKE = 0;
    private static final byte SYSTEMMESSAGE_FIRMWARECOMPLETE = 2;
    private static final byte SYSTEMMESSAGE_FIRMWAREFAIL = 3;
    private static final byte SYSTEMMESSAGE_FIRMWARESTART = 1;
    private static final byte SYSTEMMESSAGE_FIRMWARE_OUTOFDATE = 5;
    private static final byte SYSTEMMESSAGE_FIRMWARE_UPTODATE = 4;
    private static final byte SYSTEMMESSAGE_NEWFIRMWAREAVAILABLE = 0;
    private static final byte SYSTEMMESSAGE_STARTRECONNECTING = 7;
    private static final byte SYSTEMMESSAGE_STOPRECONNECTING = 6;
    private static final byte TIME_GETTIME = 0;
    private static final byte TIME_SETTIME = 2;
    private static final byte TIME_SETTIME_UTC = 3;
    static final byte TYPE_BYTEARRAY = 0;
    private static final byte TYPE_CSTRING = 1;
    static final byte TYPE_INT = 3;
    static final byte TYPE_UINT = 2;
    private final short LENGTH_PREFIX;
    private UUID currentRunningApp;
    private Integer[] idLookup;
    byte last_id;
    boolean mAlwaysACKPebbleKit;
    private final Map<UUID, AppMessageHandler> mAppMessageHandlers;
    private final HashMap<Byte, DatalogSession> mDatalogSessions;
    boolean mEnablePebbleKit;
    private boolean mForceProtocol;
    int mFwMajor;
    private int mScreenshotRemaining;
    private byte screenshotBpp;
    private byte[] screenshotClut;
    private byte[] screenshotData;
    private int screenshotHeight;
    private int screenshotWidth;
    private final ArrayList<UUID> tmpUUIDS;
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) PebbleProtocol.class);
    private static final String[] hwRevisions = {"silk_bb2", "robert_bb", "silk_bb", "spalding_bb2", "snowy_bb2", "snowy_bb", "bb2", "bb", "unknown", "ev1", "ev2", "ev2_3", "ev2_4", "v1_5", "v2_0", "snowy_evt2", "snowy_dvt", "spalding_dvt", "snowy_s3", "spalding", "silk_evt", "robert_evt", "silk"};
    private static final Random mRandom = new Random();
    private static final byte[] clut_pebble = {0, 0, 0, 0, -1, -1, -1, 0};
    private static final byte[] clut_pebbletime = {0, 0, 0, 0, ZeTimeConstants.CMD_DELETE_SLEEP_DATA, 0, 0, 0, -86, 0, 0, 0, -1, 0, 0, 0, 0, ZeTimeConstants.CMD_DELETE_SLEEP_DATA, 0, 0, ZeTimeConstants.CMD_DELETE_SLEEP_DATA, ZeTimeConstants.CMD_DELETE_SLEEP_DATA, 0, 0, -86, ZeTimeConstants.CMD_DELETE_SLEEP_DATA, 0, 0, -1, ZeTimeConstants.CMD_DELETE_SLEEP_DATA, 0, 0, 0, -86, 0, 0, ZeTimeConstants.CMD_DELETE_SLEEP_DATA, -86, 0, 0, -86, -86, 0, 0, -1, -86, 0, 0, 0, -1, 0, 0, ZeTimeConstants.CMD_DELETE_SLEEP_DATA, -1, 0, 0, -86, -1, 0, 0, -1, -1, 0, 0, 0, 0, ZeTimeConstants.CMD_DELETE_SLEEP_DATA, 0, ZeTimeConstants.CMD_DELETE_SLEEP_DATA, 0, ZeTimeConstants.CMD_DELETE_SLEEP_DATA, 0, -86, 0, ZeTimeConstants.CMD_DELETE_SLEEP_DATA, 0, -1, 0, ZeTimeConstants.CMD_DELETE_SLEEP_DATA, 0, 0, ZeTimeConstants.CMD_DELETE_SLEEP_DATA, ZeTimeConstants.CMD_DELETE_SLEEP_DATA, 0, ZeTimeConstants.CMD_DELETE_SLEEP_DATA, ZeTimeConstants.CMD_DELETE_SLEEP_DATA, ZeTimeConstants.CMD_DELETE_SLEEP_DATA, 0, -86, ZeTimeConstants.CMD_DELETE_SLEEP_DATA, ZeTimeConstants.CMD_DELETE_SLEEP_DATA, 0, -1, ZeTimeConstants.CMD_DELETE_SLEEP_DATA, ZeTimeConstants.CMD_DELETE_SLEEP_DATA, 0, 0, -86, ZeTimeConstants.CMD_DELETE_SLEEP_DATA, 0, ZeTimeConstants.CMD_DELETE_SLEEP_DATA, -86, ZeTimeConstants.CMD_DELETE_SLEEP_DATA, 0, -86, -86, ZeTimeConstants.CMD_DELETE_SLEEP_DATA, 0, -1, -86, ZeTimeConstants.CMD_DELETE_SLEEP_DATA, 0, 0, -1, ZeTimeConstants.CMD_DELETE_SLEEP_DATA, 0, ZeTimeConstants.CMD_DELETE_SLEEP_DATA, -1, ZeTimeConstants.CMD_DELETE_SLEEP_DATA, 0, -86, -1, ZeTimeConstants.CMD_DELETE_SLEEP_DATA, 0, -1, -1, ZeTimeConstants.CMD_DELETE_SLEEP_DATA, 0, 0, 0, -86, 0, ZeTimeConstants.CMD_DELETE_SLEEP_DATA, 0, -86, 0, -86, 0, -86, 0, -1, 0, -86, 0, 0, ZeTimeConstants.CMD_DELETE_SLEEP_DATA, -86, 0, ZeTimeConstants.CMD_DELETE_SLEEP_DATA, ZeTimeConstants.CMD_DELETE_SLEEP_DATA, -86, 0, -86, ZeTimeConstants.CMD_DELETE_SLEEP_DATA, -86, 0, -1, ZeTimeConstants.CMD_DELETE_SLEEP_DATA, -86, 0, 0, -86, -86, 0, ZeTimeConstants.CMD_DELETE_SLEEP_DATA, -86, -86, 0, -86, -86, -86, 0, -1, -86, -86, 0, 0, -1, -86, 0, ZeTimeConstants.CMD_DELETE_SLEEP_DATA, -1, -86, 0, -86, -1, -86, 0, -1, -1, -86, 0, 0, 0, -1, 0, ZeTimeConstants.CMD_DELETE_SLEEP_DATA, 0, -1, 0, -86, 0, -1, 0, -1, 0, -1, 0, 0, ZeTimeConstants.CMD_DELETE_SLEEP_DATA, -1, 0, ZeTimeConstants.CMD_DELETE_SLEEP_DATA, ZeTimeConstants.CMD_DELETE_SLEEP_DATA, -1, 0, -86, ZeTimeConstants.CMD_DELETE_SLEEP_DATA, -1, 0, -1, ZeTimeConstants.CMD_DELETE_SLEEP_DATA, -1, 0, 0, -86, -1, 0, ZeTimeConstants.CMD_DELETE_SLEEP_DATA, -86, -1, 0, -86, -86, -1, 0, -1, -86, -1, 0, 0, -1, -1, 0, ZeTimeConstants.CMD_DELETE_SLEEP_DATA, -1, -1, 0, -86, -1, -1, 0, -1, -1, -1, 0};
    public static final UUID UUID_PEBBLE_HEALTH = UUID.fromString("36d8c6ed-4c83-4fa1-a9e2-8f12dc941f8c");
    public static final UUID UUID_WORKOUT = UUID.fromString("fef82c82-7176-4e22-88de-35a3fc18d43f");
    public static final UUID UUID_WEATHER = UUID.fromString("61b22bc8-1e29-460d-a236-3fe409a439ff");
    public static final UUID UUID_NOTIFICATIONS = UUID.fromString("b2cae818-10f8-46df-ad2b-98ad2254a3c1");
    private static final UUID UUID_GBPEBBLE = UUID.fromString("61476764-7465-7262-6469-656775527a6c");
    private static final UUID UUID_MORPHEUZ = UUID.fromString("5be44f1d-d262-4ea6-aa30-ddbec1e3cab2");
    private static final UUID UUID_MISFIT = UUID.fromString("0b73b76a-cd65-4dc2-9585-aaa213320858");
    private static final UUID UUID_PEBBLE_TIMESTYLE = UUID.fromString("4368ffa4-f0fb-4823-90be-f754b076bdaa");
    private static final UUID UUID_PEBSTYLE = UUID.fromString("da05e84d-e2a2-4020-a2dc-9cdcf265fcdd");
    private static final UUID UUID_MARIOTIME = UUID.fromString("43caa750-2896-4f46-94dc-1adbd4bc1ff3");
    private static final UUID UUID_HELTHIFY = UUID.fromString("7ee97b2c-95e8-4720-b94e-70fccd905d98");
    private static final UUID UUID_TREKVOLLE = UUID.fromString("2da02267-7a19-4e49-9ed1-439d25db14e4");
    private static final UUID UUID_SQUARE = UUID.fromString("cb332373-4ee5-4c5c-8912-4f62af2d756c");
    private static final UUID UUID_ZALEWSZCZAK_CROWEX = UUID.fromString("a88b3151-2426-43c6-b1d0-9b288b3ec47e");
    private static final UUID UUID_ZALEWSZCZAK_FANCY = UUID.fromString("014e17bf-5878-4781-8be1-8ef998cee1ba");
    private static final UUID UUID_ZALEWSZCZAK_TALLY = UUID.fromString("abb51965-52e2-440a-b93c-843eeacb697d");
    private static final UUID UUID_OBSIDIAN = UUID.fromString("ef42caba-0c65-4879-ab23-edd2bde68824");
    private static final UUID UUID_SIMPLY_LIGHT = UUID.fromString("04a6e68a-42d6-4738-87b2-1c80a994dee4");
    private static final UUID UUID_M7S = UUID.fromString("03adc57a-569b-4669-9a80-b505eaea314d");
    private static final UUID UUID_YWEATHER = UUID.fromString("35a28a4d-0c9f-408f-9c6d-551e65f03186");
    private static final UUID UUID_REALWEATHER = UUID.fromString("1f0b0701-cc8f-47ec-86e7-7181397f9a52");
    private static final UUID UUID_ZERO = new UUID(0, 0);
    private static final UUID UUID_LOCATION = UUID.fromString("2c7e6a86-51e5-4ddd-b606-db43d1e4ad28");

    public PebbleProtocol(GBDevice device) {
        super(device);
        this.LENGTH_PREFIX = (short) 4;
        this.mFwMajor = 3;
        this.mEnablePebbleKit = false;
        this.mAlwaysACKPebbleKit = false;
        this.mForceProtocol = false;
        this.screenshotData = null;
        this.mScreenshotRemaining = -1;
        this.last_id = (byte) -1;
        this.tmpUUIDS = new ArrayList<>();
        this.mAppMessageHandlers = new HashMap();
        this.currentRunningApp = UUID_ZERO;
        this.mDatalogSessions = new HashMap<>();
        this.idLookup = new Integer[256];
        this.mAppMessageHandlers.put(UUID_MORPHEUZ, new AppMessageHandlerMorpheuz(UUID_MORPHEUZ, this));
        this.mAppMessageHandlers.put(UUID_MISFIT, new AppMessageHandlerMisfit(UUID_MISFIT, this));
        if (!((PebbleCoordinator) device.getDeviceCoordinator()).isBackgroundJsEnabled(device)) {
            this.mAppMessageHandlers.put(UUID_PEBBLE_TIMESTYLE, new AppMessageHandlerTimeStylePebble(UUID_PEBBLE_TIMESTYLE, this));
            this.mAppMessageHandlers.put(UUID_PEBSTYLE, new AppMessageHandlerPebStyle(UUID_PEBSTYLE, this));
            this.mAppMessageHandlers.put(UUID_MARIOTIME, new AppMessageHandlerMarioTime(UUID_MARIOTIME, this));
            this.mAppMessageHandlers.put(UUID_HELTHIFY, new AppMessageHandlerHealthify(UUID_HELTHIFY, this));
            this.mAppMessageHandlers.put(UUID_TREKVOLLE, new AppMessageHandlerTrekVolle(UUID_TREKVOLLE, this));
            this.mAppMessageHandlers.put(UUID_SQUARE, new AppMessageHandlerSquare(UUID_SQUARE, this));
            this.mAppMessageHandlers.put(UUID_ZALEWSZCZAK_CROWEX, new AppMessageHandlerZalewszczak(UUID_ZALEWSZCZAK_CROWEX, this));
            this.mAppMessageHandlers.put(UUID_ZALEWSZCZAK_FANCY, new AppMessageHandlerZalewszczak(UUID_ZALEWSZCZAK_FANCY, this));
            this.mAppMessageHandlers.put(UUID_ZALEWSZCZAK_TALLY, new AppMessageHandlerZalewszczak(UUID_ZALEWSZCZAK_TALLY, this));
            this.mAppMessageHandlers.put(UUID_OBSIDIAN, new AppMessageHandlerObsidian(UUID_OBSIDIAN, this));
            this.mAppMessageHandlers.put(UUID_GBPEBBLE, new AppMessageHandlerGBPebble(UUID_GBPEBBLE, this));
            this.mAppMessageHandlers.put(UUID_SIMPLY_LIGHT, new AppMessageHandlerSimplyLight(UUID_SIMPLY_LIGHT, this));
            this.mAppMessageHandlers.put(UUID_M7S, new AppMessageHandlerM7S(UUID_M7S, this));
            this.mAppMessageHandlers.put(UUID_YWEATHER, new AppMessageHandlerRealWeather(UUID_YWEATHER, this));
            this.mAppMessageHandlers.put(UUID_REALWEATHER, new AppMessageHandlerRealWeather(UUID_REALWEATHER, this));
        }
    }

    private byte[] encodeSimpleMessage(short endpoint, byte command) {
        ByteBuffer buf = ByteBuffer.allocate(5);
        buf.order(ByteOrder.BIG_ENDIAN);
        buf.putShort((short) 1);
        buf.putShort(endpoint);
        buf.put(command);
        return buf.array();
    }

    private byte[] encodeMessage(short endpoint, byte type, int cookie, String[] parts) {
        int length = 5;
        if (parts != null) {
            for (String s : parts) {
                if (s == null || s.equals("")) {
                    length++;
                } else {
                    length += s.getBytes().length + 1;
                }
            }
        }
        if (endpoint == 33) {
            length += 4;
        }
        ByteBuffer buf = ByteBuffer.allocate(length);
        buf.order(ByteOrder.BIG_ENDIAN);
        buf.putShort((short) (length - 4));
        buf.putShort(endpoint);
        buf.put(type);
        if (endpoint == 33) {
            buf.putInt(cookie);
        }
        if (parts != null) {
            for (String s2 : parts) {
                if (s2 == null || s2.equals("")) {
                    buf.put((byte) 0);
                } else {
                    int partlength = s2.getBytes().length;
                    if (partlength > 255) {
                        partlength = 255;
                    }
                    buf.put((byte) partlength);
                    buf.put(s2.getBytes(), 0, partlength);
                }
            }
        }
        return buf.array();
    }

    @Override // id.icapps.savera.service.serial.GBDeviceProtocol
    public byte[] encodeNotification(NotificationSpec notificationSpec) {
        String title;
        int id2 = notificationSpec.getId() != -1 ? notificationSpec.getId() : mRandom.nextInt();
        String subtitle = null;
        if (notificationSpec.sender != null) {
            String title2 = notificationSpec.sender;
            subtitle = notificationSpec.subject;
            title = title2;
        } else {
            String title3 = notificationSpec.title;
            title = title3;
        }
        long ts = System.currentTimeMillis();
        if (this.mFwMajor < 3) {
            ts += SimpleTimeZone.getDefault().getOffset(ts);
        }
        long ts2 = ts / 1000;
        if (this.mFwMajor >= 3 || this.mForceProtocol || notificationSpec.type != NotificationType.GENERIC_EMAIL) {
            return encodeNotification(id2, (int) (4294967295L & ts2), title, subtitle, notificationSpec.body, notificationSpec.type, notificationSpec.pebbleColor, notificationSpec.cannedReplies, notificationSpec.attachedActions);
        }
        String[] parts = {title, notificationSpec.body, String.valueOf(ts2), subtitle};
        return encodeMessage(ENDPOINT_NOTIFICATION, (byte) 0, 0, parts);
    }

    @Override // id.icapps.savera.service.serial.GBDeviceProtocol
    public byte[] encodeDeleteNotification(int id2) {
        return encodeBlobdb(new UUID(GB_UUID_MASK, id2), (byte) 4, (byte) 4, null);
    }

    @Override // id.icapps.savera.service.serial.GBDeviceProtocol
    public byte[] encodeAddCalendarEvent(CalendarEventSpec calendarEventSpec) {
        int iconId;
        long id2 = calendarEventSpec.f609id != -1 ? calendarEventSpec.f609id : mRandom.nextLong();
        ArrayList<Pair<Integer, Object>> attributes = new ArrayList<>();
        attributes.add(new Pair<>(1, calendarEventSpec.title));
        switch (calendarEventSpec.type) {
            case 1:
                iconId = 84;
                break;
            case 2:
                iconId = 85;
                break;
            default:
                attributes.add(new Pair<>(3, calendarEventSpec.description));
                attributes.add(new Pair<>(11, calendarEventSpec.location));
                iconId = 21;
                break;
        }
        return encodeTimelinePin(new UUID(calendarEventSpec.type | GB_UUID_MASK, id2), calendarEventSpec.timestamp, (short) (calendarEventSpec.durationInSeconds / 60), iconId, attributes);
    }

    @Override // id.icapps.savera.service.serial.GBDeviceProtocol
    public byte[] encodeDeleteCalendarEvent(byte type, long id2) {
        return encodeBlobdb(new UUID(GB_UUID_MASK | type, id2), (byte) 4, (byte) 1, null);
    }

    @Override // id.icapps.savera.service.serial.GBDeviceProtocol
    public byte[] encodeSetTime() {
        ByteBuffer buf;
        long ts = System.currentTimeMillis();
        long ts_offset = SimpleTimeZone.getDefault().getOffset(ts);
        if (this.mFwMajor >= 3) {
            String timezone = SimpleTimeZone.getDefault().getID();
            short length = (short) (timezone.getBytes().length + 5 + 3);
            buf = ByteBuffer.allocate(length + 4);
            buf.order(ByteOrder.BIG_ENDIAN);
            buf.putShort(length);
            buf.putShort((short) 11);
            buf.put((byte) 3);
            buf.putInt((int) (ts / 1000));
            buf.putShort((short) (ts_offset / 60000));
            buf.put((byte) timezone.getBytes().length);
            buf.put(timezone.getBytes());
            LOG.info(timezone);
        } else {
            buf = ByteBuffer.allocate(9);
            buf.order(ByteOrder.BIG_ENDIAN);
            buf.putShort((short) 5);
            buf.putShort((short) 11);
            buf.put((byte) 2);
            buf.putInt((int) ((ts + ts_offset) / 1000));
        }
        return buf.array();
    }

    @Override // id.icapps.savera.service.serial.GBDeviceProtocol
    public byte[] encodeFindDevice(boolean start) {
        return encodeSetCallState("Where are you?", GBApplication.DATABASE_NAME, start ? 2 : 6);
    }

    private byte[] encodeBlobdb(Object key, byte command, byte db, byte[] blob) {
        int key_length;
        if (key instanceof UUID) {
            key_length = 16;
        } else if (key instanceof String) {
            key_length = ((String) key).getBytes().length;
        } else {
            LOG.warn("unknown key type");
            return null;
        }
        if (key_length > 255) {
            LOG.warn("key is too long");
            return null;
        }
        int length = 5 + key_length;
        if (blob != null) {
            length += blob.length + 2;
        }
        ByteBuffer buf = ByteBuffer.allocate(length + 4);
        buf.order(ByteOrder.BIG_ENDIAN);
        buf.putShort((short) length);
        buf.putShort(ENDPOINT_BLOBDB);
        buf.order(ByteOrder.LITTLE_ENDIAN);
        buf.put(command);
        buf.putShort((short) mRandom.nextInt());
        buf.put(db);
        buf.put((byte) key_length);
        if (key instanceof UUID) {
            UUID uuid = (UUID) key;
            buf.order(ByteOrder.BIG_ENDIAN);
            buf.putLong(uuid.getMostSignificantBits());
            buf.putLong(uuid.getLeastSignificantBits());
            buf.order(ByteOrder.LITTLE_ENDIAN);
        } else {
            buf.put(((String) key).getBytes());
        }
        if (blob != null) {
            buf.putShort((short) blob.length);
            buf.put(blob);
        }
        return buf.array();
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public byte[] encodeActivateHealth(boolean activate) {
        byte[] blob;
        if (activate) {
            ByteBuffer buf = ByteBuffer.allocate(9);
            buf.order(ByteOrder.LITTLE_ENDIAN);
            ActivityUser activityUser = new ActivityUser();
            int heightMm = activityUser.getHeightCm() * 10;
            buf.putShort((short) heightMm);
            int weigthDag = activityUser.getWeightKg() * 100;
            buf.putShort((short) weigthDag);
            buf.put((byte) 1);
            buf.put((byte) 0);
            buf.put((byte) 0);
            buf.put((byte) activityUser.getAge());
            buf.put((byte) activityUser.getGender());
            blob = buf.array();
        } else {
            blob = new byte[]{0, 0, 0, 0, 0, 0, 0, 0, 0};
        }
        return encodeBlobdb("activityPreferences", (byte) 1, (byte) 7, blob);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public byte[] encodeSetSaneDistanceUnit(boolean sane) {
        byte value;
        if (sane) {
            value = 0;
        } else {
            value = 1;
        }
        return encodeBlobdb("unitsDistance", (byte) 1, (byte) 7, new byte[]{value});
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public byte[] encodeActivateHRM(boolean activate) {
        byte[] bArr = new byte[1];
        if (activate) {
            bArr[0] = 1;
        } else {
            bArr[0] = 0;
        }
        return encodeBlobdb("hrmPreferences", (byte) 1, (byte) 7, bArr);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public byte[] encodeActivateWeather(boolean activate) {
        if (!activate) {
            return encodeBlobdb("weatherApp", (byte) 4, (byte) 9, null);
        }
        ByteBuffer buf = ByteBuffer.allocate(97);
        buf.put((byte) 1);
        buf.order(ByteOrder.BIG_ENDIAN);
        buf.putLong(UUID_LOCATION.getMostSignificantBits());
        buf.putLong(UUID_LOCATION.getLeastSignificantBits());
        buf.put(new byte[44]);
        return encodeBlobdb("weatherApp", (byte) 1, (byte) 9, buf.array());
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public byte[] encodeReportDataLogSessions() {
        return encodeSimpleMessage(ENDPOINT_DATALOG, (byte) -124);
    }

    private byte[] encodeBlobDBClear(byte database) {
        ByteBuffer buf = ByteBuffer.allocate(8);
        buf.order(ByteOrder.BIG_ENDIAN);
        buf.putShort((short) 4);
        buf.putShort(ENDPOINT_BLOBDB);
        buf.order(ByteOrder.LITTLE_ENDIAN);
        buf.put((byte) 5);
        buf.putShort((short) mRandom.nextInt());
        buf.put(database);
        return buf.array();
    }

    private byte[] encodeTimelinePin(UUID uuid, int timestamp, short duration, int icon_id, List<Pair<Integer, Object>> attributes) {
        byte layout_id = 1;
        if (icon_id == 21) {
            layout_id = 2;
        }
        int icon_id2 = icon_id | Integer.MIN_VALUE;
        byte attributes_count = 1;
        int attributes_length = 7;
        for (Pair<Integer, Object> pair : attributes) {
            if (pair.first != null && pair.second != null) {
                attributes_count = (byte) (attributes_count + 1);
                if (pair.second instanceof Integer) {
                    attributes_length += 7;
                } else if (pair.second instanceof Byte) {
                    attributes_length += 4;
                } else if (pair.second instanceof String) {
                    attributes_length += ((String) pair.second).getBytes().length + 3;
                } else if (pair.second instanceof byte[]) {
                    attributes_length += ((byte[]) pair.second).length + 3;
                } else {
                    LOG.warn("unsupported type for timeline attributes: " + pair.second.getClass().toString());
                }
            }
        }
        int pin_length = attributes_length + 46;
        ByteBuffer buf = ByteBuffer.allocate(pin_length);
        buf.order(ByteOrder.BIG_ENDIAN);
        buf.putLong(uuid.getMostSignificantBits());
        buf.putLong(uuid.getLeastSignificantBits());
        buf.putLong(0L);
        buf.putLong(0L);
        buf.order(ByteOrder.LITTLE_ENDIAN);
        buf.putInt(timestamp);
        buf.putShort(duration);
        buf.put((byte) 2);
        buf.putShort((short) 1);
        buf.put(layout_id);
        buf.putShort((short) attributes_length);
        buf.put(attributes_count);
        buf.put((byte) 0);
        buf.put((byte) 4);
        buf.putShort((short) 4);
        buf.putInt(icon_id2);
        for (Pair<Integer, Object> pair2 : attributes) {
            if (pair2.first != null && pair2.second != null) {
                buf.put(((Integer) pair2.first).byteValue());
                if (pair2.second instanceof Integer) {
                    buf.putShort((short) 4);
                    buf.putInt(((Integer) pair2.second).intValue());
                } else if (pair2.second instanceof Byte) {
                    buf.putShort((short) 1);
                    buf.put(((Byte) pair2.second).byteValue());
                } else if (pair2.second instanceof String) {
                    buf.putShort((short) ((String) pair2.second).getBytes().length);
                    buf.put(((String) pair2.second).getBytes());
                } else if (pair2.second instanceof byte[]) {
                    buf.putShort((short) ((byte[]) pair2.second).length);
                    buf.put((byte[]) pair2.second);
                }
            }
        }
        return encodeBlobdb(uuid, (byte) 1, (byte) 1, buf.array());
    }

    /* JADX WARN: Removed duplicated region for block: B:106:0x027a  */
    /* JADX WARN: Removed duplicated region for block: B:95:0x0249  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    private byte[] encodeNotification(int r28, int r29, java.lang.String r30, java.lang.String r31, java.lang.String r32, id.icapps.savera.model.NotificationType r33, byte r34, java.lang.String[] r35, java.util.ArrayList<id.icapps.savera.model.NotificationSpec.Action> r36) {
        /*
            Method dump skipped, instructions count: 688
            To view this dump add '--comments-level debug' option
        */
        throw new UnsupportedOperationException("Method not decompiled: id.icapps.savera.service.devices.pebble.PebbleProtocol.encodeNotification(int, int, java.lang.String, java.lang.String, java.lang.String, id.icapps.savera.model.NotificationType, byte, java.lang.String[], java.util.ArrayList):byte[]");
    }

    private byte[] encodeActionResponse2x(int id2, byte actionId, int iconId, String caption) {
        short length = (short) (caption.getBytes().length + 18);
        ByteBuffer buf = ByteBuffer.allocate(length + 4);
        buf.order(ByteOrder.BIG_ENDIAN);
        buf.putShort(length);
        buf.putShort(ENDPOINT_EXTENSIBLENOTIFS);
        buf.order(ByteOrder.LITTLE_ENDIAN);
        buf.put((byte) 17);
        buf.putInt(id2);
        buf.put(actionId);
        buf.put((byte) 0);
        buf.put((byte) 2);
        buf.put((byte) 6);
        buf.putShort((short) 4);
        buf.putInt(iconId);
        buf.put((byte) 2);
        buf.putShort((short) caption.getBytes().length);
        buf.put(caption.getBytes());
        return buf.array();
    }

    private byte[] encodeWeatherPin(int timestamp, String title, String subtitle, String body, String location, int iconId) {
        short ACTION_LENGTH_MIN;
        String[] parts;
        short NOTIFICATION_PIN_LENGTH = 46;
        short ACTION_LENGTH_MIN2 = 6;
        String[] parts2 = {title, subtitle, body, location, "test", "test"};
        short actions_length = (short) ((1 * 6) + "Remove".getBytes().length);
        byte attributes_count = 3;
        short attributes_length = (short) (actions_length + 21);
        int i = 0;
        for (String s : parts2) {
            if (s != null && !s.equals("")) {
                attributes_count = (byte) (attributes_count + 1);
                attributes_length = (short) (((short) (s.getBytes().length + 3)) + attributes_length);
            }
        }
        UUID uuid = UUID.fromString("61b22bc8-1e29-460d-a236-3fe409a43901");
        short pin_length = (short) (attributes_length + 46);
        ByteBuffer buf = ByteBuffer.allocate(pin_length);
        buf.order(ByteOrder.BIG_ENDIAN);
        buf.putLong(uuid.getMostSignificantBits());
        buf.putLong(uuid.getLeastSignificantBits());
        buf.putLong(uuid.getMostSignificantBits());
        buf.putLong(uuid.getLeastSignificantBits() | 255);
        buf.order(ByteOrder.LITTLE_ENDIAN);
        buf.putInt(timestamp);
        buf.putShort((short) 0);
        buf.put((byte) 2);
        buf.putShort((short) 1);
        buf.put((byte) 6);
        buf.putShort(attributes_length);
        buf.put(attributes_count);
        buf.put((byte) 1);
        byte attribute_id = 0;
        int length = parts2.length;
        while (i < length) {
            String s2 = parts2[i];
            short NOTIFICATION_PIN_LENGTH2 = NOTIFICATION_PIN_LENGTH;
            byte attribute_id2 = (byte) (attribute_id + 1);
            if (s2 == null) {
                attribute_id = attribute_id2;
                ACTION_LENGTH_MIN = ACTION_LENGTH_MIN2;
                parts = parts2;
            } else if (s2.equals("")) {
                attribute_id = attribute_id2;
                ACTION_LENGTH_MIN = ACTION_LENGTH_MIN2;
                parts = parts2;
            } else {
                ACTION_LENGTH_MIN = ACTION_LENGTH_MIN2;
                int partlength = s2.getBytes().length;
                parts = parts2;
                if (partlength > 512) {
                    partlength = 512;
                }
                if (attribute_id2 == 4) {
                    buf.put((byte) 11);
                } else if (attribute_id2 == 5) {
                    buf.put((byte) 25);
                } else if (attribute_id2 == 6) {
                    buf.put((byte) 26);
                } else {
                    buf.put(attribute_id2);
                }
                buf.putShort((short) partlength);
                attribute_id = attribute_id2;
                buf.put(s2.getBytes(), 0, partlength);
            }
            i++;
            NOTIFICATION_PIN_LENGTH = NOTIFICATION_PIN_LENGTH2;
            ACTION_LENGTH_MIN2 = ACTION_LENGTH_MIN;
            parts2 = parts;
        }
        buf.put((byte) 4);
        buf.putShort((short) 4);
        buf.putInt(iconId | Integer.MIN_VALUE);
        buf.put((byte) 6);
        buf.putShort((short) 4);
        buf.putInt(iconId | Integer.MIN_VALUE);
        buf.put((byte) 14);
        buf.putShort((short) 4);
        buf.putInt(timestamp);
        buf.put(HPlusConstants.INCOMING_CALL_STATE_DISABLED_THRESHOLD);
        buf.put((byte) 9);
        buf.put((byte) 1);
        buf.put((byte) 1);
        buf.putShort((short) "Remove".getBytes().length);
        buf.put("Remove".getBytes());
        return encodeBlobdb(uuid, (byte) 1, (byte) 1, buf.array());
    }

    @Override // id.icapps.savera.service.serial.GBDeviceProtocol
    public byte[] encodeSendWeather(WeatherSpec weatherSpec) {
        byte[] forecastProtocol = null;
        byte[] watchfaceProtocol = null;
        int length = 0;
        if (this.mFwMajor >= 4) {
            forecastProtocol = encodeWeatherForecast(weatherSpec);
            length = 0 + forecastProtocol.length;
        }
        AppMessageHandler handler = this.mAppMessageHandlers.get(this.currentRunningApp);
        if (handler != null && (watchfaceProtocol = handler.encodeUpdateWeather(weatherSpec)) != null) {
            length += watchfaceProtocol.length;
        }
        ByteBuffer buf = ByteBuffer.allocate(length);
        if (forecastProtocol != null) {
            buf.put(forecastProtocol);
        }
        if (watchfaceProtocol != null) {
            buf.put(watchfaceProtocol);
        }
        return buf.array();
    }

    private byte[] encodeWeatherForecast(WeatherSpec weatherSpec) {
        short currentTemp;
        short todayMax;
        short currentTemp2 = (short) (weatherSpec.currentTemp - 273);
        short todayMax2 = (short) (weatherSpec.todayMaxTemp - 273);
        short todayMin = (short) (weatherSpec.todayMinTemp - 273);
        short tomorrowMax = 0;
        short tomorrowMin = 0;
        int tomorrowConditionCode = 0;
        int i = 0;
        if (weatherSpec.forecasts.size() > 0) {
            WeatherSpec.Daily tomorrow = weatherSpec.forecasts.get(0);
            tomorrowMax = (short) (tomorrow.maxTemp - 273);
            tomorrowMin = (short) (tomorrow.minTemp - 273);
            tomorrowConditionCode = tomorrow.conditionCode;
        }
        String units = GBApplication.getPrefs().getString(SettingsActivity.PREF_MEASUREMENT_SYSTEM, GBApplication.getContext().getString(C1661R.string.p_unit_metric));
        if (units.equals(GBApplication.getContext().getString(C1661R.string.p_unit_imperial))) {
            currentTemp2 = (short) ((currentTemp2 * 1.8f) + 32.0f);
            todayMax2 = (short) ((todayMax2 * 1.8f) + 32.0f);
            todayMin = (short) ((todayMin * 1.8f) + 32.0f);
            tomorrowMax = (short) ((tomorrowMax * 1.8f) + 32.0f);
            tomorrowMin = (short) ((tomorrowMin * 1.8f) + 32.0f);
        }
        String[] parts = {weatherSpec.location, weatherSpec.currentCondition};
        short attributes_length = 0;
        for (String s : parts) {
            if (s != null && !s.equals("")) {
                attributes_length = (short) (((short) (s.getBytes().length + 2)) + attributes_length);
            }
        }
        short pin_length = (short) (attributes_length + 20);
        ByteBuffer buf = ByteBuffer.allocate(pin_length);
        buf.order(ByteOrder.LITTLE_ENDIAN);
        buf.put((byte) 3);
        buf.putShort(currentTemp2);
        buf.put(Weather.mapToPebbleCondition(weatherSpec.currentConditionCode));
        buf.putShort(todayMax2);
        buf.putShort(todayMin);
        buf.put(Weather.mapToPebbleCondition(tomorrowConditionCode));
        buf.putShort(tomorrowMax);
        buf.putShort(tomorrowMin);
        buf.putInt(weatherSpec.timestamp);
        buf.put((byte) 0);
        buf.putShort(attributes_length);
        int length = parts.length;
        while (i < length) {
            String s2 = parts[i];
            if (s2 == null) {
                currentTemp = currentTemp2;
                todayMax = todayMax2;
            } else if (s2.equals("")) {
                currentTemp = currentTemp2;
                todayMax = todayMax2;
            } else {
                currentTemp = currentTemp2;
                int partlength = s2.getBytes().length;
                todayMax = todayMax2;
                if (partlength > 512) {
                    partlength = 512;
                }
                buf.putShort((short) partlength);
                buf.put(s2.getBytes(), 0, partlength);
            }
            i++;
            currentTemp2 = currentTemp;
            todayMax2 = todayMax;
        }
        return encodeBlobdb(UUID_LOCATION, (byte) 1, (byte) 5, buf.array());
    }

    private byte[] encodeActionResponse(UUID uuid, int iconId, String caption) {
        short length = (short) (caption.getBytes().length + 29);
        ByteBuffer buf = ByteBuffer.allocate(length + 4);
        buf.order(ByteOrder.BIG_ENDIAN);
        buf.putShort(length);
        buf.putShort(ENDPOINT_NOTIFICATIONACTION);
        buf.put((byte) 17);
        buf.putLong(uuid.getMostSignificantBits());
        buf.putLong(uuid.getLeastSignificantBits());
        buf.order(ByteOrder.LITTLE_ENDIAN);
        buf.put((byte) 0);
        buf.put((byte) 2);
        buf.put((byte) 6);
        buf.putShort((short) 4);
        buf.putInt(Integer.MIN_VALUE | iconId);
        buf.put((byte) 2);
        buf.putShort((short) caption.getBytes().length);
        buf.put(caption.getBytes());
        return buf.array();
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public byte[] encodeInstallMetadata(UUID uuid, String appName, short appVersion, short sdkVersion, int flags, int iconId) {
        byte[] name_buf = new byte[96];
        System.arraycopy(appName.getBytes(), 0, name_buf, 0, appName.getBytes().length);
        ByteBuffer buf = ByteBuffer.allocate(HuaweiConstants.CryptoTags.cipherText);
        buf.order(ByteOrder.BIG_ENDIAN);
        buf.putLong(uuid.getMostSignificantBits());
        buf.putLong(uuid.getLeastSignificantBits());
        buf.order(ByteOrder.LITTLE_ENDIAN);
        buf.putInt(flags);
        buf.putInt(iconId);
        buf.putShort(appVersion);
        buf.putShort(sdkVersion);
        buf.put((byte) 0);
        buf.put((byte) 0);
        buf.put(name_buf);
        return encodeBlobdb(uuid, (byte) 1, (byte) 2, buf.array());
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public byte[] encodeAppFetchAck() {
        ByteBuffer buf = ByteBuffer.allocate(6);
        buf.order(ByteOrder.BIG_ENDIAN);
        buf.putShort((short) 2);
        buf.putShort(ENDPOINT_APPFETCH);
        buf.put((byte) 1);
        buf.put((byte) 1);
        return buf.array();
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public byte[] encodeGetTime() {
        return encodeSimpleMessage((short) 11, (byte) 0);
    }

    @Override // id.icapps.savera.service.serial.GBDeviceProtocol
    public byte[] encodeSetCallState(String number, String name, int command) {
        byte pebbleCmd;
        String[] parts = {number, name};
        switch (command) {
            case 2:
                pebbleCmd = 4;
                break;
            case 3:
                byte[] callmsg = encodeMessage(ENDPOINT_PHONECONTROL, (byte) 4, 0, parts);
                byte[] startmsg = encodeMessage(ENDPOINT_PHONECONTROL, (byte) 8, 0, parts);
                byte[] msg = new byte[callmsg.length + startmsg.length];
                System.arraycopy(callmsg, 0, msg, 0, callmsg.length);
                System.arraycopy(startmsg, 0, msg, startmsg.length, startmsg.length);
                return msg;
            case 4:
            default:
                return null;
            case 5:
                pebbleCmd = 8;
                break;
            case 6:
                pebbleCmd = 9;
                break;
        }
        return encodeMessage(ENDPOINT_PHONECONTROL, pebbleCmd, 0, parts);
    }

    @Override // id.icapps.savera.service.serial.GBDeviceProtocol
    public byte[] encodeSetMusicState(byte state, int position, int playRate, byte shuffle, byte repeat) {
        byte playState;
        if (this.mFwMajor < 3) {
            return null;
        }
        switch (state) {
            case 0:
                playState = 1;
                break;
            case 1:
                playState = 0;
                break;
            default:
                playState = 4;
                break;
        }
        ByteBuffer buf = ByteBuffer.allocate(16);
        buf.order(ByteOrder.BIG_ENDIAN);
        buf.putShort((short) (16 - 4));
        buf.putShort((short) 32);
        buf.order(ByteOrder.LITTLE_ENDIAN);
        buf.put((byte) 17);
        buf.put(playState);
        buf.putInt(position * 1000);
        buf.putInt(playRate);
        buf.put(shuffle);
        buf.put(repeat);
        return buf.array();
    }

    @Override // id.icapps.savera.service.serial.GBDeviceProtocol
    public byte[] encodeSetMusicInfo(String artist, String album, String track, int duration, int trackCount, int trackNr) {
        String[] parts = {artist, album, track};
        if (duration == 0 || this.mFwMajor < 3) {
            return encodeMessage((short) 32, (byte) 16, 0, parts);
        }
        int length = 13;
        for (String s : parts) {
            if (s == null || s.equals("")) {
                length++;
            } else {
                length += s.getBytes().length + 1;
            }
        }
        ByteBuffer buf = ByteBuffer.allocate(length);
        buf.order(ByteOrder.BIG_ENDIAN);
        buf.putShort((short) (length - 4));
        buf.putShort((short) 32);
        buf.put((byte) 16);
        for (String s2 : parts) {
            if (s2 == null || s2.equals("")) {
                buf.put((byte) 0);
            } else {
                int partlength = s2.getBytes().length;
                if (partlength > 255) {
                    partlength = 255;
                }
                buf.put((byte) partlength);
                buf.put(s2.getBytes(), 0, partlength);
            }
        }
        buf.order(ByteOrder.LITTLE_ENDIAN);
        buf.putInt(duration * 1000);
        buf.putShort((short) (trackCount & 65535));
        buf.putShort((short) (trackNr & 65535));
        return buf.array();
    }

    @Override // id.icapps.savera.service.serial.GBDeviceProtocol
    public byte[] encodeFirmwareVersionReq() {
        return encodeSimpleMessage((short) 16, (byte) 0);
    }

    @Override // id.icapps.savera.service.serial.GBDeviceProtocol
    public byte[] encodeAppInfoReq() {
        if (this.mFwMajor >= 3) {
            return null;
        }
        return encodeSimpleMessage(ENDPOINT_APPMANAGER, (byte) 5);
    }

    @Override // id.icapps.savera.service.serial.GBDeviceProtocol
    public byte[] encodeAppStart(UUID uuid, boolean z) {
        if (this.mFwMajor >= 3) {
            ByteBuffer allocate = ByteBuffer.allocate(21);
            allocate.order(ByteOrder.BIG_ENDIAN);
            allocate.putShort((short) 17);
            allocate.putShort(ENDPOINT_APPRUNSTATE);
            allocate.put(z ? (byte) 1 : (byte) 2);
            allocate.putLong(uuid.getMostSignificantBits());
            allocate.putLong(uuid.getLeastSignificantBits());
            return allocate.array();
        }
        ArrayList<Pair<Integer, Object>> arrayList = new ArrayList<>();
        arrayList.add(new Pair<>(1, Integer.valueOf(z ? 1 : 0)));
        return encodeApplicationMessagePush(ENDPOINT_LAUNCHER, uuid, arrayList, null);
    }

    @Override // id.icapps.savera.service.serial.GBDeviceProtocol
    public byte[] encodeAppDelete(UUID uuid) {
        if (this.mFwMajor >= 3) {
            if (UUID_PEBBLE_HEALTH.equals(uuid)) {
                return encodeActivateHealth(false);
            }
            if (UUID_WORKOUT.equals(uuid)) {
                return encodeActivateHRM(false);
            }
            if (UUID_WEATHER.equals(uuid)) {
                return encodeActivateWeather(false);
            }
            return encodeBlobdb(uuid, (byte) 4, (byte) 2, null);
        }
        ByteBuffer buf = ByteBuffer.allocate(21);
        buf.order(ByteOrder.BIG_ENDIAN);
        buf.putShort((short) 17);
        buf.putShort(ENDPOINT_APPMANAGER);
        buf.put((byte) 2);
        buf.putLong(uuid.getMostSignificantBits());
        buf.putLong(uuid.getLeastSignificantBits());
        return buf.array();
    }

    private byte[] encodePhoneVersion2x(byte os) {
        ByteBuffer buf = ByteBuffer.allocate(21);
        buf.order(ByteOrder.BIG_ENDIAN);
        buf.putShort((short) 17);
        buf.putShort((short) 17);
        buf.put((byte) 1);
        buf.putInt(-1);
        if (os == 2) {
            buf.putInt(Integer.MIN_VALUE);
        } else {
            buf.putInt(0);
        }
        buf.putInt(os | 48);
        buf.put((byte) 2);
        buf.put((byte) 2);
        buf.put((byte) 3);
        buf.put((byte) 0);
        return buf.array();
    }

    private byte[] encodePhoneVersion3x(byte os) {
        ByteBuffer buf = ByteBuffer.allocate(29);
        buf.order(ByteOrder.BIG_ENDIAN);
        buf.putShort((short) 25);
        buf.putShort((short) 17);
        buf.put((byte) 1);
        buf.putInt(-1);
        buf.putInt(0);
        buf.putInt(os);
        buf.put((byte) 2);
        buf.put((byte) 4);
        buf.put((byte) 1);
        buf.put((byte) 1);
        buf.order(ByteOrder.LITTLE_ENDIAN);
        buf.putLong(10671L);
        return buf.array();
    }

    private byte[] encodePhoneVersion(byte os) {
        return encodePhoneVersion3x(os);
    }

    @Override // id.icapps.savera.service.serial.GBDeviceProtocol
    public byte[] encodeReset(int flags) {
        return encodeSimpleMessage(ENDPOINT_RESET, (byte) 0);
    }

    @Override // id.icapps.savera.service.serial.GBDeviceProtocol
    public byte[] encodeScreenshotReq() {
        return encodeSimpleMessage(ENDPOINT_SCREENSHOT, (byte) 0);
    }

    @Override // id.icapps.savera.service.serial.GBDeviceProtocol
    public byte[] encodeAppReorder(UUID[] uuids) {
        int length = (uuids.length * 16) + 2;
        ByteBuffer buf = ByteBuffer.allocate(length + 4);
        buf.order(ByteOrder.BIG_ENDIAN);
        buf.putShort((short) length);
        buf.putShort(ENDPOINT_APPREORDER);
        buf.put((byte) 1);
        buf.put((byte) uuids.length);
        for (UUID uuid : uuids) {
            buf.putLong(uuid.getMostSignificantBits());
            buf.putLong(uuid.getLeastSignificantBits());
        }
        return buf.array();
    }

    @Override // id.icapps.savera.service.serial.GBDeviceProtocol
    public byte[] encodeSetCannedMessages(CannedMessagesSpec cannedMessagesSpec) {
        String blobDBKey;
        if (cannedMessagesSpec.cannedMessages == null || cannedMessagesSpec.cannedMessages.length == 0) {
            return null;
        }
        switch (cannedMessagesSpec.type) {
            case 1:
                blobDBKey = "com.pebble.android.phone";
                break;
            case 2:
                blobDBKey = "com.pebble.sendText";
                break;
            default:
                return null;
        }
        int replies_length = -1;
        for (String reply : cannedMessagesSpec.cannedMessages) {
            replies_length += reply.getBytes().length + 1;
        }
        ByteBuffer buf = ByteBuffer.allocate(replies_length + 12);
        buf.order(ByteOrder.LITTLE_ENDIAN);
        buf.putInt(0);
        buf.put((byte) 0);
        buf.put((byte) 1);
        buf.put((byte) 0);
        buf.put((byte) 3);
        buf.put((byte) 1);
        buf.put((byte) 8);
        buf.putShort((short) replies_length);
        for (int i = 0; i < cannedMessagesSpec.cannedMessages.length - 1; i++) {
            buf.put(cannedMessagesSpec.cannedMessages[i].getBytes());
            buf.put((byte) 0);
        }
        buf.put(cannedMessagesSpec.cannedMessages[cannedMessagesSpec.cannedMessages.length - 1].getBytes());
        return encodeBlobdb(blobDBKey, (byte) 1, (byte) 6, buf.array());
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public byte[] encodeUploadStart(byte type, int app_id, int size, String filename) {
        short length;
        if (this.mFwMajor >= 3 && type != 6) {
            length = 10;
            type = (byte) (type | 128);
        } else {
            length = 7;
        }
        if (type == 6 && filename != null) {
            length = (short) (((short) filename.getBytes().length) + 1 + length);
        }
        ByteBuffer buf = ByteBuffer.allocate(length + 4);
        buf.order(ByteOrder.BIG_ENDIAN);
        buf.putShort(length);
        buf.putShort(ENDPOINT_PUTBYTES);
        buf.put((byte) 1);
        buf.putInt(size);
        buf.put(type);
        if (this.mFwMajor >= 3 && type != 6) {
            buf.putInt(app_id);
        } else {
            buf.put((byte) app_id);
        }
        if (type == 6 && filename != null) {
            buf.put(filename.getBytes());
            buf.put((byte) 0);
        }
        return buf.array();
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public byte[] encodeUploadChunk(int token, byte[] buffer, int size) {
        ByteBuffer buf = ByteBuffer.allocate(size + 13);
        buf.order(ByteOrder.BIG_ENDIAN);
        buf.putShort((short) (size + 9));
        buf.putShort(ENDPOINT_PUTBYTES);
        buf.put((byte) 2);
        buf.putInt(token);
        buf.putInt(size);
        buf.put(buffer, 0, size);
        return buf.array();
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public byte[] encodeUploadCommit(int token, int crc) {
        ByteBuffer buf = ByteBuffer.allocate(13);
        buf.order(ByteOrder.BIG_ENDIAN);
        buf.putShort((short) 9);
        buf.putShort(ENDPOINT_PUTBYTES);
        buf.put((byte) 3);
        buf.putInt(token);
        buf.putInt(crc);
        return buf.array();
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public byte[] encodeUploadComplete(int token) {
        ByteBuffer buf = ByteBuffer.allocate(9);
        buf.order(ByteOrder.BIG_ENDIAN);
        buf.putShort((short) 5);
        buf.putShort(ENDPOINT_PUTBYTES);
        buf.put((byte) 5);
        buf.putInt(token);
        return buf.array();
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public byte[] encodeUploadCancel(int token) {
        ByteBuffer buf = ByteBuffer.allocate(9);
        buf.order(ByteOrder.BIG_ENDIAN);
        buf.putShort((short) 5);
        buf.putShort(ENDPOINT_PUTBYTES);
        buf.put((byte) 4);
        buf.putInt(token);
        return buf.array();
    }

    private byte[] encodeSystemMessage(byte systemMessage) {
        ByteBuffer buf = ByteBuffer.allocate(6);
        buf.order(ByteOrder.BIG_ENDIAN);
        buf.putShort((short) 2);
        buf.putShort((short) 18);
        buf.put((byte) 0);
        buf.put(systemMessage);
        return buf.array();
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public byte[] encodeInstallFirmwareStart() {
        return encodeSystemMessage((byte) 1);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public byte[] encodeInstallFirmwareComplete() {
        return encodeSystemMessage((byte) 2);
    }

    public byte[] encodeInstallFirmwareError() {
        return encodeSystemMessage((byte) 3);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public byte[] encodeAppRefresh(int index) {
        ByteBuffer buf = ByteBuffer.allocate(9);
        buf.order(ByteOrder.BIG_ENDIAN);
        buf.putShort((short) 5);
        buf.putShort(ENDPOINT_APPMANAGER);
        buf.put((byte) 3);
        buf.putInt(index);
        return buf.array();
    }

    private byte[] encodeDatalog(byte handle, byte reply) {
        ByteBuffer buf = ByteBuffer.allocate(6);
        buf.order(ByteOrder.BIG_ENDIAN);
        buf.putShort((short) 2);
        buf.putShort(ENDPOINT_DATALOG);
        buf.put(reply);
        buf.put(handle);
        return buf.array();
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public byte[] encodeApplicationMessageAck(UUID uuid, byte id2) {
        if (uuid == null) {
            uuid = this.currentRunningApp;
        }
        ByteBuffer buf = ByteBuffer.allocate(22);
        buf.order(ByteOrder.BIG_ENDIAN);
        buf.putShort((short) 18);
        buf.putShort(ENDPOINT_APPLICATIONMESSAGE);
        buf.put((byte) -1);
        buf.put(id2);
        buf.putLong(uuid.getMostSignificantBits());
        buf.putLong(uuid.getLeastSignificantBits());
        return buf.array();
    }

    private byte[] encodePing(byte command, int cookie) {
        ByteBuffer buf = ByteBuffer.allocate(9);
        buf.order(ByteOrder.BIG_ENDIAN);
        buf.putShort((short) 5);
        buf.putShort(ENDPOINT_PING);
        buf.put(command);
        buf.putInt(cookie);
        return buf.array();
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public byte[] encodeEnableAppLogs(boolean z) {
        ByteBuffer allocate = ByteBuffer.allocate(5);
        allocate.order(ByteOrder.BIG_ENDIAN);
        allocate.putShort((short) 1);
        allocate.putShort(ENDPOINT_APPLOGS);
        allocate.put(z ? (byte) 1 : (byte) 0);
        return allocate.array();
    }

    private ArrayList<Pair<Integer, Object>> decodeDict(ByteBuffer buf) {
        ArrayList<Pair<Integer, Object>> dict = new ArrayList<>();
        buf.order(ByteOrder.LITTLE_ENDIAN);
        byte dictSize = buf.get();
        while (true) {
            byte dictSize2 = (byte) (dictSize - 1);
            if (dictSize > 0) {
                Integer key = Integer.valueOf(buf.getInt());
                byte type = buf.get();
                int i = buf.getShort();
                switch (type) {
                    case 0:
                    case 1:
                        byte[] bytes = new byte[i];
                        buf.get(bytes);
                        if (type == 0) {
                            dict.add(new Pair<>(key, bytes));
                            break;
                        } else {
                            dict.add(new Pair<>(key, new String(bytes)));
                            break;
                        }
                    case 2:
                    case 3:
                        if (i == 1) {
                            dict.add(new Pair<>(key, Byte.valueOf(buf.get())));
                            break;
                        } else if (i == 2) {
                            dict.add(new Pair<>(key, Short.valueOf(buf.getShort())));
                            break;
                        } else {
                            dict.add(new Pair<>(key, Integer.valueOf(buf.getInt())));
                            break;
                        }
                }
                dictSize = dictSize2;
            } else {
                return dict;
            }
        }
    }

    private GBDeviceEvent[] decodeDictToJSONAppMessage(UUID uuid, ByteBuffer buf) throws JSONException {
        buf.order(ByteOrder.LITTLE_ENDIAN);
        byte dictSize = buf.get();
        if (dictSize == 0) {
            LOG.info("dict size is 0, ignoring");
            return null;
        }
        JSONArray jsonArray = new JSONArray();
        while (true) {
            byte dictSize2 = (byte) (dictSize - 1);
            if (dictSize > 0) {
                JSONObject jsonObject = new JSONObject();
                Integer key = Integer.valueOf(buf.getInt());
                byte type = buf.get();
                int i = buf.getShort();
                jsonObject.put("key", key);
                if (type == 1) {
                    i = (short) (i - 1);
                }
                jsonObject.put("length", i);
                switch (type) {
                    case 0:
                    case 1:
                        byte[] bytes = new byte[i];
                        buf.get(bytes);
                        if (type == 0) {
                            jsonObject.put("type", DataUsageContract.BYTES);
                            jsonObject.put("value", new String(Base64.encode(bytes, 2)));
                            break;
                        } else {
                            jsonObject.put("type", "string");
                            jsonObject.put("value", new String(bytes));
                            buf.get();
                            break;
                        }
                    case 2:
                        jsonObject.put("type", "uint");
                        if (i == 1) {
                            jsonObject.put("value", buf.get() & 255);
                            break;
                        } else if (i == 2) {
                            jsonObject.put("value", buf.getShort() & 65535);
                            break;
                        } else {
                            jsonObject.put("value", buf.getInt() & 4294967295L);
                            break;
                        }
                    case 3:
                        jsonObject.put("type", "int");
                        if (i == 1) {
                            jsonObject.put("value", (int) buf.get());
                            break;
                        } else if (i == 2) {
                            jsonObject.put("value", (int) buf.getShort());
                            break;
                        } else {
                            jsonObject.put("value", buf.getInt());
                            break;
                        }
                    default:
                        LOG.info("unknown type in appmessage, ignoring");
                        return null;
                }
                jsonArray.put(jsonObject);
                dictSize = dictSize2;
            } else {
                GBDeviceEventSendBytes sendBytesAck = null;
                if (this.mAlwaysACKPebbleKit) {
                    sendBytesAck = new GBDeviceEventSendBytes();
                    sendBytesAck.encodedBytes = encodeApplicationMessageAck(uuid, this.last_id);
                }
                GBDeviceEventAppMessage appMessage = new GBDeviceEventAppMessage();
                appMessage.appUUID = uuid;
                appMessage.f400id = this.last_id & 255;
                appMessage.message = jsonArray.toString();
                return new GBDeviceEvent[]{appMessage, sendBytesAck};
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public byte[] encodeApplicationMessagePush(short endpoint, UUID uuid, ArrayList<Pair<Integer, Object>> pairs, Integer ext_id) {
        int length = 19;
        Iterator<Pair<Integer, Object>> it = pairs.iterator();
        while (it.hasNext()) {
            Pair<Integer, Object> pair = it.next();
            if (pair.first != null && pair.second != null) {
                length += 7;
                if (pair.second instanceof Integer) {
                    length += 4;
                } else if (pair.second instanceof Short) {
                    length += 2;
                } else if (pair.second instanceof Byte) {
                    length++;
                } else if (pair.second instanceof String) {
                    length += ((String) pair.second).getBytes().length + 1;
                } else if (pair.second instanceof byte[]) {
                    length += ((byte[]) pair.second).length;
                } else {
                    LOG.warn("unknown type: " + pair.second.getClass().toString());
                }
            }
        }
        ByteBuffer buf = ByteBuffer.allocate(length + 4);
        buf.order(ByteOrder.BIG_ENDIAN);
        buf.putShort((short) length);
        buf.putShort(endpoint);
        buf.put((byte) 1);
        byte b = (byte) (this.last_id + 1);
        this.last_id = b;
        buf.put(b);
        buf.putLong(uuid.getMostSignificantBits());
        buf.putLong(uuid.getLeastSignificantBits());
        buf.put((byte) pairs.size());
        buf.order(ByteOrder.LITTLE_ENDIAN);
        Iterator<Pair<Integer, Object>> it2 = pairs.iterator();
        while (it2.hasNext()) {
            Pair<Integer, Object> pair2 = it2.next();
            if (pair2.first != null && pair2.second != null) {
                buf.putInt(((Integer) pair2.first).intValue());
                if (pair2.second instanceof Integer) {
                    buf.put((byte) 3);
                    buf.putShort((short) 4);
                    buf.putInt(((Integer) pair2.second).intValue());
                } else if (pair2.second instanceof Short) {
                    buf.put((byte) 3);
                    buf.putShort((short) 2);
                    buf.putShort(((Short) pair2.second).shortValue());
                } else if (pair2.second instanceof Byte) {
                    buf.put((byte) 3);
                    buf.putShort((short) 1);
                    buf.put(((Byte) pair2.second).byteValue());
                } else if (pair2.second instanceof String) {
                    String str = (String) pair2.second;
                    buf.put((byte) 1);
                    buf.putShort((short) (str.getBytes().length + 1));
                    buf.put(str.getBytes());
                    buf.put((byte) 0);
                } else if (pair2.second instanceof byte[]) {
                    byte[] bytes = (byte[]) pair2.second;
                    buf.put((byte) 0);
                    buf.putShort((short) bytes.length);
                    buf.put(bytes);
                }
            }
        }
        this.idLookup[this.last_id & 255] = ext_id;
        return buf.array();
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public byte[] encodeApplicationMessageFromJSON(UUID uuid, JSONArray jsonArray) {
        char c;
        ArrayList<Pair<Integer, Object>> pairs = new ArrayList<>();
        for (int i = 0; i < jsonArray.length(); i++) {
            try {
                JSONObject jsonObject = (JSONObject) jsonArray.get(i);
                String type = (String) jsonObject.get("type");
                int key = jsonObject.getInt("key");
                int length = jsonObject.getInt("length");
                switch (type.hashCode()) {
                    case -891985903:
                        if (type.equals("string")) {
                            c = 2;
                            break;
                        }
                        break;
                    case 104431:
                        if (type.equals("int")) {
                            c = 1;
                            break;
                        }
                        break;
                    case 3589978:
                        if (type.equals("uint")) {
                            c = 0;
                            break;
                        }
                        break;
                    case 94224491:
                        if (type.equals(DataUsageContract.BYTES)) {
                            c = 3;
                            break;
                        }
                        break;
                }
                c = 65535;
                switch (c) {
                    case 0:
                    case 1:
                        if (length == 1) {
                            pairs.add(new Pair<>(Integer.valueOf(key), Byte.valueOf((byte) jsonObject.getInt("value"))));
                            break;
                        } else if (length == 2) {
                            pairs.add(new Pair<>(Integer.valueOf(key), Short.valueOf((short) jsonObject.getInt("value"))));
                            break;
                        } else if (type.equals("uint")) {
                            pairs.add(new Pair<>(Integer.valueOf(key), Integer.valueOf((int) (jsonObject.getInt("value") & 4294967295L))));
                            break;
                        } else {
                            pairs.add(new Pair<>(Integer.valueOf(key), Integer.valueOf(jsonObject.getInt("value"))));
                            break;
                        }
                    case 2:
                        pairs.add(new Pair<>(Integer.valueOf(key), jsonObject.getString("value")));
                        break;
                    case 3:
                        byte[] bytes = Base64.decode(jsonObject.getString("value"), 2);
                        pairs.add(new Pair<>(Integer.valueOf(key), bytes));
                        break;
                }
            } catch (JSONException e) {
                LOG.error("error decoding JSON", (Throwable) e);
                return null;
            }
        }
        return encodeApplicationMessagePush(ENDPOINT_APPLICATIONMESSAGE, uuid, pairs, null);
    }

    private byte reverseBits(byte in) {
        byte out = 0;
        for (int i = 0; i < 8; i++) {
            byte bit = (byte) (in & 1);
            out = (byte) ((out << 1) | bit);
            in = (byte) (in >> 1);
        }
        return out;
    }

    private GBDeviceEventScreenshot decodeScreenshot(ByteBuffer buf, int length) {
        byte corrected;
        if (this.screenshotData == null) {
            byte result = buf.get();
            int version = buf.getInt();
            if (result != 0) {
                return null;
            }
            this.screenshotWidth = buf.getInt();
            this.screenshotHeight = buf.getInt();
            if (version == 1) {
                this.screenshotBpp = (byte) 1;
                this.screenshotClut = clut_pebble;
            } else {
                this.screenshotBpp = (byte) 8;
                this.screenshotClut = clut_pebbletime;
            }
            this.mScreenshotRemaining = ((this.screenshotWidth * this.screenshotHeight) * this.screenshotBpp) / 8;
            this.screenshotData = new byte[this.mScreenshotRemaining];
            length -= 13;
        }
        if (this.mScreenshotRemaining == -1) {
            return null;
        }
        for (int i = 0; i < length; i++) {
            byte corrected2 = buf.get();
            if (this.screenshotBpp == 1) {
                corrected = reverseBits(corrected2);
            } else {
                corrected = (byte) (corrected2 & 63);
            }
            this.screenshotData[(this.screenshotData.length - this.mScreenshotRemaining) + i] = corrected;
        }
        int i2 = this.mScreenshotRemaining;
        this.mScreenshotRemaining = i2 - length;
        LOG.info("Screenshot remaining bytes " + this.mScreenshotRemaining);
        if (this.mScreenshotRemaining != 0) {
            return null;
        }
        this.mScreenshotRemaining = -1;
        LOG.info("Got screenshot : " + this.screenshotWidth + "x" + this.screenshotHeight + "  pixels");
        GBDeviceEventScreenshot devEventScreenshot = new GBDeviceEventScreenshot(encodeScreenshotBmp());
        this.screenshotData = null;
        return devEventScreenshot;
    }

    private byte[] encodeScreenshotBmp() {
        try {
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            try {
                ByteBuffer headerbuf = ByteBuffer.allocate(this.screenshotClut.length + 54);
                headerbuf.order(ByteOrder.LITTLE_ENDIAN);
                headerbuf.put(LiveviewConstants.MSG_GETSCREENMODE);
                headerbuf.put((byte) 77);
                headerbuf.putInt(0);
                headerbuf.putInt(0);
                headerbuf.putInt(this.screenshotClut.length + 54);
                headerbuf.putInt(40);
                headerbuf.putInt(this.screenshotWidth);
                headerbuf.putInt(-this.screenshotHeight);
                headerbuf.putShort((short) 1);
                headerbuf.putShort(this.screenshotBpp);
                headerbuf.putInt(0);
                headerbuf.putInt(0);
                headerbuf.putInt(0);
                headerbuf.putInt(0);
                headerbuf.putInt(this.screenshotClut.length / 4);
                headerbuf.putInt(0);
                headerbuf.put(this.screenshotClut);
                baos.write(headerbuf.array());
                int rowbytes = (this.screenshotWidth * this.screenshotBpp) / 8;
                byte[] pad = new byte[rowbytes % 4];
                for (int i = 0; i < this.screenshotHeight; i++) {
                    baos.write(this.screenshotData, rowbytes * i, rowbytes);
                    baos.write(pad);
                }
                byte[] byteArray = baos.toByteArray();
                baos.close();
                return byteArray;
            } finally {
            }
        } catch (IOException e) {
            LOG.warn("Failed to encode screenshot to bpm");
            return null;
        }
    }

    private GBDeviceEvent[] decodeAction(ByteBuffer buf) {
        int id2;
        String caption;
        int icon_id;
        String caption2;
        buf.order(ByteOrder.LITTLE_ENDIAN);
        byte command = buf.get();
        if (command == 2) {
            UUID uuid = new UUID(0L, 0L);
            if (this.mFwMajor >= 3) {
                uuid = getUUID(buf);
                id2 = (int) (uuid.getLeastSignificantBits() & 4294967295L);
            } else {
                id2 = buf.getInt();
            }
            byte action = buf.get();
            if (action >= 0 && action <= 15) {
                GBDeviceEventNotificationControl devEvtNotificationControl = new GBDeviceEventNotificationControl();
                devEvtNotificationControl.handle = id2;
                String caption3 = "undefined";
                int icon_id2 = 1;
                boolean needsAck2x = true;
                switch (action) {
                    case 1:
                        devEvtNotificationControl.event = GBDeviceEventNotificationControl.Event.OPEN;
                        caption = "Opened";
                        icon_id = 49;
                        break;
                    case 2:
                        devEvtNotificationControl.event = GBDeviceEventNotificationControl.Event.DISMISS;
                        caption = "Dismissed";
                        icon_id = 51;
                        needsAck2x = false;
                        break;
                    case 3:
                        devEvtNotificationControl.event = GBDeviceEventNotificationControl.Event.DISMISS_ALL;
                        caption = "All dismissed";
                        icon_id = 51;
                        needsAck2x = false;
                        break;
                    case 4:
                        devEvtNotificationControl.event = GBDeviceEventNotificationControl.Event.MUTE;
                        caption = "Muted";
                        icon_id = 46;
                        break;
                    default:
                        boolean failed = true;
                        byte attribute_count = buf.get();
                        if (attribute_count > 0) {
                            byte attribute = buf.get();
                            if (attribute == 1) {
                                int i = buf.getShort();
                                if (i > 64) {
                                    i = 64;
                                }
                                byte[] reply = new byte[i];
                                buf.get(reply);
                                devEvtNotificationControl.phoneNumber = null;
                                if (buf.remaining() > 1 && buf.get() == 12) {
                                    byte[] phoneNumberBytes = new byte[buf.getShort()];
                                    buf.get(phoneNumberBytes);
                                    devEvtNotificationControl.phoneNumber = new String(phoneNumberBytes);
                                }
                                devEvtNotificationControl.reply = new String(reply);
                                caption3 = "SENT";
                                icon_id2 = 47;
                                failed = false;
                            }
                            caption2 = caption3;
                            icon_id = icon_id2;
                        } else {
                            failed = false;
                            icon_id = 55;
                            caption2 = "EXECUTED";
                        }
                        devEvtNotificationControl.event = GBDeviceEventNotificationControl.Event.REPLY;
                        String caption4 = caption2;
                        devEvtNotificationControl.handle = ((devEvtNotificationControl.handle << 4) + action) - 4;
                        if (!failed) {
                            caption = caption4;
                            break;
                        } else {
                            caption = "FAILED";
                            icon_id = 62;
                            devEvtNotificationControl = null;
                            break;
                        }
                        break;
                }
                GBDeviceEventSendBytes sendBytesAck = null;
                if (this.mFwMajor >= 3 || needsAck2x) {
                    sendBytesAck = new GBDeviceEventSendBytes();
                    if (this.mFwMajor < 3) {
                        sendBytesAck.encodedBytes = encodeActionResponse2x(id2, action, 6, caption);
                    } else {
                        sendBytesAck.encodedBytes = encodeActionResponse(uuid, icon_id, caption);
                    }
                }
                return new GBDeviceEvent[]{sendBytesAck, devEvtNotificationControl};
            }
            LOG.info("unexpected action: " + ((int) action));
        }
        return null;
    }

    private GBDeviceEventSendBytes decodePing(ByteBuffer buf) {
        byte command = buf.get();
        if (command == 0) {
            int cookie = buf.getInt();
            LOG.info("Received PING - will reply");
            GBDeviceEventSendBytes sendBytes = new GBDeviceEventSendBytes();
            sendBytes.encodedBytes = encodePing((byte) 1, cookie);
            return sendBytes;
        }
        return null;
    }

    private void decodeAppLogs(ByteBuffer buf) {
        UUID uuid = getUUID(buf);
        buf.getInt();
        int logLevel = buf.get() & 255;
        int messageLength = buf.get() & 255;
        int lineNumber = buf.getShort() & 65535;
        String fileName = getFixedString(buf, 16);
        String message = getFixedString(buf, messageLength);
        LOG.debug("APP_LOGS (" + logLevel + ") from uuid " + uuid.toString() + " in " + fileName + ":" + lineNumber + StringUtils.SPACE + message);
    }

    private GBDeviceEvent decodeSystemMessage(ByteBuffer buf) {
        buf.get();
        byte command = buf.get();
        switch (command) {
            case 6:
                LOG.info("SYSTEM MESSAGE: stop reconnecting");
                return null;
            case 7:
                LOG.info("SYSTEM MESSAGE: start reconnecting");
                return null;
            default:
                LOG.info("SYSTEM MESSAGE: " + ((int) command));
                return null;
        }
    }

    private GBDeviceEvent[] decodeAppRunState(ByteBuffer buf) {
        byte command = buf.get();
        UUID uuid = getUUID(buf);
        switch (command) {
            case 1:
                LOG.info("APPRUNSTATE: started " + uuid);
                AppMessageHandler handler = this.mAppMessageHandlers.get(uuid);
                if (handler != null) {
                    this.currentRunningApp = uuid;
                    return handler.onAppStart();
                }
                if (!uuid.equals(this.currentRunningApp)) {
                    this.currentRunningApp = uuid;
                    GBDeviceEventAppManagement gbDeviceEventAppManagement = new GBDeviceEventAppManagement();
                    gbDeviceEventAppManagement.uuid = uuid;
                    gbDeviceEventAppManagement.type = GBDeviceEventAppManagement.EventType.START;
                    gbDeviceEventAppManagement.event = GBDeviceEventAppManagement.Event.SUCCESS;
                    return new GBDeviceEvent[]{gbDeviceEventAppManagement};
                }
                break;
            case 2:
                LOG.info("APPRUNSTATE: stopped " + uuid);
                GBDeviceEventAppManagement gbDeviceEventAppManagement2 = new GBDeviceEventAppManagement();
                gbDeviceEventAppManagement2.uuid = uuid;
                gbDeviceEventAppManagement2.type = GBDeviceEventAppManagement.EventType.STOP;
                gbDeviceEventAppManagement2.event = GBDeviceEventAppManagement.Event.SUCCESS;
                return new GBDeviceEvent[]{gbDeviceEventAppManagement2};
            default:
                LOG.info("APPRUNSTATE: (cmd:" + ((int) command) + ")" + uuid);
                break;
        }
        return new GBDeviceEvent[]{null};
    }

    private GBDeviceEvent decodeBlobDb(ByteBuffer buf) {
        String[] statusString = {"unknown", "success", "general failure", "invalid operation", "invalid database id", "invalid data", "key does not exist", "database full", "data stale"};
        buf.order(ByteOrder.LITTLE_ENDIAN);
        short token = buf.getShort();
        byte status = buf.get();
        if (status < 0 || status >= statusString.length) {
            LOG.warn("BLOBDB: unknown status " + ((int) status) + " (token " + (65535 & token) + ")");
            return null;
        }
        LOG.info("BLOBDB: " + statusString[status] + " (token " + (65535 & token) + ")");
        return null;
    }

    private GBDeviceEventAppManagement decodeAppFetch(ByteBuffer buf) {
        byte command = buf.get();
        if (command == 1) {
            UUID uuid = getUUID(buf);
            buf.order(ByteOrder.LITTLE_ENDIAN);
            int app_id = buf.getInt();
            GBDeviceEventAppManagement fetchRequest = new GBDeviceEventAppManagement();
            fetchRequest.type = GBDeviceEventAppManagement.EventType.INSTALL;
            fetchRequest.event = GBDeviceEventAppManagement.Event.REQUEST;
            fetchRequest.token = app_id;
            fetchRequest.uuid = uuid;
            return fetchRequest;
        }
        return null;
    }

    /* JADX WARN: Failed to find 'out' block for switch in B:2:0x0018. Please report as an issue. */
    /* JADX WARN: Removed duplicated region for block: B:10:0x0329  */
    /* JADX WARN: Removed duplicated region for block: B:7:0x0314  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    private id.icapps.savera.deviceevents.GBDeviceEvent[] decodeDatalog(java.nio.ByteBuffer r22, short r23) {
        /*
            Method dump skipped, instructions count: 850
            To view this dump add '--comments-level debug' option
        */
        throw new UnsupportedOperationException("Method not decompiled: id.icapps.savera.service.devices.pebble.PebbleProtocol.decodeDatalog(java.nio.ByteBuffer, short):id.icapps.savera.deviceevents.GBDeviceEvent[]");
    }

    private GBDeviceEvent decodeAppReorder(ByteBuffer buf) {
        byte status = buf.get();
        if (status == 1) {
            LOG.info("app reordering successful");
            return null;
        }
        LOG.info("app reordering returned status " + ((int) status));
        return null;
    }

    private GBDeviceEvent decodeVoiceControl(ByteBuffer buf) {
        buf.order(ByteOrder.LITTLE_ENDIAN);
        byte command = buf.get();
        int flags = buf.getInt();
        byte session_type = buf.get();
        buf.getShort();
        buf.get();
        buf.get();
        buf.getShort();
        byte[] version = new byte[20];
        buf.get(version);
        buf.getInt();
        buf.getShort();
        buf.get();
        buf.getShort();
        GBDeviceEventSendBytes sendBytes = new GBDeviceEventSendBytes();
        if (command == 1) {
            ByteBuffer repl = ByteBuffer.allocate(7 + 4);
            repl.order(ByteOrder.BIG_ENDIAN);
            repl.putShort((short) 7);
            repl.putShort(ENDPOINT_VOICECONTROL);
            repl.put(command);
            repl.putInt(flags);
            repl.put(session_type);
            repl.put((byte) 5);
            sendBytes.encodedBytes = repl.array();
        } else if (command == 2) {
            sendBytes.encodedBytes = null;
        }
        return sendBytes;
    }

    private GBDeviceEvent decodeAudioStream(ByteBuffer buf) {
        return null;
    }

    @Override // id.icapps.savera.service.serial.GBDeviceProtocol
    public GBDeviceEvent[] decodeResponse(byte[] responseData) {
        GBDeviceApp.Type appType;
        ByteBuffer buf = ByteBuffer.wrap(responseData);
        buf.order(ByteOrder.BIG_ENDIAN);
        short length = buf.getShort();
        short endpoint = buf.getShort();
        GBDeviceEvent[] devEvts = null;
        int i = 32;
        boolean z = true;
        switch (endpoint) {
            case -21555:
                GBDeviceEvent[] devEvts2 = {decodeAppReorder(buf)};
                return devEvts2;
            case -20005:
                GBDeviceEvent[] devEvts3 = {decodeBlobDb(buf)};
                return devEvts3;
            case -16657:
                byte pebbleCmd = buf.get();
                GBDeviceEventAppManagement installRes = new GBDeviceEventAppManagement();
                installRes.type = GBDeviceEventAppManagement.EventType.INSTALL;
                switch (pebbleCmd) {
                    case 1:
                        installRes.token = buf.getInt();
                        installRes.event = GBDeviceEventAppManagement.Event.SUCCESS;
                        break;
                    default:
                        installRes.token = buf.getInt();
                        installRes.event = GBDeviceEventAppManagement.Event.FAILURE;
                        break;
                }
                GBDeviceEvent[] devEvts4 = {installRes};
                return devEvts4;
            case 16:
                buf.get();
                GBDeviceEventVersionInfo versionCmd = new GBDeviceEventVersionInfo();
                buf.getInt();
                versionCmd.fwVersion = getFixedString(buf, 32);
                this.mFwMajor = versionCmd.fwVersion.charAt(1) - '0';
                LOG.info("Pebble firmware major detected as " + this.mFwMajor);
                byte[] tmp = new byte[9];
                buf.get(tmp, 0, 9);
                int hwRev = buf.get() + 8;
                if (hwRev >= 0 && hwRev < hwRevisions.length) {
                    versionCmd.hwVersion = hwRevisions[hwRev];
                }
                GBDeviceEvent[] devEvts5 = {versionCmd};
                return devEvts5;
            case 17:
                byte pebbleCmd2 = buf.get();
                switch (pebbleCmd2) {
                    case 0:
                        LOG.info("Pebble asked for Phone/App Version - repLYING!");
                        GBDeviceEventSendBytes sendBytes = new GBDeviceEventSendBytes();
                        sendBytes.encodedBytes = encodePhoneVersion((byte) 2);
                        GBDeviceEvent[] devEvts6 = {sendBytes};
                        return devEvts6;
                    default:
                        return null;
                }
            case 18:
                GBDeviceEvent[] devEvts7 = {decodeSystemMessage(buf)};
                return devEvts7;
            case 32:
                byte pebbleCmd3 = buf.get();
                GBDeviceEventMusicControl musicCmd = new GBDeviceEventMusicControl();
                switch (pebbleCmd3) {
                    case 1:
                        musicCmd.event = GBDeviceEventMusicControl.Event.PLAYPAUSE;
                        break;
                    case 2:
                        musicCmd.event = GBDeviceEventMusicControl.Event.PAUSE;
                        break;
                    case 3:
                        musicCmd.event = GBDeviceEventMusicControl.Event.PLAY;
                        break;
                    case 4:
                        musicCmd.event = GBDeviceEventMusicControl.Event.NEXT;
                        break;
                    case 5:
                        musicCmd.event = GBDeviceEventMusicControl.Event.PREVIOUS;
                        break;
                    case 6:
                        musicCmd.event = GBDeviceEventMusicControl.Event.VOLUMEUP;
                        break;
                    case 7:
                        musicCmd.event = GBDeviceEventMusicControl.Event.VOLUMEDOWN;
                        break;
                }
                GBDeviceEvent[] devEvts8 = {musicCmd};
                return devEvts8;
            case 33:
                byte pebbleCmd4 = buf.get();
                GBDeviceEventCallControl callCmd = new GBDeviceEventCallControl();
                switch (pebbleCmd4) {
                    case 2:
                        callCmd.event = GBDeviceEventCallControl.Event.END;
                        break;
                    default:
                        LOG.info("Unknown PHONECONTROL event" + ((int) pebbleCmd4));
                        break;
                }
                GBDeviceEvent[] devEvts9 = {callCmd};
                return devEvts9;
            case 48:
            case 49:
                byte pebbleCmd5 = buf.get();
                this.last_id = buf.get();
                UUID uuid = getUUID(buf);
                switch (pebbleCmd5) {
                    case -1:
                    case Byte.MAX_VALUE:
                        if (pebbleCmd5 == -1) {
                            LOG.info("got APPLICATIONMESSAGE/LAUNCHER (EP " + ((int) endpoint) + ") ACK");
                        } else {
                            LOG.info("got APPLICATIONMESSAGE/LAUNCHER (EP " + ((int) endpoint) + ") NACK");
                        }
                        GBDeviceEventAppMessage evtAppMessage = null;
                        if (endpoint == 48 && this.idLookup[this.last_id & 255] != null) {
                            evtAppMessage = new GBDeviceEventAppMessage();
                            if (pebbleCmd5 == -1) {
                                evtAppMessage.type = GBDeviceEventAppMessage.TYPE_ACK;
                            } else {
                                evtAppMessage.type = GBDeviceEventAppMessage.TYPE_NACK;
                            }
                            evtAppMessage.f400id = this.idLookup[this.last_id & 255].intValue();
                            evtAppMessage.appUUID = this.currentRunningApp;
                        }
                        GBDeviceEvent[] devEvts10 = {evtAppMessage};
                        return devEvts10;
                    case 1:
                        LOG.info((endpoint == 49 ? "got LAUNCHER PUSH from UUID : " : "got APPLICATIONMESSAGE PUSH from UUID : ") + uuid);
                        AppMessageHandler handler = this.mAppMessageHandlers.get(uuid);
                        if (handler != null) {
                            this.currentRunningApp = uuid;
                            if (handler.isEnabled()) {
                                if (endpoint == 48) {
                                    ArrayList<Pair<Integer, Object>> dict = decodeDict(buf);
                                    GBDeviceEvent[] devEvts11 = handler.handleMessage(dict);
                                    devEvts = devEvts11;
                                } else {
                                    GBDeviceEvent[] devEvts12 = handler.onAppStart();
                                    devEvts = devEvts12;
                                }
                            } else {
                                devEvts = new GBDeviceEvent[]{null};
                            }
                        } else {
                            try {
                                GBDeviceEvent[] devEvts13 = decodeDictToJSONAppMessage(uuid, buf);
                                devEvts = devEvts13;
                            } catch (JSONException e) {
                                LOG.error(e.getMessage());
                            }
                            if (!uuid.equals(this.currentRunningApp)) {
                                GBDeviceEventAppManagement gbDeviceEventAppManagement = new GBDeviceEventAppManagement();
                                gbDeviceEventAppManagement.uuid = uuid;
                                gbDeviceEventAppManagement.type = GBDeviceEventAppManagement.EventType.START;
                                gbDeviceEventAppManagement.event = GBDeviceEventAppManagement.Event.SUCCESS;
                                GBDeviceEvent[] concatEvents = new GBDeviceEvent[(devEvts != null ? devEvts.length : 0) + 1];
                                concatEvents[0] = gbDeviceEventAppManagement;
                                if (devEvts != null) {
                                    System.arraycopy(devEvts, 0, concatEvents, 1, devEvts.length);
                                }
                                devEvts = concatEvents;
                            }
                        }
                        this.currentRunningApp = uuid;
                        return devEvts;
                    case 2:
                        LOG.info("got APPLICATIONMESSAGE/LAUNCHER (EP " + ((int) endpoint) + ")  REQUEST");
                        GBDeviceEvent[] devEvts14 = {null};
                        return devEvts14;
                    default:
                        return null;
                }
            case 52:
                GBDeviceEvent[] devEvts15 = decodeAppRunState(buf);
                return devEvts15;
            case 2001:
                GBDeviceEvent[] devEvts16 = {decodePing(buf)};
                return devEvts16;
            case 2006:
                decodeAppLogs(buf);
                return null;
            case 3010:
            case 11440:
                GBDeviceEvent[] devEvts17 = decodeAction(buf);
                return devEvts17;
            case 6000:
                byte pebbleCmd6 = buf.get();
                switch (pebbleCmd6) {
                    case 1:
                        GBDeviceEventAppInfo appInfoCmd = new GBDeviceEventAppInfo();
                        int slotCount = buf.getInt();
                        int slotsUsed = buf.getInt();
                        appInfoCmd.apps = new GBDeviceApp[slotsUsed];
                        boolean[] slotInUse = new boolean[slotCount];
                        int i2 = 0;
                        while (i2 < slotsUsed) {
                            buf.getInt();
                            int index = buf.getInt();
                            slotInUse[index] = z;
                            String appName = getFixedString(buf, i);
                            String appCreator = getFixedString(buf, i);
                            int flags = buf.getInt();
                            if ((flags & 16) == 16) {
                                appType = GBDeviceApp.Type.APP_ACTIVITYTRACKER;
                            } else if ((flags & 1) == z) {
                                appType = GBDeviceApp.Type.WATCHFACE;
                            } else {
                                appType = GBDeviceApp.Type.APP_GENERIC;
                            }
                            short appVersion = buf.getShort();
                            appInfoCmd.apps[i2] = new GBDeviceApp(this.tmpUUIDS.get(i2), appName, appCreator, String.valueOf((int) appVersion), appType);
                            i2++;
                            length = length;
                            i = 32;
                            z = true;
                        }
                        int i3 = 0;
                        while (true) {
                            if (i3 < slotCount) {
                                if (slotInUse[i3]) {
                                    i3++;
                                } else {
                                    appInfoCmd.freeSlot = (byte) i3;
                                    LOG.info("found free slot " + i3);
                                }
                            }
                        }
                        GBDeviceEvent[] devEvts18 = {appInfoCmd};
                        return devEvts18;
                    case 2:
                        GBDeviceEventAppManagement deleteRes = new GBDeviceEventAppManagement();
                        deleteRes.type = GBDeviceEventAppManagement.EventType.DELETE;
                        int result = buf.getInt();
                        switch (result) {
                            case 1:
                                deleteRes.event = GBDeviceEventAppManagement.Event.SUCCESS;
                                break;
                            default:
                                deleteRes.event = GBDeviceEventAppManagement.Event.FAILURE;
                                break;
                        }
                        GBDeviceEvent[] devEvts19 = {deleteRes};
                        return devEvts19;
                    case 3:
                    case 4:
                    default:
                        LOG.info("Unknown APPMANAGER event" + ((int) pebbleCmd6));
                        return null;
                    case 5:
                        GBDeviceEventSendBytes sendBytes2 = new GBDeviceEventSendBytes();
                        sendBytes2.encodedBytes = encodeSimpleMessage(ENDPOINT_APPMANAGER, (byte) 1);
                        GBDeviceEvent[] devEvts20 = {sendBytes2};
                        this.tmpUUIDS.clear();
                        int slotsUsed2 = buf.getInt();
                        for (int i4 = 0; i4 < slotsUsed2; i4++) {
                            UUID uuid2 = getUUID(buf);
                            LOG.info("found uuid: " + uuid2);
                            this.tmpUUIDS.add(uuid2);
                        }
                        return devEvts20;
                }
            case 6001:
                GBDeviceEvent[] devEvts21 = {decodeAppFetch(buf)};
                return devEvts21;
            case 6778:
                GBDeviceEvent[] devEvts22 = decodeDatalog(buf, length);
                return devEvts22;
            case ActivityUser.defaultUserStepsGoal /* 8000 */:
                GBDeviceEvent[] devEvts23 = {decodeScreenshot(buf, length)};
                return devEvts23;
            case 10000:
                GBDeviceEvent[] devEvts24 = {decodeAudioStream(buf)};
                return devEvts24;
            case 11000:
                GBDeviceEvent[] devEvts25 = {decodeVoiceControl(buf)};
                return devEvts25;
            default:
                return null;
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public void setForceProtocol(boolean force) {
        LOG.info("setting force protocol to " + force);
        this.mForceProtocol = force;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public void setAlwaysACKPebbleKit(boolean alwaysACKPebbleKit) {
        LOG.info("setting always ACK PebbleKit to " + alwaysACKPebbleKit);
        this.mAlwaysACKPebbleKit = alwaysACKPebbleKit;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public void setEnablePebbleKit(boolean enablePebbleKit) {
        LOG.info("setting enable PebbleKit support to " + enablePebbleKit);
        this.mEnablePebbleKit = enablePebbleKit;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public boolean hasAppMessageHandler(UUID uuid) {
        return this.mAppMessageHandlers.containsKey(uuid);
    }

    private String getFixedString(ByteBuffer buf, int length) {
        byte[] tmp = new byte[length];
        buf.get(tmp, 0, length);
        return new String(tmp).trim();
    }

    private UUID getUUID(ByteBuffer buf) {
        ByteOrder byteOrder = buf.order();
        buf.order(ByteOrder.BIG_ENDIAN);
        long uuid_high = buf.getLong();
        long uuid_low = buf.getLong();
        buf.order(byteOrder);
        return new UUID(uuid_high, uuid_low);
    }
}
