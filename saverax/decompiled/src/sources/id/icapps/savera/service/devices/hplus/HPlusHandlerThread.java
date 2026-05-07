package id.icapps.savera.service.devices.hplus;

import android.content.Context;
import android.content.Intent;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import id.icapps.savera.GBApplication;
import id.icapps.savera.GBException;
import id.icapps.savera.database.DBHandler;
import id.icapps.savera.database.DBHelper;
import id.icapps.savera.devices.hplus.HPlusConstants;
import id.icapps.savera.devices.hplus.HPlusHealthSampleProvider;
import id.icapps.savera.entities.DaoSession;
import id.icapps.savera.entities.HPlusHealthActivityOverlay;
import id.icapps.savera.entities.HPlusHealthActivityOverlayDao;
import id.icapps.savera.entities.HPlusHealthActivitySample;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.ActivityKind;
import id.icapps.savera.model.DeviceService;
import id.icapps.savera.service.btle.TransactionBuilder;
import id.icapps.savera.service.devices.casio.Casio2C2DSupport;
import id.icapps.savera.service.devices.hplus.HPlusDataRecord;
import id.icapps.savera.service.serial.GBDeviceIoThread;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Comparator;
import java.util.GregorianCalendar;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* JADX INFO: Access modifiers changed from: package-private */
/* loaded from: classes15.dex */
public class HPlusHandlerThread extends GBDeviceIoThread {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) HPlusHandlerThread.class);
    private int CURRENT_DAY_SYNC_PERIOD;
    private int CURRENT_DAY_SYNC_RETRY_PERIOD;
    private int DAY_SUMMARY_SYNC_PERIOD;
    private int DAY_SUMMARY_SYNC_RETRY_PERIOD;
    private int HELLO_PERIOD;
    private int SLEEP_SYNC_PERIOD;
    private int SLEEP_SYNC_RETRY_PERIOD;
    private HPlusDataRecordDaySlot mCurrentDaySlot;
    List<HPlusDataRecordDaySlot> mDaySlotRecords;
    private Calendar mGetDaySlotsTime;
    private Calendar mGetDaySummaryTime;
    private Calendar mGetSleepTime;
    private HPlusSupport mHPlusSupport;
    private Calendar mHelloTime;
    private Calendar mLastSleepDayReceived;
    private int mLastSlotReceived;
    private int mLastSlotRequested;
    private boolean mQuit;
    private boolean mSlotsInitialSync;
    private HPlusDataRecordRealtime prevRealTimeRecord;
    private final Object waitObject;

    public HPlusHandlerThread(GBDevice gbDevice, Context context, HPlusSupport hplusSupport) {
        super(gbDevice, context);
        this.waitObject = new Object();
        this.mDaySlotRecords = new ArrayList();
        this.CURRENT_DAY_SYNC_PERIOD = 31536000;
        this.CURRENT_DAY_SYNC_RETRY_PERIOD = 10;
        this.SLEEP_SYNC_PERIOD = 43200;
        this.SLEEP_SYNC_RETRY_PERIOD = 30;
        this.DAY_SUMMARY_SYNC_PERIOD = 86400;
        this.DAY_SUMMARY_SYNC_RETRY_PERIOD = 30;
        this.HELLO_PERIOD = 120;
        this.mQuit = false;
        this.mLastSlotReceived = -1;
        this.mLastSlotRequested = 0;
        this.mLastSleepDayReceived = GregorianCalendar.getInstance();
        this.mGetDaySlotsTime = GregorianCalendar.getInstance();
        this.mGetSleepTime = GregorianCalendar.getInstance();
        this.mGetDaySummaryTime = GregorianCalendar.getInstance();
        this.mHelloTime = GregorianCalendar.getInstance();
        this.mSlotsInitialSync = true;
        this.prevRealTimeRecord = null;
        this.mCurrentDaySlot = null;
        LOG.info("Initializing HPlus Handler Thread");
        this.mQuit = false;
        this.mHPlusSupport = hplusSupport;
    }

    @Override // id.icapps.savera.service.serial.GBDeviceIoThread, java.lang.Thread, java.lang.Runnable
    public void run() {
        this.mQuit = false;
        sync();
        long waitTime = 0;
        while (!this.mQuit) {
            if (waitTime > 0) {
                synchronized (this.waitObject) {
                    try {
                        this.waitObject.wait(waitTime);
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                    }
                }
            }
            if (!this.mQuit) {
                if (this.gbDevice.getState() == GBDevice.State.NOT_CONNECTED) {
                    quit();
                }
                Calendar now = GregorianCalendar.getInstance();
                if (now.compareTo(this.mGetDaySlotsTime) > 0) {
                    requestNextDaySlots();
                }
                if (now.compareTo(this.mGetSleepTime) > 0) {
                    requestNextSleepData();
                }
                if (now.compareTo(this.mGetDaySummaryTime) > 0) {
                    requestDaySummaryData();
                }
                if (now.compareTo(this.mHelloTime) > 0) {
                    sendHello();
                }
                waitTime = Math.min(this.mGetDaySummaryTime.getTimeInMillis(), Math.min(this.mGetDaySlotsTime.getTimeInMillis(), Math.min(this.mHelloTime.getTimeInMillis(), this.mGetSleepTime.getTimeInMillis()))) - GregorianCalendar.getInstance().getTimeInMillis();
            } else {
                return;
            }
        }
    }

    @Override // id.icapps.savera.service.serial.GBDeviceIoThread
    public void quit() {
        LOG.info("HPlus: Quit Handler Thread");
        this.mQuit = true;
        synchronized (this.waitObject) {
            this.waitObject.notify();
        }
    }

    public void sync() {
        LOG.info("HPlus: Starting data synchronization");
        this.mGetSleepTime.setTimeInMillis(0L);
        this.mGetDaySlotsTime.setTimeInMillis(0L);
        this.mGetDaySummaryTime.setTimeInMillis(0L);
        this.mLastSleepDayReceived.setTimeInMillis(0L);
        this.mHelloTime = GregorianCalendar.getInstance();
        this.mHelloTime.add(13, this.HELLO_PERIOD);
        this.mSlotsInitialSync = true;
        this.mLastSlotReceived = -1;
        this.mLastSlotRequested = 0;
        this.mCurrentDaySlot = null;
        this.mDaySlotRecords.clear();
        try {
            if (!this.mHPlusSupport.isConnected()) {
                this.mHPlusSupport.connect();
            }
            TransactionBuilder builder = new TransactionBuilder("startSyncDayStats");
            builder.write(this.mHPlusSupport.ctrlCharacteristic, new byte[]{36});
            builder.write(this.mHPlusSupport.ctrlCharacteristic, new byte[]{23});
            builder.write(this.mHPlusSupport.ctrlCharacteristic, new byte[]{22});
            this.mHPlusSupport.performConnected(builder.getTransaction());
        } catch (Exception e) {
            LOG.warn("HPlus: Synchronization exception: " + e);
        }
        synchronized (this.waitObject) {
            this.waitObject.notify();
        }
    }

    public void sendHello() {
        try {
            TransactionBuilder builder = new TransactionBuilder("hello");
            builder.write(this.mHPlusSupport.ctrlCharacteristic, HPlusConstants.CMD_ACTION_HELLO);
            this.mHPlusSupport.performConnected(builder.getTransaction());
        } catch (Exception e) {
        }
        this.mHelloTime = GregorianCalendar.getInstance();
        this.mHelloTime.add(13, this.HELLO_PERIOD);
        synchronized (this.waitObject) {
            this.waitObject.notify();
        }
    }

    public boolean processIncomingDaySlotData(byte[] data, int age) {
        try {
            try {
                HPlusDataRecordDaySlot record = new HPlusDataRecordDaySlot(data, age);
                Calendar now = GregorianCalendar.getInstance();
                byte b = 10;
                int nowSlot = (now.get(12) / 10) + (now.get(11) * 6);
                if (record.slot == nowSlot) {
                    if (this.mCurrentDaySlot != null && this.mCurrentDaySlot != record) {
                        this.mCurrentDaySlot.accumulate(record);
                        this.mDaySlotRecords.add(this.mCurrentDaySlot);
                        this.mCurrentDaySlot = null;
                    } else {
                        this.mCurrentDaySlot = record;
                        if (!this.mSlotsInitialSync) {
                            return true;
                        }
                    }
                }
                if (!this.mSlotsInitialSync) {
                    this.mGetDaySlotsTime = GregorianCalendar.getInstance();
                    this.mGetDaySlotsTime.add(5, 1);
                } else {
                    if (record.slot > nowSlot) {
                        record.timestamp -= 86400;
                    }
                    if (record.slot == this.mLastSlotReceived + 1) {
                        this.mLastSlotReceived = record.slot;
                    }
                    if (record.slot != nowSlot) {
                        this.mDaySlotRecords.add(record);
                    }
                    if (record.slot == this.mLastSlotRequested) {
                        this.mGetDaySlotsTime.clear();
                        synchronized (this.waitObject) {
                            this.waitObject.notify();
                        }
                    }
                    if (record.slot != 143) {
                        return true;
                    }
                }
                if (this.mDaySlotRecords.size() > 0) {
                    Collections.sort(this.mDaySlotRecords, new Comparator<HPlusDataRecordDaySlot>() { // from class: id.icapps.savera.service.devices.hplus.HPlusHandlerThread.1
                        @Override // java.util.Comparator
                        public int compare(HPlusDataRecordDaySlot one, HPlusDataRecordDaySlot other) {
                            return one.timestamp - other.timestamp;
                        }
                    });
                    List<Integer> notWornSlots = new ArrayList<>();
                    try {
                        DBHandler dbHandler = GBApplication.acquireDB();
                        try {
                            HPlusHealthSampleProvider provider = new HPlusHealthSampleProvider(getDevice(), dbHandler.getDaoSession());
                            List<HPlusHealthActivitySample> samples = new ArrayList<>();
                            for (HPlusDataRecordDaySlot storedRecord : this.mDaySlotRecords) {
                                if (storedRecord.isValid()) {
                                    HPlusHealthActivitySample sample = createSample(dbHandler, storedRecord.timestamp);
                                    sample.setRawHPlusHealthData(storedRecord.getRawData());
                                    sample.setSteps(storedRecord.steps);
                                    sample.setRawIntensity(storedRecord.intensity);
                                    sample.setHeartRate(storedRecord.heartRate);
                                    sample.setRawKind(storedRecord.type);
                                    sample.setProvider(provider);
                                    samples.add(sample);
                                    if (this.mHPlusSupport.getAllDayHR() == b && storedRecord.heartRate == -1 && storedRecord.steps <= 0) {
                                        notWornSlots.add(Integer.valueOf(sample.getTimestamp()));
                                        notWornSlots.add(Integer.valueOf(sample.getTimestamp() + 600));
                                    }
                                    b = 10;
                                }
                            }
                            provider.getSampleDao().insertOrReplaceInTx(samples);
                            this.mDaySlotRecords.clear();
                            if (notWornSlots.size() > 0) {
                                DaoSession session = dbHandler.getDaoSession();
                                Long userId = DBHelper.getUser(session).getId();
                                Long deviceId = DBHelper.getDevice(getDevice(), session).getId();
                                HPlusHealthActivityOverlayDao overlayDao = session.getHPlusHealthActivityOverlayDao();
                                ArrayList arrayList = new ArrayList();
                                int firstSlotTimestamp = notWornSlots.get(0).intValue();
                                int lastSlotTimestamp = notWornSlots.get(0).intValue();
                                for (Integer timestamp : notWornSlots) {
                                    HPlusHealthSampleProvider provider2 = provider;
                                    if (timestamp.intValue() - lastSlotTimestamp > 600) {
                                        arrayList.add(new HPlusHealthActivityOverlay(firstSlotTimestamp, lastSlotTimestamp, ActivityKind.NOT_WORN.getCode(), deviceId.longValue(), userId.longValue(), null));
                                        firstSlotTimestamp = timestamp.intValue();
                                    }
                                    lastSlotTimestamp = timestamp.intValue();
                                    provider = provider2;
                                }
                                int firstSlotTimestamp2 = firstSlotTimestamp;
                                if (firstSlotTimestamp2 != lastSlotTimestamp) {
                                    arrayList.add(new HPlusHealthActivityOverlay(firstSlotTimestamp2, lastSlotTimestamp, ActivityKind.NOT_WORN.getCode(), deviceId.longValue(), userId.longValue(), null));
                                }
                                overlayDao.insertOrReplaceInTx(arrayList);
                            }
                            if (dbHandler != null) {
                                dbHandler.close();
                                return true;
                            }
                            return true;
                        } finally {
                        }
                    } catch (GBException ex) {
                        LOG.info(ex.getMessage());
                        return true;
                    } catch (Exception ex2) {
                        LOG.info(ex2.getMessage());
                        return true;
                    }
                } else {
                    return true;
                }
            } catch (IllegalArgumentException e) {
                e = e;
                LOG.info(e.getMessage());
                return false;
            }
        } catch (IllegalArgumentException e2) {
            e = e2;
        }
    }

    public boolean processIncomingSleepData(byte[] data) {
        try {
            HPlusDataRecordSleep record = new HPlusDataRecordSleep(data);
            this.mLastSleepDayReceived.setTimeInMillis(record.bedTimeStart * 1000);
            try {
                DBHandler dbHandler = GBApplication.acquireDB();
                try {
                    DaoSession session = dbHandler.getDaoSession();
                    Long userId = DBHelper.getUser(session).getId();
                    Long deviceId = DBHelper.getDevice(getDevice(), session).getId();
                    HPlusHealthActivityOverlayDao overlayDao = session.getHPlusHealthActivityOverlayDao();
                    HPlusHealthSampleProvider provider = new HPlusHealthSampleProvider(getDevice(), dbHandler.getDaoSession());
                    ArrayList arrayList = new ArrayList();
                    List<HPlusDataRecord.RecordInterval> intervals = record.getIntervals();
                    for (HPlusDataRecord.RecordInterval interval : intervals) {
                        arrayList.add(new HPlusHealthActivityOverlay(interval.timestampFrom, interval.timestampTo, interval.activityKind.getCode(), deviceId.longValue(), userId.longValue(), null));
                        session = session;
                    }
                    overlayDao.insertOrReplaceInTx(arrayList);
                    HPlusHealthActivitySample sample = createSample(dbHandler, record.timestamp);
                    sample.setRawHPlusHealthData(record.getRawData());
                    sample.setRawKind(record.activityKindRaw);
                    sample.setProvider(provider);
                    provider.addGBActivitySample(sample);
                    if (dbHandler != null) {
                        dbHandler.close();
                    }
                } finally {
                }
            } catch (Exception ex) {
                LOG.info(ex.getMessage());
            }
            this.mGetSleepTime = GregorianCalendar.getInstance();
            this.mGetSleepTime.add(13, this.SLEEP_SYNC_PERIOD);
            return true;
        } catch (IllegalArgumentException e) {
            LOG.info(e.getMessage());
            return false;
        }
    }

    public boolean processRealtimeStats(byte[] data, int age) {
        try {
            HPlusDataRecordRealtime record = new HPlusDataRecordRealtime(data, age);
            if (this.prevRealTimeRecord != null && record.same(this.prevRealTimeRecord)) {
                return true;
            }
            this.prevRealTimeRecord = record;
            getDevice().setBatteryLevel(record.battery);
            try {
                DBHandler dbHandler = GBApplication.acquireDB();
                try {
                    HPlusHealthSampleProvider provider = new HPlusHealthSampleProvider(getDevice(), dbHandler.getDaoSession());
                    HPlusHealthActivitySample sample = createSample(dbHandler, record.timestamp);
                    sample.setRawKind(record.type);
                    sample.setRawIntensity(record.intensity);
                    sample.setHeartRate(record.heartRate);
                    sample.setDistance(Integer.valueOf(record.distance));
                    sample.setCalories(Integer.valueOf(record.calories));
                    sample.setSteps(record.steps);
                    sample.setRawHPlusHealthData(record.getRawData());
                    sample.setProvider(provider);
                    provider.addGBActivitySample(sample);
                    sample.setSteps(sample.getSteps() - this.prevRealTimeRecord.steps);
                    Intent intent = new Intent(DeviceService.ACTION_REALTIME_SAMPLES).putExtra(GBDevice.EXTRA_DEVICE, getDevice()).putExtra(DeviceService.EXTRA_REALTIME_SAMPLE, sample).putExtra("timestamp", System.currentTimeMillis());
                    LocalBroadcastManager.getInstance(getContext()).sendBroadcast(intent);
                    if (dbHandler != null) {
                        dbHandler.close();
                    }
                } catch (Throwable th) {
                    if (dbHandler != null) {
                        try {
                            dbHandler.close();
                        } catch (Throwable th2) {
                            th.addSuppressed(th2);
                        }
                    }
                    throw th;
                }
            } catch (GBException ex) {
                LOG.info(ex.getMessage());
            } catch (Exception ex2) {
                LOG.info(ex2.getMessage());
            }
            return true;
        } catch (IllegalArgumentException e) {
            LOG.info(e.getMessage());
            return false;
        }
    }

    public boolean processDaySummary(byte[] data) {
        try {
            HPlusDataRecordDaySummary record = new HPlusDataRecordDaySummary(data);
            try {
                DBHandler dbHandler = GBApplication.acquireDB();
                try {
                    HPlusHealthSampleProvider provider = new HPlusHealthSampleProvider(getDevice(), dbHandler.getDaoSession());
                    HPlusHealthActivitySample sample = createSample(dbHandler, record.timestamp);
                    sample.setRawKind(record.type);
                    sample.setSteps(record.steps);
                    sample.setDistance(Integer.valueOf(record.distance));
                    sample.setCalories(Integer.valueOf(record.calories));
                    sample.setDistance(Integer.valueOf(record.distance));
                    sample.setHeartRate((record.maxHeartRate - record.minHeartRate) / 2);
                    sample.setRawHPlusHealthData(record.getRawData());
                    sample.setProvider(provider);
                    provider.addGBActivitySample(sample);
                    if (dbHandler != null) {
                        dbHandler.close();
                    }
                } finally {
                }
            } catch (GBException ex) {
                LOG.info(ex.getMessage());
            } catch (Exception ex2) {
                LOG.info(ex2.getMessage());
            }
            this.mGetDaySummaryTime = GregorianCalendar.getInstance();
            this.mGetDaySummaryTime.add(13, this.DAY_SUMMARY_SYNC_PERIOD);
            return true;
        } catch (IllegalArgumentException e) {
            LOG.info(e.getMessage());
            return false;
        }
    }

    public boolean processVersion(byte[] data) {
        int major;
        int minor;
        LOG.info("Process Version Data: : '" + new String(data) + "'");
        if (data.length >= 11) {
            major = data[10] & 255;
            minor = data[9] & 255;
            int hwMajor = data[2] & 255;
            int hwMinor = data[1] & 255;
            getDevice().setFirmwareVersion2(hwMajor + "." + hwMinor);
            this.mHPlusSupport.setUnicodeSupport(data[3] != 0);
        } else {
            int major2 = data[2];
            major = major2 & 255;
            minor = data[1] & 255;
        }
        getDevice().setFirmwareVersion(major + "." + minor);
        getDevice().sendDeviceUpdateIntent(getContext());
        return true;
    }

    private void requestNextSleepData() {
        try {
            TransactionBuilder builder = new TransactionBuilder("requestSleepStats");
            builder.write(this.mHPlusSupport.ctrlCharacteristic, new byte[]{25});
            this.mHPlusSupport.performConnected(builder.getTransaction());
        } catch (Exception e) {
        }
        this.mGetSleepTime = GregorianCalendar.getInstance();
        this.mGetSleepTime.add(13, this.SLEEP_SYNC_RETRY_PERIOD);
    }

    private void requestNextDaySlots() {
        Calendar now = GregorianCalendar.getInstance();
        int i = (now.get(11) * 6) + (now.get(12) / 10);
        this.mGetDaySlotsTime = now;
        if (this.mSlotsInitialSync) {
            if (this.mLastSlotReceived == 143) {
                this.mSlotsInitialSync = false;
                this.mGetDaySlotsTime.set(13, this.CURRENT_DAY_SYNC_PERIOD);
                this.mLastSlotReceived = -1;
                this.mLastSlotRequested = this.mLastSlotReceived + 1;
                return;
            }
            this.mGetDaySlotsTime.add(13, this.CURRENT_DAY_SYNC_RETRY_PERIOD);
            if (this.mLastSlotReceived == 143) {
                this.mLastSlotReceived = -1;
            }
            byte hour = (byte) ((this.mLastSlotReceived + 1) / 6);
            byte minute = (byte) (((this.mLastSlotReceived + 1) % 6) * 10);
            this.mLastSlotRequested = (hour * 6) + (59 / 10);
            byte[] msg = {39, hour, minute, hour, Casio2C2DSupport.FEATURE_ADVERTISE_PARAMETER_MANAGER};
            try {
                TransactionBuilder builder = new TransactionBuilder("getNextDaySlot");
                builder.write(this.mHPlusSupport.ctrlCharacteristic, msg);
                this.mHPlusSupport.performConnected(builder.getTransaction());
                return;
            } catch (Exception e) {
                return;
            }
        }
        this.mGetDaySlotsTime.set(13, this.CURRENT_DAY_SYNC_PERIOD);
    }

    public void requestDaySummaryData() {
        try {
            TransactionBuilder builder = new TransactionBuilder("startSyncDaySummary");
            builder.write(this.mHPlusSupport.ctrlCharacteristic, new byte[]{21});
            this.mHPlusSupport.performConnected(builder.getTransaction());
        } catch (Exception e) {
        }
        this.mGetDaySummaryTime = GregorianCalendar.getInstance();
        this.mGetDaySummaryTime.add(13, this.DAY_SUMMARY_SYNC_RETRY_PERIOD);
    }

    private HPlusHealthActivitySample createSample(DBHandler dbHandler, int timestamp) {
        Long userId = DBHelper.getUser(dbHandler.getDaoSession()).getId();
        Long deviceId = DBHelper.getDevice(getDevice(), dbHandler.getDaoSession()).getId();
        HPlusHealthActivitySample sample = new HPlusHealthActivitySample(timestamp, deviceId.longValue(), userId.longValue(), null, ActivityKind.UNKNOWN.getCode(), 0, -1, -1, -1, -1);
        return sample;
    }

    public void setHPlusSupport(HPlusSupport HPlusSupport) {
        LOG.info("Updating HPlusSupport object");
        this.mHPlusSupport = HPlusSupport;
    }
}
