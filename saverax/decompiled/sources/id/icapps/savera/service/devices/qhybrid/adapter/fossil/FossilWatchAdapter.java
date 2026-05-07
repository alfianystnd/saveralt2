package id.icapps.savera.service.devices.qhybrid.adapter.fossil;

import android.bluetooth.BluetoothGatt;
import android.bluetooth.BluetoothGattCharacteristic;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import cyanogenmod.alarmclock.ClockContract;
import id.icapps.savera.BuildConfig;
import id.icapps.savera.C1661R;
import id.icapps.savera.GBApplication;
import id.icapps.savera.activities.devicesettings.DeviceSettingsPreferenceConst;
import id.icapps.savera.database.DBHandler;
import id.icapps.savera.database.DBHelper;
import id.icapps.savera.devices.makibeshr3.MakibesHR3Constants;
import id.icapps.savera.devices.qhybrid.HybridHRActivitySampleProvider;
import id.icapps.savera.devices.qhybrid.NotificationConfiguration;
import id.icapps.savera.devices.qhybrid.PackageConfigHelper;
import id.icapps.savera.entities.HybridHRActivitySample;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.Alarm;
import id.icapps.savera.model.GenericItem;
import id.icapps.savera.service.btle.TransactionBuilder;
import id.icapps.savera.service.devices.qhybrid.QHybridSupport;
import id.icapps.savera.service.devices.qhybrid.adapter.WatchAdapter;
import id.icapps.savera.service.devices.qhybrid.buttonconfig.ConfigFileBuilder;
import id.icapps.savera.service.devices.qhybrid.buttonconfig.ConfigPayload;
import id.icapps.savera.service.devices.qhybrid.file.FileHandle;
import id.icapps.savera.service.devices.qhybrid.parser.ActivityEntry;
import id.icapps.savera.service.devices.qhybrid.parser.ActivityFileParser;
import id.icapps.savera.service.devices.qhybrid.requests.Request;
import id.icapps.savera.service.devices.qhybrid.requests.fossil.FossilRequest;
import id.icapps.savera.service.devices.qhybrid.requests.fossil.RequestMtuRequest;
import id.icapps.savera.service.devices.qhybrid.requests.fossil.SetDeviceStateRequest;
import id.icapps.savera.service.devices.qhybrid.requests.fossil.alarm.AlarmsSetRequest;
import id.icapps.savera.service.devices.qhybrid.requests.fossil.configuration.ConfigurationPutRequest;
import id.icapps.savera.service.devices.qhybrid.requests.fossil.device_info.DeviceInfo;
import id.icapps.savera.service.devices.qhybrid.requests.fossil.device_info.DeviceSecurityVersionInfo;
import id.icapps.savera.service.devices.qhybrid.requests.fossil.device_info.GetDeviceInfoRequest;
import id.icapps.savera.service.devices.qhybrid.requests.fossil.device_info.SupportedFileVersionsInfo;
import id.icapps.savera.service.devices.qhybrid.requests.fossil.file.FileDeleteRequest;
import id.icapps.savera.service.devices.qhybrid.requests.fossil.file.FileLookupAndGetRequest;
import id.icapps.savera.service.devices.qhybrid.requests.fossil.file.FileLookupRequest;
import id.icapps.savera.service.devices.qhybrid.requests.fossil.file.FilePutRequest;
import id.icapps.savera.service.devices.qhybrid.requests.fossil.file.FirmwareFilePutRequest;
import id.icapps.savera.service.devices.qhybrid.requests.fossil.notification.NotificationFilterPutRequest;
import id.icapps.savera.service.devices.qhybrid.requests.fossil.notification.PlayTextNotificationRequest;
import id.icapps.savera.service.devices.qhybrid.requests.misfit.AnimationRequest;
import id.icapps.savera.service.devices.qhybrid.requests.misfit.MoveHandsRequest;
import id.icapps.savera.service.devices.qhybrid.requests.misfit.PlayNotificationRequest;
import id.icapps.savera.service.devices.qhybrid.requests.misfit.ReleaseHandsControlRequest;
import id.icapps.savera.service.devices.qhybrid.requests.misfit.RequestHandControlRequest;
import id.icapps.savera.service.devices.qhybrid.requests.misfit.SaveCalibrationRequest;
import id.icapps.savera.service.devices.sony.wena3.protocol.logic.parsers.OneBytePerSamplePacketParser;
import id.icapps.savera.util.AlarmUtils;
import id.icapps.savera.util.C2505GB;
import id.icapps.savera.util.FileUtils;
import id.icapps.savera.util.UriHelper;
import java.io.BufferedInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.text.DateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.Iterator;
import java.util.TimeZone;
import java.util.UUID;
import kotlin.time.DurationKt;
import org.json.JSONArray;
import org.json.JSONException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes10.dex */
public class FossilWatchAdapter extends WatchAdapter {
    public static final String ITEM_BUTTONS = "BUTTONS";
    public final String CONFIG_ITEM_BUTTONS;
    private final String CONFIG_ITEM_STEP_GOAL;
    private final String CONFIG_ITEM_TIMEZONE_OFFSET;
    private final String CONFIG_ITEM_VIBRATION_STRENGTH;
    private final String ITEM_MTU;
    protected final Logger LOG;
    private int MTU;
    private final int REQUEST_TIMEOUT;
    protected FossilRequest fossilRequest;
    private int lastButtonIndex;
    private ArrayList<Request> requestQueue;
    private Runnable requestTimeoutRunnable;
    SupportedFileVersionsInfo supportedFileVersions;
    private Handler timeoutHandler;
    private Looper timeoutLooper;
    protected Thread timeoutThread;

