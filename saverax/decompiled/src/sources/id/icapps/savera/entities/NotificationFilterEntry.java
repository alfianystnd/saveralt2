package id.icapps.savera.entities;

import de.greenrobot.dao.DaoException;

/* loaded from: classes9.dex */
public class NotificationFilterEntry {
    private transient DaoSession daoSession;

    /* renamed from: id, reason: collision with root package name */
    private Long f187id;
    private transient NotificationFilterEntryDao myDao;
    private NotificationFilter notificationFilter;
    private String notificationFilterContent;
    private long notificationFilterId;
    private Long notificationFilter__resolvedKey;

    public NotificationFilterEntry() {
    }

    public NotificationFilterEntry(Long id2) {
        this.f187id = id2;
    }

    public NotificationFilterEntry(Long id2, long notificationFilterId, String notificationFilterContent) {
        this.f187id = id2;
        this.notificationFilterId = notificationFilterId;
        this.notificationFilterContent = notificationFilterContent;
    }

    public void __setDaoSession(DaoSession daoSession) {
        this.daoSession = daoSession;
        this.myDao = daoSession != null ? daoSession.getNotificationFilterEntryDao() : null;
    }

    public Long getId() {
        return this.f187id;
    }

    public void setId(Long id2) {
        this.f187id = id2;
    }

    public long getNotificationFilterId() {
        return this.notificationFilterId;
    }

    public void setNotificationFilterId(long notificationFilterId) {
        this.notificationFilterId = notificationFilterId;
    }

    public String getNotificationFilterContent() {
        return this.notificationFilterContent;
    }

    public void setNotificationFilterContent(String notificationFilterContent) {
        this.notificationFilterContent = notificationFilterContent;
    }

    public NotificationFilter getNotificationFilter() {
        long __key = this.notificationFilterId;
        if (this.notificationFilter__resolvedKey == null || !this.notificationFilter__resolvedKey.equals(Long.valueOf(__key))) {
            if (this.daoSession == null) {
                throw new DaoException("Entity is detached from DAO context");
            }
            NotificationFilterDao targetDao = this.daoSession.getNotificationFilterDao();
            NotificationFilter notificationFilterNew = targetDao.load(Long.valueOf(__key));
            synchronized (this) {
                this.notificationFilter = notificationFilterNew;
                this.notificationFilter__resolvedKey = Long.valueOf(__key);
            }
        }
        return this.notificationFilter;
    }

    public void setNotificationFilter(NotificationFilter notificationFilter) {
        if (notificationFilter == null) {
            throw new DaoException("To-one property 'notificationFilterId' has not-null constraint; cannot set to-one to null");
        }
        synchronized (this) {
            this.notificationFilter = notificationFilter;
            this.notificationFilterId = notificationFilter.getId().longValue();
            this.notificationFilter__resolvedKey = Long.valueOf(this.notificationFilterId);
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
