package id.icapps.savera.service.devices.casio.gbx100;

import android.bluetooth.BluetoothGatt;
import android.bluetooth.BluetoothGattCharacteristic;
import android.content.SharedPreferences;
import android.os.Handler;
import ch.qos.logback.classic.pattern.CallerDataConverter;
import ch.qos.logback.core.spi.AbstractComponentTracker;
import id.icapps.savera.C1661R;
import id.icapps.savera.GBApplication;
import id.icapps.savera.activities.devicesettings.DeviceSettingsPreferenceConst;
import id.icapps.savera.database.DBHandler;
import id.icapps.savera.database.DBHelper;
import id.icapps.savera.deviceevents.GBDeviceEventFindPhone;
import id.icapps.savera.devices.casio.CasioConstants;
import id.icapps.savera.devices.casio.gbx100.CasioGBX100SampleProvider;
import id.icapps.savera.devices.hplus.HPlusConstants;
import id.icapps.savera.entities.CasioGBX100ActivitySample;
import id.icapps.savera.entities.Device;
import id.icapps.savera.entities.User;
import id.icapps.savera.model.ActivityUser;
import id.icapps.savera.model.Alarm;
import id.icapps.savera.model.CallSpec;
import id.icapps.savera.model.NotificationSpec;
import id.icapps.savera.service.btle.TransactionBuilder;
import id.icapps.savera.service.devices.casio.Casio2C2DSupport;
import id.icapps.savera.util.C2505GB;
import id.icapps.savera.util.StringUtils;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.Iterator;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import org.apache.commons.lang3.CharUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import p010j$.time.ZonedDateTime;

