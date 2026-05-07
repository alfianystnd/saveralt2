package id.icapps.savera.entities;

import de.greenrobot.dao.DaoException;

/* loaded from: classes9.dex */
public class WorldClock implements id.icapps.savera.model.WorldClock {
    private String code;
    private transient DaoSession daoSession;
    private Device device;
    private long deviceId;
    private Long device__resolvedKey;
    private Boolean enabled;
    private String label;
    private transient WorldClockDao myDao;
    private String timeZoneId;
    private User user;
    private long userId;
    private Long user__resolvedKey;
    private String worldClockId;

    public WorldClock() {
    }

    public WorldClock(String worldClockId) {
        this.worldClockId = worldClockId;
    }

    public WorldClock(long deviceId, long userId, String worldClockId, String label, Boolean enabled, String code, String timeZoneId) {
        this.deviceId = deviceId;
        this.userId = userId;
        this.worldClockId = worldClockId;
        this.label = label;
        this.enabled = enabled;
        this.code = code;
        this.timeZoneId = timeZoneId;
    }

    public void __setDaoSession(DaoSession daoSession) {
        this.daoSession = daoSession;
        this.myDao = daoSession != null ? daoSession.getWorldClockDao() : null;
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

    @Override // id.icapps.savera.model.WorldClock
    public String getWorldClockId() {
        return this.worldClockId;
    }

    public void setWorldClockId(String worldClockId) {
        this.worldClockId = worldClockId;
    }

    @Override // id.icapps.savera.model.WorldClock
    public String getLabel() {
        return this.label;
    }

    public void setLabel(String label) {
        this.label = label;
    }

    @Override // id.icapps.savera.model.WorldClock
    public Boolean getEnabled() {
        return this.enabled;
    }

    public void setEnabled(Boolean enabled) {
        this.enabled = enabled;
    }

    @Override // id.icapps.savera.model.WorldClock
    public String getCode() {
        return this.code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    @Override // id.icapps.savera.model.WorldClock
    public String getTimeZoneId() {
        return this.timeZoneId;
    }

    public void setTimeZoneId(String timeZoneId) {
        this.timeZoneId = timeZoneId;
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
