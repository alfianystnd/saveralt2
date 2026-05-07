package id.icapps.savera.service.devices.huawei;

import android.bluetooth.BluetoothGattCharacteristic;
import android.content.Context;
import android.content.SharedPreferences;
import android.location.Location;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import ch.qos.logback.core.CoreConstants;
import de.greenrobot.dao.query.DeleteQuery;
import de.greenrobot.dao.query.QueryBuilder;
import de.greenrobot.dao.query.WhereCondition;
import id.icapps.savera.C1661R;
import id.icapps.savera.GBApplication;
import id.icapps.savera.activities.SettingsActivity;
import id.icapps.savera.activities.devicesettings.DeviceSettingsPreferenceConst;
import id.icapps.savera.database.DBHandler;
import id.icapps.savera.database.DBHelper;
import id.icapps.savera.deviceevents.GBDeviceEvent;
import id.icapps.savera.deviceevents.GBDeviceEventAppInfo;
import id.icapps.savera.deviceevents.GBDeviceEventCameraRemote;
import id.icapps.savera.deviceevents.GBDeviceEventDisplayMessage;
import id.icapps.savera.devices.DeviceCoordinator;
import id.icapps.savera.devices.huawei.HuaweiConstants;
import id.icapps.savera.devices.huawei.HuaweiCoordinator;
import id.icapps.savera.devices.huawei.HuaweiCoordinatorSupplier;
import id.icapps.savera.devices.huawei.HuaweiCrypto;
import id.icapps.savera.devices.huawei.HuaweiGpsParser;
import id.icapps.savera.devices.huawei.HuaweiPacket;
import id.icapps.savera.devices.huawei.HuaweiSampleProvider;
import id.icapps.savera.devices.huawei.HuaweiTruSleepParser;
import id.icapps.savera.devices.huawei.packets.CameraRemote;
import id.icapps.savera.devices.huawei.packets.GpsAndTime;
import id.icapps.savera.devices.huawei.packets.Weather;
import id.icapps.savera.devices.huawei.packets.Workout;
import id.icapps.savera.devices.miband.MiBandConst;
import id.icapps.savera.entities.Alarm;
import id.icapps.savera.entities.BaseActivitySummary;
import id.icapps.savera.entities.BaseActivitySummaryDao;
import id.icapps.savera.entities.DaoSession;
import id.icapps.savera.entities.Device;
import id.icapps.savera.entities.HuaweiActivitySample;
import id.icapps.savera.entities.HuaweiWorkoutDataSample;
import id.icapps.savera.entities.HuaweiWorkoutDataSampleDao;
import id.icapps.savera.entities.HuaweiWorkoutPaceSample;
import id.icapps.savera.entities.HuaweiWorkoutPaceSampleDao;
import id.icapps.savera.entities.HuaweiWorkoutSummarySample;
import id.icapps.savera.entities.HuaweiWorkoutSummarySampleDao;
import id.icapps.savera.entities.User;
import id.icapps.savera.export.ActivityTrackExporter;
import id.icapps.savera.export.GPXExporter;
import id.icapps.savera.externalevents.gps.GBLocationProviderType;
import id.icapps.savera.externalevents.gps.GBLocationService;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.impl.GBDeviceApp;
import id.icapps.savera.model.ActivityPoint;
import id.icapps.savera.model.ActivityTrack;
import id.icapps.savera.model.ActivityUser;
import id.icapps.savera.model.CalendarEventSpec;
import id.icapps.savera.model.CallSpec;
import id.icapps.savera.model.Contact;
import id.icapps.savera.model.GPSCoordinate;
import id.icapps.savera.model.MusicSpec;
import id.icapps.savera.model.MusicStateSpec;
import id.icapps.savera.model.NotificationSpec;
import id.icapps.savera.model.WeatherSpec;
import id.icapps.savera.service.btle.Transaction;
import id.icapps.savera.service.btle.TransactionBuilder;
import id.icapps.savera.service.btle.actions.SetDeviceBusyAction;
import id.icapps.savera.service.btle.actions.SetDeviceStateAction;
import id.icapps.savera.service.btle.actions.SetProgressAction;
import id.icapps.savera.service.devices.huawei.HuaweiFileDownloadManager;
import id.icapps.savera.service.devices.huawei.HuaweiUploadManager;
import id.icapps.savera.service.devices.huawei.p2p.HuaweiP2PCalendarService;
import id.icapps.savera.service.devices.huawei.requests.AcceptAgreementsRequest;
import id.icapps.savera.service.devices.huawei.requests.AlarmsRequest;
import id.icapps.savera.service.devices.huawei.requests.DebugRequest;
import id.icapps.savera.service.devices.huawei.requests.GetActivityTypeRequest;
import id.icapps.savera.service.devices.huawei.requests.GetAppInfoParams;
import id.icapps.savera.service.devices.huawei.requests.GetAuthRequest;
import id.icapps.savera.service.devices.huawei.requests.GetBatteryLevelRequest;
import id.icapps.savera.service.devices.huawei.requests.GetBondParamsRequest;
import id.icapps.savera.service.devices.huawei.requests.GetBondRequest;
import id.icapps.savera.service.devices.huawei.requests.GetConnectStatusRequest;
import id.icapps.savera.service.devices.huawei.requests.GetContactsCount;
import id.icapps.savera.service.devices.huawei.requests.GetDeviceStatusRequest;
import id.icapps.savera.service.devices.huawei.requests.GetDndLiftWristTypeRequest;
import id.icapps.savera.service.devices.huawei.requests.GetEventAlarmList;
import id.icapps.savera.service.devices.huawei.requests.GetExpandCapabilityRequest;
import id.icapps.savera.service.devices.huawei.requests.GetFitnessTotalsRequest;
import id.icapps.savera.service.devices.huawei.requests.GetGpsParameterRequest;
import id.icapps.savera.service.devices.huawei.requests.GetHiChainRequest;
import id.icapps.savera.service.devices.huawei.requests.GetLinkParamsRequest;
import id.icapps.savera.service.devices.huawei.requests.GetNotificationCapabilitiesRequest;
import id.icapps.savera.service.devices.huawei.requests.GetNotificationConstraintsRequest;
import id.icapps.savera.service.devices.huawei.requests.GetPincodeRequest;
import id.icapps.savera.service.devices.huawei.requests.GetProductInformationRequest;
import id.icapps.savera.service.devices.huawei.requests.GetSecurityNegotiationRequest;
import id.icapps.savera.service.devices.huawei.requests.GetSettingRelatedRequest;
import id.icapps.savera.service.devices.huawei.requests.GetSleepDataCountRequest;
import id.icapps.savera.service.devices.huawei.requests.GetSmartAlarmList;
import id.icapps.savera.service.devices.huawei.requests.GetStepDataCountRequest;
import id.icapps.savera.service.devices.huawei.requests.GetSupportedServicesRequest;
import id.icapps.savera.service.devices.huawei.requests.GetWatchfaceParams;
import id.icapps.savera.service.devices.huawei.requests.GetWearStatusRequest;
import id.icapps.savera.service.devices.huawei.requests.GetWorkoutCountRequest;
import id.icapps.savera.service.devices.huawei.requests.Request;
import id.icapps.savera.service.devices.huawei.requests.SendCameraRemoteSetupEvent;
import id.icapps.savera.service.devices.huawei.requests.SendDeviceReportThreshold;
import id.icapps.savera.service.devices.huawei.requests.SendDndAddRequest;
import id.icapps.savera.service.devices.huawei.requests.SendDndDeleteRequest;
import id.icapps.savera.service.devices.huawei.requests.SendExtendedAccountRequest;
import id.icapps.savera.service.devices.huawei.requests.SendFactoryResetRequest;
import id.icapps.savera.service.devices.huawei.requests.SendFileUploadInfo;
import id.icapps.savera.service.devices.huawei.requests.SendFitnessGoalRequest;
import id.icapps.savera.service.devices.huawei.requests.SendFitnessUserInfoRequest;
import id.icapps.savera.service.devices.huawei.requests.SendGpsDataRequest;
import id.icapps.savera.service.devices.huawei.requests.SendMenstrualCapabilityRequest;
import id.icapps.savera.service.devices.huawei.requests.SendNotificationRequest;
import id.icapps.savera.service.devices.huawei.requests.SendNotifyHeartRateCapabilityRequest;
import id.icapps.savera.service.devices.huawei.requests.SendNotifyRestHeartRateCapabilityRequest;
import id.icapps.savera.service.devices.huawei.requests.SendRunPaceConfigRequest;
import id.icapps.savera.service.devices.huawei.requests.SendSetContactsRequest;
import id.icapps.savera.service.devices.huawei.requests.SendSetUpDeviceStatusRequest;
import id.icapps.savera.service.devices.huawei.requests.SetActivateOnLiftRequest;
import id.icapps.savera.service.devices.huawei.requests.SetActivityReminderRequest;
import id.icapps.savera.service.devices.huawei.requests.SetAutomaticHeartrateRequest;
import id.icapps.savera.service.devices.huawei.requests.SetAutomaticSpoRequest;
import id.icapps.savera.service.devices.huawei.requests.SetDateFormatRequest;
import id.icapps.savera.service.devices.huawei.requests.SetDisconnectNotification;
import id.icapps.savera.service.devices.huawei.requests.SetLanguageSettingRequest;
import id.icapps.savera.service.devices.huawei.requests.SetMediumToStrengthThresholdRequest;
import id.icapps.savera.service.devices.huawei.requests.SetMusicRequest;
import id.icapps.savera.service.devices.huawei.requests.SetNavigateOnRotateRequest;
import id.icapps.savera.service.devices.huawei.requests.SetNotificationRequest;
import id.icapps.savera.service.devices.huawei.requests.SetSkinTemperatureMeasurement;
import id.icapps.savera.service.devices.huawei.requests.SetTemperatureUnitSetting;
import id.icapps.savera.service.devices.huawei.requests.SetTimeRequest;
import id.icapps.savera.service.devices.huawei.requests.SetTimeZoneIdRequest;
import id.icapps.savera.service.devices.huawei.requests.SetTruSleepRequest;
import id.icapps.savera.service.devices.huawei.requests.SetWearLocationRequest;
import id.icapps.savera.service.devices.huawei.requests.SetWearMessagePushRequest;
import id.icapps.savera.service.devices.huawei.requests.SetWorkModeRequest;
import id.icapps.savera.service.devices.huawei.requests.StopFindPhoneRequest;
import id.icapps.savera.service.devices.huawei.requests.StopNotificationRequest;
import id.icapps.savera.util.C2505GB;
import id.icapps.savera.util.DateTimeUtils;
import id.icapps.savera.util.FileUtils;
import id.icapps.savera.util.MediaManager;
import id.icapps.savera.util.StringUtils;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;
import java.util.UUID;
import kotlin.text.Typography;
import org.apache.commons.lang3.CharUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes3.dex */
public class HuaweiSupportProvider {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) HuaweiSupportProvider.class);
    protected String androidID;
    private HuaweiBRSupport brSupport;
    private Context context;
    public String deviceMac;
    private GBDevice gbDevice;
    private Location gpsLastLocation;
    private HuaweiCoordinatorSupplier.HuaweiDeviceType huaweiType;
    private HuaweiLESupport leSupport;
    protected String macAddress;
    protected byte protocolVersion;
    private final SyncState syncState = new SyncState();
    private final int initTimeout = ActivityUser.defaultUserCaloriesBurntGoal;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable batteryRunner = new Runnable() { // from class: id.icapps.savera.service.devices.huawei.HuaweiSupportProvider$$ExternalSyntheticLambda0
        @Override // java.lang.Runnable
        public final void run() {
            HuaweiSupportProvider.this.m623xe20f998();
        }
    };
    private boolean firstConnection = false;
    protected short msgId = 0;
    private MediaManager mediaManager = null;
    private GpsAndTime.GpsParameters.Response gpsParametersResponse = null;
    private boolean gpsEnabled = false;
    private final HuaweiPacket.ParamsProvider paramsProvider = new HuaweiPacket.ParamsProvider();
    protected ResponseManager responseManager = new ResponseManager(this);
    protected HuaweiUploadManager huaweiUploadManager = new HuaweiUploadManager(this);
    protected HuaweiWatchfaceManager huaweiWatchfaceManager = new HuaweiWatchfaceManager(this);
    protected HuaweiFileDownloadManager huaweiFileDownloadManager = new HuaweiFileDownloadManager(this);
    protected HuaweiAppManager huaweiAppManager = new HuaweiAppManager(this);
    protected HuaweiWeatherManager huaweiWeatherManager = new HuaweiWeatherManager(this);
    protected HuaweiEphemerisManager huaweiEphemerisManager = new HuaweiEphemerisManager(this);
    protected HuaweiP2PManager huaweiP2PManager = new HuaweiP2PManager(this);
    Request.RequestCallback configureReq = new Request.RequestCallback() { // from class: id.icapps.savera.service.devices.huawei.HuaweiSupportProvider.5
        @Override // id.icapps.savera.service.devices.huawei.requests.Request.RequestCallback
        public void call() {
            HuaweiSupportProvider.this.initializeDeviceConfigure();
        }

        @Override // id.icapps.savera.service.devices.huawei.requests.Request.RequestCallback
        public void timeout(Request request) {
            HuaweiSupportProvider.LOG.error("Authentication timed out");
            C2505GB.toast(HuaweiSupportProvider.this.context, C1661R.string.authentication_failed_negotiation, 1, 3);
            GBDevice device = HuaweiSupportProvider.this.getDevice();
            if (device != null) {
                GBApplication.deviceService(device).disconnect();
            }
        }

        @Override // id.icapps.savera.service.devices.huawei.requests.Request.RequestCallback
        public void handleException(Request.ResponseParseException e) {
            HuaweiSupportProvider.LOG.error("Authentication exception", (Throwable) e);
            C2505GB.toast(HuaweiSupportProvider.this.context, C1661R.string.authentication_failed_negotiation, 1, 3);
            GBDevice device = HuaweiSupportProvider.this.getDevice();
            if (device != null) {
                GBApplication.deviceService(device).disconnect();
            }
        }
    };
    private List<GBDeviceApp> gbWatchFaces = null;
    private List<GBDeviceApp> gbWatchApps = null;

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: classes3.dex */
    public class SyncState {
        private boolean activitySync;
        private int workoutGpsDownload;
        private boolean workoutSync;

        private SyncState() {
            this.activitySync = false;
            this.workoutSync = false;
            this.workoutGpsDownload = 0;
        }

        public void setActivitySync(boolean state) {
            this.activitySync = state;
            updateState();
        }

        public void setWorkoutSync(boolean state) {
            this.workoutSync = state;
            updateState();
        }

        public void startWorkoutGpsDownload() {
            this.workoutGpsDownload++;
        }

        public void stopWorkoutGpsDownload() {
            this.workoutGpsDownload--;
            updateState();
        }

        public void updateState() {
            updateState(true);
        }

        public void updateState(boolean needSync) {
            if (!this.activitySync && !this.workoutSync && this.workoutGpsDownload == 0) {
                if (HuaweiSupportProvider.this.getDevice().isBusy()) {
                    HuaweiSupportProvider.this.getDevice().unsetBusyTask();
                    HuaweiSupportProvider.this.getDevice().sendDeviceUpdateIntent(HuaweiSupportProvider.this.context);
                }
                if (needSync) {
                    C2505GB.signalActivityDataFinish(HuaweiSupportProvider.this.getDevice());
                }
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$new$0$id-icapps-savera-service-devices-huawei-HuaweiSupportProvider */
    public /* synthetic */ void m623xe20f998() {
        LOG.info("Running retrieving battery through runner.");
        getBatteryLevel();
    }

    public HuaweiCoordinatorSupplier getCoordinator() {
        return (HuaweiCoordinatorSupplier) this.gbDevice.getDeviceCoordinator();
    }

    public HuaweiCoordinator getHuaweiCoordinator() {
        return getCoordinator().getHuaweiCoordinator();
    }

    public HuaweiUploadManager getUploadManager() {
        return this.huaweiUploadManager;
    }

    public HuaweiWatchfaceManager getHuaweiWatchfaceManager() {
        return this.huaweiWatchfaceManager;
    }

    public HuaweiAppManager getHuaweiAppManager() {
        return this.huaweiAppManager;
    }

    public HuaweiP2PManager getHuaweiP2PManager() {
        return this.huaweiP2PManager;
    }

    public HuaweiEphemerisManager getHuaweiEphemerisManager() {
        return this.huaweiEphemerisManager;
    }

    public HuaweiSupportProvider(HuaweiBRSupport support) {
        this.brSupport = support;
    }

    public HuaweiSupportProvider(HuaweiLESupport support) {
        this.leSupport = support;
    }

    public void setContext(Context context) {
        this.mediaManager = new MediaManager(context);
    }

    public boolean isBLE() {
        return this.huaweiType == HuaweiCoordinatorSupplier.HuaweiDeviceType.AW || this.huaweiType == HuaweiCoordinatorSupplier.HuaweiDeviceType.BLE || this.huaweiType == HuaweiCoordinatorSupplier.HuaweiDeviceType.SMART;
    }

    public TransactionBuilder createLeTransactionBuilder(String taskName) {
        return this.leSupport.createTransactionBuilder(taskName);
    }

    public id.icapps.savera.service.btbr.TransactionBuilder createBrTransactionBuilder(String taskName) {
        return this.brSupport.createTransactionBuilder(taskName);
    }

    public BluetoothGattCharacteristic getLeCharacteristic(UUID uuid) {
        return this.leSupport.getCharacteristic(uuid);
    }

    public void performConnected(Transaction transaction) throws IOException {
        this.leSupport.performConnected(transaction);
    }

    public void performConnected(id.icapps.savera.service.btbr.Transaction transaction) throws IOException {
        this.brSupport.performConnected(transaction);
    }

    public void evaluateGBDeviceEvent(GBDeviceEvent deviceEvent) {
        if (isBLE()) {
            this.leSupport.evaluateGBDeviceEvent(deviceEvent);
        } else {
            this.brSupport.evaluateGBDeviceEvent(deviceEvent);
        }
    }

    public void handleGBDeviceEvent(GBDeviceEventDisplayMessage message) {
        if (isBLE()) {
            this.leSupport.handleGBDeviceEvent(message);
        } else {
            this.brSupport.handleGBDeviceEvent(message);
        }
    }

    public void setGps(boolean start) {
        if (start) {
            if (!GBApplication.getDeviceSpecificSharedPrefs(getDevice().getAddress()).getBoolean(DeviceSettingsPreferenceConst.PREF_WORKOUT_SEND_GPS_TO_BAND, false)) {
                return;
            }
            if (this.gpsParametersResponse == null) {
                GetGpsParameterRequest gpsParameterRequest = new GetGpsParameterRequest(this);
                gpsParameterRequest.setFinalizeReq(new Request.RequestCallback() { // from class: id.icapps.savera.service.devices.huawei.HuaweiSupportProvider.1
                    @Override // id.icapps.savera.service.devices.huawei.requests.Request.RequestCallback
                    public void call() {
                        if (HuaweiSupportProvider.this.gpsEnabled) {
                            HuaweiSupportProvider.LOG.info("GPS is already enabled.");
                        } else {
                            HuaweiSupportProvider.this.gpsEnabled = true;
                            GBLocationService.start(HuaweiSupportProvider.this.getContext(), HuaweiSupportProvider.this.getDevice(), GBLocationProviderType.GPS, 1000);
                        }
                    }
                });
                try {
                    gpsParameterRequest.doPerform();
                    return;
                } catch (IOException e) {
                    C2505GB.toast(this.context, "Failed to get GPS parameters", 0, 3, e);
                    LOG.error("Failed to get GPS parameters", (Throwable) e);
                    return;
                }
            }
            if (this.gpsEnabled) {
                LOG.info("GPS is already enabled.");
                return;
            } else {
                this.gpsEnabled = true;
                GBLocationService.start(getContext(), getDevice(), GBLocationProviderType.GPS, 1000);
                return;
            }
        }
        this.gpsEnabled = false;
        GBLocationService.stop(getContext(), getDevice());
        this.gpsLastLocation = null;
    }

    public void setGpsParametersResponse(GpsAndTime.GpsParameters.Response response) {
        this.gpsParametersResponse = response;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public TransactionBuilder initializeDevice(TransactionBuilder builder) {
        this.gbDevice = this.leSupport.getDevice();
        this.context = this.leSupport.getContext();
        this.huaweiType = getCoordinator().getHuaweiType();
        this.paramsProvider.setTransactionsCrypted(getHuaweiCoordinator().isTransactionCrypted());
        builder.setCallback(this.leSupport);
        BluetoothGattCharacteristic characteristicRead = this.leSupport.getCharacteristic(HuaweiConstants.UUID_CHARACTERISTIC_HUAWEI_READ);
        if (characteristicRead == null) {
            LOG.warn("Read characteristic is null, will attempt to reconnect");
            builder.add(new SetDeviceStateAction(getDevice(), GBDevice.State.WAITING_FOR_RECONNECT, getContext()));
            return builder;
        }
        builder.notify(characteristicRead, true);
        builder.add(new SetDeviceStateAction(getDevice(), GBDevice.State.AUTHENTICATING, getContext()));
        GetLinkParamsRequest linkParamsReq = new GetLinkParamsRequest(this, builder);
        initializeDevice(linkParamsReq);
        getCoordinator().setDevice(this.gbDevice);
        return builder;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public id.icapps.savera.service.btbr.TransactionBuilder initializeDevice(id.icapps.savera.service.btbr.TransactionBuilder builder) {
        this.gbDevice = this.brSupport.getDevice();
        this.context = this.brSupport.getContext();
        this.huaweiType = getCoordinator().getHuaweiType();
        this.paramsProvider.setTransactionsCrypted(getHuaweiCoordinator().isTransactionCrypted());
        builder.setCallback(this.brSupport);
        builder.add(new id.icapps.savera.service.btbr.actions.SetDeviceStateAction(getDevice(), GBDevice.State.AUTHENTICATING, getContext()));
        GetLinkParamsRequest linkParamsReq = new GetLinkParamsRequest(this, builder);
        initializeDevice(linkParamsReq);
        getCoordinator().setDevice(this.gbDevice);
        return builder;
    }

    protected void initializeDevice(final Request linkParamsReq) {
        this.deviceMac = this.gbDevice.getAddress();
        createRandomMacAddress();
        createAndroidID();
        try {
            Request.RequestCallback finalizeReq = new Request.RequestCallback() { // from class: id.icapps.savera.service.devices.huawei.HuaweiSupportProvider.2
                @Override // id.icapps.savera.service.devices.huawei.requests.Request.RequestCallback
                public void call() {
                    HuaweiSupportProvider.this.initializeDeviceCheckStatus(linkParamsReq);
                }

                @Override // id.icapps.savera.service.devices.huawei.requests.Request.RequestCallback
                public void handleException(Request.ResponseParseException e) {
                    HuaweiSupportProvider.LOG.error("Link params TLV exception", (Throwable) e);
                }
            };
            linkParamsReq.setFinalizeReq(finalizeReq);
            linkParamsReq.doPerform();
        } catch (IOException e) {
            C2505GB.toast(this.context, "Initialization of authenticating to Huawei device failed", 0, 3, e);
            LOG.error("Initialization of authenticating to Huawei device failed", (Throwable) e);
        }
        SharedPreferences sharedPrefs = GBApplication.getDeviceSpecificSharedPrefs(getDeviceMac());
        if (!sharedPrefs.contains(DeviceSettingsPreferenceConst.PREF_DISCONNECTNOTIF_NOSHED)) {
            sharedPrefs.edit().putBoolean(DeviceSettingsPreferenceConst.PREF_DISCONNECTNOTIF_NOSHED, true).apply();
        }
    }

    protected void initializeDeviceCheckStatus(final Request linkParamsReq) {
        try {
            final GetDeviceStatusRequest deviceStatusReq = new GetDeviceStatusRequest(this, true);
            Request.RequestCallback finalizeReq = new Request.RequestCallback() { // from class: id.icapps.savera.service.devices.huawei.HuaweiSupportProvider.3
                @Override // id.icapps.savera.service.devices.huawei.requests.Request.RequestCallback
                public void call() {
                    int status = deviceStatusReq.status;
                    if (status == -1 || status == 0 || status == 1) {
                        HuaweiSupportProvider.this.initializeDeviceDealHiChain(linkParamsReq);
                    } else {
                        HuaweiSupportProvider.this.initializeDeviceNotify();
                    }
                }

                @Override // id.icapps.savera.service.devices.huawei.requests.Request.RequestCallback
                public void handleException(Request.ResponseParseException e) {
                    HuaweiSupportProvider.LOG.error("Status TLV exception", (Throwable) e);
                }
            };
            if (this.huaweiType == HuaweiCoordinatorSupplier.HuaweiDeviceType.BLE) {
                initializeDeviceDealHiChain(linkParamsReq);
            } else {
                deviceStatusReq.setFinalizeReq(finalizeReq);
                deviceStatusReq.doPerform();
            }
        } catch (IOException e) {
            C2505GB.toast(this.context, "Status of authenticating to Huawei device failed", 0, 3, e);
            e.printStackTrace();
        }
    }

    protected boolean isHiChain() {
        byte authMode = this.paramsProvider.getDeviceSupportType();
        return authMode == 1 || authMode == 3 || authMode == 4 || isHiChainLite();
    }

    protected boolean isHiChainLite() {
        byte authMode = this.paramsProvider.getDeviceSupportType();
        return authMode == 2;
    }

    protected boolean isHiChain3(int authType) {
        return (authType ^ 1) == 4 || (authType ^ 2) == 4;
    }

    protected void initializeDeviceDealHiChain(final Request linkParamsReq) {
        try {
            if (isHiChain()) {
                if (this.paramsProvider.getDeviceSupportType() == 4) {
                    this.paramsProvider.setAuthMode((byte) 4);
                } else {
                    this.paramsProvider.setAuthMode((byte) 2);
                }
                final GetSecurityNegotiationRequest securityNegoReq = new GetSecurityNegotiationRequest(this);
                Request.RequestCallback securityFinalizeReq = new Request.RequestCallback(this) { // from class: id.icapps.savera.service.devices.huawei.HuaweiSupportProvider.4
                    @Override // id.icapps.savera.service.devices.huawei.requests.Request.RequestCallback
                    public void call() {
                        if (securityNegoReq.authType == 100000 || HuaweiSupportProvider.this.isHiChain3(securityNegoReq.authType)) {
                            HuaweiSupportProvider.LOG.debug("HiChain mode");
                            HuaweiSupportProvider.this.initializeDeviceHiChainMode(securityNegoReq.authType);
                        } else if (securityNegoReq.authType == 1 || securityNegoReq.authType == 2) {
                            HuaweiSupportProvider.LOG.debug("HiChain Lite mode");
                            HuaweiSupportProvider.this.initializeDeviceHiChainLiteMode(linkParamsReq);
                        }
                    }
                };
                securityNegoReq.setFinalizeReq(securityFinalizeReq);
                securityNegoReq.doPerform();
                return;
            }
            LOG.debug("Normal mode");
            initializeDeviceNormalMode(linkParamsReq);
        } catch (IOException e) {
            C2505GB.toast(this.context, "init Deal with HiChain of Huawei device failed", 0, 3, e);
            LOG.error("Step of authenticating to Huawei device failed", (Throwable) e);
        }
    }

    protected void initializeDeviceNotify() {
    }

    protected void initializeDeviceHiChainMode(int authType) {
        try {
            GetHiChainRequest hiChainReq = new GetHiChainRequest(this, this.firstConnection);
            hiChainReq.setFinalizeReq(this.configureReq);
            if (this.firstConnection) {
                GetPincodeRequest pincodeReq = new GetPincodeRequest(this);
                pincodeReq.nextRequest(hiChainReq);
                pincodeReq.doPerform();
            } else {
                hiChainReq.doPerform();
            }
        } catch (IOException e) {
            C2505GB.toast(this.context, "init HiCHain Mode of Huawei device failed", 0, 3, e);
            e.printStackTrace();
        }
    }

    protected void initializeDeviceHiChainLiteMode(Request linkParamsReq) {
        try {
            createSecretKey();
            GetAuthRequest authReq = new GetAuthRequest(this, linkParamsReq);
            GetBondParamsRequest bondParamsReq = new GetBondParamsRequest(this);
            GetBondRequest bondReq = new GetBondRequest(this);
            authReq.nextRequest(bondParamsReq);
            bondParamsReq.nextRequest(bondReq);
            bondParamsReq.setFinalizeReq(this.configureReq);
            bondReq.setFinalizeReq(this.configureReq);
            boolean z = true;
            boolean z2 = this.paramsProvider.getPinCode() == null;
            if (this.paramsProvider.getAuthVersion() == 2) {
                z = false;
            }
            if (z2 & z) {
                GetPincodeRequest pinCodeReq = new GetPincodeRequest(this);
                pinCodeReq.nextRequest(authReq);
                pinCodeReq.doPerform();
            } else {
                authReq.doPerform();
            }
        } catch (IOException e) {
            C2505GB.toast(this.context, "init HiCHainLite Mode Mode of Huawei device failed", 0, 3, e);
            e.printStackTrace();
        }
    }

    protected void initializeDeviceNormalMode(Request linkParamsReq) {
        try {
            createSecretKey();
            GetAuthRequest authReq = new GetAuthRequest(this, linkParamsReq);
            if (getHuaweiType() != HuaweiCoordinatorSupplier.HuaweiDeviceType.BLE && getHuaweiType() != HuaweiCoordinatorSupplier.HuaweiDeviceType.AW) {
                authReq.setFinalizeReq(this.configureReq);
                authReq.doPerform();
            }
            GetBondParamsRequest bondParamsReq = new GetBondParamsRequest(this);
            GetBondRequest bondReq = new GetBondRequest(this);
            authReq.nextRequest(bondParamsReq);
            bondParamsReq.nextRequest(bondReq);
            bondParamsReq.setFinalizeReq(this.configureReq);
            bondReq.setFinalizeReq(this.configureReq);
            authReq.doPerform();
        } catch (IOException e) {
            C2505GB.toast(this.context, "init Normal Mode of Huawei device failed", 0, 3, e);
            e.printStackTrace();
        }
    }

    protected void initializeDeviceConfigure() {
        if (isBLE()) {
            TransactionBuilder leBuilder = createLeTransactionBuilder("Initializing");
            leBuilder.setCallback(this.leSupport);
            if (!GBApplication.getDeviceSpecificSharedPrefs(this.gbDevice.getAddress()).getBoolean("force_new_protocol", false)) {
                leBuilder.notify(this.leSupport.getCharacteristic(HuaweiConstants.UUID_CHARACTERISTIC_HUAWEI_READ), true);
            }
            leBuilder.add(new SetDeviceStateAction(this.gbDevice, GBDevice.State.INITIALIZING, this.context));
        } else {
            id.icapps.savera.service.btbr.TransactionBuilder brBuilder = createBrTransactionBuilder("Initializing");
            brBuilder.setCallback(this.brSupport);
            brBuilder.add(new id.icapps.savera.service.btbr.actions.SetDeviceStateAction(this.gbDevice, GBDevice.State.INITIALIZING, this.context));
        }
        try {
            if (this.firstConnection) {
                SharedPreferences sharedPrefs = GBApplication.getDeviceSpecificSharedPrefs(this.deviceMac);
                SharedPreferences.Editor editor = sharedPrefs.edit();
                editor.putString(DeviceSettingsPreferenceConst.PREF_ACTIVATE_DISPLAY_ON_LIFT, "p_on");
                editor.apply();
            }
            this.huaweiP2PManager.unregisterAllService();
            stopBatteryRunnerDelayed();
            Request batteryLevelReq = new GetBatteryLevelRequest(this);
            batteryLevelReq.setFinalizeReq(new Request.RequestCallback() { // from class: id.icapps.savera.service.devices.huawei.HuaweiSupportProvider.6
                @Override // id.icapps.savera.service.devices.huawei.requests.Request.RequestCallback
                public void timeout(Request request) {
                    request.handleNext();
                    HuaweiSupportProvider.this.startBatteryRunnerDelayed();
                }
            });
            List<Request> initRequestQueue = new ArrayList<>();
            initRequestQueue.add(new GetProductInformationRequest(this));
            initRequestQueue.add(new SetTimeRequest(this, true));
            initRequestQueue.add(batteryLevelReq);
            initRequestQueue.add(new GetSupportedServicesRequest(this));
            for (int i = 1; i < initRequestQueue.size(); i++) {
                initRequestQueue.get(i - 1).setupTimeoutUntilNext(ActivityUser.defaultUserCaloriesBurntGoal);
                initRequestQueue.get(i - 1).nextRequest(initRequestQueue.get(i));
            }
            int i2 = initRequestQueue.size();
            initRequestQueue.get(i2 - 1).setupTimeoutUntilNext(ActivityUser.defaultUserCaloriesBurntGoal);
            initRequestQueue.get(0).doPerform();
        } catch (IOException e) {
            C2505GB.toast(this.context, "Final initialization of Huawei device failed", 0, 3, e);
            LOG.error("Final initialization of Huawei device failed", (Throwable) e);
        }
    }

    public void createSecretKey() {
        SharedPreferences sharedPrefs = GBApplication.getDeviceSpecificSharedPrefs(this.deviceMac);
        String authKey = sharedPrefs.getString(DeviceSettingsPreferenceConst.PREF_AUTH_KEY, null);
        if (authKey == null || authKey.isEmpty()) {
            SharedPreferences.Editor editor = sharedPrefs.edit();
            authKey = StringUtils.bytesToHex(HuaweiCrypto.generateNonce());
            editor.putString(DeviceSettingsPreferenceConst.PREF_AUTH_KEY, authKey);
            editor.apply();
        }
        this.paramsProvider.setSecretKey(C2505GB.hexStringToByteArray(authKey));
    }

    public byte[] getSecretKey() {
        SharedPreferences sharedPrefs = GBApplication.getDeviceSpecificSharedPrefs(this.deviceMac);
        String authKey = sharedPrefs.getString(DeviceSettingsPreferenceConst.PREF_AUTH_KEY, null);
        return C2505GB.hexStringToByteArray(authKey);
    }

    public void setSecretKey(byte[] authKey) {
        SharedPreferences sharedPrefs = GBApplication.getDeviceSpecificSharedPrefs(this.deviceMac);
        SharedPreferences.Editor editor = sharedPrefs.edit();
        editor.putString(DeviceSettingsPreferenceConst.PREF_AUTH_KEY, StringUtils.bytesToHex(authKey));
        editor.apply();
        this.paramsProvider.setSecretKey(authKey);
    }

    public HuaweiCoordinatorSupplier.HuaweiDeviceType getHuaweiType() {
        return this.huaweiType;
    }

    public HuaweiPacket.ParamsProvider getParamsProvider() {
        return this.paramsProvider;
    }

    public void setFirstConnection(boolean firstConnection) {
        this.firstConnection = firstConnection;
    }

    protected void createRandomMacAddress() {
        SharedPreferences sharedPrefs = GBApplication.getDeviceSpecificSharedPrefs(this.deviceMac);
        this.macAddress = sharedPrefs.getString(HuaweiConstants.PREF_HUAWEI_ADDRESS, null);
        if (this.macAddress == null || this.macAddress.isEmpty()) {
            StringBuilder mac = new StringBuilder("FF:FF:FF");
            Random r = new Random();
            for (int i = 0; i < 3; i++) {
                int n = r.nextInt(255);
                mac.append(String.format(":%02x", Integer.valueOf(n)));
            }
            this.macAddress = mac.toString().toUpperCase();
            SharedPreferences.Editor editor = sharedPrefs.edit();
            editor.putString(HuaweiConstants.PREF_HUAWEI_ADDRESS, this.macAddress);
            editor.apply();
        }
    }

    public byte[] getMacAddress() {
        return this.macAddress.getBytes(StandardCharsets.UTF_8);
    }

    public byte[] getSerial() {
        return this.macAddress.replace(":", "").substring(6, 12).getBytes(StandardCharsets.UTF_8);
    }

    public String getDeviceMac() {
        return this.deviceMac;
    }

    protected void createAndroidID() {
        SharedPreferences sharedPrefs = GBApplication.getDeviceSpecificSharedPrefs(this.deviceMac);
        this.androidID = sharedPrefs.getString(DeviceSettingsPreferenceConst.PREF_FAKE_ANDROID_ID, null);
        if (this.androidID == null || this.androidID.isEmpty()) {
            this.androidID = StringUtils.bytesToHex(HuaweiCrypto.generateNonce());
            LOG.debug("Created androidID: " + this.androidID);
            SharedPreferences.Editor editor = sharedPrefs.edit();
            editor.putString(DeviceSettingsPreferenceConst.PREF_FAKE_ANDROID_ID, this.androidID);
            editor.apply();
        }
    }

    public byte[] getAndroidId() {
        return this.androidID.getBytes(StandardCharsets.UTF_8);
    }

    public Context getContext() {
        return this.context;
    }

    public GBDevice getDevice() {
        return this.gbDevice;
    }

    public void initializeDynamicServices() {
        try {
            List<Request> initRequestQueue = new ArrayList<>();
            initRequestQueue.add(new GetExpandCapabilityRequest(this));
            initRequestQueue.add(new SendExtendedAccountRequest(this));
            initRequestQueue.add(new GetSettingRelatedRequest(this));
            initRequestQueue.add(new AcceptAgreementsRequest(this));
            initRequestQueue.add(new GetActivityTypeRequest(this));
            initRequestQueue.add(new GetConnectStatusRequest(this));
            initRequestQueue.add(new GetDndLiftWristTypeRequest(this));
            initRequestQueue.add(new SendDndDeleteRequest(this));
            initRequestQueue.add(new SendDndAddRequest(this));
            initRequestQueue.add(new SendSetUpDeviceStatusRequest(this));
            initRequestQueue.add(new GetWearStatusRequest(this));
            initRequestQueue.add(new SendMenstrualCapabilityRequest(this));
            initRequestQueue.add(new SendNotifyHeartRateCapabilityRequest(this));
            initRequestQueue.add(new SendNotifyRestHeartRateCapabilityRequest(this));
            initRequestQueue.add(new SendFitnessUserInfoRequest(this));
            initRequestQueue.add(new SendRunPaceConfigRequest(this));
            initRequestQueue.add(new SendDeviceReportThreshold(this));
            initRequestQueue.add(new SetMediumToStrengthThresholdRequest(this));
            initRequestQueue.add(new SendFitnessGoalRequest(this));
            initRequestQueue.add(new GetNotificationCapabilitiesRequest(this));
            initRequestQueue.add(new GetNotificationConstraintsRequest(this));
            initRequestQueue.add(new GetWatchfaceParams(this));
            initRequestQueue.add(new SendCameraRemoteSetupEvent(this, CameraRemote.CameraRemoteSetup.Request.Event.ENABLE_CAMERA));
            initRequestQueue.add(new GetAppInfoParams(this));
            initRequestQueue.add(new SetActivateOnLiftRequest(this));
            initRequestQueue.add(new SetWearLocationRequest(this));
            initRequestQueue.add(new SetNavigateOnRotateRequest(this));
            initRequestQueue.add(new SetNotificationRequest(this));
            initRequestQueue.add(new SetWearMessagePushRequest(this));
            initRequestQueue.add(new SetTimeZoneIdRequest(this));
            initRequestQueue.add(new SetLanguageSettingRequest(this));
            initRequestQueue.add(new SetDateFormatRequest(this));
            initRequestQueue.add(new SetActivityReminderRequest(this));
            initRequestQueue.add(new SetTruSleepRequest(this));
            initRequestQueue.add(new GetContactsCount(this));
            initRequestQueue.add(new GetEventAlarmList(this));
            initRequestQueue.add(new GetSmartAlarmList(this));
            if (!getHuaweiCoordinator().supportsChangingAlarm() && this.firstConnection) {
                initializeAlarms();
            }
            for (int i = 1; i < initRequestQueue.size(); i++) {
                initRequestQueue.get(i - 1).setupTimeoutUntilNext(ActivityUser.defaultUserCaloriesBurntGoal);
                if (initRequestQueue.get(i - 1) instanceof SendSetUpDeviceStatusRequest) {
                    initRequestQueue.get(i - 1).setupTimeoutUntilNext(50);
                }
                initRequestQueue.get(i - 1).nextRequest(initRequestQueue.get(i));
            }
            int i2 = initRequestQueue.size();
            initRequestQueue.get(i2 - 1).setupTimeoutUntilNext(ActivityUser.defaultUserCaloriesBurntGoal);
            initRequestQueue.get(initRequestQueue.size() - 1).setFinalizeReq(new Request.RequestCallback() { // from class: id.icapps.savera.service.devices.huawei.HuaweiSupportProvider.7
                @Override // id.icapps.savera.service.devices.huawei.requests.Request.RequestCallback
                public void call() {
                    HuaweiSupportProvider.this.gbDevice.setState(GBDevice.State.INITIALIZED);
                    HuaweiSupportProvider.this.gbDevice.sendDeviceUpdateIntent(HuaweiSupportProvider.this.getContext(), GBDevice.DeviceUpdateSubject.DEVICE_STATE);
                    if (HuaweiSupportProvider.this.getHuaweiCoordinator().supportsP2PService() && HuaweiSupportProvider.this.getHuaweiCoordinator().supportsCalendar() && HuaweiP2PCalendarService.getRegisteredInstance(HuaweiSupportProvider.this.huaweiP2PManager) == null) {
                        HuaweiP2PCalendarService calendarService = new HuaweiP2PCalendarService(HuaweiSupportProvider.this.huaweiP2PManager);
                        calendarService.register();
                    }
                }
            });
            initRequestQueue.get(0).doPerform();
        } catch (IOException e) {
            C2505GB.toast("Initialize dynamic services of Huawei device failed", 0, 3, e);
            LOG.error("Initializing dynamic services failed", (Throwable) e);
        }
    }

    public void setProtocolVersion(byte protocolVersion) {
        this.protocolVersion = protocolVersion;
    }

    public byte getProtocolVersion() {
        return this.protocolVersion;
    }

    private void initializeAlarms() {
        List<Alarm> alarms = DBHelper.getAlarms(this.gbDevice);
        DeviceCoordinator coordinator = this.gbDevice.getDeviceCoordinator();
        int supportedNumAlarms = coordinator.getAlarmSlotCount(this.gbDevice);
        if (alarms.size() == 0) {
            try {
                DBHandler db = GBApplication.acquireDB();
                try {
                    DaoSession daoSession = db.getDaoSession();
                    Device device = DBHelper.getDevice(this.gbDevice, daoSession);
                    User user = DBHelper.getUser(daoSession);
                    for (int position = 0; position < supportedNumAlarms; position++) {
                        LOG.info("adding missing alarm at position " + position);
                        DBHelper.store(createDefaultAlarm(device, user, position));
                    }
                    if (db != null) {
                        db.close();
                    }
                } finally {
                }
            } catch (Exception e) {
                LOG.error("Error accessing database", (Throwable) e);
            }
        }
    }

    private Alarm createDefaultAlarm(Device device, User user, int position) {
        boolean smartWakeup = false;
        String title = this.context.getString(C1661R.string.menuitem_alarm);
        String description = this.context.getString(C1661R.string.huawei_alarm_event_description);
        if (position == 0) {
            smartWakeup = true;
            title = this.context.getString(C1661R.string.alarm_smart_wakeup);
            description = this.context.getString(C1661R.string.huawei_alarm_smart_description);
        }
        return new Alarm(device.getId().longValue(), user.getId().longValue(), position, false, smartWakeup, null, false, 0, 6, 30, true, title, description);
    }

    private void getAlarms() {
        if (!getHuaweiCoordinator().supportsChangingAlarm()) {
            return;
        }
        GetEventAlarmList getEventAlarmList = new GetEventAlarmList(this);
        getEventAlarmList.setFinalizeReq(new Request.RequestCallback() { // from class: id.icapps.savera.service.devices.huawei.HuaweiSupportProvider.8
            @Override // id.icapps.savera.service.devices.huawei.requests.Request.RequestCallback
            public void call() {
                if (!HuaweiSupportProvider.this.getHuaweiCoordinator().supportsSmartAlarm(HuaweiSupportProvider.this.getDevice())) {
                    return;
                }
                GetSmartAlarmList getSmartAlarmList = new GetSmartAlarmList(HuaweiSupportProvider.this);
                try {
                    getSmartAlarmList.doPerform();
                } catch (IOException e) {
                    C2505GB.toast(HuaweiSupportProvider.this.context, "Error sending smart alarm list request", 0, 3, e);
                    HuaweiSupportProvider.LOG.error("Error sending smart alarm list request", (Throwable) e);
                }
            }

            @Override // id.icapps.savera.service.devices.huawei.requests.Request.RequestCallback
            public void handleException(Request.ResponseParseException e) {
                C2505GB.toast(HuaweiSupportProvider.this.context, "Error parsing event list", 0, 3, e);
                HuaweiSupportProvider.LOG.error("Error parsing event list", (Throwable) e);
            }
        });
        try {
            getEventAlarmList.doPerform();
        } catch (IOException e) {
            C2505GB.toast(this.context, "Error sending event alarm list request", 0, 3, e);
            LOG.error("Error sending event alarm list request", (Throwable) e);
        }
    }

    public void saveAlarms(Alarm[] alarms) {
        try {
            DBHandler db = GBApplication.acquireDB();
            try {
                DaoSession daoSession = db.getDaoSession();
                Device device = DBHelper.getDevice(this.gbDevice, daoSession);
                User user = DBHelper.getUser(daoSession);
                for (Alarm alarm : alarms) {
                    alarm.setDeviceId(device.getId().longValue());
                    alarm.setUserId(user.getId().longValue());
                    DBHelper.store(alarm);
                }
                if (db != null) {
                    db.close();
                }
            } finally {
            }
        } catch (Exception e) {
            C2505GB.toast(this.context, "Error saving alarms", 0, 3, e);
            LOG.error("Error saving alarms", (Throwable) e);
        }
    }

    public boolean onCharacteristicChanged(BluetoothGattCharacteristic characteristic) {
        byte[] data = characteristic.getValue();
        this.responseManager.handleData(data);
        return true;
    }

    public void onSocketRead(byte[] data) {
        this.responseManager.handleData(data);
    }

    public void removeInProgressRequests(Request req) {
        this.responseManager.removeHandler(req);
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    /* JADX WARN: Failed to find 'out' block for switch in B:9:0x0260. Please report as an issue. */
    public void onSendConfiguration(String config) {
        char c;
        try {
            switch (config.hashCode()) {
                case -2051748129:
                    if (config.equals(DeviceSettingsPreferenceConst.PREF_DO_NOT_DISTURB)) {
                        c = 23;
                        break;
                    }
                    c = 65535;
                    break;
                case -1639437282:
                    if (config.equals(DeviceSettingsPreferenceConst.PREF_INACTIVITY_END)) {
                        c = '\n';
                        break;
                    }
                    c = 65535;
                    break;
                case -1613589672:
                    if (config.equals(DeviceSettingsPreferenceConst.PREF_LANGUAGE)) {
                        c = 3;
                        break;
                    }
                    c = 65535;
                    break;
                case -1542634330:
                    if (config.equals(DeviceSettingsPreferenceConst.PREF_DISCONNECTNOTIF_NOSHED)) {
                        c = CoreConstants.PERCENT_CHAR;
                        break;
                    }
                    c = 65535;
                    break;
                case -1469854633:
                    if (config.equals(DeviceSettingsPreferenceConst.PREF_FIND_PHONE)) {
                        c = '#';
                        break;
                    }
                    c = 65535;
                    break;
                case -1299811031:
                    if (config.equals(DeviceSettingsPreferenceConst.PREF_INACTIVITY_FR)) {
                        c = 15;
                        break;
                    }
                    c = 65535;
                    break;
                case -1299810817:
                    if (config.equals(DeviceSettingsPreferenceConst.PREF_INACTIVITY_MO)) {
                        c = 11;
                        break;
                    }
                    c = 65535;
                    break;
                case -1299810645:
                    if (config.equals(DeviceSettingsPreferenceConst.PREF_INACTIVITY_SA)) {
                        c = 16;
                        break;
                    }
                    c = 65535;
                    break;
                case -1299810625:
                    if (config.equals(DeviceSettingsPreferenceConst.PREF_INACTIVITY_SU)) {
                        c = 17;
                        break;
                    }
                    c = 65535;
                    break;
                case -1299810607:
                    if (config.equals(DeviceSettingsPreferenceConst.PREF_INACTIVITY_TH)) {
                        c = 14;
                        break;
                    }
                    c = 65535;
                    break;
                case -1299810594:
                    if (config.equals(DeviceSettingsPreferenceConst.PREF_INACTIVITY_TU)) {
                        c = '\f';
                        break;
                    }
                    c = 65535;
                    break;
                case -1299810517:
                    if (config.equals(DeviceSettingsPreferenceConst.PREF_INACTIVITY_WE)) {
                        c = CharUtils.f879CR;
                        break;
                    }
                    c = 65535;
                    break;
                case -1176809824:
                    if (config.equals(DeviceSettingsPreferenceConst.PREF_CAMERA_REMOTE)) {
                        c = '+';
                        break;
                    }
                    c = 65535;
                    break;
                case -1165202525:
                    if (config.equals(HuaweiConstants.PREF_HUAWEI_DEBUG_REQUEST)) {
                        c = CoreConstants.RIGHT_PARENTHESIS_CHAR;
                        break;
                    }
                    c = 65535;
                    break;
                case -1008420381:
                    if (config.equals(DeviceSettingsPreferenceConst.PREF_TEMPERATURE_SCALE_CF)) {
                        c = 20;
                        break;
                    }
                    c = 65535;
                    break;
                case -971703746:
                    if (config.equals(ActivityUser.PREF_USER_HEIGHT_CM)) {
                        c = '/';
                        break;
                    }
                    c = 65535;
                    break;
                case -945053982:
                    if (config.equals(DeviceSettingsPreferenceConst.PREF_LIFTWRIST_NOSHED)) {
                        c = 5;
                        break;
                    }
                    c = 65535;
                    break;
                case -820369390:
                    if (config.equals(SettingsActivity.PREF_MEASUREMENT_SYSTEM)) {
                        c = 2;
                        break;
                    }
                    c = 65535;
                    break;
                case -817028265:
                    if (config.equals(MiBandConst.PREF_MI2_ROTATE_WRIST_TO_SWITCH_INFO)) {
                        c = 6;
                        break;
                    }
                    c = 65535;
                    break;
                case -378950577:
                    if (config.equals(DeviceSettingsPreferenceConst.PREF_BATTERY_POLLING_INTERVAL)) {
                        c = CoreConstants.DASH_CHAR;
                        break;
                    }
                    c = 65535;
                    break;
                case -315939125:
                    if (config.equals(DeviceSettingsPreferenceConst.PREF_DO_NOT_DISTURB_NOT_WEAR)) {
                        c = '\"';
                        break;
                    }
                    c = 65535;
                    break;
                case -284098693:
                    if (config.equals(DeviceSettingsPreferenceConst.PREF_DO_NOT_DISTURB_END)) {
                        c = 25;
                        break;
                    }
                    c = 65535;
                    break;
                case 35590196:
                    if (config.equals(HuaweiConstants.PREF_HUAWEI_WORKMODE)) {
                        c = 22;
                        break;
                    }
                    c = 65535;
                    break;
                case 278750223:
                    if (config.equals(DeviceSettingsPreferenceConst.PREF_FORCE_ENABLE_SMART_ALARM)) {
                        c = CoreConstants.LEFT_PARENTHESIS_CHAR;
                        break;
                    }
                    c = 65535;
                    break;
                case 305136394:
                    if (config.equals("fitness_goal")) {
                        c = '*';
                        break;
                    }
                    c = 65535;
                    break;
                case 441478277:
                    if (config.equals(ActivityUser.PREF_USER_GENDER)) {
                        c = '0';
                        break;
                    }
                    c = 65535;
                    break;
                case 766878437:
                    if (config.equals(DeviceSettingsPreferenceConst.PREF_INACTIVITY_START)) {
                        c = '\t';
                        break;
                    }
                    c = 65535;
                    break;
                case 785763159:
                    if (config.equals(DeviceSettingsPreferenceConst.PREF_NOTIFICATION_ENABLE)) {
                        c = 21;
                        break;
                    }
                    c = 65535;
                    break;
                case 817931388:
                    if (config.equals(DeviceSettingsPreferenceConst.PREF_FIND_PHONE_DURATION)) {
                        c = '$';
                        break;
                    }
                    c = 65535;
                    break;
                case 841070852:
                    if (config.equals(DeviceSettingsPreferenceConst.PREF_SPO_AUTOMATIC_ENABLE)) {
                        c = CoreConstants.SINGLE_QUOTE_CHAR;
                        break;
                    }
                    c = 65535;
                    break;
                case 874557316:
                    if (config.equals(ActivityUser.PREF_USER_DATE_OF_BIRTH)) {
                        c = '1';
                        break;
                    }
                    c = 65535;
                    break;
                case 893571170:
                    if (config.equals(DeviceSettingsPreferenceConst.PREF_SYNC_CALENDAR)) {
                        c = '2';
                        break;
                    }
                    c = 65535;
                    break;
                case 1071377701:
                    if (config.equals(DeviceSettingsPreferenceConst.PREF_DATEFORMAT)) {
                        c = 0;
                        break;
                    }
                    c = 65535;
                    break;
                case 1230351120:
                    if (config.equals(DeviceSettingsPreferenceConst.PREF_DO_NOT_DISTURB_FR)) {
                        c = 31;
                        break;
                    }
                    c = 65535;
                    break;
                case 1230351334:
                    if (config.equals(DeviceSettingsPreferenceConst.PREF_DO_NOT_DISTURB_MO)) {
                        c = 27;
                        break;
                    }
                    c = 65535;
                    break;
                case 1230351506:
                    if (config.equals(DeviceSettingsPreferenceConst.PREF_DO_NOT_DISTURB_SA)) {
                        c = ' ';
                        break;
                    }
                    c = 65535;
                    break;
                case 1230351526:
                    if (config.equals(DeviceSettingsPreferenceConst.PREF_DO_NOT_DISTURB_SU)) {
                        c = '!';
                        break;
                    }
                    c = 65535;
                    break;
                case 1230351544:
                    if (config.equals(DeviceSettingsPreferenceConst.PREF_DO_NOT_DISTURB_TH)) {
                        c = 30;
                        break;
                    }
                    c = 65535;
                    break;
                case 1230351557:
                    if (config.equals(DeviceSettingsPreferenceConst.PREF_DO_NOT_DISTURB_TU)) {
                        c = 28;
                        break;
                    }
                    c = 65535;
                    break;
                case 1230351634:
                    if (config.equals(DeviceSettingsPreferenceConst.PREF_DO_NOT_DISTURB_WE)) {
                        c = 29;
                        break;
                    }
                    c = 65535;
                    break;
                case 1332624644:
                    if (config.equals(DeviceSettingsPreferenceConst.PREF_TIMEFORMAT)) {
                        c = 1;
                        break;
                    }
                    c = 65535;
                    break;
                case 1407822455:
                    if (config.equals(DeviceSettingsPreferenceConst.PREF_BATTERY_POLLING_ENABLE)) {
                        c = CoreConstants.COMMA_CHAR;
                        break;
                    }
                    c = 65535;
                    break;
                case 1500205108:
                    if (config.equals(DeviceSettingsPreferenceConst.PREF_WEARLOCATION)) {
                        c = 4;
                        break;
                    }
                    c = 65535;
                    break;
                case 1705232750:
                    if (config.equals(DeviceSettingsPreferenceConst.PREF_INACTIVITY_THRESHOLD)) {
                        c = '\b';
                        break;
                    }
                    c = 65535;
                    break;
                case 1836223227:
                    if (config.equals(DeviceSettingsPreferenceConst.PREF_DO_NOT_DISTURB_LIFT_WRIST)) {
                        c = 26;
                        break;
                    }
                    c = 65535;
                    break;
                case 1857873792:
                    if (config.equals(HuaweiConstants.PREF_HUAWEI_TRUSLEEP)) {
                        c = 18;
                        break;
                    }
                    c = 65535;
                    break;
                case 1872171778:
                    if (config.equals(DeviceSettingsPreferenceConst.PREF_DO_NOT_DISTURB_START)) {
                        c = 24;
                        break;
                    }
                    c = 65535;
                    break;
                case 1886569232:
                    if (config.equals(DeviceSettingsPreferenceConst.PREF_HEARTRATE_AUTOMATIC_ENABLE)) {
                        c = Typography.amp;
                        break;
                    }
                    c = 65535;
                    break;
                case 1892030304:
                    if (config.equals(DeviceSettingsPreferenceConst.PREF_INACTIVITY_ENABLE)) {
                        c = 7;
                        break;
                    }
                    c = 65535;
                    break;
                case 1981250623:
                    if (config.equals(ActivityUser.PREF_USER_WEIGHT_KG)) {
                        c = '.';
                        break;
                    }
                    c = 65535;
                    break;
                case 2118900703:
                    if (config.equals(HuaweiConstants.PREF_HUAWEI_CONTINUOUS_SKIN_TEMPERATURE_MEASUREMENT)) {
                        c = 19;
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
                    setDateFormat();
                    return;
                case 2:
                case 3:
                    setLanguageSetting();
                    return;
                case 4:
                    setWearLocation();
                    return;
                case 5:
                    setActivateOnLift();
                    return;
                case 6:
                    setNavigateOnRotate();
                    return;
                case 7:
                case '\b':
                case '\t':
                case '\n':
                case 11:
                case '\f':
                case '\r':
                case 14:
                case 15:
                case 16:
                case 17:
                    setActivityReminder();
                    return;
                case 18:
                    setTrusleep();
                    return;
                case 19:
                    setContinuousSkinTemperatureMeasurement();
                    return;
                case 20:
                    setTemperatureUnit();
                    return;
                case 21:
                    setNotificationStatus();
                    return;
                case 22:
                    SetWorkModeRequest setWorkModeReq = new SetWorkModeRequest(this);
                    setWorkModeReq.doPerform();
                    return;
                case 23:
                case 24:
                case 25:
                case 26:
                case 27:
                case 28:
                case 29:
                case 30:
                case 31:
                case ' ':
                case '!':
                    setDnd();
                    return;
                case '\"':
                    setDndNotWear();
                    return;
                case '#':
                case '$':
                    return;
                case '%':
                    setDisconnectNotification();
                    return;
                case '&':
                    setHeartrateAutomatic();
                    return;
                case '\'':
                    setSpoAutomatic();
                    return;
                case '(':
                    getAlarms();
                    return;
                case ')':
                    sendDebugRequest();
                    return;
                case '*':
                    new SendFitnessGoalRequest(this).doPerform();
                    return;
                case '+':
                    if (GBApplication.getDeviceSpecificSharedPrefs(this.gbDevice.getAddress()).getBoolean(DeviceSettingsPreferenceConst.PREF_CAMERA_REMOTE, false)) {
                        SendCameraRemoteSetupEvent sendCameraRemoteSetupEvent = new SendCameraRemoteSetupEvent(this, CameraRemote.CameraRemoteSetup.Request.Event.ENABLE_CAMERA);
                        sendCameraRemoteSetupEvent.doPerform();
                    } else {
                        C2505GB.toast(this.context, this.context.getString(C1661R.string.toast_setting_requires_reconnect), 0, 1);
                    }
                case ',':
                    if (!GBApplication.getDevicePrefs(this.gbDevice).getBatteryPollingEnabled()) {
                        stopBatteryRunnerDelayed();
                        return;
                    }
                case '-':
                    if (!startBatteryRunnerDelayed()) {
                        C2505GB.toast(this.context, C1661R.string.battery_polling_failed_start, 0, 3);
                        LOG.error("Failed to start the battery polling");
                        return;
                    }
                    return;
                case '.':
                case '/':
                case '0':
                case '1':
                    sendUserInfo();
                    return;
                case '2':
                    HuaweiP2PCalendarService.getRegisteredInstance(this.huaweiP2PManager).restartSynchronization();
                    return;
                default:
                    return;
            }
        } catch (IOException e) {
            C2505GB.toast(this.context, "Configuration of Huawei device failed", 0, 3, e);
            LOG.error("Configuration of Huawei device failed", (Throwable) e);
        }
    }

    public void onFetchRecordedData(int dataTypes) {
        if (this.gbDevice.isBusy()) {
            LOG.warn("Device is already busy with " + this.gbDevice.getBusyTask() + ", so won't fetch data now.");
            C2505GB.toast("Device is already busy with " + this.gbDevice.getBusyTask() + ", so won't fetch data now.", 1, 0);
            return;
        }
        if ((dataTypes & 1) != 0) {
            fetchActivityData();
        } else if (dataTypes == 4) {
            fetchWorkoutData();
        } else {
            LOG.warn("Recorded data type {} not implemented yet.", Integer.valueOf(dataTypes));
        }
        getBatteryLevel();
        getAlarms();
    }

    private void fetchActivityData() {
        GetSleepDataCountRequest getSleepDataCountRequest;
        this.syncState.setActivitySync(true);
        int sleepStart = 0;
        int stepStart = 0;
        final int end = (int) (System.currentTimeMillis() / 1000);
        SharedPreferences sharedPreferences = GBApplication.getDeviceSpecificSharedPrefs(this.gbDevice.getAddress());
        long prefLastSyncTime = sharedPreferences.getLong("lastSyncTimeMillis", 0L);
        if (prefLastSyncTime != 0) {
            sleepStart = (int) (prefLastSyncTime / 1000);
            stepStart = (int) (prefLastSyncTime / 1000);
            sharedPreferences.edit().putLong("lastSyncTimeMillis", 0L).apply();
        } else {
            try {
                DBHandler db = GBApplication.acquireDB();
                try {
                    HuaweiSampleProvider sampleProvider = new HuaweiSampleProvider(this.gbDevice, db.getDaoSession());
                    sleepStart = sampleProvider.getLastSleepFetchTimestamp();
                    stepStart = sampleProvider.getLastStepFetchTimestamp();
                    if (db != null) {
                        db.close();
                    }
                } finally {
                }
            } catch (Exception e) {
                LOG.warn("Exception for getting start times, using 01/01/2000 - 00:00:00.");
            }
            if (sleepStart == 0) {
                sleepStart = 946684800;
            }
            if (stepStart == 0) {
                stepStart = 946684800;
            }
        }
        if (isBLE()) {
            TransactionBuilder leBuilder = createLeTransactionBuilder("FetchRecordedData");
            leBuilder.add(new SetDeviceBusyAction(this.gbDevice, this.context.getString(C1661R.string.busy_task_fetch_activity_data), this.context));
            getSleepDataCountRequest = new GetSleepDataCountRequest(this, leBuilder, sleepStart, end);
        } else {
            id.icapps.savera.service.btbr.TransactionBuilder brBuilder = createBrTransactionBuilder("FetchRecordedData");
            brBuilder.add(new id.icapps.savera.service.btbr.actions.SetDeviceBusyAction(this.gbDevice, this.context.getString(C1661R.string.busy_task_fetch_activity_data), this.context));
            getSleepDataCountRequest = new GetSleepDataCountRequest(this, brBuilder, sleepStart, end);
        }
        final GetStepDataCountRequest getStepDataCountRequest = new GetStepDataCountRequest(this, stepStart, end);
        final GetFitnessTotalsRequest getFitnessTotalsRequest = new GetFitnessTotalsRequest(this);
        final int start = sleepStart;
        getFitnessTotalsRequest.setFinalizeReq(new Request.RequestCallback() { // from class: id.icapps.savera.service.devices.huawei.HuaweiSupportProvider.9
            @Override // id.icapps.savera.service.devices.huawei.requests.Request.RequestCallback
            public void call() {
                if (!HuaweiSupportProvider.this.downloadTruSleepData(start, end)) {
                    HuaweiSupportProvider.this.syncState.setActivitySync(false);
                }
            }

            @Override // id.icapps.savera.service.devices.huawei.requests.Request.RequestCallback
            public void handleException(Request.ResponseParseException e2) {
                HuaweiSupportProvider.LOG.error("Fitness totals exception", (Throwable) e2);
                HuaweiSupportProvider.this.syncState.setActivitySync(false);
            }
        });
        getStepDataCountRequest.setFinalizeReq(new Request.RequestCallback() { // from class: id.icapps.savera.service.devices.huawei.HuaweiSupportProvider.10
            @Override // id.icapps.savera.service.devices.huawei.requests.Request.RequestCallback
            public void call() {
                try {
                    getFitnessTotalsRequest.doPerform();
                } catch (IOException e2) {
                    HuaweiSupportProvider.LOG.error("Exception on starting fitness totals request", (Throwable) e2);
                    HuaweiSupportProvider.this.syncState.setActivitySync(false);
                }
            }

            @Override // id.icapps.savera.service.devices.huawei.requests.Request.RequestCallback
            public void handleException(Request.ResponseParseException e2) {
                HuaweiSupportProvider.LOG.error("Step data count exception", (Throwable) e2);
                HuaweiSupportProvider.this.syncState.setActivitySync(false);
            }
        });
        getSleepDataCountRequest.setFinalizeReq(new Request.RequestCallback() { // from class: id.icapps.savera.service.devices.huawei.HuaweiSupportProvider.11
            @Override // id.icapps.savera.service.devices.huawei.requests.Request.RequestCallback
            public void call() {
                try {
                    getStepDataCountRequest.doPerform();
                } catch (IOException e2) {
                    HuaweiSupportProvider.LOG.error("Exception on starting step data count request", (Throwable) e2);
                    HuaweiSupportProvider.this.syncState.setActivitySync(false);
                }
            }

            @Override // id.icapps.savera.service.devices.huawei.requests.Request.RequestCallback
            public void handleException(Request.ResponseParseException e2) {
                HuaweiSupportProvider.LOG.error("Sleep data count exception", (Throwable) e2);
                HuaweiSupportProvider.this.syncState.setActivitySync(false);
            }
        });
        try {
            getSleepDataCountRequest.doPerform();
        } catch (IOException e2) {
            LOG.error("Exception on starting sleep data count request", (Throwable) e2);
            this.syncState.setActivitySync(false);
        }
    }

    private void fetchWorkoutData() {
        int start;
        GetWorkoutCountRequest getWorkoutCountRequest;
        this.syncState.setWorkoutSync(true);
        int start2 = 0;
        int end = (int) (System.currentTimeMillis() / 1000);
        SharedPreferences sharedPreferences = GBApplication.getDeviceSpecificSharedPrefs(this.gbDevice.getAddress());
        long prefLastSyncTime = sharedPreferences.getLong("lastSportsActivityTimeMillis", 0L);
        if (prefLastSyncTime != 0) {
            start = (int) (prefLastSyncTime / 1000);
            sharedPreferences.edit().putLong("lastSportsActivityTimeMillis", 0L).apply();
        } else {
            try {
                DBHandler db = GBApplication.acquireDB();
                try {
                    Long userId = DBHelper.getUser(db.getDaoSession()).getId();
                    Long deviceId = DBHelper.getDevice(this.gbDevice, db.getDaoSession()).getId();
                    QueryBuilder<HuaweiWorkoutSummarySample> qb1 = db.getDaoSession().getHuaweiWorkoutSummarySampleDao().queryBuilder().where(HuaweiWorkoutSummarySampleDao.Properties.DeviceId.m411eq(deviceId), HuaweiWorkoutSummarySampleDao.Properties.UserId.m411eq(userId)).orderDesc(HuaweiWorkoutSummarySampleDao.Properties.StartTimestamp).limit(1);
                    List<HuaweiWorkoutSummarySample> samples1 = qb1.list();
                    if (!samples1.isEmpty()) {
                        start2 = samples1.get(0).getEndTimestamp();
                    }
                    QueryBuilder<BaseActivitySummary> qb2 = db.getDaoSession().getBaseActivitySummaryDao().queryBuilder().where(BaseActivitySummaryDao.Properties.DeviceId.m411eq(deviceId), BaseActivitySummaryDao.Properties.UserId.m411eq(userId)).orderDesc(BaseActivitySummaryDao.Properties.StartTime).limit(1);
                    List<BaseActivitySummary> samples2 = qb2.list();
                    if (!samples2.isEmpty()) {
                        start2 = Math.min(start2, (int) (samples2.get(0).getEndTime().getTime() / 1000));
                    }
                    int start3 = start2 + 1;
                    if (db != null) {
                        db.close();
                    }
                    start = start3;
                } finally {
                }
            } catch (Exception e) {
                LOG.warn("Exception for getting start time, using 10/06/2022 - 00:00:00.");
                start = start2;
            }
            if (start == 0 || start == 1) {
                start = 1654819200;
            }
        }
        if (isBLE()) {
            TransactionBuilder leBuilder = createLeTransactionBuilder("FetchWorkoutData");
            leBuilder.add(new SetDeviceBusyAction(this.gbDevice, this.context.getString(C1661R.string.busy_task_fetch_activity_data), this.context));
            getWorkoutCountRequest = new GetWorkoutCountRequest(this, leBuilder, start, end);
        } else {
            id.icapps.savera.service.btbr.TransactionBuilder brBuilder = createBrTransactionBuilder("FetchWorkoutData");
            brBuilder.add(new id.icapps.savera.service.btbr.actions.SetDeviceBusyAction(this.gbDevice, this.context.getString(C1661R.string.busy_task_fetch_activity_data), this.context));
            getWorkoutCountRequest = new GetWorkoutCountRequest(this, brBuilder, start, end);
        }
        getWorkoutCountRequest.setFinalizeReq(new Request.RequestCallback() { // from class: id.icapps.savera.service.devices.huawei.HuaweiSupportProvider.12
            @Override // id.icapps.savera.service.devices.huawei.requests.Request.RequestCallback
            public void handleException(Request.ResponseParseException e2) {
                C2505GB.toast(HuaweiSupportProvider.this.context, "Exception synchronizing workout", 0, 3);
                HuaweiSupportProvider.LOG.error("Exception synchronizing workout", (Throwable) e2);
                HuaweiSupportProvider.this.endOfWorkoutSync();
            }
        });
        try {
            getWorkoutCountRequest.doPerform();
        } catch (IOException e2) {
            C2505GB.toast(this.context, "Exception synchronizing workout", 0, 3);
            LOG.error("Error sending workout count - showing user that the workout sync failed", (Throwable) e2);
            endOfWorkoutSync();
        }
    }

    public void onReset(int flags) {
        if (flags == 2) {
            try {
                SendFactoryResetRequest sendFactoryResetReq = new SendFactoryResetRequest(this);
                sendFactoryResetReq.doPerform();
            } catch (IOException e) {
                C2505GB.toast(this.context, "Factory resetting Huawei device failed", 0, 3, e);
                LOG.error("Factory resetting Huawei device failed", (Throwable) e);
            }
        }
    }

    public void setNotificationStatus() {
        try {
            SetNotificationRequest setNotificationReq = new SetNotificationRequest(this);
            setNotificationReq.doPerform();
        } catch (IOException e) {
            C2505GB.toast(this.context, "Setting notification failed", 0, 3, e);
            LOG.error("Setting notification failed", (Throwable) e);
        }
    }

    public short getNotificationId() {
        if (this.msgId < 256) {
            this.msgId = (short) (this.msgId + 1);
        } else {
            this.msgId = (short) 0;
        }
        return this.msgId;
    }

    public void onNotification(NotificationSpec notificationSpec) {
        if (!GBApplication.getDeviceSpecificSharedPrefs(getDevice().getAddress()).getBoolean(DeviceSettingsPreferenceConst.PREF_NOTIFICATION_ENABLE, false)) {
            LOG.info("Stopped notification as they are disabled.");
            return;
        }
        SendNotificationRequest sendNotificationReq = new SendNotificationRequest(this);
        try {
            sendNotificationReq.buildNotificationTLVFromNotificationSpec(notificationSpec);
            sendNotificationReq.doPerform();
        } catch (IOException e) {
            LOG.error("Sending notification failed", (Throwable) e);
        }
    }

    public void setDateFormat() {
        try {
            SetDateFormatRequest setDateFormatReq = new SetDateFormatRequest(this);
            setDateFormatReq.doPerform();
        } catch (IOException e) {
            C2505GB.toast(this.context, "Failed to configure date format", 0, 3, e);
            LOG.error("Failed to configure date format", (Throwable) e);
        }
    }

    public void onSetTime() {
        try {
            new SetTimeRequest(this, true).doPerform();
        } catch (IOException e) {
            C2505GB.toast(this.context, "Failed to configure time", 0, 3, e);
            LOG.error("Failed to configure time", (Throwable) e);
        }
    }

    public void onSetAlarms(ArrayList<? extends id.icapps.savera.model.Alarm> alarms) {
        boolean smartAlarmEnabled = getHuaweiCoordinator().supportsSmartAlarm(getDevice());
        AlarmsRequest smartAlarmReq = new AlarmsRequest(this, true);
        AlarmsRequest eventAlarmReq = new AlarmsRequest(this, false);
        Iterator<? extends id.icapps.savera.model.Alarm> it = alarms.iterator();
        while (it.hasNext()) {
            id.icapps.savera.model.Alarm alarm = it.next();
            if (alarm.getPosition() == 0 && smartAlarmEnabled) {
                smartAlarmReq.buildSmartAlarm(alarm);
            } else {
                eventAlarmReq.addEventAlarm(alarm, !smartAlarmEnabled);
            }
        }
        if (smartAlarmEnabled) {
            try {
                smartAlarmReq.doPerform();
            } catch (IOException e) {
                C2505GB.toast(this.context, "Failed to configure alarms", 0, 3, e);
                LOG.error("Failed to configure alarms", (Throwable) e);
                return;
            }
        }
        eventAlarmReq.doPerform();
    }

    public void onSetCallState(CallSpec callSpec) {
        if (callSpec.command == 2) {
            SendNotificationRequest sendNotificationReq = new SendNotificationRequest(this);
            try {
                sendNotificationReq.buildNotificationTLVFromCallSpec(callSpec);
                sendNotificationReq.doPerform();
                return;
            } catch (IOException e) {
                LOG.error("Failed to send start call notification", (Throwable) e);
                return;
            }
        }
        if (callSpec.command == 1 || callSpec.command == 5 || callSpec.command == 4 || callSpec.command == 6) {
            StopNotificationRequest stopNotificationRequest = new StopNotificationRequest(this);
            try {
                stopNotificationRequest.doPerform();
            } catch (IOException e2) {
                LOG.error("Failed to send stop call notification", (Throwable) e2);
            }
        }
    }

    public void onSetMusicState(MusicStateSpec stateSpec) {
        if (this.mediaManager.onSetMusicState(stateSpec)) {
            sendSetMusic();
        }
    }

    public void onSetMusicInfo(MusicSpec musicSpec) {
        if (this.mediaManager.onSetMusicInfo(musicSpec)) {
            sendSetMusic();
        }
    }

    public void onSetPhoneVolume() {
        sendSetMusic();
    }

    public void refreshMediaManager() {
        this.mediaManager.refresh();
    }

    public void sendSetMusic() {
        SetMusicRequest setMusicRequest = new SetMusicRequest(this, this.mediaManager.getBufferMusicStateSpec(), this.mediaManager.getBufferMusicSpec());
        try {
            setMusicRequest.doPerform();
        } catch (IOException e) {
            LOG.error("Failed to send set music request", (Throwable) e);
        }
    }

    public void addInProgressRequest(Request request) {
        this.responseManager.addHandler(request);
    }

    public void addSleepActivity(int timestamp_start, int timestamp_end, byte type, byte source) {
        LOG.debug("Adding sleep activity between {} and {}", Integer.valueOf(timestamp_start), Integer.valueOf(timestamp_end));
        try {
            DBHandler db = GBApplication.acquireDB();
            try {
                Long userId = DBHelper.getUser(db.getDaoSession()).getId();
                Long deviceId = DBHelper.getDevice(this.gbDevice, db.getDaoSession()).getId();
                HuaweiSampleProvider sampleProvider = new HuaweiSampleProvider(this.gbDevice, db.getDaoSession());
                HuaweiActivitySample activitySample = new HuaweiActivitySample(timestamp_start, deviceId.longValue(), userId.longValue(), timestamp_end, source, type, 1, -1, -1, -1, -1, -1);
                activitySample.setProvider(sampleProvider);
                sampleProvider.addGBActivitySample(activitySample);
                if (db != null) {
                    db.close();
                }
            } finally {
            }
        } catch (Exception e) {
            LOG.error("Failed to add sleep activity to database", (Throwable) e);
        }
    }

    public void addStepData(int timestamp, short steps, short calories, short distance, byte spo, byte heartrate) {
        try {
            DBHandler db = GBApplication.acquireDB();
            try {
                Long userId = DBHelper.getUser(db.getDaoSession()).getId();
                Long deviceId = DBHelper.getDevice(this.gbDevice, db.getDaoSession()).getId();
                HuaweiSampleProvider sampleProvider = new HuaweiSampleProvider(this.gbDevice, db.getDaoSession());
                HuaweiActivitySample activitySample = new HuaweiActivitySample(timestamp, deviceId.longValue(), userId.longValue(), timestamp + 60, (byte) 11, -1, 1, steps, calories, distance, spo, heartrate);
                activitySample.setProvider(sampleProvider);
                sampleProvider.addGBActivitySample(activitySample);
                if (db != null) {
                    db.close();
                }
            } finally {
            }
        } catch (Exception e) {
            LOG.error("Failed to add step data to database", (Throwable) e);
        }
    }

    public void addTotalFitnessData(int steps, int calories, int distance) {
        LOG.debug("FITNESS total steps: " + steps);
        LOG.debug("FITNESS total calories: " + calories);
        LOG.debug("FITNESS total distance: " + distance + " m");
    }

    /* JADX WARN: Removed duplicated region for block: B:26:0x015f A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:34:? A[Catch: Exception -> 0x0169, SYNTHETIC, TRY_LEAVE, TryCatch #2 {Exception -> 0x0169, blocks: (B:3:0x0002, B:19:0x0152, B:33:0x0168, B:32:0x0165, B:27:0x015f), top: B:2:0x0002, inners: #0 }] */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    public java.lang.Long addWorkoutTotalsData(id.icapps.savera.devices.huawei.packets.Workout.WorkoutTotals.Response r51) {
        /*
            Method dump skipped, instructions count: 371
            To view this dump add '--comments-level debug' option
        */
        throw new UnsupportedOperationException("Method not decompiled: id.icapps.savera.service.devices.huawei.HuaweiSupportProvider.addWorkoutTotalsData(id.icapps.savera.devices.huawei.packets.Workout$WorkoutTotals$Response):java.lang.Long");
    }

    public void addWorkoutSampleData(Long workoutId, List<Workout.WorkoutData.Response.Data> dataList) {
        DBHandler db;
        Throwable th;
        byte[] unknown;
        if (workoutId == null) {
            return;
        }
        try {
            DBHandler db2 = GBApplication.acquireDB();
            try {
                HuaweiWorkoutDataSampleDao dao = db2.getDaoSession().getHuaweiWorkoutDataSampleDao();
                Iterator<Workout.WorkoutData.Response.Data> it = dataList.iterator();
                while (it.hasNext()) {
                    Workout.WorkoutData.Response.Data data = it.next();
                    if (data.unknownData == null) {
                        unknown = null;
                    } else {
                        byte[] unknown2 = data.unknownData;
                        unknown = StringUtils.bytesToHex(unknown2).getBytes(StandardCharsets.UTF_8);
                    }
                    Iterator<Workout.WorkoutData.Response.Data> it2 = it;
                    db = db2;
                    try {
                        HuaweiWorkoutDataSampleDao dao2 = dao;
                        HuaweiWorkoutDataSample dataSample = new HuaweiWorkoutDataSample(workoutId.longValue(), data.timestamp, data.heartRate, data.speed, data.stepRate, data.cadence, data.stepLength, data.groundContactTime, data.impact, data.swingAngle, data.foreFootLanding, data.midFootLanding, data.backFootLanding, data.eversionAngle, data.swolf, data.strokeRate, unknown, data.calories, data.cyclingPower, data.frequency, data.altitude);
                        dao2.insertOrReplace(dataSample);
                        dao = dao2;
                        it = it2;
                        db2 = db;
                    } catch (Throwable th2) {
                        th = th2;
                        if (db == null) {
                            throw th;
                        }
                        try {
                            db.close();
                            throw th;
                        } catch (Throwable th3) {
                            th.addSuppressed(th3);
                            throw th;
                        }
                    }
                }
                DBHandler db3 = db2;
                if (db3 != null) {
                    db3.close();
                }
            } catch (Throwable th4) {
                db = db2;
                th = th4;
            }
        } catch (Exception e) {
            LOG.error("Failed to add workout data to database", (Throwable) e);
        }
    }

    public void addWorkoutPaceData(Long workoutId, List<Workout.WorkoutPace.Response.Block> paceList, short number) {
        if (workoutId == null) {
            return;
        }
        try {
            DBHandler db = GBApplication.acquireDB();
            try {
                HuaweiWorkoutPaceSampleDao dao = db.getDaoSession().getHuaweiWorkoutPaceSampleDao();
                if (number == 0) {
                    DeleteQuery<HuaweiWorkoutPaceSample> tableDeleteQuery = dao.queryBuilder().where(HuaweiWorkoutPaceSampleDao.Properties.WorkoutId.m411eq(workoutId), new WhereCondition[0]).buildDelete();
                    tableDeleteQuery.executeDeleteWithoutDetachingEntities();
                }
                int paceIndex = (int) dao.queryBuilder().where(HuaweiWorkoutPaceSampleDao.Properties.WorkoutId.m411eq(workoutId), new WhereCondition[0]).count();
                int paceIndex2 = paceIndex;
                for (Workout.WorkoutPace.Response.Block block : paceList) {
                    Integer correction = block.hasCorrection ? Integer.valueOf(block.correction) : null;
                    int paceIndex3 = paceIndex2 + 1;
                    HuaweiWorkoutPaceSample paceSample = new HuaweiWorkoutPaceSample(workoutId.longValue(), paceIndex2, block.distance, block.type, block.pace, block.pointIndex, correction);
                    dao.insertOrReplace(paceSample);
                    paceIndex2 = paceIndex3;
                }
                if (db != null) {
                    db.close();
                }
            } finally {
            }
        } catch (Exception e) {
            LOG.error("Failed to add workout pace data to database", (Throwable) e);
        }
    }

    public void setWearLocation() {
        try {
            SetWearLocationRequest setWearLocationReq = new SetWearLocationRequest(this);
            setWearLocationReq.doPerform();
        } catch (IOException e) {
            C2505GB.toast(this.context, "Failed to configure Wear Location", 0, 3, e);
            LOG.error("Failed to configure Wear Location", (Throwable) e);
        }
    }

    public void getBatteryLevel() {
        try {
            stopBatteryRunnerDelayed();
            GetBatteryLevelRequest batteryLevelReq = new GetBatteryLevelRequest(this);
            batteryLevelReq.doPerform();
        } catch (IOException e) {
            C2505GB.toast(this.context, "Failed to get battery Level", 0, 3, e);
            LOG.error("Failed to get battery Level", (Throwable) e);
        }
    }

    public void sendUserInfo() {
        try {
            SendFitnessUserInfoRequest sendFitnessUserInfoRequest = new SendFitnessUserInfoRequest(this);
            sendFitnessUserInfoRequest.doPerform();
        } catch (IOException e) {
            C2505GB.toast(this.context, "Failed to set user info", 0, 3, e);
            LOG.error("Failed to set user info", (Throwable) e);
        }
    }

    public void setActivateOnLift() {
        try {
            SetActivateOnLiftRequest setActivateOnLiftReq = new SetActivateOnLiftRequest(this);
            setActivateOnLiftReq.doPerform();
            SharedPreferences sharedPrefs = GBApplication.getDeviceSpecificSharedPrefs(this.deviceMac);
            boolean statusDndLiftWrist = sharedPrefs.getBoolean(DeviceSettingsPreferenceConst.PREF_DO_NOT_DISTURB_LIFT_WRIST, false);
            if (statusDndLiftWrist) {
                setDnd();
            }
        } catch (IOException e) {
            C2505GB.toast(this.context, "Failed to configure Activate on Rotate", 0, 3, e);
            LOG.error("Failed to configure Activate on Rotate", (Throwable) e);
        }
    }

    public void setNavigateOnRotate() {
        try {
            SetNavigateOnRotateRequest setNavigateOnRotateReq = new SetNavigateOnRotateRequest(this);
            setNavigateOnRotateReq.doPerform();
        } catch (IOException e) {
            C2505GB.toast(this.context, "Failed to configure Navigate on Rotate", 0, 3, e);
            LOG.error("Failed to configure Navigate on Rotate", (Throwable) e);
        }
    }

    public void setActivityReminder() {
        try {
            SetActivityReminderRequest setActivityReminderReq = new SetActivityReminderRequest(this);
            setActivityReminderReq.doPerform();
        } catch (IOException e) {
            C2505GB.toast(this.context, "Failed to configure Activity reminder", 0, 3, e);
            LOG.error("Failed to configure Activity reminder", (Throwable) e);
        }
    }

    public void setTrusleep() {
        try {
            SetTruSleepRequest setTruSleepReq = new SetTruSleepRequest(this);
            setTruSleepReq.doPerform();
        } catch (IOException e) {
            C2505GB.toast(this.context, "Failed to configure truSleep", 0, 3, e);
            LOG.error("Failed to configure truSleep", (Throwable) e);
        }
    }

    public void setTemperatureUnit() {
        try {
            SetTemperatureUnitSetting setTemperatureUnitSetting = new SetTemperatureUnitSetting(this);
            setTemperatureUnitSetting.doPerform();
        } catch (IOException e) {
            C2505GB.toast(this.context, "Failed to set temperature unit", 0, 3, e);
            LOG.error("Failed to configure TemperatureUnitSetting", (Throwable) e);
        }
    }

    public void setContinuousSkinTemperatureMeasurement() {
        try {
            SetSkinTemperatureMeasurement skinTemperatureMeasurement = new SetSkinTemperatureMeasurement(this);
            skinTemperatureMeasurement.doPerform();
        } catch (IOException e) {
            C2505GB.toast(this.context, "Failed to configure continuous skin temperature measurement", 0, 3, e);
            LOG.error("Failed to configure SkinTemperatureMeasurement", (Throwable) e);
        }
    }

    public void setDnd() {
        try {
            SendDndDeleteRequest sendDndDeleteReq = new SendDndDeleteRequest(this);
            SendDndAddRequest sendDndAddReq = new SendDndAddRequest(this);
            sendDndDeleteReq.nextRequest(sendDndAddReq);
            sendDndDeleteReq.doPerform();
        } catch (IOException e) {
            C2505GB.toast(this.context, "Failed to set DND", 0, 3, e);
            LOG.error("Failed to set DND", (Throwable) e);
        }
    }

    public void setDndNotWear() {
        try {
            SetWearMessagePushRequest setWearMessagePushReq = new SetWearMessagePushRequest(this);
            setWearMessagePushReq.doPerform();
        } catch (IOException e) {
            C2505GB.toast(this.context, "Setting DND not wear failed", 0, 3, e);
            LOG.error("Setting DND not wear failed", (Throwable) e);
        }
    }

    private void setDisconnectNotification() {
        try {
            SetDisconnectNotification req = new SetDisconnectNotification(this);
            req.doPerform();
        } catch (IOException e) {
            C2505GB.toast(this.context, "Failed to set disconnect notification", 0, 3, e);
            LOG.error("Failed to set disconnect notification", (Throwable) e);
        }
    }

    private void setHeartrateAutomatic() {
        try {
            SetAutomaticHeartrateRequest req = new SetAutomaticHeartrateRequest(this);
            req.doPerform();
        } catch (IOException e) {
            C2505GB.toast(this.context, "Failed to set automatic heart rate", 0, 3, e);
            LOG.error("Failed to set automatic heart rate", (Throwable) e);
        }
    }

    private void setSpoAutomatic() {
        try {
            SetAutomaticSpoRequest req = new SetAutomaticSpoRequest(this);
            req.doPerform();
        } catch (IOException e) {
            C2505GB.toast(this.context, "Failed to set automatic SpO", 0, 3, e);
            LOG.error("Failed to set automatic SpO", (Throwable) e);
        }
    }

    public void sendDebugRequest() {
        try {
            LOG.debug("Send debug request");
            DebugRequest req = new DebugRequest(this);
            req.doPerform();
        } catch (IOException e) {
            C2505GB.toast(this.context, "Failed to send debug request", 0, 3, e);
            LOG.error("Failed to send debug request", (Throwable) e);
        }
    }

    public void onStopFindPhone() {
        try {
            LOG.debug("Send stop find phone request");
            StopFindPhoneRequest stopFindPhoneRequest = new StopFindPhoneRequest(this);
            stopFindPhoneRequest.doPerform();
        } catch (IOException e) {
            C2505GB.toast(this.context, "Failed to send stop find phone request", 0, 3, e);
            LOG.error("Failed to send stop find phone request", (Throwable) e);
        }
    }

    public void setLanguageSetting() {
        try {
            SetLanguageSettingRequest setLocaleReq = new SetLanguageSettingRequest(this);
            setLocaleReq.doPerform();
        } catch (IOException e) {
            C2505GB.toast(this.context, "Failed to set language settings request", 0, 3, e);
            LOG.error("Failed to set language settings request", (Throwable) e);
        }
    }

    public Weather.WeatherIcon openWeatherMapConditionCodeToHuaweiIcon(int conditionCode) {
        return this.huaweiWeatherManager.openWeatherMapConditionCodeToHuaweiIcon(conditionCode);
    }

    public void onSendWeather(ArrayList<WeatherSpec> weatherSpecs) {
        this.huaweiWeatherManager.sendWeather(weatherSpecs.get(0));
    }

    public void onSetGpsLocation(Location location) {
        if (this.gpsParametersResponse == null) {
            C2505GB.toast(this.context, "Received location without knowing supported parameters", 0, 3);
            LOG.error("Received location without knowing supported parameters");
        } else {
            if (!this.gpsEnabled) {
                LOG.warn("Received GPS data without GPS being enabled! Attempting to stop again.");
                GBLocationService.stop(getContext(), getDevice());
                return;
            }
            SendGpsDataRequest sendGpsDataRequest = new SendGpsDataRequest(this, location, this.gpsLastLocation, this.gpsParametersResponse);
            try {
                sendGpsDataRequest.doPerform();
            } catch (IOException e) {
                C2505GB.toast(this.context, "Failed to send GPS data", 0, 3, e);
                LOG.error("Failed to send GPS data", (Throwable) e);
            }
            this.gpsLastLocation = location;
        }
    }

    public void onInstallApp(Uri uri) {
        LOG.info("enter onAppInstall uri: " + uri);
        HuaweiFwHelper huaweiFwHelper = new HuaweiFwHelper(uri, getContext());
        HuaweiUploadManager.FileUploadInfo fileInfo = new HuaweiUploadManager.FileUploadInfo();
        fileInfo.setFileType(huaweiFwHelper.getFileType());
        if (huaweiFwHelper.isWatchface()) {
            fileInfo.setFileName(this.huaweiWatchfaceManager.getRandomName());
        } else {
            fileInfo.setFileName(huaweiFwHelper.getFileName());
        }
        fileInfo.setBytes(huaweiFwHelper.getBytes());
        fileInfo.setFileUploadCallback(new HuaweiUploadManager.FileUploadCallback() { // from class: id.icapps.savera.service.devices.huawei.HuaweiSupportProvider.13
            @Override // id.icapps.savera.service.devices.huawei.HuaweiUploadManager.FileUploadCallback
            public void onUploadStart() {
                HuaweiSupportProvider.this.huaweiUploadManager.setDeviceBusy();
            }

            @Override // id.icapps.savera.service.devices.huawei.HuaweiUploadManager.FileUploadCallback
            public void onUploadProgress(int progress) {
                HuaweiSupportProvider.this.onUploadProgress(C1661R.string.updatefirmwareoperation_update_in_progress, progress, true);
            }

            @Override // id.icapps.savera.service.devices.huawei.HuaweiUploadManager.FileUploadCallback
            public void onUploadComplete() {
                HuaweiSupportProvider.this.huaweiUploadManager.unsetDeviceBusy();
                HuaweiSupportProvider.this.onUploadProgress(C1661R.string.updatefirmwareoperation_update_complete, 100, false);
            }

            @Override // id.icapps.savera.service.devices.huawei.HuaweiUploadManager.FileUploadCallback
            public void onError(int code) {
                if (code == 140004) {
                    HuaweiSupportProvider.LOG.error("Too many watchfaces installed");
                    HuaweiSupportProvider.this.handleGBDeviceEvent(new GBDeviceEventDisplayMessage(HuaweiSupportProvider.this.getContext().getString(C1661R.string.cannot_upload_watchface_too_many_watchfaces_installed), 1, 3));
                } else if (code == 140009) {
                    HuaweiSupportProvider.LOG.error("Insufficient space for upload");
                    HuaweiSupportProvider.this.handleGBDeviceEvent(new GBDeviceEventDisplayMessage(HuaweiSupportProvider.this.getContext().getString(C1661R.string.insufficient_space_for_upload), 1, 3));
                }
            }
        });
        this.huaweiUploadManager.setFileUploadInfo(fileInfo);
        try {
            SendFileUploadInfo sendFileUploadInfo = new SendFileUploadInfo(this, this.huaweiUploadManager);
            sendFileUploadInfo.doPerform();
        } catch (IOException e) {
            C2505GB.toast(this.context, "Failed to send file upload info", 0, 3, e);
            LOG.error("Failed to send file upload info", (Throwable) e);
        }
    }

    public void onUploadProgress(int textRsrc, int progressPercent, boolean ongoing) {
        try {
            if (isBLE()) {
                TransactionBuilder leBuilder = createLeTransactionBuilder("FetchRecordedData");
                leBuilder.add(new SetProgressAction(this.context.getString(textRsrc), ongoing, progressPercent, this.context));
                leBuilder.queue(this.leSupport.getQueue());
            } else {
                id.icapps.savera.service.btbr.TransactionBuilder brBuilder = createBrTransactionBuilder("FetchRecordedData");
                brBuilder.add(new id.icapps.savera.service.btbr.actions.SetProgressAction(this.context.getString(textRsrc), ongoing, progressPercent, this.context));
                brBuilder.queue(this.brSupport.getQueue());
            }
        } catch (Exception e) {
            LOG.error("Failed to update progress notification", (Throwable) e);
        }
    }

    public void setGbWatchFaces(List<GBDeviceApp> gbWatchFaces) {
        this.gbWatchFaces = gbWatchFaces;
        updateAppList();
    }

    public void setGbWatchApps(List<GBDeviceApp> gbWatchApps) {
        this.gbWatchApps = gbWatchApps;
        updateAppList();
    }

    private void updateAppList() {
        ArrayList<GBDeviceApp> gbDeviceApps = new ArrayList<>();
        if (this.gbWatchFaces != null) {
            gbDeviceApps.addAll(this.gbWatchFaces);
        }
        if (this.gbWatchApps != null) {
            gbDeviceApps.addAll(this.gbWatchApps);
        }
        GBDeviceEventAppInfo appInfoCmd = new GBDeviceEventAppInfo();
        appInfoCmd.apps = (GBDeviceApp[]) gbDeviceApps.toArray(new GBDeviceApp[0]);
        evaluateGBDeviceEvent(appInfoCmd);
    }

    public void onAppInfoReq() {
        this.gbWatchFaces = null;
        this.gbWatchApps = null;
        this.huaweiWatchfaceManager.requestWatchfaceList();
        this.huaweiAppManager.requestAppList();
    }

    public void onAppStart(UUID uuid, boolean start) {
        if (start && !this.huaweiAppManager.startApp(uuid)) {
            this.huaweiWatchfaceManager.setWatchface(uuid);
        }
    }

    public void onAppDelete(UUID uuid) {
        if (!this.huaweiAppManager.deleteApp(uuid)) {
            this.huaweiWatchfaceManager.deleteWatchface(uuid);
        }
    }

    public void onCameraStatusChange(GBDeviceEventCameraRemote.Event event, String filename) {
        if (event == GBDeviceEventCameraRemote.Event.OPEN_CAMERA) {
            new Handler(GBApplication.getContext().getMainLooper()).postDelayed(new Runnable() { // from class: id.icapps.savera.service.devices.huawei.HuaweiSupportProvider.14
                @Override // java.lang.Runnable
                public void run() {
                    SendCameraRemoteSetupEvent sendCameraRemoteSetupEvent = new SendCameraRemoteSetupEvent(HuaweiSupportProvider.this, CameraRemote.CameraRemoteSetup.Request.Event.CAMERA_STARTED);
                    try {
                        sendCameraRemoteSetupEvent.doPerform();
                    } catch (IOException e) {
                        C2505GB.toast("Failed to send open camera request", 0, 3, e);
                        HuaweiSupportProvider.LOG.error("Failed to send open camera request", (Throwable) e);
                    }
                }
            }, 3000L);
            return;
        }
        if (event == GBDeviceEventCameraRemote.Event.CLOSE_CAMERA) {
            SendCameraRemoteSetupEvent sendCameraRemoteSetupEvent2 = new SendCameraRemoteSetupEvent(this, CameraRemote.CameraRemoteSetup.Request.Event.CAMERA_STOPPED);
            try {
                sendCameraRemoteSetupEvent2.doPerform();
            } catch (IOException e) {
                C2505GB.toast("Failed to send open camera request", 0, 3, e);
                LOG.error("Failed to send open camera request", (Throwable) e);
            }
        }
    }

    public void onSetContacts(ArrayList<? extends Contact> contacts) {
        SendSetContactsRequest sendSetContactsRequest = new SendSetContactsRequest(this, contacts, getHuaweiCoordinator().getContactsSlotCount(getDevice()));
        try {
            sendSetContactsRequest.doPerform();
        } catch (IOException e) {
            C2505GB.toast(this.context, "Failed to set contacts", 0, 3, e);
            LOG.error("Failed to send set contacts request", (Throwable) e);
        }
    }

    public void onAddCalendarEvent(CalendarEventSpec calendarEventSpec) {
        HuaweiP2PCalendarService service = HuaweiP2PCalendarService.getRegisteredInstance(this.huaweiP2PManager);
        if (service != null) {
            service.onAddCalendarEvent(calendarEventSpec);
        }
    }

    public void onDeleteCalendarEvent(byte type, long id2) {
        HuaweiP2PCalendarService service = HuaweiP2PCalendarService.getRegisteredInstance(this.huaweiP2PManager);
        if (service != null) {
            service.onDeleteCalendarEvent(type, id2);
        }
    }

    public boolean startBatteryRunnerDelayed() {
        int interval_minutes = GBApplication.getDevicePrefs(this.gbDevice).getBatteryPollingIntervalMinutes();
        int interval = interval_minutes * 60 * 1000;
        LOG.debug("Starting battery runner delayed by {} ({} minutes)", Integer.valueOf(interval), Integer.valueOf(interval_minutes));
        this.handler.removeCallbacks(this.batteryRunner);
        return this.handler.postDelayed(this.batteryRunner, interval);
    }

    public void stopBatteryRunnerDelayed() {
        LOG.debug("Stopping battery runner delayed");
        this.handler.removeCallbacks(this.batteryRunner);
    }

    public void dispose() {
        stopBatteryRunnerDelayed();
        this.huaweiFileDownloadManager.dispose();
        this.huaweiP2PManager.unregisterAllService();
    }

    public boolean downloadTruSleepData(int start, int end) {
        if (!getHuaweiCoordinator().supportsTruSleep()) {
            return false;
        }
        this.huaweiFileDownloadManager.addToQueue(HuaweiFileDownloadManager.FileRequest.sleepStateFileRequest(getHuaweiCoordinator().getSupportsTruSleepNewSync(), start, end, new HuaweiFileDownloadManager.FileDownloadCallback() { // from class: id.icapps.savera.service.devices.huawei.HuaweiSupportProvider.15
            @Override // id.icapps.savera.service.devices.huawei.HuaweiFileDownloadManager.FileDownloadCallback
            public void downloadComplete(HuaweiFileDownloadManager.FileRequest fileRequest) {
                if (fileRequest.getData().length != 0) {
                    HuaweiSupportProvider.LOG.debug("Parsing sleep state file");
                    HuaweiTruSleepParser.TruSleepStatus[] results = HuaweiTruSleepParser.parseState(fileRequest.getData());
                    for (HuaweiTruSleepParser.TruSleepStatus status : results) {
                        HuaweiSupportProvider.this.addSleepActivity(status.startTime, status.endTime, (byte) 6, (byte) 10);
                    }
                } else {
                    HuaweiSupportProvider.LOG.debug("Sleep state file empty");
                }
                HuaweiSupportProvider.this.syncState.setActivitySync(false);
            }

            @Override // id.icapps.savera.service.devices.huawei.HuaweiFileDownloadManager.FileDownloadCallback
            public void downloadException(HuaweiFileDownloadManager.HuaweiFileDownloadException e) {
                super.downloadException(e);
                HuaweiSupportProvider.this.syncState.setActivitySync(false);
            }
        }), true);
        return true;
    }

    public void endOfWorkoutSync() {
        this.syncState.setWorkoutSync(false);
    }

    public void downloadWorkoutGpsFiles(short workoutId, Long databaseId, final Runnable extraCallbackAction) {
        this.syncState.startWorkoutGpsDownload();
        this.huaweiFileDownloadManager.addToQueue(HuaweiFileDownloadManager.FileRequest.workoutGpsFileRequest(getHuaweiCoordinator().isSupportsGpsNewSync(), workoutId, databaseId, new HuaweiFileDownloadManager.FileDownloadCallback() { // from class: id.icapps.savera.service.devices.huawei.HuaweiSupportProvider.16
            @Override // id.icapps.savera.service.devices.huawei.HuaweiFileDownloadManager.FileDownloadCallback
            public void downloadComplete(HuaweiFileDownloadManager.FileRequest fileRequest) {
                DBHandler db;
                GPSCoordinate coordinate;
                HuaweiSupportProvider.this.syncState.stopWorkoutGpsDownload();
                extraCallbackAction.run();
                if (fileRequest.getData().length == 0) {
                    HuaweiSupportProvider.LOG.debug("GPS file empty");
                    return;
                }
                HuaweiSupportProvider.LOG.debug("Parsing GPS file");
                HuaweiGpsParser.GpsPoint[] points = HuaweiGpsParser.parseHuaweiGps(fileRequest.getData());
                HuaweiSupportProvider.LOG.debug("Received {} GPS points", Integer.valueOf(points.length));
                if (points.length == 0) {
                    HuaweiSupportProvider.LOG.debug("No GPS points returned");
                    return;
                }
                ActivityTrack track = new ActivityTrack();
                track.setName("Workout " + ((int) fileRequest.getWorkoutId()));
                track.setBaseTime(DateTimeUtils.parseTimeStamp(points[0].timestamp));
                try {
                    db = GBApplication.acquireDB();
                } catch (Exception e) {
                    HuaweiSupportProvider.LOG.error("Cannot acquire DB, set user, or set device for Activity track, continuing anyway");
                }
                try {
                    track.setUser(DBHelper.getUser(db.getDaoSession()));
                    track.setDevice(DBHelper.getDevice(HuaweiSupportProvider.this.gbDevice, db.getDaoSession()));
                    if (db != null) {
                        db.close();
                    }
                    for (HuaweiGpsParser.GpsPoint point : points) {
                        if (point.altitudeSupported) {
                            coordinate = new GPSCoordinate(point.longitude, point.latitude, point.altitude);
                        } else {
                            coordinate = new GPSCoordinate(point.longitude, point.latitude);
                        }
                        ActivityPoint activityPoint = new ActivityPoint();
                        activityPoint.setTime(DateTimeUtils.parseTimeStamp(point.timestamp));
                        activityPoint.setLocation(coordinate);
                        track.addTrackPoint(activityPoint);
                    }
                    String filename = FileUtils.makeValidFileName("workout_" + ((int) fileRequest.getWorkoutId()) + "_" + points[0].timestamp + ".gpx");
                    try {
                        File targetFile = new File(HuaweiSupportProvider.this.getDevice().getDeviceCoordinator().getWritableExportDirectory(HuaweiSupportProvider.this.getDevice()), filename);
                        GPXExporter exporter = new GPXExporter();
                        exporter.setCreator(GBApplication.app().getNameAndVersion());
                        try {
                            exporter.performExport(track, targetFile);
                            Long databaseId2 = fileRequest.getDatabaseId();
                            if (databaseId2 == null) {
                                C2505GB.toast(HuaweiSupportProvider.this.context, "Cannot link GPX to workout", 0, 3);
                                HuaweiSupportProvider.LOG.error("Cannot link GPX to workout");
                                return;
                            }
                            try {
                                db = GBApplication.acquireDB();
                                try {
                                    DaoSession daoSession = db.getDaoSession();
                                    HuaweiWorkoutSummarySample sample = daoSession.getHuaweiWorkoutSummarySampleDao().load(databaseId2);
                                    sample.setGpxFileLocation(targetFile.getAbsolutePath());
                                    sample.update();
                                    if (db != null) {
                                        db.close();
                                    }
                                    new HuaweiWorkoutGbParser(HuaweiSupportProvider.this.getDevice()).parseWorkout(databaseId2);
                                    HuaweiSupportProvider.LOG.debug("Completed workout GPS parsing and inserting");
                                } finally {
                                    if (db != null) {
                                        try {
                                            db.close();
                                        } catch (Throwable th) {
                                            th.addSuppressed(th);
                                        }
                                    }
                                }
                            } catch (Exception e2) {
                                C2505GB.toast(HuaweiSupportProvider.this.context, "Failed to save Workout GPX file location", 0, 3, e2);
                                HuaweiSupportProvider.LOG.error("Failed to save Workout GPX file location", (Throwable) e2);
                            }
                        } catch (ActivityTrackExporter.GPXTrackEmptyException | IOException e3) {
                            C2505GB.toast(HuaweiSupportProvider.this.context, "Failed to export Workout GPX file", 0, 3, e3);
                            HuaweiSupportProvider.LOG.error("Failed to export Workout GPX file", (Throwable) e3);
                        }
                    } catch (IOException e4) {
                        C2505GB.toast(HuaweiSupportProvider.this.context, "Could not open Workout GPS file to write to", 0, 3, e4);
                        HuaweiSupportProvider.LOG.error("Could not open Workout GPS file to write to", (Throwable) e4);
                    }
                } finally {
                }
            }

            @Override // id.icapps.savera.service.devices.huawei.HuaweiFileDownloadManager.FileDownloadCallback
            public void downloadException(HuaweiFileDownloadManager.HuaweiFileDownloadException e) {
                super.downloadException(e);
                HuaweiSupportProvider.this.syncState.stopWorkoutGpsDownload();
                extraCallbackAction.run();
            }
        }), true);
    }

    public void downloadQueueEmpty(boolean needSync) {
        this.syncState.updateState(needSync);
    }

    public void onTestNewFunction() {
        this.gbDevice.setBusyTask("Downloading file...");
        this.gbDevice.sendDeviceUpdateIntent(getContext());
        this.huaweiFileDownloadManager.addToQueue(HuaweiFileDownloadManager.FileRequest.sleepStateFileRequest(getHuaweiCoordinator().getSupportsTruSleepNewSync(), 0, (int) (System.currentTimeMillis() / 1000), new HuaweiFileDownloadManager.FileDownloadCallback() { // from class: id.icapps.savera.service.devices.huawei.HuaweiSupportProvider.17
            @Override // id.icapps.savera.service.devices.huawei.HuaweiFileDownloadManager.FileDownloadCallback
            public void downloadComplete(HuaweiFileDownloadManager.FileRequest fileRequest) {
            }
        }), true);
        this.huaweiFileDownloadManager.addToQueue(HuaweiFileDownloadManager.FileRequest.sleepDataFileRequest(getHuaweiCoordinator().getSupportsTruSleepNewSync(), 0, (int) (System.currentTimeMillis() / 1000), new HuaweiFileDownloadManager.FileDownloadCallback() { // from class: id.icapps.savera.service.devices.huawei.HuaweiSupportProvider.18
            @Override // id.icapps.savera.service.devices.huawei.HuaweiFileDownloadManager.FileDownloadCallback
            public void downloadComplete(HuaweiFileDownloadManager.FileRequest fileRequest) {
            }
        }), true);
    }
}
