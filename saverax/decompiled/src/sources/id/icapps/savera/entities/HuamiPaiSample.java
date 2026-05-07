package id.icapps.savera.entities;

import de.greenrobot.dao.DaoException;

/* loaded from: classes9.dex */
public class HuamiPaiSample extends AbstractPaiSample {
    private transient DaoSession daoSession;
    private Device device;
    private long deviceId;
    private Long device__resolvedKey;
    private transient HuamiPaiSampleDao myDao;
    private float paiHigh;
    private float paiLow;
    private float paiModerate;
    private float paiToday;
    private float paiTotal;
    private int timeHigh;
    private int timeLow;
    private int timeModerate;
    private long timestamp;
    private User user;
    private long userId;
    private Long user__resolvedKey;
    private int utcOffset;

    public HuamiPaiSample() {
    }

    public HuamiPaiSample(long timestamp, long deviceId) {
        this.timestamp = timestamp;
        this.deviceId = deviceId;
    }

    public HuamiPaiSample(long timestamp, long deviceId, long userId, int utcOffset, float paiLow, float paiModerate, float paiHigh, int timeLow, int timeModerate, int timeHigh, float paiToday, float paiTotal) {
        this.timestamp = timestamp;
        this.deviceId = deviceId;
        this.userId = userId;
        this.utcOffset = utcOffset;
        this.paiLow = paiLow;
        this.paiModerate = paiModerate;
        this.paiHigh = paiHigh;
        this.timeLow = timeLow;
        this.timeModerate = timeModerate;
        this.timeHigh = timeHigh;
        this.paiToday = paiToday;
        this.paiTotal = paiTotal;
    }

    public void __setDaoSession(DaoSession daoSession) {
        this.daoSession = daoSession;
        this.myDao = daoSession != null ? daoSession.getHuamiPaiSampleDao() : null;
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

    public int getUtcOffset() {
        return this.utcOffset;
    }

    public void setUtcOffset(int utcOffset) {
        this.utcOffset = utcOffset;
    }

    @Override // id.icapps.savera.model.PaiSample
    public float getPaiLow() {
        return this.paiLow;
    }

    public void setPaiLow(float paiLow) {
        this.paiLow = paiLow;
    }

    @Override // id.icapps.savera.model.PaiSample
    public float getPaiModerate() {
        return this.paiModerate;
    }

    public void setPaiModerate(float paiModerate) {
        this.paiModerate = paiModerate;
    }

    @Override // id.icapps.savera.model.PaiSample
    public float getPaiHigh() {
        return this.paiHigh;
    }

    public void setPaiHigh(float paiHigh) {
        this.paiHigh = paiHigh;
    }

    @Override // id.icapps.savera.model.PaiSample
    public int getTimeLow() {
        return this.timeLow;
    }

    public void setTimeLow(int timeLow) {
        this.timeLow = timeLow;
    }

    @Override // id.icapps.savera.model.PaiSample
    public int getTimeModerate() {
        return this.timeModerate;
    }

    public void setTimeModerate(int timeModerate) {
        this.timeModerate = timeModerate;
    }

    @Override // id.icapps.savera.model.PaiSample
    public int getTimeHigh() {
        return this.timeHigh;
    }

    public void setTimeHigh(int timeHigh) {
        this.timeHigh = timeHigh;
    }

    @Override // id.icapps.savera.model.PaiSample
    public float getPaiToday() {
        return this.paiToday;
    }

    public void setPaiToday(float paiToday) {
        this.paiToday = paiToday;
    }

    @Override // id.icapps.savera.model.PaiSample
    public float getPaiTotal() {
        return this.paiTotal;
    }

    public void setPaiTotal(float paiTotal) {
        this.paiTotal = paiTotal;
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
