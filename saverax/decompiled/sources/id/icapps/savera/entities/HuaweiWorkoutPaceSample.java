package id.icapps.savera.entities;

import de.greenrobot.dao.DaoException;

/* loaded from: classes9.dex */
public class HuaweiWorkoutPaceSample {
    private Integer correction;
    private transient DaoSession daoSession;
    private int distance;
    private HuaweiWorkoutSummarySample huaweiWorkoutSummarySample;
    private Long huaweiWorkoutSummarySample__resolvedKey;
    private transient HuaweiWorkoutPaceSampleDao myDao;
    private int pace;
    private int paceIndex;
    private int pointIndex;
    private byte type;
    private long workoutId;

    public HuaweiWorkoutPaceSample() {
    }

    public HuaweiWorkoutPaceSample(long workoutId, int paceIndex, int distance, byte type) {
        this.workoutId = workoutId;
        this.paceIndex = paceIndex;
        this.distance = distance;
        this.type = type;
    }

    public HuaweiWorkoutPaceSample(long workoutId, int paceIndex, int distance, byte type, int pace, int pointIndex, Integer correction) {
        this.workoutId = workoutId;
        this.paceIndex = paceIndex;
        this.distance = distance;
        this.type = type;
        this.pace = pace;
        this.pointIndex = pointIndex;
        this.correction = correction;
    }

    public void __setDaoSession(DaoSession daoSession) {
        this.daoSession = daoSession;
        this.myDao = daoSession != null ? daoSession.getHuaweiWorkoutPaceSampleDao() : null;
    }

    public long getWorkoutId() {
        return this.workoutId;
    }

    public void setWorkoutId(long workoutId) {
        this.workoutId = workoutId;
    }

    public int getPaceIndex() {
        return this.paceIndex;
    }

    public void setPaceIndex(int paceIndex) {
        this.paceIndex = paceIndex;
    }

    public int getDistance() {
        return this.distance;
    }

    public void setDistance(int distance) {
        this.distance = distance;
    }

    public byte getType() {
        return this.type;
    }

    public void setType(byte type) {
        this.type = type;
    }

    public int getPace() {
        return this.pace;
    }

    public void setPace(int pace) {
        this.pace = pace;
    }

    public int getPointIndex() {
        return this.pointIndex;
    }

    public void setPointIndex(int pointIndex) {
        this.pointIndex = pointIndex;
    }

    public Integer getCorrection() {
        return this.correction;
    }

    public void setCorrection(Integer correction) {
        this.correction = correction;
    }

    public HuaweiWorkoutSummarySample getHuaweiWorkoutSummarySample() {
        long __key = this.workoutId;
        if (this.huaweiWorkoutSummarySample__resolvedKey == null || !this.huaweiWorkoutSummarySample__resolvedKey.equals(Long.valueOf(__key))) {
            if (this.daoSession == null) {
                throw new DaoException("Entity is detached from DAO context");
            }
            HuaweiWorkoutSummarySampleDao targetDao = this.daoSession.getHuaweiWorkoutSummarySampleDao();
            HuaweiWorkoutSummarySample huaweiWorkoutSummarySampleNew = targetDao.load(Long.valueOf(__key));
            synchronized (this) {
                this.huaweiWorkoutSummarySample = huaweiWorkoutSummarySampleNew;
                this.huaweiWorkoutSummarySample__resolvedKey = Long.valueOf(__key);
            }
        }
        return this.huaweiWorkoutSummarySample;
    }

    public void setHuaweiWorkoutSummarySample(HuaweiWorkoutSummarySample huaweiWorkoutSummarySample) {
        if (huaweiWorkoutSummarySample == null) {
            throw new DaoException("To-one property 'workoutId' has not-null constraint; cannot set to-one to null");
        }
        synchronized (this) {
            this.huaweiWorkoutSummarySample = huaweiWorkoutSummarySample;
            this.workoutId = huaweiWorkoutSummarySample.getWorkoutId().longValue();
            this.huaweiWorkoutSummarySample__resolvedKey = Long.valueOf(this.workoutId);
        }
    }

    public void delete() {
        if (this.myDao == null) {
            throw new DaoException("Entity is detached from DAO context");
        }
        this.myDao.delete(this);
    }

    public void update() {
        if (this.myDao == null) {
            throw new DaoException("Entity is detached from DAO context");
        }
        this.myDao.update(this);
    }

    public void refresh() {
        if (this.myDao == null) {
            throw new DaoException("Entity is detached from DAO context");
        }
        this.myDao.refresh(this);
    }
}
