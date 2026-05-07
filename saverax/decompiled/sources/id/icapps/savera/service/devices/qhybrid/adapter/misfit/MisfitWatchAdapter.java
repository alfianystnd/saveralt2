package id.icapps.savera.service.devices.qhybrid.adapter.misfit;

import android.bluetooth.BluetoothGatt;
import android.bluetooth.BluetoothGattCharacteristic;
import android.content.Intent;
import android.net.Uri;
import android.util.SparseArray;
import androidx.core.view.accessibility.AccessibilityEventCompat;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import id.icapps.savera.BuildConfig;
import id.icapps.savera.deviceevents.GBDeviceEventBatteryInfo;
import id.icapps.savera.devices.DeviceManager;
import id.icapps.savera.devices.hplus.HPlusConstants;
import id.icapps.savera.devices.makibeshr3.MakibesHR3Constants;
import id.icapps.savera.devices.qhybrid.NotificationConfiguration;
import id.icapps.savera.devices.zetime.ZeTimeConstants;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.Alarm;
import id.icapps.savera.model.BatteryState;
import id.icapps.savera.model.GenericItem;
import id.icapps.savera.service.btle.TransactionBuilder;
import id.icapps.savera.service.devices.qhybrid.QHybridSupport;
import id.icapps.savera.service.devices.qhybrid.adapter.WatchAdapter;
import id.icapps.savera.service.devices.qhybrid.requests.Request;
import id.icapps.savera.service.devices.qhybrid.requests.misfit.ActivityPointGetRequest;
import id.icapps.savera.service.devices.qhybrid.requests.misfit.AnimationRequest;
import id.icapps.savera.service.devices.qhybrid.requests.misfit.BatteryLevelRequest;
import id.icapps.savera.service.devices.qhybrid.requests.misfit.DownloadFileRequest;
import id.icapps.savera.service.devices.qhybrid.requests.misfit.EraseFileRequest;
import id.icapps.savera.service.devices.qhybrid.requests.misfit.FileRequest;
import id.icapps.savera.service.devices.qhybrid.requests.misfit.GetCountdownSettingsRequest;
import id.icapps.savera.service.devices.qhybrid.requests.misfit.GetCurrentStepCountRequest;
import id.icapps.savera.service.devices.qhybrid.requests.misfit.GetStepGoalRequest;
import id.icapps.savera.service.devices.qhybrid.requests.misfit.GetVibrationStrengthRequest;
import id.icapps.savera.service.devices.qhybrid.requests.misfit.GoalTrackingGetRequest;
import id.icapps.savera.service.devices.qhybrid.requests.misfit.ListFilesRequest;
import id.icapps.savera.service.devices.qhybrid.requests.misfit.MoveHandsRequest;
import id.icapps.savera.service.devices.qhybrid.requests.misfit.OTAEnterRequest;
import id.icapps.savera.service.devices.qhybrid.requests.misfit.OTAEraseRequest;
import id.icapps.savera.service.devices.qhybrid.requests.misfit.PlayNotificationRequest;
import id.icapps.savera.service.devices.qhybrid.requests.misfit.ReleaseHandsControlRequest;
import id.icapps.savera.service.devices.qhybrid.requests.misfit.RequestHandControlRequest;
import id.icapps.savera.service.devices.qhybrid.requests.misfit.SaveCalibrationRequest;
import id.icapps.savera.service.devices.qhybrid.requests.misfit.SetCurrentStepCountRequest;
import id.icapps.savera.service.devices.qhybrid.requests.misfit.SetStepGoalRequest;
import id.icapps.savera.service.devices.qhybrid.requests.misfit.SetTimeRequest;
import id.icapps.savera.service.devices.qhybrid.requests.misfit.SetVibrationStrengthRequest;
import id.icapps.savera.service.devices.qhybrid.requests.misfit.UploadFileRequest;
import id.icapps.savera.service.devices.qhybrid.requests.misfit.VibrateRequest;
import id.icapps.savera.service.devices.sony.wena3.protocol.logic.parsers.OneBytePerSamplePacketParser;
import id.icapps.savera.util.C2505GB;
import id.icapps.savera.util.FileUtils;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.Queue;
import java.util.TimeZone;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes6.dex */
public class MisfitWatchAdapter extends WatchAdapter {
    private Request fileRequest;
    private int lastButtonIndex;
    private Logger logger;
    private Queue<Request> requestQueue;
    private final SparseArray<Request> responseFilters;
    private UploadFileRequest uploadFileRequest;

