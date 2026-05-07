package id.icapps.savera.entities;

import de.greenrobot.dao.DaoException;

/* loaded from: classes9.dex */
public class GarminHrvSummarySample extends AbstractHrvSummarySample {
    private Integer baselineBalancedLower;
    private Integer baselineBalancedUpper;
    private Integer baselineLowUpper;
    private transient DaoSession daoSession;
    private Device device;
    private long deviceId;
    private Long device__resolvedKey;
    private Integer lastNight5MinHigh;
    private Integer lastNightAverage;
    private transient GarminHrvSummarySampleDao myDao;
    private Integer statusNum;
    private long timestamp;
    private User user;
    private long userId;
    private Long user__resolvedKey;
    private Integer weeklyAverage;

    public GarminHrvSummarySample() {
    }

    public GarminHrvSummarySample(long timestamp, long deviceId) {
        this.timestamp = timestamp;
        this.deviceId = deviceId;
    }

    public GarminHrvSummarySample(long timestamp, long deviceId, long userId, Integer weeklyAverage, Integer lastNightAverage, Integer lastNight5MinHigh, Integer baselineLowUpper, Integer baselineBalancedLower, Integer baselineBalancedUpper, Integer statusNum) {
        this.timestamp = timestamp;
        this.deviceId = deviceId;
        this.userId = userId;
        this.weeklyAverage = weeklyAverage;
        this.lastNightAverage = lastNightAverage;
        this.lastNight5MinHigh = lastNight5MinHigh;
        this.baselineLowUpper = baselineLowUpper;
        this.baselineBalancedLower = baselineBalancedLower;
        this.baselineBalancedUpper = baselineBalancedUpper;
        this.statusNum = statusNum;
    }

    public void __setDaoSession(DaoSession daoSession) {
        this.daoSession = daoSession;
        this.myDao = daoSession != null ? daoSession.getGarminHrvSummarySampleDao() : null;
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

    @Override // id.icapps.savera.model.HrvSummarySample
    public Integer getWeeklyAverage() {
        return this.weeklyAverage;
    }

    public void setWeeklyAverage(Integer weeklyAverage) {
        this.weeklyAverage = weeklyAverage;
    }

    @Override // id.icapps.savera.model.HrvSummarySample
    public Integer getLastNightAverage() {
        return this.lastNightAverage;
    }

    public void setLastNightAverage(Integer lastNightAverage) {
        this.lastNightAverage = lastNightAverage;
    }

    @Override // id.icapps.savera.model.HrvSummarySample
    public Integer getLastNight5MinHigh() {
        return this.lastNight5MinHigh;
    }

    public void setLastNight5MinHigh(Integer lastNight5MinHigh) {
        this.lastNight5MinHigh = lastNight5MinHigh;
    }

    @Override // id.icapps.savera.model.HrvSummarySample
    public Integer getBaselineLowUpper() {
        return this.baselineLowUpper;
    }

    public void setBaselineLowUpper(Integer baselineLowUpper) {
        this.baselineLowUpper = baselineLowUpper;
    }

    @Override // id.icapps.savera.model.HrvSummarySample
    public Integer getBaselineBalancedLower() {
        return this.baselineBalancedLower;
    }

    public void setBaselineBalancedLower(Integer baselineBalancedLower) {
        this.baselineBalancedLower = baselineBalancedLower;
    }

    @Override // id.icapps.savera.model.HrvSummarySample
    public Integer getBaselineBalancedUpper() {
        return this.baselineBalancedUpper;
    }

    public void setBaselineBalancedUpper(Integer baselineBalancedUpper) {
        this.baselineBalancedUpper = baselineBalancedUpper;
    }

    @Override // id.icapps.savera.entities.AbstractHrvSummarySample
    public Integer getStatusNum() {
        return this.statusNum;
    }

    public void setStatusNum(Integer statusNum) {
        this.statusNum = statusNum;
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
