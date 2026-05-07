package id.icapps.savera.entities;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteStatement;
import ch.qos.logback.core.CoreConstants;
import de.greenrobot.dao.AbstractDao;
import de.greenrobot.dao.Property;
import de.greenrobot.dao.internal.DaoConfig;
import de.greenrobot.dao.internal.SqlUtils;
import java.util.ArrayList;
import java.util.List;

/* loaded from: classes9.dex */
public class XiaomiDailySummarySampleDao extends AbstractDao<XiaomiDailySummarySample, Void> {
    public static final String TABLENAME = "XIAOMI_DAILY_SUMMARY_SAMPLE";
    private DaoSession daoSession;
    private String selectDeep;

    /* loaded from: classes9.dex */
    public static class Properties {
        public static final Property Timestamp = new Property(0, Long.TYPE, "timestamp", true, "TIMESTAMP");
        public static final Property DeviceId = new Property(1, Long.TYPE, "deviceId", true, "DEVICE_ID");
        public static final Property UserId = new Property(2, Long.TYPE, "userId", false, "USER_ID");
        public static final Property Timezone = new Property(3, Integer.class, "timezone", false, "TIMEZONE");
        public static final Property Steps = new Property(4, Integer.class, "steps", false, "STEPS");
        public static final Property HrResting = new Property(5, Integer.class, "hrResting", false, "HR_RESTING");
        public static final Property HrMax = new Property(6, Integer.class, "hrMax", false, "HR_MAX");
        public static final Property HrMaxTs = new Property(7, Integer.class, "hrMaxTs", false, "HR_MAX_TS");
        public static final Property HrMin = new Property(8, Integer.class, "hrMin", false, "HR_MIN");
        public static final Property HrMinTs = new Property(9, Integer.class, "hrMinTs", false, "HR_MIN_TS");
        public static final Property HrAvg = new Property(10, Integer.class, "hrAvg", false, "HR_AVG");
        public static final Property StressAvg = new Property(11, Integer.class, "stressAvg", false, "STRESS_AVG");
        public static final Property StressMax = new Property(12, Integer.class, "stressMax", false, "STRESS_MAX");
        public static final Property StressMin = new Property(13, Integer.class, "stressMin", false, "STRESS_MIN");
        public static final Property Standing = new Property(14, Integer.class, "standing", false, "STANDING");
        public static final Property Calories = new Property(15, Integer.class, "calories", false, "CALORIES");
        public static final Property Spo2Max = new Property(16, Integer.class, "spo2Max", false, "SPO2_MAX");
        public static final Property Spo2MaxTs = new Property(17, Integer.class, "spo2MaxTs", false, "SPO2_MAX_TS");
        public static final Property Spo2Min = new Property(18, Integer.class, "spo2Min", false, "SPO2_MIN");
        public static final Property Spo2MinTs = new Property(19, Integer.class, "spo2MinTs", false, "SPO2_MIN_TS");
        public static final Property Spo2Avg = new Property(20, Integer.class, "spo2Avg", false, "SPO2_AVG");
        public static final Property TrainingLoadDay = new Property(21, Integer.class, "trainingLoadDay", false, "TRAINING_LOAD_DAY");
        public static final Property TrainingLoadWeek = new Property(22, Integer.class, "trainingLoadWeek", false, "TRAINING_LOAD_WEEK");
        public static final Property TrainingLoadLevel = new Property(23, Integer.class, "trainingLoadLevel", false, "TRAINING_LOAD_LEVEL");
        public static final Property VitalityIncreaseLight = new Property(24, Integer.class, "vitalityIncreaseLight", false, "VITALITY_INCREASE_LIGHT");
        public static final Property VitalityIncreaseModerate = new Property(25, Integer.class, "vitalityIncreaseModerate", false, "VITALITY_INCREASE_MODERATE");
        public static final Property VitalityIncreaseHigh = new Property(26, Integer.class, "vitalityIncreaseHigh", false, "VITALITY_INCREASE_HIGH");
        public static final Property VitalityCurrent = new Property(27, Integer.class, "vitalityCurrent", false, "VITALITY_CURRENT");
    }

