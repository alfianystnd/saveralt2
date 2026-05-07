package id.icapps.savera.entities;

import de.greenrobot.dao.DaoException;
import java.util.Date;
import java.util.List;

/* loaded from: classes9.dex */
public class User {
    private Date birthday;
    private transient DaoSession daoSession;
    private int gender;

    /* renamed from: id, reason: collision with root package name */
    private Long f190id;
    private transient UserDao myDao;
    private String name;
    private List<UserAttributes> userAttributesList;

    public User() {
    }

    public User(Long id2) {
        this.f190id = id2;
    }

    public User(Long id2, String name, Date birthday, int gender) {
        this.f190id = id2;
        this.name = name;
        this.birthday = birthday;
        this.gender = gender;
    }

    public void __setDaoSession(DaoSession daoSession) {
        this.daoSession = daoSession;
        this.myDao = daoSession != null ? daoSession.getUserDao() : null;
    }

    public Long getId() {
        return this.f190id;
    }

    public void setId(Long id2) {
        this.f190id = id2;
    }

    public String getName() {
        return this.name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Date getBirthday() {
        return this.birthday;
    }

    public void setBirthday(Date birthday) {
        this.birthday = birthday;
    }

    public int getGender() {
        return this.gender;
    }

    public void setGender(int gender) {
        this.gender = gender;
    }

    public List<UserAttributes> getUserAttributesList() {
        if (this.userAttributesList == null) {
            if (this.daoSession == null) {
                throw new DaoException("Entity is detached from DAO context");
            }
            UserAttributesDao targetDao = this.daoSession.getUserAttributesDao();
            List<UserAttributes> userAttributesListNew = targetDao._queryUser_UserAttributesList(this.f190id.longValue());
            synchronized (this) {
                if (this.userAttributesList == null) {
                    this.userAttributesList = userAttributesListNew;
                }
            }
        }
        return this.userAttributesList;
    }

    public synchronized void resetUserAttributesList() {
        this.userAttributesList = null;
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
