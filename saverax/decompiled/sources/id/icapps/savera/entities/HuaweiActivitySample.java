package id.icapps.savera.entities;

import de.greenrobot.dao.DaoException;

/* loaded from: classes9.dex */
public class HuaweiActivitySample extends AbstractActivitySample {
    private int calories;
    private transient DaoSession daoSession;
    private Device device;
    private long deviceId;
    private Long device__resolvedKey;
    private int distance;
    private int heartRate;
    private transient HuaweiActivitySampleDao myDao;
    private int otherTimestamp;
    private int rawIntensity;
    private int rawKind;
    private byte source;
    private int spo;
    private int steps;
    private int timestamp;
    private User user;
    private long userId;
    private Long user__resolvedKey;

    public HuaweiActivitySample() {
    }

    public HuaweiActivitySample(int timestamp, long deviceId, int otherTimestamp, byte source) {
        this.timestamp = timestamp;
        this.deviceId = deviceId;
        this.otherTimestamp = otherTimestamp;
        this.source = source;
    }

    public HuaweiActivitySample(int timestamp, long deviceId, long userId, int otherTimestamp, byte source, int rawKind, int rawIntensity, int steps, int calories, int distance, int spo, int heartRate) {
        this.timestamp = timestamp;
        this.deviceId = deviceId;
        this.userId = userId;
        this.otherTimestamp = otherTimestamp;
        this.source = source;
        this.rawKind = rawKind;
        this.rawIntensity = rawIntensity;
        this.steps = steps;
        this.calories = calories;
        this.distance = distance;
        this.spo = spo;
        this.heartRate = heartRate;
    }

    public void __setDaoSession(DaoSession daoSession) {
        this.daoSession = daoSession;
        this.myDao = daoSession != null ? daoSession.getHuaweiActivitySampleDao() : null;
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

    public int getOtherTimestamp() {
        return this.otherTimestamp;
    }

    public void setOtherTimestamp(int otherTimestamp) {
        this.otherTimestamp = otherTimestamp;
    }

    public byte getSource() {
        return this.source;
    }

    public void setSource(byte source) {
        this.source = source;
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
    public int getSteps() {
        return this.steps;
    }

    @Override // id.icapps.savera.entities.AbstractActivitySample
    public void setSteps(int steps) {
        this.steps = steps;
    }

    @Override // id.icapps.savera.entities.AbstractActivitySample, id.icapps.savera.model.ActivitySample
    public int getActiveCalories() {
        return getCalories();
    }

    public int getCalories() {
        return this.calories;
    }

    public void setCalories(int calories) {
        this.calories = calories;
    }

    @Override // id.icapps.savera.entities.AbstractActivitySample, id.icapps.savera.model.ActivitySample
    public int getDistanceCm() {
        return getDistance() * 100;
    }

    public int getDistance() {
        return this.distance;
    }

    public void setDistance(int distance) {
        this.distance = distance;
    }

    public int getSpo() {
        return this.spo;
    }

    public void setSpo(int spo) {
        this.spo = spo;
    }

    @Override // id.icapps.savera.entities.AbstractActivitySample, id.icapps.savera.model.ActivitySample
    public int getHeartRate() {
        return this.heartRate;
    }

    @Override // id.icapps.savera.entities.AbstractActivitySample, id.icapps.savera.model.ActivitySample
    public void setHeartRate(int heartRate) {
        this.heartRate = heartRate;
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
