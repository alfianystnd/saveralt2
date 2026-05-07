package id.icapps.savera.service.devices.colmi;

import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothGatt;
import android.bluetooth.BluetoothGattCharacteristic;
import android.content.Context;
import android.content.Intent;
import android.os.Handler;
import android.os.Looper;
import id.icapps.savera.C1661R;
import id.icapps.savera.GBApplication;
import id.icapps.savera.activities.SettingsActivity;
import id.icapps.savera.activities.devicesettings.DeviceSettingsPreferenceConst;
import id.icapps.savera.database.DBHandler;
import id.icapps.savera.database.DBHelper;
import id.icapps.savera.deviceevents.GBDeviceEventBatteryInfo;
import id.icapps.savera.deviceevents.GBDeviceEventVersionInfo;
import id.icapps.savera.devices.colmi.ColmiR0xConstants;
import id.icapps.savera.devices.colmi.ColmiR0xPacketHandler;
import id.icapps.savera.devices.colmi.samples.ColmiHeartRateSampleProvider;
import id.icapps.savera.devices.hplus.HPlusConstants;
import id.icapps.savera.devices.liveview.LiveviewConstants;
import id.icapps.savera.devices.pebble.PebbleIconID;
import id.icapps.savera.devices.zetime.ZeTimeConstants;
import id.icapps.savera.entities.ColmiHeartRateSample;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.ActivityUser;
import id.icapps.savera.model.BatteryState;
import id.icapps.savera.service.btle.AbstractBTLEDeviceSupport;
import id.icapps.savera.service.btle.BLETypeConversions;
import id.icapps.savera.service.btle.GattService;
import id.icapps.savera.service.btle.TransactionBuilder;
import id.icapps.savera.service.btle.actions.SetDeviceStateAction;
import id.icapps.savera.service.btle.profiles.IntentListener;
import id.icapps.savera.service.btle.profiles.deviceinfo.DeviceInfo;
import id.icapps.savera.service.btle.profiles.deviceinfo.DeviceInfoProfile;
import id.icapps.savera.util.C2505GB;
import id.icapps.savera.util.StringUtils;
import id.icapps.savera.util.preferences.DevicePrefs;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes9.dex */
public class ColmiR0xDeviceSupport extends AbstractBTLEDeviceSupport {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) ColmiR0xDeviceSupport.class);
    Runnable backgroundTask;
    Handler backgroundTasksHandler;
    private ByteBuffer bigDataPacket;
    private int bigDataPacketSize;
    private String cachedFirmwareVersion;
    private int daysAgo;
    private final DeviceInfoProfile<ColmiR0xDeviceSupport> deviceInfoProfile;
    private int packetsTotalNr;
    private Calendar syncingDay;

    public ColmiR0xDeviceSupport() {
        super(LOG);
        this.backgroundTasksHandler = new Handler(Looper.getMainLooper());
        this.cachedFirmwareVersion = null;
        addSupportedService(ColmiR0xConstants.CHARACTERISTIC_SERVICE_V1);
        addSupportedService(ColmiR0xConstants.CHARACTERISTIC_SERVICE_V2);
        addSupportedService(GattService.UUID_SERVICE_DEVICE_INFORMATION);
        IntentListener mListener = new IntentListener() { // from class: id.icapps.savera.service.devices.colmi.ColmiR0xDeviceSupport$$ExternalSyntheticLambda0
            @Override // id.icapps.savera.service.btle.profiles.IntentListener
            public final void notify(Intent intent) {
                ColmiR0xDeviceSupport.this.m607x98feefe5(intent);
            }
        };
        this.deviceInfoProfile = new DeviceInfoProfile<>(this);
        this.deviceInfoProfile.addListener(mListener);
        addSupportedProfile(this.deviceInfoProfile);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$new$0$id-icapps-savera-service-devices-colmi-ColmiR0xDeviceSupport */
    public /* synthetic */ void m607x98feefe5(Intent intent) {
        String action = intent.getAction();
        if (DeviceInfoProfile.ACTION_DEVICE_INFO.equals(action)) {
            handleDeviceInfo((DeviceInfo) intent.getParcelableExtra(DeviceInfoProfile.EXTRA_DEVICE_INFO));
        }
    }

    @Override // id.icapps.savera.service.btle.AbstractBTLEDeviceSupport, id.icapps.savera.service.DeviceSupport
    public void dispose() {
        if (this.backgroundTasksHandler != null) {
            this.backgroundTasksHandler.removeCallbacks(this.backgroundTask);
        }
        super.dispose();
    }

    @Override // id.icapps.savera.service.btle.AbstractBTLEDeviceSupport, id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.service.DeviceSupport
    public void setContext(GBDevice gbDevice, BluetoothAdapter btAdapter, Context context) {
        if (gbDevice.getFirmwareVersion() != null) {
            setCachedFirmwareVersion(gbDevice.getFirmwareVersion());
        }
        super.setContext(gbDevice, btAdapter, context);
    }

    public String getCachedFirmwareVersion() {
        return this.cachedFirmwareVersion;
    }

    public void setCachedFirmwareVersion(String version) {
        this.cachedFirmwareVersion = version;
    }

    private void handleDeviceInfo(DeviceInfo info) {
        LOG.debug("Device info: " + info);
        GBDeviceEventVersionInfo versionCmd = new GBDeviceEventVersionInfo();
        versionCmd.hwVersion = info.getHardwareRevision();
        versionCmd.fwVersion = info.getFirmwareRevision();
        handleGBDeviceEvent(versionCmd);
    }

    @Override // id.icapps.savera.service.DeviceSupport
    public boolean useAutoConnect() {
        return false;
    }

    @Override // id.icapps.savera.service.btle.AbstractBTLEDeviceSupport
    protected TransactionBuilder initializeDevice(TransactionBuilder builder) {
        builder.add(new SetDeviceStateAction(getDevice(), GBDevice.State.INITIALIZING, getContext()));
        if (getDevice().getFirmwareVersion() == null) {
            getDevice().setFirmwareVersion(getCachedFirmwareVersion() != null ? getCachedFirmwareVersion() : "N/A");
        }
        this.deviceInfoProfile.requestDeviceInfo(builder);
        builder.add(new SetDeviceStateAction(getDevice(), GBDevice.State.INITIALIZED, getContext()));
        builder.notify(getCharacteristic(ColmiR0xConstants.CHARACTERISTIC_NOTIFY_V1), true);
        builder.notify(getCharacteristic(ColmiR0xConstants.CHARACTERISTIC_NOTIFY_V2), true);
        this.backgroundTask = new Runnable() { // from class: id.icapps.savera.service.devices.colmi.ColmiR0xDeviceSupport.1
            @Override // java.lang.Runnable
            public void run() {
                ColmiR0xDeviceSupport.this.postConnectInitialization();
            }
        };
        this.backgroundTasksHandler.postDelayed(this.backgroundTask, 2000L);
        return builder;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void postConnectInitialization() {
        setPhoneName();
        setDateTime();
        setUserPreferences();
        requestBatteryInfo();
        requestSettingsFromRing();
    }

    @Override // id.icapps.savera.service.btle.AbstractBTLEDeviceSupport, id.icapps.savera.service.btle.GattCallback
    public boolean onCharacteristicChanged(BluetoothGatt gatt, BluetoothGattCharacteristic characteristic) {
        UUID characteristicUUID;
        int minutesInPreviousPackets;
        UUID characteristicUUID2;
        Throwable th;
        int i = 1;
        if (super.onCharacteristicChanged(gatt, characteristic)) {
            return true;
        }
        UUID characteristicUUID3 = characteristic.getUuid();
        byte[] value = characteristic.getValue();
        LOG.debug("Characteristic {} changed, value: {}", characteristicUUID3, StringUtils.bytesToHex(characteristic.getValue()));
        int i2 = 3;
        if (!characteristicUUID3.equals(ColmiR0xConstants.CHARACTERISTIC_NOTIFY_V1)) {
            characteristicUUID = characteristicUUID3;
        } else {
            byte b = 255;
            switch (value[0]) {
                case 1:
                    characteristicUUID = characteristicUUID3;
                    LOG.info("Received set date/time response: {}", StringUtils.bytesToHex(value));
                    break;
                case 3:
                    characteristicUUID = characteristicUUID3;
                    int levelResponse = value[1];
                    boolean charging = value[2] == 1;
                    LOG.info("Received battery level response: {}% (charging: {})", Integer.valueOf(levelResponse), Boolean.valueOf(charging));
                    GBDeviceEventBatteryInfo batteryEvent = new GBDeviceEventBatteryInfo();
                    batteryEvent.level = levelResponse;
                    batteryEvent.state = charging ? BatteryState.BATTERY_CHARGING : BatteryState.BATTERY_NORMAL;
                    evaluateGBDeviceEvent(batteryEvent);
                    break;
                case 4:
                    characteristicUUID = characteristicUUID3;
                    LOG.info("Received phone name response: {}", StringUtils.bytesToHex(value));
                    break;
                case 10:
                    characteristicUUID = characteristicUUID3;
                    LOG.info("Received user preferences response: {}", StringUtils.bytesToHex(value));
                    break;
                case 21:
                    LOG.info("Received HR history sync packet: {}", StringUtils.bytesToHex(value));
                    int hrPacketNr = value[1] & 255;
                    if (hrPacketNr == 255) {
                        LOG.info("Empty HR history, sync aborted");
                        getDevice().unsetBusyTask();
                        getDevice().sendDeviceUpdateIntent(getContext());
                        characteristicUUID = characteristicUUID3;
                    } else if (hrPacketNr == 0) {
                        this.packetsTotalNr = value[2];
                        LOG.info("HR history packet {} out of total {}", Integer.valueOf(hrPacketNr), Integer.valueOf(this.packetsTotalNr));
                        characteristicUUID = characteristicUUID3;
                    } else {
                        LOG.info("HR history packet {} out of total {} (data for {}:00-{}:00)", Integer.valueOf(hrPacketNr), Integer.valueOf(this.packetsTotalNr), Integer.valueOf(hrPacketNr - 1), Integer.valueOf(hrPacketNr));
                        Calendar sampleCal = (Calendar) this.syncingDay.clone();
                        int startValue = hrPacketNr == 1 ? 6 : 2;
                        if (hrPacketNr <= 1) {
                            minutesInPreviousPackets = 0;
                        } else {
                            int minutesInPreviousPackets2 = 45 + ((hrPacketNr - 2) * 13 * 5);
                            minutesInPreviousPackets = minutesInPreviousPackets2;
                        }
                        int i3 = startValue;
                        while (i3 < value.length - i) {
                            if (value[i3] == 0) {
                                characteristicUUID2 = characteristicUUID3;
                            } else {
                                int minuteOfDay = minutesInPreviousPackets + ((i3 - startValue) * 5);
                                sampleCal.set(11, minuteOfDay / 60);
                                sampleCal.set(12, minuteOfDay % 60);
                                Logger logger = LOG;
                                Integer valueOf = Integer.valueOf(i3);
                                Integer valueOf2 = Integer.valueOf(value[i3] & b);
                                Date time = sampleCal.getTime();
                                Object[] objArr = new Object[i2];
                                objArr[0] = valueOf;
                                objArr[i] = valueOf2;
                                objArr[2] = time;
                                logger.info("Value {} is {} bpm, time of day is {}", objArr);
                                try {
                                    DBHandler db = GBApplication.acquireDB();
                                    try {
                                        ColmiHeartRateSampleProvider sampleProvider = new ColmiHeartRateSampleProvider(getDevice(), db.getDaoSession());
                                        Long userId = DBHelper.getUser(db.getDaoSession()).getId();
                                        Long deviceId = DBHelper.getDevice(getDevice(), db.getDaoSession()).getId();
                                        ColmiHeartRateSample gbSample = new ColmiHeartRateSample();
                                        characteristicUUID2 = characteristicUUID3;
                                        try {
                                            gbSample.setDeviceId(deviceId.longValue());
                                            gbSample.setUserId(userId.longValue());
                                            gbSample.setTimestamp(sampleCal.getTimeInMillis());
                                            try {
                                                gbSample.setHeartRate(value[i3] & 255);
                                                sampleProvider.addSample((ColmiHeartRateSampleProvider) gbSample);
                                                if (db != null) {
                                                    try {
                                                        db.close();
                                                    } catch (Exception e) {
                                                        e = e;
                                                        LOG.error("Error acquiring database for recording heart rate samples", (Throwable) e);
                                                        i3++;
                                                        characteristicUUID3 = characteristicUUID2;
                                                        i = 1;
                                                        i2 = 3;
                                                        b = 255;
                                                    }
                                                }
                                            } catch (Throwable th2) {
                                                th = th2;
                                                th = th;
                                                if (db != null) {
                                                    try {
                                                        db.close();
                                                    } catch (Throwable th3) {
                                                        th.addSuppressed(th3);
                                                    }
                                                }
                                                throw th;
                                                break;
                                            }
                                        } catch (Throwable th4) {
                                            th = th4;
                                        }
                                    } catch (Throwable th5) {
                                        characteristicUUID2 = characteristicUUID3;
                                        th = th5;
                                    }
                                } catch (Exception e2) {
                                    e = e2;
                                    characteristicUUID2 = characteristicUUID3;
                                }
                            }
                            i3++;
                            characteristicUUID3 = characteristicUUID2;
                            i = 1;
                            i2 = 3;
                            b = 255;
                        }
                        characteristicUUID = characteristicUUID3;
                        if (hrPacketNr == this.packetsTotalNr - 1) {
                            getDevice().unsetBusyTask();
                            getDevice().sendDeviceUpdateIntent(getContext());
                        }
                    }
                    if (!getDevice().isBusy()) {
                        if (this.daysAgo < 7) {
                            this.daysAgo++;
                            fetchHistoryHR();
                            break;
                        } else {
                            fetchHistoryStress();
                            break;
                        }
                    }
                    break;
                case 22:
                    ColmiR0xPacketHandler.hrIntervalSettings(this, value);
                    characteristicUUID = characteristicUUID3;
                    break;
                case 33:
                    ColmiR0xPacketHandler.goalsSettings(value);
                    characteristicUUID = characteristicUUID3;
                    break;
                case 44:
                    ColmiR0xPacketHandler.spo2Settings(this, value);
                    characteristicUUID = characteristicUUID3;
                    break;
                case 47:
                    LOG.info("Received packet size indicator: {} bytes", Integer.valueOf(value[1] & 255));
                    characteristicUUID = characteristicUUID3;
                    break;
                case 54:
                    ColmiR0xPacketHandler.stressSettings(this, value);
                    characteristicUUID = characteristicUUID3;
                    break;
                case 55:
                    ColmiR0xPacketHandler.historicalStress(getDevice(), getContext(), value);
                    if (getDevice().isBusy()) {
                        characteristicUUID = characteristicUUID3;
                        break;
                    } else {
                        fetchHistorySpo2();
                        characteristicUUID = characteristicUUID3;
                        break;
                    }
                case 56:
                    ColmiR0xPacketHandler.hrvSettings(this, value);
                    characteristicUUID = characteristicUUID3;
                    break;
                case PebbleIconID.NO_EVENTS /* 57 */:
                    getDevice().setBusyTask(getContext().getString(C1661R.string.busy_task_fetch_hrv_data));
                    ColmiR0xPacketHandler.historicalHRV(getDevice(), getContext(), value, this.daysAgo);
                    if (getDevice().isBusy()) {
                        characteristicUUID = characteristicUUID3;
                        break;
                    } else if (this.daysAgo < 6) {
                        this.daysAgo++;
                        fetchHistoryHRV();
                        characteristicUUID = characteristicUUID3;
                        break;
                    } else {
                        fetchRecordedDataFinished();
                        characteristicUUID = characteristicUUID3;
                        break;
                    }
                case 67:
                    ColmiR0xPacketHandler.historicalActivity(getDevice(), getContext(), value);
                    if (getDevice().isBusy()) {
                        characteristicUUID = characteristicUUID3;
                        break;
                    } else if (this.daysAgo < 7) {
                        this.daysAgo++;
                        fetchHistoryActivity();
                        characteristicUUID = characteristicUUID3;
                        break;
                    } else {
                        this.daysAgo = 0;
                        fetchHistoryHR();
                        characteristicUUID = characteristicUUID3;
                        break;
                    }
                case 80:
                    LOG.info("Received find device response: {}", StringUtils.bytesToHex(value));
                    characteristicUUID = characteristicUUID3;
                    break;
                case 105:
                    ColmiR0xPacketHandler.liveHeartRate(getDevice(), getContext(), value);
                    characteristicUUID = characteristicUUID3;
                    break;
                case 115:
                    switch (value[1]) {
                        case 1:
                            LOG.info("Received notification from ring that new HR data is available to sync");
                            characteristicUUID = characteristicUUID3;
                            break;
                        case 3:
                            LOG.info("Received notification from ring that new SpO2 data is available to sync");
                            characteristicUUID = characteristicUUID3;
                            break;
                        case 4:
                            LOG.info("Received notification from ring that new steps data is available to sync");
                            characteristicUUID = characteristicUUID3;
                            break;
                        case 12:
                            int levelNotif = value[2];
                            LOG.info("Received battery level notification: {}%", Integer.valueOf(levelNotif));
                            GBDeviceEventBatteryInfo batteryNotifEvent = new GBDeviceEventBatteryInfo();
                            batteryNotifEvent.state = BatteryState.BATTERY_NORMAL;
                            batteryNotifEvent.level = levelNotif;
                            evaluateGBDeviceEvent(batteryNotifEvent);
                            characteristicUUID = characteristicUUID3;
                            break;
                        case 18:
                            ColmiR0xPacketHandler.liveActivity(value);
                            characteristicUUID = characteristicUUID3;
                            break;
                        default:
                            LOG.info("Received unrecognized notification: {}", StringUtils.bytesToHex(value));
                            characteristicUUID = characteristicUUID3;
                            break;
                    }
                default:
                    characteristicUUID = characteristicUUID3;
                    LOG.info("Received unrecognized packet: {}", StringUtils.bytesToHex(value));
                    break;
            }
        }
        if (!characteristicUUID.equals(ColmiR0xConstants.CHARACTERISTIC_NOTIFY_V2)) {
            return false;
        }
        if (this.bigDataPacket != null) {
            LOG.debug("Received {} bytes on big data characteristic while waiting for follow-up data", Integer.valueOf(value.length));
            this.bigDataPacket.rewind();
            ByteBuffer concatenated = ByteBuffer.allocate(this.bigDataPacket.limit() + value.length).put(this.bigDataPacket).put(value);
            this.bigDataPacket = concatenated;
            if (this.bigDataPacket.limit() < this.bigDataPacketSize + 6) {
                LOG.debug("Big data packet is not complete yet, got {} bytes while expecting {}+6. Waiting for more...", Integer.valueOf(this.bigDataPacket.limit()), Integer.valueOf(this.bigDataPacketSize));
                return true;
            }
            value = this.bigDataPacket.array();
            this.bigDataPacket = null;
            LOG.debug("Big data packet complete, got {} bytes while expecting {}+6", Integer.valueOf(value.length), Integer.valueOf(this.bigDataPacketSize));
        }
        switch (value[0]) {
            case -68:
                int packetLength = BLETypeConversions.toUint16(value[2], value[3]);
                if (value.length < packetLength + 6) {
                    LOG.debug("Big data packet is not complete yet, got {} bytes while expecting {}+6. Waiting for more...", Integer.valueOf(value.length), Integer.valueOf(packetLength));
                    this.bigDataPacketSize = packetLength;
                    this.bigDataPacket = ByteBuffer.wrap(value);
                    return true;
                }
                switch (value[1]) {
                    case 39:
                        ColmiR0xPacketHandler.historicalSleep(getDevice(), getContext(), value);
                        this.daysAgo = 0;
                        fetchHistoryHRV();
                        fetchRecordedDataFinished();
                        return true;
                    case 42:
                        ColmiR0xPacketHandler.historicalSpo2(getDevice(), value);
                        fetchHistorySleep();
                        return true;
                    default:
                        LOG.info("Received unrecognized big data packet: {}", StringUtils.bytesToHex(value));
                        return true;
                }
            default:
                LOG.info("Received unrecognized notify v2 packet: {}", StringUtils.bytesToHex(value));
                return true;
        }
    }

    private byte[] buildPacket(byte[] contents) {
        ByteBuffer buffer = ByteBuffer.allocate(16);
        if (contents.length <= 15) {
            buffer.put(contents);
            int checksum = 0;
            for (byte content : contents) {
                checksum = ((byte) (checksum + content)) & 255;
            }
            buffer.put(15, (byte) checksum);
        } else {
            LOG.warn("Packet content too long!");
        }
        return buffer.array();
    }

    private void sendWrite(String taskName, byte[] contents) {
        TransactionBuilder builder = new TransactionBuilder(taskName);
        BluetoothGattCharacteristic characteristic = getCharacteristic(ColmiR0xConstants.CHARACTERISTIC_WRITE);
        if (characteristic != null) {
            builder.write(characteristic, contents);
            builder.queue(getQueue());
        }
    }

    private void sendCommand(String taskName, byte[] contents) {
        TransactionBuilder builder = new TransactionBuilder(taskName);
        BluetoothGattCharacteristic characteristic = getCharacteristic(ColmiR0xConstants.CHARACTERISTIC_COMMAND);
        if (characteristic != null) {
            builder.write(characteristic, contents);
            builder.queue(getQueue());
        }
    }

    private void requestBatteryInfo() {
        byte[] batteryRequestPacket = buildPacket(new byte[]{3});
        LOG.info("Battery request sent: {}", StringUtils.bytesToHex(batteryRequestPacket));
        sendWrite("batteryRequest", batteryRequestPacket);
    }

    private void setPhoneName() {
        byte[] setPhoneNamePacket = buildPacket(new byte[]{4, 2, 10, 71, LiveviewConstants.MSG_GETSCREENMODE});
        LOG.info("Phone name sent: {}", StringUtils.bytesToHex(setPhoneNamePacket));
        sendWrite("phoneNameRequest", setPhoneNamePacket);
    }

    private void setDateTime() {
        Calendar now = GregorianCalendar.getInstance();
        byte[] setDateTimePacket = buildPacket(new byte[]{1, Byte.parseByte(String.valueOf(now.get(1) % ActivityUser.defaultUserCaloriesBurntGoal), 16), Byte.parseByte(String.valueOf(now.get(2) + 1), 16), Byte.parseByte(String.valueOf(now.get(5)), 16), Byte.parseByte(String.valueOf(now.get(11)), 16), Byte.parseByte(String.valueOf(now.get(12)), 16), Byte.parseByte(String.valueOf(now.get(13)), 16)});
        LOG.info("Set date/time request sent: {}", StringUtils.bytesToHex(setDateTimePacket));
        sendWrite("dateTimeRequest", setDateTimePacket);
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSetTime() {
        setDateTime();
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    @Override // id.icapps.savera.service.btle.AbstractBTLEDeviceSupport, id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSendConfiguration(String str) {
        char c;
        DevicePrefs devicePrefs = getDevicePrefs();
        switch (str.hashCode()) {
            case -2048858662:
                if (str.equals(DeviceSettingsPreferenceConst.PREF_HEARTRATE_STRESS_MONITORING)) {
                    c = 2;
                    break;
                }
                c = 65535;
                break;
            case -820369390:
                if (str.equals(SettingsActivity.PREF_MEASUREMENT_SYSTEM)) {
                    c = 0;
                    break;
                }
                c = 65535;
                break;
            case -641959158:
                if (str.equals(DeviceSettingsPreferenceConst.PREF_SPO2_ALL_DAY_MONITORING)) {
                    c = 1;
                    break;
                }
                c = 65535;
                break;
            case -482686050:
                if (str.equals(DeviceSettingsPreferenceConst.PREF_HRV_ALL_DAY_MONITORING)) {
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
                setUserPreferences();
                return;
            case 1:
                byte[] buildPacket = buildPacket(new byte[]{44, 2, devicePrefs.getBoolean(DeviceSettingsPreferenceConst.PREF_SPO2_ALL_DAY_MONITORING, false) ? (byte) 1 : (byte) 0});
                LOG.info("SpO2 preference request sent: {}", StringUtils.bytesToHex(buildPacket));
                sendWrite("spo2PreferenceRequest", buildPacket);
                return;
            case 2:
                byte[] buildPacket2 = buildPacket(new byte[]{54, 2, devicePrefs.getBoolean(DeviceSettingsPreferenceConst.PREF_HEARTRATE_STRESS_MONITORING, false) ? (byte) 1 : (byte) 0});
                LOG.info("Stress preference request sent: {}", StringUtils.bytesToHex(buildPacket2));
                sendWrite("stressPreferenceRequest", buildPacket2);
                return;
            case 3:
                byte[] buildPacket3 = buildPacket(new byte[]{56, 2, devicePrefs.getBoolean(DeviceSettingsPreferenceConst.PREF_HRV_ALL_DAY_MONITORING, false) ? (byte) 1 : (byte) 0});
                LOG.info("HRV preference request sent: {}", StringUtils.bytesToHex(buildPacket3));
                sendWrite("hrvPreferenceRequest", buildPacket3);
                return;
            default:
                return;
        }
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSetHeartRateMeasurementInterval(int seconds) {
        long hrIntervalMins = Math.min(Math.round((seconds / 60.0d) / 5.0d) * 5, 60L);
        byte[] hrIntervalPacket = buildPacket(new byte[]{22, 2, hrIntervalMins > 0 ? (byte) 1 : (byte) 2, (byte) hrIntervalMins});
        LOG.info("HR interval preference request sent: {}", StringUtils.bytesToHex(hrIntervalPacket));
        sendWrite("hrIntervalPreferenceRequest", hrIntervalPacket);
    }

    private void setUserPreferences() {
        byte b;
        DevicePrefs devicePrefs = getDevicePrefs();
        ActivityUser activityUser = new ActivityUser();
        String string = devicePrefs.getString(SettingsActivity.PREF_MEASUREMENT_SYSTEM, "metric");
        switch (activityUser.getGender()) {
            case 0:
                b = 1;
                break;
            case 1:
                b = 0;
                break;
            default:
                b = 2;
                break;
        }
        byte[] buildPacket = buildPacket(new byte[]{10, 2, 0, (byte) (!"metric".equals(string) ? 1 : 0), b, (byte) activityUser.getAge(), (byte) activityUser.getHeightCm(), (byte) activityUser.getWeightKg(), 0, 0, 0});
        LOG.info("User preferences request sent: {}", StringUtils.bytesToHex(buildPacket));
        sendWrite("userPreferenceRequest", buildPacket);
    }

    private void requestSettingsFromRing() {
        byte[] request = buildPacket(new byte[]{22, 1});
        LOG.info("Request HR measurement interval from ring: {}", StringUtils.bytesToHex(request));
        sendWrite("hrIntervalRequest", request);
        byte[] request2 = buildPacket(new byte[]{54, 1});
        LOG.info("Request stress measurement setting from ring: {}", StringUtils.bytesToHex(request2));
        sendWrite("stressSettingRequest", request2);
        byte[] request3 = buildPacket(new byte[]{44, 1});
        LOG.info("Request SpO2 measurement setting from ring: {}", StringUtils.bytesToHex(request3));
        sendWrite("spo2SettingRequest", request3);
        byte[] request4 = buildPacket(new byte[]{56, 1});
        LOG.info("Request HRV measurement setting from ring: {}", StringUtils.bytesToHex(request4));
        sendWrite("hrvSettingRequest", request4);
        byte[] request5 = buildPacket(new byte[]{33, 1});
        LOG.info("Request goals from ring: {}", StringUtils.bytesToHex(request5));
        sendWrite("goalsSettingRequest", request5);
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onPowerOff() {
        byte[] poweroffPacket = buildPacket(new byte[]{8, 1});
        LOG.info("Poweroff request sent: {}", StringUtils.bytesToHex(poweroffPacket));
        sendWrite("poweroffRequest", poweroffPacket);
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onReset(int flags) {
        if ((flags & 2) != 0) {
            byte[] resetPacket = buildPacket(new byte[]{-1, 102, 102});
            LOG.info("Factory reset request sent: {}", StringUtils.bytesToHex(resetPacket));
            sendWrite("resetRequest", resetPacket);
        }
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onFindDevice(boolean start) {
        if (start) {
            byte[] findDevicePacket = buildPacket(new byte[]{80, ZeTimeConstants.CMD_DELETE_SLEEP_DATA, -86});
            LOG.info("Find device request sent: {}", StringUtils.bytesToHex(findDevicePacket));
            sendWrite("findDeviceRequest", findDevicePacket);
        }
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onHeartRateTest() {
        byte[] measureHeartRatePacket = buildPacket(new byte[]{ColmiR0xConstants.CMD_MANUAL_HEART_RATE, 1});
        LOG.info("Measure HR request sent: {}", StringUtils.bytesToHex(measureHeartRatePacket));
        sendWrite("measureHRRequest", measureHeartRatePacket);
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onFetchRecordedData(int dataTypes) {
        C2505GB.updateTransferNotification(getContext().getString(C1661R.string.busy_task_fetch_activity_data), "", true, 0, getContext());
        this.daysAgo = 0;
        fetchHistoryActivity();
    }

    private void fetchRecordedDataFinished() {
        C2505GB.updateTransferNotification(null, "", false, 100, getContext());
        LOG.info("Sync finished!");
        getDevice().unsetBusyTask();
        getDevice().sendDeviceUpdateIntent(getContext());
        C2505GB.signalActivityDataFinish(getDevice());
    }

    private void fetchHistoryActivity() {
        getDevice().setBusyTask(getContext().getString(C1661R.string.busy_task_fetch_activity_data));
        getDevice().sendDeviceUpdateIntent(getContext());
        this.syncingDay = Calendar.getInstance();
        this.syncingDay.add(5, 0 - this.daysAgo);
        this.syncingDay.set(11, 0);
        this.syncingDay.set(12, 0);
        this.syncingDay.set(13, 0);
        this.syncingDay.set(14, 0);
        byte[] activityHistoryRequest = buildPacket(new byte[]{67, (byte) this.daysAgo, 15, 0, HPlusConstants.CMD_SET_WEATHER_STATE, 1});
        LOG.info("Fetch historical activity data request sent: {}", StringUtils.bytesToHex(activityHistoryRequest));
        sendWrite("activityHistoryRequest", activityHistoryRequest);
    }

    private void fetchHistoryHR() {
        getDevice().setBusyTask(getContext().getString(C1661R.string.busy_task_fetch_hr_data));
        getDevice().sendDeviceUpdateIntent(getContext());
        this.syncingDay = Calendar.getInstance();
        if (this.daysAgo != 0) {
            this.syncingDay.add(5, 0 - this.daysAgo);
            this.syncingDay.set(11, 0);
            this.syncingDay.set(12, 0);
        }
        this.syncingDay.set(13, 0);
        this.syncingDay.set(14, 0);
        ByteBuffer hrHistoryRequestBB = ByteBuffer.allocate(5);
        hrHistoryRequestBB.order(ByteOrder.LITTLE_ENDIAN);
        hrHistoryRequestBB.put(0, (byte) 21);
        hrHistoryRequestBB.putInt(1, (int) (this.syncingDay.getTimeInMillis() / 1000));
        byte[] hrHistoryRequest = buildPacket(hrHistoryRequestBB.array());
        LOG.info("Fetch historical HR data request sent ({}): {}", this.syncingDay.getTime(), StringUtils.bytesToHex(hrHistoryRequest));
        sendWrite("hrHistoryRequest", hrHistoryRequest);
    }

    private void fetchHistoryStress() {
        getDevice().setBusyTask(getContext().getString(C1661R.string.busy_task_fetch_stress_data));
        getDevice().sendDeviceUpdateIntent(getContext());
        this.syncingDay = Calendar.getInstance();
        byte[] stressHistoryRequest = buildPacket(new byte[]{55});
        LOG.info("Fetch historical stress data request sent: {}", StringUtils.bytesToHex(stressHistoryRequest));
        sendWrite("stressHistoryRequest", stressHistoryRequest);
    }

    private void fetchHistorySpo2() {
        getDevice().setBusyTask(getContext().getString(C1661R.string.busy_task_fetch_spo2_data));
        getDevice().sendDeviceUpdateIntent(getContext());
        byte[] spo2HistoryRequest = {ColmiR0xConstants.CMD_BIG_DATA_V2, 42, 1, 0, -1, 0, -1};
        LOG.info("Fetch historical SpO2 data request sent: {}", StringUtils.bytesToHex(spo2HistoryRequest));
        sendCommand("spo2HistoryRequest", spo2HistoryRequest);
    }

    private void fetchHistorySleep() {
        getDevice().setBusyTask(getContext().getString(C1661R.string.busy_task_fetch_sleep_data));
        getDevice().sendDeviceUpdateIntent(getContext());
        byte[] sleepHistoryRequest = {ColmiR0xConstants.CMD_BIG_DATA_V2, 39, 1, 0, -1, 0, -1};
        LOG.info("Fetch historical sleep data request sent: {}", StringUtils.bytesToHex(sleepHistoryRequest));
        sendCommand("sleepHistoryRequest", sleepHistoryRequest);
    }

    private void fetchHistoryHRV() {
        getDevice().sendDeviceUpdateIntent(getContext());
        this.syncingDay = Calendar.getInstance();
        if (this.daysAgo != 0) {
            this.syncingDay.add(5, 0 - this.daysAgo);
            this.syncingDay.set(11, 0);
            this.syncingDay.set(12, 0);
        }
        this.syncingDay.set(13, 0);
        this.syncingDay.set(14, 0);
        ByteBuffer hrvHistoryRequestBB = ByteBuffer.allocate(5);
        hrvHistoryRequestBB.order(ByteOrder.LITTLE_ENDIAN);
        hrvHistoryRequestBB.put(0, (byte) 57);
        hrvHistoryRequestBB.putInt(1, this.daysAgo);
        byte[] hrvHistoryRequest = buildPacket(hrvHistoryRequestBB.array());
        LOG.info("Fetch historical HRV data request sent ({}): {}", this.syncingDay.getTime(), StringUtils.bytesToHex(hrvHistoryRequest));
        sendWrite("hrvHistoryRequest", hrvHistoryRequest);
    }
}
