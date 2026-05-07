package id.icapps.savera.entities;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteStatement;
import ch.qos.logback.core.CoreConstants;
import de.greenrobot.dao.AbstractDao;
import de.greenrobot.dao.Property;
import de.greenrobot.dao.internal.DaoConfig;
import de.greenrobot.dao.internal.SqlUtils;
import id.icapps.savera.devices.sony.wena3.SonyWena3Constants;
import java.util.ArrayList;
import java.util.List;

/* loaded from: classes9.dex */
public class HuaweiWorkoutDataSampleDao extends AbstractDao<HuaweiWorkoutDataSample, Void> {
    public static final String TABLENAME = "HUAWEI_WORKOUT_DATA_SAMPLE";
    private DaoSession daoSession;
    private String selectDeep;

    /* loaded from: classes9.dex */
    public static class Properties {
        public static final Property WorkoutId = new Property(0, Long.TYPE, "workoutId", true, "WORKOUT_ID");
        public static final Property Timestamp = new Property(1, Integer.TYPE, "timestamp", true, "TIMESTAMP");
        public static final Property HeartRate = new Property(2, Byte.TYPE, SonyWena3Constants.DB_FIELD_HEART_RATE, false, "HEART_RATE");
        public static final Property Speed = new Property(3, Short.TYPE, "speed", false, "SPEED");
        public static final Property StepRate = new Property(4, Byte.TYPE, "stepRate", false, "STEP_RATE");
        public static final Property Cadence = new Property(5, Short.TYPE, "cadence", false, "CADENCE");
        public static final Property StepLength = new Property(6, Short.TYPE, "stepLength", false, "STEP_LENGTH");
        public static final Property GroundContactTime = new Property(7, Short.TYPE, "groundContactTime", false, "GROUND_CONTACT_TIME");
        public static final Property Impact = new Property(8, Byte.TYPE, "impact", false, "IMPACT");
        public static final Property SwingAngle = new Property(9, Short.TYPE, "swingAngle", false, "SWING_ANGLE");
        public static final Property ForeFootLanding = new Property(10, Byte.TYPE, "foreFootLanding", false, "FORE_FOOT_LANDING");
        public static final Property MidFootLanding = new Property(11, Byte.TYPE, "midFootLanding", false, "MID_FOOT_LANDING");
        public static final Property BackFootLanding = new Property(12, Byte.TYPE, "backFootLanding", false, "BACK_FOOT_LANDING");
        public static final Property EversionAngle = new Property(13, Byte.TYPE, "eversionAngle", false, "EVERSION_ANGLE");
        public static final Property Swolf = new Property(14, Short.TYPE, "swolf", false, "SWOLF");
        public static final Property StrokeRate = new Property(15, Short.TYPE, "strokeRate", false, "STROKE_RATE");
        public static final Property DataErrorHex = new Property(16, byte[].class, "dataErrorHex", false, "DATA_ERROR_HEX");
        public static final Property Calories = new Property(17, Short.TYPE, "calories", false, "CALORIES");
        public static final Property CyclingPower = new Property(18, Short.TYPE, "cyclingPower", false, "CYCLING_POWER");
        public static final Property Frequency = new Property(19, Short.TYPE, "frequency", false, "FREQUENCY");
        public static final Property Altitude = new Property(20, Integer.class, "altitude", false, "ALTITUDE");
    }

    public HuaweiWorkoutDataSampleDao(DaoConfig config) {
        super(config);
    }

    public HuaweiWorkoutDataSampleDao(DaoConfig config, DaoSession daoSession) {
        super(config, daoSession);
        this.daoSession = daoSession;
    }

