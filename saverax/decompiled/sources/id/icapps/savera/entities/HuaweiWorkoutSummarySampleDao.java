package id.icapps.savera.entities;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteStatement;
import ch.qos.logback.core.CoreConstants;
import de.greenrobot.dao.AbstractDao;
import de.greenrobot.dao.Property;
import de.greenrobot.dao.internal.DaoConfig;
import de.greenrobot.dao.internal.SqlUtils;
import id.icapps.savera.devices.miband.MiBandConst;
import id.icapps.savera.model.ActivitySummaryEntries;
import id.icapps.savera.service.devices.qhybrid.QHybridSupport;
import java.util.ArrayList;
import java.util.List;

/* loaded from: classes9.dex */
public class HuaweiWorkoutSummarySampleDao extends AbstractDao<HuaweiWorkoutSummarySample, Long> {
    public static final String TABLENAME = "HUAWEI_WORKOUT_SUMMARY_SAMPLE";
    private DaoSession daoSession;
    private String selectDeep;

    /* loaded from: classes9.dex */
    public static class Properties {
        public static final Property WorkoutId = new Property(0, Long.class, "workoutId", true, "WORKOUT_ID");
        public static final Property DeviceId = new Property(1, Long.TYPE, "deviceId", false, "DEVICE_ID");
        public static final Property UserId = new Property(2, Long.TYPE, "userId", false, "USER_ID");
        public static final Property WorkoutNumber = new Property(3, Short.TYPE, "workoutNumber", false, "WORKOUT_NUMBER");
        public static final Property Status = new Property(4, Byte.TYPE, "status", false, "STATUS");
        public static final Property StartTimestamp = new Property(5, Integer.TYPE, "startTimestamp", false, "START_TIMESTAMP");
        public static final Property EndTimestamp = new Property(6, Integer.TYPE, "endTimestamp", false, "END_TIMESTAMP");
        public static final Property Calories = new Property(7, Integer.TYPE, "calories", false, "CALORIES");
        public static final Property Distance = new Property(8, Integer.TYPE, MiBandConst.PREF_MI2_DISPLAY_ITEM_DISTANCE, false, "DISTANCE");
        public static final Property StepCount = new Property(9, Integer.TYPE, "stepCount", false, QHybridSupport.ITEM_STEP_COUNT);
        public static final Property TotalTime = new Property(10, Integer.TYPE, "totalTime", false, "TOTAL_TIME");
        public static final Property Duration = new Property(11, Integer.TYPE, "duration", false, "DURATION");
        public static final Property Type = new Property(12, Byte.TYPE, "type", false, "TYPE");
        public static final Property Strokes = new Property(13, Short.TYPE, ActivitySummaryEntries.STROKES, false, "STROKES");
        public static final Property AvgStrokeRate = new Property(14, Short.TYPE, ActivitySummaryEntries.STROKE_RATE_AVG, false, "AVG_STROKE_RATE");
        public static final Property PoolLength = new Property(15, Short.TYPE, "poolLength", false, "POOL_LENGTH");
        public static final Property Laps = new Property(16, Short.TYPE, "laps", false, "LAPS");
        public static final Property AvgSwolf = new Property(17, Short.TYPE, "avgSwolf", false, "AVG_SWOLF");
        public static final Property RawData = new Property(18, byte[].class, "rawData", false, "RAW_DATA");
        public static final Property GpxFileLocation = new Property(19, String.class, "gpxFileLocation", false, "GPX_FILE_LOCATION");
        public static final Property MaxAltitude = new Property(20, Integer.class, ActivitySummaryEntries.ALTITUDE_MAX, false, "MAX_ALTITUDE");
        public static final Property MinAltitude = new Property(21, Integer.class, ActivitySummaryEntries.ALTITUDE_MIN, false, "MIN_ALTITUDE");
        public static final Property ElevationGain = new Property(22, Integer.class, ActivitySummaryEntries.ELEVATION_GAIN, false, "ELEVATION_GAIN");
        public static final Property ElevationLoss = new Property(23, Integer.class, ActivitySummaryEntries.ELEVATION_LOSS, false, "ELEVATION_LOSS");
        public static final Property WorkoutLoad = new Property(24, Integer.TYPE, "workoutLoad", false, "WORKOUT_LOAD");
        public static final Property WorkoutAerobicEffect = new Property(25, Integer.TYPE, "workoutAerobicEffect", false, "WORKOUT_AEROBIC_EFFECT");
        public static final Property WorkoutAnaerobicEffect = new Property(26, Byte.TYPE, "workoutAnaerobicEffect", false, "WORKOUT_ANAEROBIC_EFFECT");
        public static final Property RecoveryTime = new Property(27, Short.TYPE, ActivitySummaryEntries.RECOVERY_TIME, false, "RECOVERY_TIME");
        public static final Property MinHeartRatePeak = new Property(28, Byte.TYPE, "minHeartRatePeak", false, "MIN_HEART_RATE_PEAK");
        public static final Property MaxHeartRatePeak = new Property(29, Byte.TYPE, "maxHeartRatePeak", false, "MAX_HEART_RATE_PEAK");
        public static final Property RecoveryHeartRates = new Property(30, byte[].class, "recoveryHeartRates", false, "RECOVERY_HEART_RATES");
    }

