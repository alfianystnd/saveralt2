package id.icapps.savera.service.devices.cmfwatchpro;

import android.content.Context;
import de.greenrobot.dao.query.QueryBuilder;
import de.greenrobot.dao.query.WhereCondition;
import id.icapps.savera.C1661R;
import id.icapps.savera.GBApplication;
import id.icapps.savera.database.DBHandler;
import id.icapps.savera.database.DBHelper;
import id.icapps.savera.devices.cmfwatchpro.samples.CmfActivitySampleProvider;
import id.icapps.savera.devices.cmfwatchpro.samples.CmfHeartRateSampleProvider;
import id.icapps.savera.devices.cmfwatchpro.samples.CmfSleepSessionSampleProvider;
import id.icapps.savera.devices.cmfwatchpro.samples.CmfSleepStageSampleProvider;
import id.icapps.savera.devices.cmfwatchpro.samples.CmfSpo2SampleProvider;
import id.icapps.savera.devices.cmfwatchpro.samples.CmfStressSampleProvider;
import id.icapps.savera.devices.cmfwatchpro.samples.CmfWorkoutGpsSampleProvider;
import id.icapps.savera.devices.cmfwatchpro.workout.CmfWorkoutSummaryParser;
import id.icapps.savera.entities.BaseActivitySummary;
import id.icapps.savera.entities.BaseActivitySummaryDao;
import id.icapps.savera.entities.CmfActivitySample;
import id.icapps.savera.entities.CmfHeartRateSample;
import id.icapps.savera.entities.CmfSleepSessionSample;
import id.icapps.savera.entities.CmfSleepStageSample;
import id.icapps.savera.entities.CmfSpo2Sample;
import id.icapps.savera.entities.CmfStressSample;
import id.icapps.savera.entities.CmfWorkoutGpsSample;
import id.icapps.savera.entities.DaoSession;
import id.icapps.savera.entities.Device;
import id.icapps.savera.entities.User;
import id.icapps.savera.export.ActivityTrackExporter;
import id.icapps.savera.export.GPXExporter;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.ActivityKind;
import id.icapps.savera.model.ActivityPoint;
import id.icapps.savera.model.ActivityTrack;
import id.icapps.savera.model.GPSCoordinate;
import id.icapps.savera.util.C2505GB;
import id.icapps.savera.util.DateTimeUtils;
import id.icapps.savera.util.FileUtils;
import java.io.File;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes6.dex */
public class CmfActivitySync {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) CmfActivitySync.class);
    private final List<BaseActivitySummary> activitiesWithGps = new ArrayList();
    private final CmfWatchProSupport mSupport;

    /* JADX INFO: Access modifiers changed from: protected */
    public CmfActivitySync(CmfWatchProSupport support) {
        this.mSupport = support;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public boolean onCommand(CmfCommand cmd, byte[] payload) {
        switch (cmd) {
            case ACTIVITY_FETCH_ACK_1:
                handleActivityFetchAck1(payload);
                return true;
            case ACTIVITY_FETCH_ACK_2:
                handleActivityFetchAck2(payload);
                return true;
            case ACTIVITY_DATA:
                handleActivityData(payload);
                return true;
            case HEART_RATE_MANUAL_AUTO:
            case HEART_RATE_WORKOUT:
                handleHeartRate(payload);
                return true;
            case HEART_RATE_RESTING:
                handleHeartRateResting(payload);
                return true;
            case SLEEP_DATA:
                handleSleepData(payload);
                return true;
            case STRESS:
                handleStress(payload);
                return true;
            case SPO2:
                handleSpo2(payload);
                return true;
            case WORKOUT_SUMMARY:
                handleWorkoutSummary(payload);
                return true;
            case WORKOUT_GPS:
                handleWorkoutGps(payload);
                return true;
            default:
                return false;
        }
    }

    private void handleActivityFetchAck1(byte[] payload) {
        switch (payload[0]) {
            case 1:
                LOG.debug("Got activity fetch ack 1, starting step 2");
                C2505GB.updateTransferNotification(getContext().getString(C1661R.string.busy_task_fetch_activity_data), "", true, 0, getContext());
                getDevice().setBusyTask(getContext().getString(C1661R.string.busy_task_fetch_activity_data));
                this.mSupport.sendCommand("fetch recorded data step 2", CmfCommand.ACTIVITY_FETCH_2, CmfWatchProSupport.f655A5);
                break;
            case 2:
                LOG.debug("Got activity fetch finish");
                processActivitiesWithGps();
                break;
            default:
                LOG.warn("Unknown activity fetch ack code {}", Byte.valueOf(payload[0]));
                return;
        }
        getDevice().sendDeviceUpdateIntent(getContext());
    }

    private static void handleActivityFetchAck2(byte[] payload) {
        ByteBuffer buf = ByteBuffer.wrap(payload).order(ByteOrder.LITTLE_ENDIAN);
        int activityTs = buf.getInt();
        byte[] activityFlags = new byte[4];
        buf.order(ByteOrder.BIG_ENDIAN).get(activityFlags);
        LOG.debug("Getting activity since {}, flags={}", Integer.valueOf(activityTs), C2505GB.hexdump(activityFlags));
    }

    private void handleActivityData(byte[] payload) {
        if (payload.length % 32 != 0) {
            LOG.error("Activity data payload size {} not divisible by 32", Integer.valueOf(payload.length));
            return;
        }
        LOG.debug("Got {} activity samples", Integer.valueOf(payload.length / 32));
        ByteBuffer buf = ByteBuffer.wrap(payload).order(ByteOrder.LITTLE_ENDIAN);
        List<CmfActivitySample> samples = new ArrayList<>();
        while (buf.remaining() > 0) {
            CmfActivitySample sample = new CmfActivitySample();
            sample.setTimestamp(buf.getInt());
            sample.setSteps(buf.getInt());
            sample.setDistance(Integer.valueOf(buf.getInt()));
            sample.setCalories(Integer.valueOf(buf.getInt()));
            byte[] unk = new byte[16];
            buf.get(unk);
            samples.add(sample);
        }
        try {
            DBHandler handler = GBApplication.acquireDB();
            try {
                DaoSession session = handler.getDaoSession();
                Device device = DBHelper.getDevice(getDevice(), session);
                User user = DBHelper.getUser(session);
                CmfActivitySampleProvider sampleProvider = new CmfActivitySampleProvider(getDevice(), session);
                for (CmfActivitySample sample2 : samples) {
                    sample2.setDevice(device);
                    sample2.setUser(user);
                    sample2.setProvider(sampleProvider);
                }
                LOG.debug("Will persist {} activity samples", Integer.valueOf(samples.size()));
                sampleProvider.addGBActivitySamples((CmfActivitySample[]) samples.toArray(new CmfActivitySample[0]));
                if (handler != null) {
                    handler.close();
                }
            } finally {
            }
        } catch (Exception e) {
            C2505GB.toast(getContext(), "Error saving activity samples", 1, 3, e);
        }
    }

    private void handleHeartRate(byte[] payload) {
        if (payload.length % 8 != 0) {
            LOG.error("Heart rate payload size {} not divisible by 8", Integer.valueOf(payload.length));
            return;
        }
        LOG.debug("Got {} heart rate samples", Integer.valueOf(payload.length / 8));
        ByteBuffer buf = ByteBuffer.wrap(payload).order(ByteOrder.LITTLE_ENDIAN);
        ArrayList<CmfHeartRateSample> arrayList = new ArrayList();
        while (buf.remaining() > 0) {
            CmfHeartRateSample sample = new CmfHeartRateSample();
            sample.setTimestamp(buf.getInt() * 1000);
            sample.setHeartRate(buf.getInt());
            arrayList.add(sample);
        }
        try {
            DBHandler handler = GBApplication.acquireDB();
            try {
                DaoSession session = handler.getDaoSession();
                Device device = DBHelper.getDevice(getDevice(), session);
                User user = DBHelper.getUser(session);
                CmfHeartRateSampleProvider sampleProvider = new CmfHeartRateSampleProvider(getDevice(), session);
                for (CmfHeartRateSample sample2 : arrayList) {
                    sample2.setDevice(device);
                    sample2.setUser(user);
                }
                LOG.debug("Will persist {} heart rate samples", Integer.valueOf(arrayList.size()));
                sampleProvider.addSamples(arrayList);
                if (handler != null) {
                    handler.close();
                }
            } finally {
            }
        } catch (Exception e) {
            C2505GB.toast(getContext(), "Error saving heart rate samples", 1, 3, e);
        }
    }

    private static void handleHeartRateResting(byte[] payload) {
        LOG.warn("Persisting resting HR samples is not implemented");
    }

    private void handleSleepData(byte[] payload) {
        DBHandler handler;
        ByteBuffer buf = ByteBuffer.wrap(payload).order(ByteOrder.LITTLE_ENDIAN);
        LOG.debug("Got sleep data samples");
        int sessionTimestamp = buf.getInt();
        int wakeupTime = buf.getInt();
        byte[] metadata = new byte[10];
        buf.get(metadata);
        CmfSleepSessionSample sessionSample = new CmfSleepSessionSample();
        sessionSample.setTimestamp(sessionTimestamp * 1000);
        sessionSample.setWakeupTime(Long.valueOf(wakeupTime * 1000));
        sessionSample.setMetadata(metadata);
        ArrayList<CmfSleepStageSample> arrayList = new ArrayList();
        while (buf.remaining() > 0) {
            CmfSleepStageSample sample = new CmfSleepStageSample();
            sample.setTimestamp(buf.getInt() * 1000);
            sample.setDuration(buf.getShort());
            sample.setStage(buf.getShort());
            arrayList.add(sample);
        }
        try {
            handler = GBApplication.acquireDB();
            try {
                DaoSession session = handler.getDaoSession();
                Device device = DBHelper.getDevice(getDevice(), session);
                User user = DBHelper.getUser(session);
                CmfSleepSessionSampleProvider sampleProvider = new CmfSleepSessionSampleProvider(getDevice(), session);
                sessionSample.setDevice(device);
                sessionSample.setUser(user);
                LOG.debug("Will persist 1 sleep session sample from {} to {}", Long.valueOf(sessionSample.getTimestamp()), sessionSample.getWakeupTime());
                sampleProvider.addSample((CmfSleepSessionSampleProvider) sessionSample);
                if (handler != null) {
                    handler.close();
                }
            } finally {
                if (handler == null) {
                    throw th;
                }
                try {
                    handler.close();
                    throw th;
                } catch (Throwable th) {
                    th.addSuppressed(th);
                }
            }
        } catch (Exception e) {
            C2505GB.toast(getContext(), "Error saving sleep session sample", 1, 3, e);
        }
        try {
            handler = GBApplication.acquireDB();
            try {
                DaoSession session2 = handler.getDaoSession();
                Device device2 = DBHelper.getDevice(getDevice(), session2);
                User user2 = DBHelper.getUser(session2);
                CmfSleepStageSampleProvider sampleProvider2 = new CmfSleepStageSampleProvider(getDevice(), session2);
                for (CmfSleepStageSample sample2 : arrayList) {
                    sample2.setDevice(device2);
                    sample2.setUser(user2);
                }
                LOG.debug("Will persist {} sleep stage samples", Integer.valueOf(arrayList.size()));
                sampleProvider2.addSamples(arrayList);
                if (handler != null) {
                    handler.close();
                }
            } finally {
            }
        } catch (Exception e2) {
            C2505GB.toast(getContext(), "Error saving sleep samples", 1, 3, e2);
        }
    }

    private void handleStress(byte[] payload) {
        if (payload.length % 8 != 0) {
            LOG.error("Stress payload size {} not divisible by 8", Integer.valueOf(payload.length));
            return;
        }
        LOG.debug("Got {} stress samples", Integer.valueOf(payload.length / 8));
        ByteBuffer buf = ByteBuffer.wrap(payload).order(ByteOrder.LITTLE_ENDIAN);
        ArrayList<CmfStressSample> arrayList = new ArrayList();
        while (buf.remaining() > 0) {
            CmfStressSample sample = new CmfStressSample();
            sample.setTimestamp(buf.getInt() * 1000);
            sample.setStress(buf.getInt());
            arrayList.add(sample);
        }
        try {
            DBHandler handler = GBApplication.acquireDB();
            try {
                DaoSession session = handler.getDaoSession();
                Device device = DBHelper.getDevice(getDevice(), session);
                User user = DBHelper.getUser(session);
                CmfStressSampleProvider sampleProvider = new CmfStressSampleProvider(getDevice(), session);
                for (CmfStressSample sample2 : arrayList) {
                    sample2.setDevice(device);
                    sample2.setUser(user);
                }
                LOG.debug("Will persist {} stress samples", Integer.valueOf(arrayList.size()));
                sampleProvider.addSamples(arrayList);
                if (handler != null) {
                    handler.close();
                }
            } finally {
            }
        } catch (Exception e) {
            C2505GB.toast(getContext(), "Error saving stress samples", 1, 3, e);
        }
    }

    private void handleSpo2(byte[] payload) {
        if (payload.length % 8 != 0) {
            LOG.error("Spo2 payload size {} not divisible by 8", Integer.valueOf(payload.length));
            return;
        }
        LOG.debug("Got {} spo2 samples", Integer.valueOf(payload.length / 8));
        ByteBuffer buf = ByteBuffer.wrap(payload).order(ByteOrder.LITTLE_ENDIAN);
        ArrayList<CmfSpo2Sample> arrayList = new ArrayList();
        while (buf.remaining() > 0) {
            CmfSpo2Sample sample = new CmfSpo2Sample();
            sample.setTimestamp(buf.getInt() * 1000);
            sample.setSpo2(buf.getInt());
            arrayList.add(sample);
        }
        try {
            DBHandler handler = GBApplication.acquireDB();
            try {
                DaoSession session = handler.getDaoSession();
                Device device = DBHelper.getDevice(getDevice(), session);
                User user = DBHelper.getUser(session);
                CmfSpo2SampleProvider sampleProvider = new CmfSpo2SampleProvider(getDevice(), session);
                for (CmfSpo2Sample sample2 : arrayList) {
                    sample2.setDevice(device);
                    sample2.setUser(user);
                }
                LOG.debug("Will persist {} spo2 samples", Integer.valueOf(arrayList.size()));
                sampleProvider.addSamples(arrayList);
                if (handler != null) {
                    handler.close();
                }
            } finally {
            }
        } catch (Exception e) {
            C2505GB.toast(getContext(), "Error saving spo2 samples", 1, 3, e);
        }
    }

    private void handleWorkoutSummary(byte[] payload) {
        int bytesPerWorkout;
        if (payload.length % 32 == 0) {
            bytesPerWorkout = 32;
        } else {
            int bytesPerWorkout2 = payload.length;
            if (bytesPerWorkout2 % 54 == 0) {
                bytesPerWorkout = 54;
            } else {
                LOG.error("Workout summary payload size {} not divisible by 32 or 54", Integer.valueOf(payload.length));
                return;
            }
        }
        LOG.debug("Got {} workout summary samples", Integer.valueOf(payload.length / bytesPerWorkout));
        ByteBuffer buf = ByteBuffer.wrap(payload).order(ByteOrder.LITTLE_ENDIAN);
        CmfWorkoutSummaryParser summaryParser = new CmfWorkoutSummaryParser(getDevice());
        while (buf.remaining() > 0) {
            byte[] summaryBytes = new byte[bytesPerWorkout];
            buf.get(summaryBytes);
            BaseActivitySummary summary = new BaseActivitySummary();
            summary.setRawSummaryData(summaryBytes);
            summary.setActivityKind(ActivityKind.UNKNOWN.getCode());
            try {
                BaseActivitySummary summary2 = summaryParser.parseBinaryData(summary, true);
                if (summary2 == null) {
                    LOG.error("Workout summary is null");
                    return;
                }
                summary2.setSummaryData(null);
                try {
                    DBHandler dbHandler = GBApplication.acquireDB();
                    try {
                        DaoSession session = dbHandler.getDaoSession();
                        Device device = DBHelper.getDevice(getDevice(), session);
                        User user = DBHelper.getUser(session);
                        summary2.setDevice(device);
                        summary2.setUser(user);
                        LOG.debug("Persisting workout summary for {}", summary2.getStartTime());
                        session.getBaseActivitySummaryDao().insertOrReplace(summary2);
                        if (dbHandler != null) {
                            dbHandler.close();
                        }
                        if (summaryBytes[30] == 1) {
                            this.activitiesWithGps.add(summary2);
                        }
                    } finally {
                    }
                } catch (Exception e) {
                    C2505GB.toast(getContext(), "Error saving activity summary", 1, 3, e);
                    return;
                }
            } catch (Exception e2) {
                LOG.error("Failed to parse workout summary", (Throwable) e2);
                C2505GB.toast(getContext(), "Failed to parse workout summary", 1, 3, e2);
                return;
            }
        }
    }

    private void handleWorkoutGps(byte[] payload) {
        if (payload.length % 12 != 0) {
            LOG.error("Workout gps payload size {} not divisible by 12", Integer.valueOf(payload.length));
            return;
        }
        LOG.debug("Got {} workout gps samples", Integer.valueOf(payload.length / 12));
        ByteBuffer buf = ByteBuffer.wrap(payload).order(ByteOrder.LITTLE_ENDIAN);
        ArrayList<CmfWorkoutGpsSample> arrayList = new ArrayList();
        while (buf.remaining() > 0) {
            CmfWorkoutGpsSample sample = new CmfWorkoutGpsSample();
            sample.setTimestamp(buf.getInt() * 1000);
            sample.setLongitude(Integer.valueOf(buf.getInt()));
            sample.setLatitude(Integer.valueOf(buf.getInt()));
            arrayList.add(sample);
        }
        try {
            DBHandler handler = GBApplication.acquireDB();
            try {
                DaoSession session = handler.getDaoSession();
                Device device = DBHelper.getDevice(getDevice(), session);
                User user = DBHelper.getUser(session);
                CmfWorkoutGpsSampleProvider sampleProvider = new CmfWorkoutGpsSampleProvider(getDevice(), session);
                for (CmfWorkoutGpsSample sample2 : arrayList) {
                    sample2.setDevice(device);
                    sample2.setUser(user);
                }
                LOG.debug("Will persist {} workout gps samples", Integer.valueOf(arrayList.size()));
                sampleProvider.addSamples(arrayList);
                if (handler != null) {
                    handler.close();
                }
            } finally {
            }
        } catch (Exception e) {
            C2505GB.toast(getContext(), "Error saving workout gps samples", 1, 3, e);
        }
    }

    private void processActivitiesWithGps() {
        LOG.debug("There are {} activities with gps to process", Integer.valueOf(this.activitiesWithGps.size()));
        for (BaseActivitySummary summary : this.activitiesWithGps) {
            processGps(summary);
        }
        this.activitiesWithGps.clear();
        getDevice().unsetBusyTask();
        C2505GB.signalActivityDataFinish(getDevice());
        C2505GB.updateTransferNotification(null, "", false, 100, getContext());
    }

    private void processGps(BaseActivitySummary summary) {
        File gpxFile;
        ActivityTrack activityTrack = buildActivityTrack(summary);
        if (activityTrack == null || (gpxFile = exportGpx(summary, activityTrack)) == null) {
            return;
        }
        try {
            DBHandler dbHandler = GBApplication.acquireDB();
            try {
                DaoSession session = dbHandler.getDaoSession();
                Device device = DBHelper.getDevice(this.mSupport.getDevice(), session);
                User user = DBHelper.getUser(session);
                BaseActivitySummaryDao summaryDao = session.getBaseActivitySummaryDao();
                QueryBuilder<BaseActivitySummary> qb = summaryDao.queryBuilder();
                qb.where(BaseActivitySummaryDao.Properties.StartTime.m411eq(summary.getStartTime()), new WhereCondition[0]);
                qb.where(BaseActivitySummaryDao.Properties.DeviceId.m411eq(device.getId()), new WhereCondition[0]);
                qb.where(BaseActivitySummaryDao.Properties.UserId.m411eq(user.getId()), new WhereCondition[0]);
                List<BaseActivitySummary> summaries = qb.build().list();
                if (summaries.isEmpty()) {
                    LOG.warn("Failed to find existing summary in db - this should never happen");
                    if (dbHandler != null) {
                        dbHandler.close();
                        return;
                    }
                    return;
                }
                if (summaries.size() > 1) {
                    LOG.warn("Found multiple summaries in db - this should never happen");
                }
                BaseActivitySummary summaryToUpdate = summaries.get(0);
                summaryToUpdate.setGpxTrack(gpxFile.getAbsolutePath());
                session.getBaseActivitySummaryDao().insertOrReplace(summaryToUpdate);
                if (dbHandler != null) {
                    dbHandler.close();
                }
            } finally {
            }
        } catch (Exception e) {
            LOG.error("Failed to update summary with gpx path", (Throwable) e);
        }
    }

    private File exportGpx(BaseActivitySummary summary, ActivityTrack activityTrack) {
        GPXExporter exporter = new GPXExporter();
        String gpxFileName = FileUtils.makeValidFileName("saverawatch-" + DateTimeUtils.formatIso8601(summary.getStartTime()) + ".gpx");
        try {
            File gpxTargetFile = new File(FileUtils.getExternalFilesDir(), gpxFileName);
            try {
                exporter.performExport(activityTrack, gpxTargetFile);
                return gpxTargetFile;
            } catch (ActivityTrackExporter.GPXTrackEmptyException e) {
                LOG.warn("Gpx is empty");
                return null;
            } catch (IOException e2) {
                LOG.error("Failed to write gpx", (Throwable) e2);
                return null;
            }
        } catch (IOException e3) {
            LOG.error("Failed to get external files dir", (Throwable) e3);
            return null;
        }
    }

    private ActivityTrack buildActivityTrack(BaseActivitySummary summary) {
        ActivityTrack track = new ActivityTrack();
        track.setUser(summary.getUser());
        track.setDevice(summary.getDevice());
        track.setName(createActivityName(summary));
        try {
            DBHandler handler = GBApplication.acquireDB();
            try {
                DaoSession session = handler.getDaoSession();
                CmfWorkoutGpsSampleProvider gpsSampleProvider = new CmfWorkoutGpsSampleProvider(getDevice(), session);
                List<CmfWorkoutGpsSample> gpsSamples = gpsSampleProvider.getAllSamples(summary.getStartTime().getTime(), summary.getEndTime().getTime());
                CmfHeartRateSampleProvider hrSampleProvider = new CmfHeartRateSampleProvider(getDevice(), session);
                List<CmfHeartRateSample> hrSamples = new ArrayList<>(hrSampleProvider.getAllSamples(summary.getStartTime().getTime(), summary.getEndTime().getTime()));
                if (handler != null) {
                    handler.close();
                }
                Collections.sort(hrSamples, new Comparator() { // from class: id.icapps.savera.service.devices.cmfwatchpro.CmfActivitySync$$ExternalSyntheticLambda0
                    @Override // java.util.Comparator
                    public final int compare(Object obj, Object obj2) {
                        int compare;
                        compare = Long.compare(((CmfHeartRateSample) obj).getTimestamp(), ((CmfHeartRateSample) obj2).getTimestamp());
                        return compare;
                    }
                });
                for (CmfWorkoutGpsSample gpsSample : gpsSamples) {
                    ActivityPoint ap = new ActivityPoint(new Date(gpsSample.getTimestamp()));
                    GPSCoordinate coordinate = new GPSCoordinate(gpsSample.getLongitude().intValue() / 1.0E7d, gpsSample.getLatitude().intValue() / 1.0E7d);
                    ap.setLocation(coordinate);
                    CmfHeartRateSample hrSample = findNearestSample(hrSamples, gpsSample.getTimestamp());
                    if (hrSample != null) {
                        ap.setHeartRate(hrSample.getHeartRate());
                    }
                    track.addTrackPoint(ap);
                }
                return track;
            } finally {
            }
        } catch (Exception e) {
            LOG.error("Error while building activity track", (Throwable) e);
            return null;
        }
    }

    private CmfHeartRateSample findNearestSample(List<CmfHeartRateSample> samples, long timestamp) {
        if (samples.isEmpty()) {
            return null;
        }
        if (timestamp < samples.get(0).getTimestamp()) {
            return samples.get(0);
        }
        if (timestamp > samples.get(samples.size() - 1).getTimestamp()) {
            return samples.get(samples.size() - 1);
        }
        int start = 0;
        int end = samples.size() - 1;
        while (start <= end) {
            int mid = (start + end) / 2;
            if (timestamp < samples.get(mid).getTimestamp()) {
                end = mid - 1;
            } else if (timestamp > samples.get(mid).getTimestamp()) {
                start = mid + 1;
            } else {
                return samples.get(mid);
            }
        }
        if (samples.get(start).getTimestamp() - timestamp < timestamp - samples.get(end).getTimestamp()) {
            return samples.get(start);
        }
        return samples.get(end);
    }

    protected static String createActivityName(BaseActivitySummary summary) {
        String name = summary.getName();
        String nameText = "";
        Long id2 = summary.getId();
        if (name != null) {
            nameText = name + " - ";
        }
        return nameText + id2;
    }

    private Context getContext() {
        return this.mSupport.getContext();
    }

    private GBDevice getDevice() {
        return this.mSupport.getDevice();
    }
}
