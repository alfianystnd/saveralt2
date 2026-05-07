package id.icapps.savera.service.devices.qhybrid.adapter;

import android.bluetooth.BluetoothGatt;
import android.bluetooth.BluetoothGattCharacteristic;
import android.content.Context;
import android.net.Uri;
import id.icapps.savera.devices.qhybrid.NotificationConfiguration;
import id.icapps.savera.model.Alarm;
import id.icapps.savera.model.CallSpec;
import id.icapps.savera.model.MusicSpec;
import id.icapps.savera.model.MusicStateSpec;
import id.icapps.savera.model.WeatherSpec;
import id.icapps.savera.service.devices.qhybrid.QHybridSupport;
import id.icapps.savera.service.devices.qhybrid.file.FileHandle;
import id.icapps.savera.service.devices.qhybrid.requests.misfit.MoveHandsRequest;
import id.icapps.savera.service.devices.qhybrid.requests.misfit.PlayNotificationRequest;
import java.util.ArrayList;
import org.apache.commons.lang3.StringUtils;
import org.json.JSONObject;

/* loaded from: classes8.dex */
public abstract class WatchAdapter {
    private QHybridSupport deviceSupport;

    public abstract void initialize();

    public abstract boolean onCharacteristicChanged(BluetoothGatt bluetoothGatt, BluetoothGattCharacteristic bluetoothGattCharacteristic);

    public abstract void onFetchActivityData();

    public abstract void onInstallApp(Uri uri);

    public abstract void onSendConfiguration(String str);

    public abstract void onSetAlarms(ArrayList<? extends Alarm> arrayList);

    public abstract void onTestNewFunction();

    public abstract void overwriteButtons(String str);

    public abstract void playNotification(NotificationConfiguration notificationConfiguration);

    public abstract void playPairingAnimation();

    public abstract void releaseHandsControl();

    public abstract void requestHandsControl();

    public abstract void saveCalibration();

    public abstract void setActivityHand(double d);

    public abstract void setHands(MoveHandsRequest.MovementConfiguration movementConfiguration);

    public abstract void setStepGoal(int i);

    public abstract void setTime();

    public abstract void setTimezoneOffsetMinutes(short s);

    public abstract void setVibrationStrength(short s);

    public abstract boolean supportsActivityHand();

    public abstract boolean supportsExtendedVibration();

    public abstract boolean supportsFindDevice();

    public abstract void syncNotificationSettings();

    public abstract void vibrate(PlayNotificationRequest.VibrationType vibrationType);

    public abstract void vibrateFindMyDevicePattern();

    public WatchAdapter(QHybridSupport deviceSupport) {
        this.deviceSupport = deviceSupport;
    }

    public QHybridSupport getDeviceSupport() {
        return this.deviceSupport;
    }

    public Context getContext() {
        return getDeviceSupport().getContext();
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    public String getModelName() {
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
                return "Q Commuter";
            case 1:
                return "Q Activist";
            case 2:
                return "Hybrid HR";
            case 3:
                return "Hybrid HR Collider";
            case 4:
            case 5:
                return "Fossil Gen. 6 Hybrid";
            default:
                return "unknown Q";
        }
    }

    public void onMtuChanged(BluetoothGatt gatt, int mtu, int status) {
    }

    public String arrayToString(byte[] bytes) {
        if (bytes.length == 0) {
            return "";
        }
        StringBuilder s = new StringBuilder();
        for (byte b : bytes) {
            s.append("0123456789ABCDEF".charAt((b >> 4) & 15)).append("0123456789ABCDEF".charAt(b & 15)).append(StringUtils.SPACE);
        }
        return s.substring(0, s.length() - 1) + StringUtils.f882LF;
    }

    public void setCommuteMenuMessage(String message, boolean finished) {
    }

    public void setMusicInfo(MusicSpec musicSpec) {
    }

    public void setMusicState(MusicStateSpec stateSpec) {
    }

    public void setWidgetContent(String widgetID, String content, boolean render) {
    }

    public void onCharacteristicWrite(BluetoothGatt gatt, BluetoothGattCharacteristic characteristic, int status) {
    }

    public void onConnectionStateChange(BluetoothGatt gatt, int status, int newState) {
    }

    public void updateWidgets() {
    }

    public void onSetCallState(CallSpec callSpec) {
    }

    public void onFindDevice(boolean start) {
    }

    public void onSendWeather(WeatherSpec weatherSpec) {
    }

    public void setBackgroundImage(byte[] pixels) {
    }

    public void onDeleteNotification(int id2) {
    }

    public void downloadFile(byte majorHandle, byte minorHandle, String name, boolean fileIsEncrypted, boolean toCache) {
    }

    public void uploadFileGenerateHeader(FileHandle handle, String filePath, boolean fileIsEncrypted) {
    }

    public void uploadFileIncludesHeader(String filePath) {
    }

    public void factoryReset() {
    }

    public void uninstallApp(String appName) {
    }

    public void pushConfigJson(String configJson) {
    }

    public void handleSetMenuStructure(JSONObject menuStructure) {
    }

    public void dispose() {
    }
}
