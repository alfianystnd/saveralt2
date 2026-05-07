package id.icapps.savera.service.devices.id115;

import android.bluetooth.BluetoothGattCharacteristic;
import id.icapps.savera.GBApplication;
import id.icapps.savera.activities.devicesettings.DeviceSettingsPreferenceConst;
import id.icapps.savera.devices.id115.ID115Constants;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.ActivityUser;
import id.icapps.savera.model.CallSpec;
import id.icapps.savera.model.NotificationSpec;
import id.icapps.savera.service.btle.AbstractBTLEDeviceSupport;
import id.icapps.savera.service.btle.GattService;
import id.icapps.savera.service.btle.TransactionBuilder;
import id.icapps.savera.service.btle.actions.SetDeviceStateAction;
import java.io.IOException;
import java.util.Calendar;
import java.util.TimeZone;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes5.dex */
public class ID115Support extends AbstractBTLEDeviceSupport {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) ID115Support.class);
    public BluetoothGattCharacteristic healthWriteCharacteristic;
    public BluetoothGattCharacteristic normalWriteCharacteristic;

    public ID115Support() {
        super(LOG);
        this.normalWriteCharacteristic = null;
        this.healthWriteCharacteristic = null;
        addSupportedService(GattService.UUID_SERVICE_GENERIC_ACCESS);
        addSupportedService(GattService.UUID_SERVICE_GENERIC_ATTRIBUTE);
        addSupportedService(ID115Constants.UUID_SERVICE_ID115);
    }

    @Override // id.icapps.savera.service.btle.AbstractBTLEDeviceSupport
    protected TransactionBuilder initializeDevice(TransactionBuilder builder) {
        this.normalWriteCharacteristic = getCharacteristic(ID115Constants.UUID_CHARACTERISTIC_WRITE_NORMAL);
        this.healthWriteCharacteristic = getCharacteristic(ID115Constants.UUID_CHARACTERISTIC_WRITE_HEALTH);
        builder.add(new SetDeviceStateAction(getDevice(), GBDevice.State.INITIALIZING, getContext()));
        setTime(builder).setWrist(builder).setScreenOrientation(builder).setGoal(builder).setInitialized(builder);
        getDevice().setFirmwareVersion("N/A");
        getDevice().setFirmwareVersion2("N/A");
        return builder;
    }

    @Override // id.icapps.savera.service.DeviceSupport
    public boolean useAutoConnect() {
        return true;
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onNotification(NotificationSpec notificationSpec) {
        try {
            new SendNotificationOperation(this, notificationSpec).perform();
        } catch (IOException ex) {
            LOG.error("Unable to send ID115 notification", (Throwable) ex);
        }
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSetTime() {
        try {
            TransactionBuilder builder = performInitialized("time");
            setTime(builder);
            builder.queue(getQueue());
        } catch (IOException e) {
            LOG.warn("Unable to send current time", (Throwable) e);
        }
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSetCallState(CallSpec callSpec) {
        if (callSpec.command == 2) {
            try {
                new SendNotificationOperation(this, callSpec).perform();
                return;
            } catch (IOException ex) {
                LOG.error("Unable to send ID115 notification", (Throwable) ex);
                return;
            }
        }
        sendStopCallNotification();
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onFetchRecordedData(int dataTypes) {
        try {
            new FetchActivityOperation(this).perform();
        } catch (IOException ex) {
            LOG.error("Unable to fetch ID115 activity data", (Throwable) ex);
        }
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onReset(int flags) {
        try {
            getQueue().clear();
            TransactionBuilder builder = performInitialized("reboot");
            builder.write(this.normalWriteCharacteristic, new byte[]{-16, 1});
            builder.queue(getQueue());
        } catch (Exception e) {
        }
    }

    private void setInitialized(TransactionBuilder builder) {
        builder.add(new SetDeviceStateAction(getDevice(), GBDevice.State.INITIALIZED, getContext()));
    }

    ID115Support setTime(TransactionBuilder builder) {
        byte dayOfWeek;
        Calendar c = Calendar.getInstance(TimeZone.getDefault());
        int day = c.get(7);
        if (day == 1) {
            dayOfWeek = 6;
        } else {
            dayOfWeek = (byte) (day - 2);
        }
        int year = c.get(1);
        builder.write(this.normalWriteCharacteristic, new byte[]{3, 1, (byte) (year & 255), (byte) (year >> 8), (byte) (c.get(2) + 1), (byte) c.get(5), (byte) c.get(11), (byte) c.get(12), (byte) c.get(13), dayOfWeek});
        return this;
    }

    ID115Support setWrist(TransactionBuilder builder) {
        byte wrist;
        String value = GBApplication.getDeviceSpecificSharedPrefs(this.gbDevice.getAddress()).getString(DeviceSettingsPreferenceConst.PREF_WEARLOCATION, "left");
        if ("left".equals(value)) {
            wrist = 0;
        } else {
            wrist = 1;
        }
        builder.write(this.normalWriteCharacteristic, new byte[]{3, 34, wrist});
        return this;
    }

    ID115Support setScreenOrientation(TransactionBuilder builder) {
        byte orientation;
        String value = GBApplication.getDeviceSpecificSharedPrefs(this.gbDevice.getAddress()).getString(DeviceSettingsPreferenceConst.PREF_SCREEN_ORIENTATION, "horizontal");
        if ("horizontal".equals(value)) {
            orientation = 0;
        } else {
            orientation = 2;
        }
        builder.write(this.normalWriteCharacteristic, new byte[]{3, 43, orientation});
        return this;
    }

    private ID115Support setGoal(TransactionBuilder transaction) {
        ActivityUser activityUser = new ActivityUser();
        int value = activityUser.getStepsGoal();
        transaction.write(this.normalWriteCharacteristic, new byte[]{3, 3, 0, (byte) (value & 255), (byte) ((value >> 8) & 255), (byte) ((value >> 16) & 255), (byte) ((value >> 24) & 255), 0, 0});
        return this;
    }

    void sendStopCallNotification() {
        try {
            TransactionBuilder builder = performInitialized("stop_call_notification");
            builder.write(this.normalWriteCharacteristic, new byte[]{5, 2, 1});
            builder.queue(getQueue());
        } catch (IOException e) {
            LOG.warn("Unable to stop call notification", (Throwable) e);
        }
    }

    @Override // id.icapps.savera.service.btle.AbstractBTLEDeviceSupport
    public boolean getImplicitCallbackModify() {
        return true;
    }

    @Override // id.icapps.savera.service.btle.AbstractBTLEDeviceSupport
    public boolean getSendWriteRequestResponse() {
        return false;
    }
}