    public static void createTable(SQLiteDatabase db, boolean ifNotExists) {
        String constraint = ifNotExists ? "IF NOT EXISTS " : "";
        db.execSQL("CREATE TABLE " + constraint + "\"HUAWEI_WORKOUT_DATA_SAMPLE\" (\"WORKOUT_ID\" INTEGER  NOT NULL ,\"TIMESTAMP\" INTEGER  NOT NULL ,\"HEART_RATE\" INTEGER NOT NULL ,\"SPEED\" INTEGER NOT NULL ,\"STEP_RATE\" INTEGER NOT NULL ,\"CADENCE\" INTEGER NOT NULL ,\"STEP_LENGTH\" INTEGER NOT NULL ,\"GROUND_CONTACT_TIME\" INTEGER NOT NULL ,\"IMPACT\" INTEGER NOT NULL ,\"SWING_ANGLE\" INTEGER NOT NULL ,\"FORE_FOOT_LANDING\" INTEGER NOT NULL ,\"MID_FOOT_LANDING\" INTEGER NOT NULL ,\"BACK_FOOT_LANDING\" INTEGER NOT NULL ,\"EVERSION_ANGLE\" INTEGER NOT NULL ,\"SWOLF\" INTEGER NOT NULL ,\"STROKE_RATE\" INTEGER NOT NULL ,\"DATA_ERROR_HEX\" BLOB,\"CALORIES\" INTEGER NOT NULL ,\"CYCLING_POWER\" INTEGER NOT NULL ,\"FREQUENCY\" INTEGER NOT NULL ,\"ALTITUDE\" INTEGER,PRIMARY KEY (\"WORKOUT_ID\" ,\"TIMESTAMP\" ) ON CONFLICT REPLACE) WITHOUT ROWID;");
    }

