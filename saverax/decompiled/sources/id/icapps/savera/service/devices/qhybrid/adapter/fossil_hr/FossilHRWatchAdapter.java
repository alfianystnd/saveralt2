package id.icapps.savera.service.devices.qhybrid.adapter.fossil_hr;

import android.bluetooth.BluetoothGatt;
import android.bluetooth.BluetoothGattCharacteristic;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.drawable.Drawable;
import android.location.Location;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.IBinder;
import android.os.Message;
import android.os.Messenger;
import android.os.RemoteException;
import androidx.core.app.NotificationCompat;
import androidx.core.content.res.ResourcesCompat;
import androidx.core.view.ViewCompat;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import cyanogenmod.alarmclock.ClockContract;
import id.icapps.savera.C1661R;
import id.icapps.savera.GBApplication;
import id.icapps.savera.activities.BackupRestoreProgressActivity;
import id.icapps.savera.activities.SettingsActivity;
import id.icapps.savera.activities.devicesettings.DeviceSettingsPreferenceConst;
import id.icapps.savera.database.DBHandler;
import id.icapps.savera.database.DBHelper;
import id.icapps.savera.deviceevents.GBDeviceEventAppInfo;
import id.icapps.savera.deviceevents.GBDeviceEventCallControl;
import id.icapps.savera.deviceevents.GBDeviceEventFindPhone;
import id.icapps.savera.deviceevents.GBDeviceEventMusicControl;
import id.icapps.savera.deviceevents.GBDeviceEventNotificationControl;
import id.icapps.savera.devices.miband.MiBandConst;
import id.icapps.savera.devices.miband.MiBandService;
import id.icapps.savera.devices.qhybrid.CommuteActionsActivity;
import id.icapps.savera.devices.qhybrid.FossilFileReader;
import id.icapps.savera.devices.qhybrid.FossilHRInstallHandler;
import id.icapps.savera.devices.qhybrid.HybridHRActivitySampleProvider;
import id.icapps.savera.devices.qhybrid.NotificationHRConfiguration;
import id.icapps.savera.devices.qhybrid.PackageConfigHelper;
import id.icapps.savera.entities.HybridHRActivitySample;
import id.icapps.savera.externalevents.NotificationListener;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.impl.GBDeviceApp;
import id.icapps.savera.model.CallSpec;
import id.icapps.savera.model.GenericItem;
import id.icapps.savera.model.MusicSpec;
import id.icapps.savera.model.MusicStateSpec;
import id.icapps.savera.model.NavigationInfoSpec;
import id.icapps.savera.model.NotificationSpec;
import id.icapps.savera.model.Weather;
import id.icapps.savera.model.WeatherSpec;
import id.icapps.savera.service.devices.pebble.webview.CurrentPosition;
import id.icapps.savera.service.devices.qhybrid.QHybridSupport;
import id.icapps.savera.service.devices.qhybrid.adapter.fossil.FossilWatchAdapter;
import id.icapps.savera.service.devices.qhybrid.file.FileHandle;
import id.icapps.savera.service.devices.qhybrid.parser.ActivityEntry;
import id.icapps.savera.service.devices.qhybrid.parser.ActivityFileParser;
import id.icapps.savera.service.devices.qhybrid.requests.fossil.FossilRequest;
import id.icapps.savera.service.devices.qhybrid.requests.fossil.RequestMtuRequest;
import id.icapps.savera.service.devices.qhybrid.requests.fossil.SetDeviceStateRequest;
import id.icapps.savera.service.devices.qhybrid.requests.fossil.configuration.ConfigurationPutRequest;
import id.icapps.savera.service.devices.qhybrid.requests.fossil.file.FileDeleteRequest;
import id.icapps.savera.service.devices.qhybrid.requests.fossil.file.FileGetRawRequest;
import id.icapps.savera.service.devices.qhybrid.requests.fossil.file.FileLookupRequest;
import id.icapps.savera.service.devices.qhybrid.requests.fossil.file.FilePutRawRequest;
import id.icapps.savera.service.devices.qhybrid.requests.fossil.file.FilePutRequest;
import id.icapps.savera.service.devices.qhybrid.requests.fossil.notification.DismissTextNotificationRequest;
import id.icapps.savera.service.devices.qhybrid.requests.fossil.notification.PlayCallNotificationRequest;
import id.icapps.savera.service.devices.qhybrid.requests.fossil.notification.PlayTextNotificationRequest;
import id.icapps.savera.service.devices.qhybrid.requests.fossil_hr.alexa.AlexaMessageSetRequest;
import id.icapps.savera.service.devices.qhybrid.requests.fossil_hr.application.ApplicationInformation;
import id.icapps.savera.service.devices.qhybrid.requests.fossil_hr.application.ApplicationsListRequest;
import id.icapps.savera.service.devices.qhybrid.requests.fossil_hr.async.ConfirmAppStatusRequest;
import id.icapps.savera.service.devices.qhybrid.requests.fossil_hr.authentication.CheckDeviceNeedsConfirmationRequest;
import id.icapps.savera.service.devices.qhybrid.requests.fossil_hr.authentication.CheckDevicePairingRequest;
import id.icapps.savera.service.devices.qhybrid.requests.fossil_hr.authentication.ConfirmOnDeviceRequest;
import id.icapps.savera.service.devices.qhybrid.requests.fossil_hr.authentication.PerformDevicePairingRequest;
import id.icapps.savera.service.devices.qhybrid.requests.fossil_hr.authentication.VerifyPrivateKeyRequest;
import id.icapps.savera.service.devices.qhybrid.requests.fossil_hr.buttons.ButtonConfiguration;
import id.icapps.savera.service.devices.qhybrid.requests.fossil_hr.buttons.ButtonConfigurationPutRequest;
import id.icapps.savera.service.devices.qhybrid.requests.fossil_hr.commute.CommuteConfigPutRequest;
import id.icapps.savera.service.devices.qhybrid.requests.fossil_hr.configuration.ConfigurationGetRequest;
import id.icapps.savera.service.devices.qhybrid.requests.fossil_hr.configuration.ConfigurationPutRequest;
import id.icapps.savera.service.devices.qhybrid.requests.fossil_hr.file.AssetFile;
import id.icapps.savera.service.devices.qhybrid.requests.fossil_hr.file.AssetFilePutRequest;
import id.icapps.savera.service.devices.qhybrid.requests.fossil_hr.file.FileEncryptedGetRequest;
import id.icapps.savera.service.devices.qhybrid.requests.fossil_hr.file.FileEncryptedInterface;
import id.icapps.savera.service.devices.qhybrid.requests.fossil_hr.image.AssetImage;
import id.icapps.savera.service.devices.qhybrid.requests.fossil_hr.image.AssetImageFactory;
import id.icapps.savera.service.devices.qhybrid.requests.fossil_hr.image.ImagesSetRequest;
import id.icapps.savera.service.devices.qhybrid.requests.fossil_hr.json.JsonPutRequest;
import id.icapps.savera.service.devices.qhybrid.requests.fossil_hr.menu.SetCommuteMenuMessage;
import id.icapps.savera.service.devices.qhybrid.requests.fossil_hr.music.MusicControlRequest;
import id.icapps.savera.service.devices.qhybrid.requests.fossil_hr.music.MusicInfoSetRequest;
import id.icapps.savera.service.devices.qhybrid.requests.fossil_hr.notification.NotificationFilterPutHRRequest;
import id.icapps.savera.service.devices.qhybrid.requests.fossil_hr.notification.NotificationImage;
import id.icapps.savera.service.devices.qhybrid.requests.fossil_hr.notification.NotificationImagePutRequest;
import id.icapps.savera.service.devices.qhybrid.requests.fossil_hr.quickreply.QuickReplyConfigurationPutRequest;
import id.icapps.savera.service.devices.qhybrid.requests.fossil_hr.quickreply.QuickReplyConfirmationPutRequest;
import id.icapps.savera.service.devices.qhybrid.requests.fossil_hr.theme.SelectedThemePutRequest;
import id.icapps.savera.service.devices.qhybrid.requests.fossil_hr.widget.CustomWidget;
import id.icapps.savera.service.devices.qhybrid.requests.fossil_hr.widget.CustomWidgetElement;
import id.icapps.savera.service.devices.qhybrid.requests.fossil_hr.widget.Widget;
import id.icapps.savera.service.devices.qhybrid.requests.fossil_hr.widget.WidgetsPutRequest;
import id.icapps.savera.service.devices.qhybrid.requests.fossil_hr.workout.WorkoutRequestHandler;
import id.icapps.savera.service.devices.qhybrid.requests.misfit.FactoryResetRequest;
import id.icapps.savera.util.BitmapUtil;
import id.icapps.savera.util.C2505GB;
import id.icapps.savera.util.FileUtils;
import id.icapps.savera.util.NotificationUtils;
import id.icapps.savera.util.Prefs;
import id.icapps.savera.util.StringUtils;
import id.icapps.savera.util.UriHelper;
import id.icapps.savera.util.Version;
import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.BufferOverflowException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Timer;
import java.util.TimerTask;
import java.util.UUID;
import net.e175.klaus.solarpositioning.DeltaT;
import net.e175.klaus.solarpositioning.SPA;
import net.e175.klaus.solarpositioning.SunriseTransitSet;
import org.apache.commons.lang3.CharUtils;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import p010j$.time.ZonedDateTime;

/* loaded from: classes13.dex */
public class FossilHRWatchAdapter extends FossilWatchAdapter {
    public static final int MESSAGE_WHAT_VOICE_DATA_RECEIVED = 0;
    private static ArrayList<Widget> widgets = new ArrayList<>();
    HashMap<String, Bitmap> appIconCache;
    private AssetImage backGroundImage;
    private Version cleanFirmwareVersion;
    TimerTask confirmTimeoutRunnable;
    CONNECTION_MODE connectionMode;
    private CallSpec currentCallSpec;
    private MusicSpec currentSpec;
    List<ApplicationInformation> installedApplications;
    private byte jsonIndex;
    String lastPostedApp;
    private NotificationHRConfiguration[] notificationConfigurations;
    private boolean notifiedAboutMissingNavigationApp;
    private byte[] phoneRandomNumber;
    private boolean saveRawActivityFiles;
    Messenger voiceMessenger;
    ServiceConnection voiceServiceConnection;
    private byte[] watchRandomNumber;

    /* JADX INFO: Access modifiers changed from: package-private */
    /* loaded from: classes13.dex */
    public enum CONNECTION_MODE {
        NOT_INITIALIZED,
        AUTHENTICATED,
        NOT_AUTHENTICATED
    }

    public FossilHRWatchAdapter(QHybridSupport deviceSupport) {
        super(deviceSupport);
        this.currentCallSpec = null;
        this.currentSpec = null;
        this.jsonIndex = (byte) 0;
        this.backGroundImage = null;
        this.saveRawActivityFiles = false;
        this.notifiedAboutMissingNavigationApp = false;
        this.appIconCache = new HashMap<>();
        this.lastPostedApp = null;
        this.installedApplications = new ArrayList();
        this.voiceMessenger = null;
        this.cleanFirmwareVersion = null;
        this.voiceServiceConnection = new ServiceConnection() { // from class: id.icapps.savera.service.devices.qhybrid.adapter.fossil_hr.FossilHRWatchAdapter.1
            @Override // android.content.ServiceConnection
            public void onServiceConnected(ComponentName name, IBinder service) {
                C2505GB.log("attached to voice service", 1, null);
                FossilHRWatchAdapter.this.voiceMessenger = new Messenger(service);
            }

            @Override // android.content.ServiceConnection
            public void onServiceDisconnected(ComponentName name) {
                C2505GB.log("detached from voice service", 1, null);
                FossilHRWatchAdapter.this.voiceMessenger = null;
            }
        };
        this.connectionMode = CONNECTION_MODE.NOT_INITIALIZED;
        this.confirmTimeoutRunnable = new TimerTask() { // from class: id.icapps.savera.service.devices.qhybrid.adapter.fossil_hr.FossilHRWatchAdapter.3
            @Override // java.util.TimerTask, java.lang.Runnable
            public void run() {
                if (!(FossilHRWatchAdapter.this.fossilRequest instanceof ConfirmOnDeviceRequest)) {
                    return;
                }
                C2505GB.toast(FossilHRWatchAdapter.this.getContext().getString(C1661R.string.fossil_hr_confirmation_timeout), 0, 1);
                ((ConfirmOnDeviceRequest) FossilHRWatchAdapter.this.fossilRequest).onResult(false);
            }
        };
    }

    @Override // id.icapps.savera.service.devices.qhybrid.adapter.fossil.FossilWatchAdapter, id.icapps.savera.service.devices.qhybrid.adapter.WatchAdapter
    public void initialize() {
        this.timeoutThread.start();
        this.saveRawActivityFiles = getDeviceSpecificPreferences().getBoolean(DeviceSettingsPreferenceConst.PREF_HYBRID_HR_SAVE_RAW_ACTIVITY_FILES, false);
        queueWrite(new RequestMtuRequest(512));
        listApplications();
        getDeviceInfos();
    }

