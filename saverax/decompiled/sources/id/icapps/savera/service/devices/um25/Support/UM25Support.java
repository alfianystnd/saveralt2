package id.icapps.savera.service.devices.um25.Support;

import android.app.Notification;
import android.bluetooth.BluetoothGatt;
import android.bluetooth.BluetoothGattCharacteristic;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import androidx.core.app.NotificationCompat;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import com.denzcoskun.imageslider.BuildConfig;
import id.icapps.savera.C1661R;
import id.icapps.savera.GBApplication;
import id.icapps.savera.activities.devicesettings.DeviceSettingsPreferenceConst;
import id.icapps.savera.devices.huami.HuamiExtendedSampleProvider;
import id.icapps.savera.devices.pebble.PebbleColor;
import id.icapps.savera.devices.pebble.PebbleIconID;
import id.icapps.savera.devices.um25.Activity.DataActivity;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.service.btle.BtLEAction;
import id.icapps.savera.service.btle.TransactionBuilder;
import id.icapps.savera.service.btle.actions.SetDeviceStateAction;
import id.icapps.savera.service.devices.um25.Data.CaptureGroup;
import id.icapps.savera.service.devices.um25.Data.MeasurementData;
import id.icapps.savera.util.C2505GB;
import id.icapps.savera.util.PendingIntentUtils;
import id.icapps.savera.util.StringUtils;
import java.nio.BufferOverflowException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.UUID;
import java.util.concurrent.ScheduledThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import no.nordicsemi.android.dfu.DfuServiceInitiator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes5.dex */
public class UM25Support extends UM25BaseSupport {
    public static final String ACTION_MEASUREMENT_TAKEN = "com.nodomain.savera.um25.MEASUREMENT_TAKEN";
    public static final String ACTION_RESET_STATS = "com.nodomain.savera.um25.RESET_STATS";
    public static final String EXTRA_KEY_MEASUREMENT_DATA = "EXTRA_MEASUREMENT_DATA";
    public static final int LOOP_DELAY = 500;
    public static final String UUID_CHAR = "0000ffe1-0000-1000-8000-00805f9b34fb";
    public static final String UUID_SERVICE = "0000ffe0-0000-1000-8000-00805f9b34fb";
    private static final Logger logger = LoggerFactory.getLogger((Class<?>) UM25Support.class);
    private final byte[] COMMAND_RESET_STATS;
    private final byte[] COMMAND_UPDATE;
    private final int PAYLOAD_LENGTH;
    private ByteBuffer buffer;
    ScheduledThreadPoolExecutor executor;
    private long lastOverThresholdTimestamp;
    private int notificationCurrentThreshold;
    private boolean notifyOnCurrentThreshold;
    SharedPreferences preferences;
    BroadcastReceiver resetReceiver;
    private boolean wasOverNotificationCurrent;

    public UM25Support() {
        super(logger);
        this.COMMAND_UPDATE = new byte[]{-16};
        this.COMMAND_RESET_STATS = new byte[]{PebbleColor.Orange};
        this.PAYLOAD_LENGTH = 130;
        this.buffer = ByteBuffer.allocate(130);
        this.executor = new ScheduledThreadPoolExecutor(1);
        this.wasOverNotificationCurrent = false;
        this.lastOverThresholdTimestamp = 0L;
        this.resetReceiver = new BroadcastReceiver() { // from class: id.icapps.savera.service.devices.um25.Support.UM25Support.1
            @Override // android.content.BroadcastReceiver
            public void onReceive(Context context, Intent intent) {
                if (!UM25Support.ACTION_RESET_STATS.equals(intent.getAction())) {
                    return;
                }
                new TransactionBuilder("reset stats").write(UM25Support.this.getCharacteristic(UUID.fromString("0000ffe1-0000-1000-8000-00805f9b34fb")), UM25Support.this.COMMAND_RESET_STATS).queue(UM25Support.this.getQueue());
            }
        };
        addSupportedService(UUID.fromString("0000ffe0-0000-1000-8000-00805f9b34fb"));
        this.buffer.mark();
    }

    void readPreferences() {
        this.notifyOnCurrentThreshold = this.preferences.getBoolean(DeviceSettingsPreferenceConst.PREF_UM25_SHOW_THRESHOLD_NOTIFICATION, false);
        this.notificationCurrentThreshold = Integer.parseInt(this.preferences.getString(DeviceSettingsPreferenceConst.PREF_UM25_SHOW_THRESHOLD, "100"));
    }