    public XiaomiDailySummarySampleDao(DaoConfig config) {
        super(config);
    }

    public XiaomiDailySummarySampleDao(DaoConfig config, DaoSession daoSession) {
        super(config, daoSession);
        this.daoSession = daoSession;
    }

    public static void createTable(SQLiteDatabase db, boolean ifNotExists) {
        String constraint = ifNotExists ? "IF NOT EXISTS " : "";
        db.execSQL("CREATE TABLE " + constraint + "\"XIAOMI_DAILY_SUMMARY_SAMPLE\" (\"TIMESTAMP\" INTEGER  NOT NULL ,\"DEVICE_ID\" INTEGER  NOT NULL ,\"USER_ID\" INTEGER NOT NULL ,\"TIMEZONE\" INTEGER,\"STEPS\" INTEGER,\"HR_RESTING\" INTEGER,\"HR_MAX\" INTEGER,\"HR_MAX_TS\" INTEGER,\"HR_MIN\" INTEGER,\"HR_MIN_TS\" INTEGER,\"HR_AVG\" INTEGER,\"STRESS_AVG\" INTEGER,\"STRESS_MAX\" INTEGER,\"STRESS_MIN\" INTEGER,\"STANDING\" INTEGER,\"CALORIES\" INTEGER,\"SPO2_MAX\" INTEGER,\"SPO2_MAX_TS\" INTEGER,\"SPO2_MIN\" INTEGER,\"SPO2_MIN_TS\" INTEGER,\"SPO2_AVG\" INTEGER,\"TRAINING_LOAD_DAY\" INTEGER,\"TRAINING_LOAD_WEEK\" INTEGER,\"TRAINING_LOAD_LEVEL\" INTEGER,\"VITALITY_INCREASE_LIGHT\" INTEGER,\"VITALITY_INCREASE_MODERATE\" INTEGER,\"VITALITY_INCREASE_HIGH\" INTEGER,\"VITALITY_CURRENT\" INTEGER,PRIMARY KEY (\"TIMESTAMP\" ,\"DEVICE_ID\" ) ON CONFLICT REPLACE) WITHOUT ROWID;");
    }

