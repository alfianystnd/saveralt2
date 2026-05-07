package id.icapps.savera.entities;

import de.greenrobot.dao.DaoException;
import java.util.List;

/* loaded from: classes9.dex */
public class ActivityDescription {
    private transient DaoSession daoSession;
    private String details;

    /* renamed from: id, reason: collision with root package name */
    private Long f180id;
    private transient ActivityDescriptionDao myDao;
    private List<Tag> tagList;
    private int timestampFrom;
    private int timestampTo;
    private User user;
    private long userId;
    private Long user__resolvedKey;

    public ActivityDescription() {
    }

    public ActivityDescription(Long id2) {
        this.f180id = id2;
    }

    public ActivityDescription(Long id2, int timestampFrom, int timestampTo, String details, long userId) {
        this.f180id = id2;
        this.timestampFrom = timestampFrom;
        this.timestampTo = timestampTo;
        this.details = details;
        this.userId = userId;
    }

    public void __setDaoSession(DaoSession daoSession) {
        this.daoSession = daoSession;
        this.myDao = daoSession != null ? daoSession.getActivityDescriptionDao() : null;
    }

    public Long getId() {
        return this.f180id;
    }

    public void setId(Long id2) {
        this.f180id = id2;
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

    public String getDetails() {
        return this.details;
    }

    public void setDetails(String details) {
        this.details = details;
    }

    public long getUserId() {
        return this.userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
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

    public List<Tag> getTagList() {
        if (this.tagList == null) {
            if (this.daoSession == null) {
                throw new DaoException("Entity is detached from DAO context");
            }
            TagDao targetDao = this.daoSession.getTagDao();
            List<Tag> tagListNew = targetDao._queryActivityDescription_TagList(this.f180id.longValue());
            synchronized (this) {
                if (this.tagList == null) {
                    this.tagList = tagListNew;
                }
            }
        }
        return this.tagList;
    }

    public synchronized void resetTagList() {
        this.tagList = null;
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
