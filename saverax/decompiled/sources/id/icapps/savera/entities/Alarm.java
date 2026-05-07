package id.icapps.savera.entities;

import de.greenrobot.dao.DaoException;

/* loaded from: classes9.dex */
public class Alarm implements id.icapps.savera.model.Alarm {
    private transient DaoSession daoSession;
    private String description;
    private Device device;
    private long deviceId;
    private Long device__resolvedKey;
    private boolean enabled;
    private int hour;
    private int minute;
    private transient AlarmDao myDao;
    private int position;
    private int repetition;
    private boolean smartWakeup;
    private Integer smartWakeupInterval;
    private boolean snooze;
    private String title;
    private boolean unused;
    private User user;
    private long userId;
    private Long user__resolvedKey;

    public Alarm() {
    }

    public Alarm(long deviceId, long userId, int position, boolean enabled, boolean smartWakeup, Integer smartWakeupInterval, boolean snooze, int repetition, int hour, int minute, boolean unused, String title, String description) {
        this.deviceId = deviceId;
        this.userId = userId;
        this.position = position;
        this.enabled = enabled;
        this.smartWakeup = smartWakeup;
        this.smartWakeupInterval = smartWakeupInterval;
        this.snooze = snooze;
        this.repetition = repetition;
        this.hour = hour;
        this.minute = minute;
        this.unused = unused;
        this.title = title;
        this.description = description;
    }

    public void __setDaoSession(DaoSession daoSession) {
        this.daoSession = daoSession;
        this.myDao = daoSession != null ? daoSession.getAlarmDao() : null;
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

    @Override // id.icapps.savera.model.Alarm
    public int getPosition() {
        return this.position;
    }

    public void setPosition(int position) {
        this.position = position;
    }

    @Override // id.icapps.savera.model.Alarm
    public boolean getEnabled() {
        return this.enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    @Override // id.icapps.savera.model.Alarm
    public boolean getSmartWakeup() {
        return this.smartWakeup;
    }

    public void setSmartWakeup(boolean smartWakeup) {
        this.smartWakeup = smartWakeup;
    }

    @Override // id.icapps.savera.model.Alarm
    public Integer getSmartWakeupInterval() {
        return this.smartWakeupInterval;
    }

    public void setSmartWakeupInterval(Integer smartWakeupInterval) {
        this.smartWakeupInterval = smartWakeupInterval;
    }

    @Override // id.icapps.savera.model.Alarm
    public boolean getSnooze() {
        return this.snooze;
    }

    public void setSnooze(boolean snooze) {
        this.snooze = snooze;
    }

    @Override // id.icapps.savera.model.Alarm
    public boolean getRepetition(int dow) {
        return (this.repetition & dow) > 0;
    }

    @Override // id.icapps.savera.model.Alarm
    public boolean isRepetitive() {
        return getRepetition() != 0;
    }

    @Override // id.icapps.savera.model.Alarm
    public int getRepetition() {
        return this.repetition;
    }

    public void setRepetition(int repetition) {
        this.repetition = repetition;
    }

    @Override // id.icapps.savera.model.Alarm
    public int getHour() {
        return this.hour;
    }

    public void setHour(int hour) {
        this.hour = hour;
    }

    @Override // id.icapps.savera.model.Alarm
    public int getMinute() {
        return this.minute;
    }

    public void setMinute(int minute) {
        this.minute = minute;
    }

    @Override // id.icapps.savera.model.Alarm
    public boolean getUnused() {
        return this.unused;
    }

    public void setUnused(boolean unused) {
        this.unused = unused;
    }

    @Override // id.icapps.savera.model.Alarm
    public String getTitle() {
        return this.title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    @Override // id.icapps.savera.model.Alarm
    public String getDescription() {
        return this.description;
    }

    public void setDescription(String description) {
        this.description = description;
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
