package id.icapps.savera.entities;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;
import de.greenrobot.dao.AbstractDaoMaster;
import de.greenrobot.dao.identityscope.IdentityScopeType;

/* loaded from: classes9.dex */
public class DaoMaster extends AbstractDaoMaster {
    public static final int SCHEMA_VERSION = 84;

    public static void createAllTables(SQLiteDatabase db, boolean ifNotExists) {
        UserAttributesDao.createTable(db, ifNotExists);
        UserDao.createTable(db, ifNotExists);
        DeviceAttributesDao.createTable(db, ifNotExists);
        DeviceDao.createTable(db, ifNotExists);
        TagDao.createTable(db, ifNotExists);
        ActivityDescriptionDao.createTable(db, ifNotExists);
        ActivityDescTagLinkDao.createTable(db, ifNotExists);
        MakibesHR3ActivitySampleDao.createTable(db, ifNotExists);
        MiBandActivitySampleDao.createTable(db, ifNotExists);
        HuamiExtendedActivitySampleDao.createTable(db, ifNotExists);
        HuamiStressSampleDao.createTable(db, ifNotExists);
        HuamiSpo2SampleDao.createTable(db, ifNotExists);
        HuamiHeartRateManualSampleDao.createTable(db, ifNotExists);
        HuamiHeartRateMaxSampleDao.createTable(db, ifNotExists);
        HuamiHeartRateRestingSampleDao.createTable(db, ifNotExists);
        HuamiPaiSampleDao.createTable(db, ifNotExists);
        HuamiSleepRespiratoryRateSampleDao.createTable(db, ifNotExists);
        XiaomiActivitySampleDao.createTable(db, ifNotExists);
        XiaomiSleepTimeSampleDao.createTable(db, ifNotExists);
        XiaomiSleepStageSampleDao.createTable(db, ifNotExists);
        XiaomiManualSampleDao.createTable(db, ifNotExists);
        XiaomiDailySummarySampleDao.createTable(db, ifNotExists);
        CmfActivitySampleDao.createTable(db, ifNotExists);
        CmfStressSampleDao.createTable(db, ifNotExists);
        CmfSpo2SampleDao.createTable(db, ifNotExists);
        CmfSleepSessionSampleDao.createTable(db, ifNotExists);
        CmfSleepStageSampleDao.createTable(db, ifNotExists);
        CmfHeartRateSampleDao.createTable(db, ifNotExists);
        CmfWorkoutGpsSampleDao.createTable(db, ifNotExists);
        PebbleHealthActivitySampleDao.createTable(db, ifNotExists);
        PebbleHealthActivityOverlayDao.createTable(db, ifNotExists);
        PebbleMisfitSampleDao.createTable(db, ifNotExists);
        PebbleMorpheuzSampleDao.createTable(db, ifNotExists);
        HPlusHealthActivityOverlayDao.createTable(db, ifNotExists);
        HPlusHealthActivitySampleDao.createTable(db, ifNotExists);
        No1F1ActivitySampleDao.createTable(db, ifNotExists);
        XWatchActivitySampleDao.createTable(db, ifNotExists);
        ZeTimeActivitySampleDao.createTable(db, ifNotExists);
        ID115ActivitySampleDao.createTable(db, ifNotExists);
        JYouActivitySampleDao.createTable(db, ifNotExists);
        WatchXPlusActivitySampleDao.createTable(db, ifNotExists);
        WatchXPlusHealthActivityOverlayDao.createTable(db, ifNotExists);
        TLW64ActivitySampleDao.createTable(db, ifNotExists);
        LefunActivitySampleDao.createTable(db, ifNotExists);
        LefunBiometricSampleDao.createTable(db, ifNotExists);
        LefunSleepSampleDao.createTable(db, ifNotExists);
        SonySWR12SampleDao.createTable(db, ifNotExists);
        BangleJSActivitySampleDao.createTable(db, ifNotExists);
        CasioGBX100ActivitySampleDao.createTable(db, ifNotExists);
        FitProActivitySampleDao.createTable(db, ifNotExists);
        PineTimeActivitySampleDao.createTable(db, ifNotExists);
        WithingsSteelHRActivitySampleDao.createTable(db, ifNotExists);
        HybridHRActivitySampleDao.createTable(db, ifNotExists);
        VivomoveHrActivitySampleDao.createTable(db, ifNotExists);
        GarminFitFileDao.createTable(db, ifNotExists);
        GarminActivitySampleDao.createTable(db, ifNotExists);
        GarminStressSampleDao.createTable(db, ifNotExists);
        GarminBodyEnergySampleDao.createTable(db, ifNotExists);
        GarminSpo2SampleDao.createTable(db, ifNotExists);
        GarminSleepStageSampleDao.createTable(db, ifNotExists);
        GarminEventSampleDao.createTable(db, ifNotExists);
        GarminHrvSummarySampleDao.createTable(db, ifNotExists);
        GarminHrvValueSampleDao.createTable(db, ifNotExists);
        GarminRespiratoryRateSampleDao.createTable(db, ifNotExists);
        GarminHeartRateRestingSampleDao.createTable(db, ifNotExists);
        PendingFileDao.createTable(db, ifNotExists);
        Wena3EnergySampleDao.createTable(db, ifNotExists);
        Wena3BehaviorSampleDao.createTable(db, ifNotExists);
        Wena3CaloriesSampleDao.createTable(db, ifNotExists);
        Wena3ActivitySampleDao.createTable(db, ifNotExists);
        Wena3HeartRateSampleDao.createTable(db, ifNotExists);
        Wena3Vo2SampleDao.createTable(db, ifNotExists);
        Wena3StressSampleDao.createTable(db, ifNotExists);
        FemometerVinca2TemperatureSampleDao.createTable(db, ifNotExists);
        MiScaleWeightSampleDao.createTable(db, ifNotExists);
        ColmiActivitySampleDao.createTable(db, ifNotExists);
        ColmiHeartRateSampleDao.createTable(db, ifNotExists);
        ColmiSpo2SampleDao.createTable(db, ifNotExists);
        ColmiStressSampleDao.createTable(db, ifNotExists);
        ColmiSleepSessionSampleDao.createTable(db, ifNotExists);
        ColmiSleepStageSampleDao.createTable(db, ifNotExists);
        ColmiHrvValueSampleDao.createTable(db, ifNotExists);
        ColmiHrvSummarySampleDao.createTable(db, ifNotExists);
        HuaweiActivitySampleDao.createTable(db, ifNotExists);
        HuaweiWorkoutSummarySampleDao.createTable(db, ifNotExists);
        HuaweiWorkoutDataSampleDao.createTable(db, ifNotExists);
        HuaweiWorkoutPaceSampleDao.createTable(db, ifNotExists);
        CalendarSyncStateDao.createTable(db, ifNotExists);
        AlarmDao.createTable(db, ifNotExists);
        ReminderDao.createTable(db, ifNotExists);
        WorldClockDao.createTable(db, ifNotExists);
        ContactDao.createTable(db, ifNotExists);
        AppSpecificNotificationSettingDao.createTable(db, ifNotExists);
        CyclingSampleDao.createTable(db, ifNotExists);
        NotificationFilterDao.createTable(db, ifNotExists);
        NotificationFilterEntryDao.createTable(db, ifNotExists);
        BaseActivitySummaryDao.createTable(db, ifNotExists);
        BatteryLevelDao.createTable(db, ifNotExists);
    }