    @Override // id.icapps.savera.service.devices.qhybrid.adapter.fossil.FossilWatchAdapter
    protected void initializeWithSupportedFileVersions() {
        if (getDeviceSupport().getDevice().getFirmwareVersion().contains("prod")) {
            C2505GB.toast("Dummy FW, skipping initialization", 1, 1);
            queueWrite(new SetDeviceStateRequest(GBDevice.State.INITIALIZED), false);
        } else {
            queueWrite(new SetDeviceStateRequest(GBDevice.State.AUTHENTICATING));
            negotiateSymmetricKey();
        }
    }

    public void listApplications() {
        queueWrite(new ApplicationsListRequest(this) { // from class: id.icapps.savera.service.devices.qhybrid.adapter.fossil_hr.FossilHRWatchAdapter.2
            @Override // id.icapps.savera.service.devices.qhybrid.requests.fossil_hr.application.ApplicationsListRequest
            public void handleApplicationsList(List<ApplicationInformation> installedApplications) {
                ((FossilHRWatchAdapter) getAdapter()).setInstalledApplications(installedApplications);
                GBDevice device = getAdapter().getDeviceSupport().getDevice();
                JSONArray array = new JSONArray();
                for (ApplicationInformation info : installedApplications) {
                    array.put(info.getAppName());
                }
                device.addDeviceInfo(new GenericItem("INSTALLED_APPS", array.toString()));
                device.sendDeviceUpdateIntent(getAdapter().getContext());
            }
        });
    }

    private void initializeAfterAuthentication(boolean authenticated) {
        queueWrite(new SetDeviceStateRequest(GBDevice.State.INITIALIZING));
        if (!authenticated) {
            C2505GB.toast(getContext().getString(C1661R.string.fossil_hr_auth_failed), 1, 3);
            initializeAfterWatchConfirmation(false);
            return;
        }
        boolean versionSupportsConfirmation = getCleanFWVersion().greaterOrEqualThan(new Version("2.22"));
        if (!versionSupportsConfirmation) {
            initializeAfterWatchConfirmation(true);
            return;
        }
        boolean shouldAuthenticateOnWatch = getDeviceSpecificPreferences().getBoolean("enable_on_device_confirmation", true);
        if (!shouldAuthenticateOnWatch) {
            C2505GB.toast(getContext().getString(C1661R.string.fossil_hr_confirmation_skipped), 0, 1);
            initializeAfterWatchConfirmation(false);
        } else {
            confirmOnWatch();
        }
    }