    public FossilWatchAdapter(QHybridSupport deviceSupport) {
        super(deviceSupport);
        this.requestQueue = new ArrayList<>();
        this.MTU = 23;
        this.ITEM_MTU = "MTU";
        this.CONFIG_ITEM_STEP_GOAL = "step_goal";
        this.CONFIG_ITEM_VIBRATION_STRENGTH = DeviceSettingsPreferenceConst.PREF_VIBRATION_STRENGH_PERCENTAGE;
        this.CONFIG_ITEM_TIMEZONE_OFFSET = ClockContract.CitiesColumns.TIMEZONE_OFFSET;
        this.CONFIG_ITEM_BUTTONS = "buttons";
        this.lastButtonIndex = -1;
        this.LOG = LoggerFactory.getLogger(getClass().getSimpleName());
        this.REQUEST_TIMEOUT = OneBytePerSamplePacketParser.ONE_MINUTE_IN_MS;
        this.timeoutLooper = null;
        this.timeoutThread = new Thread(new Runnable() { // from class: id.icapps.savera.service.devices.qhybrid.adapter.fossil.FossilWatchAdapter.1
            @Override // java.lang.Runnable
            public void run() {
                Looper.prepare();
                FossilWatchAdapter.this.timeoutLooper = Looper.myLooper();
                FossilWatchAdapter.this.timeoutHandler = new Handler(FossilWatchAdapter.this.timeoutLooper);
                Looper.loop();
            }
        });
        this.requestTimeoutRunnable = new Runnable() { // from class: id.icapps.savera.service.devices.qhybrid.adapter.fossil.FossilWatchAdapter.2
            @Override // java.lang.Runnable
            public void run() {
                String requestName = "unknown";
                if (FossilWatchAdapter.this.fossilRequest != null) {
                    requestName = FossilWatchAdapter.this.fossilRequest.getName();
                }
                FossilWatchAdapter.this.log(String.format("Request %s timed out, queing next request", requestName));
                FossilWatchAdapter.this.fossilRequest = null;
                FossilWatchAdapter.this.queueNextRequest();
            }
        };
    }

    @Override // id.icapps.savera.service.devices.qhybrid.adapter.WatchAdapter
    public void initialize() {
        this.timeoutThread.start();
        playPairingAnimation();
        queueWrite(new RequestMtuRequest(512), false);
        getDeviceInfos();
    }

    @Override // id.icapps.savera.service.devices.qhybrid.adapter.WatchAdapter
    public void dispose() {
        if (this.timeoutLooper != null) {
            this.timeoutHandler.removeCallbacks(this.requestTimeoutRunnable);
            this.timeoutLooper.quit();
        }
        super.dispose();
    }

    private void restartRequestTimeout() {
        if (this.timeoutLooper == null) {
            return;
        }
        stopRequestTimeout();
        log("restarting request timeout");
        this.timeoutHandler.postDelayed(this.requestTimeoutRunnable, 60000L);
    }

    private void stopRequestTimeout() {
        if (this.timeoutLooper == null) {
            return;
        }
        this.timeoutHandler.removeCallbacks(this.requestTimeoutRunnable);
        log("stopped request timeout");
    }

    public short getSupportedFileVersion(FileHandle handle) {
        return this.supportedFileVersions.getSupportedFileVersion(handle);
    }

