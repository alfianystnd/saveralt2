package id.icapps.savera.entities;

import de.greenrobot.dao.DaoException;

/* loaded from: classes9.dex */
public class XiaomiSleepTimeSample extends AbstractTimeSample {
    private Integer awakeDuration;
    private transient DaoSession daoSession;
    private Integer deepSleepDuration;
    private Device device;
    private long deviceId;
    private Long device__resolvedKey;
    private Boolean isAwake;
    private Integer lightSleepDuration;
    private transient XiaomiSleepTimeSampleDao myDao;
    private Integer remSleepDuration;
    private long timestamp;
    private Integer totalDuration;
    private User user;
    private long userId;
    private Long user__resolvedKey;
    private Long wakeupTime;

    public XiaomiSleepTimeSample() {
    }

    public XiaomiSleepTimeSample(long timestamp, long deviceId) {
        this.timestamp = timestamp;
        this.deviceId = deviceId;
    }

    public XiaomiSleepTimeSample(long timestamp, long deviceId, long userId, Long wakeupTime, Boolean isAwake, Integer totalDuration, Integer deepSleepDuration, Integer lightSleepDuration, Integer remSleepDuration, Integer awakeDuration) {
        this.timestamp = timestamp;
        this.deviceId = deviceId;
        this.userId = userId;
        this.wakeupTime = wakeupTime;
        this.isAwake = isAwake;
        this.totalDuration = totalDuration;
        this.deepSleepDuration = deepSleepDuration;
        this.lightSleepDuration = lightSleepDuration;
        this.remSleepDuration = remSleepDuration;
        this.awakeDuration = awakeDuration;
    }

    public void __setDaoSession(DaoSession daoSession) {
        this.daoSession = daoSession;
        this.myDao = daoSession != null ? daoSession.getXiaomiSleepTimeSampleDao() : null;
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

    public Long getWakeupTime() {
        return this.wakeupTime;
    }

    public void setWakeupTime(Long wakeupTime) {
        this.wakeupTime = wakeupTime;
    }

    public Boolean getIsAwake() {
        return this.isAwake;
    }

    public void setIsAwake(Boolean isAwake) {
        this.isAwake = isAwake;
    }

    public Integer getTotalDuration() {
        return this.totalDuration;
    }

    public void setTotalDuration(Integer totalDuration) {
        this.totalDuration = totalDuration;
    }

    public Integer getDeepSleepDuration() {
        return this.deepSleepDuration;
    }

    public void setDeepSleepDuration(Integer deepSleepDuration) {
        this.deepSleepDuration = deepSleepDuration;
    }

    public Integer getLightSleepDuration() {
        return this.lightSleepDuration;
    }

    public void setLightSleepDuration(Integer lightSleepDuration) {
        this.lightSleepDuration = lightSleepDuration;
    }

    public Integer getRemSleepDuration() {
        return this.remSleepDuration;
    }

    public void setRemSleepDuration(Integer remSleepDuration) {
        this.remSleepDuration = remSleepDuration;
    }

    public Integer getAwakeDuration() {
        return this.awakeDuration;
    }

    public void setAwakeDuration(Integer awakeDuration) {
        this.awakeDuration = awakeDuration;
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