    public HuaweiWorkoutSummarySampleDao(DaoConfig config) {
        super(config);
    }

    public HuaweiWorkoutSummarySampleDao(DaoConfig config, DaoSession daoSession) {
        super(config, daoSession);
        this.daoSession = daoSession;
    }

    public static void createTable(SQLiteDatabase db, boolean ifNotExists) {
        String constraint = ifNotExists ? "IF NOT EXISTS " : "";
        db.execSQL("CREATE TABLE " + constraint + "\"HUAWEI_WORKOUT_SUMMARY_SAMPLE\" (\"WORKOUT_ID\" INTEGER PRIMARY KEY AUTOINCREMENT ,\"DEVICE_ID\" INTEGER NOT NULL ,\"USER_ID\" INTEGER NOT NULL ,\"WORKOUT_NUMBER\" INTEGER NOT NULL ,\"STATUS\" INTEGER NOT NULL ,\"START_TIMESTAMP\" INTEGER NOT NULL ,\"END_TIMESTAMP\" INTEGER NOT NULL ,\"CALORIES\" INTEGER NOT NULL ,\"DISTANCE\" INTEGER NOT NULL ,\"STEP_COUNT\" INTEGER NOT NULL ,\"TOTAL_TIME\" INTEGER NOT NULL ,\"DURATION\" INTEGER NOT NULL ,\"TYPE\" INTEGER NOT NULL ,\"STROKES\" INTEGER NOT NULL ,\"AVG_STROKE_RATE\" INTEGER NOT NULL ,\"POOL_LENGTH\" INTEGER NOT NULL ,\"LAPS\" INTEGER NOT NULL ,\"AVG_SWOLF\" INTEGER NOT NULL ,\"RAW_DATA\" BLOB,\"GPX_FILE_LOCATION\" TEXT,\"MAX_ALTITUDE\" INTEGER,\"MIN_ALTITUDE\" INTEGER,\"ELEVATION_GAIN\" INTEGER,\"ELEVATION_LOSS\" INTEGER,\"WORKOUT_LOAD\" INTEGER NOT NULL ,\"WORKOUT_AEROBIC_EFFECT\" INTEGER NOT NULL ,\"WORKOUT_ANAEROBIC_EFFECT\" INTEGER NOT NULL ,\"RECOVERY_TIME\" INTEGER NOT NULL ,\"MIN_HEART_RATE_PEAK\" INTEGER NOT NULL ,\"MAX_HEART_RATE_PEAK\" INTEGER NOT NULL ,\"RECOVERY_HEART_RATES\" BLOB);");
    }