    public MisfitWatchAdapter(QHybridSupport deviceSupport) {
        super(deviceSupport);
        this.lastButtonIndex = -1;
        this.responseFilters = new SparseArray<>();
        this.fileRequest = null;
        this.requestQueue = new ArrayDeque();
        this.logger = LoggerFactory.getLogger(getClass());
        fillResponseList();
    }

    @Override // id.icapps.savera.service.devices.qhybrid.adapter.WatchAdapter
    public void initialize() {
        this.requestQueue.add(new GetStepGoalRequest());
        this.requestQueue.add(new GetVibrationStrengthRequest());
        this.requestQueue.add(new ActivityPointGetRequest());
        this.requestQueue.add(prepareSetTimeRequest());
        this.requestQueue.add(new AnimationRequest());
        this.requestQueue.add(new SetCurrentStepCountRequest((int) (getDeviceSupport().calculateNotificationProgress() * 999999.0d)));
        queueWrite(new GetCurrentStepCountRequest());
        getDeviceSupport().getDevice().setState(GBDevice.State.INITIALIZED);
        getDeviceSupport().getDevice().sendDeviceUpdateIntent(getContext());
    }

    private SetTimeRequest prepareSetTimeRequest() {
        long millis = System.currentTimeMillis();
        TimeZone zone = new GregorianCalendar().getTimeZone();
        return new SetTimeRequest((int) ((millis / 1000) + (getDeviceSupport().getTimeOffset() * 60)), (short) (millis % 1000), (short) ((zone.getRawOffset() + zone.getDSTSavings()) / OneBytePerSamplePacketParser.ONE_MINUTE_IN_MS));
    }

    @Override // id.icapps.savera.service.devices.qhybrid.adapter.WatchAdapter
    public void playPairingAnimation() {
        queueWrite(new AnimationRequest());
    }

    @Override // id.icapps.savera.service.devices.qhybrid.adapter.WatchAdapter
    public void playNotification(NotificationConfiguration config) {
        queueWrite(new PlayNotificationRequest(config.getVibration(), config.getHour(), config.getMin(), config.getSubEye()));
    }

