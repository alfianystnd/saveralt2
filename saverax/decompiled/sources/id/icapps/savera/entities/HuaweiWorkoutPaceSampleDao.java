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
import java.util.ArrayList;
import java.util.List;

/* loaded from: classes9.dex */
public class HuaweiWorkoutPaceSampleDao extends AbstractDao<HuaweiWorkoutPaceSample, Void> {
    public static final String TABLENAME = "HUAWEI_WORKOUT_PACE_SAMPLE";
    private DaoSession daoSession;
    private String selectDeep;

    /* loaded from: classes9.dex */
    public static class Properties {
        public static final Property WorkoutId = new Property(0, Long.TYPE, "workoutId", true, "WORKOUT_ID");
        public static final Property PaceIndex = new Property(1, Integer.TYPE, "paceIndex", true, "PACE_INDEX");
        public static final Property Distance = new Property(2, Integer.TYPE, MiBandConst.PREF_MI2_DISPLAY_ITEM_DISTANCE, true, "DISTANCE");
        public static final Property Type = new Property(3, Byte.TYPE, "type", true, "TYPE");
        public static final Property Pace = new Property(4, Integer.TYPE, "pace", false, "PACE");
        public static final Property PointIndex = new Property(5, Integer.TYPE, "pointIndex", false, "POINT_INDEX");
        public static final Property Correction = new Property(6, Integer.class, "correction", false, "CORRECTION");
    }

    public HuaweiWorkoutPaceSampleDao(DaoConfig config) {
        super(config);
    }

    public HuaweiWorkoutPaceSampleDao(DaoConfig config, DaoSession daoSession) {
        super(config, daoSession);
        this.daoSession = daoSession;
    }

    public static void createTable(SQLiteDatabase db, boolean ifNotExists) {
        String constraint = ifNotExists ? "IF NOT EXISTS " : "";
        db.execSQL("CREATE TABLE " + constraint + "\"HUAWEI_WORKOUT_PACE_SAMPLE\" (\"WORKOUT_ID\" INTEGER  NOT NULL ,\"PACE_INDEX\" INTEGER  NOT NULL ,\"DISTANCE\" INTEGER  NOT NULL ,\"TYPE\" INTEGER  NOT NULL ,\"PACE\" INTEGER NOT NULL ,\"POINT_INDEX\" INTEGER NOT NULL ,\"CORRECTION\" INTEGER,PRIMARY KEY (\"WORKOUT_ID\" ,\"PACE_INDEX\" ,\"DISTANCE\" ,\"TYPE\" ) ON CONFLICT REPLACE) WITHOUT ROWID;");
    }

    public static void dropTable(SQLiteDatabase db, boolean ifExists) {
        String sql = "DROP TABLE " + (ifExists ? "IF EXISTS " : "") + "\"HUAWEI_WORKOUT_PACE_SAMPLE\"";
        db.execSQL(sql);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // de.greenrobot.dao.AbstractDao
    public void bindValues(SQLiteStatement stmt, HuaweiWorkoutPaceSample entity) {
        stmt.clearBindings();
        stmt.bindLong(1, entity.getWorkoutId());
        stmt.bindLong(2, entity.getPaceIndex());
        stmt.bindLong(3, entity.getDistance());
        stmt.bindLong(4, entity.getType());
        stmt.bindLong(5, entity.getPace());
        stmt.bindLong(6, entity.getPointIndex());
        Integer correction = entity.getCorrection();
        if (correction != null) {
            stmt.bindLong(7, correction.intValue());
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // de.greenrobot.dao.AbstractDao
    public void attachEntity(HuaweiWorkoutPaceSample entity) {
        super.attachEntity((HuaweiWorkoutPaceSampleDao) entity);
        entity.__setDaoSession(this.daoSession);
    }

    @Override // de.greenrobot.dao.AbstractDao
    public Void readKey(Cursor cursor, int offset) {
        return null;
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // de.greenrobot.dao.AbstractDao
    public HuaweiWorkoutPaceSample readEntity(Cursor cursor, int offset) {
        HuaweiWorkoutPaceSample entity = new HuaweiWorkoutPaceSample(cursor.getLong(offset + 0), cursor.getInt(offset + 1), cursor.getInt(offset + 2), (byte) cursor.getShort(offset + 3), cursor.getInt(offset + 4), cursor.getInt(offset + 5), cursor.isNull(offset + 6) ? null : Integer.valueOf(cursor.getInt(offset + 6)));
        return entity;
    }

    @Override // de.greenrobot.dao.AbstractDao
    public void readEntity(Cursor cursor, HuaweiWorkoutPaceSample entity, int offset) {
        entity.setWorkoutId(cursor.getLong(offset + 0));
        entity.setPaceIndex(cursor.getInt(offset + 1));
        entity.setDistance(cursor.getInt(offset + 2));
        entity.setType((byte) cursor.getShort(offset + 3));
        entity.setPace(cursor.getInt(offset + 4));
        entity.setPointIndex(cursor.getInt(offset + 5));
        entity.setCorrection(cursor.isNull(offset + 6) ? null : Integer.valueOf(cursor.getInt(offset + 6)));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // de.greenrobot.dao.AbstractDao
    public Void updateKeyAfterInsert(HuaweiWorkoutPaceSample entity, long rowId) {
        return null;
    }

    @Override // de.greenrobot.dao.AbstractDao
    public Void getKey(HuaweiWorkoutPaceSample entity) {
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
            builder.append(" FROM HUAWEI_WORKOUT_PACE_SAMPLE T");
            builder.append(" LEFT JOIN HUAWEI_WORKOUT_SUMMARY_SAMPLE T0 ON T.\"WORKOUT_ID\"=T0.\"WORKOUT_ID\"");
            builder.append(' ');
            this.selectDeep = builder.toString();
        }
        return this.selectDeep;
    }

    protected HuaweiWorkoutPaceSample loadCurrentDeep(Cursor cursor, boolean lock) {
        HuaweiWorkoutPaceSample entity = loadCurrent(cursor, 0, lock);
        int offset = getAllColumns().length;
        HuaweiWorkoutSummarySample huaweiWorkoutSummarySample = (HuaweiWorkoutSummarySample) loadCurrentOther(this.daoSession.getHuaweiWorkoutSummarySampleDao(), cursor, offset);
        if (huaweiWorkoutSummarySample != null) {
            entity.setHuaweiWorkoutSummarySample(huaweiWorkoutSummarySample);
        }
        return entity;
    }

    public HuaweiWorkoutPaceSample loadDeep(Long key) {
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

    public List<HuaweiWorkoutPaceSample> loadAllDeepFromCursor(Cursor cursor) {
        int count = cursor.getCount();
        List<HuaweiWorkoutPaceSample> list = new ArrayList<>(count);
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

    protected List<HuaweiWorkoutPaceSample> loadDeepAllAndCloseCursor(Cursor cursor) {
        try {
            return loadAllDeepFromCursor(cursor);
        } finally {
            cursor.close();
        }
    }

    public List<HuaweiWorkoutPaceSample> queryDeep(String where, String... selectionArg) {
        Cursor cursor = this.f333db.rawQuery(getSelectDeep() + where, selectionArg);
        return loadDeepAllAndCloseCursor(cursor);
    }
}