    public static void dropTable(SQLiteDatabase db, boolean ifExists) {
        String sql = "DROP TABLE " + (ifExists ? "IF EXISTS " : "") + "\"HUAWEI_WORKOUT_DATA_SAMPLE\"";
        db.execSQL(sql);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // de.greenrobot.dao.AbstractDao
    public void bindValues(SQLiteStatement stmt, HuaweiWorkoutDataSample entity) {
        stmt.clearBindings();
        stmt.bindLong(1, entity.getWorkoutId());
        stmt.bindLong(2, entity.getTimestamp());
        stmt.bindLong(3, entity.getHeartRate());
        stmt.bindLong(4, entity.getSpeed());
        stmt.bindLong(5, entity.getStepRate());
        stmt.bindLong(6, entity.getCadence());
        stmt.bindLong(7, entity.getStepLength());
        stmt.bindLong(8, entity.getGroundContactTime());
        stmt.bindLong(9, entity.getImpact());
        stmt.bindLong(10, entity.getSwingAngle());
        stmt.bindLong(11, entity.getForeFootLanding());
        stmt.bindLong(12, entity.getMidFootLanding());
        stmt.bindLong(13, entity.getBackFootLanding());
        stmt.bindLong(14, entity.getEversionAngle());
        stmt.bindLong(15, entity.getSwolf());
        stmt.bindLong(16, entity.getStrokeRate());
        byte[] dataErrorHex = entity.getDataErrorHex();
        if (dataErrorHex != null) {
            stmt.bindBlob(17, dataErrorHex);
        }
        stmt.bindLong(18, entity.getCalories());
        stmt.bindLong(19, entity.getCyclingPower());
        stmt.bindLong(20, entity.getFrequency());
        Integer altitude = entity.getAltitude();
        if (altitude != null) {
            stmt.bindLong(21, altitude.intValue());
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // de.greenrobot.dao.AbstractDao
    public void attachEntity(HuaweiWorkoutDataSample entity) {
        super.attachEntity((HuaweiWorkoutDataSampleDao) entity);
        entity.__setDaoSession(this.daoSession);
    }

    @Override // de.greenrobot.dao.AbstractDao
    public Void readKey(Cursor cursor, int offset) {
        return null;
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // de.greenrobot.dao.AbstractDao
    public HuaweiWorkoutDataSample readEntity(Cursor cursor, int offset) {
        HuaweiWorkoutDataSample entity = new HuaweiWorkoutDataSample(cursor.getLong(offset + 0), cursor.getInt(offset + 1), (byte) cursor.getShort(offset + 2), cursor.getShort(offset + 3), (byte) cursor.getShort(offset + 4), cursor.getShort(offset + 5), cursor.getShort(offset + 6), cursor.getShort(offset + 7), (byte) cursor.getShort(offset + 8), cursor.getShort(offset + 9), (byte) cursor.getShort(offset + 10), (byte) cursor.getShort(offset + 11), (byte) cursor.getShort(offset + 12), (byte) cursor.getShort(offset + 13), cursor.getShort(offset + 14), cursor.getShort(offset + 15), cursor.isNull(offset + 16) ? null : cursor.getBlob(offset + 16), cursor.getShort(offset + 17), cursor.getShort(offset + 18), cursor.getShort(offset + 19), cursor.isNull(offset + 20) ? null : Integer.valueOf(cursor.getInt(offset + 20)));
        return entity;
    }

    @Override // de.greenrobot.dao.AbstractDao
    public void readEntity(Cursor cursor, HuaweiWorkoutDataSample entity, int offset) {
        entity.setWorkoutId(cursor.getLong(offset + 0));
        entity.setTimestamp(cursor.getInt(offset + 1));
        entity.setHeartRate((byte) cursor.getShort(offset + 2));
        entity.setSpeed(cursor.getShort(offset + 3));
        entity.setStepRate((byte) cursor.getShort(offset + 4));
        entity.setCadence(cursor.getShort(offset + 5));
        entity.setStepLength(cursor.getShort(offset + 6));
        entity.setGroundContactTime(cursor.getShort(offset + 7));
        entity.setImpact((byte) cursor.getShort(offset + 8));
        entity.setSwingAngle(cursor.getShort(offset + 9));
        entity.setForeFootLanding((byte) cursor.getShort(offset + 10));
        entity.setMidFootLanding((byte) cursor.getShort(offset + 11));
        entity.setBackFootLanding((byte) cursor.getShort(offset + 12));
        entity.setEversionAngle((byte) cursor.getShort(offset + 13));
        entity.setSwolf(cursor.getShort(offset + 14));
        entity.setStrokeRate(cursor.getShort(offset + 15));
        entity.setDataErrorHex(cursor.isNull(offset + 16) ? null : cursor.getBlob(offset + 16));
        entity.setCalories(cursor.getShort(offset + 17));
        entity.setCyclingPower(cursor.getShort(offset + 18));
        entity.setFrequency(cursor.getShort(offset + 19));
        entity.setAltitude(cursor.isNull(offset + 20) ? null : Integer.valueOf(cursor.getInt(offset + 20)));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // de.greenrobot.dao.AbstractDao
    public Void updateKeyAfterInsert(HuaweiWorkoutDataSample entity, long rowId) {
        return null;
    }

    @Override // de.greenrobot.dao.AbstractDao
    public Void getKey(HuaweiWorkoutDataSample entity) {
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
            SqlUtils.appendColumns(builder, "T0", this.daoSession.getHuaweiWorkoutSummarySampleDao().getAllColumns());
            builder.append(" FROM HUAWEI_WORKOUT_DATA_SAMPLE T");
            builder.append(" LEFT JOIN HUAWEI_WORKOUT_SUMMARY_SAMPLE T0 ON T.\"WORKOUT_ID\"=T0.\"WORKOUT_ID\"");
            builder.append(' ');
            this.selectDeep = builder.toString();
        }
        return this.selectDeep;
    }

    protected HuaweiWorkoutDataSample loadCurrentDeep(Cursor cursor, boolean lock) {
        HuaweiWorkoutDataSample entity = loadCurrent(cursor, 0, lock);
        int offset = getAllColumns().length;
        HuaweiWorkoutSummarySample huaweiWorkoutSummarySample = (HuaweiWorkoutSummarySample) loadCurrentOther(this.daoSession.getHuaweiWorkoutSummarySampleDao(), cursor, offset);
        if (huaweiWorkoutSummarySample != null) {
            entity.setHuaweiWorkoutSummarySample(huaweiWorkoutSummarySample);
        }
        return entity;
    }

    public HuaweiWorkoutDataSample loadDeep(Long key) {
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

    public List<HuaweiWorkoutDataSample> loadAllDeepFromCursor(Cursor cursor) {
        int count = cursor.getCount();
        List<HuaweiWorkoutDataSample> list = new ArrayList<>(count);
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

    protected List<HuaweiWorkoutDataSample> loadDeepAllAndCloseCursor(Cursor cursor) {
        try {
            return loadAllDeepFromCursor(cursor);
        } finally {
            cursor.close();
        }
    }

    public List<HuaweiWorkoutDataSample> queryDeep(String where, String... selectionArg) {
        Cursor cursor = this.f333db.rawQuery(getSelectDeep() + where, selectionArg);
        return loadDeepAllAndCloseCursor(cursor);
    }
}
