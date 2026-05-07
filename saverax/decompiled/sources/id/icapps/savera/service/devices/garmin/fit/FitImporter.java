package id.icapps.savera.service.devices.garmin.fit;

import android.content.Context;
import id.icapps.savera.GBApplication;
import id.icapps.savera.database.DBHandler;
import id.icapps.savera.database.DBHelper;
import id.icapps.savera.devices.garmin.GarminActivitySampleProvider;
import id.icapps.savera.devices.garmin.GarminBodyEnergySampleProvider;
import id.icapps.savera.devices.garmin.GarminEventSampleProvider;
import id.icapps.savera.devices.garmin.GarminHeartRateRestingSampleProvider;
import id.icapps.savera.devices.garmin.GarminHrvSummarySampleProvider;
import id.icapps.savera.devices.garmin.GarminHrvValueSampleProvider;
import id.icapps.savera.devices.garmin.GarminRespiratoryRateSampleProvider;
import id.icapps.savera.devices.garmin.GarminSleepStageSampleProvider;
import id.icapps.savera.devices.garmin.GarminSpo2SampleProvider;
import id.icapps.savera.devices.garmin.GarminStressSampleProvider;
import id.icapps.savera.devices.garmin.GarminWorkoutParser;
import id.icapps.savera.entities.BaseActivitySummary;
import id.icapps.savera.entities.DaoSession;
import id.icapps.savera.entities.Device;
import id.icapps.savera.entities.GarminActivitySample;
import id.icapps.savera.entities.GarminBodyEnergySample;
import id.icapps.savera.entities.GarminEventSample;
import id.icapps.savera.entities.GarminHeartRateRestingSample;
import id.icapps.savera.entities.GarminHrvSummarySample;
import id.icapps.savera.entities.GarminHrvValueSample;
import id.icapps.savera.entities.GarminRespiratoryRateSample;
import id.icapps.savera.entities.GarminSleepStageSample;
import id.icapps.savera.entities.GarminSpo2Sample;
import id.icapps.savera.entities.GarminStressSample;
import id.icapps.savera.entities.User;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.ActivityKind;
import id.icapps.savera.model.ActivitySummaryParser;
import id.icapps.savera.service.devices.garmin.FileType;
import id.icapps.savera.service.devices.garmin.fit.fieldDefinitions.FieldDefinitionHrvStatus;
import id.icapps.savera.service.devices.garmin.fit.fieldDefinitions.FieldDefinitionSleepStage;
import id.icapps.savera.service.devices.garmin.fit.messages.FitEvent;
import id.icapps.savera.service.devices.garmin.fit.messages.FitFileId;
import id.icapps.savera.service.devices.garmin.fit.messages.FitHrvSummary;
import id.icapps.savera.service.devices.garmin.fit.messages.FitHrvValue;
import id.icapps.savera.service.devices.garmin.fit.messages.FitMonitoring;
import id.icapps.savera.service.devices.garmin.fit.messages.FitMonitoringHrData;
import id.icapps.savera.service.devices.garmin.fit.messages.FitPhysiologicalMetrics;
import id.icapps.savera.service.devices.garmin.fit.messages.FitRecord;
import id.icapps.savera.service.devices.garmin.fit.messages.FitRespirationRate;
import id.icapps.savera.service.devices.garmin.fit.messages.FitSession;
import id.icapps.savera.service.devices.garmin.fit.messages.FitSleepDataInfo;
import id.icapps.savera.service.devices.garmin.fit.messages.FitSleepDataRaw;
import id.icapps.savera.service.devices.garmin.fit.messages.FitSleepStage;
import id.icapps.savera.service.devices.garmin.fit.messages.FitSpo2;
import id.icapps.savera.service.devices.garmin.fit.messages.FitSport;
import id.icapps.savera.service.devices.garmin.fit.messages.FitStressLevel;
import id.icapps.savera.service.devices.garmin.fit.messages.FitTimeInZone;
import id.icapps.savera.util.C2505GB;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.SortedMap;
import java.util.TreeMap;
import java.util.function.Predicate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import p010j$.util.Collection;
import p010j$.util.Objects;
import p010j$.util.function.Predicate$CC;