    public static void dropAllTables(SQLiteDatabase db, boolean ifExists) {
        UserAttributesDao.dropTable(db, ifExists);
        UserDao.dropTable(db, ifExists);
        DeviceAttributesDao.dropTable(db, ifExists);
        DeviceDao.dropTable(db, ifExists);
        TagDao.dropTable(db, ifExists);
        ActivityDescriptionDao.dropTable(db, ifExists);
        ActivityDescTagLinkDao.dropTable(db, ifExists);
        MakibesHR3ActivitySampleDao.dropTable(db, ifExists);
        MiBandActivitySampleDao.dropTable(db, ifExists);
        HuamiExtendedActivitySampleDao.dropTable(db, ifExists);
        HuamiStressSampleDao.dropTable(db, ifExists);
        HuamiSpo2SampleDao.dropTable(db, ifExists);
        HuamiHeartRateManualSampleDao.dropTable(db, ifExists);
        HuamiHeartRateMaxSampleDao.dropTable(db, ifExists);
        HuamiHeartRateRestingSampleDao.dropTable(db, ifExists);
        HuamiPaiSampleDao.dropTable(db, ifExists);
        HuamiSleepRespiratoryRateSampleDao.dropTable(db, ifExists);
        XiaomiActivitySampleDao.dropTable(db, ifExists);
        XiaomiSleepTimeSampleDao.dropTable(db, ifExists);
        XiaomiSleepStageSampleDao.dropTable(db, ifExists);
        XiaomiManualSampleDao.dropTable(db, ifExists);
        XiaomiDailySummarySampleDao.dropTable(db, ifExists);
        CmfActivitySampleDao.dropTable(db, ifExists);
        CmfStressSampleDao.dropTable(db, ifExists);
        CmfSpo2SampleDao.dropTable(db, ifExists);
        CmfSleepSessionSampleDao.dropTable(db, ifExists);
        CmfSleepStageSampleDao.dropTable(db, ifExists);
        CmfHeartRateSampleDao.dropTable(db, ifExists);
        CmfWorkoutGpsSampleDao.dropTable(db, ifExists);
        PebbleHealthActivitySampleDao.dropTable(db, ifExists);
        PebbleHealthActivityOverlayDao.dropTable(db, ifExists);
        PebbleMisfitSampleDao.dropTable(db, ifExists);
        PebbleMorpheuzSampleDao.dropTable(db, ifExists);
        HPlusHealthActivityOverlayDao.dropTable(db, ifExists);
        HPlusHealthActivitySampleDao.dropTable(db, ifExists);
        No1F1ActivitySampleDao.dropTable(db, ifExists);
        XWatchActivitySampleDao.dropTable(db, ifExists);
        ZeTimeActivitySampleDao.dropTable(db, ifExists);
        ID115ActivitySampleDao.dropTable(db, ifExists);
        JYouActivitySampleDao.dropTable(db, ifExists);
        WatchXPlusActivitySampleDao.dropTable(db, ifExists);
        WatchXPlusHealthActivityOverlayDao.dropTable(db, ifExists);
        TLW64ActivitySampleDao.dropTable(db, ifExists);
        LefunActivitySampleDao.dropTable(db, ifExists);
        LefunBiometricSampleDao.dropTable(db, ifExists);
        LefunSleepSampleDao.dropTable(db, ifExists);
        SonySWR12SampleDao.dropTable(db, ifExists);
        BangleJSActivitySampleDao.dropTable(db, ifExists);
        CasioGBX100ActivitySampleDao.dropTable(db, ifExists);
        FitProActivitySampleDao.dropTable(db, ifExists);
        PineTimeActivitySampleDao.dropTable(db, ifExists);
        WithingsSteelHRActivitySampleDao.dropTable(db, ifExists);
        HybridHRActivitySampleDao.dropTable(db, ifExists);
        VivomoveHrActivitySampleDao.dropTable(db, ifExists);
        GarminFitFileDao.dropTable(db, ifExists);
        GarminActivitySampleDao.dropTable(db, ifExists);
        GarminStressSampleDao.dropTable(db, ifExists);
        GarminBodyEnergySampleDao.dropTable(db, ifExists);
        GarminSpo2SampleDao.dropTable(db, ifExists);
        GarminSleepStageSampleDao.dropTable(db, ifExists);
        GarminEventSampleDao.dropTable(db, ifExists);
        GarminHrvSummarySampleDao.dropTable(db, ifExists);
        GarminHrvValueSampleDao.dropTable(db, ifExists);
        GarminRespiratoryRateSampleDao.dropTable(db, ifExists);
        GarminHeartRateRestingSampleDao.dropTable(db, ifExists);
        PendingFileDao.dropTable(db, ifExists);
        Wena3EnergySampleDao.dropTable(db, ifExists);
        Wena3BehaviorSampleDao.dropTable(db, ifExists);
        Wena3CaloriesSampleDao.dropTable(db, ifExists);
        Wena3ActivitySampleDao.dropTable(db, ifExists);
        Wena3HeartRateSampleDao.dropTable(db, ifExists);
        Wena3Vo2SampleDao.dropTable(db, ifExists);
        Wena3StressSampleDao.dropTable(db, ifExists);
        FemometerVinca2TemperatureSampleDao.dropTable(db, ifExists);
        MiScaleWeightSampleDao.dropTable(db, ifExists);
        ColmiActivitySampleDao.dropTable(db, ifExists);
        ColmiHeartRateSampleDao.dropTable(db, ifExists);
        ColmiSpo2SampleDao.dropTable(db, ifExists);
        ColmiStressSampleDao.dropTable(db, ifExists);
        ColmiSleepSessionSampleDao.dropTable(db, ifExists);
        ColmiSleepStageSampleDao.dropTable(db, ifExists);
        ColmiHrvValueSampleDao.dropTable(db, ifExists);
        ColmiHrvSummarySampleDao.dropTable(db, ifExists);
        HuaweiActivitySampleDao.dropTable(db, ifExists);
        HuaweiWorkoutSummarySampleDao.dropTable(db, ifExists);
        HuaweiWorkoutDataSampleDao.dropTable(db, ifExists);
        HuaweiWorkoutPaceSampleDao.dropTable(db, ifExists);
        CalendarSyncStateDao.dropTable(db, ifExists);
        AlarmDao.dropTable(db, ifExists);
        ReminderDao.dropTable(db, ifExists);
        WorldClockDao.dropTable(db, ifExists);
        ContactDao.dropTable(db, ifExists);
        AppSpecificNotificationSettingDao.dropTable(db, ifExists);
        CyclingSampleDao.dropTable(db, ifExists);
        NotificationFilterDao.dropTable(db, ifExists);
        NotificationFilterEntryDao.dropTable(db, ifExists);
        BaseActivitySummaryDao.dropTable(db, ifExists);
        BatteryLevelDao.dropTable(db, ifExists);
    }