    public static void dropTable(SQLiteDatabase db, boolean ifExists) {
        String sql = "DROP TABLE " + (ifExists ? "IF EXISTS " : "") + "\"HUAWEI_WORKOUT_SUMMARY_SAMPLE\"";
        db.execSQL(sql);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // de.greenrobot.dao.AbstractDao
    public void bindValues(SQLiteStatement stmt, HuaweiWorkoutSummarySample entity) {
        stmt.clearBindings();
        Long workoutId = entity.getWorkoutId();
        if (workoutId != null) {
            stmt.bindLong(1, workoutId.longValue());
        }
        stmt.bindLong(2, entity.getDeviceId());
        stmt.bindLong(3, entity.getUserId());
        stmt.bindLong(4, entity.getWorkoutNumber());
        stmt.bindLong(5, entity.getStatus());
        stmt.bindLong(6, entity.getStartTimestamp());
        stmt.bindLong(7, entity.getEndTimestamp());
        stmt.bindLong(8, entity.getCalories());
        stmt.bindLong(9, entity.getDistance());
        stmt.bindLong(10, entity.getStepCount());
        stmt.bindLong(11, entity.getTotalTime());
        stmt.bindLong(12, entity.getDuration());
        stmt.bindLong(13, entity.getType());
        stmt.bindLong(14, entity.getStrokes());
        stmt.bindLong(15, entity.getAvgStrokeRate());
        stmt.bindLong(16, entity.getPoolLength());
        stmt.bindLong(17, entity.getLaps());
        stmt.bindLong(18, entity.getAvgSwolf());
        byte[] rawData = entity.getRawData();
        if (rawData != null) {
            stmt.bindBlob(19, rawData);
        }
        String gpxFileLocation = entity.getGpxFileLocation();
        if (gpxFileLocation != null) {
            stmt.bindString(20, gpxFileLocation);
        }
        Integer maxAltitude = entity.getMaxAltitude();
        if (maxAltitude != null) {
            stmt.bindLong(21, maxAltitude.intValue());
        }
        Integer minAltitude = entity.getMinAltitude();
        if (minAltitude != null) {
            stmt.bindLong(22, minAltitude.intValue());
        }
        Integer elevationGain = entity.getElevationGain();
        if (elevationGain != null) {
            stmt.bindLong(23, elevationGain.intValue());
        }
        Integer elevationLoss = entity.getElevationLoss();
        if (elevationLoss != null) {
            stmt.bindLong(24, elevationLoss.intValue());
        }
        stmt.bindLong(25, entity.getWorkoutLoad());
        stmt.bindLong(26, entity.getWorkoutAerobicEffect());
        stmt.bindLong(27, entity.getWorkoutAnaerobicEffect());
        stmt.bindLong(28, entity.getRecoveryTime());
        stmt.bindLong(29, entity.getMinHeartRatePeak());
        stmt.bindLong(30, entity.getMaxHeartRatePeak());
        byte[] recoveryHeartRates = entity.getRecoveryHeartRates();
        if (recoveryHeartRates != null) {
            stmt.bindBlob(31, recoveryHeartRates);
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // de.greenrobot.dao.AbstractDao
    public void attachEntity(HuaweiWorkoutSummarySample entity) {
        super.attachEntity((HuaweiWorkoutSummarySampleDao) entity);
        entity.__setDaoSession(this.daoSession);
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // de.greenrobot.dao.AbstractDao
    public Long readKey(Cursor cursor, int offset) {
        if (cursor.isNull(offset + 0)) {
            return null;
        }
        return Long.valueOf(cursor.getLong(offset + 0));
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // de.greenrobot.dao.AbstractDao
    public HuaweiWorkoutSummarySample readEntity(Cursor cursor, int offset) {
        HuaweiWorkoutSummarySample entity = new HuaweiWorkoutSummarySample(cursor.isNull(offset + 0) ? null : Long.valueOf(cursor.getLong(offset + 0)), cursor.getLong(offset + 1), cursor.getLong(offset + 2), cursor.getShort(offset + 3), (byte) cursor.getShort(offset + 4), cursor.getInt(offset + 5), cursor.getInt(offset + 6), cursor.getInt(offset + 7), cursor.getInt(offset + 8), cursor.getInt(offset + 9), cursor.getInt(offset + 10), cursor.getInt(offset + 11), (byte) cursor.getShort(offset + 12), cursor.getShort(offset + 13), cursor.getShort(offset + 14), cursor.getShort(offset + 15), cursor.getShort(offset + 16), cursor.getShort(offset + 17), cursor.isNull(offset + 18) ? null : cursor.getBlob(offset + 18), cursor.isNull(offset + 19) ? null : cursor.getString(offset + 19), cursor.isNull(offset + 20) ? null : Integer.valueOf(cursor.getInt(offset + 20)), cursor.isNull(offset + 21) ? null : Integer.valueOf(cursor.getInt(offset + 21)), cursor.isNull(offset + 22) ? null : Integer.valueOf(cursor.getInt(offset + 22)), cursor.isNull(offset + 23) ? null : Integer.valueOf(cursor.getInt(offset + 23)), cursor.getInt(offset + 24), cursor.getInt(offset + 25), (byte) cursor.getShort(offset + 26), cursor.getShort(offset + 27), (byte) cursor.getShort(offset + 28), (byte) cursor.getShort(offset + 29), cursor.isNull(offset + 30) ? null : cursor.getBlob(offset + 30));
        return entity;
    }

    @Override // de.greenrobot.dao.AbstractDao
    public void readEntity(Cursor cursor, HuaweiWorkoutSummarySample entity, int offset) {
        entity.setWorkoutId(cursor.isNull(offset + 0) ? null : Long.valueOf(cursor.getLong(offset + 0)));
        entity.setDeviceId(cursor.getLong(offset + 1));
        entity.setUserId(cursor.getLong(offset + 2));
        entity.setWorkoutNumber(cursor.getShort(offset + 3));
        entity.setStatus((byte) cursor.getShort(offset + 4));
        entity.setStartTimestamp(cursor.getInt(offset + 5));
        entity.setEndTimestamp(cursor.getInt(offset + 6));
        entity.setCalories(cursor.getInt(offset + 7));
        entity.setDistance(cursor.getInt(offset + 8));
        entity.setStepCount(cursor.getInt(offset + 9));
        entity.setTotalTime(cursor.getInt(offset + 10));
        entity.setDuration(cursor.getInt(offset + 11));
        entity.setType((byte) cursor.getShort(offset + 12));
        entity.setStrokes(cursor.getShort(offset + 13));
        entity.setAvgStrokeRate(cursor.getShort(offset + 14));
        entity.setPoolLength(cursor.getShort(offset + 15));
        entity.setLaps(cursor.getShort(offset + 16));
        entity.setAvgSwolf(cursor.getShort(offset + 17));
        entity.setRawData(cursor.isNull(offset + 18) ? null : cursor.getBlob(offset + 18));
        entity.setGpxFileLocation(cursor.isNull(offset + 19) ? null : cursor.getString(offset + 19));
        entity.setMaxAltitude(cursor.isNull(offset + 20) ? null : Integer.valueOf(cursor.getInt(offset + 20)));
        entity.setMinAltitude(cursor.isNull(offset + 21) ? null : Integer.valueOf(cursor.getInt(offset + 21)));
        entity.setElevationGain(cursor.isNull(offset + 22) ? null : Integer.valueOf(cursor.getInt(offset + 22)));
        entity.setElevationLoss(cursor.isNull(offset + 23) ? null : Integer.valueOf(cursor.getInt(offset + 23)));
        entity.setWorkoutLoad(cursor.getInt(offset + 24));
        entity.setWorkoutAerobicEffect(cursor.getInt(offset + 25));
        entity.setWorkoutAnaerobicEffect((byte) cursor.getShort(offset + 26));
        entity.setRecoveryTime(cursor.getShort(offset + 27));
        entity.setMinHeartRatePeak((byte) cursor.getShort(offset + 28));
        entity.setMaxHeartRatePeak((byte) cursor.getShort(offset + 29));
        entity.setRecoveryHeartRates(cursor.isNull(offset + 30) ? null : cursor.getBlob(offset + 30));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // de.greenrobot.dao.AbstractDao
    public Long updateKeyAfterInsert(HuaweiWorkoutSummarySample entity, long rowId) {
        entity.setWorkoutId(Long.valueOf(rowId));
        return Long.valueOf(rowId);
    }

    @Override // de.greenrobot.dao.AbstractDao
    public Long getKey(HuaweiWorkoutSummarySample entity) {
        if (entity != null) {
            return entity.getWorkoutId();
        }
        return null;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // de.greenrobot.dao.AbstractDao
    public boolean isEntityUpdateable() {
        return true;
    }

    protected String getSelectDeep() {
        if (this.selectDeep == null) {
            StringBuilder builder = new StringBuilder("SELECT ");
            SqlUtils.appendColumns(builder, "T", getAllColumns());
            builder.append(CoreConstants.COMMA_CHAR);
            SqlUtils.appendColumns(builder, "T0", this.daoSession.getDeviceDao().getAllColumns());
            builder.append(CoreConstants.COMMA_CHAR);
            SqlUtils.appendColumns(builder, "T1", this.daoSession.getUserDao().getAllColumns());
            builder.append(" FROM HUAWEI_WORKOUT_SUMMARY_SAMPLE T");
            builder.append(" LEFT JOIN DEVICE T0 ON T.\"DEVICE_ID\"=T0.\"_id\"");
            builder.append(" LEFT JOIN USER T1 ON T.\"USER_ID\"=T1.\"_id\"");
            builder.append(' ');
            this.selectDeep = builder.toString();
        }
        return this.selectDeep;
    }

    protected HuaweiWorkoutSummarySample loadCurrentDeep(Cursor cursor, boolean lock) {
        HuaweiWorkoutSummarySample entity = loadCurrent(cursor, 0, lock);
        int offset = getAllColumns().length;
        Device device = (Device) loadCurrentOther(this.daoSession.getDeviceDao(), cursor, offset);
        if (device != null) {
            entity.setDevice(device);
        }
        User user = (User) loadCurrentOther(this.daoSession.getUserDao(), cursor, offset + this.daoSession.getDeviceDao().getAllColumns().length);
        if (user != null) {
            entity.setUser(user);
        }
        return entity;
    }

    public HuaweiWorkoutSummarySample loadDeep(Long key) {
        assertSinglePk();
        if (key == null) {
            return null;
        }
        StringBuilder builder = new StringBuilder(getSelectDeep());
        builder.append("WHERE ");
        SqlUtils.appendColumnsEqValue(builder, "T", getPkColumns());
        String sql = builder.toString();
        String[] keyArray = {key.toString()};
        Cursor cursor = this.f333db.rawQuery(sql, keyArray);
        try {
            boolean available = cursor.moveToFirst();
            if (!available) {
                return null;
            }
            if (!cursor.isLast()) {
                throw new IllegalStateException("Expected unique result, but count was " + cursor.getCount());
            }
            return loadCurrentDeep(cursor, true);
        } finally {
            cursor.close();
        }
    }

    public List<HuaweiWorkoutSummarySample> loadAllDeepFromCursor(Cursor cursor) {
        int count = cursor.getCount();
        List<HuaweiWorkoutSummarySample> list = new ArrayList<>(count);
        if (cursor.moveToFirst()) {
            if (this.identityScope != null) {
                this.identityScope.lock();
                this.identityScope.reserveRoom(count);
            }
            do {
                try {
                    list.add(loadCurrentDeep(cursor, false));
                } finally {
                    if (this.identityScope != null) {
                        this.identityScope.unlock();
                    }
                }
            } while (cursor.moveToNext());
        }
        return list;
    }

    protected List<HuaweiWorkoutSummarySample> loadDeepAllAndCloseCursor(Cursor cursor) {
        try {
            return loadAllDeepFromCursor(cursor);
        } finally {
            cursor.close();
        }
    }

    public List<HuaweiWorkoutSummarySample> queryDeep(String where, String... selectionArg) {
        Cursor cursor = this.f333db.rawQuery(getSelectDeep() + where, selectionArg);
        return loadDeepAllAndCloseCursor(cursor);
    }
}