    protected void initializeWithSupportedFileVersions() {
        syncConfiguration();
        syncNotificationSettings();
        syncButtonSettings();
        queueWrite(new SetDeviceStateRequest(GBDevice.State.INITIALIZED), false);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void getDeviceInfos() {
        queueWrite(new GetDeviceInfoRequest(this) { // from class: id.icapps.savera.service.devices.qhybrid.adapter.fossil.FossilWatchAdapter.3
            @Override // id.icapps.savera.service.devices.qhybrid.requests.fossil.device_info.GetDeviceInfoRequest
            public void handleDeviceInfos(DeviceInfo[] deviceInfos) {
                for (DeviceInfo info : deviceInfos) {
                    if (info instanceof SupportedFileVersionsInfo) {
                        FossilWatchAdapter.this.supportedFileVersions = (SupportedFileVersionsInfo) info;
                    } else if (info instanceof DeviceSecurityVersionInfo) {
                        FossilWatchAdapter.this.getDeviceSupport().getDevice().addDeviceInfo(new GenericItem("DEVICE_SECURITY_VERSION", info.toString()));
                    }
                }
                FossilWatchAdapter.this.initializeWithSupportedFileVersions();
            }
        });
    }

    private void syncButtonSettings() {
        String buttonConfig = getDeviceSpecificPreferences().getString("buttons", null);
        getDeviceSupport().getDevice().addDeviceInfo(new GenericItem(ITEM_BUTTONS, buttonConfig));
        overwriteButtons(buttonConfig);
    }

    @Override // id.icapps.savera.service.devices.qhybrid.adapter.WatchAdapter
    public void onCharacteristicWrite(BluetoothGatt gatt, BluetoothGattCharacteristic characteristic, int status) {
        if (status != 0) {
            if (characteristic.getUuid().toString().equals("3dda0005-957f-7d4a-34a6-74696673696d")) {
                C2505GB.log("authentication failed", 3, null);
                setDeviceState(GBDevice.State.AUTHENTICATION_REQUIRED);
                this.requestQueue.clear();
            }
            log("characteristic write failed: " + status);
            if (BuildConfig.DEBUG) {
                C2505GB.toast(this.fossilRequest.getName() + " characteristic write failed: " + status, 0, 3);
            }
            this.fossilRequest = null;
            queueNextRequest();
        }
    }

    @Override // id.icapps.savera.service.devices.qhybrid.adapter.WatchAdapter
    public void onConnectionStateChange(BluetoothGatt gatt, int status, int newState) {
        log("status " + status + " newState: " + newState);
        if (newState != 2) {
            log("status " + newState + "  clearing queue...");
            this.requestQueue.clear();
            this.fossilRequest = null;
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public SharedPreferences getDeviceSpecificPreferences() {
        return GBApplication.getDeviceSpecificSharedPrefs(getDeviceSupport().getDevice().getAddress());
    }

    private void syncConfiguration() {
        SharedPreferences preferences = getDeviceSpecificPreferences();
        int stepGoal = preferences.getInt("step_goal", DurationKt.NANOS_IN_MILLIS);
        byte vibrationStrength = (byte) preferences.getInt(DeviceSettingsPreferenceConst.PREF_VIBRATION_STRENGH_PERCENTAGE, 100);
        int timezoneOffset = preferences.getInt(ClockContract.CitiesColumns.TIMEZONE_OFFSET, 0);
        GBDevice device = getDeviceSupport().getDevice();
        device.addDeviceInfo(new GenericItem(QHybridSupport.ITEM_STEP_GOAL, String.valueOf(stepGoal)));
        device.addDeviceInfo(new GenericItem(QHybridSupport.ITEM_VIBRATION_STRENGTH, String.valueOf((int) vibrationStrength)));
        device.addDeviceInfo(new GenericItem(QHybridSupport.ITEM_TIMEZONE_OFFSET, String.valueOf(timezoneOffset)));
        queueWrite(new ConfigurationPutRequest(new ConfigurationPutRequest.ConfigItem[]{new ConfigurationPutRequest.DailyStepGoalConfigItem(stepGoal), new ConfigurationPutRequest.VibrationStrengthConfigItem(Byte.valueOf(vibrationStrength)), new ConfigurationPutRequest.TimezoneOffsetConfigItem(Short.valueOf((short) timezoneOffset))}, this));
        setTime();
    }

    public int getMTU() {
        if (this.MTU < 0) {
            throw new RuntimeException("MTU not configured");
        }
        return this.MTU;
    }

    @Override // id.icapps.savera.service.devices.qhybrid.adapter.WatchAdapter
    public void playPairingAnimation() {
        queueWrite((Request) new AnimationRequest(), false);
    }

    @Override // id.icapps.savera.service.devices.qhybrid.adapter.WatchAdapter
    public void playNotification(NotificationConfiguration config) {
        if (config.getPackageName() == null) {
            log("package name in notification not set");
        } else {
            queueWrite((FossilRequest) new PlayTextNotificationRequest(config.getPackageName(), this), false);
        }
    }

    @Override // id.icapps.savera.service.devices.qhybrid.adapter.WatchAdapter
    public void setTime() {
        queueWrite((FossilRequest) new ConfigurationPutRequest(generateTimeConfigItemNow(), this), false);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public ConfigurationPutRequest.TimeConfigItem generateTimeConfigItemNow() {
        long millis = System.currentTimeMillis();
        TimeZone zone = new GregorianCalendar().getTimeZone();
        return new ConfigurationPutRequest.TimeConfigItem((int) ((millis / 1000) + (getDeviceSupport().getTimeOffset() * 60)), (short) (millis % 1000), (short) (zone.getOffset(millis) / OneBytePerSamplePacketParser.ONE_MINUTE_IN_MS));
    }

    @Override // id.icapps.savera.service.devices.qhybrid.adapter.WatchAdapter
    public void overwriteButtons(String jsonConfigString) {
        if (jsonConfigString == null) {
            return;
        }
        try {
            getDeviceSpecificPreferences().edit().putString("buttons", jsonConfigString).apply();
            JSONArray buttonConfigJson = new JSONArray(jsonConfigString);
            ConfigPayload[] payloads = new ConfigPayload[buttonConfigJson.length()];
            for (int i = 0; i < buttonConfigJson.length(); i++) {
                try {
                    payloads[i] = ConfigPayload.valueOf(buttonConfigJson.getString(i));
                } catch (IllegalArgumentException e) {
                    payloads[i] = ConfigPayload.FORWARD_TO_PHONE;
                }
            }
            ConfigFileBuilder builder = new ConfigFileBuilder(payloads);
            FilePutRequest fileUploadRequets = new FilePutRequest(FileHandle.SETTINGS_BUTTONS, builder.build(true), this) { // from class: id.icapps.savera.service.devices.qhybrid.adapter.fossil.FossilWatchAdapter.4
                @Override // id.icapps.savera.service.devices.qhybrid.requests.fossil.file.FilePutRawRequest
                public void onFilePut(boolean success) {
                    if (success) {
                        C2505GB.toast("successfully overwritten button settings", 0, 1);
                    } else {
                        C2505GB.toast("error overwriting button settings", 0, 1);
                    }
                }
            };
            queueWrite(fileUploadRequets);
        } catch (JSONException e2) {
            C2505GB.log("error", 3, e2);
        }
    }

    @Override // id.icapps.savera.service.devices.qhybrid.adapter.WatchAdapter
    public void setActivityHand(double progress) {
        queueWrite((FossilRequest) new ConfigurationPutRequest(new ConfigurationPutRequest.CurrentStepCountConfigItem(Integer.valueOf(Math.min(999999, (int) (1000000.0d * progress)))), this), false);
    }

    @Override // id.icapps.savera.service.devices.qhybrid.adapter.WatchAdapter
    public void setHands(MoveHandsRequest.MovementConfiguration movement) {
        queueWrite((Request) new MoveHandsRequest(movement), false);
    }

    @Override // id.icapps.savera.service.devices.qhybrid.adapter.WatchAdapter
    public void saveCalibration() {
        queueWrite(new SaveCalibrationRequest());
    }

    @Override // id.icapps.savera.service.devices.qhybrid.adapter.WatchAdapter
    public void vibrate(PlayNotificationRequest.VibrationType vibration) {
    }

    @Override // id.icapps.savera.service.devices.qhybrid.adapter.WatchAdapter
    public void vibrateFindMyDevicePattern() {
    }

    @Override // id.icapps.savera.service.devices.qhybrid.adapter.WatchAdapter
    public void requestHandsControl() {
        queueWrite((Request) new RequestHandControlRequest(), false);
    }

    @Override // id.icapps.savera.service.devices.qhybrid.adapter.WatchAdapter
    public void releaseHandsControl() {
        queueWrite((Request) new ReleaseHandsControlRequest(), false);
    }

    @Override // id.icapps.savera.service.devices.qhybrid.adapter.WatchAdapter
    public void setStepGoal(int stepGoal) {
        getDeviceSpecificPreferences().edit().putInt("step_goal", stepGoal).apply();
        queueWrite((FossilRequest) new ConfigurationPutRequest(new ConfigurationPutRequest.DailyStepGoalConfigItem(stepGoal), this) { // from class: id.icapps.savera.service.devices.qhybrid.adapter.fossil.FossilWatchAdapter.5
            @Override // id.icapps.savera.service.devices.qhybrid.requests.fossil.file.FilePutRawRequest
            public void onFilePut(boolean success) {
                if (success) {
                    C2505GB.toast("successfully updated step goal", 0, 1);
                } else {
                    C2505GB.toast("error updating step goal", 0, 1);
                }
            }
        }, false);
    }

    @Override // id.icapps.savera.service.devices.qhybrid.adapter.WatchAdapter
    public void setVibrationStrength(short strength) {
        getDeviceSpecificPreferences().edit().putInt(DeviceSettingsPreferenceConst.PREF_VIBRATION_STRENGH_PERCENTAGE, (byte) strength).apply();
        ConfigurationPutRequest.ConfigItem vibrationItem = new ConfigurationPutRequest.VibrationStrengthConfigItem(Byte.valueOf((byte) strength));
        queueWrite((FossilRequest) new ConfigurationPutRequest(new ConfigurationPutRequest.ConfigItem[]{vibrationItem}, this) { // from class: id.icapps.savera.service.devices.qhybrid.adapter.fossil.FossilWatchAdapter.6
            @Override // id.icapps.savera.service.devices.qhybrid.requests.fossil.file.FilePutRawRequest
            public void onFilePut(boolean success) {
                if (success) {
                    C2505GB.toast("successfully updated vibration strength", 0, 1);
                } else {
                    C2505GB.toast("error updating vibration strength", 0, 1);
                }
            }
        }, false);
    }

    @Override // id.icapps.savera.service.devices.qhybrid.adapter.WatchAdapter
    public void syncNotificationSettings() {
        log("syncing notification settings...");
        try {
            PackageConfigHelper helper = new PackageConfigHelper(getContext());
            ArrayList<NotificationConfiguration> configurations = helper.getNotificationConfigurations();
            if (configurations.size() == 1) {
                configurations.add(configurations.get(0));
            }
            queueWrite((FossilRequest) new NotificationFilterPutRequest(configurations, this) { // from class: id.icapps.savera.service.devices.qhybrid.adapter.fossil.FossilWatchAdapter.7
                @Override // id.icapps.savera.service.devices.qhybrid.requests.fossil.file.FilePutRawRequest
                public void onFilePut(boolean success) {
                    super.onFilePut(success);
                    if (!success) {
                        C2505GB.toast("error writing notification settings", 0, 3);
                        FossilWatchAdapter.this.getDeviceSupport().getDevice().setState(GBDevice.State.NOT_CONNECTED);
                        FossilWatchAdapter.this.getDeviceSupport().getDevice().sendDeviceUpdateIntent(FossilWatchAdapter.this.getContext());
                    }
                    FossilWatchAdapter.this.getDeviceSupport().getDevice().setState(GBDevice.State.INITIALIZED);
                    FossilWatchAdapter.this.getDeviceSupport().getDevice().sendDeviceUpdateIntent(FossilWatchAdapter.this.getContext());
                }
            }, false);
        } catch (Exception e) {
            C2505GB.log("error", 3, e);
        }
    }

    @Override // id.icapps.savera.service.devices.qhybrid.adapter.WatchAdapter
    public void onTestNewFunction() {
        queueWrite(new FilePutRequest(FileHandle.HAND_ACTIONS, new byte[]{1, 0, 8, 1, 1, 36, 0, MakibesHR3Constants.CMD_85, 1, 48, 82, -1, 38, 0, 3, 0, 9, 4, 1, 3, -96, 0, 0, -96, 0, 0, 8, 1, 5, 0, MakibesHR3Constants.CMD_SET_DATE_TIME, 0, 2, 9, 4, 1, 3, 0, 36, 0, 0, 36, 0, 8, 1, 80, 0, 1, 0, 31, -66, -76, 27}, this));
    }

    @Override // id.icapps.savera.service.devices.qhybrid.adapter.WatchAdapter
    public void setTimezoneOffsetMinutes(short offset) {
        getDeviceSpecificPreferences().edit().putInt(ClockContract.CitiesColumns.TIMEZONE_OFFSET, offset).apply();
        queueWrite(new ConfigurationPutRequest(new ConfigurationPutRequest.TimezoneOffsetConfigItem(Short.valueOf(offset)), this) { // from class: id.icapps.savera.service.devices.qhybrid.adapter.fossil.FossilWatchAdapter.8
            @Override // id.icapps.savera.service.devices.qhybrid.requests.fossil.file.FilePutRawRequest
            public void onFilePut(boolean success) {
                super.onFilePut(success);
                if (success) {
                    C2505GB.toast("successfully updated timezone", 0, 1);
                } else {
                    C2505GB.toast("error updating timezone", 0, 3);
                }
            }
        });
    }

    @Override // id.icapps.savera.service.devices.qhybrid.adapter.WatchAdapter
    public void onInstallApp(Uri uri) {
        UriHelper uriHelper = null;
        try {
            uriHelper = UriHelper.get(uri, getContext());
        } catch (IOException e) {
            C2505GB.toast(getContext(), "Could not open firmare: " + e.getMessage(), 1, 3, e);
        }
        if (uriHelper != null) {
            try {
                InputStream in = new BufferedInputStream(uriHelper.openInputStream());
                try {
                    byte[] firmwareBytes = FileUtils.readAll(in, 2072576L);
                    queueWrite(new FirmwareFilePutRequest(firmwareBytes, this));
                    in.close();
                } finally {
                }
            } catch (Exception e2) {
                C2505GB.toast(getContext(), "Firmware cannot be installed: " + e2.getMessage(), 1, 3, e2);
            }
        }
    }

    @Override // id.icapps.savera.service.devices.qhybrid.adapter.WatchAdapter
    public boolean supportsFindDevice() {
        return false;
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    @Override // id.icapps.savera.service.devices.qhybrid.adapter.WatchAdapter
    public boolean supportsExtendedVibration() {
        char c;
        String modelNumber = getDeviceSupport().getDevice().getModel();
        switch (modelNumber.hashCode()) {
            case -2124198479:
                if (modelNumber.equals("IV.0.0")) {
                    c = 1;
                    break;
                }
                c = 65535;
                break;
            case -1771413457:
                if (modelNumber.equals("VA.0.0")) {
                    c = 4;
                    break;
                }
                c = 65535;
                break;
            case -1742784306:
                if (modelNumber.equals("WA.0.0")) {
                    c = 3;
                    break;
                }
                c = 65535;
                break;
            case 2020235855:
                if (modelNumber.equals("DN.1.0")) {
                    c = 2;
                    break;
                }
                c = 65535;
                break;
            case 2132904456:
                if (modelNumber.equals("HL.0.0")) {
                    c = 5;
                    break;
                }
                c = 65535;
                break;
            case 2143063187:
                if (modelNumber.equals("HW.0.0")) {
                    c = 0;
                    break;
                }
                c = 65535;
                break;
            default:
                c = 65535;
                break;
        }
        switch (c) {
            case 0:
            case 1:
            case 2:
            case 3:
            case 4:
                return true;
            case 5:
                return false;
            default:
                throw new UnsupportedOperationException("model " + modelNumber + " not supported");
        }
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    @Override // id.icapps.savera.service.devices.qhybrid.adapter.WatchAdapter
    public boolean supportsActivityHand() {
        char c;
        String modelNumber = getDeviceSupport().getDevice().getModel();
        switch (modelNumber.hashCode()) {
            case -2124198479:
                if (modelNumber.equals("IV.0.0")) {
                    c = 2;
                    break;
                }
                c = 65535;
                break;
            case -1771413457:
                if (modelNumber.equals("VA.0.0")) {
                    c = 5;
                    break;
                }
                c = 65535;
                break;
            case -1742784306:
                if (modelNumber.equals("WA.0.0")) {
                    c = 4;
                    break;
                }
                c = 65535;
                break;
            case 2020235855:
                if (modelNumber.equals("DN.1.0")) {
                    c = 3;
                    break;
                }
                c = 65535;
                break;
            case 2132904456:
                if (modelNumber.equals("HL.0.0")) {
                    c = 1;
                    break;
                }
                c = 65535;
                break;
            case 2143063187:
                if (modelNumber.equals("HW.0.0")) {
                    c = 0;
                    break;
                }
                c = 65535;
                break;
            default:
                c = 65535;
                break;
        }
        switch (c) {
            case 0:
                return true;
            case 1:
            case 2:
            case 3:
            case 4:
            case 5:
                return false;
            default:
                throw new UnsupportedOperationException("Model " + modelNumber + " not supported");
        }
    }

    @Override // id.icapps.savera.service.devices.qhybrid.adapter.WatchAdapter
    public void onFetchActivityData() {
        queueWrite(new FileLookupAndGetRequest(FileHandle.ACTIVITY_FILE, this) { // from class: id.icapps.savera.service.devices.qhybrid.adapter.fossil.FossilWatchAdapter.9
            @Override // id.icapps.savera.service.devices.qhybrid.requests.fossil.file.FileLookupAndGetRequest
            public void handleFileData(byte[] fileData) {
                DBHandler dbHandler;
                try {
                    dbHandler = GBApplication.acquireDB();
                } catch (Exception e) {
                    ex = e;
                }
                try {
                    try {
                        ActivityFileParser parser = new ActivityFileParser();
                        try {
                            ArrayList<ActivityEntry> entries = parser.parseFile(fileData);
                            HybridHRActivitySampleProvider provider = new HybridHRActivitySampleProvider(FossilWatchAdapter.this.getDeviceSupport().getDevice(), dbHandler.getDaoSession());
                            HybridHRActivitySample[] samples = new HybridHRActivitySample[entries.size()];
                            Long userId = DBHelper.getUser(dbHandler.getDaoSession()).getId();
                            Long deviceId = DBHelper.getDevice(FossilWatchAdapter.this.getDeviceSupport().getDevice(), dbHandler.getDaoSession()).getId();
                            for (int i = 0; i < entries.size(); i++) {
                                samples[i] = entries.get(i).toDAOActivitySample(userId.longValue(), deviceId.longValue());
                            }
                            provider.addGBActivitySamples(samples);
                            FossilWatchAdapter.this.queueWrite(new FileDeleteRequest(getHandle()));
                            C2505GB.updateTransferNotification(null, "", false, 100, FossilWatchAdapter.this.getContext());
                            C2505GB.signalActivityDataFinish(FossilWatchAdapter.this.getDeviceSupport().getDevice());
                            FossilWatchAdapter.this.LOG.debug("Synchronized activity data");
                            if (dbHandler != null) {
                                dbHandler.close();
                            }
                        } catch (Throwable th) {
                            th = th;
                            Throwable th2 = th;
                            if (dbHandler == null) {
                                throw th2;
                            }
                            try {
                                dbHandler.close();
                                throw th2;
                            } catch (Throwable th3) {
                                th2.addSuppressed(th3);
                                throw th2;
                            }
                        }
                    } catch (Exception e2) {
                        ex = e2;
                        C2505GB.toast(FossilWatchAdapter.this.getContext(), "Error saving steps data: " + ex.getLocalizedMessage(), 1, 3);
                        FossilWatchAdapter.this.LOG.error("Error saving steps data: ", (Throwable) ex);
                        C2505GB.updateTransferNotification(null, "Data transfer failed", false, 0, FossilWatchAdapter.this.getContext());
                        FossilWatchAdapter.this.getDeviceSupport().getDevice().unsetBusyTask();
                        FossilWatchAdapter.this.getDeviceSupport().getDevice().sendDeviceUpdateIntent(FossilWatchAdapter.this.getContext());
                    }
                    FossilWatchAdapter.this.getDeviceSupport().getDevice().unsetBusyTask();
                    FossilWatchAdapter.this.getDeviceSupport().getDevice().sendDeviceUpdateIntent(FossilWatchAdapter.this.getContext());
                } catch (Throwable th4) {
                    th = th4;
                }
            }

            @Override // id.icapps.savera.service.devices.qhybrid.requests.fossil.file.FileLookupRequest
            public void handleFileLookupError(FileLookupRequest.FILE_LOOKUP_ERROR error) {
                if (error == FileLookupRequest.FILE_LOOKUP_ERROR.FILE_EMPTY) {
                    FossilWatchAdapter.this.LOG.debug("No activity data to sync");
                }
                FossilWatchAdapter.this.getDeviceSupport().getDevice().unsetBusyTask();
                C2505GB.updateTransferNotification(null, "", false, 100, FossilWatchAdapter.this.getContext());
                FossilWatchAdapter.this.getDeviceSupport().getDevice().sendDeviceUpdateIntent(FossilWatchAdapter.this.getContext());
            }
        });
    }

    @Override // id.icapps.savera.service.devices.qhybrid.adapter.WatchAdapter
    public void onSetAlarms(ArrayList<? extends Alarm> alarms) {
        if (alarms.toArray().length == 1 && alarms.get(0).getRepetition() == 0) {
            Alarm oneshot = alarms.get(0);
            alarms = (ArrayList) AlarmUtils.mergeOneshotToDeviceAlarms(getDeviceSupport().getDevice(), (id.icapps.savera.entities.Alarm) oneshot, 5);
        }
        ArrayList<id.icapps.savera.service.devices.qhybrid.requests.fossil.alarm.Alarm> activeAlarms = new ArrayList<>();
        Iterator<? extends Alarm> it = alarms.iterator();
        while (it.hasNext()) {
            Alarm alarm = it.next();
            if (alarm.getEnabled() && !alarm.getUnused()) {
                if (alarm.getRepetition() == 0) {
                    activeAlarms.add(new id.icapps.savera.service.devices.qhybrid.requests.fossil.alarm.Alarm((byte) alarm.getMinute(), (byte) alarm.getHour(), alarm.getTitle(), alarm.getDescription()));
                } else {
                    int repitition = alarm.getRepetition();
                    activeAlarms.add(new id.icapps.savera.service.devices.qhybrid.requests.fossil.alarm.Alarm((byte) alarm.getMinute(), (byte) alarm.getHour(), (byte) ((repitition << 1) | ((repitition >> 6) & 1)), alarm.getTitle(), alarm.getDescription()));
                }
            }
        }
        queueWrite(new AlarmsSetRequest((id.icapps.savera.service.devices.qhybrid.requests.fossil.alarm.Alarm[]) activeAlarms.toArray(new id.icapps.savera.service.devices.qhybrid.requests.fossil.alarm.Alarm[0]), this) { // from class: id.icapps.savera.service.devices.qhybrid.adapter.fossil.FossilWatchAdapter.10
            @Override // id.icapps.savera.service.devices.qhybrid.requests.fossil.file.FilePutRawRequest
            public void onFilePut(boolean success) {
                super.onFilePut(success);
                if (success) {
                    C2505GB.toast(FossilWatchAdapter.this.getContext().getString(C1661R.string.user_feedback_miband_set_alarms_ok), 0, 1);
                } else {
                    C2505GB.toast(FossilWatchAdapter.this.getContext().getString(C1661R.string.user_feedback_miband_set_alarms_failed), 0, 1);
                }
            }
        });
    }

    @Override // id.icapps.savera.service.devices.qhybrid.adapter.WatchAdapter
    public void onSendConfiguration(String config) {
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    @Override // id.icapps.savera.service.devices.qhybrid.adapter.WatchAdapter
    public boolean onCharacteristicChanged(BluetoothGatt gatt, BluetoothGattCharacteristic characteristic) {
        char c;
        boolean requestFinished;
        String uuid = characteristic.getUuid().toString();
        switch (uuid.hashCode()) {
            case -1648524010:
                if (uuid.equals("3dda0002-957f-7d4a-34a6-74696673696d")) {
                    c = 2;
                    break;
                }
                c = 65535;
                break;
            case -955422313:
                if (uuid.equals("3dda0003-957f-7d4a-34a6-74696673696d")) {
                    c = 5;
                    break;
                }
                c = 65535;
                break;
            case -262320616:
                if (uuid.equals("3dda0004-957f-7d4a-34a6-74696673696d")) {
                    c = 3;
                    break;
                }
                c = 65535;
                break;
            case 430781081:
                if (uuid.equals("3dda0005-957f-7d4a-34a6-74696673696d")) {
                    c = 4;
                    break;
                }
                c = 65535;
                break;
            case 1123882778:
                if (uuid.equals("3dda0006-957f-7d4a-34a6-74696673696d")) {
                    c = 0;
                    break;
                }
                c = 65535;
                break;
            case 2038735401:
                if (uuid.equals("00002a37-0000-1000-8000-00805f9b34fb")) {
                    c = 1;
                    break;
                }
                c = 65535;
                break;
            default:
                c = 65535;
                break;
        }
        switch (c) {
            case 0:
                handleBackgroundCharacteristic(characteristic);
                return true;
            case 1:
                handleHeartRateCharacteristic(characteristic);
                return true;
            case 2:
            case 3:
            case 4:
            case 5:
                if (this.fossilRequest != null) {
                    try {
                        if (characteristic.getUuid().toString().equals("3dda0003-957f-7d4a-34a6-74696673696d")) {
                            byte requestType = (byte) (characteristic.getValue()[0] & 15);
                            if (requestType != 10) {
                                this.fossilRequest.getType();
                            }
                        }
                        this.fossilRequest.handleResponse(characteristic);
                        requestFinished = this.fossilRequest.isFinished();
                    } catch (RuntimeException e) {
                        if (characteristic.getUuid().toString().equals("3dda0005-957f-7d4a-34a6-74696673696d")) {
                            C2505GB.log("authentication failed", 3, e);
                        } else {
                            C2505GB.log("error", 3, e);
                            if (BuildConfig.DEBUG) {
                                C2505GB.toast(this.fossilRequest.getName() + " failed", 0, 3);
                            }
                        }
                        requestFinished = true;
                    }
                    if (!requestFinished) {
                        return true;
                    }
                    log(this.fossilRequest.getName() + " finished");
                    this.fossilRequest = null;
                    stopRequestTimeout();
                }
                queueNextRequest();
                return true;
            default:
                return true;
        }
    }

    public void handleHeartRateCharacteristic(BluetoothGattCharacteristic characteristic) {
    }

    @Override // id.icapps.savera.service.devices.qhybrid.adapter.WatchAdapter
    public void onFindDevice(boolean start) {
        try {
            if (!supportsExtendedVibration()) {
                if (start) {
                    new TransactionBuilder("vibrate find").write(getDeviceSupport().getCharacteristic(UUID.fromString("3dda0005-957f-7d4a-34a6-74696673696d")), new byte[]{1, 4, 48, MakibesHR3Constants.CMD_SET_SEDENTARY_REMINDER, 0, 0}).queue(getDeviceSupport().getQueue());
                } else {
                    new TransactionBuilder("vibrate find").write(getDeviceSupport().getCharacteristic(UUID.fromString("3dda0005-957f-7d4a-34a6-74696673696d")), new byte[]{2, 5, 4}).queue(getDeviceSupport().getQueue());
                }
            }
        } catch (UnsupportedOperationException e) {
            C2505GB.log("error", 3, e);
        }
        if (start && getDeviceSupport().searchDevice) {
            return;
        }
        getDeviceSupport().searchDevice = start;
        if (start) {
            new Thread(new Runnable() { // from class: id.icapps.savera.service.devices.qhybrid.adapter.fossil.FossilWatchAdapter.11
                @Override // java.lang.Runnable
                public void run() {
                    while (FossilWatchAdapter.this.getDeviceSupport().searchDevice) {
                        FossilWatchAdapter.this.vibrateFindMyDevicePattern();
                        try {
                            Thread.sleep(2500L);
                        } catch (InterruptedException e2) {
                            C2505GB.log("error", 3, e2);
                        }
                    }
                }
            }).start();
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void handleBackgroundCharacteristic(BluetoothGattCharacteristic characteristic) {
        byte[] value = characteristic.getValue();
        switch (value[1]) {
            case 2:
                byte b = value[2];
                getDeviceSupport().getDevice().addDeviceInfo(new GenericItem(QHybridSupport.ITEM_LAST_HEARTBEAT, DateFormat.getTimeInstance().format(new Date())));
                return;
            case 5:
                if (value.length != 4) {
                    throw new RuntimeException("wrong button message");
                }
                int action = value[3];
                String actionString = "SINGLE";
                if (action == 3) {
                    actionString = "DOUBLE";
                } else if (action == 4) {
                    actionString = "LONG";
                }
                log(actionString + " button press");
                Intent i = new Intent(QHybridSupport.QHYBRID_EVENT_MULTI_BUTTON_PRESS);
                i.putExtra("ACTION", actionString);
                getContext().sendBroadcast(i);
                return;
            case 8:
                if (value.length != 12) {
                    throw new RuntimeException("wrong button message");
                }
                int index = value[2] & 255;
                int button = (value[9] >> 4) & 255;
                if (index != this.lastButtonIndex) {
                    this.lastButtonIndex = index;
                    log("Button press on button " + button);
                    Intent i2 = new Intent(QHybridSupport.QHYBRID_EVENT_BUTTON_PRESS);
                    i2.setPackage(BuildConfig.APPLICATION_ID);
                    i2.putExtra("BUTTON", button);
                    getContext().sendBroadcast(i2);
                    return;
                }
                return;
            default:
                return;
        }
    }

    @Override // id.icapps.savera.service.devices.qhybrid.adapter.WatchAdapter
    public void onMtuChanged(BluetoothGatt gatt, int mtu, int status) {
        super.onMtuChanged(gatt, mtu, status);
        if (this.MTU == mtu) {
            log("MTU changed, same value tho");
            return;
        }
        log("MTU changed: " + mtu);
        this.MTU = mtu;
        getDeviceSupport().getDevice().addDeviceInfo(new GenericItem("MTU", String.valueOf(mtu)));
        getDeviceSupport().getDevice().sendDeviceUpdateIntent(getContext());
        ((RequestMtuRequest) this.fossilRequest).setFinished(true);
        queueNextRequest();
    }

    public void queueWrite(RequestMtuRequest request, boolean priorise) {
        log("is connected: " + getDeviceSupport().isConnected());
        if (!getDeviceSupport().isConnected()) {
            log("dropping requetst " + request.getName());
        } else {
            new TransactionBuilder("requestMtu").requestMtu(512).queue(getDeviceSupport().getQueue());
            this.fossilRequest = request;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void log(String message) {
        this.LOG.debug(message);
    }

    public void queueWrite(SetDeviceStateRequest request, boolean priorise) {
        if (this.fossilRequest != null && !this.fossilRequest.isFinished()) {
            log("queing request: " + request.getName());
            if (priorise) {
                this.requestQueue.add(0, request);
                return;
            } else {
                this.requestQueue.add(request);
                return;
            }
        }
        log("setting device state: " + request.getDeviceState());
        setDeviceState(request.getDeviceState());
        queueNextRequest();
    }

    private void setDeviceState(GBDevice.State state) {
        getDeviceSupport().getDevice().setState(state);
        getDeviceSupport().getDevice().sendDeviceUpdateIntent(getContext(), GBDevice.DeviceUpdateSubject.DEVICE_STATE);
    }

    public void queueWrite(FossilRequest request, boolean priorise) {
        log("is connected: " + getDeviceSupport().isConnected());
        if (!getDeviceSupport().isConnected()) {
            log("dropping requetst " + request.getName());
            return;
        }
        if (this.fossilRequest != null && !this.fossilRequest.isFinished()) {
            log("queing request: " + request.getName());
            if (priorise) {
                this.requestQueue.add(0, request);
                return;
            } else {
                this.requestQueue.add(request);
                return;
            }
        }
        log("executing request: " + request.getName());
        restartRequestTimeout();
        this.fossilRequest = request;
        new TransactionBuilder(request.getClass().getSimpleName()).write(getDeviceSupport().getCharacteristic(request.getRequestUUID()), request.getRequestData()).queue(getDeviceSupport().getQueue());
        if (request.isFinished()) {
            this.fossilRequest = null;
            stopRequestTimeout();
            queueNextRequest();
        }
    }

    public void queueWrite(Request request, boolean priorise) {
        log("is connected: " + getDeviceSupport().isConnected());
        if (!getDeviceSupport().isConnected()) {
            log("dropping requetst " + request.getName());
            return;
        }
        restartRequestTimeout();
        new TransactionBuilder(request.getClass().getSimpleName()).write(getDeviceSupport().getCharacteristic(request.getRequestUUID()), request.getRequestData()).queue(getDeviceSupport().getQueue());
        queueNextRequest();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void queueWrite(Request request) {
        log("is connected: " + getDeviceSupport().isConnected());
        if (!getDeviceSupport().isConnected()) {
            log("dropping requetst " + request.getName());
            return;
        }
        if (request instanceof SetDeviceStateRequest) {
            queueWrite((SetDeviceStateRequest) request, false);
            return;
        }
        if (request instanceof RequestMtuRequest) {
            queueWrite((RequestMtuRequest) request, false);
        } else if (!(request instanceof FossilRequest)) {
            queueWrite(request, false);
        } else {
            queueWrite((FossilRequest) request, false);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void queueNextRequest() {
        try {
            Request request = this.requestQueue.remove(0);
            queueWrite(request);
        } catch (IndexOutOfBoundsException e) {
            log("requestsQueue empty");
        }
    }
}