    /* loaded from: classes9.dex */
    public static abstract class OpenHelper extends SQLiteOpenHelper {
        public OpenHelper(Context context, String name, SQLiteDatabase.CursorFactory factory) {
            super(context, name, factory, 84);
        }

        @Override // android.database.sqlite.SQLiteOpenHelper
        public void onCreate(SQLiteDatabase db) {
            Log.i("greenDAO", "Creating tables for schema version 84");
            DaoMaster.createAllTables(db, false);
        }
    }

    /* loaded from: classes9.dex */
    public static class DevOpenHelper extends OpenHelper {
        public DevOpenHelper(Context context, String name, SQLiteDatabase.CursorFactory factory) {
            super(context, name, factory);
        }

        @Override // android.database.sqlite.SQLiteOpenHelper
        public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
            Log.i("greenDAO", "Upgrading schema from version " + oldVersion + " to " + newVersion + " by dropping all tables");
            DaoMaster.dropAllTables(db, true);
            onCreate(db);
        }
    }

    public DaoMaster(SQLiteDatabase db) {
        super(db, 84);
        registerDaoClass(UserAttributesDao.class);
        registerDaoClass(UserDao.class);
        registerDaoClass(DeviceAttributesDao.class);
        registerDaoClass(DeviceDao.class);
        registerDaoClass(TagDao.class);
        registerDaoClass(ActivityDescriptionDao.class);
        registerDaoClass(ActivityDescTagLinkDao.class);
        registerDaoClass(MakibesHR3ActivitySampleDao.class);
        registerDaoClass(MiBandActivitySampleDao.class);
        registerDaoClass(HuamiExtendedActivitySampleDao.class);
        registerDaoClass(HuamiStressSampleDao.class);
        registerDaoClass(HuamiSpo2SampleDao.class);
        registerDaoClass(HuamiHeartRateManualSampleDao.class);
        registerDaoClass(HuamiHeartRateMaxSampleDao.class);
        registerDaoClass(HuamiHeartRateRestingSampleDao.class);
        registerDaoClass(HuamiPaiSampleDao.class);
        registerDaoClass(HuamiSleepRespiratoryRateSampleDao.class);
        registerDaoClass(XiaomiActivitySampleDao.class);
        registerDaoClass(XiaomiSleepTimeSampleDao.class);
        registerDaoClass(XiaomiSleepStageSampleDao.class);
        registerDaoClass(XiaomiManualSampleDao.class);
        registerDaoClass(XiaomiDailySummarySampleDao.class);
        registerDaoClass(CmfActivitySampleDao.class);
        registerDaoClass(CmfStressSampleDao.class);
        registerDaoClass(CmfSpo2SampleDao.class);
        registerDaoClass(CmfSleepSessionSampleDao.class);
        registerDaoClass(CmfSleepStageSampleDao.class);
        registerDaoClass(CmfHeartRateSampleDao.class);
        registerDaoClass(CmfWorkoutGpsSampleDao.class);
        registerDaoClass(PebbleHealthActivitySampleDao.class);
        registerDaoClass(PebbleHealthActivityOverlayDao.class);
        registerDaoClass(PebbleMisfitSampleDao.class);
        registerDaoClass(PebbleMorpheuzSampleDao.class);
        registerDaoClass(HPlusHealthActivityOverlayDao.class);
        registerDaoClass(HPlusHealthActivitySampleDao.class);
        registerDaoClass(No1F1ActivitySampleDao.class);
        registerDaoClass(XWatchActivitySampleDao.class);
        registerDaoClass(ZeTimeActivitySampleDao.class);
        registerDaoClass(ID115ActivitySampleDao.class);
        registerDaoClass(JYouActivitySampleDao.class);
        registerDaoClass(WatchXPlusActivitySampleDao.class);
        registerDaoClass(WatchXPlusHealthActivityOverlayDao.class);
        registerDaoClass(TLW64ActivitySampleDao.class);
        registerDaoClass(LefunActivitySampleDao.class);
        registerDaoClass(LefunBiometricSampleDao.class);
        registerDaoClass(LefunSleepSampleDao.class);
        registerDaoClass(SonySWR12SampleDao.class);
        registerDaoClass(BangleJSActivitySampleDao.class);
        registerDaoClass(CasioGBX100ActivitySampleDao.class);
        registerDaoClass(FitProActivitySampleDao.class);
        registerDaoClass(PineTimeActivitySampleDao.class);
        registerDaoClass(WithingsSteelHRActivitySampleDao.class);
        registerDaoClass(HybridHRActivitySampleDao.class);
        registerDaoClass(VivomoveHrActivitySampleDao.class);
        registerDaoClass(GarminFitFileDao.class);
        registerDaoClass(GarminActivitySampleDao.class);
        registerDaoClass(GarminStressSampleDao.class);
        registerDaoClass(GarminBodyEnergySampleDao.class);
        registerDaoClass(GarminSpo2SampleDao.class);
        registerDaoClass(GarminSleepStageSampleDao.class);
        registerDaoClass(GarminEventSampleDao.class);
        registerDaoClass(GarminHrvSummarySampleDao.class);
        registerDaoClass(GarminHrvValueSampleDao.class);
        registerDaoClass(GarminRespiratoryRateSampleDao.class);
        registerDaoClass(GarminHeartRateRestingSampleDao.class);
        registerDaoClass(PendingFileDao.class);
        registerDaoClass(Wena3EnergySampleDao.class);
        registerDaoClass(Wena3BehaviorSampleDao.class);
        registerDaoClass(Wena3CaloriesSampleDao.class);
        registerDaoClass(Wena3ActivitySampleDao.class);
        registerDaoClass(Wena3HeartRateSampleDao.class);
        registerDaoClass(Wena3Vo2SampleDao.class);
        registerDaoClass(Wena3StressSampleDao.class);
        registerDaoClass(FemometerVinca2TemperatureSampleDao.class);
        registerDaoClass(MiScaleWeightSampleDao.class);
        registerDaoClass(ColmiActivitySampleDao.class);
        registerDaoClass(ColmiHeartRateSampleDao.class);
        registerDaoClass(ColmiSpo2SampleDao.class);
        registerDaoClass(ColmiStressSampleDao.class);
        registerDaoClass(ColmiSleepSessionSampleDao.class);
        registerDaoClass(ColmiSleepStageSampleDao.class);
        registerDaoClass(ColmiHrvValueSampleDao.class);
        registerDaoClass(ColmiHrvSummarySampleDao.class);
        registerDaoClass(HuaweiActivitySampleDao.class);
        registerDaoClass(HuaweiWorkoutSummarySampleDao.class);
        registerDaoClass(HuaweiWorkoutDataSampleDao.class);
        registerDaoClass(HuaweiWorkoutPaceSampleDao.class);
        registerDaoClass(CalendarSyncStateDao.class);
        registerDaoClass(AlarmDao.class);
        registerDaoClass(ReminderDao.class);
        registerDaoClass(WorldClockDao.class);
        registerDaoClass(ContactDao.class);
        registerDaoClass(AppSpecificNotificationSettingDao.class);
        registerDaoClass(CyclingSampleDao.class);
        registerDaoClass(NotificationFilterDao.class);
        registerDaoClass(NotificationFilterEntryDao.class);
        registerDaoClass(BaseActivitySummaryDao.class);
        registerDaoClass(BatteryLevelDao.class);
    }

    @Override // de.greenrobot.dao.AbstractDaoMaster
    public DaoSession newSession() {
        return new DaoSession(this.f334db, IdentityScopeType.Session, this.daoConfigMap);
    }

    @Override // de.greenrobot.dao.AbstractDaoMaster
    public DaoSession newSession(IdentityScopeType type) {
        return new DaoSession(this.f334db, type, this.daoConfigMap);
    }
}