    @Override // id.icapps.savera.service.btle.AbstractBTLEDeviceSupport, id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSendConfiguration(String config) {
        readPreferences();
    }

    @Override // id.icapps.savera.service.btle.AbstractBTLEDeviceSupport
    protected TransactionBuilder initializeDevice(TransactionBuilder builder) {
        this.preferences = GBApplication.getDeviceSpecificSharedPrefs(getDevice().getAddress());
        readPreferences();
        getDevice().setFirmwareVersion(BuildConfig.VERSION_NAME);
        return builder.add(new SetDeviceStateAction(getDevice(), GBDevice.State.INITIALIZING, getContext())).notify(getCharacteristic(UUID.fromString("0000ffe1-0000-1000-8000-00805f9b34fb")), true).add(new BtLEAction(null) { // from class: id.icapps.savera.service.devices.um25.Support.UM25Support.2
            @Override // id.icapps.savera.service.btle.BtLEAction
            public boolean expectsResult() {
                return false;
            }

            @Override // id.icapps.savera.service.btle.BtLEAction
            public boolean run(BluetoothGatt gatt) {
                UM25Support.logger.debug("initialized, starting timers");
                LocalBroadcastManager.getInstance(UM25Support.this.getContext()).registerReceiver(UM25Support.this.resetReceiver, new IntentFilter(UM25Support.ACTION_RESET_STATS));
                UM25Support.this.startLoop();
                return true;
            }
        }).add(new SetDeviceStateAction(getDevice(), GBDevice.State.INITIALIZED, getContext()));
    }

    @Override // id.icapps.savera.service.btle.AbstractBTLEDeviceSupport, id.icapps.savera.service.DeviceSupport
    public void dispose() {
        super.dispose();
        LocalBroadcastManager.getInstance(getContext()).unregisterReceiver(this.resetReceiver);
        this.executor.shutdown();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void startLoop() {
        this.executor.scheduleWithFixedDelay(new Runnable() { // from class: id.icapps.savera.service.devices.um25.Support.UM25Support$$ExternalSyntheticLambda0
            @Override // java.lang.Runnable
            public final void run() {
                UM25Support.this.sendReadCommand();
            }
        }, 0L, 500L, TimeUnit.MILLISECONDS);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void sendReadCommand() {
        if (!getDevice().isConnected()) {
            logger.debug("device disconnected, stopping executor");
            this.executor.shutdown();
        } else {
            logger.debug("sending read command");
            this.buffer.reset();
            new TransactionBuilder("send read command").write(getCharacteristic(UUID.fromString("0000ffe1-0000-1000-8000-00805f9b34fb")), this.COMMAND_UPDATE).queue(getQueue());
            logger.debug("sent command");
        }
    }

    @Override // id.icapps.savera.service.btle.AbstractBTLEDeviceSupport, id.icapps.savera.service.btle.GattCallback
    public boolean onCharacteristicChanged(BluetoothGatt gatt, BluetoothGattCharacteristic characteristic) {
        if (!characteristic.getUuid().toString().equals("0000ffe1-0000-1000-8000-00805f9b34fb")) {
            return false;
        }
        try {
            this.buffer.put(characteristic.getValue());
            if (this.buffer.position() == 130) {
                handlePayload(this.buffer);
                return true;
            }
            return true;
        } catch (BufferOverflowException e) {
            logger.error("buffer overflow");
            return true;
        }
    }

    private void handleCurrentNotification(int currentMa) {
        logger.debug("current: " + currentMa);
        if (!this.notifyOnCurrentThreshold) {
            return;
        }
        boolean isOverNotificationCurrent = currentMa > this.notificationCurrentThreshold;
        long now = System.currentTimeMillis();
        if (isOverNotificationCurrent) {
            this.lastOverThresholdTimestamp = now;
            this.wasOverNotificationCurrent = true;
            return;
        }
        long deltaSinceOverThreshold = now - this.lastOverThresholdTimestamp;
        if (deltaSinceOverThreshold >= DfuServiceInitiator.DEFAULT_SCAN_TIMEOUT && this.wasOverNotificationCurrent) {
            this.wasOverNotificationCurrent = false;
            Intent activityIntent = new Intent(getContext(), (Class<?>) DataActivity.class);
            activityIntent.setPackage(id.icapps.savera.BuildConfig.APPLICATION_ID);
            Notification notification = new NotificationCompat.Builder(getContext(), C2505GB.NOTIFICATION_CHANNEL_HIGH_PRIORITY_ID).setSmallIcon(C1661R.drawable.ic_notification_low_battery).setContentTitle("USB current").setContentText("USB current below threshold").setContentIntent(PendingIntentUtils.getActivity(getContext(), 0, activityIntent, 268435456, false)).build();
            C2505GB.notify(3, notification, getContext());
        }
    }

    private void handlePayload(ByteBuffer payload) {
        String payloadString = StringUtils.bytesToHex(payload.array());
        logger.debug("payload: " + payloadString.replaceAll("(..)", "$1 "));
        payload.order(ByteOrder.BIG_ENDIAN);
        int voltage = payload.getShort(2);
        int current = payload.getShort(4);
        int wattage = payload.getShort(8);
        int temperatureCelsius = payload.getShort(10);
        int temperatureFahrenheit = payload.getShort(12);
        CaptureGroup[] groups = new CaptureGroup[10];
        for (int i = 0; i < 10; i++) {
            groups[i] = new CaptureGroup(i, payload.getInt((i * 4) + 16 + 0), payload.getInt((i * 4) + 16 + 4));
        }
        int voltagePositive = payload.getShort(96);
        int voltageNegative = payload.getShort(98);
        int chargedCurrent = payload.getInt(102);
        int chargedWattage = payload.getInt(106);
        int thresholdCurrent = payload.get(PebbleIconID.NOTIFICATION_AMAZON);
        int chargingSeconds = payload.getInt(112);
        int cableResistance = payload.getInt(HuamiExtendedSampleProvider.TYPE_CUSTOM_REM_SLEEP);
        MeasurementData data = new MeasurementData(voltage, current, wattage, temperatureCelsius, temperatureFahrenheit, groups, voltagePositive, voltageNegative, chargedCurrent, chargedWattage, thresholdCurrent, chargingSeconds, cableResistance);
        Intent measurementIntent = new Intent(ACTION_MEASUREMENT_TAKEN);
        measurementIntent.putExtra(EXTRA_KEY_MEASUREMENT_DATA, data);
        handleCurrentNotification(current / 10);
        LocalBroadcastManager.getInstance(getContext()).sendBroadcast(measurementIntent);
    }
}
