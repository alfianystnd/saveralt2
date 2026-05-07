package id.icapps.savera.database;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import de.greenrobot.dao.Property;
import de.greenrobot.dao.query.Query;
import de.greenrobot.dao.query.QueryBuilder;
import de.greenrobot.dao.query.WhereCondition;
import id.icapps.savera.GBApplication;
import id.icapps.savera.activities.devicesettings.DeviceSettingsPreferenceConst;
import id.icapps.savera.devices.DeviceCoordinator;
import id.icapps.savera.entities.ActivityDescription;
import id.icapps.savera.entities.ActivityDescriptionDao;
import id.icapps.savera.entities.Alarm;
import id.icapps.savera.entities.AlarmDao;
import id.icapps.savera.entities.Contact;
import id.icapps.savera.entities.ContactDao;
import id.icapps.savera.entities.DaoSession;
import id.icapps.savera.entities.Device;
import id.icapps.savera.entities.DeviceAttributes;
import id.icapps.savera.entities.DeviceAttributesDao;
import id.icapps.savera.entities.DeviceDao;
import id.icapps.savera.entities.Reminder;
import id.icapps.savera.entities.ReminderDao;
import id.icapps.savera.entities.Tag;
import id.icapps.savera.entities.TagDao;
import id.icapps.savera.entities.User;
import id.icapps.savera.entities.UserAttributes;
import id.icapps.savera.entities.UserDao;
import id.icapps.savera.entities.WorldClock;
import id.icapps.savera.entities.WorldClockDao;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.ActivityUser;
import id.icapps.savera.model.ValidByDate;
import id.icapps.savera.util.DateTimeUtils;
import id.icapps.savera.util.FileUtils;
import id.icapps.savera.util.GBPrefs;
import id.icapps.savera.util.Prefs;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import p010j$.util.Objects;

