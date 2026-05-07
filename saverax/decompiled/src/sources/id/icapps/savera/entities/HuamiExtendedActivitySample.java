package id.icapps.savera.entities;

import de.greenrobot.dao.DaoException;

/* loaded from: classes9.dex */
public class HuamiExtendedActivitySample extends MiBandActivitySample {
    private transient DaoSession daoSession;
    private Integer deepSleep;
    private Device device;
    private long deviceId;
    private Long device__resolvedKey;
    private int heartRate;
    private transient HuamiExtendedActivitySampleDao myDao;
    private int rawIntensity;
    private int rawKind;
    private Integer remSleep;
    private Integer sleep;
    private int steps;
    private int timestamp;
    private Integer unknown1;
    private User user;
    private long userId;
    private Long user__resolvedKey;

    public HuamiExtendedActivitySample() {
    }

    public HuamiExtendedActivitySample(int timestamp, long deviceId) {
        this.timestamp = timestamp;
        this.deviceId = deviceId;
    }

    public HuamiExtendedActivitySample(int timestamp, long deviceId, long userId, int rawIntensity, int steps, int rawKind, int heartRate, Integer unknown1, Integer sleep, Integer deepSleep, Integer remSleep) {
        this.timestamp = timestamp;
        this.deviceId = deviceId;
        this.userId = userId;
        this.rawIntensity = rawIntensity;
        this.steps = steps;
        this.rawKind = rawKind;
        this.heartRate = heartRate;
        this.unknown1 = unknown1;
        this.sleep = sleep;
        this.deepSleep = deepSleep;
        this.remSleep = remSleep;
    }

    @Override // id.icapps.savera.entities.MiBandActivitySample
    public void __setDaoSession(DaoSession daoSession) {
        this.daoSession = daoSession;
        this.myDao = daoSession != null ? daoSession.getHuamiExtendedActivitySampleDao() : null;
    }

    @Override // id.icapps.savera.entities.MiBandActivitySample, id.icapps.savera.model.TimeStamped
    public int getTimestamp() {
        return this.timestamp;
    }

    @Override // id.icapps.savera.entities.MiBandActivitySample, id.icapps.savera.entities.AbstractActivitySample
    public void setTimestamp(int timestamp) {
        this.timestamp = timestamp;
    }

    @Override // id.icapps.savera.entities.MiBandActivitySample, id.icapps.savera.entities.AbstractActivitySample
    public long getDeviceId() {
        return this.deviceId;
    }

    @Override // id.icapps.savera.entities.MiBandActivitySample, id.icapps.savera.entities.AbstractActivitySample
    public void setDeviceId(long deviceId) {
        this.deviceId = deviceId;
    }

    @Override // id.icapps.savera.entities.MiBandActivitySample, id.icapps.savera.entities.AbstractActivitySample
    public long getUserId() {
        return this.userId;
    }

    @Override // id.icapps.savera.entities.MiBandActivitySample, id.icapps.savera.entities.AbstractActivitySample
    public void setUserId(long userId) {
        this.userId = userId;
    }

    @Override // id.icapps.savera.entities.MiBandActivitySample, id.icapps.savera.entities.AbstractActivitySample, id.icapps.savera.model.ActivitySample
    public int getRawIntensity() {
        return this.rawIntensity;
    }

    @Override // id.icapps.savera.entities.MiBandActivitySample, id.icapps.savera.entities.AbstractActivitySample
    public void setRawIntensity(int rawIntensity) {
        this.rawIntensity = rawIntensity;
    }

    @Override // id.icapps.savera.entities.MiBandActivitySample, id.icapps.savera.entities.AbstractActivitySample, id.icapps.savera.model.ActivitySample
    public int getSteps() {
        return this.steps;
    }

    @Override // id.icapps.savera.entities.MiBandActivitySample, id.icapps.savera.entities.AbstractActivitySample
    public void setSteps(int steps) {
        this.steps = steps;
    }

    @Override // id.icapps.savera.entities.MiBandActivitySample, id.icapps.savera.entities.AbstractActivitySample, id.icapps.savera.model.ActivitySample
    public int getRawKind() {
        return this.rawKind;
    }

    @Override // id.icapps.savera.entities.MiBandActivitySample, id.icapps.savera.entities.AbstractActivitySample
    public void setRawKind(int rawKind) {
        this.rawKind = rawKind;
    }

    @Override // id.icapps.savera.entities.MiBandActivitySample, id.icapps.savera.entities.AbstractActivitySample, id.icapps.savera.model.ActivitySample
    public int getHeartRate() {
        return this.heartRate;
    }

    @Override // id.icapps.savera.entities.MiBandActivitySample, id.icapps.savera.entities.AbstractActivitySample, id.icapps.savera.model.ActivitySample
    public void setHeartRate(int heartRate) {
        this.heartRate = heartRate;
    }

    public Integer getUnknown1() {
        return this.unknown1;
    }

    public void setUnknown1(Integer unknown1) {
        this.unknown1 = unknown1;
    }

    public Integer getSleep() {
        return this.sleep;
    }

    public void setSleep(Integer sleep) {
        this.sleep = sleep;
    }

    public Integer getDeepSleep() {
        return this.deepSleep;
    }

    public void setDeepSleep(Integer deepSleep) {
        this.deepSleep = deepSleep;
    }

    public Integer getRemSleep() {
        return this.remSleep;
    }

    public void setRemSleep(Integer remSleep) {
        this.remSleep = remSleep;
    }

    @Override // id.icapps.savera.entities.MiBandActivitySample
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

    @Override // id.icapps.savera.entities.MiBandActivitySample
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

    @Override // id.icapps.savera.entities.MiBandActivitySample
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

    @Override // id.icapps.savera.entities.MiBandActivitySample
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

    @Override // id.icapps.savera.entities.MiBandActivitySample
    public void delete() {
        if (this.myDao == null) {
            throw new DaoException("Entity is detached from DAO context");
        }
        this.myDao.delete(this);
    }

    @Override // id.icapps.savera.entities.MiBandActivitySample
    public void update() {
        if (this.myDao == null) {
            throw new DaoException("Entity is detached from DAO context");
        }
        this.myDao.update(this);
    }

    @Override // id.icapps.savera.entities.MiBandActivitySample
    public void refresh() {
        if (this.myDao == null) {
            throw new DaoException("Entity is detached from DAO context");
        }
        this.myDao.refresh(this);
    }
}