    public static void dropTable(SQLiteDatabase db, boolean ifExists) {
        String sql = "DROP TABLE " + (ifExists ? "IF EXISTS " : "") + "\"XIAOMI_DAILY_SUMMARY_SAMPLE\"";
        db.execSQL(sql);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // de.greenrobot.dao.AbstractDao
    public void bindValues(SQLiteStatement stmt, XiaomiDailySummarySample entity) {
        stmt.clearBindings();
        stmt.bindLong(1, entity.getTimestamp());
        stmt.bindLong(2, entity.getDeviceId());
        stmt.bindLong(3, entity.getUserId());
        Integer timezone = entity.getTimezone();
        if (timezone != null) {
            stmt.bindLong(4, timezone.intValue());
        }
        Integer steps = entity.getSteps();
        if (steps != null) {
            stmt.bindLong(5, steps.intValue());
        }
        Integer hrResting = entity.getHrResting();
        if (hrResting != null) {
            stmt.bindLong(6, hrResting.intValue());
        }
        Integer hrMax = entity.getHrMax();
        if (hrMax != null) {
            stmt.bindLong(7, hrMax.intValue());
        }
        Integer hrMaxTs = entity.getHrMaxTs();
        if (hrMaxTs != null) {
            stmt.bindLong(8, hrMaxTs.intValue());
        }
        Integer hrMin = entity.getHrMin();
        if (hrMin != null) {
            stmt.bindLong(9, hrMin.intValue());
        }
        Integer hrMinTs = entity.getHrMinTs();
        if (hrMinTs != null) {
            stmt.bindLong(10, hrMinTs.intValue());
        }
        Integer hrAvg = entity.getHrAvg();
        if (hrAvg != null) {
            stmt.bindLong(11, hrAvg.intValue());
        }
        Integer stressAvg = entity.getStressAvg();
        if (stressAvg != null) {
            stmt.bindLong(12, stressAvg.intValue());
        }
        Integer stressMax = entity.getStressMax();
        if (stressMax != null) {
            stmt.bindLong(13, stressMax.intValue());
        }
        Integer stressMin = entity.getStressMin();
        if (stressMin != null) {
            stmt.bindLong(14, stressMin.intValue());
        }
        Integer standing = entity.getStanding();
        if (standing != null) {
            stmt.bindLong(15, standing.intValue());
        }
        Integer calories = entity.getCalories();
        if (calories != null) {
            stmt.bindLong(16, calories.intValue());
        }
        Integer spo2Max = entity.getSpo2Max();
        if (spo2Max != null) {
            stmt.bindLong(17, spo2Max.intValue());
        }
        Integer spo2MaxTs = entity.getSpo2MaxTs();
        if (spo2MaxTs != null) {
            stmt.bindLong(18, spo2MaxTs.intValue());
        }
        Integer spo2Min = entity.getSpo2Min();
        if (spo2Min != null) {
            stmt.bindLong(19, spo2Min.intValue());
        }
        Integer spo2MinTs = entity.getSpo2MinTs();
        if (spo2MinTs != null) {
            stmt.bindLong(20, spo2MinTs.intValue());
        }
        Integer spo2Avg = entity.getSpo2Avg();
        if (spo2Avg != null) {
            stmt.bindLong(21, spo2Avg.intValue());
        }
        Integer trainingLoadDay = entity.getTrainingLoadDay();
        if (trainingLoadDay != null) {
            stmt.bindLong(22, trainingLoadDay.intValue());
        }
        Integer trainingLoadWeek = entity.getTrainingLoadWeek();
        if (trainingLoadWeek != null) {
            stmt.bindLong(23, trainingLoadWeek.intValue());
        }
        Integer trainingLoadLevel = entity.getTrainingLoadLevel();
        if (trainingLoadLevel != null) {
            stmt.bindLong(24, trainingLoadLevel.intValue());
        }
        Integer vitalityIncreaseLight = entity.getVitalityIncreaseLight();
        if (vitalityIncreaseLight != null) {
            stmt.bindLong(25, vitalityIncreaseLight.intValue());
        }
        Integer vitalityIncreaseModerate = entity.getVitalityIncreaseModerate();
        if (vitalityIncreaseModerate != null) {
            stmt.bindLong(26, vitalityIncreaseModerate.intValue());
        }
        Integer vitalityIncreaseHigh = entity.getVitalityIncreaseHigh();
        if (vitalityIncreaseHigh != null) {
            stmt.bindLong(27, vitalityIncreaseHigh.intValue());
        }
        Integer vitalityCurrent = entity.getVitalityCurrent();
        if (vitalityCurrent != null) {
            stmt.bindLong(28, vitalityCurrent.intValue());
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // de.greenrobot.dao.AbstractDao
    public void attachEntity(XiaomiDailySummarySample entity) {
        super.attachEntity((XiaomiDailySummarySampleDao) entity);
        entity.__setDaoSession(this.daoSession);
    }

    @Override // de.greenrobot.dao.AbstractDao
    public Void readKey(Cursor cursor, int offset) {
        return null;
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // de.greenrobot.dao.AbstractDao
    public XiaomiDailySummarySample readEntity(Cursor cursor, int offset) {
        XiaomiDailySummarySample entity = new XiaomiDailySummarySample(cursor.getLong(offset + 0), cursor.getLong(offset + 1), cursor.getLong(offset + 2), cursor.isNull(offset + 3) ? null : Integer.valueOf(cursor.getInt(offset + 3)), cursor.isNull(offset + 4) ? null : Integer.valueOf(cursor.getInt(offset + 4)), cursor.isNull(offset + 5) ? null : Integer.valueOf(cursor.getInt(offset + 5)), cursor.isNull(offset + 6) ? null : Integer.valueOf(cursor.getInt(offset + 6)), cursor.isNull(offset + 7) ? null : Integer.valueOf(cursor.getInt(offset + 7)), cursor.isNull(offset + 8) ? null : Integer.valueOf(cursor.getInt(offset + 8)), cursor.isNull(offset + 9) ? null : Integer.valueOf(cursor.getInt(offset + 9)), cursor.isNull(offset + 10) ? null : Integer.valueOf(cursor.getInt(offset + 10)), cursor.isNull(offset + 11) ? null : Integer.valueOf(cursor.getInt(offset + 11)), cursor.isNull(offset + 12) ? null : Integer.valueOf(cursor.getInt(offset + 12)), cursor.isNull(offset + 13) ? null : Integer.valueOf(cursor.getInt(offset + 13)), cursor.isNull(offset + 14) ? null : Integer.valueOf(cursor.getInt(offset + 14)), cursor.isNull(offset + 15) ? null : Integer.valueOf(cursor.getInt(offset + 15)), cursor.isNull(offset + 16) ? null : Integer.valueOf(cursor.getInt(offset + 16)), cursor.isNull(offset + 17) ? null : Integer.valueOf(cursor.getInt(offset + 17)), cursor.isNull(offset + 18) ? null : Integer.valueOf(cursor.getInt(offset + 18)), cursor.isNull(offset + 19) ? null : Integer.valueOf(cursor.getInt(offset + 19)), cursor.isNull(offset + 20) ? null : Integer.valueOf(cursor.getInt(offset + 20)), cursor.isNull(offset + 21) ? null : Integer.valueOf(cursor.getInt(offset + 21)), cursor.isNull(offset + 22) ? null : Integer.valueOf(cursor.getInt(offset + 22)), cursor.isNull(offset + 23) ? null : Integer.valueOf(cursor.getInt(offset + 23)), cursor.isNull(offset + 24) ? null : Integer.valueOf(cursor.getInt(offset + 24)), cursor.isNull(offset + 25) ? null : Integer.valueOf(cursor.getInt(offset + 25)), cursor.isNull(offset + 26) ? null : Integer.valueOf(cursor.getInt(offset + 26)), cursor.isNull(offset + 27) ? null : Integer.valueOf(cursor.getInt(offset + 27)));
        return entity;
    }

    @Override // de.greenrobot.dao.AbstractDao
    public void readEntity(Cursor cursor, XiaomiDailySummarySample entity, int offset) {
        entity.setTimestamp(cursor.getLong(offset + 0));
        entity.setDeviceId(cursor.getLong(offset + 1));
        entity.setUserId(cursor.getLong(offset + 2));
        entity.setTimezone(cursor.isNull(offset + 3) ? null : Integer.valueOf(cursor.getInt(offset + 3)));
        entity.setSteps(cursor.isNull(offset + 4) ? null : Integer.valueOf(cursor.getInt(offset + 4)));
        entity.setHrResting(cursor.isNull(offset + 5) ? null : Integer.valueOf(cursor.getInt(offset + 5)));
        entity.setHrMax(cursor.isNull(offset + 6) ? null : Integer.valueOf(cursor.getInt(offset + 6)));
        entity.setHrMaxTs(cursor.isNull(offset + 7) ? null : Integer.valueOf(cursor.getInt(offset + 7)));
        entity.setHrMin(cursor.isNull(offset + 8) ? null : Integer.valueOf(cursor.getInt(offset + 8)));
        entity.setHrMinTs(cursor.isNull(offset + 9) ? null : Integer.valueOf(cursor.getInt(offset + 9)));
        entity.setHrAvg(cursor.isNull(offset + 10) ? null : Integer.valueOf(cursor.getInt(offset + 10)));
        entity.setStressAvg(cursor.isNull(offset + 11) ? null : Integer.valueOf(cursor.getInt(offset + 11)));
        entity.setStressMax(cursor.isNull(offset + 12) ? null : Integer.valueOf(cursor.getInt(offset + 12)));
        entity.setStressMin(cursor.isNull(offset + 13) ? null : Integer.valueOf(cursor.getInt(offset + 13)));
        entity.setStanding(cursor.isNull(offset + 14) ? null : Integer.valueOf(cursor.getInt(offset + 14)));
        entity.setCalories(cursor.isNull(offset + 15) ? null : Integer.valueOf(cursor.getInt(offset + 15)));
        entity.setSpo2Max(cursor.isNull(offset + 16) ? null : Integer.valueOf(cursor.getInt(offset + 16)));
        entity.setSpo2MaxTs(cursor.isNull(offset + 17) ? null : Integer.valueOf(cursor.getInt(offset + 17)));
        entity.setSpo2Min(cursor.isNull(offset + 18) ? null : Integer.valueOf(cursor.getInt(offset + 18)));
        entity.setSpo2MinTs(cursor.isNull(offset + 19) ? null : Integer.valueOf(cursor.getInt(offset + 19)));
        entity.setSpo2Avg(cursor.isNull(offset + 20) ? null : Integer.valueOf(cursor.getInt(offset + 20)));
        entity.setTrainingLoadDay(cursor.isNull(offset + 21) ? null : Integer.valueOf(cursor.getInt(offset + 21)));
        entity.setTrainingLoadWeek(cursor.isNull(offset + 22) ? null : Integer.valueOf(cursor.getInt(offset + 22)));
        entity.setTrainingLoadLevel(cursor.isNull(offset + 23) ? null : Integer.valueOf(cursor.getInt(offset + 23)));
        entity.setVitalityIncreaseLight(cursor.isNull(offset + 24) ? null : Integer.valueOf(cursor.getInt(offset + 24)));
        entity.setVitalityIncreaseModerate(cursor.isNull(offset + 25) ? null : Integer.valueOf(cursor.getInt(offset + 25)));
        entity.setVitalityIncreaseHigh(cursor.isNull(offset + 26) ? null : Integer.valueOf(cursor.getInt(offset + 26)));
        entity.setVitalityCurrent(cursor.isNull(offset + 27) ? null : Integer.valueOf(cursor.getInt(offset + 27)));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // de.greenrobot.dao.AbstractDao
    public Void updateKeyAfterInsert(XiaomiDailySummarySample entity, long rowId) {
        return null;
    }

    @Override // de.greenrobot.dao.AbstractDao
    public Void getKey(XiaomiDailySummarySample entity) {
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
            builder.append(" FROM XIAOMI_DAILY_SUMMARY_SAMPLE T");
            builder.append(" LEFT JOIN DEVICE T0 ON T.\"DEVICE_ID\"=T0.\"_id\"");
            builder.append(" LEFT JOIN USER T1 ON T.\"USER_ID\"=T1.\"_id\"");
            builder.append(' ');
            this.selectDeep = builder.toString();
        }
        return this.selectDeep;
    }

    protected XiaomiDailySummarySample loadCurrentDeep(Cursor cursor, boolean lock) {
        XiaomiDailySummarySample entity = loadCurrent(cursor, 0, lock);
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

    public XiaomiDailySummarySample loadDeep(Long key) {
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

    public List<XiaomiDailySummarySample> loadAllDeepFromCursor(Cursor cursor) {
        int count = cursor.getCount();
        List<XiaomiDailySummarySample> list = new ArrayList<>(count);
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

    protected List<XiaomiDailySummarySample> loadDeepAllAndCloseCursor(Cursor cursor) {
        try {
            return loadAllDeepFromCursor(cursor);
        } finally {
            cursor.close();
        }
    }

    public List<XiaomiDailySummarySample> queryDeep(String where, String... selectionArg) {
        Cursor cursor = this.f333db.rawQuery(getSelectDeep() + where, selectionArg);
        return loadDeepAllAndCloseCursor(cursor);
    }
}
