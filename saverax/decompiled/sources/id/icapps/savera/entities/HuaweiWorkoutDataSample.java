package id.icapps.savera.entities;

import de.greenrobot.dao.DaoException;

/* loaded from: classes9.dex */
public class HuaweiWorkoutDataSample {
    private Integer altitude;
    private byte backFootLanding;
    private short cadence;
    private short calories;
    private short cyclingPower;
    private transient DaoSession daoSession;
    private byte[] dataErrorHex;
    private byte eversionAngle;
    private byte foreFootLanding;
    private short frequency;
    private short groundContactTime;
    private byte heartRate;
    private HuaweiWorkoutSummarySample huaweiWorkoutSummarySample;
    private Long huaweiWorkoutSummarySample__resolvedKey;
    private byte impact;
    private byte midFootLanding;
    private transient HuaweiWorkoutDataSampleDao myDao;
    private short speed;
    private short stepLength;
    private byte stepRate;
    private short strokeRate;
    private short swingAngle;
    private short swolf;
    private int timestamp;
    private long workoutId;

    public HuaweiWorkoutDataSample() {
    }

    public HuaweiWorkoutDataSample(long workoutId, int timestamp) {
        this.workoutId = workoutId;
        this.timestamp = timestamp;
    }

    public HuaweiWorkoutDataSample(long workoutId, int timestamp, byte heartRate, short speed, byte stepRate, short cadence, short stepLength, short groundContactTime, byte impact, short swingAngle, byte foreFootLanding, byte midFootLanding, byte backFootLanding, byte eversionAngle, short swolf, short strokeRate, byte[] dataErrorHex, short calories, short cyclingPower, short frequency, Integer altitude) {
        this.workoutId = workoutId;
        this.timestamp = timestamp;
        this.heartRate = heartRate;
        this.speed = speed;
        this.stepRate = stepRate;
        this.cadence = cadence;
        this.stepLength = stepLength;
        this.groundContactTime = groundContactTime;
        this.impact = impact;
        this.swingAngle = swingAngle;
        this.foreFootLanding = foreFootLanding;
        this.midFootLanding = midFootLanding;
        this.backFootLanding = backFootLanding;
        this.eversionAngle = eversionAngle;
        this.swolf = swolf;
        this.strokeRate = strokeRate;
        this.dataErrorHex = dataErrorHex;
        this.calories = calories;
        this.cyclingPower = cyclingPower;
        this.frequency = frequency;
        this.altitude = altitude;
    }

    public void __setDaoSession(DaoSession daoSession) {
        this.daoSession = daoSession;
        this.myDao = daoSession != null ? daoSession.getHuaweiWorkoutDataSampleDao() : null;
    }

    public long getWorkoutId() {
        return this.workoutId;
    }

    public void setWorkoutId(long workoutId) {
        this.workoutId = workoutId;
    }

    public int getTimestamp() {
        return this.timestamp;
    }

    public void setTimestamp(int timestamp) {
        this.timestamp = timestamp;
    }

    public byte getHeartRate() {
        return this.heartRate;
    }

    public void setHeartRate(byte heartRate) {
        this.heartRate = heartRate;
    }

    public short getSpeed() {
        return this.speed;
    }

    public void setSpeed(short speed) {
        this.speed = speed;
    }

    public byte getStepRate() {
        return this.stepRate;
    }

    public void setStepRate(byte stepRate) {
        this.stepRate = stepRate;
    }

    public short getCadence() {
        return this.cadence;
    }

    public void setCadence(short cadence) {
        this.cadence = cadence;
    }

    public short getStepLength() {
        return this.stepLength;
    }

    public void setStepLength(short stepLength) {
        this.stepLength = stepLength;
    }

    public short getGroundContactTime() {
        return this.groundContactTime;
    }

    public void setGroundContactTime(short groundContactTime) {
        this.groundContactTime = groundContactTime;
    }

    public byte getImpact() {
        return this.impact;
    }

    public void setImpact(byte impact) {
        this.impact = impact;
    }

    public short getSwingAngle() {
        return this.swingAngle;
    }

    public void setSwingAngle(short swingAngle) {
        this.swingAngle = swingAngle;
    }

    public byte getForeFootLanding() {
        return this.foreFootLanding;
    }

    public void setForeFootLanding(byte foreFootLanding) {
        this.foreFootLanding = foreFootLanding;
    }

    public byte getMidFootLanding() {
        return this.midFootLanding;
    }

    public void setMidFootLanding(byte midFootLanding) {
        this.midFootLanding = midFootLanding;
    }

    public byte getBackFootLanding() {
        return this.backFootLanding;
    }

    public void setBackFootLanding(byte backFootLanding) {
        this.backFootLanding = backFootLanding;
    }

    public byte getEversionAngle() {
        return this.eversionAngle;
    }

    public void setEversionAngle(byte eversionAngle) {
        this.eversionAngle = eversionAngle;
    }

    public short getSwolf() {
        return this.swolf;
    }

    public void setSwolf(short swolf) {
        this.swolf = swolf;
    }

    public short getStrokeRate() {
        return this.strokeRate;
    }

    public void setStrokeRate(short strokeRate) {
        this.strokeRate = strokeRate;
    }

    public byte[] getDataErrorHex() {
        return this.dataErrorHex;
    }

    public void setDataErrorHex(byte[] dataErrorHex) {
        this.dataErrorHex = dataErrorHex;
    }

    public short getCalories() {
        return this.calories;
    }

    public void setCalories(short calories) {
        this.calories = calories;
    }

    public short getCyclingPower() {
        return this.cyclingPower;
    }

    public void setCyclingPower(short cyclingPower) {
        this.cyclingPower = cyclingPower;
    }

    public short getFrequency() {
        return this.frequency;
    }

    public void setFrequency(short frequency) {
        this.frequency = frequency;
    }

    public Integer getAltitude() {
        return this.altitude;
    }

    public void setAltitude(Integer altitude) {
        this.altitude = altitude;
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
