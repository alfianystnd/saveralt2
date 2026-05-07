package id.icapps.savera.service.devices.huawei;

import ch.qos.logback.core.net.SyslogConstants;
import de.greenrobot.dao.query.CloseableListIterator;
import de.greenrobot.dao.query.QueryBuilder;
import de.greenrobot.dao.query.WhereCondition;
import id.icapps.savera.C1661R;
import id.icapps.savera.GBApplication;
import id.icapps.savera.activities.SettingsActivity;
import id.icapps.savera.activities.workouts.entries.ActivitySummaryTableRowEntry;
import id.icapps.savera.activities.workouts.entries.ActivitySummaryValue;
import id.icapps.savera.database.DBHandler;
import id.icapps.savera.database.DBHelper;
import id.icapps.savera.devices.hplus.HPlusWeatherCode;
import id.icapps.savera.devices.huawei.packets.Workout;
import id.icapps.savera.devices.miband.MiBandConst;
import id.icapps.savera.entities.BaseActivitySummary;
import id.icapps.savera.entities.DaoSession;
import id.icapps.savera.entities.Device;
import id.icapps.savera.entities.HuaweiWorkoutDataSample;
import id.icapps.savera.entities.HuaweiWorkoutDataSampleDao;
import id.icapps.savera.entities.HuaweiWorkoutPaceSample;
import id.icapps.savera.entities.HuaweiWorkoutPaceSampleDao;
import id.icapps.savera.entities.HuaweiWorkoutSummarySample;
import id.icapps.savera.entities.HuaweiWorkoutSummarySampleDao;
import id.icapps.savera.entities.User;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.ActivityKind;
import id.icapps.savera.model.ActivitySummaryData;
import id.icapps.savera.model.ActivitySummaryEntries;
import id.icapps.savera.model.ActivitySummaryParser;
import id.icapps.savera.model.ActivityUser;
import id.icapps.savera.util.C2505GB;
import id.icapps.savera.util.StringUtils;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Date;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import p010j$.util.Optional;