/* loaded from: classes7.dex */
public class FitImporter {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) FitImporter.class);
    private final Context context;
    private final GBDevice gbDevice;
    private final GarminWorkoutParser workoutParser;
    private final SortedMap<Long, List<FitMonitoring>> activitySamplesPerTimestamp = new TreeMap();
    private final List<GarminStressSample> stressSamples = new ArrayList();
    private final List<GarminBodyEnergySample> bodyEnergySamples = new ArrayList();
    private final List<GarminSpo2Sample> spo2samples = new ArrayList();
    private final List<GarminRespiratoryRateSample> respiratoryRateSamples = new ArrayList();
    private final List<GarminHeartRateRestingSample> restingHrSamples = new ArrayList();
    private final List<GarminEventSample> events = new ArrayList();
    private final List<GarminSleepStageSample> sleepStageSamples = new ArrayList();
    private final List<GarminHrvSummarySample> hrvSummarySamples = new ArrayList();
    private final List<GarminHrvValueSample> hrvValueSamples = new ArrayList();
    private final Map<Integer, Integer> unknownRecords = new HashMap();
    private FitSleepDataInfo fitSleepDataInfo = null;
    private final List<FitSleepDataRaw> fitSleepDataRawSamples = new ArrayList();
    private FitFileId fileId = null;

    public FitImporter(Context context, GBDevice gbDevice) {
        this.context = context;
        this.gbDevice = gbDevice;
        this.workoutParser = new GarminWorkoutParser(context);
    }

    public void importFile(File file) throws IOException {
        reset();
        FitFile fitFile = FitFile.parseIncoming(file);
        Long lastMonitoringTimestamp = null;
        for (RecordData record : fitFile.getRecords()) {
            if (this.fileId == null || this.fileId.getType() != FileType.FILETYPE.ACTIVITY || !this.workoutParser.handleRecord(record)) {
                Long ts = record.getComputedTimestamp();
                if (record instanceof FitFileId) {
                    FitFileId newFileId = (FitFileId) record;
                    LOG.debug("File ID: {}", newFileId);
                    if (this.fileId != null) {
                        LOG.warn("Already had a file ID: {}", this.fileId);
                    }
                    this.fileId = newFileId;
                } else if (record instanceof FitStressLevel) {
                    FitStressLevel stressRecord = (FitStressLevel) record;
                    Integer stress = stressRecord.getStressLevelValue();
                    if (stress != null && stress.intValue() >= 0) {
                        LOG.trace("Stress at {}: {}", ts, stress);
                        GarminStressSample sample = new GarminStressSample();
                        sample.setTimestamp(ts.longValue() * 1000);
                        sample.setStress(stress.intValue());
                        this.stressSamples.add(sample);
                    }
                    Integer energy = stressRecord.getBodyEnergy();
                    if (energy != null) {
                        LOG.trace("Body energy at {}: {}", ts, energy);
                        GarminBodyEnergySample sample2 = new GarminBodyEnergySample();
                        sample2.setTimestamp(ts.longValue() * 1000);
                        sample2.setEnergy(energy.intValue());
                        this.bodyEnergySamples.add(sample2);
                    }
                } else if (record instanceof FitSleepDataInfo) {
                    FitSleepDataInfo newFitSleepDataInfo = (FitSleepDataInfo) record;
                    LOG.debug("Sleep Data Info: {}", newFitSleepDataInfo);
                    if (this.fitSleepDataInfo != null) {
                        LOG.warn("Already had sleep data info: {}", this.fitSleepDataInfo);
                    }
                    this.fitSleepDataInfo = newFitSleepDataInfo;
                } else if (record instanceof FitSleepDataRaw) {
                    FitSleepDataRaw fitSleepDataRaw = (FitSleepDataRaw) record;
                    this.fitSleepDataRawSamples.add(fitSleepDataRaw);
                } else if (record instanceof FitSleepStage) {
                    FieldDefinitionSleepStage.SleepStage stage = ((FitSleepStage) record).getSleepStage();
                    if (stage != null) {
                        LOG.trace("Sleep stage at {}: {}", ts, record);
                        GarminSleepStageSample sample3 = new GarminSleepStageSample();
                        sample3.setTimestamp(ts.longValue() * 1000);
                        sample3.setStage(stage.getId());
                        this.sleepStageSamples.add(sample3);
                    }
                } else if (record instanceof FitMonitoring) {
                    LOG.trace("Monitoring at {}: {}", ts, record);
                    FitMonitoring monitoringRecord = (FitMonitoring) record;
                    Long currentMonitoringTimestamp = monitoringRecord.computeTimestamp(lastMonitoringTimestamp);
                    if (!this.activitySamplesPerTimestamp.containsKey(currentMonitoringTimestamp)) {
                        this.activitySamplesPerTimestamp.put(currentMonitoringTimestamp, new ArrayList());
                    }
                    ((List) Objects.requireNonNull(this.activitySamplesPerTimestamp.get(currentMonitoringTimestamp))).add(monitoringRecord);
                    lastMonitoringTimestamp = currentMonitoringTimestamp;
                } else if (record instanceof FitSpo2) {
                    Integer spo2 = ((FitSpo2) record).getReadingSpo2();
                    if (spo2 != null && spo2.intValue() > 0) {
                        LOG.trace("SpO2 at {}: {}", ts, spo2);
                        GarminSpo2Sample sample4 = new GarminSpo2Sample();
                        sample4.setTimestamp(ts.longValue() * 1000);
                        sample4.setSpo2(spo2.intValue());
                        this.spo2samples.add(sample4);
                    }
                } else if (record instanceof FitRespirationRate) {
                    Float respiratoryRate = ((FitRespirationRate) record).getRespirationRate();
                    if (respiratoryRate != null && respiratoryRate.floatValue() > 0.0f) {
                        LOG.trace("Respiratory rate at {}: {}", ts, respiratoryRate);
                        GarminRespiratoryRateSample sample5 = new GarminRespiratoryRateSample();
                        sample5.setTimestamp(ts.longValue() * 1000);
                        sample5.setRespiratoryRate(respiratoryRate.floatValue());
                        this.respiratoryRateSamples.add(sample5);
                    }
                } else if (record instanceof FitEvent) {
                    FitEvent event = (FitEvent) record;
                    if (event.getEvent() == null) {
                        LOG.warn("Event in {} is null", event);
                    } else {
                        LOG.trace("Event at {}: {}", ts, event);
                        GarminEventSample sample6 = new GarminEventSample();
                        sample6.setTimestamp(ts.longValue() * 1000);
                        sample6.setEvent(event.getEvent().intValue());
                        if (event.getEventType() != null) {
                            sample6.setEventType(event.getEventType());
                        }
                        if (event.getData() != null) {
                            sample6.setData(event.getData());
                        }
                        this.events.add(sample6);
                    }
                } else if (!(record instanceof FitRecord) && !(record instanceof FitSession) && !(record instanceof FitPhysiologicalMetrics) && !(record instanceof FitSport) && !(record instanceof FitTimeInZone)) {
                    if (record instanceof FitHrvSummary) {
                        FitHrvSummary hrvSummary = (FitHrvSummary) record;
                        LOG.trace("HRV summary at {}: {}", ts, record);
                        GarminHrvSummarySample sample7 = new GarminHrvSummarySample();
                        sample7.setTimestamp(ts.longValue() * 1000);
                        if (hrvSummary.getWeeklyAverage() != null) {
                            sample7.setWeeklyAverage(Integer.valueOf(Math.round(hrvSummary.getWeeklyAverage().floatValue())));
                        }
                        if (hrvSummary.getLastNightAverage() != null) {
                            sample7.setLastNightAverage(Integer.valueOf(Math.round(hrvSummary.getLastNightAverage().floatValue())));
                        }
                        if (hrvSummary.getLastNight5MinHigh() != null) {
                            sample7.setLastNight5MinHigh(Integer.valueOf(Math.round(hrvSummary.getLastNight5MinHigh().floatValue())));
                        }
                        if (hrvSummary.getBaselineLowUpper() != null) {
                            sample7.setBaselineLowUpper(Integer.valueOf(Math.round(hrvSummary.getBaselineLowUpper().floatValue())));
                        }
                        if (hrvSummary.getBaselineBalancedLower() != null) {
                            sample7.setBaselineBalancedLower(Integer.valueOf(Math.round(hrvSummary.getBaselineBalancedLower().floatValue())));
                        }
                        if (hrvSummary.getBaselineBalancedUpper() != null) {
                            sample7.setBaselineBalancedUpper(Integer.valueOf(Math.round(hrvSummary.getBaselineBalancedUpper().floatValue())));
                        }
                        FieldDefinitionHrvStatus.HrvStatus status = hrvSummary.getStatus();
                        if (status != null) {
                            sample7.setStatusNum(Integer.valueOf(status.getId()));
                        }
                        this.hrvSummarySamples.add(sample7);
                    } else if (record instanceof FitHrvValue) {
                        FitHrvValue hrvValue = (FitHrvValue) record;
                        if (hrvValue.getValue() == null) {
                            LOG.warn("HRV value at {} is null", ts);
                        } else {
                            LOG.trace("HRV value at {}: {}", ts, hrvValue.getValue());
                            GarminHrvValueSample sample8 = new GarminHrvValueSample();
                            sample8.setTimestamp(ts.longValue() * 1000);
                            sample8.setValue(Math.round(hrvValue.getValue().floatValue()));
                            this.hrvValueSamples.add(sample8);
                        }
                    } else if (record instanceof FitMonitoringHrData) {
                        FitMonitoringHrData monitoringHrData = (FitMonitoringHrData) record;
                        if (monitoringHrData.getRestingHeartRate() == null) {
                            LOG.warn("Resting HR at {} is null", ts);
                        } else {
                            LOG.trace("Resting HR at {}: {}", ts, monitoringHrData.getRestingHeartRate());
                            GarminHeartRateRestingSample sample9 = new GarminHeartRateRestingSample();
                            sample9.setTimestamp(ts.longValue() * 1000);
                            sample9.setHeartRate(monitoringHrData.getRestingHeartRate().intValue());
                            this.restingHrSamples.add(sample9);
                        }
                    } else {
                        LOG.trace("Unknown record: {}", record);
                        if (!this.unknownRecords.containsKey(Integer.valueOf(record.getGlobalFITMessage().getNumber()))) {
                            this.unknownRecords.put(Integer.valueOf(record.getGlobalFITMessage().getNumber()), 0);
                        }
                        this.unknownRecords.put(Integer.valueOf(record.getGlobalFITMessage().getNumber()), Integer.valueOf(((Integer) Objects.requireNonNull(this.unknownRecords.get(Integer.valueOf(record.getGlobalFITMessage().getNumber())))).intValue() + 1));
                    }
                }
            }
        }
        if (this.fileId == null) {
            LOG.error("Got no file ID");
            return;
        }
        if (this.fileId.getType() == null) {
            LOG.error("File has no type");
            return;
        }
        switch (this.fileId.getType()) {
            case ACTIVITY:
                persistWorkout(file);
                break;
            case MONITOR:
                persistActivitySamples();
                persistSpo2Samples();
                persistRespiratoryRateSamples();
                persistRestingHrSamples();
                persistStressSamples();
                persistBodyEnergySamples();
                break;
            case SLEEP:
                persistEvents();
                persistSleepStageSamples();
                processRawSleepSamples();
                break;
            case HRV_STATUS:
                persistHrvSummarySamples();
                persistHrvValueSamples();
                break;
            default:
                LOG.warn("Unable to handle fit file of type {}", this.fileId.getType());
                break;
        }
        for (Map.Entry<Integer, Integer> e : this.unknownRecords.entrySet()) {
            LOG.warn("Unknown record of global number {} seen {} times", e.getKey(), e.getValue());
        }
    }

    private void persistWorkout(File file) {
        LOG.debug("Persisting workout for {}", this.fileId);
        try {
            DBHandler dbHandler = GBApplication.acquireDB();
            try {
                BaseActivitySummary summary = ActivitySummaryParser.CC.findOrCreateBaseActivitySummary(dbHandler.getDaoSession(), this.gbDevice, ((Long) Objects.requireNonNull(this.fileId.getTimeCreated())).intValue());
                if (dbHandler != null) {
                    dbHandler.close();
                }
                this.workoutParser.updateSummary(summary);
                summary.setRawDetailsPath(file.getAbsolutePath());
                try {
                    dbHandler = GBApplication.acquireDB();
                    try {
                        DaoSession session = dbHandler.getDaoSession();
                        Device device = DBHelper.getDevice(this.gbDevice, session);
                        User user = DBHelper.getUser(session);
                        summary.setDevice(device);
                        summary.setUser(user);
                        session.getBaseActivitySummaryDao().insertOrReplace(summary);
                        if (dbHandler != null) {
                            dbHandler.close();
                        }
                    } finally {
                    }
                } catch (Exception e) {
                    C2505GB.toast(this.context, "Error saving workout", 1, 3, e);
                }
            } finally {
                if (dbHandler != null) {
                    try {
                        dbHandler.close();
                    } catch (Throwable th) {
                        th.addSuppressed(th);
                    }
                }
            }
        } catch (Exception e2) {
            C2505GB.toast(this.context, "Error finding base summary", 1, 3, e2);
        }
    }

    private void reset() {
        this.activitySamplesPerTimestamp.clear();
        this.stressSamples.clear();
        this.bodyEnergySamples.clear();
        this.spo2samples.clear();
        this.respiratoryRateSamples.clear();
        this.restingHrSamples.clear();
        this.events.clear();
        this.sleepStageSamples.clear();
        this.hrvSummarySamples.clear();
        this.hrvValueSamples.clear();
        this.unknownRecords.clear();
        this.fitSleepDataInfo = null;
        this.fitSleepDataRawSamples.clear();
        this.fileId = null;
        this.workoutParser.reset();
    }

    private void persistActivitySamples() {
        Iterator<Long> it;
        if (this.activitySamplesPerTimestamp.isEmpty()) {
            return;
        }
        List<GarminActivitySample> activitySamples = new ArrayList<>(this.activitySamplesPerTimestamp.size());
        Map<Integer, Long> stepsPerActivity = new HashMap<>();
        Map<Integer, Long> distancePerActivity = new HashMap<>();
        Map<Integer, Integer> caloriesPerActivity = new HashMap<>();
        int THRESHOLD_NOT_WORN = 600;
        int prevActivityKind = ActivityKind.UNKNOWN.getCode();
        Iterator<Long> it2 = this.activitySamplesPerTimestamp.keySet().iterator();
        int prevTs = -1;
        int prevActivityKind2 = prevActivityKind;
        while (it2.hasNext()) {
            long ts = it2.next().longValue();
            int i = -1;
            if (prevTs > 0 && ts - prevTs > 60) {
                LOG.debug("Filling gap between {} and {}", Integer.valueOf(prevTs), Long.valueOf(ts));
                for (int i2 = prevTs + 60; i2 < ts; i2 += 60) {
                    GarminActivitySample sample = new GarminActivitySample();
                    sample.setTimestamp(i2);
                    sample.setRawKind(ts - ((long) prevTs) > 600 ? ActivityKind.NOT_WORN.getCode() : prevActivityKind2);
                    sample.setRawIntensity(-1);
                    sample.setSteps(-1);
                    sample.setHeartRate(-1);
                    sample.setDistanceCm(-1);
                    sample.setActiveCalories(-1);
                    activitySamples.add(sample);
                }
            }
            List<FitMonitoring> records = this.activitySamplesPerTimestamp.get(Long.valueOf(ts));
            GarminActivitySample sample2 = new GarminActivitySample();
            sample2.setTimestamp((int) ts);
            sample2.setRawKind(ActivityKind.ACTIVITY.getCode());
            sample2.setRawIntensity(-1);
            sample2.setSteps(-1);
            sample2.setHeartRate(-1);
            sample2.setDistanceCm(-1);
            sample2.setActiveCalories(-1);
            boolean hasSteps = false;
            boolean hasDistance = false;
            boolean hasCalories = false;
            for (FitMonitoring record : (List) Objects.requireNonNull(records)) {
                int THRESHOLD_NOT_WORN2 = THRESHOLD_NOT_WORN;
                int prevActivityKind3 = prevActivityKind2;
                Integer activityType = record.getComputedActivityType().orElse(Integer.valueOf(i));
                Integer hr = record.getHeartRate();
                if (hr != null) {
                    sample2.setHeartRate(hr.intValue());
                }
                Long steps = record.getCycles();
                if (steps != null) {
                    stepsPerActivity.put(activityType, steps);
                    hasSteps = true;
                }
                Long distance = record.getDistance();
                if (distance != null) {
                    distancePerActivity.put(activityType, distance);
                    hasDistance = true;
                }
                Integer calories = record.getActiveCalories();
                if (calories != null) {
                    caloriesPerActivity.put(activityType, calories);
                    hasCalories = true;
                }
                Integer intensity = record.getComputedIntensity();
                if (intensity != null) {
                    sample2.setRawIntensity(intensity.intValue());
                }
                THRESHOLD_NOT_WORN = THRESHOLD_NOT_WORN2;
                prevActivityKind2 = prevActivityKind3;
                i = -1;
            }
            int THRESHOLD_NOT_WORN3 = THRESHOLD_NOT_WORN;
            if (!hasSteps) {
                it = it2;
            } else {
                int sumSteps = 0;
                Iterator<Long> it3 = stepsPerActivity.values().iterator();
                while (it3.hasNext()) {
                    sumSteps = (int) (sumSteps + it3.next().longValue());
                    it2 = it2;
                    prevTs = prevTs;
                }
                it = it2;
                sample2.setSteps(sumSteps);
            }
            if (hasDistance) {
                int sumDistance = 0;
                Iterator<Long> it4 = distancePerActivity.values().iterator();
                while (it4.hasNext()) {
                    sumDistance = (int) (sumDistance + it4.next().longValue());
                }
                sample2.setDistanceCm(sumDistance);
            }
            if (hasCalories) {
                int sumCalories = 0;
                Iterator<Integer> it5 = caloriesPerActivity.values().iterator();
                while (it5.hasNext()) {
                    sumCalories += it5.next().intValue();
                }
                sample2.setActiveCalories(sumCalories);
            }
            activitySamples.add(sample2);
            prevActivityKind2 = sample2.getRawKind();
            prevTs = (int) ts;
            it2 = it;
            THRESHOLD_NOT_WORN = THRESHOLD_NOT_WORN3;
        }
        LOG.debug("Will persist {} activity samples", Integer.valueOf(activitySamples.size()));
        try {
            DBHandler handler = GBApplication.acquireDB();
            try {
                DaoSession session = handler.getDaoSession();
                Device device = DBHelper.getDevice(this.gbDevice, session);
                User user = DBHelper.getUser(session);
                GarminActivitySampleProvider sampleProvider = new GarminActivitySampleProvider(this.gbDevice, session);
                for (GarminActivitySample sample3 : activitySamples) {
                    sample3.setDevice(device);
                    sample3.setUser(user);
                }
                sampleProvider.addGBActivitySamples((GarminActivitySample[]) activitySamples.toArray(new GarminActivitySample[0]));
                if (handler != null) {
                    handler.close();
                }
            } finally {
            }
        } catch (Exception e) {
            C2505GB.toast(this.context, "Error saving activity samples", 1, 3, e);
        }
    }

    private void persistEvents() {
        if (this.events.isEmpty()) {
            return;
        }
        LOG.debug("Will persist {} event samples", Integer.valueOf(this.events.size()));
        try {
            DBHandler handler = GBApplication.acquireDB();
            try {
                DaoSession session = handler.getDaoSession();
                Device device = DBHelper.getDevice(this.gbDevice, session);
                User user = DBHelper.getUser(session);
                GarminEventSampleProvider sampleProvider = new GarminEventSampleProvider(this.gbDevice, session);
                for (GarminEventSample sample : this.events) {
                    sample.setDevice(device);
                    sample.setUser(user);
                }
                sampleProvider.addSamples(this.events);
                if (handler != null) {
                    handler.close();
                }
            } finally {
            }
        } catch (Exception e) {
            C2505GB.toast(this.context, "Error saving event samples", 1, 3, e);
        }
    }

    private void persistSleepStageSamples() {
        boolean anySleepSample = Collection.EL.stream(this.sleepStageSamples).anyMatch(new Predicate() { // from class: id.icapps.savera.service.devices.garmin.fit.FitImporter$$ExternalSyntheticLambda0
            @Override // java.util.function.Predicate
            public /* synthetic */ Predicate and(Predicate predicate) {
                return Predicate$CC.$default$and(this, predicate);
            }

            @Override // java.util.function.Predicate
            public /* synthetic */ Predicate negate() {
                return Predicate$CC.$default$negate(this);
            }

            @Override // java.util.function.Predicate
            /* renamed from: or */
            public /* synthetic */ Predicate mo298or(Predicate predicate) {
                return Predicate$CC.$default$or(this, predicate);
            }

            @Override // java.util.function.Predicate
            public final boolean test(Object obj) {
                return FitImporter.lambda$persistSleepStageSamples$0((GarminSleepStageSample) obj);
            }
        });
        if (!anySleepSample) {
            return;
        }
        LOG.debug("Will persist {} sleep stage samples", Integer.valueOf(this.sleepStageSamples.size()));
        try {
            DBHandler handler = GBApplication.acquireDB();
            try {
                DaoSession session = handler.getDaoSession();
                Device device = DBHelper.getDevice(this.gbDevice, session);
                User user = DBHelper.getUser(session);
                GarminSleepStageSampleProvider sampleProvider = new GarminSleepStageSampleProvider(this.gbDevice, session);
                for (GarminSleepStageSample sample : this.sleepStageSamples) {
                    sample.setDevice(device);
                    sample.setUser(user);
                }
                sampleProvider.addSamples(this.sleepStageSamples);
                if (handler != null) {
                    handler.close();
                }
            } finally {
            }
        } catch (Exception e) {
            C2505GB.toast(this.context, "Error saving sleep stage samples", 1, 3, e);
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static /* synthetic */ boolean lambda$persistSleepStageSamples$0(GarminSleepStageSample s) {
        return (s.getStage() == 0 || s.getStage() == 1) ? false : true;
    }

    private void processRawSleepSamples() {
        if (this.fitSleepDataRawSamples.isEmpty()) {
            return;
        }
        boolean anySleepSample = Collection.EL.stream(this.sleepStageSamples).anyMatch(new Predicate() { // from class: id.icapps.savera.service.devices.garmin.fit.FitImporter$$ExternalSyntheticLambda1
            @Override // java.util.function.Predicate
            public /* synthetic */ Predicate and(Predicate predicate) {
                return Predicate$CC.$default$and(this, predicate);
            }

            @Override // java.util.function.Predicate
            public /* synthetic */ Predicate negate() {
                return Predicate$CC.$default$negate(this);
            }

            @Override // java.util.function.Predicate
            /* renamed from: or */
            public /* synthetic */ Predicate mo298or(Predicate predicate) {
                return Predicate$CC.$default$or(this, predicate);
            }

            @Override // java.util.function.Predicate
            public final boolean test(Object obj) {
                return FitImporter.lambda$processRawSleepSamples$1((GarminSleepStageSample) obj);
            }
        });
        if (anySleepSample) {
            return;
        }
        long asleepTimeMillis = ((Long) Objects.requireNonNull(this.fileId.getTimeCreated())).intValue() * 1000;
        long wakeTimeMillis = (this.fitSleepDataRawSamples.size() * 60 * 1000) + asleepTimeMillis;
        LOG.debug("Got {} raw sleep samples - faking sleep events from {} to {}", Integer.valueOf(this.fitSleepDataRawSamples.size()), Long.valueOf(asleepTimeMillis), Long.valueOf(wakeTimeMillis));
        try {
            DBHandler handler = GBApplication.acquireDB();
            try {
                DaoSession session = handler.getDaoSession();
                Device device = DBHelper.getDevice(this.gbDevice, session);
                User user = DBHelper.getUser(session);
                GarminEventSampleProvider sampleProvider = new GarminEventSampleProvider(this.gbDevice, session);
                GarminEventSample sampleFallAsleep = new GarminEventSample();
                sampleFallAsleep.setTimestamp(asleepTimeMillis);
                sampleFallAsleep.setEvent(74);
                sampleFallAsleep.setEventType(0);
                sampleFallAsleep.setData(-1L);
                sampleFallAsleep.setDevice(device);
                sampleFallAsleep.setUser(user);
                GarminEventSample sampleWakeUp = new GarminEventSample();
                sampleWakeUp.setTimestamp(wakeTimeMillis);
                sampleWakeUp.setEvent(74);
                sampleWakeUp.setEventType(1);
                sampleWakeUp.setData(-1L);
                sampleWakeUp.setDevice(device);
                sampleWakeUp.setUser(user);
                sampleProvider.addSample((GarminEventSampleProvider) sampleFallAsleep);
                sampleProvider.addSample((GarminEventSampleProvider) sampleWakeUp);
                if (handler != null) {
                    handler.close();
                }
            } finally {
            }
        } catch (Exception e) {
            C2505GB.toast(this.context, "Error faking event samples", 1, 3, e);
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static /* synthetic */ boolean lambda$processRawSleepSamples$1(GarminSleepStageSample s) {
        return (s.getStage() == 0 || s.getStage() == 1) ? false : true;
    }

    private void persistHrvSummarySamples() {
        if (this.hrvSummarySamples.isEmpty()) {
            return;
        }
        LOG.debug("Will persist {} HRV summary samples", Integer.valueOf(this.hrvSummarySamples.size()));
        try {
            DBHandler handler = GBApplication.acquireDB();
            try {
                DaoSession session = handler.getDaoSession();
                Device device = DBHelper.getDevice(this.gbDevice, session);
                User user = DBHelper.getUser(session);
                GarminHrvSummarySampleProvider sampleProvider = new GarminHrvSummarySampleProvider(this.gbDevice, session);
                for (GarminHrvSummarySample sample : this.hrvSummarySamples) {
                    sample.setDevice(device);
                    sample.setUser(user);
                }
                sampleProvider.addSamples(this.hrvSummarySamples);
                if (handler != null) {
                    handler.close();
                }
            } finally {
            }
        } catch (Exception e) {
            C2505GB.toast(this.context, "Error saving HRV summary samples", 1, 3, e);
        }
    }

    private void persistHrvValueSamples() {
        if (this.hrvValueSamples.isEmpty()) {
            return;
        }
        LOG.debug("Will persist {} HRV value samples", Integer.valueOf(this.hrvValueSamples.size()));
        try {
            DBHandler handler = GBApplication.acquireDB();
            try {
                DaoSession session = handler.getDaoSession();
                Device device = DBHelper.getDevice(this.gbDevice, session);
                User user = DBHelper.getUser(session);
                GarminHrvValueSampleProvider sampleProvider = new GarminHrvValueSampleProvider(this.gbDevice, session);
                for (GarminHrvValueSample sample : this.hrvValueSamples) {
                    sample.setDevice(device);
                    sample.setUser(user);
                }
                sampleProvider.addSamples(this.hrvValueSamples);
                if (handler != null) {
                    handler.close();
                }
            } finally {
            }
        } catch (Exception e) {
            C2505GB.toast(this.context, "Error saving HRV value samples", 1, 3, e);
        }
    }

    private void persistSpo2Samples() {
        if (this.spo2samples.isEmpty()) {
            return;
        }
        LOG.debug("Will persist {} spo2 samples", Integer.valueOf(this.spo2samples.size()));
        try {
            DBHandler handler = GBApplication.acquireDB();
            try {
                DaoSession session = handler.getDaoSession();
                Device device = DBHelper.getDevice(this.gbDevice, session);
                User user = DBHelper.getUser(session);
                GarminSpo2SampleProvider sampleProvider = new GarminSpo2SampleProvider(this.gbDevice, session);
                for (GarminSpo2Sample sample : this.spo2samples) {
                    sample.setDevice(device);
                    sample.setUser(user);
                }
                sampleProvider.addSamples(this.spo2samples);
                if (handler != null) {
                    handler.close();
                }
            } finally {
            }
        } catch (Exception e) {
            C2505GB.toast(this.context, "Error saving spo2 samples", 1, 3, e);
        }
    }

    private void persistRespiratoryRateSamples() {
        if (this.respiratoryRateSamples.isEmpty()) {
            return;
        }
        LOG.debug("Will persist {} respiratory rate samples", Integer.valueOf(this.stressSamples.size()));
        try {
            DBHandler handler = GBApplication.acquireDB();
            try {
                DaoSession session = handler.getDaoSession();
                Device device = DBHelper.getDevice(this.gbDevice, session);
                User user = DBHelper.getUser(session);
                GarminRespiratoryRateSampleProvider sampleProvider = new GarminRespiratoryRateSampleProvider(this.gbDevice, session);
                for (GarminRespiratoryRateSample sample : this.respiratoryRateSamples) {
                    sample.setDevice(device);
                    sample.setUser(user);
                }
                sampleProvider.addSamples(this.respiratoryRateSamples);
                if (handler != null) {
                    handler.close();
                }
            } finally {
            }
        } catch (Exception e) {
            C2505GB.toast(this.context, "Error saving respiratory rate samples", 1, 3, e);
        }
    }

    private void persistRestingHrSamples() {
        if (this.restingHrSamples.isEmpty()) {
            return;
        }
        LOG.debug("Will persist {} resting heart rate samples", Integer.valueOf(this.restingHrSamples.size()));
        try {
            DBHandler handler = GBApplication.acquireDB();
            try {
                DaoSession session = handler.getDaoSession();
                Device device = DBHelper.getDevice(this.gbDevice, session);
                User user = DBHelper.getUser(session);
                GarminHeartRateRestingSampleProvider sampleProvider = new GarminHeartRateRestingSampleProvider(this.gbDevice, session);
                for (GarminHeartRateRestingSample sample : this.restingHrSamples) {
                    sample.setDevice(device);
                    sample.setUser(user);
                }
                sampleProvider.addSamples(this.restingHrSamples);
                if (handler != null) {
                    handler.close();
                }
            } finally {
            }
        } catch (Exception e) {
            C2505GB.toast(this.context, "Error saving resting heart rate samples", 1, 3, e);
        }
    }

    private void persistStressSamples() {
        if (this.stressSamples.isEmpty()) {
            return;
        }
        LOG.debug("Will persist {} stress samples", Integer.valueOf(this.stressSamples.size()));
        try {
            DBHandler handler = GBApplication.acquireDB();
            try {
                DaoSession session = handler.getDaoSession();
                Device device = DBHelper.getDevice(this.gbDevice, session);
                User user = DBHelper.getUser(session);
                GarminStressSampleProvider sampleProvider = new GarminStressSampleProvider(this.gbDevice, session);
                for (GarminStressSample sample : this.stressSamples) {
                    sample.setDevice(device);
                    sample.setUser(user);
                }
                sampleProvider.addSamples(this.stressSamples);
                if (handler != null) {
                    handler.close();
                }
            } finally {
            }
        } catch (Exception e) {
            C2505GB.toast(this.context, "Error saving stress samples", 1, 3, e);
        }
    }

    private void persistBodyEnergySamples() {
        if (this.bodyEnergySamples.isEmpty()) {
            return;
        }
        LOG.debug("Will persist {} body energy samples", Integer.valueOf(this.bodyEnergySamples.size()));
        try {
            DBHandler handler = GBApplication.acquireDB();
            try {
                DaoSession session = handler.getDaoSession();
                Device device = DBHelper.getDevice(this.gbDevice, session);
                User user = DBHelper.getUser(session);
                GarminBodyEnergySampleProvider sampleProvider = new GarminBodyEnergySampleProvider(this.gbDevice, session);
                for (GarminBodyEnergySample sample : this.bodyEnergySamples) {
                    sample.setDevice(device);
                    sample.setUser(user);
                }
                sampleProvider.addSamples(this.bodyEnergySamples);
                if (handler != null) {
                    handler.close();
                }
            } finally {
            }
        } catch (Exception e) {
            C2505GB.toast(this.context, "Error saving body energy samples", 1, 3, e);
        }
    }
}
