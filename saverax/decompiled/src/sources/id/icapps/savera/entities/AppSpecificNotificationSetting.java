package id.icapps.savera.entities;

import de.greenrobot.dao.DaoException;

/* loaded from: classes9.dex */
public class AppSpecificNotificationSetting {
    private transient DaoSession daoSession;
    private Device device;
    private long deviceId;
    private Long device__resolvedKey;
    private String ledPattern;
    private transient AppSpecificNotificationSettingDao myDao;
    private String packageId;
    private String vibrationPattern;
    private String vibrationRepetition;

    public AppSpecificNotificationSetting() {
    }

    public AppSpecificNotificationSetting(String packageId, long deviceId) {
        this.packageId = packageId;
        this.deviceId = deviceId;
    }

    public AppSpecificNotificationSetting(String packageId, long deviceId, String ledPattern, String vibrationPattern, String vibrationRepetition) {
        this.packageId = packageId;
        this.deviceId = deviceId;
        this.ledPattern = ledPattern;
        this.vibrationPattern = vibrationPattern;
        this.vibrationRepetition = vibrationRepetition;
    }

    public void __setDaoSession(DaoSession daoSession) {
        this.daoSession = daoSession;
        this.myDao = daoSession != null ? daoSession.getAppSpecificNotificationSettingDao() : null;
    }

    public String getPackageId() {
        return this.packageId;
    }

    public void setPackageId(String packageId) {
        this.packageId = packageId;
    }

    public long getDeviceId() {
        return this.deviceId;
    }

    public void setDeviceId(long deviceId) {
        this.deviceId = deviceId;
    }

    public String getLedPattern() {
        return this.ledPattern;
    }

    public void setLedPattern(String ledPattern) {
        this.ledPattern = ledPattern;
    }

    public String getVibrationPattern() {
        return this.vibrationPattern;
    }

    public void setVibrationPattern(String vibrationPattern) {
        this.vibrationPattern = vibrationPattern;
    }

    public String getVibrationRepetition() {
        return this.vibrationRepetition;
    }

    public void setVibrationRepetition(String vibrationRepetition) {
        this.vibrationRepetition = vibrationRepetition;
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