    @Override // id.icapps.savera.service.devices.qhybrid.adapter.WatchAdapter
    public void setTime() {
        queueWrite(prepareSetTimeRequest());
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    @Override // id.icapps.savera.service.devices.qhybrid.adapter.WatchAdapter
    public boolean onCharacteristicChanged(BluetoothGatt gatt, BluetoothGattCharacteristic characteristic) {
        char c;
        GBDevice gbDevice = getDeviceSupport().getDevice();
        String uuid = characteristic.getUuid().toString();
        switch (uuid.hashCode()) {
            case -1648524010:
                if (uuid.equals("3dda0002-957f-7d4a-34a6-74696673696d")) {
                    c = 3;
                    break;
                }
                c = 65535;
                break;
            case -955422313:
                if (uuid.equals("3dda0003-957f-7d4a-34a6-74696673696d")) {
                    c = 1;
                    break;
                }
                c = 65535;
                break;
            case -892660755:
                if (uuid.equals("00002a19-0000-1000-8000-00805f9b34fb")) {
                    c = 5;
                    break;
                }
                c = 65535;
                break;
            case -262320616:
                if (uuid.equals("3dda0004-957f-7d4a-34a6-74696673696d")) {
                    c = 0;
                    break;
                }
                c = 65535;
                break;
            case 1123882778:
                if (uuid.equals("3dda0006-957f-7d4a-34a6-74696673696d")) {
                    c = 4;
                    break;
                }
                c = 65535;
                break;
            case 1816984475:
                if (uuid.equals("3dda0007-957f-7d4a-34a6-74696673696d")) {
                    c = 2;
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
                return handleFileDownloadCharacteristic(characteristic);
            case 2:
                return handleFileUploadCharacteristic(characteristic);
            case 3:
                return handleBasicCharacteristic(characteristic);
            case 4:
                return handleButtonCharacteristic(characteristic);
            case 5:
                short level = characteristic.getValue()[0];
                gbDevice.setBatteryLevel(level);
                GBDeviceEventBatteryInfo batteryInfo = new GBDeviceEventBatteryInfo();
                batteryInfo.level = gbDevice.getBatteryLevel();
                batteryInfo.state = BatteryState.BATTERY_NORMAL;
                getDeviceSupport().handleGBDeviceEvent(batteryInfo);
                break;
            default:
                log("unknown shit on " + characteristic.getUuid().toString() + ":  " + arrayToString(characteristic.getValue()));
                try {
                    File charLog = FileUtils.getExternalFile("qFiles/charLog.txt");
                    FileOutputStream fos = new FileOutputStream(charLog, true);
                    try {
                        fos.write((new Date().toString() + ": " + characteristic.getUuid().toString() + ": " + arrayToString(characteristic.getValue())).getBytes());
                        fos.close();
                        break;
                    } finally {
                    }
                } catch (IOException e) {
                    C2505GB.log("error", 3, e);
                    break;
                }
        }
        return getDeviceSupport().onCharacteristicChanged(gatt, characteristic);
    }

    private void fillResponseList() {
        Class<? extends Request>[] classes = {BatteryLevelRequest.class, GetStepGoalRequest.class, GetVibrationStrengthRequest.class, GetCurrentStepCountRequest.class, OTAEnterRequest.class, GoalTrackingGetRequest.class, ActivityPointGetRequest.class, GetCountdownSettingsRequest.class};
        for (Class<? extends Request> c : classes) {
            try {
                c.getSuperclass().getDeclaredMethod("handleResponse", BluetoothGattCharacteristic.class);
                Request object = (Request) c.newInstance();
                byte[] sequence = object.getStartSequence();
                if (sequence.length > 1) {
                    this.responseFilters.put(object.getStartSequence()[1], object);
                    log("response filter " + ((int) object.getStartSequence()[1]) + ": " + c.getSimpleName());
                }
            } catch (IllegalAccessException | InstantiationException | NoSuchMethodException e) {
                log("skipping class " + c.getName());
            }
        }
    }

    private boolean handleBasicCharacteristic(BluetoothGattCharacteristic characteristic) {
        byte[] values = characteristic.getValue();
        Request request = resolveAnswer(characteristic);
        GBDevice gbDevice = getDeviceSupport().getDevice();
        if (request == null) {
            StringBuilder valueString = new StringBuilder(String.valueOf((int) values[0]));
            for (int i = 1; i < characteristic.getValue().length; i++) {
                valueString.append(", ").append((int) values[i]);
            }
            log("unable to resolve " + characteristic.getUuid().toString() + ": " + ((Object) valueString));
            return true;
        }
        log("response: " + request.getClass().getSimpleName());
        request.handleResponse(characteristic);
        if (request instanceof GetStepGoalRequest) {
            gbDevice.addDeviceInfo(new GenericItem(QHybridSupport.ITEM_STEP_GOAL, String.valueOf(((GetStepGoalRequest) request).stepGoal)));
        } else if (request instanceof GetVibrationStrengthRequest) {
            int strength = ((GetVibrationStrengthRequest) request).strength;
            gbDevice.addDeviceInfo(new GenericItem(QHybridSupport.ITEM_VIBRATION_STRENGTH, String.valueOf(strength)));
        } else if (request instanceof GetCurrentStepCountRequest) {
            int steps = ((GetCurrentStepCountRequest) request).steps;
            this.logger.debug("get current steps: " + steps);
            try {
                File file = FileUtils.getExternalFile("qFiles/steps");
                this.logger.debug("Writing file " + file.getPath());
                FileOutputStream fos = new FileOutputStream(file, true);
                try {
                    fos.write((System.currentTimeMillis() + ": " + steps + StringUtils.f882LF).getBytes());
                    fos.close();
                    this.logger.debug("file written.");
                } finally {
                }
            } catch (Exception e) {
                C2505GB.log("error", 3, e);
            }
            gbDevice.addDeviceInfo(new GenericItem(QHybridSupport.ITEM_STEP_COUNT, String.valueOf(((GetCurrentStepCountRequest) request).steps)));
        } else if (request instanceof OTAEnterRequest) {
            if (((OTAEnterRequest) request).success) {
                this.fileRequest = new OTAEraseRequest(AccessibilityEventCompat.TYPE_VIEW_TARGETED_BY_SCROLL);
                queueWrite(this.fileRequest);
            }
        } else if (request instanceof ActivityPointGetRequest) {
            gbDevice.addDeviceInfo(new GenericItem(QHybridSupport.ITEM_ACTIVITY_POINT, String.valueOf(((ActivityPointGetRequest) request).activityPoint)));
        }
        try {
            queueWrite(this.requestQueue.remove());
        } catch (NoSuchElementException e2) {
        }
        LocalBroadcastManager.getInstance(getContext()).sendBroadcast(new Intent(DeviceManager.ACTION_DEVICES_CHANGED));
        return true;
    }

    private Request resolveAnswer(BluetoothGattCharacteristic characteristic) {
        byte[] values = characteristic.getValue();
        if (values[0] != 3) {
            return null;
        }
        return this.responseFilters.get(values[1]);
    }

    private boolean handleFileDownloadCharacteristic(BluetoothGattCharacteristic characteristic) {
        Request request = this.fileRequest;
        request.handleResponse(characteristic);
        if (request instanceof ListFilesRequest) {
            if (((ListFilesRequest) request).completed) {
                this.logger.debug("File count: " + ((ListFilesRequest) request).fileCount + "  size: " + ((ListFilesRequest) request).size);
                int i = ((ListFilesRequest) request).fileCount;
                return true;
            }
        } else if (request instanceof DownloadFileRequest) {
            if (((FileRequest) request).completed) {
                this.logger.debug("file " + ((DownloadFileRequest) request).fileHandle + " completed: " + ((DownloadFileRequest) request).size);
            }
        } else if ((request instanceof EraseFileRequest) && ((EraseFileRequest) request).fileHandle > 257) {
            queueWrite(new DownloadFileRequest((short) (((EraseFileRequest) request).fileHandle - 1)));
        }
        return true;
    }

    private boolean handleFileUploadCharacteristic(BluetoothGattCharacteristic characteristic) {
        if (this.uploadFileRequest == null) {
            this.logger.debug("no uploadFileRequest to handle response");
            return true;
        }
        this.uploadFileRequest.handleResponse(characteristic);
        switch (this.uploadFileRequest.state) {
            case ERROR:
                Intent fileIntent = new Intent(QHybridSupport.QHYBRID_EVENT_FILE_UPLOADED);
                fileIntent.putExtra("EXTRA_ERROR", true);
                LocalBroadcastManager.getInstance(getContext()).sendBroadcast(fileIntent);
                this.uploadFileRequest = null;
                break;
            case UPLOAD:
                Iterator<byte[]> it = this.uploadFileRequest.packets.iterator();
                while (it.hasNext()) {
                    byte[] packet = it.next();
                    new TransactionBuilder("File upload").write(characteristic, packet).queue(getDeviceSupport().getQueue());
                }
                break;
            case UPLOADED:
                LocalBroadcastManager.getInstance(getContext()).sendBroadcast(new Intent(QHybridSupport.QHYBRID_EVENT_FILE_UPLOADED));
                this.uploadFileRequest = null;
                break;
        }
        return true;
    }

    private boolean handleButtonCharacteristic(BluetoothGattCharacteristic characteristic) {
        byte[] value = characteristic.getValue();
        if (value.length != 11) {
            this.logger.debug("wrong button message");
            return true;
        }
        int index = value[6] & 255;
        int button = (value[8] >> 4) & 255;
        if (index != this.lastButtonIndex) {
            this.lastButtonIndex = index;
            this.logger.debug("Button press on button " + button);
            Intent i = new Intent(QHybridSupport.QHYBRID_EVENT_BUTTON_PRESS);
            i.setPackage(BuildConfig.APPLICATION_ID);
            i.putExtra("BUTTON", button);
            getContext().sendBroadcast(i);
        }
        return true;
    }

    private void log(String message) {
        this.logger.debug(message);
    }

    @Override // id.icapps.savera.service.devices.qhybrid.adapter.WatchAdapter
    public void setActivityHand(double progress) {
        queueWrite(new SetCurrentStepCountRequest(Math.min((int) (1000000.0d * progress), 999999)));
    }

    @Override // id.icapps.savera.service.devices.qhybrid.adapter.WatchAdapter
    public void vibrate(PlayNotificationRequest.VibrationType vibration) {
        queueWrite(new PlayNotificationRequest(vibration, -1, -1));
    }

    @Override // id.icapps.savera.service.devices.qhybrid.adapter.WatchAdapter
    public void vibrateFindMyDevicePattern() {
        queueWrite(new VibrateRequest(false, (short) 4, (short) 1));
    }

    @Override // id.icapps.savera.service.devices.qhybrid.adapter.WatchAdapter
    public void requestHandsControl() {
        queueWrite(new RequestHandControlRequest());
    }

    @Override // id.icapps.savera.service.devices.qhybrid.adapter.WatchAdapter
    public void releaseHandsControl() {
        queueWrite(new ReleaseHandsControlRequest());
    }

    @Override // id.icapps.savera.service.devices.qhybrid.adapter.WatchAdapter
    public void setHands(MoveHandsRequest.MovementConfiguration movement) {
        queueWrite(new MoveHandsRequest(movement));
    }

    @Override // id.icapps.savera.service.devices.qhybrid.adapter.WatchAdapter
    public void saveCalibration() {
        queueWrite(new SaveCalibrationRequest());
    }

    @Override // id.icapps.savera.service.devices.qhybrid.adapter.WatchAdapter
    public void setStepGoal(int stepGoal) {
        queueWrite(new SetStepGoalRequest(stepGoal));
    }

    @Override // id.icapps.savera.service.devices.qhybrid.adapter.WatchAdapter
    public void setVibrationStrength(short strength) {
        queueWrite(new SetVibrationStrengthRequest(strength));
    }

    @Override // id.icapps.savera.service.devices.qhybrid.adapter.WatchAdapter
    public void syncNotificationSettings() {
    }

    @Override // id.icapps.savera.service.devices.qhybrid.adapter.WatchAdapter
    public void onTestNewFunction() {
    }

    @Override // id.icapps.savera.service.devices.qhybrid.adapter.WatchAdapter
    public void setTimezoneOffsetMinutes(short offset) {
        C2505GB.toast("old firmware does't support timezones", 1, 3);
    }

    @Override // id.icapps.savera.service.devices.qhybrid.adapter.WatchAdapter
    public void onInstallApp(Uri uri) {
    }

    @Override // id.icapps.savera.service.devices.qhybrid.adapter.WatchAdapter
    public boolean supportsFindDevice() {
        return supportsExtendedVibration();
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    @Override // id.icapps.savera.service.devices.qhybrid.adapter.WatchAdapter
    public boolean supportsExtendedVibration() {
        char c;
        String modelNumber = getDeviceSupport().getDevice().getModel();
        switch (modelNumber.hashCode()) {
            case 2020235855:
                if (modelNumber.equals("DN.1.0")) {
                    c = 2;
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
                return false;
            case 2:
                return true;
            default:
                throw new UnsupportedOperationException("Model " + modelNumber + " not supported");
        }
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    @Override // id.icapps.savera.service.devices.qhybrid.adapter.WatchAdapter
    public boolean supportsActivityHand() {
        char c;
        String modelNumber = getDeviceSupport().getDevice().getModel();
        switch (modelNumber.hashCode()) {
            case 2020235855:
                if (modelNumber.equals("DN.1.0")) {
                    c = 2;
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
                return false;
            case 2:
                return false;
            default:
                throw new UnsupportedOperationException("Model " + modelNumber + " not supported");
        }
    }

    @Override // id.icapps.savera.service.devices.qhybrid.adapter.WatchAdapter
    public void onFetchActivityData() {
        this.requestQueue.add(new BatteryLevelRequest());
        this.requestQueue.add(new GetCurrentStepCountRequest());
        queueWrite(new ActivityPointGetRequest());
        getDeviceSupport().getDevice().unsetBusyTask();
        C2505GB.updateTransferNotification(null, "", false, 100, getContext());
        getDeviceSupport().getDevice().sendDeviceUpdateIntent(getContext());
        C2505GB.signalActivityDataFinish(getDeviceSupport().getDevice());
    }

    @Override // id.icapps.savera.service.devices.qhybrid.adapter.WatchAdapter
    public void onSetAlarms(ArrayList<? extends Alarm> alarms) {
        C2505GB.toast("alarms not supported with this firmware", 1, 3);
    }

    @Override // id.icapps.savera.service.devices.qhybrid.adapter.WatchAdapter
    public void onSendConfiguration(String config) {
    }

    @Override // id.icapps.savera.service.devices.qhybrid.adapter.WatchAdapter
    public void overwriteButtons(String jsonConfigString) {
        this.uploadFileRequest = new UploadFileRequest((short) 2048, new byte[]{1, 0, 0, 3, 16, 1, 1, 1, 12, 0, 0, 32, 1, 1, 1, 12, 0, 0, 48, 1, 1, 1, 12, 0, 0, 1, 1, 0, 1, 1, 12, HPlusConstants.DATA_VERSION1, 0, 0, 0, 1, 0, 6, 0, 1, 1, 1, 3, 0, 2, 1, 15, 0, -117, 0, 0, MakibesHR3Constants.CMD_SET_DATE_TIME, 0, 1, 8, 1, 20, 0, 1, 0, -2, 8, 0, MakibesHR3Constants.CMD_SET_DATE_TIME, 0, 2, 1, 0, -65, -43, ZeTimeConstants.CMD_GET_STEP_COUNT, -47, 0});
        queueWrite(this.uploadFileRequest);
    }

    private void queueWrite(Request request) {
        new TransactionBuilder(request.getClass().getSimpleName()).write(getDeviceSupport().getCharacteristic(request.getRequestUUID()), request.getRequestData()).queue(getDeviceSupport().getQueue());
        if (!request.expectsResponse()) {
            try {
                queueWrite(this.requestQueue.remove());
            } catch (NoSuchElementException e) {
            }
        }
    }
}
