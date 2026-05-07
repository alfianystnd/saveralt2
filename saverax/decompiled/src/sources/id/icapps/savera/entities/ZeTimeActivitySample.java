package id.icapps.savera.entities;

import de.greenrobot.dao.DaoException;
import java.io.Serializable;

/* loaded from: classes9.dex */
public class ZeTimeActivitySample extends AbstractActivitySample implements Serializable {
    private Integer activeTimeMinutes;
    private Integer caloriesBurnt;
    private transient DaoSession daoSession;
    private Device device;
    private long deviceId;
    private Long device__resolvedKey;
    private Integer distanceMeters;
    private int heartRate;
    private transient ZeTimeActivitySampleDao myDao;
    private int rawIntensity;
    private int rawKind;
    private int steps;
    private int timestamp;
    private User user;
    private long userId;
    private Long user__resolvedKey;

    public ZeTimeActivitySample() {
    }

    public ZeTimeActivitySample(int timestamp, long deviceId) {
        this.timestamp = timestamp;
        this.deviceId = deviceId;
    }

    public ZeTimeActivitySample(int timestamp, long deviceId, long userId, int steps, int rawKind, int rawIntensity, int heartRate, Integer caloriesBurnt, Integer distanceMeters, Integer activeTimeMinutes) {
        this.timestamp = timestamp;
        this.deviceId = deviceId;
        this.userId = userId;
        this.steps = steps;
        this.rawKind = rawKind;
        this.rawIntensity = rawIntensity;
        this.heartRate = heartRate;
        this.caloriesBurnt = caloriesBurnt;
        this.distanceMeters = distanceMeters;
        this.activeTimeMinutes = activeTimeMinutes;
    }

    public void __setDaoSession(DaoSession daoSession) {
        this.daoSession = daoSession;
        this.myDao = daoSession != null ? daoSession.getZeTimeActivitySampleDao() : null;
    }

    @Override // id.icapps.savera.model.TimeStamped
    public int getTimestamp() {
        return this.timestamp;
    }

    @Override // id.icapps.savera.entities.AbstractActivitySample
    public void setTimestamp(int timestamp) {
        this.timestamp = timestamp;
    }

    @Override // id.icapps.savera.entities.AbstractActivitySample
    public long getDeviceId() {
        return this.deviceId;
    }

    @Override // id.icapps.savera.entities.AbstractActivitySample
    public void setDeviceId(long deviceId) {
        this.deviceId = deviceId;
    }

    @Override // id.icapps.savera.entities.AbstractActivitySample
    public long getUserId() {
        return this.userId;
    }

    @Override // id.icapps.savera.entities.AbstractActivitySample
    public void setUserId(long userId) {
        this.userId = userId;
    }

    @Override // id.icapps.savera.entities.AbstractActivitySample, id.icapps.savera.model.ActivitySample
    public int getSteps() {
        return this.steps;
    }

    @Override // id.icapps.savera.entities.AbstractActivitySample
    public void setSteps(int steps) {
        this.steps = steps;
    }

    @Override // id.icapps.savera.entities.AbstractActivitySample, id.icapps.savera.model.ActivitySample
    public int getRawKind() {
        return this.rawKind;
    }

    @Override // id.icapps.savera.entities.AbstractActivitySample
    public void setRawKind(int rawKind) {
        this.rawKind = rawKind;
    }

    @Override // id.icapps.savera.entities.AbstractActivitySample, id.icapps.savera.model.ActivitySample
    public int getRawIntensity() {
        return this.rawIntensity;
    }

    @Override // id.icapps.savera.entities.AbstractActivitySample
    public void setRawIntensity(int rawIntensity) {
        this.rawIntensity = rawIntensity;
    }

    @Override // id.icapps.savera.entities.AbstractActivitySample, id.icapps.savera.model.ActivitySample
    public int getHeartRate() {
        return this.heartRate;
    }

    @Override // id.icapps.savera.entities.AbstractActivitySample, id.icapps.savera.model.ActivitySample
    public void setHeartRate(int heartRate) {
        this.heartRate = heartRate;
    }

    public Integer getCaloriesBurnt() {
        return this.caloriesBurnt;
    }

    public void setCaloriesBurnt(Integer caloriesBurnt) {
        this.caloriesBurnt = caloriesBurnt;
    }

    public Integer getDistanceMeters() {
        return this.distanceMeters;
    }

    public void setDistanceMeters(Integer distanceMeters) {
        this.distanceMeters = distanceMeters;
    }

    public Integer getActiveTimeMinutes() {
        return this.activeTimeMinutes;
    }

    public void setActiveTimeMinutes(Integer activeTimeMinutes) {
        this.activeTimeMinutes = activeTimeMinutes;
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