/* loaded from: classes3.dex */
public class HuaweiWorkoutGbParser implements ActivitySummaryParser {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) HuaweiWorkoutGbParser.class);
    private final GBDevice gbDevice;

    public HuaweiWorkoutGbParser(GBDevice gbDevice) {
        this.gbDevice = gbDevice;
    }

    @Override // id.icapps.savera.model.ActivitySummaryParser
    public BaseActivitySummary parseBinaryData(BaseActivitySummary summary, boolean forDetails) {
        DBHandler db;
        DaoSession session;
        List<HuaweiWorkoutSummarySample> huaweiSummaries;
        if (!forDetails) {
            return summary;
        }
        try {
            db = GBApplication.acquireDB();
            try {
                session = db.getDaoSession();
                Device device = DBHelper.getDevice(this.gbDevice, session);
                User user = DBHelper.getUser(session);
                QueryBuilder<HuaweiWorkoutSummarySample> qb = session.getHuaweiWorkoutSummarySampleDao().queryBuilder();
                qb.where(HuaweiWorkoutSummarySampleDao.Properties.StartTimestamp.m411eq(Long.valueOf(summary.getStartTime().getTime() / 1000)), new WhereCondition[0]);
                qb.where(HuaweiWorkoutSummarySampleDao.Properties.DeviceId.m411eq(device.getId()), new WhereCondition[0]);
                qb.where(HuaweiWorkoutSummarySampleDao.Properties.UserId.m411eq(user.getId()), new WhereCondition[0]);
                huaweiSummaries = qb.build().list();
            } finally {
            }
        } catch (Exception e) {
            LOG.error("Failed to update summary");
        }
        if (huaweiSummaries.isEmpty()) {
            LOG.warn("Failed to find huawei summary for {}", summary.getStartTime());
            if (db != null) {
                db.close();
            }
            return summary;
        }
        updateBaseSummary(session, huaweiSummaries.get(0), summary);
        if (db != null) {
            db.close();
        }
        return summary;
    }

    /* loaded from: classes3.dex */
    public enum HuaweiActivityType {
        RUNNING(1, ActivityKind.RUNNING),
        WALKING(2, ActivityKind.WALKING),
        CYCLING(3, ActivityKind.CYCLING),
        INDOOR_RUN(5, ActivityKind.INDOOR_RUNNING),
        POOL_SWIM(6, ActivityKind.POOL_SWIM),
        INDOOR_CYCLE(7, ActivityKind.INDOOR_CYCLING),
        OPEN_WATER_SWIM(8, ActivityKind.SWIMMING_OPENWATER),
        INDOOR_WALK(13, ActivityKind.INDOOR_WALKING),
        JUMP_ROPING(21, ActivityKind.JUMP_ROPING),
        PING_PONG(128, ActivityKind.PINGPONG),
        BADMINTON(129, ActivityKind.BADMINTON),
        TENNIS(130, ActivityKind.TENNIS),
        SOCCER(131, ActivityKind.SOCCER),
        BASKETBALL(132, ActivityKind.BASKETBALL),
        VOLLEYBALL(133, ActivityKind.VOLLEYBALL),
        ELLIPTICAL_TRAINER(134, ActivityKind.ELLIPTICAL_TRAINER),
        ROWING_MACHINE(135, ActivityKind.ROWING_MACHINE),
        STEPPER(SyslogConstants.LOG_LOCAL1, ActivityKind.STEPPER),
        YOGA(137, ActivityKind.YOGA),
        PILATES(138, ActivityKind.PILATES),
        AEROBICS(139, ActivityKind.AEROBICS),
        STRENGTH_TRAINING(140, ActivityKind.STRENGTH_TRAINING),
        SPINNING(141, ActivityKind.SPINNING),
        AIR_WALKER(142, ActivityKind.AIR_WALKER),
        HIIT(143, ActivityKind.HIIT),
        CROSSFIT(145, ActivityKind.CROSSFIT),
        FUNCTIONAL_TRAINING(146, ActivityKind.FUNCTIONAL_TRAINING),
        PHYSICAL_TRAINING(147, ActivityKind.PHYSICAL_TRAINING),
        TAEKWONDO(148, ActivityKind.TAEKWONDO),
        BOXING(149, ActivityKind.BOXING),
        FREE_SPARRING(150, ActivityKind.FREE_SPARRING),
        KARATE(151, ActivityKind.KARATE),
        FENCING(SyslogConstants.LOG_LOCAL3, ActivityKind.FENCING),
        BELLY_DANCE(HPlusWeatherCode.PARTLY_CLOUDY_NIGHT, ActivityKind.BELLY_DANCE),
        JAZZ_DANCE(HPlusWeatherCode.OVERCAST_NIGHT, ActivityKind.JAZZ_DANCE),
        LATIN_DANCE(155, ActivityKind.LATIN_DANCE),
        BALLET(156, ActivityKind.BALLET),
        CORE_TRAINING(157, ActivityKind.CORE_TRAINING),
        BODY_COMBAT(158, ActivityKind.BODY_COMBAT),
        KENDO(159, ActivityKind.KENDO),
        SINGLE_BAR(SyslogConstants.LOG_LOCAL4, ActivityKind.HORIZONTAL_BAR),
        PARALLEL_BARS(161, ActivityKind.PARALLEL_BARS),
        STREET_DANCE(162, ActivityKind.STREET_DANCE),
        ROLLER_SKATING(163, ActivityKind.ROLLER_SKATING),
        MARTIAL_ARTS(164, ActivityKind.MARTIAL_ARTS),
        PLAZA_DANCING(165, ActivityKind.PLAZA_DANCING),
        TAI_CHI(166, ActivityKind.TAI_CHI),
        DANCE(167, ActivityKind.DANCE),
        HULA_HOOP(SyslogConstants.LOG_LOCAL5, ActivityKind.HULA_HOOP),
        FRISBEE(169, ActivityKind.FRISBEE),
        DARTS(170, ActivityKind.DARTS),
        ARCHERY(171, ActivityKind.ARCHERY),
        HORSE_RIDING(172, ActivityKind.HORSE_RIDING),
        LASER_TAG(173, ActivityKind.LASER_TAG),
        KITE_FLYING(174, ActivityKind.KITE_FLYING),
        TUG_OF_WAR(ActivityUser.defaultUserHeightCm, ActivityKind.TUG_OF_WAR),
        SWINGING(SyslogConstants.LOG_LOCAL6, ActivityKind.SWING),
        STAIR_CLIMBING(177, ActivityKind.STAIRS),
        OBSTACLE_RACE(178, ActivityKind.OBSTACLE_RACE),
        BILLIARD_POOL(179, ActivityKind.BILLIARD_POOL),
        BOWLING(180, ActivityKind.BOWLING),
        SHUTTLECOCK(181, ActivityKind.SHUTTLECOCK),
        HANDBALL(182, ActivityKind.HANDBALL),
        BASEBALL(183, ActivityKind.BASEBALL),
        SOFTBALL(SyslogConstants.LOG_LOCAL7, ActivityKind.SOFTBALL),
        CRICKET(185, ActivityKind.CRICKET),
        RUGBY(186, ActivityKind.RUGBY),
        BEACH_SOCCER(187, ActivityKind.BEACH_SOCCER),
        BEACH_VOLLEYBALL(188, ActivityKind.BEACH_VOLLEYBALL),
        GATEBALL(189, ActivityKind.GATEBALL),
        HOCKEY(190, ActivityKind.HOCKEY),
        SQUASH(191, ActivityKind.SQUASH),
        SEPAK_TAKRAW(192, ActivityKind.SEPAK_TAKRAW),
        DODGEBALL(193, ActivityKind.DODGEBALL),
        SAILING(194, ActivityKind.SAILING),
        SURFING(195, ActivityKind.SURFING),
        FISHING(196, ActivityKind.FISHING),
        RAFTING(197, ActivityKind.RAFTING),
        DRAGON_BOATING(198, ActivityKind.DRAGON_BOAT),
        CANOEING(199, ActivityKind.CANOEING),
        ROWING(200, ActivityKind.ROWING),
        WATER_SCOOTER(201, ActivityKind.WATER_SCOOTER),
        STAND_UP_PADDLEBOARDING(202, ActivityKind.STAND_UP_PADDLEBOARDING),
        ICE_SKATING(203, ActivityKind.ICE_SKATING),
        ICE_HOCKEY(204, ActivityKind.ICE_HOCKEY),
        CURLING(205, ActivityKind.CURLING),
        BOBSLEIGH(206, ActivityKind.BOBSLEIGH),
        SLEDDING(207, ActivityKind.SLEDDING),
        BIATHLON(208, ActivityKind.BIATHLON),
        SKATEBOARDING(209, ActivityKind.SKATEBOARDING),
        ROCK_CLIMBING(210, ActivityKind.ROCK_CLIMBING),
        BUNGEE_JUMPING(211, ActivityKind.BUNGEE_JUMPING),
        PARKOUR(212, ActivityKind.PARKOUR),
        BMX(213, ActivityKind.BMX),
        ORIENTEERING(214, ActivityKind.ORIENTEERING),
        PARACHUTING(215, ActivityKind.PARACHUTING),
        MOTOR_AUTO_RACING(216, ActivityKind.AUTO_RACING),
        ESPORTS(223, ActivityKind.ESPORTS),
        PADEL(224, ActivityKind.PADEL),
        OTHER(255, ActivityKind.EXERCISE);

        private final ActivityKind activityKind;
        private final byte type;

        HuaweiActivityType(int type, ActivityKind activityKind) {
            this.type = (byte) type;
            this.activityKind = activityKind;
        }

        public ActivityKind getActivityKind() {
            return this.activityKind;
        }

        public byte getType() {
            return this.type;
        }

        public static Optional<HuaweiActivityType> fromByte(byte type) {
            for (HuaweiActivityType value : values()) {
                if (value.getType() == type) {
                    return Optional.m816of(value);
                }
            }
            return Optional.empty();
        }
    }

    public void parseAllWorkouts() {
        parseUnknownWorkoutData();
        try {
            DBHandler db = GBApplication.acquireDB();
            try {
                DaoSession session = db.getDaoSession();
                QueryBuilder<HuaweiWorkoutSummarySample> qb = session.getHuaweiWorkoutSummarySampleDao().queryBuilder();
                Iterator<HuaweiWorkoutSummarySample> it = qb.listLazy().iterator();
                while (it.hasNext()) {
                    HuaweiWorkoutSummarySample summary = it.next();
                    parseWorkout(session, summary.getWorkoutId(), summary.getDeviceId());
                }
                if (db != null) {
                    db.close();
                }
            } finally {
            }
        } catch (Exception e) {
            C2505GB.toast("Exception parsing workouts", 0, 3, e);
            LOG.error("Exception parsing workouts", (Throwable) e);
        }
    }

    private static void parseUnknownWorkoutData() {
        DBHandler dbHandler;
        Throwable th;
        byte[] dataErrorHex;
        try {
            DBHandler dbHandler2 = GBApplication.acquireDB();
            try {
                QueryBuilder<HuaweiWorkoutDataSample> qb = dbHandler2.getDaoSession().getHuaweiWorkoutDataSampleDao().queryBuilder().where(HuaweiWorkoutDataSampleDao.Properties.DataErrorHex.notEq(""), new WhereCondition[0]);
                Iterator<HuaweiWorkoutDataSample> it = qb.build().listLazy().iterator();
                while (it.hasNext()) {
                    HuaweiWorkoutDataSample sample = it.next();
                    byte[] data = C2505GB.hexStringToByteArray(new String(sample.getDataErrorHex()));
                    Workout.WorkoutData.Response response = new Workout.WorkoutData.Response(data);
                    Iterator<Workout.WorkoutData.Response.Data> it2 = response.dataList.iterator();
                    while (it2.hasNext()) {
                        Workout.WorkoutData.Response.Data responseData = it2.next();
                        if (responseData.unknownData == null) {
                            dataErrorHex = null;
                        } else {
                            byte[] dataErrorHex2 = responseData.unknownData;
                            dataErrorHex = StringUtils.bytesToHex(dataErrorHex2).getBytes(StandardCharsets.UTF_8);
                        }
                        QueryBuilder<HuaweiWorkoutDataSample> qb2 = qb;
                        Iterator<HuaweiWorkoutDataSample> it3 = it;
                        HuaweiWorkoutDataSample sample2 = sample;
                        byte[] data2 = data;
                        Workout.WorkoutData.Response response2 = response;
                        Iterator<Workout.WorkoutData.Response.Data> it4 = it2;
                        dbHandler = dbHandler2;
                        try {
                            HuaweiWorkoutDataSample dataSample = new HuaweiWorkoutDataSample(sample.getWorkoutId(), responseData.timestamp, responseData.heartRate, responseData.speed, responseData.stepRate, responseData.cadence, responseData.stepLength, responseData.groundContactTime, responseData.impact, responseData.swingAngle, responseData.foreFootLanding, responseData.midFootLanding, responseData.backFootLanding, responseData.eversionAngle, responseData.swolf, responseData.strokeRate, dataErrorHex, responseData.calories, responseData.cyclingPower, responseData.frequency, responseData.altitude);
                            dbHandler.getDaoSession().getHuaweiWorkoutDataSampleDao().insertOrReplace(dataSample);
                            qb = qb2;
                            it = it3;
                            sample = sample2;
                            data = data2;
                            response = response2;
                            it2 = it4;
                            dbHandler2 = dbHandler;
                        } catch (Throwable th2) {
                            th = th2;
                            if (dbHandler == null) {
                                throw th;
                            }
                            try {
                                dbHandler.close();
                                throw th;
                            } catch (Throwable th3) {
                                th.addSuppressed(th3);
                                throw th;
                            }
                        }
                    }
                }
                DBHandler dbHandler3 = dbHandler2;
                if (dbHandler3 != null) {
                    dbHandler3.close();
                }
            } catch (Throwable th4) {
                dbHandler = dbHandler2;
                th = th4;
            }
        } catch (Exception e) {
            C2505GB.toast("Exception parsing unknown workout data", 0, 3, e);
            LOG.error("Exception parsing unknown workout data", (Throwable) e);
        }
    }

    /* JADX WARN: Generic types in debug info not equals: j$.util.Optional != java.util.Optional<id.icapps.savera.service.devices.huawei.HuaweiWorkoutGbParser$HuaweiActivityType> */
    public static ActivityKind huaweiTypeToGbType(byte huaweiType) {
        Optional<HuaweiActivityType> fromByte = HuaweiActivityType.fromByte(huaweiType);
        if (fromByte.isPresent()) {
            return fromByte.get().getActivityKind();
        }
        return ActivityKind.UNKNOWN;
    }

    public void parseWorkout(Long workoutId) {
        LOG.debug("Parsing workout ID {}", workoutId);
        if (workoutId == null) {
            return;
        }
        try {
            DBHandler db = GBApplication.acquireDB();
            try {
                DaoSession session = db.getDaoSession();
                Device device = DBHelper.getDevice(this.gbDevice, session);
                parseWorkout(session, workoutId, device.getId().longValue());
                if (db != null) {
                    db.close();
                }
            } finally {
            }
        } catch (Exception e) {
            C2505GB.toast("Exception parsing workout data", 0, 3, e);
            LOG.error("Exception parsing workout data", (Throwable) e);
        }
    }

    public void parseWorkout(DaoSession session, Long workoutId, long deviceId) {
        if (workoutId == null) {
            return;
        }
        QueryBuilder<HuaweiWorkoutSummarySample> qbSummary = session.getHuaweiWorkoutSummarySampleDao().queryBuilder().where(HuaweiWorkoutSummarySampleDao.Properties.WorkoutId.m411eq(workoutId), new WhereCondition[0]);
        List<HuaweiWorkoutSummarySample> summarySamples = qbSummary.build().list();
        if (summarySamples.size() != 1) {
            return;
        }
        HuaweiWorkoutSummarySample summary = summarySamples.get(0);
        BaseActivitySummary baseSummary = ActivitySummaryParser.CC.findOrCreateBaseActivitySummary(session, deviceId, summary.getStartTimestamp());
        updateBaseSummary(session, summary, baseSummary);
        session.getBaseActivitySummaryDao().insertOrReplace(baseSummary);
    }

    public void updateBaseSummary(DaoSession session, HuaweiWorkoutSummarySample summary, BaseActivitySummary baseSummary) {
        ActivityKind type;
        String str;
        String str2;
        String str3;
        Throwable th;
        BaseActivitySummary baseActivitySummary;
        Integer summaryMinAltitude;
        int paceSum;
        int speed;
        int avgAltitude;
        int minAltitude;
        Integer summaryMinAltitude2;
        String str4 = "";
        try {
            QueryBuilder<HuaweiWorkoutDataSample> qbData = session.getHuaweiWorkoutDataSampleDao().queryBuilder().where(HuaweiWorkoutDataSampleDao.Properties.WorkoutId.m411eq(summary.getWorkoutId()), new WhereCondition[0]);
            List<HuaweiWorkoutDataSample> dataSamples = qbData.build().list();
            QueryBuilder<HuaweiWorkoutPaceSample> qbPace = session.getHuaweiWorkoutPaceSampleDao().queryBuilder().orderAsc(HuaweiWorkoutPaceSampleDao.Properties.PaceIndex).where(HuaweiWorkoutPaceSampleDao.Properties.WorkoutId.m411eq(summary.getWorkoutId()), new WhereCondition[0]);
            ActivityKind type2 = huaweiTypeToGbType(summary.getType());
            ActivitySummaryData summaryData = new ActivitySummaryData();
            summaryData.add(ActivitySummaryEntries.CALORIES_BURNT, Integer.valueOf(summary.getCalories()), ActivitySummaryEntries.UNIT_KCAL);
            summaryData.add(ActivitySummaryEntries.DISTANCE_METERS, Integer.valueOf(summary.getDistance()), ActivitySummaryEntries.UNIT_METERS);
            summaryData.add("steps", Integer.valueOf(summary.getStepCount()), ActivitySummaryEntries.UNIT_STEPS);
            summaryData.add(ActivitySummaryEntries.ACTIVE_SECONDS, Integer.valueOf(summary.getDuration()), ActivitySummaryEntries.UNIT_SECONDS);
            summaryData.add("status", Integer.valueOf(summary.getStatus() & 255), "");
            summaryData.add(ActivitySummaryEntries.TYPE, Integer.valueOf(summary.getType() & 255), "");
            if (summary.getStrokes() != -1) {
                summaryData.add(ActivitySummaryEntries.STROKES, Short.valueOf(summary.getStrokes()), ActivitySummaryEntries.UNIT_STROKES);
            }
            if (summary.getAvgStrokeRate() != -1) {
                summaryData.add(ActivitySummaryEntries.STROKE_RATE_AVG, Short.valueOf(summary.getAvgStrokeRate()), "");
            }
            if (summary.getPoolLength() != -1) {
                summaryData.add(ActivitySummaryEntries.LANE_LENGTH, Short.valueOf(summary.getPoolLength()), ActivitySummaryEntries.UNIT_CM);
            }
            if (summary.getLaps() != -1) {
                summaryData.add("laps", Short.valueOf(summary.getLaps()), ActivitySummaryEntries.UNIT_LAPS);
            }
            short avgSwolf = summary.getAvgSwolf();
            String str5 = ActivitySummaryEntries.SWOLF_AVG;
            if (avgSwolf != -1) {
                summaryData.add(ActivitySummaryEntries.SWOLF_AVG, Short.valueOf(summary.getAvgSwolf()), "");
            }
            if (summary.getWorkoutLoad() > 0) {
                summaryData.add(ActivitySummaryEntries.WORKOUT_LOAD, Integer.valueOf(summary.getWorkoutLoad()), "");
            }
            if (summary.getWorkoutAerobicEffect() <= 0) {
                type = type2;
            } else {
                type = type2;
                summaryData.add(ActivitySummaryEntries.TRAINING_EFFECT_AEROBIC, Double.valueOf(summary.getWorkoutAerobicEffect() / 10.0d), "");
            }
            if (summary.getWorkoutAnaerobicEffect() >= 0) {
                summaryData.add(ActivitySummaryEntries.TRAINING_EFFECT_ANAEROBIC, Double.valueOf(summary.getWorkoutAnaerobicEffect() / 10.0d), "");
            }
            if (summary.getRecoveryTime() > 0) {
                summaryData.add(ActivitySummaryEntries.RECOVERY_TIME, Double.valueOf(summary.getRecoveryTime() / 60.0d), ActivitySummaryEntries.UNIT_HOURS);
            }
            Integer summaryMinAltitude3 = summary.getMinAltitude();
            Integer summaryMaxAltitude = summary.getMaxAltitude();
            Integer elevationGain = summary.getElevationGain();
            Integer elevationLoss = summary.getElevationLoss();
            try {
                int maxCyclingPower = summary.getMinHeartRatePeak() & 255;
                int minCyclingPower = summary.getMaxHeartRatePeak() & 255;
                boolean unknownData = false;
                if (dataSamples.isEmpty()) {
                    str = ActivitySummaryEntries.UNIT_METERS;
                    str2 = "";
                    str3 = ActivitySummaryEntries.UNIT_BPM;
                } else {
                    int speed2 = 0;
                    int speedCount = 0;
                    boolean stepRatePresent = false;
                    int stepRate = 0;
                    int avgStepRate = 0;
                    int cadence = 0;
                    int cadenceCount = 0;
                    int stepLength = 0;
                    int stepLengthCount = 0;
                    int groundContactTime = 0;
                    int groundContactTimeCount = 0;
                    int impact = 0;
                    int impactCount = 0;
                    int swingAngle = 0;
                    int swingAngleCount = 0;
                    boolean footLandingPresent = false;
                    int foreFootLanding = 0;
                    int midFootLanding = 0;
                    int backFootLanding = 0;
                    int eversionAngle = 0;
                    int eversionAngleCount = 0;
                    int swolf = 0;
                    int swolfCount = 0;
                    int strokeRate = 0;
                    int strokeRateCount = 0;
                    int heartRate = 0;
                    int heartRateCount = 0;
                    int sumCalories = 0;
                    int cyclingPower = 0;
                    int cyclingPowerCount = 0;
                    int avgAltitude2 = 0;
                    int altitudeCount = 0;
                    Integer previousAlt = null;
                    int sumAltitudeUp = 0;
                    int sumAltitudeDown = 0;
                    int minHeartRatePeak = maxCyclingPower;
                    int maxCyclingPower2 = 0;
                    int maxHeartRate = 0;
                    int minHeartRate = Integer.MAX_VALUE;
                    int minAltitude2 = Integer.MAX_VALUE;
                    int maxStrokeRate = 0;
                    int minSwolf = 0;
                    int maxAltitude = Integer.MIN_VALUE;
                    int maxImpact = 0;
                    int maxHeartRatePeak = minCyclingPower;
                    int minCyclingPower2 = Integer.MAX_VALUE;
                    Integer summaryMaxAltitude2 = summaryMaxAltitude;
                    int maxSwolf = 0;
                    Integer elevationGain2 = elevationGain;
                    int maxEversionAngle = 0;
                    for (HuaweiWorkoutDataSample dataSample : dataSamples) {
                        String str6 = str5;
                        String str7 = str4;
                        if (dataSample.getSpeed() != -1) {
                            speed2 += dataSample.getSpeed();
                            speedCount++;
                        }
                        if (dataSample.getStepRate() != -1) {
                            stepRate += dataSample.getStepRate();
                            stepRatePresent = true;
                        }
                        if (dataSample.getCadence() != -1) {
                            cadence += dataSample.getCadence();
                            cadenceCount++;
                        }
                        if (dataSample.getStepLength() != -1) {
                            stepLength += dataSample.getStepLength();
                            stepLengthCount++;
                        }
                        if (dataSample.getGroundContactTime() != -1) {
                            groundContactTime += dataSample.getGroundContactTime();
                            groundContactTimeCount++;
                        }
                        if (dataSample.getImpact() != -1) {
                            impact += dataSample.getImpact();
                            impactCount++;
                            if (dataSample.getImpact() > maxImpact) {
                                maxImpact = dataSample.getImpact();
                            }
                        }
                        if (dataSample.getSwingAngle() != -1) {
                            swingAngle += dataSample.getSwingAngle();
                            swingAngleCount++;
                        }
                        if (dataSample.getForeFootLanding() != -1) {
                            foreFootLanding += dataSample.getForeFootLanding();
                            footLandingPresent = true;
                        }
                        if (dataSample.getMidFootLanding() != -1) {
                            midFootLanding += dataSample.getMidFootLanding();
                            footLandingPresent = true;
                        }
                        if (dataSample.getBackFootLanding() != -1) {
                            backFootLanding += dataSample.getBackFootLanding();
                            footLandingPresent = true;
                        }
                        if (dataSample.getEversionAngle() != -1) {
                            eversionAngle += dataSample.getEversionAngle();
                            eversionAngleCount++;
                            if (dataSample.getEversionAngle() > maxEversionAngle) {
                                maxEversionAngle = dataSample.getEversionAngle();
                            }
                        }
                        if (dataSample.getSwolf() != -1) {
                            swolf += dataSample.getSwolf();
                            swolfCount++;
                            if (dataSample.getSwolf() > maxSwolf) {
                                maxSwolf = dataSample.getSwolf();
                            }
                            if (dataSample.getSwolf() < minSwolf) {
                                minSwolf = dataSample.getSwolf();
                            }
                        }
                        if (dataSample.getStrokeRate() != -1) {
                            strokeRate += dataSample.getStrokeRate();
                            strokeRateCount++;
                            if (dataSample.getStrokeRate() > maxStrokeRate) {
                                maxStrokeRate = dataSample.getStrokeRate();
                            }
                        }
                        if (dataSample.getHeartRate() != -1 && dataSample.getHeartRate() != 0) {
                            int hr = dataSample.getHeartRate() & 255;
                            heartRate += hr;
                            heartRateCount++;
                            if (hr > maxHeartRate) {
                                maxHeartRate = hr;
                            }
                            if (hr < minHeartRate) {
                                minHeartRate = hr;
                            }
                        }
                        if (dataSample.getCalories() != -1) {
                            sumCalories += dataSample.getCalories();
                        }
                        if (dataSample.getCyclingPower() != -1) {
                            int cp = dataSample.getCyclingPower();
                            cyclingPower += cp;
                            cyclingPowerCount++;
                            if (cp > maxCyclingPower2) {
                                maxCyclingPower2 = cp;
                            }
                            if (cp < minCyclingPower2) {
                                minCyclingPower2 = cp;
                            }
                        }
                        if (dataSample.getAltitude() != null) {
                            int alt = dataSample.getAltitude().intValue();
                            avgAltitude2 += alt;
                            altitudeCount++;
                            if (alt > maxAltitude) {
                                maxAltitude = alt;
                            }
                            if (alt < minAltitude2) {
                                minAltitude2 = alt;
                            }
                            if (previousAlt != null) {
                                if (alt > previousAlt.intValue()) {
                                    sumAltitudeUp += alt - previousAlt.intValue();
                                } else if (alt < previousAlt.intValue()) {
                                    sumAltitudeDown += previousAlt.intValue() - alt;
                                }
                            }
                            previousAlt = Integer.valueOf(alt);
                        }
                        if (dataSample.getDataErrorHex() != null) {
                            unknownData = true;
                        }
                        str5 = str6;
                        str4 = str7;
                    }
                    String str8 = str4;
                    String str9 = str5;
                    if (speedCount <= 0) {
                        speed = speed2;
                    } else {
                        speed = speed2 / speedCount;
                    }
                    if (cadenceCount > 0) {
                        cadence /= cadenceCount;
                    }
                    int maxAltitude2 = maxAltitude;
                    if (summary.getDuration() > 60) {
                        avgStepRate = stepRate / (summary.getDuration() / 60);
                    }
                    if (stepLengthCount > 0) {
                        stepLength /= stepLengthCount;
                    }
                    if (groundContactTimeCount > 0) {
                        groundContactTime /= groundContactTimeCount;
                    }
                    if (impactCount > 0) {
                        impact /= impactCount;
                    }
                    if (swingAngleCount > 0) {
                        swingAngle /= swingAngleCount;
                    }
                    if (eversionAngleCount > 0) {
                        eversionAngle /= eversionAngleCount;
                    }
                    if (swolfCount > 0) {
                        swolf /= swolfCount;
                    }
                    if (strokeRateCount > 0) {
                        strokeRate /= strokeRateCount;
                    }
                    if (heartRateCount > 0) {
                        heartRate /= heartRateCount;
                    }
                    if (cyclingPowerCount > 0) {
                        cyclingPower /= cyclingPowerCount;
                    }
                    if (altitudeCount <= 0) {
                        avgAltitude = avgAltitude2;
                    } else {
                        avgAltitude = avgAltitude2 / altitudeCount;
                    }
                    if (speedCount <= 0) {
                        minAltitude = minAltitude2;
                    } else {
                        minAltitude = minAltitude2;
                        summaryData.add(ActivitySummaryEntries.SPEED_AVG, Float.valueOf(speed / 10.0f), ActivitySummaryEntries.UNIT_METERS_PER_SECOND);
                    }
                    if (stepRatePresent) {
                        summaryData.add(ActivitySummaryEntries.STEP_RATE_SUM, Integer.valueOf(stepRate), ActivitySummaryEntries.UNIT_SPM);
                        summaryData.add(ActivitySummaryEntries.STEP_RATE_AVG, Integer.valueOf(avgStepRate), ActivitySummaryEntries.UNIT_SPM);
                    }
                    if (cadenceCount > 0) {
                        summaryData.add(ActivitySummaryEntries.CADENCE_AVG, Integer.valueOf(cadence), ActivitySummaryEntries.UNIT_SPM);
                    }
                    if (stepLengthCount > 0) {
                        summaryData.add(ActivitySummaryEntries.STEP_LENGTH_AVG, Integer.valueOf(stepLength), ActivitySummaryEntries.UNIT_CM);
                    }
                    if (groundContactTimeCount > 0) {
                        summaryData.add(ActivitySummaryEntries.GROUND_CONTACT_TIME_AVG, Integer.valueOf(groundContactTime), ActivitySummaryEntries.UNIT_MILLISECONDS);
                    }
                    if (impactCount > 0) {
                        summaryData.add(ActivitySummaryEntries.IMPACT_AVG, Integer.valueOf(impact), "g");
                        summaryData.add(ActivitySummaryEntries.IMPACT_MAX, Integer.valueOf(maxImpact), "g");
                    }
                    if (swingAngleCount > 0) {
                        summaryData.add(ActivitySummaryEntries.SWING_ANGLE_AVG, Integer.valueOf(swingAngle), ActivitySummaryEntries.UNIT_DEGREES);
                    }
                    if (!footLandingPresent) {
                        str2 = str8;
                    } else {
                        str2 = str8;
                        summaryData.add(ActivitySummaryEntries.FORE_FOOT_LANDINGS, Integer.valueOf(foreFootLanding), str2);
                        summaryData.add(ActivitySummaryEntries.MID_FOOT_LANDINGS, Integer.valueOf(midFootLanding), str2);
                        summaryData.add(ActivitySummaryEntries.BACK_FOOT_LANDINGS, Integer.valueOf(backFootLanding), str2);
                    }
                    if (eversionAngleCount > 0) {
                        summaryData.add(ActivitySummaryEntries.EVERSION_ANGLE_AVG, Integer.valueOf(eversionAngle), ActivitySummaryEntries.UNIT_DEGREES);
                        summaryData.add(ActivitySummaryEntries.EVERSION_ANGLE_MAX, Integer.valueOf(maxEversionAngle), ActivitySummaryEntries.UNIT_DEGREES);
                    }
                    if (swolfCount > 0) {
                        summaryData.add(str9, Integer.valueOf(swolf), str2);
                        summaryData.add(ActivitySummaryEntries.SWOLF_MAX, Integer.valueOf(maxSwolf), str2);
                        summaryData.add(ActivitySummaryEntries.SWOLF_MIN, Integer.valueOf(minSwolf), str2);
                    }
                    if (strokeRateCount > 0) {
                        summaryData.add(ActivitySummaryEntries.STROKE_RATE_AVG, Integer.valueOf(strokeRate), str2);
                        summaryData.add(ActivitySummaryEntries.STROKE_RATE_MAX, Integer.valueOf(maxStrokeRate), str2);
                    }
                    if (heartRateCount <= 0) {
                        str3 = ActivitySummaryEntries.UNIT_BPM;
                    } else {
                        Integer valueOf = Integer.valueOf(heartRate);
                        str3 = ActivitySummaryEntries.UNIT_BPM;
                        summaryData.add(ActivitySummaryEntries.HR_AVG, valueOf, str3);
                        if (minHeartRatePeak == 0) {
                            minHeartRatePeak = minHeartRate;
                        }
                        if (maxHeartRatePeak == 0) {
                            maxHeartRatePeak = maxHeartRate;
                        }
                    }
                    if (sumCalories > 0) {
                        summaryData.add(ActivitySummaryEntries.CALORIES_BURNT, Integer.valueOf(sumCalories), ActivitySummaryEntries.UNIT_KCAL);
                    }
                    if (cyclingPowerCount > 0) {
                        summaryData.add(ActivitySummaryEntries.CYCLING_POWER_AVERAGE, Integer.valueOf(cyclingPower), str2);
                        summaryData.add(ActivitySummaryEntries.CYCLING_POWER_MIN, Integer.valueOf(minCyclingPower2), str2);
                        summaryData.add(ActivitySummaryEntries.CYCLING_POWER_MAX, Integer.valueOf(maxCyclingPower2), str2);
                    }
                    if (altitudeCount <= 0) {
                        str = ActivitySummaryEntries.UNIT_METERS;
                        elevationGain = elevationGain2;
                        summaryMaxAltitude = summaryMaxAltitude2;
                        summaryMinAltitude3 = summaryMinAltitude3;
                        minCyclingPower = maxHeartRatePeak;
                        maxCyclingPower = minHeartRatePeak;
                    } else {
                        Float valueOf2 = Float.valueOf(avgAltitude / 10.0f);
                        str = ActivitySummaryEntries.UNIT_METERS;
                        summaryData.add(ActivitySummaryEntries.ALTITUDE_AVG, valueOf2, str);
                        if (summaryMinAltitude3 != null) {
                            summaryMinAltitude2 = summaryMinAltitude3;
                        } else {
                            summaryMinAltitude2 = Integer.valueOf(minAltitude);
                        }
                        if (summaryMaxAltitude2 == null) {
                            summaryMaxAltitude2 = Integer.valueOf(maxAltitude2);
                        }
                        if (elevationGain2 == null) {
                            elevationGain2 = Integer.valueOf(sumAltitudeUp);
                        }
                        if (elevationLoss != null) {
                            summaryMinAltitude3 = summaryMinAltitude2;
                            elevationGain = elevationGain2;
                            summaryMaxAltitude = summaryMaxAltitude2;
                            minCyclingPower = maxHeartRatePeak;
                            maxCyclingPower = minHeartRatePeak;
                        } else {
                            elevationLoss = Integer.valueOf(sumAltitudeDown);
                            summaryMinAltitude3 = summaryMinAltitude2;
                            elevationGain = elevationGain2;
                            summaryMaxAltitude = summaryMaxAltitude2;
                            minCyclingPower = maxHeartRatePeak;
                            maxCyclingPower = minHeartRatePeak;
                        }
                    }
                }
                if (maxCyclingPower > 0) {
                    summaryData.add(ActivitySummaryEntries.HR_MIN, Integer.valueOf(maxCyclingPower), str3);
                }
                if (minCyclingPower > 0) {
                    summaryData.add(ActivitySummaryEntries.HR_MAX, Integer.valueOf(minCyclingPower), str3);
                }
                if (summaryMinAltitude3 != null) {
                    summaryData.add(ActivitySummaryEntries.ALTITUDE_MIN, Float.valueOf(summaryMinAltitude3.intValue() / 10.0f), str);
                }
                if (summaryMaxAltitude != null) {
                    summaryData.add(ActivitySummaryEntries.ALTITUDE_MAX, Float.valueOf(summaryMaxAltitude.intValue() / 10.0f), str);
                }
                if (elevationGain != null) {
                    summaryData.add(ActivitySummaryEntries.ELEVATION_GAIN, Float.valueOf(elevationGain.intValue() / 10.0f), str);
                }
                if (elevationLoss != null) {
                    summaryData.add(ActivitySummaryEntries.ELEVATION_LOSS, Float.valueOf(elevationLoss.intValue() / 10.0f), str);
                }
                LinkedHashMap<String, ActivitySummaryTableRowEntry> pacesTable = new LinkedHashMap<>();
                pacesTable.put("paces_table", new ActivitySummaryTableRowEntry(ActivitySummaryEntries.GROUP_PACE, Arrays.asList(new ActivitySummaryValue("#", ActivitySummaryEntries.UNIT_RAW_STRING), new ActivitySummaryValue(MiBandConst.PREF_MI2_DISPLAY_ITEM_DISTANCE), new ActivitySummaryValue(ActivitySummaryEntries.GROUP_PACE)), true, true));
                String measurementSystem = GBApplication.getPrefs().getString(SettingsActivity.PREF_MEASUREMENT_SYSTEM, "metric");
                byte unitType = (byte) (measurementSystem.equals("metric") ? 0 : 1);
                CloseableListIterator<HuaweiWorkoutPaceSample> it = qbPace.build().listIterator();
                int paceCount = 0;
                int paceSum2 = 0;
                int paceFastest = Integer.MAX_VALUE;
                int paceSlowest = 0;
                int currentIndex = 1;
                while (true) {
                    try {
                        int minHeartRatePeak2 = maxCyclingPower;
                        if (!it.hasNext()) {
                            break;
                        }
                        try {
                            int index = it.nextIndex();
                            HuaweiWorkoutPaceSample sample = it.next();
                            String measurementSystem2 = measurementSystem;
                            try {
                                if (sample.getType() != unitType) {
                                    maxCyclingPower = minHeartRatePeak2;
                                    measurementSystem = measurementSystem2;
                                } else {
                                    int pace = sample.getPace();
                                    int paceCount2 = paceCount + 1;
                                    int paceSum3 = paceSum2 + pace;
                                    if (pace < paceFastest) {
                                        paceFastest = pace;
                                    }
                                    if (pace > paceSlowest) {
                                        paceSlowest = pace;
                                    }
                                    int paceCount3 = sample.getDistance();
                                    byte unitType2 = unitType;
                                    double distance = paceCount3;
                                    try {
                                        if (sample.getCorrection() == null) {
                                            summaryMinAltitude = summaryMinAltitude3;
                                            paceSum = paceSum3;
                                        } else {
                                            summaryMinAltitude = summaryMinAltitude3;
                                            paceSum = paceSum3;
                                            distance += sample.getCorrection().intValue() / 10000.0d;
                                        }
                                        try {
                                            List<ActivitySummaryValue> columns = new LinkedList<>();
                                            columns.add(new ActivitySummaryValue(Integer.valueOf(currentIndex), str2));
                                            columns.add(new ActivitySummaryValue(Double.valueOf(distance), ActivitySummaryEntries.UNIT_KILOMETERS));
                                            columns.add(new ActivitySummaryValue(Integer.valueOf(sample.getPace()), ActivitySummaryEntries.UNIT_SECONDS_PER_KM));
                                            pacesTable.put("paces_table_" + index, new ActivitySummaryTableRowEntry(ActivitySummaryEntries.GROUP_PACE, columns, false, true));
                                            maxCyclingPower = minHeartRatePeak2;
                                            measurementSystem = measurementSystem2;
                                            paceCount = paceCount2;
                                            unitType = unitType2;
                                            summaryMinAltitude3 = summaryMinAltitude;
                                            paceSum2 = paceSum;
                                            currentIndex++;
                                        } catch (Throwable th2) {
                                            th = th2;
                                        }
                                    } catch (Throwable th3) {
                                        th = th3;
                                    }
                                }
                            } catch (Throwable th4) {
                                th = th4;
                            }
                        } catch (Throwable th5) {
                            th = th5;
                        }
                        th = th2;
                    } catch (Throwable th6) {
                        th = th6;
                    }
                    if (it == null) {
                        throw th;
                    }
                    try {
                        it.close();
                        throw th;
                    } catch (Throwable th7) {
                        th.addSuppressed(th7);
                        throw th;
                    }
                }
                if (paceCount != 0 && paceSum2 != 0) {
                    summaryData.add(ActivitySummaryEntries.GROUP_PACE, GBApplication.getContext().getString(C1661R.string.fmtPaceAverage), Float.valueOf(paceSum2 / paceCount), ActivitySummaryEntries.UNIT_SECONDS_PER_KM);
                }
                if (paceFastest != Integer.MAX_VALUE) {
                    summaryData.add(ActivitySummaryEntries.GROUP_PACE, GBApplication.getContext().getString(C1661R.string.maxPace), Integer.valueOf(paceFastest), ActivitySummaryEntries.UNIT_SECONDS_PER_KM);
                }
                if (paceSlowest != 0) {
                    summaryData.add(ActivitySummaryEntries.GROUP_PACE, GBApplication.getContext().getString(C1661R.string.minPace), Integer.valueOf(paceSlowest), ActivitySummaryEntries.UNIT_SECONDS_PER_KM);
                }
                if (pacesTable.size() > 1) {
                    for (Map.Entry<String, ActivitySummaryTableRowEntry> e : pacesTable.entrySet()) {
                        summaryData.add(e.getKey(), e.getValue());
                    }
                }
                if (it != null) {
                    it.close();
                }
                if (unknownData) {
                    summaryData.add(GBApplication.getContext().getString(C1661R.string.unknownDataEncountered), GBApplication.getContext().getString(C1661R.string.yes).toUpperCase());
                }
                if (baseSummary.getName() != null) {
                    baseActivitySummary = baseSummary;
                } else {
                    baseActivitySummary = baseSummary;
                    baseActivitySummary.setName("Workout " + ((int) summary.getWorkoutNumber()));
                }
                if (baseSummary.getGpxTrack() == null) {
                    baseActivitySummary.setGpxTrack(summary.getGpxFileLocation());
                }
                baseActivitySummary.setEndTime(new Date(summary.getEndTimestamp() * 1000));
                baseActivitySummary.setActivityKind(type.getCode());
                baseActivitySummary.setSummaryData(summaryData.toString());
            } catch (Exception e2) {
                e = e2;
                C2505GB.toast("Exception parsing workout data", 0, 3, e);
                LOG.error("Exception parsing workout data", (Throwable) e);
            }
        } catch (Exception e3) {
            e = e3;
            C2505GB.toast("Exception parsing workout data", 0, 3, e);
            LOG.error("Exception parsing workout data", (Throwable) e);
        }
    }
}
