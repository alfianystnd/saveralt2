package id.icapps.savera.devices;

import de.greenrobot.dao.Property;
import de.greenrobot.dao.query.QueryBuilder;
import de.greenrobot.dao.query.WhereCondition;
import id.icapps.savera.database.DBHelper;
import id.icapps.savera.entities.DaoSession;
import id.icapps.savera.entities.Device;
import id.icapps.savera.entities.PendingFile;
import id.icapps.savera.entities.PendingFileDao;
import id.icapps.savera.impl.GBDevice;
import java.util.Collections;
import java.util.List;

/* loaded from: classes3.dex */
public final class PendingFileProvider {
    private final GBDevice mDevice;
    private final DaoSession mSession;

    public PendingFileProvider(GBDevice device, DaoSession session) {
        this.mDevice = device;
        this.mSession = session;
    }

    public List<PendingFile> getAllPendingFiles() {
        QueryBuilder<PendingFile> qb = this.mSession.getPendingFileDao().queryBuilder();
        Device dbDevice = DBHelper.findDevice(this.mDevice, this.mSession);
        if (dbDevice == null) {
            return Collections.emptyList();
        }
        Property deviceProperty = PendingFileDao.Properties.DeviceId;
        qb.where(deviceProperty.m411eq(dbDevice.getId()), new WhereCondition[0]);
        List<PendingFile> ret = qb.build().list();
        this.mSession.getPendingFileDao().detachAll();
        return ret;
    }

    public void removePendingFile(String path) {
        PendingFile pendingFile = findByPath(path);
        if (pendingFile != null) {
            pendingFile.delete();
        }
    }

    public void addPendingFile(String path) {
        PendingFile existingFile = findByPath(path);
        if (existingFile != null) {
            return;
        }
        Device device = DBHelper.getDevice(this.mDevice, this.mSession);
        PendingFile pendingFile = new PendingFile();
        pendingFile.setPath(path);
        pendingFile.setDevice(device);
        addPendingFile(pendingFile);
    }

    public void addPendingFile(PendingFile pendingFile) {
        this.mSession.getPendingFileDao().insertOrReplace(pendingFile);
    }

    private PendingFile findByPath(String path) {
        Device device = DBHelper.getDevice(this.mDevice, this.mSession);
        PendingFileDao pendingFileDao = this.mSession.getPendingFileDao();
        QueryBuilder<PendingFile> qb = pendingFileDao.queryBuilder();
        qb.where(PendingFileDao.Properties.DeviceId.m411eq(device.getId()), new WhereCondition[0]);
        qb.where(PendingFileDao.Properties.Path.m411eq(path), new WhereCondition[0]);
        List<PendingFile> pendingFiles = qb.build().list();
        if (!pendingFiles.isEmpty()) {
            return pendingFiles.get(0);
        }
        return null;
    }
}