/* loaded from: classes15.dex */
public class DBHelper {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) DBHelper.class);
    private final Context context;

    public DBHelper(Context context) {
        this.context = context;
    }

    private String getClosedDBPath(DBHandler dbHandler) throws IllegalStateException {
        SQLiteDatabase db = dbHandler.getDatabase();
        String path = db.getPath();
        dbHandler.closeDb();
        if (db.isOpen()) {
            throw new IllegalStateException("Database must be closed");
        }
        return path;
    }

    public File exportDB(DBHandler dbHandler, File toDir) throws IllegalStateException, IOException {
        String dbPath = getClosedDBPath(dbHandler);
        try {
            File sourceFile = new File(dbPath);
            File destFile = new File(toDir, sourceFile.getName());
            if (destFile.exists()) {
                File backup = new File(toDir, destFile.getName() + "_" + getDate());
                destFile.renameTo(backup);
            } else if (!toDir.exists() && !toDir.mkdirs()) {
                throw new IOException("Unable to create directory: " + toDir.getAbsolutePath());
            }
            FileUtils.copyFile(sourceFile, destFile);
            return destFile;
        } finally {
            dbHandler.openDb();
        }
    }

    public void exportDB(DBHandler dbHandler, OutputStream dest) throws IOException {
        String dbPath = getClosedDBPath(dbHandler);
        try {
            File source = new File(dbPath);
            FileUtils.copyFileToStream(source, dest);
        } finally {
            dbHandler.openDb();
        }
    }

    private String getDate() {
        return new SimpleDateFormat("yyyyMMdd-HHmmss", Locale.US).format(new Date());
    }

    public void importDB(DBHandler dbHandler, File fromFile) throws IllegalStateException, IOException {
        importDB(dbHandler, new FileInputStream(fromFile));
    }

    public void importDB(DBHandler dbHandler, InputStream inputStream) throws IllegalStateException, IOException {
        String dbPath = getClosedDBPath(dbHandler);
        try {
            File toFile = new File(dbPath);
            FileUtils.copyStreamToFile(inputStream, toFile);
        } finally {
            dbHandler.openDb();
        }
    }

    public void validateDB(SQLiteOpenHelper dbHandler) throws IOException {
        SQLiteDatabase db = dbHandler.getReadableDatabase();
        try {
            if (!db.isDatabaseIntegrityOk()) {
                throw new IOException("Database integrity is not OK");
            }
            if (db != null) {
                db.close();
            }
        } catch (Throwable th) {
            if (db != null) {
                try {
                    db.close();
                } catch (Throwable th2) {
                    th.addSuppressed(th2);
                }
            }
            throw th;
        }
    }

    public static void dropTable(String tableName, SQLiteDatabase db) {
        String statement = "DROP TABLE IF EXISTS '" + tableName + "'";
        db.execSQL(statement);
    }

    public boolean existsDB(String dbName) {
        File path = this.context.getDatabasePath(dbName);
        return path != null && path.exists();
    }

    public static boolean existsColumn(String tableName, String columnName, SQLiteDatabase db) {
        Cursor res = db.rawQuery("PRAGMA table_info('" + tableName + "')", null);
        try {
            int index = res.getColumnIndex("name");
            if (index < 1) {
                if (res != null) {
                    res.close();
                }
                return false;
            }
            while (res.moveToNext()) {
                String cn = res.getString(index);
                if (columnName.equals(cn)) {
                    if (res != null) {
                        res.close();
                    }
                    return true;
                }
            }
            if (res != null) {
                res.close();
            }
            return false;
        } catch (Throwable th) {
            if (res != null) {
                try {
                    res.close();
                } catch (Throwable th2) {
                    th.addSuppressed(th2);
                }
            }
            throw th;
        }
    }

    public static User getUser(DaoSession session) {
        User user;
        ActivityUser prefsUser = new ActivityUser();
        UserDao userDao = session.getUserDao();
        List<User> users = userDao.loadAll();
        if (users.isEmpty()) {
            user = createUser(prefsUser, session);
        } else {
            user = users.get(0);
            ensureUserUpToDate(user, prefsUser, session);
        }
        ensureUserAttributes(user, prefsUser, session);
        return user;
    }

    public static UserAttributes getUserAttributes(User user) {
        List<UserAttributes> list = user.getUserAttributesList();
        if (list.isEmpty()) {
            throw new IllegalStateException("user has no attributes");
        }
        return list.get(0);
    }

    private static User createUser(ActivityUser prefsUser, DaoSession session) {
        User user = new User();
        ensureUserUpToDate(user, prefsUser, session);
        return user;
    }

    private static void ensureUserUpToDate(User user, ActivityUser prefsUser, DaoSession session) {
        if (!isUserUpToDate(user, prefsUser)) {
            user.setName(prefsUser.getName());
            user.setBirthday(prefsUser.getUserBirthday());
            user.setGender(prefsUser.getGender());
            if (user.getId() == null) {
                session.getUserDao().insert(user);
            } else {
                session.getUserDao().update(user);
            }
        }
    }

    public static boolean isUserUpToDate(User user, ActivityUser prefsUser) {
        return Objects.equals(user.getName(), prefsUser.getName()) && Objects.equals(user.getBirthday(), prefsUser.getUserBirthday()) && user.getGender() == prefsUser.getGender();
    }

    private static void ensureUserAttributes(User user, ActivityUser prefsUser, DaoSession session) {
        List<UserAttributes> userAttributes = user.getUserAttributesList();
        UserAttributes[] previousUserAttributes = new UserAttributes[1];
        if (hasUpToDateUserAttributes(userAttributes, prefsUser, previousUserAttributes)) {
            return;
        }
        Calendar now = DateTimeUtils.getCalendarUTC();
        invalidateUserAttributes(previousUserAttributes[0], now, session);
        UserAttributes attributes = new UserAttributes();
        attributes.setValidFromUTC(now.getTime());
        attributes.setHeightCM(prefsUser.getHeightCm());
        attributes.setWeightKG(prefsUser.getWeightKg());
        attributes.setSleepGoalHPD(Integer.valueOf(prefsUser.getSleepDurationGoal()));
        attributes.setStepsGoalSPD(Integer.valueOf(prefsUser.getStepsGoal()));
        attributes.setUserId(user.getId().longValue());
        session.getUserAttributesDao().insert(attributes);
        user.resetUserAttributesList();
    }

    private static void invalidateUserAttributes(UserAttributes userAttributes, Calendar now, DaoSession session) {
        if (userAttributes != null) {
            Calendar invalid = (Calendar) now.clone();
            invalid.add(12, -1);
            userAttributes.setValidToUTC(invalid.getTime());
            session.getUserAttributesDao().update(userAttributes);
        }
    }

    private static boolean hasUpToDateUserAttributes(List<UserAttributes> userAttributes, ActivityUser prefsUser, UserAttributes[] outPreviousUserAttributes) {
        for (UserAttributes attr : userAttributes) {
            if (isValidNow(attr)) {
                if (isEqual(attr, prefsUser)) {
                    return true;
                }
                outPreviousUserAttributes[0] = attr;
            }
        }
        return false;
    }

    private static boolean isValidNow(ValidByDate element) {
        Calendar cal = DateTimeUtils.getCalendarUTC();
        Date nowUTC = cal.getTime();
        return isValid(element, nowUTC);
    }

    private static boolean isValid(ValidByDate element, Date nowUTC) {
        Date validFromUTC = element.getValidFromUTC();
        Date validToUTC = element.getValidToUTC();
        if (nowUTC.before(validFromUTC)) {
            return false;
        }
        return validToUTC == null || !nowUTC.after(validToUTC);
    }

    private static boolean isEqual(UserAttributes attr, ActivityUser prefsUser) {
        if (prefsUser.getHeightCm() != attr.getHeightCM()) {
            LOG.info("user height changed to " + prefsUser.getHeightCm() + " from " + attr.getHeightCM());
            return false;
        }
        if (prefsUser.getWeightKg() != attr.getWeightKG()) {
            LOG.info("user changed to " + prefsUser.getWeightKg() + " from " + attr.getWeightKG());
            return false;
        }
        if (!Integer.valueOf(prefsUser.getSleepDurationGoal()).equals(attr.getSleepGoalHPD())) {
            LOG.info("user sleep goal changed to " + prefsUser.getSleepDurationGoal() + " from " + attr.getSleepGoalHPD());
            return false;
        }
        if (!Integer.valueOf(prefsUser.getStepsGoal()).equals(attr.getStepsGoalSPD())) {
            LOG.info("user steps goal changed to " + prefsUser.getStepsGoal() + " from " + attr.getStepsGoalSPD());
            return false;
        }
        return true;
    }

    private static boolean isEqual(DeviceAttributes attr, GBDevice gbDevice) {
        return Objects.equals(attr.getFirmwareVersion1(), gbDevice.getFirmwareVersion()) && Objects.equals(attr.getFirmwareVersion2(), gbDevice.getFirmwareVersion2()) && Objects.equals(attr.getVolatileIdentifier(), gbDevice.getVolatileAddress());
    }

    public static Device findDevice(GBDevice gbDevice, DaoSession session) {
        DeviceDao deviceDao = session.getDeviceDao();
        Query<Device> query = deviceDao.queryBuilder().where(DeviceDao.Properties.Identifier.m411eq(gbDevice.getAddress()), new WhereCondition[0]).build();
        List<Device> devices = query.list();
        if (devices.size() > 0) {
            return devices.get(0);
        }
        return null;
    }

    public static void updateDeviceMacAddress(DaoSession session, String oldAddress, String newAddress) {
        DeviceDao deviceDao = session.getDeviceDao();
        Query<Device> query = deviceDao.queryBuilder().where(DeviceDao.Properties.Identifier.m411eq(oldAddress), new WhereCondition[0]).build();
        List<Device> devices = query.list();
        if (devices.isEmpty()) {
            LOG.warn("Failed to find device with address {}", oldAddress);
            return;
        }
        Device device = devices.get(0);
        device.setIdentifier(newAddress);
        session.getDeviceDao().update(device);
    }

    public static List<Device> getActiveDevices(DaoSession daoSession) {
        return daoSession.getDeviceDao().loadAll();
    }

    public static Device getDevice(GBDevice gbDevice, DaoSession session) {
        Device device = findDevice(gbDevice, session);
        if (device == null) {
            device = createDevice(gbDevice, session);
        } else {
            ensureDeviceUpToDate(device, gbDevice, session);
        }
        if (gbDevice.isInitialized()) {
            ensureDeviceAttributes(device, gbDevice, session);
        }
        return device;
    }

    public static DeviceAttributes getDeviceAttributes(Device device) {
        List<DeviceAttributes> list = device.getDeviceAttributesList();
        if (list.isEmpty()) {
            throw new IllegalStateException("device has no attributes");
        }
        return list.get(0);
    }

    private static void ensureDeviceUpToDate(Device device, GBDevice gbDevice, DaoSession session) {
        if (!isDeviceUpToDate(device, gbDevice)) {
            device.setIdentifier(gbDevice.getAddress());
            device.setName(gbDevice.getName());
            device.setAlias(gbDevice.getAlias());
            DeviceCoordinator coordinator = gbDevice.getDeviceCoordinator();
            device.setManufacturer(coordinator.getManufacturer());
            device.setTypeName(gbDevice.getType().name());
            device.setModel(gbDevice.getModel());
            if (device.getId() == null) {
                session.getDeviceDao().insert(device);
            } else {
                session.getDeviceDao().update(device);
            }
        }
    }

    private static boolean isDeviceUpToDate(Device device, GBDevice gbDevice) {
        if (!Objects.equals(device.getIdentifier(), gbDevice.getAddress()) || !Objects.equals(device.getName(), gbDevice.getName()) || !Objects.equals(device.getAlias(), gbDevice.getAlias())) {
            return false;
        }
        DeviceCoordinator coordinator = gbDevice.getDeviceCoordinator();
        return Objects.equals(device.getManufacturer(), coordinator.getManufacturer()) && gbDevice.getType().name().equals(device.getTypeName()) && Objects.equals(device.getModel(), gbDevice.getModel());
    }

    private static Device createDevice(GBDevice gbDevice, DaoSession session) {
        Device device = new Device();
        ensureDeviceUpToDate(device, gbDevice, session);
        return device;
    }

    private static void ensureDeviceAttributes(Device device, GBDevice gbDevice, DaoSession session) {
        List<DeviceAttributes> deviceAttributes = device.getDeviceAttributesList();
        DeviceAttributes[] previousDeviceAttributes = new DeviceAttributes[1];
        if (hasUpToDateDeviceAttributes(deviceAttributes, gbDevice, previousDeviceAttributes)) {
            return;
        }
        Calendar now = DateTimeUtils.getCalendarUTC();
        invalidateDeviceAttributes(previousDeviceAttributes[0], now, session);
        DeviceAttributes attributes = new DeviceAttributes();
        attributes.setDeviceId(device.getId().longValue());
        attributes.setValidFromUTC(now.getTime());
        attributes.setFirmwareVersion1(gbDevice.getFirmwareVersion());
        attributes.setFirmwareVersion2(gbDevice.getFirmwareVersion2());
        attributes.setVolatileIdentifier(gbDevice.getVolatileAddress());
        DeviceAttributesDao attributesDao = session.getDeviceAttributesDao();
        attributesDao.insert(attributes);
        device.resetDeviceAttributesList();
    }

    private static void invalidateDeviceAttributes(DeviceAttributes deviceAttributes, Calendar now, DaoSession session) {
        if (deviceAttributes != null) {
            Calendar invalid = (Calendar) now.clone();
            invalid.add(12, -1);
            deviceAttributes.setValidToUTC(invalid.getTime());
            session.getDeviceAttributesDao().update(deviceAttributes);
        }
    }

    private static boolean hasUpToDateDeviceAttributes(List<DeviceAttributes> deviceAttributes, GBDevice gbDevice, DeviceAttributes[] outPreviousAttributes) {
        for (DeviceAttributes attr : deviceAttributes) {
            if (isValidNow(attr)) {
                if (isEqual(attr, gbDevice)) {
                    return true;
                }
                outPreviousAttributes[0] = attr;
            }
        }
        return false;
    }

    public static List<ActivityDescription> findActivityDecriptions(User user, int tsFrom, int tsTo, DaoSession session) {
        Property tsFromProperty = ActivityDescriptionDao.Properties.TimestampFrom;
        Property tsToProperty = ActivityDescriptionDao.Properties.TimestampTo;
        Property userIdProperty = ActivityDescriptionDao.Properties.UserId;
        QueryBuilder<ActivityDescription> qb = session.getActivityDescriptionDao().queryBuilder();
        qb.where(userIdProperty.m411eq(user.getId()), isAtLeastPartiallyInRange(qb, tsFromProperty, tsToProperty, tsFrom, tsTo));
        List<ActivityDescription> descriptions = qb.build().list();
        return descriptions;
    }

    private static <T> WhereCondition isAtLeastPartiallyInRange(QueryBuilder<T> qb, Property tsFromProperty, Property tsToProperty, int tsFrom, int tsTo) {
        return qb.and(tsFromProperty.m417lt(Integer.valueOf(tsTo)), tsToProperty.m413gt(Integer.valueOf(tsFrom)), new WhereCondition[0]);
    }

    public static ActivityDescription createActivityDescription(User user, int tsFrom, int tsTo, DaoSession session) {
        ActivityDescription desc = new ActivityDescription();
        desc.setUser(user);
        desc.setTimestampFrom(tsFrom);
        desc.setTimestampTo(tsTo);
        session.getActivityDescriptionDao().insertOrReplace(desc);
        return desc;
    }

    public static Tag getTag(User user, String name, DaoSession session) {
        TagDao tagDao = session.getTagDao();
        QueryBuilder<Tag> qb = tagDao.queryBuilder();
        Query<Tag> query = qb.where(TagDao.Properties.UserId.m411eq(user.getId()), TagDao.Properties.Name.m411eq(name)).build();
        List<Tag> tags = query.list();
        if (tags.size() > 0) {
            return tags.get(0);
        }
        return createTag(user, name, null, session);
    }

    static Tag createTag(User user, String name, String description, DaoSession session) {
        Tag tag = new Tag();
        tag.setUserId(user.getId().longValue());
        tag.setName(name);
        tag.setDescription(description);
        session.getTagDao().insertOrReplace(tag);
        return tag;
    }

    public static List<Alarm> getAlarms(GBDevice gbDevice) {
        DBHandler db;
        DaoSession daoSession;
        User user;
        Device dbDevice;
        DeviceCoordinator coordinator = gbDevice.getDeviceCoordinator();
        GBPrefs prefs = new GBPrefs(new Prefs(GBApplication.getDeviceSpecificSharedPrefs(gbDevice.getAddress())));
        int reservedSlots = prefs.getInt(DeviceSettingsPreferenceConst.PREF_RESERVER_ALARMS_CALENDAR, 0);
        int alarmSlots = coordinator.getAlarmSlotCount(gbDevice);
        try {
            db = GBApplication.acquireDB();
            try {
                daoSession = db.getDaoSession();
                user = getUser(daoSession);
                dbDevice = findDevice(gbDevice, daoSession);
            } finally {
            }
        } catch (Exception e) {
            LOG.warn("Error reading alarms from db", (Throwable) e);
        }
        if (dbDevice != null) {
            AlarmDao alarmDao = daoSession.getAlarmDao();
            Long deviceId = dbDevice.getId();
            QueryBuilder<Alarm> qb = alarmDao.queryBuilder();
            qb.where(AlarmDao.Properties.UserId.m411eq(user.getId()), AlarmDao.Properties.DeviceId.m411eq(deviceId)).orderAsc(AlarmDao.Properties.Position).limit(alarmSlots - reservedSlots);
            List<Alarm> list = qb.build().list();
            if (db != null) {
                db.close();
            }
            return list;
        }
        if (db != null) {
            db.close();
        }
        return Collections.emptyList();
    }

    public static void store(Alarm alarm) {
        try {
            DBHandler db = GBApplication.acquireDB();
            try {
                DaoSession daoSession = db.getDaoSession();
                daoSession.insertOrReplace(alarm);
                if (db != null) {
                    db.close();
                }
            } finally {
            }
        } catch (Exception e) {
            LOG.error("Error acquiring database", (Throwable) e);
        }
    }

    public static List<Reminder> getReminders(GBDevice gbDevice) {
        DBHandler db;
        DaoSession daoSession;
        User user;
        Device dbDevice;
        DeviceCoordinator coordinator = gbDevice.getDeviceCoordinator();
        int reservedSlots = GBApplication.getDevicePrefs(gbDevice).getReservedReminderCalendarSlots();
        int reminderSlots = coordinator.getReminderSlotCount(gbDevice);
        try {
            db = GBApplication.acquireDB();
            try {
                daoSession = db.getDaoSession();
                user = getUser(daoSession);
                dbDevice = findDevice(gbDevice, daoSession);
            } finally {
            }
        } catch (Exception e) {
            LOG.error("Error reading reminders from db", (Throwable) e);
        }
        if (dbDevice != null) {
            ReminderDao reminderDao = daoSession.getReminderDao();
            Long deviceId = dbDevice.getId();
            QueryBuilder<Reminder> qb = reminderDao.queryBuilder();
            qb.where(ReminderDao.Properties.UserId.m411eq(user.getId()), ReminderDao.Properties.DeviceId.m411eq(deviceId)).orderAsc(ReminderDao.Properties.Date).limit(reminderSlots - reservedSlots);
            List<Reminder> list = qb.build().list();
            if (db != null) {
                db.close();
            }
            return list;
        }
        if (db != null) {
            db.close();
        }
        return Collections.emptyList();
    }

    public static List<WorldClock> getWorldClocks(GBDevice gbDevice) {
        DBHandler db;
        DaoSession daoSession;
        User user;
        Device dbDevice;
        try {
            db = GBApplication.acquireDB();
            try {
                daoSession = db.getDaoSession();
                user = getUser(daoSession);
                dbDevice = findDevice(gbDevice, daoSession);
            } finally {
            }
        } catch (Exception e) {
            LOG.error("Error reading world clocks from db", (Throwable) e);
        }
        if (dbDevice != null) {
            WorldClockDao worldClockDao = daoSession.getWorldClockDao();
            Long deviceId = dbDevice.getId();
            QueryBuilder<WorldClock> qb = worldClockDao.queryBuilder();
            qb.where(WorldClockDao.Properties.UserId.m411eq(user.getId()), WorldClockDao.Properties.DeviceId.m411eq(deviceId)).orderAsc(WorldClockDao.Properties.WorldClockId);
            List<WorldClock> list = qb.build().list();
            if (db != null) {
                db.close();
            }
            return list;
        }
        if (db != null) {
            db.close();
        }
        return Collections.emptyList();
    }

    public static List<Contact> getContacts(GBDevice gbDevice) {
        DBHandler db;
        DaoSession daoSession;
        User user;
        Device dbDevice;
        try {
            db = GBApplication.acquireDB();
            try {
                daoSession = db.getDaoSession();
                user = getUser(daoSession);
                dbDevice = findDevice(gbDevice, daoSession);
            } finally {
            }
        } catch (Exception e) {
            LOG.error("Error reading contacts from db", (Throwable) e);
        }
        if (dbDevice != null) {
            ContactDao contactDao = daoSession.getContactDao();
            Long deviceId = dbDevice.getId();
            QueryBuilder<Contact> qb = contactDao.queryBuilder();
            qb.where(ContactDao.Properties.UserId.m411eq(user.getId()), ContactDao.Properties.DeviceId.m411eq(deviceId)).orderAsc(ContactDao.Properties.Name);
            List<Contact> list = qb.build().list();
            if (db != null) {
                db.close();
            }
            return list;
        }
        if (db != null) {
            db.close();
        }
        return Collections.emptyList();
    }

    public static void store(Reminder reminder) {
        try {
            DBHandler db = GBApplication.acquireDB();
            try {
                DaoSession daoSession = db.getDaoSession();
                daoSession.insertOrReplace(reminder);
                if (db != null) {
                    db.close();
                }
            } finally {
            }
        } catch (Exception e) {
            LOG.error("Error acquiring database", (Throwable) e);
        }
    }

    public static void store(WorldClock worldClock) {
        try {
            DBHandler db = GBApplication.acquireDB();
            try {
                DaoSession daoSession = db.getDaoSession();
                daoSession.insertOrReplace(worldClock);
                if (db != null) {
                    db.close();
                }
            } finally {
            }
        } catch (Exception e) {
            LOG.error("Error acquiring database", (Throwable) e);
        }
    }

    public static void store(Contact contact) {
        try {
            DBHandler db = GBApplication.acquireDB();
            try {
                DaoSession daoSession = db.getDaoSession();
                daoSession.insertOrReplace(contact);
                if (db != null) {
                    db.close();
                }
            } finally {
            }
        } catch (Exception e) {
            LOG.error("Error acquiring database", (Throwable) e);
        }
    }

    public static void delete(Reminder reminder) {
        try {
            DBHandler db = GBApplication.acquireDB();
            try {
                DaoSession daoSession = db.getDaoSession();
                daoSession.delete(reminder);
                if (db != null) {
                    db.close();
                }
            } finally {
            }
        } catch (Exception e) {
            LOG.error("Error acquiring database", (Throwable) e);
        }
    }

    public static void delete(WorldClock worldClock) {
        try {
            DBHandler db = GBApplication.acquireDB();
            try {
                DaoSession daoSession = db.getDaoSession();
                daoSession.delete(worldClock);
                if (db != null) {
                    db.close();
                }
            } finally {
            }
        } catch (Exception e) {
            LOG.error("Error acquiring database", (Throwable) e);
        }
    }

    public static void delete(Contact contact) {
        try {
            DBHandler db = GBApplication.acquireDB();
            try {
                DaoSession daoSession = db.getDaoSession();
                daoSession.delete(contact);
                if (db != null) {
                    db.close();
                }
            } finally {
            }
        } catch (Exception e) {
            LOG.error("Error acquiring database", (Throwable) e);
        }
    }

    public static void clearSession() {
        try {
            DBHandler dbHandler = GBApplication.acquireDB();
            try {
                DaoSession session = dbHandler.getDaoSession();
                session.clear();
                if (dbHandler != null) {
                    dbHandler.close();
                }
            } finally {
            }
        } catch (Exception e) {
            LOG.warn("Unable to acquire database to clear the session", (Throwable) e);
        }
    }
}
