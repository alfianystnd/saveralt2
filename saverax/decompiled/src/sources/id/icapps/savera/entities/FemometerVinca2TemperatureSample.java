package id.icapps.savera.entities;

import de.greenrobot.dao.DaoException;

/* loaded from: classes9.dex */
public class FemometerVinca2TemperatureSample extends AbstractTemperatureSample {
    private transient DaoSession daoSession;
    private Device device;
    private long deviceId;
    private Long device__resolvedKey;
    private transient FemometerVinca2TemperatureSampleDao myDao;
    private float temperature;
    private int temperatureType;
    private long timestamp;
    private User user;
    private long userId;
    private Long user__resolvedKey;

    public FemometerVinca2TemperatureSample() {
    }

    public FemometerVinca2TemperatureSample(long timestamp, long deviceId) {
        this.timestamp = timestamp;
        this.deviceId = deviceId;
    }

    public FemometerVinca2TemperatureSample(long timestamp, long deviceId, long userId, float temperature, int temperatureType) {
        this.timestamp = timestamp;
        this.deviceId = deviceId;
        this.userId = userId;
        this.temperature = temperature;
        this.temperatureType = temperatureType;
    }

    public void __setDaoSession(DaoSession daoSession) {
        this.daoSession = daoSession;
        this.myDao = daoSession != null ? daoSession.getFemometerVinca2TemperatureSampleDao() : null;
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

    @Override // id.icapps.savera.model.TemperatureSample
    public float getTemperature() {
        return this.temperature;
    }

    public void setTemperature(float temperature) {
        this.temperature = temperature;
    }

    @Override // id.icapps.savera.model.TemperatureSample
    public int getTemperatureType() {
        return this.temperatureType;
    }

    public void setTemperatureType(int temperatureType) {
        this.temperatureType = temperatureType;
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
