package id.icapps.savera.entities;

import de.greenrobot.dao.DaoException;
import java.io.Serializable;

/* loaded from: classes9.dex */
public class GarminFitFile implements Serializable {
    private transient DaoSession daoSession;
    private Device device;
    private long deviceId;
    private Long device__resolvedKey;
    private long downloadTimestamp;
    private byte[] fileData;
    private int fileDataType;
    private int fileNumber;
    private int fileSize;
    private int fileSubType;
    private long fileTimestamp;

    /* renamed from: id, reason: collision with root package name */
    private Long f185id;
    private transient GarminFitFileDao myDao;
    private int specificFlags;
    private User user;
    private long userId;
    private Long user__resolvedKey;

    public GarminFitFile() {
    }

    public GarminFitFile(Long id2) {
        this.f185id = id2;
    }

    public GarminFitFile(Long id2, long downloadTimestamp, long deviceId, long userId, int fileNumber, int fileDataType, int fileSubType, long fileTimestamp, int specificFlags, int fileSize, byte[] fileData) {
        this.f185id = id2;
        this.downloadTimestamp = downloadTimestamp;
        this.deviceId = deviceId;
        this.userId = userId;
        this.fileNumber = fileNumber;
        this.fileDataType = fileDataType;
        this.fileSubType = fileSubType;
        this.fileTimestamp = fileTimestamp;
        this.specificFlags = specificFlags;
        this.fileSize = fileSize;
        this.fileData = fileData;
    }

    public void __setDaoSession(DaoSession daoSession) {
        this.daoSession = daoSession;
        this.myDao = daoSession != null ? daoSession.getGarminFitFileDao() : null;
    }

    public Long getId() {
        return this.f185id;
    }

    public void setId(Long id2) {
        this.f185id = id2;
    }

    public long getDownloadTimestamp() {
        return this.downloadTimestamp;
    }

    public void setDownloadTimestamp(long downloadTimestamp) {
        this.downloadTimestamp = downloadTimestamp;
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

    public int getFileNumber() {
        return this.fileNumber;
    }

    public void setFileNumber(int fileNumber) {
        this.fileNumber = fileNumber;
    }

    public int getFileDataType() {
        return this.fileDataType;
    }

    public void setFileDataType(int fileDataType) {
        this.fileDataType = fileDataType;
    }

    public int getFileSubType() {
        return this.fileSubType;
    }

    public void setFileSubType(int fileSubType) {
        this.fileSubType = fileSubType;
    }

    public long getFileTimestamp() {
        return this.fileTimestamp;
    }

    public void setFileTimestamp(long fileTimestamp) {
        this.fileTimestamp = fileTimestamp;
    }

    public int getSpecificFlags() {
        return this.specificFlags;
    }

    public void setSpecificFlags(int specificFlags) {
        this.specificFlags = specificFlags;
    }

    public int getFileSize() {
        return this.fileSize;
    }

    public void setFileSize(int fileSize) {
        this.fileSize = fileSize;
    }

    public byte[] getFileData() {
        return this.fileData;
    }

    public void setFileData(byte[] fileData) {
        this.fileData = fileData;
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
