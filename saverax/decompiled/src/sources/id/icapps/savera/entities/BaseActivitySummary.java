package id.icapps.savera.entities;

import de.greenrobot.dao.DaoException;
import id.icapps.savera.model.ActivitySummary;
import java.util.Date;

/* loaded from: classes9.dex */
public class BaseActivitySummary implements ActivitySummary {
    private int activityKind;
    private Integer baseAltitude;
    private Integer baseLatitude;
    private Integer baseLongitude;
    private transient DaoSession daoSession;
    private Device device;
    private long deviceId;
    private Long device__resolvedKey;
    private Date endTime;
    private String gpxTrack;

    /* renamed from: id, reason: collision with root package name */
    private Long f181id;
    private transient BaseActivitySummaryDao myDao;
    private String name;
    private String rawDetailsPath;
    private byte[] rawSummaryData;
    private Date startTime;
    private String summaryData;
    private User user;
    private long userId;
    private Long user__resolvedKey;

    public BaseActivitySummary() {
    }

    public BaseActivitySummary(Long id2) {
        this.f181id = id2;
    }

    public BaseActivitySummary(Long id2, String name, Date startTime, Date endTime, int activityKind, Integer baseLongitude, Integer baseLatitude, Integer baseAltitude, String gpxTrack, String rawDetailsPath, long deviceId, long userId, String summaryData, byte[] rawSummaryData) {
        this.f181id = id2;
        this.name = name;
        this.startTime = startTime;
        this.endTime = endTime;
        this.activityKind = activityKind;
        this.baseLongitude = baseLongitude;
        this.baseLatitude = baseLatitude;
        this.baseAltitude = baseAltitude;
        this.gpxTrack = gpxTrack;
        this.rawDetailsPath = rawDetailsPath;
        this.deviceId = deviceId;
        this.userId = userId;
        this.summaryData = summaryData;
        this.rawSummaryData = rawSummaryData;
    }

    public void __setDaoSession(DaoSession daoSession) {
        this.daoSession = daoSession;
        this.myDao = daoSession != null ? daoSession.getBaseActivitySummaryDao() : null;
    }

    @Override // id.icapps.savera.model.ActivitySummary
    public Long getId() {
        return this.f181id;
    }

    public void setId(Long id2) {
        this.f181id = id2;
    }

    @Override // id.icapps.savera.model.ActivitySummary
    public String getName() {
        return this.name;
    }

    public void setName(String name) {
        this.name = name;
    }

    @Override // id.icapps.savera.model.ActivitySummary
    public Date getStartTime() {
        return this.startTime;
    }

    public void setStartTime(Date startTime) {
        this.startTime = startTime;
    }

    @Override // id.icapps.savera.model.ActivitySummary
    public Date getEndTime() {
        return this.endTime;
    }

    public void setEndTime(Date endTime) {
        this.endTime = endTime;
    }

    @Override // id.icapps.savera.model.ActivitySummary
    public int getActivityKind() {
        return this.activityKind;
    }

    public void setActivityKind(int activityKind) {
        this.activityKind = activityKind;
    }

    public Integer getBaseLongitude() {
        return this.baseLongitude;
    }

    public void setBaseLongitude(Integer baseLongitude) {
        this.baseLongitude = baseLongitude;
    }

    public Integer getBaseLatitude() {
        return this.baseLatitude;
    }

    public void setBaseLatitude(Integer baseLatitude) {
        this.baseLatitude = baseLatitude;
    }

    public Integer getBaseAltitude() {
        return this.baseAltitude;
    }

    public void setBaseAltitude(Integer baseAltitude) {
        this.baseAltitude = baseAltitude;
    }

    @Override // id.icapps.savera.model.ActivitySummary
    public String getGpxTrack() {
        return this.gpxTrack;
    }

    public void setGpxTrack(String gpxTrack) {
        this.gpxTrack = gpxTrack;
    }

    public String getRawDetailsPath() {
        return this.rawDetailsPath;
    }

    public void setRawDetailsPath(String rawDetailsPath) {
        this.rawDetailsPath = rawDetailsPath;
    }

    @Override // id.icapps.savera.model.ActivitySummary
    public long getDeviceId() {
        return this.deviceId;
    }

    public void setDeviceId(long deviceId) {
        this.deviceId = deviceId;
    }

    @Override // id.icapps.savera.model.ActivitySummary
    public long getUserId() {
        return this.userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    @Override // id.icapps.savera.model.ActivitySummary
    public String getSummaryData() {
        return this.summaryData;
    }

    public void setSummaryData(String summaryData) {
        this.summaryData = summaryData;
    }

    public byte[] getRawSummaryData() {
        return this.rawSummaryData;
    }

    public void setRawSummaryData(byte[] rawSummaryData) {
        this.rawSummaryData = rawSummaryData;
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
