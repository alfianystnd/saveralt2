package id.icapps.savera.entities;

import de.greenrobot.dao.DaoException;

/* loaded from: classes9.dex */
public class XiaomiDailySummarySample extends AbstractTimeSample {
    private Integer calories;
    private transient DaoSession daoSession;
    private Device device;
    private long deviceId;
    private Long device__resolvedKey;
    private Integer hrAvg;
    private Integer hrMax;
    private Integer hrMaxTs;
    private Integer hrMin;
    private Integer hrMinTs;
    private Integer hrResting;
    private transient XiaomiDailySummarySampleDao myDao;
    private Integer spo2Avg;
    private Integer spo2Max;
    private Integer spo2MaxTs;
    private Integer spo2Min;
    private Integer spo2MinTs;
    private Integer standing;
    private Integer steps;
    private Integer stressAvg;
    private Integer stressMax;
    private Integer stressMin;
    private long timestamp;
    private Integer timezone;
    private Integer trainingLoadDay;
    private Integer trainingLoadLevel;
    private Integer trainingLoadWeek;
    private User user;
    private long userId;
    private Long user__resolvedKey;
    private Integer vitalityCurrent;
    private Integer vitalityIncreaseHigh;
    private Integer vitalityIncreaseLight;
    private Integer vitalityIncreaseModerate;

    public XiaomiDailySummarySample() {
    }

    public XiaomiDailySummarySample(long timestamp, long deviceId) {
        this.timestamp = timestamp;
        this.deviceId = deviceId;
    }

    public XiaomiDailySummarySample(long timestamp, long deviceId, long userId, Integer timezone, Integer steps, Integer hrResting, Integer hrMax, Integer hrMaxTs, Integer hrMin, Integer hrMinTs, Integer hrAvg, Integer stressAvg, Integer stressMax, Integer stressMin, Integer standing, Integer calories, Integer spo2Max, Integer spo2MaxTs, Integer spo2Min, Integer spo2MinTs, Integer spo2Avg, Integer trainingLoadDay, Integer trainingLoadWeek, Integer trainingLoadLevel, Integer vitalityIncreaseLight, Integer vitalityIncreaseModerate, Integer vitalityIncreaseHigh, Integer vitalityCurrent) {
        this.timestamp = timestamp;
        this.deviceId = deviceId;
        this.userId = userId;
        this.timezone = timezone;
        this.steps = steps;
        this.hrResting = hrResting;
        this.hrMax = hrMax;
        this.hrMaxTs = hrMaxTs;
        this.hrMin = hrMin;
        this.hrMinTs = hrMinTs;
        this.hrAvg = hrAvg;
        this.stressAvg = stressAvg;
        this.stressMax = stressMax;
        this.stressMin = stressMin;
        this.standing = standing;
        this.calories = calories;
        this.spo2Max = spo2Max;
        this.spo2MaxTs = spo2MaxTs;
        this.spo2Min = spo2Min;
        this.spo2MinTs = spo2MinTs;
        this.spo2Avg = spo2Avg;
        this.trainingLoadDay = trainingLoadDay;
        this.trainingLoadWeek = trainingLoadWeek;
        this.trainingLoadLevel = trainingLoadLevel;
        this.vitalityIncreaseLight = vitalityIncreaseLight;
        this.vitalityIncreaseModerate = vitalityIncreaseModerate;
        this.vitalityIncreaseHigh = vitalityIncreaseHigh;
        this.vitalityCurrent = vitalityCurrent;
    }

    public void __setDaoSession(DaoSession daoSession) {
        this.daoSession = daoSession;
        this.myDao = daoSession != null ? daoSession.getXiaomiDailySummarySampleDao() : null;
    }

    @Override // id.icapps.savera.model.TimeSample
    public long getTimestamp() {
        return this.timestamp;
    }