/* loaded from: classes15.dex */
public class CasioGBX100DeviceSupport extends Casio2C2DSupport implements SharedPreferences.OnSharedPreferenceChangeListener {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) CasioGBX100DeviceSupport.class);
    private final Handler mAutoRemoveMessageHandler;
    private int mFakeRingDurationCounter;
    private final Handler mFakeRingDurationHandler;
    private final Handler mFindPhoneHandler;
    private boolean mGetConfigurationPending;
    private int mLastCallId;
    private boolean mNeedsGetConfiguration;
    private final Handler mReconnectHandler;
    private boolean mRingNotificationPending;
    private final ArrayList<Integer> mSyncedNotificationIDs;

    public CasioGBX100DeviceSupport() {
        super(LOG);
        this.mGetConfigurationPending = false;
        this.mRingNotificationPending = false;
        this.mSyncedNotificationIDs = new ArrayList<>();
        this.mLastCallId = new AtomicInteger((int) (System.currentTimeMillis() / 1000)).incrementAndGet();
        this.mFakeRingDurationCounter = 0;
        this.mFindPhoneHandler = new Handler();
        this.mFakeRingDurationHandler = new Handler();
        this.mAutoRemoveMessageHandler = new Handler();
        this.mReconnectHandler = new Handler();
        this.mNeedsGetConfiguration = false;
    }

    @Override // id.icapps.savera.service.devices.casio.Casio2C2DSupport
    public Casio2C2DSupport.DevicePreference[] supportedDevicePreferences() {
        return new Casio2C2DSupport.DevicePreference[0];
    }

    @Override // id.icapps.savera.service.DeviceSupport
    public boolean useAutoConnect() {
        return true;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.service.devices.casio.Casio2C2DSupport, id.icapps.savera.service.btle.AbstractBTLEDeviceSupport
    public TransactionBuilder initializeDevice(TransactionBuilder builder) {
        try {
            new InitOperation(this, builder, this.mFirstConnect, this.mNeedsGetConfiguration).perform();
        } catch (IOException e) {
            C2505GB.toast(getContext(), "Initializing Casio watch failed", 0, 3, e);
        }
        getDevice().setFirmwareVersion("N/A");
        getDevice().setFirmwareVersion2("N/A");
        SharedPreferences prefs = GBApplication.getPrefs().getPreferences();
        prefs.registerOnSharedPreferenceChangeListener(this);
        if (this.mFirstConnect) {
            SharedPreferences preferences = GBApplication.getDeviceSpecificSharedPrefs(getDevice().getAddress());
            SharedPreferences.Editor editor = preferences.edit();
            editor.putString(DeviceSettingsPreferenceConst.PREFS_DEVICE_CHARTS_TABS, "activity,activitylist,stepsweek");
            editor.apply();
        }
        return builder;
    }

    @Override // id.icapps.savera.service.btle.AbstractBTLEDeviceSupport, id.icapps.savera.service.btle.GattCallback
    public boolean onCharacteristicRead(BluetoothGatt gatt, BluetoothGattCharacteristic characteristic, int status) {
        characteristic.getUuid();
        byte[] data = characteristic.getValue();
        if (data.length == 0) {
            return true;
        }
        return super.onCharacteristicRead(gatt, characteristic, status);
    }

    public CasioGBX100ActivitySample getSumWithinRange(int timestamp_from, int timestamp_to) {
        int steps = 0;
        int calories = 0;
        try {
            DBHandler dbHandler = GBApplication.acquireDB();
            try {
                User user = DBHelper.getUser(dbHandler.getDaoSession());
                Device device = DBHelper.getDevice(getDevice(), dbHandler.getDaoSession());
                CasioGBX100SampleProvider provider = new CasioGBX100SampleProvider(getDevice(), dbHandler.getDaoSession());
                List<CasioGBX100ActivitySample> samples = provider.getActivitySamples(timestamp_from, timestamp_to);
                for (CasioGBX100ActivitySample sample : samples) {
                    if (sample.getDevice().equals(device) && sample.getUser().equals(user)) {
                        steps += sample.getSteps();
                        calories += sample.getCalories();
                    }
                }
                if (dbHandler != null) {
                    dbHandler.close();
                }
            } finally {
            }
        } catch (Exception e) {
            LOG.error("Error fetching activity data.");
        }
        CasioGBX100ActivitySample ret = new CasioGBX100ActivitySample();
        ret.setCalories(calories);
        ret.setSteps(steps);
        LOG.debug("Fetched for today: " + calories + " cals and " + steps + " steps.");
        return ret;
    }

    private void addGBActivitySamples(ArrayList<CasioGBX100ActivitySample> samples) {
        try {
            DBHandler dbHandler = GBApplication.acquireDB();
            try {
                User user = DBHelper.getUser(dbHandler.getDaoSession());
                Device device = DBHelper.getDevice(getDevice(), dbHandler.getDaoSession());
                CasioGBX100SampleProvider provider = new CasioGBX100SampleProvider(getDevice(), dbHandler.getDaoSession());
                Iterator<CasioGBX100ActivitySample> it = samples.iterator();
                while (it.hasNext()) {
                    CasioGBX100ActivitySample sample = it.next();
                    sample.setDevice(device);
                    sample.setUser(user);
                    sample.setProvider(provider);
                    provider.addGBActivitySample(sample);
                }
                if (dbHandler != null) {
                    dbHandler.close();
                }
            } finally {
            }
        } catch (Exception ex) {
            C2505GB.toast(getContext(), "Error saving samples: " + ex.getLocalizedMessage(), 1, 3);
            C2505GB.updateTransferNotification(null, "Data transfer failed", false, 0, getContext());
            LOG.error(ex.getMessage());
        }
    }

    public void stepCountDataFetched(int totalCount, int totalCalories, ArrayList<CasioGBX100ActivitySample> data) {
        LOG.info("Got the following step count data: ");
        LOG.info("Total Count: {}", Integer.valueOf(totalCount));
        LOG.info("Total Calories: {}", Integer.valueOf(totalCalories));
        addGBActivitySamples(data);
    }

    @Override // id.icapps.savera.service.devices.casio.Casio2C2DSupport, id.icapps.savera.service.btle.AbstractBTLEDeviceSupport, id.icapps.savera.service.btle.GattCallback
    public boolean onCharacteristicChanged(BluetoothGatt gatt, BluetoothGattCharacteristic characteristic) {
        UUID characteristicUUID = characteristic.getUuid();
        byte[] data = characteristic.getValue();
        if (data.length == 0) {
            return true;
        }
        if (characteristicUUID.equals(CasioConstants.CASIO_ALL_FEATURES_CHARACTERISTIC_UUID)) {
            if (data[0] == 10) {
                if (data[1] == 2) {
                    onReverseFindDevice(true);
                } else {
                    onReverseFindDevice(false);
                }
                return true;
            }
            if (data[0] == 57 && data[1] == 0) {
                try {
                    TransactionBuilder builder = performInitialized("writeCurrentTime");
                    writeCurrentTime(builder, ZonedDateTime.now());
                    builder.queue(getQueue());
                } catch (IOException e) {
                    LOG.warn("writing current time failed: " + e.getMessage());
                }
            }
        }
        LOG.info("Unhandled characteristic change: " + characteristicUUID + " code: " + String.format("0x%1x ...", Byte.valueOf(data[0])));
        return super.onCharacteristicChanged(gatt, characteristic);
    }

    public void syncProfile() {
        try {
            new SetConfigurationOperation(this, CasioConstants.ConfigurationOption.OPTION_ALL).perform();
        } catch (IOException e) {
            C2505GB.toast(getContext(), "Sending Casio configuration failed", 0, 3, e);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showNotification(byte icon, String sender, String title, String message, int id2, boolean delete) {
        showNotification(icon, sender, title, null, message, id2, delete);
    }

    private void showNotification(byte icon, String sender, String title, String subtitle, String message, int id2, boolean delete) {
        boolean shouldAlert;
        String sender2;
        String title2;
        byte[] subtitleBytes;
        byte[] messageBytes;
        byte b;
        byte b2;
        byte b3;
        byte[] copy;
        SharedPreferences sharedPreferences = GBApplication.getDeviceSpecificSharedPrefs(getDevice().getAddress());
        boolean showMessagePreview = sharedPreferences.getBoolean(DeviceSettingsPreferenceConst.PREF_PREVIEW_MESSAGE_IN_TITLE, true);
        switch (icon) {
            case 0:
                boolean shouldAlert2 = sharedPreferences.getBoolean(DeviceSettingsPreferenceConst.PREF_CASIO_ALERT_OTHER, true);
                shouldAlert = shouldAlert2;
                break;
            case 1:
                boolean shouldAlert3 = sharedPreferences.getBoolean(DeviceSettingsPreferenceConst.PREF_CASIO_ALERT_CALL, true);
                shouldAlert = shouldAlert3;
                break;
            case 2:
            case 3:
            default:
                shouldAlert = true;
                break;
            case 4:
                boolean shouldAlert4 = sharedPreferences.getBoolean(DeviceSettingsPreferenceConst.PREF_CASIO_ALERT_SMS, true);
                shouldAlert = shouldAlert4;
                break;
            case 5:
                boolean shouldAlert5 = sharedPreferences.getBoolean(DeviceSettingsPreferenceConst.PREF_CASIO_ALERT_CALENDAR, true);
                shouldAlert = shouldAlert5;
                break;
            case 6:
                boolean shouldAlert6 = sharedPreferences.getBoolean(DeviceSettingsPreferenceConst.PREF_CASIO_ALERT_EMAIL, true);
                shouldAlert = shouldAlert6;
                break;
        }
        if (showMessagePreview && icon != 1 && icon != 6) {
            if (StringUtils.isNullOrEmpty(sender)) {
                sender2 = sender;
            } else {
                sender2 = title;
            }
            if (StringUtils.isNullOrEmpty(message)) {
                title2 = title;
            } else {
                title2 = message.substring(0, Math.min(message.length(), 18)) + CallerDataConverter.DEFAULT_RANGE_DELIMITER;
            }
        } else {
            sender2 = sender;
            title2 = title;
        }
        byte[] titleBytes = new byte[0];
        if (!StringUtils.isNullOrEmpty(title2)) {
            if (title2.length() > 32) {
                title2 = title2.substring(0, 30) + CallerDataConverter.DEFAULT_RANGE_DELIMITER;
            }
            titleBytes = title2.getBytes(StandardCharsets.UTF_8);
        }
        byte[] senderBytes = new byte[0];
        if (!StringUtils.isNullOrEmpty(sender2)) {
            if (sender2.length() > 32) {
                sender2 = sender2.substring(0, 30) + CallerDataConverter.DEFAULT_RANGE_DELIMITER;
            }
            senderBytes = sender2.getBytes(StandardCharsets.UTF_8);
        }
        byte[] subtitleBytes2 = new byte[0];
        if (StringUtils.isNullOrEmpty(subtitle)) {
            subtitleBytes = subtitleBytes2;
        } else {
            byte[] subtitleBytes3 = subtitle.getBytes(StandardCharsets.UTF_8);
            subtitleBytes = subtitleBytes3;
        }
        byte[] subtitleBytes4 = new byte[0];
        if (StringUtils.isNullOrEmpty(message)) {
            messageBytes = subtitleBytes4;
        } else {
            byte[] messageBytes2 = StringUtils.truncateToBytes(message, 250);
            messageBytes = messageBytes2;
        }
        byte[] arr = new byte[22];
        arr[0] = (byte) (id2 & 255);
        arr[1] = (byte) ((id2 >> 8) & 255);
        arr[2] = (byte) ((id2 >> 16) & 255);
        arr[3] = (byte) ((id2 >> 24) & 255);
        arr[4] = delete ? (byte) 2 : (byte) 0;
        if (shouldAlert) {
            arr[5] = 1;
        } else {
            arr[5] = 0;
        }
        arr[6] = icon;
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyyMMdd'T'HHmmss");
        String timestamp = dateFormat.format(new Date());
        System.arraycopy(timestamp.getBytes(), 0, arr, 7, 15);
        byte[] copy2 = Arrays.copyOf(arr, arr.length + 2);
        copy2[copy2.length - 2] = 0;
        copy2[copy2.length - 1] = 0;
        if (senderBytes.length <= 0) {
            b = 0;
        } else {
            copy2 = Arrays.copyOf(copy2, copy2.length + senderBytes.length);
            copy2[(copy2.length - 2) - senderBytes.length] = (byte) (senderBytes.length & 255);
            copy2[(copy2.length - 1) - senderBytes.length] = (byte) ((senderBytes.length >> 8) & 255);
            b = 0;
            System.arraycopy(senderBytes, 0, copy2, copy2.length - senderBytes.length, senderBytes.length);
        }
        byte[] copy3 = Arrays.copyOf(copy2, copy2.length + 2);
        copy3[copy3.length - 2] = b;
        copy3[copy3.length - 1] = b;
        if (titleBytes.length <= 0) {
            b2 = 0;
        } else {
            copy3 = Arrays.copyOf(copy3, copy3.length + titleBytes.length);
            copy3[(copy3.length - 2) - titleBytes.length] = (byte) (titleBytes.length & 255);
            copy3[(copy3.length - 1) - titleBytes.length] = (byte) ((titleBytes.length >> 8) & 255);
            b2 = 0;
            System.arraycopy(titleBytes, 0, copy3, copy3.length - titleBytes.length, titleBytes.length);
        }
        byte[] copy4 = Arrays.copyOf(copy3, copy3.length + 2);
        copy4[copy4.length - 2] = b2;
        copy4[copy4.length - 1] = b2;
        if (subtitleBytes.length <= 0) {
            b3 = 0;
        } else {
            copy4 = Arrays.copyOf(copy4, copy4.length + subtitleBytes.length);
            copy4[(copy4.length - 2) - subtitleBytes.length] = (byte) (subtitleBytes.length & 255);
            copy4[(copy4.length - 1) - subtitleBytes.length] = (byte) ((subtitleBytes.length >> 8) & 255);
            b3 = 0;
            System.arraycopy(subtitleBytes, 0, copy4, copy4.length - subtitleBytes.length, subtitleBytes.length);
        }
        byte[] copy5 = Arrays.copyOf(copy4, copy4.length + 2);
        copy5[copy5.length - 2] = b3;
        copy5[copy5.length - 1] = b3;
        if (messageBytes.length <= 0) {
            copy = copy5;
        } else {
            byte[] copy6 = Arrays.copyOf(copy5, copy5.length + messageBytes.length);
            copy6[(copy6.length - 2) - messageBytes.length] = (byte) (messageBytes.length & 255);
            copy6[(copy6.length - 1) - messageBytes.length] = (byte) ((messageBytes.length >> 8) & 255);
            System.arraycopy(messageBytes, 0, copy6, copy6.length - messageBytes.length, messageBytes.length);
            copy = copy6;
        }
        for (int i = 0; i < copy.length; i++) {
            copy[i] = (byte) (~copy[i]);
        }
        try {
            TransactionBuilder builder = performInitialized("showNotification");
            builder.write(getCharacteristic(CasioConstants.CASIO_NOTIFICATION_CHARACTERISTIC_UUID), copy);
            LOG.info("Showing notification, title: {} message: {}", title2, message);
            builder.queue(getQueue());
        } catch (IOException e) {
            LOG.error("showNotification failed", (Throwable) e);
        }
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onNotification(final NotificationSpec notificationSpec) {
        byte icon;
        boolean autoremove = false;
        switch (notificationSpec.type) {
            case GENERIC_CALENDAR:
                icon = 5;
                break;
            case GENERIC_EMAIL:
            case GMAIL:
            case GOOGLE_INBOX:
                icon = 6;
                break;
            case GENERIC_SMS:
                icon = 4;
                SharedPreferences sharedPreferences = GBApplication.getDeviceSpecificSharedPrefs(getDevice().getAddress());
                autoremove = sharedPreferences.getBoolean(DeviceSettingsPreferenceConst.PREF_AUTOREMOVE_MESSAGE, false);
                break;
            case GENERIC_PHONE:
                icon = 1;
                break;
            default:
                icon = 0;
                break;
        }
        LOG.info("onNotification id={}", Integer.valueOf(notificationSpec.getId()));
        showNotification(icon, notificationSpec.sender, notificationSpec.title, notificationSpec.body, notificationSpec.getId(), false);
        this.mSyncedNotificationIDs.add(Integer.valueOf(notificationSpec.getId()));
        if (autoremove) {
            this.mAutoRemoveMessageHandler.postDelayed(new Runnable() { // from class: id.icapps.savera.service.devices.casio.gbx100.CasioGBX100DeviceSupport.1
                @Override // java.lang.Runnable
                public void run() {
                    CasioGBX100DeviceSupport.this.onDeleteNotification(notificationSpec.getId());
                }
            }, AbstractComponentTracker.LINGERING_TIMEOUT);
        }
        if (this.mSyncedNotificationIDs.size() > 100) {
            this.mSyncedNotificationIDs.remove(0);
        }
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onDeleteNotification(int id2) {
        LOG.info("onDeleteNofication id=" + id2);
        Integer idInt = Integer.valueOf(id2);
        if (this.mSyncedNotificationIDs.contains(idInt)) {
            showNotification((byte) 0, null, null, null, id2, true);
            this.mSyncedNotificationIDs.remove(idInt);
        }
    }

    private void onReverseFindDevice(boolean start) {
        int iDuration;
        if (start) {
            SharedPreferences sharedPreferences = GBApplication.getDeviceSpecificSharedPrefs(getDevice().getAddress());
            String findPhone = sharedPreferences.getString(DeviceSettingsPreferenceConst.PREF_FIND_PHONE, getContext().getString(C1661R.string.p_off));
            if (findPhone.equals(getContext().getString(C1661R.string.p_off))) {
                return;
            }
            GBDeviceEventFindPhone findPhoneEvent = new GBDeviceEventFindPhone();
            findPhoneEvent.event = GBDeviceEventFindPhone.Event.START;
            evaluateGBDeviceEvent(findPhoneEvent);
            if (findPhone.equals(getContext().getString(C1661R.string.p_on))) {
                String duration = sharedPreferences.getString(DeviceSettingsPreferenceConst.PREF_FIND_PHONE_DURATION, "0");
                try {
                    try {
                        iDuration = Integer.parseInt(duration);
                    } catch (Exception ex) {
                        LOG.warn(ex.getMessage());
                        iDuration = 60;
                    }
                    if (iDuration > 0) {
                        this.mFindPhoneHandler.postDelayed(new Runnable() { // from class: id.icapps.savera.service.devices.casio.gbx100.CasioGBX100DeviceSupport.2
                            @Override // java.lang.Runnable
                            public void run() {
                                GBDeviceEventFindPhone findPhoneEvent2 = new GBDeviceEventFindPhone();
                                findPhoneEvent2.event = GBDeviceEventFindPhone.Event.STOP;
                                CasioGBX100DeviceSupport.this.evaluateGBDeviceEvent(findPhoneEvent2);
                            }
                        }, iDuration * 1000);
                        return;
                    }
                    return;
                } catch (Exception e) {
                    LOG.error("Unexpected exception in MiBand2Coordinator.getTime: " + e.getMessage());
                    return;
                }
            }
            return;
        }
        GBDeviceEventFindPhone findPhoneEvent2 = new GBDeviceEventFindPhone();
        findPhoneEvent2.event = GBDeviceEventFindPhone.Event.STOP;
        evaluateGBDeviceEvent(findPhoneEvent2);
    }

    @Override // id.icapps.savera.service.devices.casio.Casio2C2DSupport, id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSetAlarms(ArrayList<? extends Alarm> alarms) {
        byte[] data1 = new byte[5];
        byte[] data2 = new byte[17];
        if (!isConnected()) {
            return;
        }
        data1[0] = 21;
        data2[0] = 22;
        for (int i = 0; i < alarms.size(); i++) {
            byte[] settings = new byte[4];
            Alarm alm = alarms.get(i);
            if (alm.getEnabled()) {
                settings[0] = 64;
                if (alm.getSnooze()) {
                    settings[0] = 80;
                }
            } else {
                settings[0] = 0;
            }
            settings[1] = 64;
            settings[2] = (byte) alm.getHour();
            settings[3] = (byte) alm.getMinute();
            if (i == 0) {
                System.arraycopy(settings, 0, data1, 1, settings.length);
            } else {
                System.arraycopy(settings, 0, data2, ((i - 1) * 4) + 1, settings.length);
            }
        }
        try {
            TransactionBuilder builder = performInitialized("setAlarm");
            writeAllFeatures(builder, data1);
            writeAllFeatures(builder, data2);
            builder.queue(getQueue());
        } catch (IOException e) {
            LOG.error("Error setting alarm: " + e.getMessage());
        }
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSetTime() {
        LOG.debug("onSetTime called");
        try {
            TransactionBuilder builder = performInitialized("onSetTime");
            writeCurrentTime(builder, ZonedDateTime.now());
            builder.queue(getQueue());
        } catch (IOException e) {
            LOG.warn("onSetTime failed: " + e.getMessage());
        }
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSetCallState(final CallSpec callSpec) {
        switch (callSpec.command) {
            case 2:
                showNotification((byte) 1, callSpec.name, callSpec.number, "Phone Call", this.mLastCallId, false);
                SharedPreferences sharedPreferences = GBApplication.getDeviceSpecificSharedPrefs(getDevice().getAddress());
                boolean fakeRingDuration = sharedPreferences.getBoolean(DeviceSettingsPreferenceConst.PREF_FAKE_RING_DURATION, false);
                if (fakeRingDuration && this.mFakeRingDurationCounter < 10) {
                    this.mFakeRingDurationCounter++;
                    this.mFakeRingDurationHandler.postDelayed(new Runnable() { // from class: id.icapps.savera.service.devices.casio.gbx100.CasioGBX100DeviceSupport.3
                        @Override // java.lang.Runnable
                        public void run() {
                            CasioGBX100DeviceSupport.this.showNotification((byte) 1, null, null, null, CasioGBX100DeviceSupport.this.mLastCallId, true);
                            CasioGBX100DeviceSupport.this.onSetCallState(callSpec);
                        }
                    }, 3000L);
                } else {
                    this.mFakeRingDurationCounter = 0;
                }
                this.mRingNotificationPending = true;
                return;
            default:
                if (this.mRingNotificationPending) {
                    this.mFakeRingDurationHandler.removeCallbacksAndMessages(null);
                    this.mFakeRingDurationCounter = 0;
                    showNotification((byte) 1, null, null, null, this.mLastCallId, true);
                    this.mLastCallId = new AtomicInteger((int) (System.currentTimeMillis() / 1000)).incrementAndGet();
                    return;
                }
                return;
        }
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onFetchRecordedData(int dataTypes) {
        try {
            new FetchStepCountDataOperation(this).perform();
        } catch (IOException e) {
            C2505GB.toast(getContext(), "Error fetching data", 0, 3, e);
        }
    }

    @Override // id.icapps.savera.service.devices.casio.Casio2C2DSupport, id.icapps.savera.service.btle.AbstractBTLEDeviceSupport, id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSendConfiguration(String config) {
        LOG.info("onSendConfiguration" + config);
        onSharedPreferenceChanged(null, config);
    }

    public void onGetConfigurationFinished() {
        this.mGetConfigurationPending = false;
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onReadConfiguration(String config) {
        LOG.info("onReadConfiguration" + config);
        if (config == null) {
            try {
                this.mGetConfigurationPending = true;
                this.mNeedsGetConfiguration = false;
                new GetConfigurationOperation(this, true).perform();
            } catch (IOException e) {
                this.mGetConfigurationPending = false;
                C2505GB.toast(getContext(), "Reading Casio configuration failed", 0, 3, e);
            }
        }
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onTestNewFunction() {
        byte[] data = {HPlusConstants.DATA_VERSION1, 3};
        try {
            TransactionBuilder builder = performInitialized("onTestNewFunction");
            writeAllFeaturesRequest(builder, data);
            builder.queue(getQueue());
        } catch (IOException e) {
            LOG.error("Error setting alarm: " + e.getMessage());
        }
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    @Override // android.content.SharedPreferences.OnSharedPreferenceChangeListener
    public void onSharedPreferenceChanged(SharedPreferences sharedPreferences, String key) {
        char c;
        LOG.debug(key + " changed");
        if (!isConnected()) {
            LOG.debug("ignoring change, we're disconnected");
            return;
        }
        if (this.mGetConfigurationPending) {
            LOG.debug("Preferences are being fetched right now");
            return;
        }
        try {
            switch (key.hashCode()) {
                case -2132729742:
                    if (key.equals(DeviceSettingsPreferenceConst.PREF_CASIO_ALERT_SMS)) {
                        c = 20;
                        break;
                    }
                    c = 65535;
                    break;
                case -1846932400:
                    if (key.equals(ActivityUser.PREF_USER_DISTANCE_METERS)) {
                        c = 3;
                        break;
                    }
                    c = 65535;
                    break;
                case -1690600859:
                    if (key.equals(DeviceSettingsPreferenceConst.PREF_CASIO_ALERT_CALL)) {
                        c = 17;
                        break;
                    }
                    c = 65535;
                    break;
                case -1610335399:
                    if (key.equals(DeviceSettingsPreferenceConst.PREF_FAKE_RING_DURATION)) {
                        c = '\f';
                        break;
                    }
                    c = 65535;
                    break;
                case -1469854633:
                    if (key.equals(DeviceSettingsPreferenceConst.PREF_FIND_PHONE)) {
                        c = CharUtils.f879CR;
                        break;
                    }
                    c = 65535;
                    break;
                case -1135451982:
                    if (key.equals(DeviceSettingsPreferenceConst.PREF_KEY_VIBRATION)) {
                        c = '\t';
                        break;
                    }
                    c = 65535;
                    break;
                case -971703746:
                    if (key.equals(ActivityUser.PREF_USER_HEIGHT_CM)) {
                        c = 5;
                        break;
                    }
                    c = 65535;
                    break;
                case -866825099:
                    if (key.equals(DeviceSettingsPreferenceConst.PREF_CASIO_ALERT_EMAIL)) {
                        c = 18;
                        break;
                    }
                    c = 65535;
                    break;
                case -857374743:
                    if (key.equals(DeviceSettingsPreferenceConst.PREF_CASIO_ALERT_OTHER)) {
                        c = 19;
                        break;
                    }
                    c = 65535;
                    break;
                case -524086473:
                    if (key.equals(ActivityUser.PREF_USER_ACTIVETIME_MINUTES)) {
                        c = 2;
                        break;
                    }
                    c = 65535;
                    break;
                case -232241662:
                    if (key.equals(DeviceSettingsPreferenceConst.PREF_OPERATING_SOUNDS)) {
                        c = 11;
                        break;
                    }
                    c = 65535;
                    break;
                case -229559411:
                    if (key.equals(DeviceSettingsPreferenceConst.PREF_PREVIEW_MESSAGE_IN_TITLE)) {
                        c = 15;
                        break;
                    }
                    c = 65535;
                    break;
                case 305136394:
                    if (key.equals("fitness_goal")) {
                        c = 1;
                        break;
                    }
                    c = 65535;
                    break;
                case 441478277:
                    if (key.equals(ActivityUser.PREF_USER_GENDER)) {
                        c = 4;
                        break;
                    }
                    c = 65535;
                    break;
                case 817931388:
                    if (key.equals(DeviceSettingsPreferenceConst.PREF_FIND_PHONE_DURATION)) {
                        c = 14;
                        break;
                    }
                    c = 65535;
                    break;
                case 874557316:
                    if (key.equals(ActivityUser.PREF_USER_DATE_OF_BIRTH)) {
                        c = 7;
                        break;
                    }
                    c = 65535;
                    break;
                case 1112448965:
                    if (key.equals(DeviceSettingsPreferenceConst.PREF_CASIO_ALERT_CALENDAR)) {
                        c = 16;
                        break;
                    }
                    c = 65535;
                    break;
                case 1332624644:
                    if (key.equals(DeviceSettingsPreferenceConst.PREF_TIMEFORMAT)) {
                        c = '\b';
                        break;
                    }
                    c = 65535;
                    break;
                case 1500205108:
                    if (key.equals(DeviceSettingsPreferenceConst.PREF_WEARLOCATION)) {
                        c = 0;
                        break;
                    }
                    c = 65535;
                    break;
                case 1672973511:
                    if (key.equals(DeviceSettingsPreferenceConst.PREF_AUTOLIGHT)) {
                        c = '\n';
                        break;
                    }
                    c = 65535;
                    break;
                case 1981250623:
                    if (key.equals(ActivityUser.PREF_USER_WEIGHT_KG)) {
                        c = 6;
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
                    new SetConfigurationOperation(this, CasioConstants.ConfigurationOption.OPTION_WRIST).perform();
                    return;
                case 1:
                    new SetConfigurationOperation(this, CasioConstants.ConfigurationOption.OPTION_STEP_GOAL).perform();
                    return;
                case 2:
                    new SetConfigurationOperation(this, CasioConstants.ConfigurationOption.OPTION_ACTIVITY_GOAL).perform();
                    return;
                case 3:
                    new SetConfigurationOperation(this, CasioConstants.ConfigurationOption.OPTION_DISTANCE_GOAL).perform();
                    return;
                case 4:
                    new SetConfigurationOperation(this, CasioConstants.ConfigurationOption.OPTION_GENDER).perform();
                    return;
                case 5:
                    new SetConfigurationOperation(this, CasioConstants.ConfigurationOption.OPTION_HEIGHT).perform();
                    return;
                case 6:
                    new SetConfigurationOperation(this, CasioConstants.ConfigurationOption.OPTION_WEIGHT).perform();
                    return;
                case 7:
                    new SetConfigurationOperation(this, CasioConstants.ConfigurationOption.OPTION_BIRTHDAY).perform();
                    return;
                case '\b':
                    new SetConfigurationOperation(this, CasioConstants.ConfigurationOption.OPTION_TIMEFORMAT).perform();
                    return;
                case '\t':
                    new SetConfigurationOperation(this, CasioConstants.ConfigurationOption.OPTION_KEY_VIBRATION).perform();
                    return;
                case '\n':
                    new SetConfigurationOperation(this, CasioConstants.ConfigurationOption.OPTION_AUTOLIGHT).perform();
                    return;
                case 11:
                    new SetConfigurationOperation(this, CasioConstants.ConfigurationOption.OPTION_OPERATING_SOUNDS).perform();
                    return;
                case '\f':
                case '\r':
                case 14:
                    return;
                case 15:
                case 16:
                case 17:
                case 18:
                case 19:
                case 20:
                    return;
                default:
                    return;
            }
        } catch (IOException e) {
            LOG.info("Error sending configuration change to watch");
        }
    }

    public void reconnectDelayed() {
        setAutoReconnect(true);
        this.mNeedsGetConfiguration = true;
        this.mReconnectHandler.postDelayed(new Runnable() { // from class: id.icapps.savera.service.devices.casio.gbx100.CasioGBX100DeviceSupport.4
            @Override // java.lang.Runnable
            public void run() {
                CasioGBX100DeviceSupport.this.connect();
            }
        }, 3000L);
    }
}