    private void confirmOnWatch() {
        queueWrite(new CheckDeviceNeedsConfirmationRequest() { // from class: id.icapps.savera.service.devices.qhybrid.adapter.fossil_hr.FossilHRWatchAdapter.4
            @Override // id.icapps.savera.service.devices.qhybrid.requests.fossil_hr.authentication.CheckDeviceNeedsConfirmationRequest
            public void onResult(boolean needsConfirmation) {
                C2505GB.log("needs confirmation: " + needsConfirmation, 1, null);
                if (!needsConfirmation) {
                    FossilHRWatchAdapter.this.initializeAfterWatchConfirmation(true);
                    return;
                }
                final Timer timer = new Timer();
                C2505GB.toast(FossilHRWatchAdapter.this.getContext().getString(C1661R.string.fossil_hr_confirm_connection), 0, 1);
                FossilHRWatchAdapter.this.queueWrite((FossilRequest) new ConfirmOnDeviceRequest() { // from class: id.icapps.savera.service.devices.qhybrid.adapter.fossil_hr.FossilHRWatchAdapter.4.1
                    @Override // id.icapps.savera.service.devices.qhybrid.requests.fossil_hr.authentication.ConfirmOnDeviceRequest
                    public void onResult(boolean confirmationSuccess) {
                        this.isFinished = true;
                        timer.cancel();
                        if (confirmationSuccess) {
                            FossilHRWatchAdapter.this.pairToWatch();
                        } else {
                            C2505GB.toast(FossilHRWatchAdapter.this.getContext().getString(C1661R.string.fossil_hr_connection_not_confirmed), 1, 3);
                        }
                        FossilHRWatchAdapter.this.initializeAfterWatchConfirmation(confirmationSuccess);
                    }
                }, true);
                timer.schedule(FossilHRWatchAdapter.this.confirmTimeoutRunnable, 30000L);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void pairToWatch() {
        queueWrite(new CheckDevicePairingRequest() { // from class: id.icapps.savera.service.devices.qhybrid.adapter.fossil_hr.FossilHRWatchAdapter.5
            @Override // id.icapps.savera.service.devices.qhybrid.requests.fossil_hr.authentication.CheckDevicePairingRequest
            public void onResult(boolean pairingStatus) {
                C2505GB.log("watch pairing status: " + pairingStatus, 1, null);
                if (!pairingStatus) {
                    FossilHRWatchAdapter.this.queueWrite((FossilRequest) new PerformDevicePairingRequest() { // from class: id.icapps.savera.service.devices.qhybrid.adapter.fossil_hr.FossilHRWatchAdapter.5.1
                        @Override // id.icapps.savera.service.devices.qhybrid.requests.fossil_hr.authentication.CheckDevicePairingRequest
                        public void onResult(boolean pairingSuccess) {
                            this.isFinished = true;
                            C2505GB.log("watch pairing result: " + pairingSuccess, 1, null);
                            if (pairingSuccess) {
                                C2505GB.toast(FossilHRWatchAdapter.this.getContext().getString(C1661R.string.fossil_hr_pairing_successful), 1, 3);
                            } else {
                                C2505GB.toast(FossilHRWatchAdapter.this.getContext().getString(C1661R.string.fossil_hr_pairing_failed), 1, 3);
                            }
                        }
                    }, true);
                }
            }
        });
    }

    private void respondToAlexa(String message, boolean isResponse) {
        queueWrite(new AlexaMessageSetRequest(message, isResponse, this));
    }

    private void attachToVoiceService() {
        String servicePackage = getDeviceSpecificPreferences().getString("voice_service_package", "");
        String servicePath = getDeviceSpecificPreferences().getString("voice_service_class", "");
        if (servicePackage.isEmpty()) {
            C2505GB.toast("voice service package is not configured", 1, 3);
            respondToAlexa("voice service package not configured on phone", true);
            return;
        }
        if (servicePath.isEmpty()) {
            respondToAlexa("voice service class not configured on phone", true);
            C2505GB.toast("voice service class is not configured", 1, 3);
            return;
        }
        ComponentName component = new ComponentName(servicePackage, servicePath);
        Intent voiceIntent = new Intent("id.icapps.savera.VOICE_COMMAND");
        voiceIntent.setComponent(component);
        int flags = 0 | 1;
        C2505GB.log("binding to voice service...", 1, null);
        getContext().bindService(voiceIntent, this.voiceServiceConnection, flags);
        PackageManager pm = getContext().getPackageManager();
        boolean serviceEnabled = true;
        try {
            int enabledState = pm.getComponentEnabledSetting(component);
            if (enabledState != 1 && enabledState != 0) {
                respondToAlexa("voice service is disabled on phone", true);
                C2505GB.toast("voice service is disabled", 1, 3);
                serviceEnabled = false;
            }
        } catch (IllegalArgumentException e) {
            serviceEnabled = false;
            respondToAlexa("voice service not found on phone", true);
            C2505GB.toast("voice service not found", 1, 3);
        }
        if (!serviceEnabled) {
            detachFromVoiceService();
        }
    }

    private void detachFromVoiceService() {
        getContext().unbindService(this.voiceServiceConnection);
    }

    private void handleVoiceStatus(byte status) {
        if (status == 0) {
            attachToVoiceService();
        } else if (status == 1) {
            detachFromVoiceService();
        }
    }

    private void handleVoiceStatusCharacteristic(BluetoothGattCharacteristic characteristic) {
        byte[] value = characteristic.getValue();
        handleVoiceStatus(value[0]);
    }

    private void handleVoiceDataCharacteristic(BluetoothGattCharacteristic characteristic) {
        if (this.voiceMessenger == null) {
            return;
        }
        Message message = Message.obtain((Handler) null, 0);
        Bundle dataBundle = new Bundle(1);
        dataBundle.putByteArray("VOICE_DATA", characteristic.getValue());
        dataBundle.putString("VOICE_ENCODING", "OPUS");
        message.setData(dataBundle);
        try {
            this.voiceMessenger.send(message);
        } catch (RemoteException e) {
            C2505GB.log("error sending voice data to service", 3, e);
            C2505GB.toast("error sending voice data to service", 1, 3);
            this.voiceMessenger = null;
            detachFromVoiceService();
            respondToAlexa("error sending voice data to service", true);
        }
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    @Override // id.icapps.savera.service.devices.qhybrid.adapter.fossil.FossilWatchAdapter, id.icapps.savera.service.devices.qhybrid.adapter.WatchAdapter
    public boolean onCharacteristicChanged(BluetoothGatt gatt, BluetoothGattCharacteristic characteristic) {
        char c;
        String uuid = characteristic.getUuid().toString();
        switch (uuid.hashCode()) {
            case 223651474:
                if (uuid.equals("842d2791-0d20-4ce4-1ada-105d1a1155f0")) {
                    c = 1;
                    break;
                }
                c = 65535;
                break;
            case 1619364675:
                if (uuid.equals("010541ae-efe8-11c0-91c0-105d1a1155f0")) {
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
                handleVoiceStatusCharacteristic(characteristic);
                return true;
            case 1:
                handleVoiceDataCharacteristic(characteristic);
                return true;
            default:
                return super.onCharacteristicChanged(gatt, characteristic);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void initializeAfterWatchConfirmation(boolean authenticated) {
        setNotificationConfigurations();
        setQuickRepliesConfiguration();
        if (authenticated) {
            setUnitsConfig();
            syncSettings();
            setTime();
        }
        overwriteButtons(null);
        loadBackground();
        loadWidgets();
        updateBuiltinAppsInCache();
        queueWrite(new SetDeviceStateRequest(GBDevice.State.INITIALIZED));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleAuthenticationResult(boolean success) {
        if (this.connectionMode != CONNECTION_MODE.NOT_INITIALIZED) {
            return;
        }
        this.connectionMode = success ? CONNECTION_MODE.AUTHENTICATED : CONNECTION_MODE.NOT_AUTHENTICATED;
        initializeAfterAuthentication(success);
    }

    @Override // id.icapps.savera.service.devices.qhybrid.adapter.WatchAdapter
    public void uninstallApp(String appName) {
        for (ApplicationInformation appInfo : this.installedApplications) {
            if (appInfo.getAppName().equals(appName)) {
                byte handle = appInfo.getFileHandle();
                short fullFileHandle = (short) ((FileHandle.APP_CODE.getMajorHandle() << 8) | handle);
                queueWrite(new FileDeleteRequest(fullFileHandle));
                listApplications();
                return;
            }
        }
    }

    public void activateWatchface(String appName) {
        queueWrite(new SelectedThemePutRequest(this, appName));
    }

    public void startAppOnWatch(String appName) {
        try {
            JSONObject jsonObject = new JSONObject().put("push", new JSONObject().put("set", new JSONObject().put("customWatchFace._.config.start_app", appName)));
            queueWrite(new JsonPutRequest(jsonObject, this));
        } catch (JSONException e) {
            this.LOG.warn("Couldn't start app on watch: " + e.getMessage());
        }
    }

    public void downloadAppToCache(UUID uuid) {
        this.LOG.info("Going to download app with UUID " + uuid.toString());
        for (ApplicationInformation appInfo : this.installedApplications) {
            if (UUID.nameUUIDFromBytes(appInfo.getAppName().getBytes(StandardCharsets.UTF_8)).equals(uuid)) {
                this.LOG.info("Going to download app with name " + appInfo.getAppName() + " and handle " + ((int) appInfo.getFileHandle()));
                downloadFile(FileHandle.APP_CODE.getMajorHandle(), appInfo.getFileHandle(), appInfo.getAppName(), false, true);
            }
        }
    }

    private void setVibrationStrengthFromConfig() {
        Prefs prefs = new Prefs(getDeviceSpecificPreferences());
        int vibrationStrengh = prefs.getInt(DeviceSettingsPreferenceConst.PREF_VIBRATION_STRENGH_PERCENTAGE, 2);
        if (vibrationStrengh > 0) {
            vibrationStrengh = (vibrationStrengh + 1) * 25;
        }
        setVibrationStrength((short) vibrationStrengh);
    }

    private void setUnitsConfig() {
        Prefs prefs = GBApplication.getPrefs();
        String unit = prefs.getString(SettingsActivity.PREF_MEASUREMENT_SYSTEM, GBApplication.getContext().getString(C1661R.string.p_unit_metric));
        int value = 8;
        if (!unit.equals("metric")) {
            value = 8 | 5;
        }
        queueWrite((FileEncryptedInterface) new ConfigurationPutRequest(new ConfigurationPutRequest.UnitsConfigItem(Integer.valueOf(value)), this));
    }

    @Override // id.icapps.savera.service.devices.qhybrid.adapter.fossil.FossilWatchAdapter, id.icapps.savera.service.devices.qhybrid.adapter.WatchAdapter
    public void setVibrationStrength(short strength) {
        if (this.connectionMode == CONNECTION_MODE.NOT_AUTHENTICATED) {
            C2505GB.toast(getContext().getString(C1661R.string.fossil_hr_unavailable_unauthed), 1, 3);
        } else {
            queueWrite((FileEncryptedInterface) new id.icapps.savera.service.devices.qhybrid.requests.fossil_hr.configuration.ConfigurationPutRequest(new ConfigurationPutRequest.VibrationStrengthConfigItem(Byte.valueOf((byte) strength)), this));
        }
    }

    private void setNotificationConfigurations() {
        ArrayList<NotificationImage> images = new ArrayList<>();
        images.add(new NotificationImage("icIncomingCall.icon", NotificationImage.getEncodedIconFromDrawable(getContext().getResources().getDrawable(C1661R.drawable.ic_phone_outline)), 24, 24));
        images.add(new NotificationImage("icMissedCall.icon", NotificationImage.getEncodedIconFromDrawable(getContext().getResources().getDrawable(C1661R.drawable.ic_phone_missed_outline)), 24, 24));
        images.add(new NotificationImage("icMessage.icon", NotificationImage.getEncodedIconFromDrawable(getContext().getResources().getDrawable(C1661R.drawable.ic_message_outline)), 24, 24));
        images.add(new NotificationImage("general_white.bin", NotificationImage.getEncodedIconFromDrawable(getContext().getResources().getDrawable(C1661R.drawable.ic_alert_circle_outline)), 24, 24));
        ArrayList<NotificationHRConfiguration> notificationFilters = new ArrayList<>();
        notificationFilters.add(new NotificationHRConfiguration("generic", "general_white.bin"));
        notificationFilters.add(new NotificationHRConfiguration(NotificationCompat.CATEGORY_CALL, new byte[]{Byte.MIN_VALUE, 0, 89, -73}, "icIncomingCall.icon"));
        Set<Map.Entry<String, Bitmap>> entrySet = this.appIconCache.entrySet();
        for (Map.Entry<String, Bitmap> entry : entrySet) {
            String iconName = StringUtils.shortenPackageName(entry.getKey()) + ".icon";
            images.add(new NotificationImage(iconName, entry.getValue()));
            notificationFilters.add(new NotificationHRConfiguration(entry.getKey(), iconName));
        }
        try {
            queueWrite(new NotificationImagePutRequest((NotificationImage[]) images.toArray(new NotificationImage[images.size()]), this));
        } catch (IOException e) {
            this.LOG.error("Error while sending notification icons", (Throwable) e);
        }
        this.notificationConfigurations = (NotificationHRConfiguration[]) notificationFilters.toArray(new NotificationHRConfiguration[notificationFilters.size()]);
        queueWrite(new NotificationFilterPutHRRequest(this.notificationConfigurations, this));
    }

    private String[] getQuickReplies() {
        ArrayList<String> configuredReplies = new ArrayList<>();
        Prefs prefs = new Prefs(getDeviceSpecificPreferences());
        for (int i = 1; i <= 16; i++) {
            String quickReply = prefs.getString("canned_message_dismisscall_" + i, null);
            if (quickReply != null) {
                configuredReplies.add(quickReply);
            }
        }
        return (String[]) configuredReplies.toArray(new String[0]);
    }

    public void setQuickRepliesConfiguration() {
        String[] quickReplies = getQuickReplies();
        if (quickReplies.length > 0) {
            NotificationImage quickReplyIcon = new NotificationImage("icMessage.icon", NotificationImage.getEncodedIconFromDrawable(getContext().getResources().getDrawable(C1661R.drawable.ic_message_outline)), 24, 24);
            queueWrite(new NotificationImagePutRequest(quickReplyIcon, this));
            queueWrite(new QuickReplyConfigurationPutRequest(quickReplies, this));
        }
    }

    private File getBackgroundFile() {
        return new File(getContext().getExternalFilesDir(null), "hr_background.bin");
    }

    private void loadBackground() {
        this.backGroundImage = null;
        try {
            FileInputStream fis = new FileInputStream(getBackgroundFile());
            int count = fis.available();
            if (count != 14400) {
                throw new RuntimeException("wrong background file length");
            }
            byte[] file = new byte[14400];
            fis.read(file);
            fis.close();
            this.backGroundImage = AssetImageFactory.createAssetImage(file, 0, 0, 0);
        } catch (FileNotFoundException e) {
            SharedPreferences preferences = getDeviceSpecificPreferences();
            if (preferences.getBoolean(DeviceSettingsPreferenceConst.PREF_HYBRID_HR_FORCE_WHITE_COLOR, false)) {
                Bitmap whiteBitmap = Bitmap.createBitmap(MiBandService.NOTIFY_PAIR_CANCEL, MiBandService.NOTIFY_PAIR_CANCEL, Bitmap.Config.ARGB_8888);
                new Canvas(whiteBitmap).drawColor(-1);
                try {
                    this.backGroundImage = AssetImageFactory.createAssetImage(whiteBitmap, true, 0, 1, 0);
                } catch (IOException e2) {
                    this.LOG.error("Backgroundimage error", (Throwable) e2);
                }
            }
        } catch (IOException e3) {
            e = e3;
            C2505GB.log("error opening background file", 3, e);
            C2505GB.toast("error opening background file", 1, 3);
        } catch (RuntimeException e4) {
            e = e4;
            C2505GB.log("error opening background file", 3, e);
            C2505GB.toast("error opening background file", 1, 3);
        }
    }

    @Override // id.icapps.savera.service.devices.qhybrid.adapter.WatchAdapter
    public void setBackgroundImage(byte[] pixels) {
        if (pixels == null) {
            getBackgroundFile().delete();
            loadBackground();
        } else {
            this.backGroundImage = AssetImageFactory.createAssetImage(pixels, 0, 0, 0);
            try {
                FileOutputStream fos = new FileOutputStream(getBackgroundFile(), false);
                fos.write(pixels);
            } catch (IOException e) {
                C2505GB.log("error saving background", 3, e);
                C2505GB.toast("error persistent saving background", 1, 3);
            }
        }
        renderWidgets();
    }

    /* JADX WARN: Removed duplicated region for block: B:42:0x0269  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    private void loadWidgets() {
        /*
            Method dump skipped, instructions count: 692
            To view this dump add '--comments-level debug' option
        */
        throw new UnsupportedOperationException("Method not decompiled: id.icapps.savera.service.devices.qhybrid.adapter.fossil_hr.FossilHRWatchAdapter.loadWidgets():void");
    }

    public void setInstalledApplications(List<ApplicationInformation> installedApplications) {
        GBDeviceApp.Type appType;
        this.installedApplications = installedApplications;
        GBDeviceEventAppInfo appInfoEvent = new GBDeviceEventAppInfo();
        appInfoEvent.apps = new GBDeviceApp[installedApplications.size()];
        for (int i = 0; i < installedApplications.size(); i++) {
            String appName = installedApplications.get(i).getAppName();
            String appVersion = installedApplications.get(i).getAppVersion();
            UUID appUUID = UUID.nameUUIDFromBytes(appName.getBytes(StandardCharsets.UTF_8));
            if (installedApplications.get(i).getAppName().endsWith("App")) {
                appType = GBDeviceApp.Type.APP_GENERIC;
            } else {
                appType = GBDeviceApp.Type.WATCHFACE;
            }
            appInfoEvent.apps[i] = new GBDeviceApp(appUUID, appName, "(unknown)", appVersion, appType);
        }
        getDeviceSupport().evaluateGBDeviceEvent(appInfoEvent);
    }

    private void uploadWidgets() {
        ArrayList<Widget> systemWidgets = new ArrayList<>(widgets.size());
        Iterator<Widget> it = widgets.iterator();
        while (it.hasNext()) {
            Widget widget = it.next();
            if (!(widget instanceof CustomWidget) && !widget.getWidgetType().isCustom()) {
                systemWidgets.add(widget);
            }
        }
        queueWrite(new WidgetsPutRequest((Widget[]) systemWidgets.toArray(new Widget[0]), this));
    }

    private void renderWidgets() {
        Bitmap circleBitmap;
        int i;
        Version firmwareVersion;
        Prefs prefs;
        Version firmwareVersion2;
        Prefs prefs2;
        Version firmwareVersion3 = getCleanFWVersion();
        if (firmwareVersion3 != null && firmwareVersion3.greaterOrEqualThan(new Version("2.20"))) {
            return;
        }
        Prefs prefs3 = new Prefs(GBApplication.getDeviceSpecificSharedPrefs(getDeviceSupport().getDevice().getAddress()));
        boolean forceWhiteBackground = prefs3.getBoolean(DeviceSettingsPreferenceConst.PREF_HYBRID_HR_FORCE_WHITE_COLOR, false);
        boolean drawCircles = prefs3.getBoolean(DeviceSettingsPreferenceConst.PREF_HYBRID_HR_DRAW_WIDGET_CIRCLES, false);
        int i2 = -1;
        int i3 = 76;
        boolean z = true;
        if (!drawCircles) {
            circleBitmap = null;
        } else {
            Bitmap circleBitmap2 = Bitmap.createBitmap(76, 76, Bitmap.Config.ARGB_8888);
            Canvas circleCanvas = new Canvas(circleBitmap2);
            Paint circlePaint = new Paint();
            circlePaint.setAntiAlias(true);
            circlePaint.setColor(forceWhiteBackground ? -1 : ViewCompat.MEASURED_STATE_MASK);
            circlePaint.setStyle(Paint.Style.FILL);
            circlePaint.setStrokeWidth(3.0f);
            circleCanvas.drawCircle(38.0f, 38.0f, 35.0f, circlePaint);
            circlePaint.setColor(forceWhiteBackground ? ViewCompat.MEASURED_STATE_MASK : -1);
            circlePaint.setStyle(Paint.Style.STROKE);
            circlePaint.setStrokeWidth(3.0f);
            circleCanvas.drawCircle(38.0f, 38.0f, 35.0f, circlePaint);
            circleBitmap = circleBitmap2;
        }
        try {
            ArrayList<AssetImage> widgetImages = new ArrayList<>();
            if (this.backGroundImage != null) {
                try {
                    widgetImages.add(this.backGroundImage);
                } catch (IOException e) {
                    e = e;
                    this.LOG.error("Error while rendering widgets", (Throwable) e);
                    return;
                }
            }
            int i4 = 0;
            while (i4 < widgets.size()) {
                Widget w = widgets.get(i4);
                if (!(w instanceof CustomWidget)) {
                    if (w.getWidgetType() == Widget.WidgetType.LAST_NOTIFICATION) {
                        Bitmap widgetBitmap = Bitmap.createBitmap(i3, i3, Bitmap.Config.ARGB_8888);
                        Canvas widgetCanvas = new Canvas(widgetBitmap);
                        if (drawCircles) {
                            widgetCanvas.drawBitmap(circleBitmap, 0.0f, 0.0f, (Paint) null);
                        }
                        Paint p = new Paint();
                        p.setStyle(Paint.Style.FILL);
                        p.setTextSize(10.0f);
                        p.setColor(i2);
                        if (this.lastPostedApp != null) {
                            Bitmap icon = Bitmap.createScaledBitmap(this.appIconCache.get(this.lastPostedApp), 40, 40, z);
                            if (icon == null) {
                                i = i4;
                            } else {
                                i = i4;
                                widgetCanvas.drawBitmap(icon, (float) (38.0d - (icon.getWidth() / 2.0d)), (float) (38.0d - (icon.getHeight() / 2.0d)), (Paint) null);
                            }
                        } else {
                            i = i4;
                        }
                        widgetImages.add(AssetImageFactory.createAssetImage(widgetBitmap, true, w.getAngle(), w.getDistance(), 1));
                        firmwareVersion = firmwareVersion3;
                        prefs = prefs3;
                        z = true;
                    } else {
                        i = i4;
                        if (!drawCircles) {
                            firmwareVersion = firmwareVersion3;
                            prefs = prefs3;
                            z = true;
                        } else {
                            widgetImages.add(AssetImageFactory.createAssetImage(circleBitmap, true, w.getAngle(), w.getDistance(), 1));
                            firmwareVersion = firmwareVersion3;
                            prefs = prefs3;
                            z = true;
                        }
                    }
                } else {
                    i = i4;
                    CustomWidget widget = (CustomWidget) w;
                    Bitmap widgetBitmap2 = Bitmap.createBitmap(76, 76, Bitmap.Config.ARGB_8888);
                    Canvas widgetCanvas2 = new Canvas(widgetBitmap2);
                    if (drawCircles) {
                        widgetCanvas2.drawBitmap(circleBitmap, 0.0f, 0.0f, (Paint) null);
                    }
                    Iterator<CustomWidgetElement> it = widget.getElements().iterator();
                    while (true) {
                        if (!it.hasNext()) {
                            firmwareVersion = firmwareVersion3;
                            prefs = prefs3;
                            break;
                        }
                        CustomWidgetElement element = it.next();
                        if (element.getWidgetElementType() == CustomWidgetElement.WidgetElementType.TYPE_BACKGROUND) {
                            File imageFile = new File(element.getValue());
                            if (!imageFile.exists()) {
                                firmwareVersion2 = firmwareVersion3;
                                prefs2 = prefs3;
                            } else if (imageFile.isFile()) {
                                Bitmap imageBitmap = BitmapFactory.decodeFile(element.getValue());
                                if (imageBitmap == null) {
                                    Version firmwareVersion4 = firmwareVersion3;
                                    try {
                                        Prefs prefs4 = prefs3;
                                        this.LOG.debug("image file " + element.getValue() + " could not be decoded");
                                        firmwareVersion3 = firmwareVersion4;
                                        prefs3 = prefs4;
                                    } catch (IOException e2) {
                                        e = e2;
                                        this.LOG.error("Error while rendering widgets", (Throwable) e);
                                        return;
                                    }
                                } else {
                                    firmwareVersion = firmwareVersion3;
                                    prefs = prefs3;
                                    Bitmap scaledBitmap = Bitmap.createScaledBitmap(imageBitmap, 76, 76, false);
                                    widgetCanvas2.drawBitmap(scaledBitmap, 0.0f, 0.0f, (Paint) null);
                                    break;
                                }
                            } else {
                                firmwareVersion2 = firmwareVersion3;
                                prefs2 = prefs3;
                            }
                            try {
                                this.LOG.debug("Image file " + element.getValue() + " not found");
                                firmwareVersion3 = firmwareVersion2;
                                prefs3 = prefs2;
                            } catch (IOException e3) {
                                e = e3;
                                this.LOG.error("Error while rendering widgets", (Throwable) e);
                                return;
                            }
                        }
                    }
                    Iterator<CustomWidgetElement> it2 = widget.getElements().iterator();
                    while (it2.hasNext()) {
                        CustomWidgetElement element2 = it2.next();
                        if (element2.getWidgetElementType() == CustomWidgetElement.WidgetElementType.TYPE_TEXT) {
                            Paint textPaint = new Paint();
                            textPaint.setStrokeWidth(4.0f);
                            textPaint.setTextSize(17.0f);
                            textPaint.setStyle(Paint.Style.FILL);
                            textPaint.setColor(forceWhiteBackground ? ViewCompat.MEASURED_STATE_MASK : -1);
                            textPaint.setTextAlign(Paint.Align.CENTER);
                            widgetCanvas2.drawText(element2.getValue(), element2.getX(), element2.getY() - ((textPaint.descent() + textPaint.ascent()) / 2.0f), textPaint);
                        } else if (element2.getWidgetElementType() == CustomWidgetElement.WidgetElementType.TYPE_IMAGE) {
                            Bitmap imageBitmap2 = BitmapFactory.decodeFile(element2.getValue());
                            widgetCanvas2.drawBitmap(imageBitmap2, element2.getX() - (imageBitmap2.getWidth() / 2.0f), element2.getY() - (imageBitmap2.getHeight() / 2.0f), (Paint) null);
                        }
                    }
                    z = true;
                    widgetImages.add(AssetImageFactory.createAssetImage(widgetBitmap2, true, widget.getAngle(), widget.getDistance(), 1));
                }
                i4 = i + 1;
                firmwareVersion3 = firmwareVersion;
                prefs3 = prefs;
                i2 = -1;
                i3 = 76;
            }
            AssetImage[] images = (AssetImage[]) widgetImages.toArray(new AssetImage[0]);
            ArrayList<AssetImage> pushFiles = new ArrayList<>(4);
            for (AssetImage image : images) {
                Iterator<AssetImage> it3 = pushFiles.iterator();
                while (true) {
                    if (it3.hasNext()) {
                        AssetImage pushedImage = it3.next();
                        if (image.getFileName().equals(pushedImage.getFileName())) {
                            break;
                        }
                    } else {
                        pushFiles.add(image);
                        break;
                    }
                }
            }
            if (pushFiles.size() > 0) {
                queueWrite(new AssetFilePutRequest((AssetFile[]) pushFiles.toArray(new AssetImage[0]), FileHandle.ASSET_BACKGROUND_IMAGES, this));
            }
            queueWrite(new ImagesSetRequest(images, this));
        } catch (IOException e4) {
            e = e4;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleFileDownload(String name, byte[] file, boolean toCache) {
        Intent resultIntent = new Intent(QHybridSupport.QHYBRID_ACTION_DOWNLOADED_FILE);
        File outputFile = new File(getContext().getExternalFilesDir("download"), name + "_" + System.currentTimeMillis() + ".bin");
        try {
            FileOutputStream fos = new FileOutputStream(outputFile);
            fos.write(file);
            fos.close();
            resultIntent.putExtra("EXTRA_SUCCESS", true);
            resultIntent.putExtra("EXTRA_PATH", outputFile.getAbsolutePath());
            resultIntent.putExtra("EXTRA_NAME", name);
            resultIntent.putExtra("EXTRA_TOCACHE", toCache);
            this.LOG.info("Wrote downloaded file to " + outputFile.getAbsolutePath());
        } catch (IOException e) {
            this.LOG.error("Error while downloading file", (Throwable) e);
            resultIntent.putExtra("EXTRA_SUCCESS", false);
        }
        LocalBroadcastManager.getInstance(getContext()).sendBroadcast(resultIntent);
    }

    @Override // id.icapps.savera.service.devices.qhybrid.adapter.WatchAdapter
    public void uploadFileGenerateHeader(FileHandle handle, String filePath, boolean fileIsEncrypted) {
        final Intent resultIntent = new Intent(QHybridSupport.QHYBRID_ACTION_UPLOADED_FILE);
        try {
            FileInputStream fis = new FileInputStream(filePath);
            byte[] fileData = new byte[fis.available()];
            fis.read(fileData);
            fis.close();
            queueWrite(new FilePutRequest(handle, fileData, this) { // from class: id.icapps.savera.service.devices.qhybrid.adapter.fossil_hr.FossilHRWatchAdapter.6
                @Override // id.icapps.savera.service.devices.qhybrid.requests.fossil.file.FilePutRawRequest
                public void onFilePut(boolean success) {
                    resultIntent.putExtra("EXTRA_SUCCESS", success);
                    LocalBroadcastManager.getInstance(FossilHRWatchAdapter.this.getContext()).sendBroadcast(resultIntent);
                }
            });
        } catch (IOException e) {
            this.LOG.error("Error while reading file", (Throwable) e);
            resultIntent.putExtra("EXTRA_SUCCESS", false);
            LocalBroadcastManager.getInstance(getContext()).sendBroadcast(resultIntent);
        }
    }

    @Override // id.icapps.savera.service.devices.qhybrid.adapter.WatchAdapter
    public void uploadFileIncludesHeader(String filePath) {
        Intent resultIntent = new Intent(QHybridSupport.QHYBRID_ACTION_UPLOADED_FILE);
        try {
            FileInputStream fis = new FileInputStream(filePath);
            uploadFileIncludesHeader(fis);
            fis.close();
        } catch (Exception e) {
            this.LOG.error("Error while uploading file", (Throwable) e);
            resultIntent.putExtra("EXTRA_SUCCESS", false);
            LocalBroadcastManager.getInstance(getContext()).sendBroadcast(resultIntent);
        }
    }

    private void uploadFileIncludesHeader(InputStream fis) throws IOException {
        final Intent resultIntent = new Intent(QHybridSupport.QHYBRID_ACTION_UPLOADED_FILE);
        byte[] fileData = new byte[fis.available()];
        fis.read(fileData);
        short handleBytes = (short) ((fileData[0] & 255) | ((fileData[1] & 255) << 8));
        FileHandle handle = FileHandle.fromHandle(handleBytes);
        if (handle == null) {
            throw new RuntimeException("unknown handle");
        }
        queueWrite(new FilePutRawRequest(handle, fileData, this) { // from class: id.icapps.savera.service.devices.qhybrid.adapter.fossil_hr.FossilHRWatchAdapter.7
            @Override // id.icapps.savera.service.devices.qhybrid.requests.fossil.file.FilePutRawRequest
            public void onFilePut(boolean success) {
                resultIntent.putExtra("EXTRA_SUCCESS", success);
                LocalBroadcastManager.getInstance(FossilHRWatchAdapter.this.getContext()).sendBroadcast(resultIntent);
            }
        });
        if (handle == FileHandle.APP_CODE) {
            listApplications();
        }
    }

    @Override // id.icapps.savera.service.devices.qhybrid.adapter.WatchAdapter
    public void downloadFile(byte majorHandle, byte minorHandle, final String name, boolean fileIsEncrypted, final boolean toCache) {
        if (fileIsEncrypted) {
            queueWrite((FileEncryptedInterface) new FileEncryptedGetRequest(majorHandle, minorHandle, this) { // from class: id.icapps.savera.service.devices.qhybrid.adapter.fossil_hr.FossilHRWatchAdapter.8
                @Override // id.icapps.savera.service.devices.qhybrid.requests.fossil_hr.file.FileEncryptedGetRequest
                public void handleFileData(byte[] fileData) {
                    FossilHRWatchAdapter.this.LOG.debug("downloaded encrypted file");
                    FossilHRWatchAdapter.this.handleFileDownload(name, fileData, toCache);
                }
            });
        } else {
            queueWrite(new FileGetRawRequest(majorHandle, minorHandle, this) { // from class: id.icapps.savera.service.devices.qhybrid.adapter.fossil_hr.FossilHRWatchAdapter.9
                @Override // id.icapps.savera.service.devices.qhybrid.requests.fossil.file.FileGetRawRequest
                public void handleFileRawData(byte[] fileData) {
                    FossilHRWatchAdapter.this.LOG.debug("downloaded regular file");
                    FossilHRWatchAdapter.this.handleFileDownload(name, fileData, toCache);
                }
            });
        }
    }

    @Override // id.icapps.savera.service.devices.qhybrid.adapter.WatchAdapter
    public void handleSetMenuStructure(JSONObject menuStructure) {
        String serialized = menuStructure.toString();
        getDeviceSpecificPreferences().edit().putString("MENU_STRUCTURE_JSON", serialized).apply();
        try {
            String payload = new JSONObject().put("push", new JSONObject().put("set", new JSONObject().put("customWatchFace._.config.menu_structure", menuStructure))).toString();
            pushConfigJson(payload);
        } catch (JSONException e) {
            throw new RuntimeException(e);
        }
    }

    @Override // id.icapps.savera.service.devices.qhybrid.adapter.WatchAdapter
    public void setWidgetContent(String widgetID, String content, boolean renderOnWatch) {
        boolean update = false;
        Iterator<Widget> it = widgets.iterator();
        while (it.hasNext()) {
            Widget widget = it.next();
            if ((widget instanceof CustomWidget) && ((CustomWidget) widget).updateElementValue(widgetID, content)) {
                update = true;
            }
        }
        if (!renderOnWatch || !update) {
            return;
        }
        renderWidgets();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void queueWrite(final FileEncryptedInterface request) {
        try {
            queueWrite(new VerifyPrivateKeyRequest(getSecretKey(), this) { // from class: id.icapps.savera.service.devices.qhybrid.adapter.fossil_hr.FossilHRWatchAdapter.10
                @Override // id.icapps.savera.service.devices.qhybrid.requests.fossil_hr.authentication.VerifyPrivateKeyRequest
                protected void handleAuthenticationResult(boolean success) {
                    if (success) {
                        C2505GB.log("success auth", 1, null);
                        FossilHRWatchAdapter.this.queueWrite((FossilRequest) request, true);
                    }
                }
            });
        } catch (IllegalAccessException e) {
            C2505GB.toast("error getting key: " + e.getMessage(), 1, 3, e);
        }
    }

    @Override // id.icapps.savera.service.devices.qhybrid.adapter.fossil.FossilWatchAdapter, id.icapps.savera.service.devices.qhybrid.adapter.WatchAdapter
    public void onInstallApp(Uri uri) {
        try {
            FossilFileReader fossilFile = new FossilFileReader(uri, getContext());
            if (fossilFile.isFirmware()) {
                super.onInstallApp(uri);
            } else if (fossilFile.isApp() || fossilFile.isWatchface()) {
                UriHelper uriHelper = UriHelper.get(uri, getContext());
                InputStream in = new BufferedInputStream(uriHelper.openInputStream());
                uploadFileIncludesHeader(in);
                in.close();
            }
        } catch (Exception e) {
        }
    }

    private void negotiateSymmetricKey() {
        try {
            queueWrite(new VerifyPrivateKeyRequest(getSecretKey(), this) { // from class: id.icapps.savera.service.devices.qhybrid.adapter.fossil_hr.FossilHRWatchAdapter.11
                @Override // id.icapps.savera.service.devices.qhybrid.requests.fossil_hr.authentication.VerifyPrivateKeyRequest
                protected void handleAuthenticationResult(boolean success) {
                    FossilHRWatchAdapter.this.handleAuthenticationResult(success);
                }
            });
        } catch (IllegalAccessException e) {
            C2505GB.toast("error getting key: " + e.getMessage(), 1, 3, e);
            handleAuthenticationResult(false);
        }
    }

    @Override // id.icapps.savera.service.devices.qhybrid.adapter.fossil.FossilWatchAdapter, id.icapps.savera.service.devices.qhybrid.adapter.WatchAdapter
    public void setTime() {
        if (this.connectionMode == CONNECTION_MODE.NOT_AUTHENTICATED) {
            C2505GB.toast(getContext().getString(C1661R.string.fossil_hr_unavailable_unauthed), 1, 3);
        } else {
            queueWrite((FileEncryptedInterface) new id.icapps.savera.service.devices.qhybrid.requests.fossil_hr.configuration.ConfigurationPutRequest(generateTimeConfigItemNow(), this));
        }
    }

    @Override // id.icapps.savera.service.devices.qhybrid.adapter.WatchAdapter
    public void setMusicInfo(MusicSpec musicSpec) {
        MusicSpec musicSpec2 = new MusicSpec(musicSpec);
        if (musicSpec2.album == null) {
            musicSpec2.album = "";
        }
        if (musicSpec2.artist == null) {
            musicSpec2.artist = "";
        }
        if (musicSpec2.track == null) {
            musicSpec2.track = "";
        }
        if (this.currentSpec != null && this.currentSpec.album.equals(musicSpec2.album) && this.currentSpec.artist.equals(musicSpec2.artist) && this.currentSpec.track.equals(musicSpec2.track)) {
            return;
        }
        this.currentSpec = musicSpec2;
        try {
            queueWrite(new MusicInfoSetRequest(musicSpec2.artist, musicSpec2.album, musicSpec2.track, this));
        } catch (BufferOverflowException e) {
            C2505GB.log("musicInfo: " + musicSpec2, 3, e);
        }
    }

    @Override // id.icapps.savera.service.devices.qhybrid.adapter.WatchAdapter
    public void setMusicState(MusicStateSpec stateSpec) {
        super.setMusicState(stateSpec);
        queueWrite(new MusicControlRequest(stateSpec.state == 0 ? MusicControlRequest.MUSIC_PHONE_REQUEST.MUSIC_REQUEST_SET_PLAYING : MusicControlRequest.MUSIC_PHONE_REQUEST.MUSIC_REQUEST_SET_PAUSED));
    }

    @Override // id.icapps.savera.service.devices.qhybrid.adapter.WatchAdapter
    public void updateWidgets() {
        loadWidgets();
        renderWidgets();
    }

    @Override // id.icapps.savera.service.devices.qhybrid.adapter.fossil.FossilWatchAdapter, id.icapps.savera.service.devices.qhybrid.adapter.WatchAdapter
    public void onFetchActivityData() {
        if (this.connectionMode == CONNECTION_MODE.NOT_AUTHENTICATED) {
            C2505GB.toast(getContext().getString(C1661R.string.fossil_hr_unavailable_unauthed), 1, 3);
        } else {
            syncSettings();
            queueWrite(new FileLookupRequest(FileHandle.ACTIVITY_FILE, this) { // from class: id.icapps.savera.service.devices.qhybrid.adapter.fossil_hr.FossilHRWatchAdapter.12
                @Override // id.icapps.savera.service.devices.qhybrid.requests.fossil.file.FileLookupRequest
                public void handleFileLookup(final short fileHandle) {
                    FossilHRWatchAdapter.this.queueWrite((FileEncryptedInterface) new FileEncryptedGetRequest(fileHandle, FossilHRWatchAdapter.this) { // from class: id.icapps.savera.service.devices.qhybrid.adapter.fossil_hr.FossilHRWatchAdapter.12.1
                        @Override // id.icapps.savera.service.devices.qhybrid.requests.fossil_hr.file.FileEncryptedGetRequest
                        public void handleFileData(byte[] fileData) {
                            try {
                                DBHandler dbHandler = GBApplication.acquireDB();
                                try {
                                    ActivityFileParser parser = new ActivityFileParser();
                                    ArrayList<ActivityEntry> entries = parser.parseFile(fileData);
                                    HybridHRActivitySampleProvider provider = new HybridHRActivitySampleProvider(FossilHRWatchAdapter.this.getDeviceSupport().getDevice(), dbHandler.getDaoSession());
                                    HybridHRActivitySample[] samples = new HybridHRActivitySample[entries.size()];
                                    Long userId = DBHelper.getUser(dbHandler.getDaoSession()).getId();
                                    Long deviceId = DBHelper.getDevice(FossilHRWatchAdapter.this.getDeviceSupport().getDevice(), dbHandler.getDaoSession()).getId();
                                    for (int i = 0; i < entries.size(); i++) {
                                        samples[i] = entries.get(i).toDAOActivitySample(userId.longValue(), deviceId.longValue());
                                    }
                                    provider.addGBActivitySamples(samples);
                                    if (FossilHRWatchAdapter.this.saveRawActivityFiles) {
                                        FossilHRWatchAdapter.this.writeFile(String.valueOf(System.currentTimeMillis()), fileData);
                                    }
                                    FossilHRWatchAdapter.this.queueWrite(new FileDeleteRequest(fileHandle));
                                    C2505GB.updateTransferNotification(null, "", false, 100, FossilHRWatchAdapter.this.getContext());
                                    C2505GB.signalActivityDataFinish(FossilHRWatchAdapter.this.getDeviceSupport().getDevice());
                                    FossilHRWatchAdapter.this.LOG.debug("Synchronized activity data");
                                    if (dbHandler != null) {
                                        dbHandler.close();
                                    }
                                } finally {
                                }
                            } catch (Exception ex) {
                                C2505GB.toast(FossilHRWatchAdapter.this.getContext(), "Error saving steps data: " + ex.getLocalizedMessage(), 1, 3);
                                FossilHRWatchAdapter.this.LOG.error("Error saving steps data: ", (Throwable) ex);
                                C2505GB.updateTransferNotification(null, "Data transfer failed", false, 0, FossilHRWatchAdapter.this.getContext());
                            }
                            FossilHRWatchAdapter.this.getDeviceSupport().getDevice().unsetBusyTask();
                            FossilHRWatchAdapter.this.getDeviceSupport().getDevice().sendDeviceUpdateIntent(FossilHRWatchAdapter.this.getContext());
                        }
                    });
                }

                @Override // id.icapps.savera.service.devices.qhybrid.requests.fossil.file.FileLookupRequest
                public void handleFileLookupError(FileLookupRequest.FILE_LOOKUP_ERROR error) {
                    if (error == FileLookupRequest.FILE_LOOKUP_ERROR.FILE_EMPTY) {
                        FossilHRWatchAdapter.this.LOG.debug("No activity data to sync");
                        FossilHRWatchAdapter.this.getDeviceSupport().getDevice().unsetBusyTask();
                        C2505GB.updateTransferNotification(null, "", false, 100, FossilHRWatchAdapter.this.getContext());
                        FossilHRWatchAdapter.this.getDeviceSupport().getDevice().sendDeviceUpdateIntent(FossilHRWatchAdapter.this.getContext());
                        return;
                    }
                    throw new RuntimeException("strange lookup stuff");
                }
            });
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void writeFile(String fileName, byte[] value) {
        File activityDir = new File(getContext().getExternalFilesDir(null), "activity_hr");
        activityDir.mkdir();
        File f = new File(activityDir, fileName);
        try {
            f.createNewFile();
            FileOutputStream fos = new FileOutputStream(f);
            fos.write(value);
            fos.close();
            C2505GB.toast("saved file data", 0, 1);
        } catch (IOException e) {
            C2505GB.log("file error", 3, e);
        }
    }

    private void syncSettings() {
        if (this.connectionMode == CONNECTION_MODE.NOT_AUTHENTICATED) {
            C2505GB.toast(getContext().getString(C1661R.string.fossil_hr_unavailable_unauthed), 1, 3);
        } else {
            queueWrite((FileEncryptedInterface) new ConfigurationGetRequest(this));
        }
    }

    @Override // id.icapps.savera.service.devices.qhybrid.adapter.fossil.FossilWatchAdapter, id.icapps.savera.service.devices.qhybrid.adapter.WatchAdapter
    public void setActivityHand(double progress) {
    }

    private boolean isNotificationWidgetVisible() {
        Iterator<Widget> it = widgets.iterator();
        while (it.hasNext()) {
            Widget widget = it.next();
            if (widget.getWidgetType() == Widget.WidgetType.LAST_NOTIFICATION) {
                return true;
            }
        }
        return false;
    }

    public boolean playRawNotification(NotificationSpec notificationSpec) {
        String sourceAppId = notificationSpec.sourceAppId;
        String senderOrTitle = StringUtils.getFirstOf(notificationSpec.sender, notificationSpec.title);
        if (sourceAppId != null && this.appIconCache.get(sourceAppId) == null) {
            Drawable icon = null;
            try {
                if (notificationSpec.iconId != 0) {
                    Context sourcePackageContext = getContext().createPackageContext(sourceAppId, 0);
                    icon = ResourcesCompat.getDrawable(sourcePackageContext.getResources(), notificationSpec.iconId, null);
                }
                if (icon == null) {
                    icon = NotificationUtils.getAppIcon(getContext(), sourceAppId);
                }
                Bitmap iconBitmap = BitmapUtil.convertDrawableToBitmap(icon);
                this.appIconCache.put(sourceAppId, iconBitmap);
                setNotificationConfigurations();
            } catch (PackageManager.NameNotFoundException e) {
                this.LOG.error("Error while updating notification icons", (Throwable) e);
            }
        }
        boolean packageFound = false;
        try {
            for (NotificationHRConfiguration configuration : this.notificationConfigurations) {
                if (configuration.getPackageName().equals(sourceAppId)) {
                    this.LOG.info("Package found in notificationConfigurations, using custom icon: " + sourceAppId);
                    queueWrite(new PlayTextNotificationRequest(sourceAppId, senderOrTitle, notificationSpec, this));
                    packageFound = true;
                }
            }
            if (!packageFound) {
                this.LOG.info("Package not found in notificationConfigurations, using generic icon: " + sourceAppId);
                queueWrite(new PlayTextNotificationRequest("generic", senderOrTitle, notificationSpec, this));
            }
        } catch (Exception e2) {
            this.LOG.error("Error while forwarding notification", (Throwable) e2);
        }
        if (isNotificationWidgetVisible() && sourceAppId != null && !sourceAppId.equals(this.lastPostedApp)) {
            this.lastPostedApp = sourceAppId;
            renderWidgets();
            return true;
        }
        return true;
    }

    @Override // id.icapps.savera.service.devices.qhybrid.adapter.WatchAdapter
    public void onDeleteNotification(int id2) {
        super.onDeleteNotification(id2);
        try {
            queueWrite(new DismissTextNotificationRequest(id2, this));
        } catch (Exception e) {
            this.LOG.error("Error while dismissing notification", (Throwable) e);
        }
        Iterator<String> it = NotificationListener.notificationStack.iterator();
        while (it.hasNext()) {
            String app = it.next();
            if (app.equals(this.lastPostedApp)) {
                return;
            }
        }
        this.lastPostedApp = null;
        if (isNotificationWidgetVisible()) {
            renderWidgets();
        }
    }

    @Override // id.icapps.savera.service.devices.qhybrid.adapter.WatchAdapter
    public void onSetCallState(CallSpec callSpec) {
        super.onSetCallState(callSpec);
        String[] quickReplies = getQuickReplies();
        boolean quickRepliesEnabled = quickReplies.length > 0 && callSpec.number != null && callSpec.number.matches("^\\+(?:[0-9] ?){6,14}[0-9]$");
        if (callSpec.command == 2) {
            this.currentCallSpec = callSpec;
            queueWrite(new PlayCallNotificationRequest(StringUtils.getFirstOf(callSpec.name, callSpec.number), true, quickRepliesEnabled, callSpec.dndSuppressed, this));
        } else {
            this.currentCallSpec = null;
            queueWrite(new PlayCallNotificationRequest(StringUtils.getFirstOf(callSpec.name, callSpec.number), false, quickRepliesEnabled, callSpec.dndSuppressed, this));
        }
    }

    private int getIconForConditionCode(int i, boolean z) {
        if (i == 800 || i == 951) {
            return z ? 1 : 0;
        }
        if (i > 800 && i < 900) {
            return z ? 4 : 3;
        }
        if (i >= 300 && i < 400) {
            return 5;
        }
        if (i >= 500 && i < 600) {
            return 5;
        }
        if ((i >= 700 && i < 732) || i == 741 || i == 751 || i == 761 || i == 762 || i == 771) {
            return 2;
        }
        if (i == 781) {
            return 10;
        }
        if (i >= 200 && i < 300) {
            return 8;
        }
        if (i < 600 || i > 602) {
            if ((i >= 611 && i <= 622) || i == 906) {
                return 5;
            }
            if ((i >= 907 && i < 957) || i == 905 || i == 900 || i == 901 || i == 902 || i == 962) {
                return 10;
            }
            return z ? 1 : 0;
        }
        return 6;
    }

    @Override // id.icapps.savera.service.devices.qhybrid.adapter.WatchAdapter
    public void onSendWeather(WeatherSpec weatherSpec) {
        String str;
        boolean isNight;
        String str2;
        String str3;
        String str4 = "c";
        String str5 = "unit";
        boolean isNight2 = false;
        if (weatherSpec.sunRise == 0 || weatherSpec.sunSet == 0) {
            Location location = weatherSpec.getLocation();
            if (location == null) {
                location = new CurrentPosition().getLastKnownLocation();
            }
            ZonedDateTime now = ZonedDateTime.now();
            SunriseTransitSet sunriseTransitSet = SPA.calculateSunriseTransitSet(now, location.getLatitude(), location.getLongitude(), DeltaT.estimate(now.toLocalDate()));
            if (sunriseTransitSet.getSunrise() != null && sunriseTransitSet.getSunset() != null) {
                isNight2 = sunriseTransitSet.getSunrise().isAfter(now) || sunriseTransitSet.getSunset().isBefore(now);
            }
        } else {
            isNight2 = ((long) weatherSpec.sunRise) * 1000 > System.currentTimeMillis() || ((long) weatherSpec.sunSet) * 1000 < System.currentTimeMillis();
        }
        long ts = System.currentTimeMillis() / 1000;
        try {
            String str6 = "res";
            JSONObject responseObject = new JSONObject().put(str6, new JSONObject().put(PackageConfigHelper.DB_ID, 0).put("set", new JSONObject().put("weatherInfo", new JSONObject().put("alive", ts + 3600).put("unit", "c").put("temp", weatherSpec.currentTemp - 273).put("cond_id", getIconForConditionCode(weatherSpec.currentConditionCode, isNight2)))));
            queueWrite(new JsonPutRequest(responseObject, this));
            JSONArray forecastWeekArray = new JSONArray();
            String[] weekdays = {"", "Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat"};
            Calendar cal = Calendar.getInstance();
            cal.setTimeInMillis(weatherSpec.timestamp * 1000);
            int i = 0;
            Iterator<WeatherSpec.Daily> it = weatherSpec.forecasts.iterator();
            while (true) {
                str = str6;
                isNight = isNight2;
                if (!it.hasNext()) {
                    str2 = str4;
                    str3 = str5;
                    break;
                }
                try {
                    WeatherSpec.Daily forecast = it.next();
                    Iterator<WeatherSpec.Daily> it2 = it;
                    str2 = str4;
                    cal.add(5, 1);
                    int dayOfWeek = cal.get(7);
                    Calendar cal2 = cal;
                    str3 = str5;
                    forecastWeekArray.put(new JSONObject().put(ClockContract.InstancesColumns.DAY, weekdays[dayOfWeek]).put("cond_id", getIconForConditionCode(forecast.conditionCode, false)).put("high", forecast.maxTemp - 273).put("low", forecast.minTemp - 273));
                    i++;
                    if (i != 3) {
                        it = it2;
                        str6 = str;
                        isNight2 = isNight;
                        str4 = str2;
                        cal = cal2;
                        str5 = str3;
                    }
                } catch (JSONException e) {
                    e = e;
                    this.LOG.error("JSON exception: ", (Throwable) e);
                }
            }
            try {
                JSONArray forecastDayArray = new JSONArray();
                int[] hours = {0, 0, 0};
                int length = hours.length;
                int i2 = 0;
                while (i2 < length) {
                    int hour = hours[i2];
                    int[] hours2 = hours;
                    int i3 = i;
                    int i4 = length;
                    forecastDayArray.put(new JSONObject().put("hour", hour).put("cond_id", 0).put("temp", 0));
                    i2++;
                    hours = hours2;
                    i = i3;
                    length = i4;
                }
                JSONObject forecastResponseObject = new JSONObject().put(str, new JSONObject().put(PackageConfigHelper.DB_ID, 0).put("set", new JSONObject().put("weatherApp._.config.locations", new JSONArray().put(new JSONObject().put("alive", ts + 3600).put("city", weatherSpec.location).put(str3, str2).put("temp", weatherSpec.currentTemp - 273).put("high", weatherSpec.todayMaxTemp - 273).put("low", weatherSpec.todayMinTemp - 273).put("rain", weatherSpec.precipProbability).put("uv", Math.round(weatherSpec.uvIndex)).put(C2505GB.DISPLAY_MESSAGE_MESSAGE, weatherSpec.currentCondition).put("cond_id", getIconForConditionCode(weatherSpec.currentConditionCode, isNight)).put("forecast_day", forecastDayArray).put("forecast_week", forecastWeekArray)))));
                queueWrite(new JsonPutRequest(forecastResponseObject, this));
            } catch (JSONException e2) {
                e = e2;
                this.LOG.error("JSON exception: ", (Throwable) e);
            }
        } catch (JSONException e3) {
            e = e3;
        }
    }

    public void onSendChanceOfRain(WeatherSpec weatherSpec) {
        long ts = System.currentTimeMillis();
        try {
            JSONObject rainObject = new JSONObject().put("res", new JSONObject().put("set", new JSONObject().put("widgetChanceOfRain._.config.info", new JSONObject().put("alive", 900 + (ts / 1000)).put("rain", weatherSpec.precipProbability))));
            queueWrite(new JsonPutRequest(rainObject, this));
        } catch (JSONException e) {
            this.LOG.error("JSON exception: ", (Throwable) e);
        }
    }

    public void onSendUVIndex(WeatherSpec weatherSpec) {
        long ts = System.currentTimeMillis();
        try {
            JSONObject rainObject = new JSONObject().put("res", new JSONObject().put("set", new JSONObject().put("widgetUV._.config.info", new JSONObject().put("alive", 900 + (ts / 1000)).put("uv", Math.round(weatherSpec.uvIndex)))));
            queueWrite(new JsonPutRequest(rainObject, this));
        } catch (JSONException e) {
            this.LOG.error("JSON exception: ", (Throwable) e);
        }
    }

    @Override // id.icapps.savera.service.devices.qhybrid.adapter.WatchAdapter
    public void factoryReset() {
        queueWrite(new FactoryResetRequest());
    }

    @Override // id.icapps.savera.service.devices.qhybrid.adapter.fossil.FossilWatchAdapter, id.icapps.savera.service.devices.qhybrid.adapter.WatchAdapter
    public void onTestNewFunction() {
        setVibrationStrengthFromConfig();
    }

    public byte[] getSecretKey() throws IllegalAccessException {
        byte[] authKeyBytes = new byte[16];
        SharedPreferences sharedPrefs = GBApplication.getDeviceSpecificSharedPrefs(getDeviceSupport().getDevice().getAddress());
        String authKey = sharedPrefs.getString(DeviceSettingsPreferenceConst.PREF_AUTH_KEY, null);
        if (authKey != null && !authKey.isEmpty()) {
            String authKey2 = authKey.replace(org.apache.commons.lang3.StringUtils.SPACE, "").replace("0x", "");
            if (authKey2.length() != 32) {
                throw new IllegalAccessException("Key should be 16 bytes long as hex string");
            }
            byte[] srcBytes = C2505GB.hexStringToByteArray(authKey2);
            System.arraycopy(srcBytes, 0, authKeyBytes, 0, Math.min(srcBytes.length, 16));
        }
        return authKeyBytes;
    }

    @Override // id.icapps.savera.service.devices.qhybrid.adapter.WatchAdapter
    public void pushConfigJson(String configJson) {
        queueWrite(new JsonPutRequest(configJson.replace(org.apache.commons.lang3.StringUtils.f882LF, ""), this));
    }

    public void setPhoneRandomNumber(byte[] phoneRandomNumber) {
        this.phoneRandomNumber = phoneRandomNumber;
    }

    public byte[] getPhoneRandomNumber() {
        return this.phoneRandomNumber;
    }

    public void setWatchRandomNumber(byte[] watchRandomNumber) {
        this.watchRandomNumber = watchRandomNumber;
    }

    public byte[] getWatchRandomNumber() {
        return this.watchRandomNumber;
    }

    @Override // id.icapps.savera.service.devices.qhybrid.adapter.fossil.FossilWatchAdapter, id.icapps.savera.service.devices.qhybrid.adapter.WatchAdapter
    public void overwriteButtons(String jsonConfigString) {
        try {
            SharedPreferences prefs = getDeviceSpecificPreferences();
            String singlePressEvent = "short_press_release";
            Version firmwareVersion = getCleanFWVersion();
            if (firmwareVersion != null && firmwareVersion.smallerThan(new Version("2.19"))) {
                singlePressEvent = "single_click";
            }
            ArrayList<ButtonConfiguration> configs = new ArrayList<>(6);
            configs.add(new ButtonConfiguration("top_" + singlePressEvent, prefs.getString(DeviceSettingsPreferenceConst.PREF_BUTTON_1_FUNCTION_SHORT, "weatherApp")));
            configs.add(new ButtonConfiguration("top_hold", prefs.getString(DeviceSettingsPreferenceConst.PREF_BUTTON_1_FUNCTION_LONG, "weatherApp")));
            configs.add(new ButtonConfiguration("middle_" + singlePressEvent, prefs.getString(DeviceSettingsPreferenceConst.PREF_BUTTON_2_FUNCTION_SHORT, "commuteApp")));
            if (firmwareVersion != null && firmwareVersion.greaterOrEqualThan(new Version("3.0"))) {
                configs.add(new ButtonConfiguration("middle_hold", prefs.getString(DeviceSettingsPreferenceConst.PREF_BUTTON_2_FUNCTION_LONG, "launcherApp")));
            }
            configs.add(new ButtonConfiguration("bottom_" + singlePressEvent, prefs.getString(DeviceSettingsPreferenceConst.PREF_BUTTON_3_FUNCTION_SHORT, "musicApp")));
            configs.add(new ButtonConfiguration("bottom_hold", prefs.getString(DeviceSettingsPreferenceConst.PREF_BUTTON_3_FUNCTION_LONG, "musicApp")));
            ArrayList<ButtonConfiguration> availableConfigs = new ArrayList<>();
            Iterator<ButtonConfiguration> it = configs.iterator();
            while (it.hasNext()) {
                ButtonConfiguration config = it.next();
                for (ApplicationInformation installedApp : this.installedApplications) {
                    if (!installedApp.getAppName().equals(config.getAction()) && !config.getAction().equals("workoutApp")) {
                    }
                    availableConfigs.add(config);
                }
            }
            queueWrite(new ButtonConfigurationPutRequest((ButtonConfiguration[]) availableConfigs.toArray(new ButtonConfiguration[0]), this));
            for (ApplicationInformation info : this.installedApplications) {
                if (info.getAppName().equals("commuteApp")) {
                    JSONArray jsonArray = new JSONArray(GBApplication.getPrefs().getString(CommuteActionsActivity.CONFIG_KEY_Q_ACTIONS, "[]"));
                    String[] menuItems = new String[jsonArray.length()];
                    for (int i = 0; i < jsonArray.length(); i++) {
                        menuItems[i] = jsonArray.getString(i);
                    }
                    queueWrite(new CommuteConfigPutRequest(menuItems, this));
                    return;
                }
            }
        } catch (JSONException e) {
            this.LOG.error("Error while configuring buttons", (Throwable) e);
        }
    }

    private void setActivityRecognition() {
        SharedPreferences prefs = getDeviceSpecificPreferences();
        boolean runningEnabled = prefs.getBoolean(DeviceSettingsPreferenceConst.PREF_HYBRID_HR_ACTIVITY_RECOGNITION_RUNNING_ENABLED, false);
        boolean runningAskFirst = prefs.getBoolean(DeviceSettingsPreferenceConst.PREF_HYBRID_HR_ACTIVITY_RECOGNITION_RUNNING_ASK_FIRST, false);
        int runningMinutes = Integer.parseInt(prefs.getString(DeviceSettingsPreferenceConst.PREF_HYBRID_HR_ACTIVITY_RECOGNITION_RUNNING_MINUTES, "3"));
        boolean bikingEnabled = prefs.getBoolean(DeviceSettingsPreferenceConst.PREF_HYBRID_HR_ACTIVITY_RECOGNITION_BIKING_ENABLED, false);
        boolean bikingAskFirst = prefs.getBoolean(DeviceSettingsPreferenceConst.PREF_HYBRID_HR_ACTIVITY_RECOGNITION_BIKING_ASK_FIRST, false);
        int bikingMinutes = Integer.parseInt(prefs.getString(DeviceSettingsPreferenceConst.PREF_HYBRID_HR_ACTIVITY_RECOGNITION_BIKING_MINUTES, "5"));
        boolean walkingEnabled = prefs.getBoolean(DeviceSettingsPreferenceConst.PREF_HYBRID_HR_ACTIVITY_RECOGNITION_WALKING_ENABLED, false);
        boolean walkingAskFirst = prefs.getBoolean(DeviceSettingsPreferenceConst.PREF_HYBRID_HR_ACTIVITY_RECOGNITION_WALKING_ASK_FIRST, false);
        int walkingMinutes = Integer.parseInt(prefs.getString(DeviceSettingsPreferenceConst.PREF_HYBRID_HR_ACTIVITY_RECOGNITION_WALKING_MINUTES, "10"));
        boolean rowingEnabled = prefs.getBoolean(DeviceSettingsPreferenceConst.PREF_HYBRID_HR_ACTIVITY_RECOGNITION_ROWING_ENABLED, false);
        boolean rowingAskFirst = prefs.getBoolean(DeviceSettingsPreferenceConst.PREF_HYBRID_HR_ACTIVITY_RECOGNITION_ROWING_ASK_FIRST, false);
        int rowingMinutes = Integer.parseInt(prefs.getString(DeviceSettingsPreferenceConst.PREF_HYBRID_HR_ACTIVITY_RECOGNITION_ROWING_MINUTES, "3"));
        if (runningMinutes < 1) {
            runningMinutes = 1;
        }
        if (runningMinutes > 255) {
            runningMinutes = 255;
        }
        int runningMinutes2 = runningMinutes;
        if (bikingMinutes < 1) {
            bikingMinutes = 1;
        }
        if (bikingMinutes > 255) {
            bikingMinutes = 255;
        }
        int bikingMinutes2 = bikingMinutes;
        if (walkingMinutes < 1) {
            walkingMinutes = 1;
        }
        if (walkingMinutes > 255) {
            walkingMinutes = 255;
        }
        int walkingMinutes2 = walkingMinutes;
        if (rowingMinutes < 1) {
            rowingMinutes = 1;
        }
        if (rowingMinutes > 255) {
            rowingMinutes = 255;
        }
        ConfigurationPutRequest.FitnessConfigItem fitnessConfigItem = new ConfigurationPutRequest.FitnessConfigItem(runningEnabled, runningAskFirst, runningMinutes2, bikingEnabled, bikingAskFirst, bikingMinutes2, walkingEnabled, walkingAskFirst, walkingMinutes2, rowingEnabled, rowingAskFirst, rowingMinutes);
        queueWrite((FileEncryptedInterface) new id.icapps.savera.service.devices.qhybrid.requests.fossil_hr.configuration.ConfigurationPutRequest(fitnessConfigItem, this));
    }

    private void setInactivityWarning() {
        SharedPreferences prefs = getDeviceSpecificPreferences();
        boolean enabled = prefs.getBoolean(DeviceSettingsPreferenceConst.PREF_INACTIVITY_ENABLE, false);
        int threshold = Integer.parseInt(prefs.getString(DeviceSettingsPreferenceConst.PREF_INACTIVITY_THRESHOLD, "60"));
        String start = prefs.getString(DeviceSettingsPreferenceConst.PREF_INACTIVITY_START, "06:00");
        String end = prefs.getString(DeviceSettingsPreferenceConst.PREF_INACTIVITY_END, "22:00");
        int startHour = Integer.parseInt(start.split(":")[0]);
        int startMinute = Integer.parseInt(start.split(":")[1]);
        int endHour = Integer.parseInt(end.split(":")[0]);
        int endMinute = Integer.parseInt(end.split(":")[1]);
        ConfigurationPutRequest.InactivityWarningItem inactivityWarningItem = new ConfigurationPutRequest.InactivityWarningItem(startHour, startMinute, endHour, endMinute, threshold, enabled);
        queueWrite((FileEncryptedInterface) new id.icapps.savera.service.devices.qhybrid.requests.fossil_hr.configuration.ConfigurationPutRequest(inactivityWarningItem, this));
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    @Override // id.icapps.savera.service.devices.qhybrid.adapter.fossil.FossilWatchAdapter, id.icapps.savera.service.devices.qhybrid.adapter.WatchAdapter
    public void onSendConfiguration(String config) {
        char c;
        switch (config.hashCode()) {
            case -1869609868:
                if (config.equals(DeviceSettingsPreferenceConst.PREF_HYBRID_HR_ACTIVITY_RECOGNITION_ROWING_ASK_FIRST)) {
                    c = 24;
                    break;
                }
                c = 65535;
                break;
            case -1740825527:
                if (config.equals(DeviceSettingsPreferenceConst.PREF_HYBRID_HR_ACTIVITY_RECOGNITION_RUNNING_ASK_FIRST)) {
                    c = 15;
                    break;
                }
                c = 65535;
                break;
            case -1639437282:
                if (config.equals(DeviceSettingsPreferenceConst.PREF_INACTIVITY_END)) {
                    c = 29;
                    break;
                }
                c = 65535;
                break;
            case -1623839701:
                if (config.equals(DeviceSettingsPreferenceConst.PREF_HYBRID_HR_FORCE_WHITE_COLOR)) {
                    c = '\n';
                    break;
                }
                c = 65535;
                break;
            case -1580647360:
                if (config.equals(DeviceSettingsPreferenceConst.PREF_HYBRID_HR_SAVE_RAW_ACTIVITY_FILES)) {
                    c = '\f';
                    break;
                }
                c = 65535;
                break;
            case -1560501792:
                if (config.equals(DeviceSettingsPreferenceConst.PREF_HYBRID_HR_ACTIVITY_RECOGNITION_RUNNING_ENABLED)) {
                    c = 14;
                    break;
                }
                c = 65535;
                break;
            case -1470260162:
                if (config.equals(DeviceSettingsPreferenceConst.PREF_BUTTON_2_FUNCTION_DOUBLE)) {
                    c = 7;
                    break;
                }
                c = 65535;
                break;
            case -1025988353:
                if (config.equals(DeviceSettingsPreferenceConst.PREF_HYBRID_HR_ACTIVITY_RECOGNITION_BIKING_MINUTES)) {
                    c = 19;
                    break;
                }
                c = 65535;
                break;
            case -974637686:
                if (config.equals(DeviceSettingsPreferenceConst.PREF_HYBRID_HR_ACTIVITY_RECOGNITION_BIKING_ASK_FIRST)) {
                    c = 18;
                    break;
                }
                c = 65535;
                break;
            case -891881574:
                if (config.equals(DeviceSettingsPreferenceConst.PREF_HYBRID_HR_ACTIVITY_RECOGNITION_WALKING_ENABLED)) {
                    c = 20;
                    break;
                }
                c = 65535;
                break;
            case -820369390:
                if (config.equals(SettingsActivity.PREF_MEASUREMENT_SYSTEM)) {
                    c = CharUtils.f879CR;
                    break;
                }
                c = 65535;
                break;
            case -736417175:
                if (config.equals(DeviceSettingsPreferenceConst.PREF_HYBRID_HR_ACTIVITY_RECOGNITION_ROWING_MINUTES)) {
                    c = 25;
                    break;
                }
                c = 65535;
                break;
            case -711044274:
                if (config.equals(DeviceSettingsPreferenceConst.PREF_VIBRATION_STRENGH_PERCENTAGE)) {
                    c = '\t';
                    break;
                }
                c = 65535;
                break;
            case -644866519:
                if (config.equals(DeviceSettingsPreferenceConst.PREF_BUTTON_2_FUNCTION_LONG)) {
                    c = 4;
                    break;
                }
                c = 65535;
                break;
            case -116950465:
                if (config.equals(DeviceSettingsPreferenceConst.PREF_BUTTON_3_FUNCTION_DOUBLE)) {
                    c = '\b';
                    break;
                }
                c = 65535;
                break;
            case 594483041:
                if (config.equals(DeviceSettingsPreferenceConst.PREF_HYBRID_HR_ACTIVITY_RECOGNITION_BIKING_ENABLED)) {
                    c = 17;
                    break;
                }
                c = 65535;
                break;
            case 766878437:
                if (config.equals(DeviceSettingsPreferenceConst.PREF_INACTIVITY_START)) {
                    c = 28;
                    break;
                }
                c = 65535;
                break;
            case 853076867:
                if (config.equals(DeviceSettingsPreferenceConst.PREF_HYBRID_HR_ACTIVITY_RECOGNITION_WALKING_ASK_FIRST)) {
                    c = 21;
                    break;
                }
                c = 65535;
                break;
            case 862685290:
                if (config.equals(DeviceSettingsPreferenceConst.PREF_BUTTON_3_FUNCTION_LONG)) {
                    c = 5;
                    break;
                }
                c = 65535;
                break;
            case 884054219:
                if (config.equals(DeviceSettingsPreferenceConst.PREF_HYBRID_HR_ACTIVITY_RECOGNITION_ROWING_ENABLED)) {
                    c = 23;
                    break;
                }
                c = 65535;
                break;
            case 979697742:
                if (config.equals(DeviceSettingsPreferenceConst.PREF_BUTTON_3_FUNCTION_SHORT)) {
                    c = 2;
                    break;
                }
                c = 65535;
                break;
            case 1113994110:
                if (config.equals(DeviceSettingsPreferenceConst.PREF_HYBRID_HR_ACTIVITY_RECOGNITION_RUNNING_MINUTES)) {
                    c = 16;
                    break;
                }
                c = 65535;
                break;
            case 1390283715:
                if (config.equals(DeviceSettingsPreferenceConst.PREF_HYBRID_HR_DRAW_WIDGET_CIRCLES)) {
                    c = 11;
                    break;
                }
                c = 65535;
                break;
            case 1471397437:
                if (config.equals(DeviceSettingsPreferenceConst.PREF_BUTTON_1_FUNCTION_DOUBLE)) {
                    c = 6;
                    break;
                }
                c = 65535;
                break;
            case 1490231919:
                if (config.equals(DeviceSettingsPreferenceConst.PREF_BUTTON_2_FUNCTION_SHORT)) {
                    c = 1;
                    break;
                }
                c = 65535;
                break;
            case 1705232750:
                if (config.equals(DeviceSettingsPreferenceConst.PREF_INACTIVITY_THRESHOLD)) {
                    c = 27;
                    break;
                }
                c = 65535;
                break;
            case 1782614328:
                if (config.equals(DeviceSettingsPreferenceConst.PREF_HYBRID_HR_ACTIVITY_RECOGNITION_WALKING_MINUTES)) {
                    c = 22;
                    break;
                }
                c = 65535;
                break;
            case 1892030304:
                if (config.equals(DeviceSettingsPreferenceConst.PREF_INACTIVITY_ENABLE)) {
                    c = 26;
                    break;
                }
                c = 65535;
                break;
            case 2000766096:
                if (config.equals(DeviceSettingsPreferenceConst.PREF_BUTTON_1_FUNCTION_SHORT)) {
                    c = 0;
                    break;
                }
                c = 65535;
                break;
            case 2142548968:
                if (config.equals(DeviceSettingsPreferenceConst.PREF_BUTTON_1_FUNCTION_LONG)) {
                    c = 3;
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
            case 5:
            case 6:
            case 7:
            case '\b':
                overwriteButtons(null);
                return;
            case '\t':
                setVibrationStrengthFromConfig();
                return;
            case '\n':
                loadBackground();
                break;
            case 11:
                break;
            case '\f':
                this.saveRawActivityFiles = getDeviceSpecificPreferences().getBoolean(DeviceSettingsPreferenceConst.PREF_HYBRID_HR_SAVE_RAW_ACTIVITY_FILES, false);
                return;
            case '\r':
                setUnitsConfig();
                return;
            case 14:
            case 15:
            case 16:
            case 17:
            case 18:
            case 19:
            case 20:
            case 21:
            case 22:
            case 23:
            case 24:
            case 25:
                setActivityRecognition();
                return;
            case 26:
            case 27:
            case 28:
            case 29:
                setInactivityWarning();
                return;
            default:
                return;
        }
        renderWidgets();
    }

    @Override // id.icapps.savera.service.devices.qhybrid.adapter.fossil.FossilWatchAdapter
    public void handleHeartRateCharacteristic(BluetoothGattCharacteristic characteristic) {
        super.handleHeartRateCharacteristic(characteristic);
        byte[] value = characteristic.getValue();
        int heartRate = value[1];
        this.LOG.debug("heart rate: " + heartRate);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.service.devices.qhybrid.adapter.fossil.FossilWatchAdapter
    public void handleBackgroundCharacteristic(BluetoothGattCharacteristic characteristic) {
        super.handleBackgroundCharacteristic(characteristic);
        byte[] value = characteristic.getValue();
        byte requestType = value[1];
        if (requestType == 4) {
            if (value[7] == 0 || value[7] == 1) {
                handleCallRequest(value);
                return;
            } else if (value[7] == 2) {
                handleDeleteNotification(value);
                return;
            } else {
                if (value[7] == 3) {
                    handleQuickReplyRequest(value);
                    return;
                }
                return;
            }
        }
        if (requestType == 5) {
            handleMusicRequest(value);
            return;
        }
        if (requestType == 1) {
            int eventId = value[2];
            this.LOG.info("got event id " + eventId);
            try {
                String jsonString = new String(value, 3, value.length - 3);
                JSONObject requestJson = new JSONObject(jsonString);
                JSONObject request = requestJson.getJSONObject("req");
                int requestId = request.getInt(PackageConfigHelper.DB_ID);
                try {
                    if (request.has("ringMyPhone")) {
                        try {
                            String action = request.getJSONObject("ringMyPhone").getString(BackupRestoreProgressActivity.EXTRA_ACTION);
                            this.LOG.info("got ringMyPhone request; " + action);
                            GBDeviceEventFindPhone findPhoneEvent = new GBDeviceEventFindPhone();
                            JSONObject responseObject = new JSONObject().put("res", new JSONObject().put(PackageConfigHelper.DB_ID, requestId).put("set", new JSONObject().put("ringMyPhone", new JSONObject())));
                            if ("on".equals(action)) {
                                findPhoneEvent.event = GBDeviceEventFindPhone.Event.START;
                                getDeviceSupport().evaluateGBDeviceEvent(findPhoneEvent);
                                responseObject.getJSONObject("res").getJSONObject("set").getJSONObject("ringMyPhone").put("result", "on");
                                queueWrite(new JsonPutRequest(responseObject, this));
                            } else if ("off".equals(action)) {
                                findPhoneEvent.event = GBDeviceEventFindPhone.Event.STOP;
                                getDeviceSupport().evaluateGBDeviceEvent(findPhoneEvent);
                                responseObject.getJSONObject("res").getJSONObject("set").getJSONObject("ringMyPhone").put("result", "off");
                                queueWrite(new JsonPutRequest(responseObject, this));
                            }
                            return;
                        } catch (JSONException e) {
                            e = e;
                            this.LOG.error("Error while handling received characteristic", (Throwable) e);
                            return;
                        }
                    }
                    if (!request.has("weatherInfo") && !request.has("weatherApp._.config.locations")) {
                        if (request.has("widgetChanceOfRain._.config.info")) {
                            this.LOG.info("Got widgetChanceOfRain request");
                            WeatherSpec weatherSpec = Weather.getInstance().getWeatherSpec();
                            if (weatherSpec != null) {
                                onSendChanceOfRain(weatherSpec);
                            } else {
                                this.LOG.info("no weather data available  - ignoring request");
                            }
                            return;
                        }
                        if (request.has("widgetUV._.config.info")) {
                            this.LOG.info("Got widgetUV request");
                            WeatherSpec weatherSpec2 = Weather.getInstance().getWeatherSpec();
                            if (weatherSpec2 != null) {
                                onSendUVIndex(weatherSpec2);
                            } else {
                                this.LOG.info("no weather data available  - ignoring request");
                            }
                            return;
                        }
                        if (request.has("commuteApp._.config.commute_info")) {
                            String action2 = request.getJSONObject("commuteApp._.config.commute_info").getString("dest");
                            String startStop = request.getJSONObject("commuteApp._.config.commute_info").getString(BackupRestoreProgressActivity.EXTRA_ACTION);
                            if (startStop.equals("stop")) {
                                return;
                            }
                            Intent menuIntent = new Intent(QHybridSupport.QHYBRID_EVENT_COMMUTE_MENU);
                            menuIntent.putExtra("EXTRA_ACTION", action2);
                            getContext().sendBroadcast(menuIntent);
                            return;
                        }
                        if (request.has("master._.config.app_status")) {
                            queueWrite(new ConfirmAppStatusRequest(requestId, this));
                            return;
                        }
                        if (request.has("workoutApp")) {
                            JSONObject workoutRequest = request.getJSONObject("workoutApp");
                            String workoutState = workoutRequest.optString("state");
                            String workoutType = workoutRequest.optString("type");
                            this.LOG.info("Got workoutApp request, state=" + workoutState + ", type=" + workoutType);
                            JSONObject workoutResponse = WorkoutRequestHandler.handleRequest(getContext(), requestId, workoutRequest);
                            if (workoutResponse.length() > 0) {
                                queueWrite(new JsonPutRequest(new JSONObject().put("res", new JSONObject().put(PackageConfigHelper.DB_ID, requestId).put("set", workoutResponse)), this));
                            }
                            return;
                        }
                        if (request.optString("custom_menu").equals("request_config")) {
                            PackageManager manager = getContext().getPackageManager();
                            try {
                                manager.getApplicationInfo("d.d.hrmenucompanion", 0);
                                C2505GB.toast(getContext().getString(C1661R.string.info_fossil_rebuild_watchface_custom_menu), 0, 1);
                                return;
                            } catch (PackageManager.NameNotFoundException e2) {
                                return;
                            }
                        }
                        this.LOG.warn("Unhandled request from watch: " + requestJson.toString());
                        return;
                    }
                    this.LOG.info("Got weatherInfo request");
                    WeatherSpec weatherSpec3 = Weather.getInstance().getWeatherSpec();
                    if (weatherSpec3 != null) {
                        onSendWeather(weatherSpec3);
                    } else {
                        this.LOG.info("no weather data available  - ignoring request");
                    }
                } catch (JSONException e3) {
                    e = e3;
                }
            } catch (JSONException e4) {
                e = e4;
            }
        }
    }

    @Override // id.icapps.savera.service.devices.qhybrid.adapter.fossil.FossilWatchAdapter, id.icapps.savera.service.devices.qhybrid.adapter.WatchAdapter
    public void onFindDevice(boolean start) {
        super.onFindDevice(start);
        boolean versionSupportsConfirmation = getCleanFWVersion().greaterOrEqualThan(new Version("2.22"));
        if (!versionSupportsConfirmation) {
            C2505GB.toast("not supported in this version", 0, 3);
        } else if (start) {
            queueWrite(new ConfirmOnDeviceRequest());
        }
    }

    private void handleDeleteNotification(byte[] value) {
        ByteBuffer buffer = ByteBuffer.wrap(value);
        buffer.order(ByteOrder.LITTLE_ENDIAN);
        int notifId = buffer.getInt(3);
        Intent deleteIntent = new Intent(NotificationListener.ACTION_DISMISS);
        deleteIntent.putExtra("handle", notifId);
        LocalBroadcastManager.getInstance(getContext()).sendBroadcast(deleteIntent);
    }

    private void handleCallRequest(byte[] value) {
        SharedPreferences prefs = getDeviceSpecificPreferences();
        String rejectMethodPref = prefs.getString(DeviceSettingsPreferenceConst.PREF_CALL_REJECT_METHOD, "reject");
        GBDeviceEventCallControl.Event rejectMethod = GBDeviceEventCallControl.Event.REJECT;
        if (rejectMethodPref.equals("ignore")) {
            rejectMethod = GBDeviceEventCallControl.Event.IGNORE;
        }
        boolean acceptCall = value[7] == 0;
        queueWrite(new PlayCallNotificationRequest("", false, false, 0, this));
        GBDeviceEventCallControl callControlEvent = new GBDeviceEventCallControl();
        callControlEvent.event = acceptCall ? GBDeviceEventCallControl.Event.START : rejectMethod;
        getDeviceSupport().evaluateGBDeviceEvent(callControlEvent);
    }

    private void handleQuickReplyRequest(byte[] value) {
        if (this.currentCallSpec == null) {
            return;
        }
        String[] quickReplies = getQuickReplies();
        byte callId = value[3];
        byte replyChoice = value[8];
        if (replyChoice >= quickReplies.length) {
            return;
        }
        GBDeviceEventNotificationControl devEvtNotificationControl = new GBDeviceEventNotificationControl();
        devEvtNotificationControl.handle = callId;
        devEvtNotificationControl.phoneNumber = this.currentCallSpec.number;
        devEvtNotificationControl.reply = quickReplies[replyChoice];
        devEvtNotificationControl.event = GBDeviceEventNotificationControl.Event.REPLY;
        getDeviceSupport().evaluateGBDeviceEvent(devEvtNotificationControl);
        queueWrite(new QuickReplyConfirmationPutRequest(callId));
    }

    private void handleMusicRequest(byte[] value) {
        byte command = value[3];
        this.LOG.info("got music command: " + ((int) command));
        MusicControlRequest.MUSIC_WATCH_REQUEST request = MusicControlRequest.MUSIC_WATCH_REQUEST.fromCommandByte(command);
        GBDeviceEventMusicControl deviceEventMusicControl = new GBDeviceEventMusicControl();
        deviceEventMusicControl.event = GBDeviceEventMusicControl.Event.PLAY;
        switch (request) {
            case MUSIC_REQUEST_PLAY_PAUSE:
                queueWrite(new MusicControlRequest(MusicControlRequest.MUSIC_PHONE_REQUEST.MUSIC_REQUEST_PLAY_PAUSE));
                deviceEventMusicControl.event = GBDeviceEventMusicControl.Event.PLAYPAUSE;
                break;
            case MUSIC_REQUEST_NEXT:
                queueWrite(new MusicControlRequest(MusicControlRequest.MUSIC_PHONE_REQUEST.MUSIC_REQUEST_NEXT));
                deviceEventMusicControl.event = GBDeviceEventMusicControl.Event.NEXT;
                break;
            case MUSIC_REQUEST_PREVIOUS:
                queueWrite(new MusicControlRequest(MusicControlRequest.MUSIC_PHONE_REQUEST.MUSIC_REQUEST_PREVIOUS));
                deviceEventMusicControl.event = GBDeviceEventMusicControl.Event.PREVIOUS;
                break;
            case MUSIC_REQUEST_LOUDER:
                queueWrite(new MusicControlRequest(MusicControlRequest.MUSIC_PHONE_REQUEST.MUSIC_REQUEST_LOUDER));
                deviceEventMusicControl.event = GBDeviceEventMusicControl.Event.VOLUMEUP;
                break;
            case MUSIC_REQUEST_QUITER:
                queueWrite(new MusicControlRequest(MusicControlRequest.MUSIC_PHONE_REQUEST.MUSIC_REQUEST_QUITER));
                deviceEventMusicControl.event = GBDeviceEventMusicControl.Event.VOLUMEDOWN;
                break;
        }
        getDeviceSupport().evaluateGBDeviceEvent(deviceEventMusicControl);
    }

    @Override // id.icapps.savera.service.devices.qhybrid.adapter.WatchAdapter
    public void setCommuteMenuMessage(String message, boolean finished) {
        queueWrite(new SetCommuteMenuMessage(message, finished, this));
    }

    public byte getJsonIndex() {
        byte b = this.jsonIndex;
        this.jsonIndex = (byte) (b + 1);
        return b;
    }

    private Version getCleanFWVersion() {
        return new Version(getDeviceSupport().getDevice().getFirmwareVersion2());
    }

    public String getInstalledAppNameFromUUID(UUID uuid) {
        for (ApplicationInformation appInfo : this.installedApplications) {
            if (UUID.nameUUIDFromBytes(appInfo.getAppName().getBytes(StandardCharsets.UTF_8)).equals(uuid)) {
                return appInfo.getAppName();
            }
        }
        if (uuid.equals(UUID.nameUUIDFromBytes("workoutApp".getBytes(StandardCharsets.UTF_8)))) {
            return "workoutApp";
        }
        return null;
    }

    public void onSetNavigationInfo(NavigationInfoSpec navigationInfoSpec) {
        SharedPreferences prefs = getDeviceSpecificPreferences();
        String installedAppsJson = getDeviceSupport().getDevice().getDeviceInfo("INSTALLED_APPS").getDetails();
        if (installedAppsJson == null || !installedAppsJson.contains("navigationApp")) {
            if (!this.notifiedAboutMissingNavigationApp) {
                this.notifiedAboutMissingNavigationApp = true;
                NotificationCompat.Builder ncomp = new NotificationCompat.Builder(getContext(), C2505GB.NOTIFICATION_CHANNEL_ID).setContentTitle(getContext().getString(C1661R.string.fossil_hr_nav_app_not_installed_notify_title)).setContentText(getContext().getString(C1661R.string.fossil_hr_nav_app_not_installed_notify_text)).setTicker(getContext().getString(C1661R.string.fossil_hr_nav_app_not_installed_notify_text)).setSmallIcon(C1661R.drawable.savera_img).setAutoCancel(true);
                C2505GB.notify((int) System.currentTimeMillis(), ncomp.build(), getContext());
                C2505GB.toast(getContext().getString(C1661R.string.fossil_hr_nav_app_not_installed_notify_text), 1, 2);
                return;
            }
            return;
        }
        try {
            JSONObject navJson = new JSONObject().put("push", new JSONObject().put("set", new JSONObject().put("navigationApp._.config.info", new JSONObject().put(MiBandConst.PREF_MI2_DISPLAY_ITEM_DISTANCE, navigationInfoSpec.distanceToTurn).put("eta", navigationInfoSpec.ETA).put("instruction", navigationInfoSpec.instruction).put("nextAction", navigationInfoSpec.nextAction).put("autoFg", prefs.getBoolean("fossil_hr_nav_auto_foreground", true)).put("vibrate", prefs.getBoolean("fossil_hr_nav_vibrate", true)))));
            queueWrite(new JsonPutRequest(navJson, this));
        } catch (JSONException e) {
            this.LOG.error("JSON exception: ", (Throwable) e);
        }
    }

    private void updateBuiltinAppsInCache() {
        try {
            FossilFileReader fileReader = new FossilFileReader(FileUtils.getUriForAsset("fossil_hr/navigationApp.wapp", getContext()), getContext());
            if (FossilHRInstallHandler.saveAppInCache(fileReader, fileReader.getBackground(), fileReader.getPreview(), getDeviceSupport().getDevice().getDeviceCoordinator(), getContext())) {
                this.LOG.info("Successfully copied navigationApp for Fossil Hybrids to cache");
            }
        } catch (IOException e) {
            this.LOG.warn("Could not copy navigationApp to cache", (Throwable) e);
        }
    }
}