    @Override // id.icapps.savera.entities.AbstractTimeSample
    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }

    @Override // id.icapps.savera.entities.AbstractTimeSample
    public long getDeviceId() {
        return this.deviceId;
    }

    @Override // id.icapps.savera.entities.AbstractTimeSample
    public void setDeviceId(long deviceId) {
        this.deviceId = deviceId;
    }

    @Override // id.icapps.savera.entities.AbstractTimeSample
    public long getUserId() {
        return this.userId;
    }

    @Override // id.icapps.savera.entities.AbstractTimeSample
    public void setUserId(long userId) {
        this.userId = userId;
    }

    public Integer getTimezone() {
        return this.timezone;
    }

    public void setTimezone(Integer timezone) {
        this.timezone = timezone;
    }

    public Integer getSteps() {
        return this.steps;
    }

    public void setSteps(Integer steps) {
        this.steps = steps;
    }

    public Integer getHrResting() {
        return this.hrResting;
    }

    public void setHrResting(Integer hrResting) {
        this.hrResting = hrResting;
    }

    public Integer getHrMax() {
        return this.hrMax;
    }

    public void setHrMax(Integer hrMax) {
        this.hrMax = hrMax;
    }

    public Integer getHrMaxTs() {
        return this.hrMaxTs;
    }

    public void setHrMaxTs(Integer hrMaxTs) {
        this.hrMaxTs = hrMaxTs;
    }

    public Integer getHrMin() {
        return this.hrMin;
    }

    public void setHrMin(Integer hrMin) {
        this.hrMin = hrMin;
    }

    public Integer getHrMinTs() {
        return this.hrMinTs;
    }

    public void setHrMinTs(Integer hrMinTs) {
        this.hrMinTs = hrMinTs;
    }

    public Integer getHrAvg() {
        return this.hrAvg;
    }

    public void setHrAvg(Integer hrAvg) {
        this.hrAvg = hrAvg;
    }

    public Integer getStressAvg() {
        return this.stressAvg;
    }

    public void setStressAvg(Integer stressAvg) {
        this.stressAvg = stressAvg;
    }

    public Integer getStressMax() {
        return this.stressMax;
    }

    public void setStressMax(Integer stressMax) {
        this.stressMax = stressMax;
    }

    public Integer getStressMin() {
        return this.stressMin;
    }

    public void setStressMin(Integer stressMin) {
        this.stressMin = stressMin;
    }

    public Integer getStanding() {
        return this.standing;
    }

    public void setStanding(Integer standing) {
        this.standing = standing;
    }

    public Integer getCalories() {
        return this.calories;
    }

    public void setCalories(Integer calories) {
        this.calories = calories;
    }

    public Integer getSpo2Max() {
        return this.spo2Max;
    }

    public void setSpo2Max(Integer spo2Max) {
        this.spo2Max = spo2Max;
    }

    public Integer getSpo2MaxTs() {
        return this.spo2MaxTs;
    }

    public void setSpo2MaxTs(Integer spo2MaxTs) {
        this.spo2MaxTs = spo2MaxTs;
    }

    public Integer getSpo2Min() {
        return this.spo2Min;
    }

    public void setSpo2Min(Integer spo2Min) {
        this.spo2Min = spo2Min;
    }

    public Integer getSpo2MinTs() {
        return this.spo2MinTs;
    }

    public void setSpo2MinTs(Integer spo2MinTs) {
        this.spo2MinTs = spo2MinTs;
    }

    public Integer getSpo2Avg() {
        return this.spo2Avg;
    }

    public void setSpo2Avg(Integer spo2Avg) {
        this.spo2Avg = spo2Avg;
    }

    public Integer getTrainingLoadDay() {
        return this.trainingLoadDay;
    }

    public void setTrainingLoadDay(Integer trainingLoadDay) {
        this.trainingLoadDay = trainingLoadDay;
    }

    public Integer getTrainingLoadWeek() {
        return this.trainingLoadWeek;
    }

    public void setTrainingLoadWeek(Integer trainingLoadWeek) {
        this.trainingLoadWeek = trainingLoadWeek;
    }

    public Integer getTrainingLoadLevel() {
        return this.trainingLoadLevel;
    }

    public void setTrainingLoadLevel(Integer trainingLoadLevel) {
        this.trainingLoadLevel = trainingLoadLevel;
    }

    public Integer getVitalityIncreaseLight() {
        return this.vitalityIncreaseLight;
    }

    public void setVitalityIncreaseLight(Integer vitalityIncreaseLight) {
        this.vitalityIncreaseLight = vitalityIncreaseLight;
    }

    public Integer getVitalityIncreaseModerate() {
        return this.vitalityIncreaseModerate;
    }

    public void setVitalityIncreaseModerate(Integer vitalityIncreaseModerate) {
        this.vitalityIncreaseModerate = vitalityIncreaseModerate;
    }

    public Integer getVitalityIncreaseHigh() {
        return this.vitalityIncreaseHigh;
    }

    public void setVitalityIncreaseHigh(Integer vitalityIncreaseHigh) {
        this.vitalityIncreaseHigh = vitalityIncreaseHigh;
    }

    public Integer getVitalityCurrent() {
        return this.vitalityCurrent;
    }

    public void setVitalityCurrent(Integer vitalityCurrent) {
        this.vitalityCurrent = vitalityCurrent;
    }

    public Device getDevice() {
        long __key = this.deviceId;
        if (this.device__resolvedKey == null || !this.device__resolvedKey.equals(Long.valueOf(__key))) {
            if (this.daoSession == null) {
                throw new DaoException("Entity is detached from DAO context");
            }
            DeviceDao targetDao = this.daoSession.getDeviceDao();
            Device deviceNew = targetDao.load(Long.valueOf(__key));
            synchronized (this) {
                this.device = deviceNew;
                this.device__resolvedKey = Long.valueOf(__key);
            }
        }
        return this.device;
    }

    public void setDevice(Device device) {
        if (device == null) {
            throw new DaoException("To-one property 'deviceId' has not-null constraint; cannot set to-one to null");
        }
        synchronized (this) {
            this.device = device;
            this.deviceId = device.getId().longValue();
            this.device__resolvedKey = Long.valueOf(this.deviceId);
        }
    }

    public User getUser() {
        long __key = this.userId;
        if (this.user__resolvedKey == null || !this.user__resolvedKey.equals(Long.valueOf(__key))) {
            if (this.daoSession == null) {
                throw new DaoException("Entity is detached from DAO context");
            }
            UserDao targetDao = this.daoSession.getUserDao();
            User userNew = targetDao.load(Long.valueOf(__key));
            synchronized (this) {
                this.user = userNew;
                this.user__resolvedKey = Long.valueOf(__key);
            }
        }
        return this.user;
    }

    public void setUser(User user) {
        if (user == null) {
            throw new DaoException("To-one property 'userId' has not-null constraint; cannot set to-one to null");
        }
        synchronized (this) {
            this.user = user;
            this.userId = user.getId().longValue();
            this.user__resolvedKey = Long.valueOf(this.userId);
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
