package id.icapps.savera.entities;

import de.greenrobot.dao.DaoException;
import java.util.List;

/* loaded from: classes9.dex */
public class Device {
    private String alias;
    private transient DaoSession daoSession;
    private List<DeviceAttributes> deviceAttributesList;

    /* renamed from: id, reason: collision with root package name */
    private Long f183id;
    private String identifier;
    private String manufacturer;
    private String model;
    private transient DeviceDao myDao;
    private String name;
    private String parentFolder;
    private int type;
    private String typeName;

    public Device() {
    }

    public Device(Long id2) {
        this.f183id = id2;
    }

    public Device(Long id2, String name, String manufacturer, String identifier, int type, String typeName, String model, String alias, String parentFolder) {
        this.f183id = id2;
        this.name = name;
        this.manufacturer = manufacturer;
        this.identifier = identifier;
        this.type = type;
        this.typeName = typeName;
        this.model = model;
        this.alias = alias;
        this.parentFolder = parentFolder;
    }

    public void __setDaoSession(DaoSession daoSession) {
        this.daoSession = daoSession;
        this.myDao = daoSession != null ? daoSession.getDeviceDao() : null;
    }

    public Long getId() {
        return this.f183id;
    }

    public void setId(Long id2) {
        this.f183id = id2;
    }

    public String getName() {
        return this.name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getManufacturer() {
        return this.manufacturer;
    }

    public void setManufacturer(String manufacturer) {
        this.manufacturer = manufacturer;
    }

    public String getIdentifier() {
        return this.identifier;
    }

    public void setIdentifier(String identifier) {
        this.identifier = identifier;
    }

    @Deprecated
    public int getType() {
        return this.type;
    }

    @Deprecated
    public void setType(int type) {
        this.type = type;
    }

    public String getTypeName() {
        return this.typeName;
    }

    public void setTypeName(String typeName) {
        this.typeName = typeName;
    }

    public String getModel() {
        return this.model;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public String getAlias() {
        return this.alias;
    }

    public void setAlias(String alias) {
        this.alias = alias;
    }

    public String getParentFolder() {
        return this.parentFolder;
    }

    public void setParentFolder(String parentFolder) {
        this.parentFolder = parentFolder;
    }

    public List<DeviceAttributes> getDeviceAttributesList() {
        if (this.deviceAttributesList == null) {
            if (this.daoSession == null) {
                throw new DaoException("Entity is detached from DAO context");
            }
            DeviceAttributesDao targetDao = this.daoSession.getDeviceAttributesDao();
            List<DeviceAttributes> deviceAttributesListNew = targetDao._queryDevice_DeviceAttributesList(this.f183id.longValue());
            synchronized (this) {
                if (this.deviceAttributesList == null) {
                    this.deviceAttributesList = deviceAttributesListNew;
                }
            }
        }
        return this.deviceAttributesList;
    }

    public synchronized void resetDeviceAttributesList() {
        this.deviceAttributesList = null;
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
