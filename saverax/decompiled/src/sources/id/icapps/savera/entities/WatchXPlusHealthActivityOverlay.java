package id.icapps.savera.entities;

import de.greenrobot.dao.DaoException;

/* loaded from: classes9.dex */
public class WatchXPlusHealthActivityOverlay {
    private transient DaoSession daoSession;
    private Device device;
    private long deviceId;
    private Long device__resolvedKey;
    private transient WatchXPlusHealthActivityOverlayDao myDao;
    private int rawKind;
    private byte[] rawWatchXPlusHealthData;
    private int timestampFrom;
    private int timestampTo;
    private User user;
    private long userId;
    private Long user__resolvedKey;

    public WatchXPlusHealthActivityOverlay() {
    }

    public WatchXPlusHealthActivityOverlay(int timestampFrom, int timestampTo, int rawKind, long deviceId) {
        this.timestampFrom = timestampFrom;
        this.timestampTo = timestampTo;
        this.rawKind = rawKind;
        this.deviceId = deviceId;
    }

    public WatchXPlusHealthActivityOverlay(int timestampFrom, int timestampTo, int rawKind, long deviceId, long userId, byte[] rawWatchXPlusHealthData) {
        this.timestampFrom = timestampFrom;
        this.timestampTo = timestampTo;
        this.rawKind = rawKind;
        this.deviceId = deviceId;
        this.userId = userId;
        this.rawWatchXPlusHealthData = rawWatchXPlusHealthData;
    }

    public void __setDaoSession(DaoSession daoSession) {
        this.daoSession = daoSession;
        this.myDao = daoSession != null ? daoSession.getWatchXPlusHealthActivityOverlayDao() : null;
    }

    public int getTimestampFrom() {
        return this.timestampFrom;
    }

    public void setTimestampFrom(int timestampFrom) {
        this.timestampFrom = timestampFrom;
    }

    public int getTimestampTo() {
        return this.timestampTo;
    }

    public void setTimestampTo(int timestampTo) {
        this.timestampTo = timestampTo;
    }

    public int getRawKind() {
        return this.rawKind;
    }

    public void setRawKind(int rawKind) {
        this.rawKind = rawKind;
    }

    public long getDeviceId() {
        return this.deviceId;
    }

    public void setDeviceId(long deviceId) {
        this.deviceId = deviceId;
    }

    public long getUserId() {
        return this.userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public byte[] getRawWatchXPlusHealthData() {
        return this.rawWatchXPlusHealthData;
    }

    public void setRawWatchXPlusHealthData(byte[] rawWatchXPlusHealthData) {
        this.rawWatchXPlusHealthData = rawWatchXPlusHealthData;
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
