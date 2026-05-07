package id.icapps.savera.entities;

import android.database.sqlite.SQLiteDatabase;
import de.greenrobot.dao.AbstractDao;
import de.greenrobot.dao.AbstractDaoSession;
import de.greenrobot.dao.identityscope.IdentityScopeType;
import de.greenrobot.dao.internal.DaoConfig;
import java.util.Map;

/* loaded from: classes9.dex */
public class DaoSession extends AbstractDaoSession {
    private final ActivityDescTagLinkDao activityDescTagLinkDao;
    private final DaoConfig activityDescTagLinkDaoConfig;
    private final ActivityDescriptionDao activityDescriptionDao;
    private final DaoConfig activityDescriptionDaoConfig;
    private final AlarmDao alarmDao;
    private final DaoConfig alarmDaoConfig;
    private final AppSpecificNotificationSettingDao appSpecificNotificationSettingDao;
    private final DaoConfig appSpecificNotificationSettingDaoConfig;
    private final BangleJSActivitySampleDao bangleJSActivitySampleDao;
    private final DaoConfig bangleJSActivitySampleDaoConfig;
    private final BaseActivitySummaryDao baseActivitySummaryDao;
    private final DaoConfig baseActivitySummaryDaoConfig;
    private final BatteryLevelDao batteryLevelDao;
    private final DaoConfig batteryLevelDaoConfig;
    private final CalendarSyncStateDao calendarSyncStateDao;
    private final DaoConfig calendarSyncStateDaoConfig;
    private final CasioGBX100ActivitySampleDao casioGBX100ActivitySampleDao;
    private final DaoConfig casioGBX100ActivitySampleDaoConfig;
    private final CmfActivitySampleDao cmfActivitySampleDao;
    private final DaoConfig cmfActivitySampleDaoConfig;
    private final CmfHeartRateSampleDao cmfHeartRateSampleDao;
    private final DaoConfig cmfHeartRateSampleDaoConfig;
    private final CmfSleepSessionSampleDao cmfSleepSessionSampleDao;
    private final DaoConfig cmfSleepSessionSampleDaoConfig;
    private final CmfSleepStageSampleDao cmfSleepStageSampleDao;
    private final DaoConfig cmfSleepStageSampleDaoConfig;
    private final CmfSpo2SampleDao cmfSpo2SampleDao;
    private final DaoConfig cmfSpo2SampleDaoConfig;
    private final CmfStressSampleDao cmfStressSampleDao;
    private final DaoConfig cmfStressSampleDaoConfig;
    private final CmfWorkoutGpsSampleDao cmfWorkoutGpsSampleDao;
    private final DaoConfig cmfWorkoutGpsSampleDaoConfig;
    private final ColmiActivitySampleDao colmiActivitySampleDao;
    private final DaoConfig colmiActivitySampleDaoConfig;
    private final ColmiHeartRateSampleDao colmiHeartRateSampleDao;
    private final DaoConfig colmiHeartRateSampleDaoConfig;
    private final ColmiHrvSummarySampleDao colmiHrvSummarySampleDao;
    private final DaoConfig colmiHrvSummarySampleDaoConfig;
    private final ColmiHrvValueSampleDao colmiHrvValueSampleDao;
    private final DaoConfig colmiHrvValueSampleDaoConfig;
    private final ColmiSleepSessionSampleDao colmiSleepSessionSampleDao;
    private final DaoConfig colmiSleepSessionSampleDaoConfig;
    private final ColmiSleepStageSampleDao colmiSleepStageSampleDao;
    private final DaoConfig colmiSleepStageSampleDaoConfig;
    private final ColmiSpo2SampleDao colmiSpo2SampleDao;
    private final DaoConfig colmiSpo2SampleDaoConfig;
    private final ColmiStressSampleDao colmiStressSampleDao;
    private final DaoConfig colmiStressSampleDaoConfig;
    private final ContactDao contactDao;
    private final DaoConfig contactDaoConfig;
    private final CyclingSampleDao cyclingSampleDao;
    private final DaoConfig cyclingSampleDaoConfig;
    private final DeviceAttributesDao deviceAttributesDao;
    private final DaoConfig deviceAttributesDaoConfig;
    private final DeviceDao deviceDao;
    private final DaoConfig deviceDaoConfig;
    private final FemometerVinca2TemperatureSampleDao femometerVinca2TemperatureSampleDao;
    private final DaoConfig femometerVinca2TemperatureSampleDaoConfig;
    private final FitProActivitySampleDao fitProActivitySampleDao;
    private final DaoConfig fitProActivitySampleDaoConfig;
    private final GarminActivitySampleDao garminActivitySampleDao;
    private final DaoConfig garminActivitySampleDaoConfig;
    private final GarminBodyEnergySampleDao garminBodyEnergySampleDao;
    private final DaoConfig garminBodyEnergySampleDaoConfig;
    private final GarminEventSampleDao garminEventSampleDao;
    private final DaoConfig garminEventSampleDaoConfig;
    private final GarminFitFileDao garminFitFileDao;
    private final DaoConfig garminFitFileDaoConfig;
    private final GarminHeartRateRestingSampleDao garminHeartRateRestingSampleDao;
    private final DaoConfig garminHeartRateRestingSampleDaoConfig;
    private final GarminHrvSummarySampleDao garminHrvSummarySampleDao;
    private final DaoConfig garminHrvSummarySampleDaoConfig;
    private final GarminHrvValueSampleDao garminHrvValueSampleDao;
    private final DaoConfig garminHrvValueSampleDaoConfig;
    private final GarminRespiratoryRateSampleDao garminRespiratoryRateSampleDao;
    private final DaoConfig garminRespiratoryRateSampleDaoConfig;
    private final GarminSleepStageSampleDao garminSleepStageSampleDao;
    private final DaoConfig garminSleepStageSampleDaoConfig;
    private final GarminSpo2SampleDao garminSpo2SampleDao;
    private final DaoConfig garminSpo2SampleDaoConfig;
    private final GarminStressSampleDao garminStressSampleDao;
    private final DaoConfig garminStressSampleDaoConfig;
    private final HPlusHealthActivityOverlayDao hPlusHealthActivityOverlayDao;
    private final DaoConfig hPlusHealthActivityOverlayDaoConfig;
    private final HPlusHealthActivitySampleDao hPlusHealthActivitySampleDao;
    private final DaoConfig hPlusHealthActivitySampleDaoConfig;
    private final HuamiExtendedActivitySampleDao huamiExtendedActivitySampleDao;
    private final DaoConfig huamiExtendedActivitySampleDaoConfig;
    private final HuamiHeartRateManualSampleDao huamiHeartRateManualSampleDao;
    private final DaoConfig huamiHeartRateManualSampleDaoConfig;
    private final HuamiHeartRateMaxSampleDao huamiHeartRateMaxSampleDao;
    private final DaoConfig huamiHeartRateMaxSampleDaoConfig;
    private final HuamiHeartRateRestingSampleDao huamiHeartRateRestingSampleDao;
    private final DaoConfig huamiHeartRateRestingSampleDaoConfig;
    private final HuamiPaiSampleDao huamiPaiSampleDao;
    private final DaoConfig huamiPaiSampleDaoConfig;
    private final HuamiSleepRespiratoryRateSampleDao huamiSleepRespiratoryRateSampleDao;
    private final DaoConfig huamiSleepRespiratoryRateSampleDaoConfig;
    private final HuamiSpo2SampleDao huamiSpo2SampleDao;
    private final DaoConfig huamiSpo2SampleDaoConfig;
    private final HuamiStressSampleDao huamiStressSampleDao;
    private final DaoConfig huamiStressSampleDaoConfig;
    private final HuaweiActivitySampleDao huaweiActivitySampleDao;
    private final DaoConfig huaweiActivitySampleDaoConfig;
    private final HuaweiWorkoutDataSampleDao huaweiWorkoutDataSampleDao;
    private final DaoConfig huaweiWorkoutDataSampleDaoConfig;
    private final HuaweiWorkoutPaceSampleDao huaweiWorkoutPaceSampleDao;
    private final DaoConfig huaweiWorkoutPaceSampleDaoConfig;
    private final HuaweiWorkoutSummarySampleDao huaweiWorkoutSummarySampleDao;
    private final DaoConfig huaweiWorkoutSummarySampleDaoConfig;
    private final HybridHRActivitySampleDao hybridHRActivitySampleDao;
    private final DaoConfig hybridHRActivitySampleDaoConfig;
    private final ID115ActivitySampleDao iD115ActivitySampleDao;
    private final DaoConfig iD115ActivitySampleDaoConfig;
    private final JYouActivitySampleDao jYouActivitySampleDao;
    private final DaoConfig jYouActivitySampleDaoConfig;
    private final LefunActivitySampleDao lefunActivitySampleDao;
    private final DaoConfig lefunActivitySampleDaoConfig;
    private final LefunBiometricSampleDao lefunBiometricSampleDao;
    private final DaoConfig lefunBiometricSampleDaoConfig;
    private final LefunSleepSampleDao lefunSleepSampleDao;
    private final DaoConfig lefunSleepSampleDaoConfig;
    private final MakibesHR3ActivitySampleDao makibesHR3ActivitySampleDao;
    private final DaoConfig makibesHR3ActivitySampleDaoConfig;
    private final MiBandActivitySampleDao miBandActivitySampleDao;
    private final DaoConfig miBandActivitySampleDaoConfig;
    private final MiScaleWeightSampleDao miScaleWeightSampleDao;
    private final DaoConfig miScaleWeightSampleDaoConfig;
    private final No1F1ActivitySampleDao no1F1ActivitySampleDao;
    private final DaoConfig no1F1ActivitySampleDaoConfig;
    private final NotificationFilterDao notificationFilterDao;
    private final DaoConfig notificationFilterDaoConfig;
    private final NotificationFilterEntryDao notificationFilterEntryDao;
    private final DaoConfig notificationFilterEntryDaoConfig;
    private final PebbleHealthActivityOverlayDao pebbleHealthActivityOverlayDao;
    private final DaoConfig pebbleHealthActivityOverlayDaoConfig;
    private final PebbleHealthActivitySampleDao pebbleHealthActivitySampleDao;
    private final DaoConfig pebbleHealthActivitySampleDaoConfig;
    private final PebbleMisfitSampleDao pebbleMisfitSampleDao;
    private final DaoConfig pebbleMisfitSampleDaoConfig;
    private final PebbleMorpheuzSampleDao pebbleMorpheuzSampleDao;
    private final DaoConfig pebbleMorpheuzSampleDaoConfig;
    private final PendingFileDao pendingFileDao;
    private final DaoConfig pendingFileDaoConfig;
    private final PineTimeActivitySampleDao pineTimeActivitySampleDao;
    private final DaoConfig pineTimeActivitySampleDaoConfig;
    private final ReminderDao reminderDao;
    private final DaoConfig reminderDaoConfig;
    private final SonySWR12SampleDao sonySWR12SampleDao;
    private final DaoConfig sonySWR12SampleDaoConfig;
    private final TLW64ActivitySampleDao tLW64ActivitySampleDao;
    private final DaoConfig tLW64ActivitySampleDaoConfig;
    private final TagDao tagDao;
    private final DaoConfig tagDaoConfig;
    private final UserAttributesDao userAttributesDao;
    private final DaoConfig userAttributesDaoConfig;
    private final UserDao userDao;
    private final DaoConfig userDaoConfig;
    private final VivomoveHrActivitySampleDao vivomoveHrActivitySampleDao;
    private final DaoConfig vivomoveHrActivitySampleDaoConfig;
    private final WatchXPlusActivitySampleDao watchXPlusActivitySampleDao;
    private final DaoConfig watchXPlusActivitySampleDaoConfig;
    private final WatchXPlusHealthActivityOverlayDao watchXPlusHealthActivityOverlayDao;
    private final DaoConfig watchXPlusHealthActivityOverlayDaoConfig;
    private final Wena3ActivitySampleDao wena3ActivitySampleDao;
    private final DaoConfig wena3ActivitySampleDaoConfig;
    private final Wena3BehaviorSampleDao wena3BehaviorSampleDao;
    private final DaoConfig wena3BehaviorSampleDaoConfig;
    private final Wena3CaloriesSampleDao wena3CaloriesSampleDao;
    private final DaoConfig wena3CaloriesSampleDaoConfig;
    private final Wena3EnergySampleDao wena3EnergySampleDao;
    private final DaoConfig wena3EnergySampleDaoConfig;
    private final Wena3HeartRateSampleDao wena3HeartRateSampleDao;
    private final DaoConfig wena3HeartRateSampleDaoConfig;
    private final Wena3StressSampleDao wena3StressSampleDao;
    private final DaoConfig wena3StressSampleDaoConfig;
    private final Wena3Vo2SampleDao wena3Vo2SampleDao;
    private final DaoConfig wena3Vo2SampleDaoConfig;
    private final WithingsSteelHRActivitySampleDao withingsSteelHRActivitySampleDao;
    private final DaoConfig withingsSteelHRActivitySampleDaoConfig;
    private final WorldClockDao worldClockDao;
    private final DaoConfig worldClockDaoConfig;
    private final XWatchActivitySampleDao xWatchActivitySampleDao;
    private final DaoConfig xWatchActivitySampleDaoConfig;
    private final XiaomiActivitySampleDao xiaomiActivitySampleDao;
    private final DaoConfig xiaomiActivitySampleDaoConfig;
    private final XiaomiDailySummarySampleDao xiaomiDailySummarySampleDao;
    private final DaoConfig xiaomiDailySummarySampleDaoConfig;
    private final XiaomiManualSampleDao xiaomiManualSampleDao;
    private final DaoConfig xiaomiManualSampleDaoConfig;
    private final XiaomiSleepStageSampleDao xiaomiSleepStageSampleDao;
    private final DaoConfig xiaomiSleepStageSampleDaoConfig;
    private final XiaomiSleepTimeSampleDao xiaomiSleepTimeSampleDao;
    private final DaoConfig xiaomiSleepTimeSampleDaoConfig;
    private final ZeTimeActivitySampleDao zeTimeActivitySampleDao;
    private final DaoConfig zeTimeActivitySampleDaoConfig;

    public DaoSession(SQLiteDatabase db, IdentityScopeType type, Map<Class<? extends AbstractDao<?, ?>>, DaoConfig> daoConfigMap) {
        super(db);
        this.userAttributesDaoConfig = daoConfigMap.get(UserAttributesDao.class).m1098clone();
        this.userAttributesDaoConfig.initIdentityScope(type);
        this.userDaoConfig = daoConfigMap.get(UserDao.class).m1098clone();
        this.userDaoConfig.initIdentityScope(type);
        this.deviceAttributesDaoConfig = daoConfigMap.get(DeviceAttributesDao.class).m1098clone();
        this.deviceAttributesDaoConfig.initIdentityScope(type);
        this.deviceDaoConfig = daoConfigMap.get(DeviceDao.class).m1098clone();
        this.deviceDaoConfig.initIdentityScope(type);
        this.tagDaoConfig = daoConfigMap.get(TagDao.class).m1098clone();
        this.tagDaoConfig.initIdentityScope(type);
        this.activityDescriptionDaoConfig = daoConfigMap.get(ActivityDescriptionDao.class).m1098clone();
        this.activityDescriptionDaoConfig.initIdentityScope(type);
        this.activityDescTagLinkDaoConfig = daoConfigMap.get(ActivityDescTagLinkDao.class).m1098clone();
        this.activityDescTagLinkDaoConfig.initIdentityScope(type);
        this.makibesHR3ActivitySampleDaoConfig = daoConfigMap.get(MakibesHR3ActivitySampleDao.class).m1098clone();
        this.makibesHR3ActivitySampleDaoConfig.initIdentityScope(type);
        this.miBandActivitySampleDaoConfig = daoConfigMap.get(MiBandActivitySampleDao.class).m1098clone();
        this.miBandActivitySampleDaoConfig.initIdentityScope(type);
        this.huamiExtendedActivitySampleDaoConfig = daoConfigMap.get(HuamiExtendedActivitySampleDao.class).m1098clone();
        this.huamiExtendedActivitySampleDaoConfig.initIdentityScope(type);
        this.huamiStressSampleDaoConfig = daoConfigMap.get(HuamiStressSampleDao.class).m1098clone();
        this.huamiStressSampleDaoConfig.initIdentityScope(type);
        this.huamiSpo2SampleDaoConfig = daoConfigMap.get(HuamiSpo2SampleDao.class).m1098clone();
        this.huamiSpo2SampleDaoConfig.initIdentityScope(type);
        this.huamiHeartRateManualSampleDaoConfig = daoConfigMap.get(HuamiHeartRateManualSampleDao.class).m1098clone();
        this.huamiHeartRateManualSampleDaoConfig.initIdentityScope(type);
        this.huamiHeartRateMaxSampleDaoConfig = daoConfigMap.get(HuamiHeartRateMaxSampleDao.class).m1098clone();
        this.huamiHeartRateMaxSampleDaoConfig.initIdentityScope(type);
        this.huamiHeartRateRestingSampleDaoConfig = daoConfigMap.get(HuamiHeartRateRestingSampleDao.class).m1098clone();
        this.huamiHeartRateRestingSampleDaoConfig.initIdentityScope(type);
        this.huamiPaiSampleDaoConfig = daoConfigMap.get(HuamiPaiSampleDao.class).m1098clone();
        this.huamiPaiSampleDaoConfig.initIdentityScope(type);
        this.huamiSleepRespiratoryRateSampleDaoConfig = daoConfigMap.get(HuamiSleepRespiratoryRateSampleDao.class).m1098clone();
        this.huamiSleepRespiratoryRateSampleDaoConfig.initIdentityScope(type);
        this.xiaomiActivitySampleDaoConfig = daoConfigMap.get(XiaomiActivitySampleDao.class).m1098clone();
        this.xiaomiActivitySampleDaoConfig.initIdentityScope(type);
        this.xiaomiSleepTimeSampleDaoConfig = daoConfigMap.get(XiaomiSleepTimeSampleDao.class).m1098clone();
        this.xiaomiSleepTimeSampleDaoConfig.initIdentityScope(type);
        this.xiaomiSleepStageSampleDaoConfig = daoConfigMap.get(XiaomiSleepStageSampleDao.class).m1098clone();
        this.xiaomiSleepStageSampleDaoConfig.initIdentityScope(type);
        this.xiaomiManualSampleDaoConfig = daoConfigMap.get(XiaomiManualSampleDao.class).m1098clone();
        this.xiaomiManualSampleDaoConfig.initIdentityScope(type);
        this.xiaomiDailySummarySampleDaoConfig = daoConfigMap.get(XiaomiDailySummarySampleDao.class).m1098clone();
        this.xiaomiDailySummarySampleDaoConfig.initIdentityScope(type);
        this.cmfActivitySampleDaoConfig = daoConfigMap.get(CmfActivitySampleDao.class).m1098clone();
        this.cmfActivitySampleDaoConfig.initIdentityScope(type);
        this.cmfStressSampleDaoConfig = daoConfigMap.get(CmfStressSampleDao.class).m1098clone();
        this.cmfStressSampleDaoConfig.initIdentityScope(type);
        this.cmfSpo2SampleDaoConfig = daoConfigMap.get(CmfSpo2SampleDao.class).m1098clone();
        this.cmfSpo2SampleDaoConfig.initIdentityScope(type);
        this.cmfSleepSessionSampleDaoConfig = daoConfigMap.get(CmfSleepSessionSampleDao.class).m1098clone();
        this.cmfSleepSessionSampleDaoConfig.initIdentityScope(type);
        this.cmfSleepStageSampleDaoConfig = daoConfigMap.get(CmfSleepStageSampleDao.class).m1098clone();
        this.cmfSleepStageSampleDaoConfig.initIdentityScope(type);
        this.cmfHeartRateSampleDaoConfig = daoConfigMap.get(CmfHeartRateSampleDao.class).m1098clone();
        this.cmfHeartRateSampleDaoConfig.initIdentityScope(type);
        this.cmfWorkoutGpsSampleDaoConfig = daoConfigMap.get(CmfWorkoutGpsSampleDao.class).m1098clone();
        this.cmfWorkoutGpsSampleDaoConfig.initIdentityScope(type);
        this.pebbleHealthActivitySampleDaoConfig = daoConfigMap.get(PebbleHealthActivitySampleDao.class).m1098clone();
        this.pebbleHealthActivitySampleDaoConfig.initIdentityScope(type);
        this.pebbleHealthActivityOverlayDaoConfig = daoConfigMap.get(PebbleHealthActivityOverlayDao.class).m1098clone();
        this.pebbleHealthActivityOverlayDaoConfig.initIdentityScope(type);
        this.pebbleMisfitSampleDaoConfig = daoConfigMap.get(PebbleMisfitSampleDao.class).m1098clone();
        this.pebbleMisfitSampleDaoConfig.initIdentityScope(type);
        this.pebbleMorpheuzSampleDaoConfig = daoConfigMap.get(PebbleMorpheuzSampleDao.class).m1098clone();
        this.pebbleMorpheuzSampleDaoConfig.initIdentityScope(type);
        this.hPlusHealthActivityOverlayDaoConfig = daoConfigMap.get(HPlusHealthActivityOverlayDao.class).m1098clone();
        this.hPlusHealthActivityOverlayDaoConfig.initIdentityScope(type);
        this.hPlusHealthActivitySampleDaoConfig = daoConfigMap.get(HPlusHealthActivitySampleDao.class).m1098clone();
        this.hPlusHealthActivitySampleDaoConfig.initIdentityScope(type);
        this.no1F1ActivitySampleDaoConfig = daoConfigMap.get(No1F1ActivitySampleDao.class).m1098clone();
        this.no1F1ActivitySampleDaoConfig.initIdentityScope(type);
        this.xWatchActivitySampleDaoConfig = daoConfigMap.get(XWatchActivitySampleDao.class).m1098clone();
        this.xWatchActivitySampleDaoConfig.initIdentityScope(type);
        this.zeTimeActivitySampleDaoConfig = daoConfigMap.get(ZeTimeActivitySampleDao.class).m1098clone();
        this.zeTimeActivitySampleDaoConfig.initIdentityScope(type);
        this.iD115ActivitySampleDaoConfig = daoConfigMap.get(ID115ActivitySampleDao.class).m1098clone();
        this.iD115ActivitySampleDaoConfig.initIdentityScope(type);
        this.jYouActivitySampleDaoConfig = daoConfigMap.get(JYouActivitySampleDao.class).m1098clone();
        this.jYouActivitySampleDaoConfig.initIdentityScope(type);
        this.watchXPlusActivitySampleDaoConfig = daoConfigMap.get(WatchXPlusActivitySampleDao.class).m1098clone();
        this.watchXPlusActivitySampleDaoConfig.initIdentityScope(type);
        this.watchXPlusHealthActivityOverlayDaoConfig = daoConfigMap.get(WatchXPlusHealthActivityOverlayDao.class).m1098clone();
        this.watchXPlusHealthActivityOverlayDaoConfig.initIdentityScope(type);
        this.tLW64ActivitySampleDaoConfig = daoConfigMap.get(TLW64ActivitySampleDao.class).m1098clone();
        this.tLW64ActivitySampleDaoConfig.initIdentityScope(type);
        this.lefunActivitySampleDaoConfig = daoConfigMap.get(LefunActivitySampleDao.class).m1098clone();
        this.lefunActivitySampleDaoConfig.initIdentityScope(type);
        this.lefunBiometricSampleDaoConfig = daoConfigMap.get(LefunBiometricSampleDao.class).m1098clone();
        this.lefunBiometricSampleDaoConfig.initIdentityScope(type);
        this.lefunSleepSampleDaoConfig = daoConfigMap.get(LefunSleepSampleDao.class).m1098clone();
        this.lefunSleepSampleDaoConfig.initIdentityScope(type);
        this.sonySWR12SampleDaoConfig = daoConfigMap.get(SonySWR12SampleDao.class).m1098clone();
        this.sonySWR12SampleDaoConfig.initIdentityScope(type);
        this.bangleJSActivitySampleDaoConfig = daoConfigMap.get(BangleJSActivitySampleDao.class).m1098clone();
        this.bangleJSActivitySampleDaoConfig.initIdentityScope(type);
        this.casioGBX100ActivitySampleDaoConfig = daoConfigMap.get(CasioGBX100ActivitySampleDao.class).m1098clone();
        this.casioGBX100ActivitySampleDaoConfig.initIdentityScope(type);
        this.fitProActivitySampleDaoConfig = daoConfigMap.get(FitProActivitySampleDao.class).m1098clone();
        this.fitProActivitySampleDaoConfig.initIdentityScope(type);
        this.pineTimeActivitySampleDaoConfig = daoConfigMap.get(PineTimeActivitySampleDao.class).m1098clone();
        this.pineTimeActivitySampleDaoConfig.initIdentityScope(type);
        this.withingsSteelHRActivitySampleDaoConfig = daoConfigMap.get(WithingsSteelHRActivitySampleDao.class).m1098clone();
        this.withingsSteelHRActivitySampleDaoConfig.initIdentityScope(type);
        this.hybridHRActivitySampleDaoConfig = daoConfigMap.get(HybridHRActivitySampleDao.class).m1098clone();
        this.hybridHRActivitySampleDaoConfig.initIdentityScope(type);
        this.vivomoveHrActivitySampleDaoConfig = daoConfigMap.get(VivomoveHrActivitySampleDao.class).m1098clone();
        this.vivomoveHrActivitySampleDaoConfig.initIdentityScope(type);
        this.garminFitFileDaoConfig = daoConfigMap.get(GarminFitFileDao.class).m1098clone();
        this.garminFitFileDaoConfig.initIdentityScope(type);
        this.garminActivitySampleDaoConfig = daoConfigMap.get(GarminActivitySampleDao.class).m1098clone();
        this.garminActivitySampleDaoConfig.initIdentityScope(type);
        this.garminStressSampleDaoConfig = daoConfigMap.get(GarminStressSampleDao.class).m1098clone();
        this.garminStressSampleDaoConfig.initIdentityScope(type);
        this.garminBodyEnergySampleDaoConfig = daoConfigMap.get(GarminBodyEnergySampleDao.class).m1098clone();
        this.garminBodyEnergySampleDaoConfig.initIdentityScope(type);
        this.garminSpo2SampleDaoConfig = daoConfigMap.get(GarminSpo2SampleDao.class).m1098clone();
        this.garminSpo2SampleDaoConfig.initIdentityScope(type);
        this.garminSleepStageSampleDaoConfig = daoConfigMap.get(GarminSleepStageSampleDao.class).m1098clone();
        this.garminSleepStageSampleDaoConfig.initIdentityScope(type);
        this.garminEventSampleDaoConfig = daoConfigMap.get(GarminEventSampleDao.class).m1098clone();
        this.garminEventSampleDaoConfig.initIdentityScope(type);
        this.garminHrvSummarySampleDaoConfig = daoConfigMap.get(GarminHrvSummarySampleDao.class).m1098clone();
        this.garminHrvSummarySampleDaoConfig.initIdentityScope(type);
        this.garminHrvValueSampleDaoConfig = daoConfigMap.get(GarminHrvValueSampleDao.class).m1098clone();
        this.garminHrvValueSampleDaoConfig.initIdentityScope(type);
        this.garminRespiratoryRateSampleDaoConfig = daoConfigMap.get(GarminRespiratoryRateSampleDao.class).m1098clone();
        this.garminRespiratoryRateSampleDaoConfig.initIdentityScope(type);
        this.garminHeartRateRestingSampleDaoConfig = daoConfigMap.get(GarminHeartRateRestingSampleDao.class).m1098clone();
        this.garminHeartRateRestingSampleDaoConfig.initIdentityScope(type);
        this.pendingFileDaoConfig = daoConfigMap.get(PendingFileDao.class).m1098clone();
        this.pendingFileDaoConfig.initIdentityScope(type);
        this.wena3EnergySampleDaoConfig = daoConfigMap.get(Wena3EnergySampleDao.class).m1098clone();
        this.wena3EnergySampleDaoConfig.initIdentityScope(type);
        this.wena3BehaviorSampleDaoConfig = daoConfigMap.get(Wena3BehaviorSampleDao.class).m1098clone();
        this.wena3BehaviorSampleDaoConfig.initIdentityScope(type);
        this.wena3CaloriesSampleDaoConfig = daoConfigMap.get(Wena3CaloriesSampleDao.class).m1098clone();
        this.wena3CaloriesSampleDaoConfig.initIdentityScope(type);
        this.wena3ActivitySampleDaoConfig = daoConfigMap.get(Wena3ActivitySampleDao.class).m1098clone();
        this.wena3ActivitySampleDaoConfig.initIdentityScope(type);
        this.wena3HeartRateSampleDaoConfig = daoConfigMap.get(Wena3HeartRateSampleDao.class).m1098clone();
        this.wena3HeartRateSampleDaoConfig.initIdentityScope(type);
        this.wena3Vo2SampleDaoConfig = daoConfigMap.get(Wena3Vo2SampleDao.class).m1098clone();
        this.wena3Vo2SampleDaoConfig.initIdentityScope(type);
        this.wena3StressSampleDaoConfig = daoConfigMap.get(Wena3StressSampleDao.class).m1098clone();
        this.wena3StressSampleDaoConfig.initIdentityScope(type);
        this.femometerVinca2TemperatureSampleDaoConfig = daoConfigMap.get(FemometerVinca2TemperatureSampleDao.class).m1098clone();
        this.femometerVinca2TemperatureSampleDaoConfig.initIdentityScope(type);
        this.miScaleWeightSampleDaoConfig = daoConfigMap.get(MiScaleWeightSampleDao.class).m1098clone();
        this.miScaleWeightSampleDaoConfig.initIdentityScope(type);
        this.colmiActivitySampleDaoConfig = daoConfigMap.get(ColmiActivitySampleDao.class).m1098clone();
        this.colmiActivitySampleDaoConfig.initIdentityScope(type);
        this.colmiHeartRateSampleDaoConfig = daoConfigMap.get(ColmiHeartRateSampleDao.class).m1098clone();
        this.colmiHeartRateSampleDaoConfig.initIdentityScope(type);
        this.colmiSpo2SampleDaoConfig = daoConfigMap.get(ColmiSpo2SampleDao.class).m1098clone();
        this.colmiSpo2SampleDaoConfig.initIdentityScope(type);
        this.colmiStressSampleDaoConfig = daoConfigMap.get(ColmiStressSampleDao.class).m1098clone();
        this.colmiStressSampleDaoConfig.initIdentityScope(type);
        this.colmiSleepSessionSampleDaoConfig = daoConfigMap.get(ColmiSleepSessionSampleDao.class).m1098clone();
        this.colmiSleepSessionSampleDaoConfig.initIdentityScope(type);
        this.colmiSleepStageSampleDaoConfig = daoConfigMap.get(ColmiSleepStageSampleDao.class).m1098clone();
        this.colmiSleepStageSampleDaoConfig.initIdentityScope(type);
        this.colmiHrvValueSampleDaoConfig = daoConfigMap.get(ColmiHrvValueSampleDao.class).m1098clone();
        this.colmiHrvValueSampleDaoConfig.initIdentityScope(type);
        this.colmiHrvSummarySampleDaoConfig = daoConfigMap.get(ColmiHrvSummarySampleDao.class).m1098clone();
        this.colmiHrvSummarySampleDaoConfig.initIdentityScope(type);
        this.huaweiActivitySampleDaoConfig = daoConfigMap.get(HuaweiActivitySampleDao.class).m1098clone();
        this.huaweiActivitySampleDaoConfig.initIdentityScope(type);
        this.huaweiWorkoutSummarySampleDaoConfig = daoConfigMap.get(HuaweiWorkoutSummarySampleDao.class).m1098clone();
        this.huaweiWorkoutSummarySampleDaoConfig.initIdentityScope(type);
        this.huaweiWorkoutDataSampleDaoConfig = daoConfigMap.get(HuaweiWorkoutDataSampleDao.class).m1098clone();
        this.huaweiWorkoutDataSampleDaoConfig.initIdentityScope(type);
        this.huaweiWorkoutPaceSampleDaoConfig = daoConfigMap.get(HuaweiWorkoutPaceSampleDao.class).m1098clone();
        this.huaweiWorkoutPaceSampleDaoConfig.initIdentityScope(type);
        this.calendarSyncStateDaoConfig = daoConfigMap.get(CalendarSyncStateDao.class).m1098clone();
        this.calendarSyncStateDaoConfig.initIdentityScope(type);
        this.alarmDaoConfig = daoConfigMap.get(AlarmDao.class).m1098clone();
        this.alarmDaoConfig.initIdentityScope(type);
        this.reminderDaoConfig = daoConfigMap.get(ReminderDao.class).m1098clone();
        this.reminderDaoConfig.initIdentityScope(type);
        this.worldClockDaoConfig = daoConfigMap.get(WorldClockDao.class).m1098clone();
        this.worldClockDaoConfig.initIdentityScope(type);
        this.contactDaoConfig = daoConfigMap.get(ContactDao.class).m1098clone();
        this.contactDaoConfig.initIdentityScope(type);
        this.appSpecificNotificationSettingDaoConfig = daoConfigMap.get(AppSpecificNotificationSettingDao.class).m1098clone();
        this.appSpecificNotificationSettingDaoConfig.initIdentityScope(type);
        this.cyclingSampleDaoConfig = daoConfigMap.get(CyclingSampleDao.class).m1098clone();
        this.cyclingSampleDaoConfig.initIdentityScope(type);
        this.notificationFilterDaoConfig = daoConfigMap.get(NotificationFilterDao.class).m1098clone();
        this.notificationFilterDaoConfig.initIdentityScope(type);
        this.notificationFilterEntryDaoConfig = daoConfigMap.get(NotificationFilterEntryDao.class).m1098clone();
        this.notificationFilterEntryDaoConfig.initIdentityScope(type);
        this.baseActivitySummaryDaoConfig = daoConfigMap.get(BaseActivitySummaryDao.class).m1098clone();
        this.baseActivitySummaryDaoConfig.initIdentityScope(type);
        this.batteryLevelDaoConfig = daoConfigMap.get(BatteryLevelDao.class).m1098clone();
        this.batteryLevelDaoConfig.initIdentityScope(type);
        this.userAttributesDao = new UserAttributesDao(this.userAttributesDaoConfig, this);
        this.userDao = new UserDao(this.userDaoConfig, this);
        this.deviceAttributesDao = new DeviceAttributesDao(this.deviceAttributesDaoConfig, this);
        this.deviceDao = new DeviceDao(this.deviceDaoConfig, this);
        this.tagDao = new TagDao(this.tagDaoConfig, this);
        this.activityDescriptionDao = new ActivityDescriptionDao(this.activityDescriptionDaoConfig, this);
        this.activityDescTagLinkDao = new ActivityDescTagLinkDao(this.activityDescTagLinkDaoConfig, this);
        this.makibesHR3ActivitySampleDao = new MakibesHR3ActivitySampleDao(this.makibesHR3ActivitySampleDaoConfig, this);
        this.miBandActivitySampleDao = new MiBandActivitySampleDao(this.miBandActivitySampleDaoConfig, this);
        this.huamiExtendedActivitySampleDao = new HuamiExtendedActivitySampleDao(this.huamiExtendedActivitySampleDaoConfig, this);
        this.huamiStressSampleDao = new HuamiStressSampleDao(this.huamiStressSampleDaoConfig, this);
        this.huamiSpo2SampleDao = new HuamiSpo2SampleDao(this.huamiSpo2SampleDaoConfig, this);
        this.huamiHeartRateManualSampleDao = new HuamiHeartRateManualSampleDao(this.huamiHeartRateManualSampleDaoConfig, this);
        this.huamiHeartRateMaxSampleDao = new HuamiHeartRateMaxSampleDao(this.huamiHeartRateMaxSampleDaoConfig, this);
        this.huamiHeartRateRestingSampleDao = new HuamiHeartRateRestingSampleDao(this.huamiHeartRateRestingSampleDaoConfig, this);
        this.huamiPaiSampleDao = new HuamiPaiSampleDao(this.huamiPaiSampleDaoConfig, this);
        this.huamiSleepRespiratoryRateSampleDao = new HuamiSleepRespiratoryRateSampleDao(this.huamiSleepRespiratoryRateSampleDaoConfig, this);
        this.xiaomiActivitySampleDao = new XiaomiActivitySampleDao(this.xiaomiActivitySampleDaoConfig, this);
        this.xiaomiSleepTimeSampleDao = new XiaomiSleepTimeSampleDao(this.xiaomiSleepTimeSampleDaoConfig, this);
        this.xiaomiSleepStageSampleDao = new XiaomiSleepStageSampleDao(this.xiaomiSleepStageSampleDaoConfig, this);
        this.xiaomiManualSampleDao = new XiaomiManualSampleDao(this.xiaomiManualSampleDaoConfig, this);
        this.xiaomiDailySummarySampleDao = new XiaomiDailySummarySampleDao(this.xiaomiDailySummarySampleDaoConfig, this);
        this.cmfActivitySampleDao = new CmfActivitySampleDao(this.cmfActivitySampleDaoConfig, this);
        this.cmfStressSampleDao = new CmfStressSampleDao(this.cmfStressSampleDaoConfig, this);
        this.cmfSpo2SampleDao = new CmfSpo2SampleDao(this.cmfSpo2SampleDaoConfig, this);
        this.cmfSleepSessionSampleDao = new CmfSleepSessionSampleDao(this.cmfSleepSessionSampleDaoConfig, this);
        this.cmfSleepStageSampleDao = new CmfSleepStageSampleDao(this.cmfSleepStageSampleDaoConfig, this);
        this.cmfHeartRateSampleDao = new CmfHeartRateSampleDao(this.cmfHeartRateSampleDaoConfig, this);
        this.cmfWorkoutGpsSampleDao = new CmfWorkoutGpsSampleDao(this.cmfWorkoutGpsSampleDaoConfig, this);
        this.pebbleHealthActivitySampleDao = new PebbleHealthActivitySampleDao(this.pebbleHealthActivitySampleDaoConfig, this);
        this.pebbleHealthActivityOverlayDao = new PebbleHealthActivityOverlayDao(this.pebbleHealthActivityOverlayDaoConfig, this);
        this.pebbleMisfitSampleDao = new PebbleMisfitSampleDao(this.pebbleMisfitSampleDaoConfig, this);
        this.pebbleMorpheuzSampleDao = new PebbleMorpheuzSampleDao(this.pebbleMorpheuzSampleDaoConfig, this);
        this.hPlusHealthActivityOverlayDao = new HPlusHealthActivityOverlayDao(this.hPlusHealthActivityOverlayDaoConfig, this);
        this.hPlusHealthActivitySampleDao = new HPlusHealthActivitySampleDao(this.hPlusHealthActivitySampleDaoConfig, this);
        this.no1F1ActivitySampleDao = new No1F1ActivitySampleDao(this.no1F1ActivitySampleDaoConfig, this);
        this.xWatchActivitySampleDao = new XWatchActivitySampleDao(this.xWatchActivitySampleDaoConfig, this);
        this.zeTimeActivitySampleDao = new ZeTimeActivitySampleDao(this.zeTimeActivitySampleDaoConfig, this);
        this.iD115ActivitySampleDao = new ID115ActivitySampleDao(this.iD115ActivitySampleDaoConfig, this);
        this.jYouActivitySampleDao = new JYouActivitySampleDao(this.jYouActivitySampleDaoConfig, this);
        this.watchXPlusActivitySampleDao = new WatchXPlusActivitySampleDao(this.watchXPlusActivitySampleDaoConfig, this);
        this.watchXPlusHealthActivityOverlayDao = new WatchXPlusHealthActivityOverlayDao(this.watchXPlusHealthActivityOverlayDaoConfig, this);
        this.tLW64ActivitySampleDao = new TLW64ActivitySampleDao(this.tLW64ActivitySampleDaoConfig, this);
        this.lefunActivitySampleDao = new LefunActivitySampleDao(this.lefunActivitySampleDaoConfig, this);
        this.lefunBiometricSampleDao = new LefunBiometricSampleDao(this.lefunBiometricSampleDaoConfig, this);
        this.lefunSleepSampleDao = new LefunSleepSampleDao(this.lefunSleepSampleDaoConfig, this);
        this.sonySWR12SampleDao = new SonySWR12SampleDao(this.sonySWR12SampleDaoConfig, this);
        this.bangleJSActivitySampleDao = new BangleJSActivitySampleDao(this.bangleJSActivitySampleDaoConfig, this);
        this.casioGBX100ActivitySampleDao = new CasioGBX100ActivitySampleDao(this.casioGBX100ActivitySampleDaoConfig, this);
        this.fitProActivitySampleDao = new FitProActivitySampleDao(this.fitProActivitySampleDaoConfig, this);
        this.pineTimeActivitySampleDao = new PineTimeActivitySampleDao(this.pineTimeActivitySampleDaoConfig, this);
        this.withingsSteelHRActivitySampleDao = new WithingsSteelHRActivitySampleDao(this.withingsSteelHRActivitySampleDaoConfig, this);
        this.hybridHRActivitySampleDao = new HybridHRActivitySampleDao(this.hybridHRActivitySampleDaoConfig, this);
        this.vivomoveHrActivitySampleDao = new VivomoveHrActivitySampleDao(this.vivomoveHrActivitySampleDaoConfig, this);
        this.garminFitFileDao = new GarminFitFileDao(this.garminFitFileDaoConfig, this);
        this.garminActivitySampleDao = new GarminActivitySampleDao(this.garminActivitySampleDaoConfig, this);
        this.garminStressSampleDao = new GarminStressSampleDao(this.garminStressSampleDaoConfig, this);
        this.garminBodyEnergySampleDao = new GarminBodyEnergySampleDao(this.garminBodyEnergySampleDaoConfig, this);
        this.garminSpo2SampleDao = new GarminSpo2SampleDao(this.garminSpo2SampleDaoConfig, this);
        this.garminSleepStageSampleDao = new GarminSleepStageSampleDao(this.garminSleepStageSampleDaoConfig, this);
        this.garminEventSampleDao = new GarminEventSampleDao(this.garminEventSampleDaoConfig, this);
        this.garminHrvSummarySampleDao = new GarminHrvSummarySampleDao(this.garminHrvSummarySampleDaoConfig, this);
        this.garminHrvValueSampleDao = new GarminHrvValueSampleDao(this.garminHrvValueSampleDaoConfig, this);
        this.garminRespiratoryRateSampleDao = new GarminRespiratoryRateSampleDao(this.garminRespiratoryRateSampleDaoConfig, this);
        this.garminHeartRateRestingSampleDao = new GarminHeartRateRestingSampleDao(this.garminHeartRateRestingSampleDaoConfig, this);
        this.pendingFileDao = new PendingFileDao(this.pendingFileDaoConfig, this);
        this.wena3EnergySampleDao = new Wena3EnergySampleDao(this.wena3EnergySampleDaoConfig, this);
        this.wena3BehaviorSampleDao = new Wena3BehaviorSampleDao(this.wena3BehaviorSampleDaoConfig, this);
        this.wena3CaloriesSampleDao = new Wena3CaloriesSampleDao(this.wena3CaloriesSampleDaoConfig, this);
        this.wena3ActivitySampleDao = new Wena3ActivitySampleDao(this.wena3ActivitySampleDaoConfig, this);
        this.wena3HeartRateSampleDao = new Wena3HeartRateSampleDao(this.wena3HeartRateSampleDaoConfig, this);
        this.wena3Vo2SampleDao = new Wena3Vo2SampleDao(this.wena3Vo2SampleDaoConfig, this);
        this.wena3StressSampleDao = new Wena3StressSampleDao(this.wena3StressSampleDaoConfig, this);
        this.femometerVinca2TemperatureSampleDao = new FemometerVinca2TemperatureSampleDao(this.femometerVinca2TemperatureSampleDaoConfig, this);
        this.miScaleWeightSampleDao = new MiScaleWeightSampleDao(this.miScaleWeightSampleDaoConfig, this);
        this.colmiActivitySampleDao = new ColmiActivitySampleDao(this.colmiActivitySampleDaoConfig, this);
        this.colmiHeartRateSampleDao = new ColmiHeartRateSampleDao(this.colmiHeartRateSampleDaoConfig, this);
        this.colmiSpo2SampleDao = new ColmiSpo2SampleDao(this.colmiSpo2SampleDaoConfig, this);
        this.colmiStressSampleDao = new ColmiStressSampleDao(this.colmiStressSampleDaoConfig, this);
        this.colmiSleepSessionSampleDao = new ColmiSleepSessionSampleDao(this.colmiSleepSessionSampleDaoConfig, this);
        this.colmiSleepStageSampleDao = new ColmiSleepStageSampleDao(this.colmiSleepStageSampleDaoConfig, this);
        this.colmiHrvValueSampleDao = new ColmiHrvValueSampleDao(this.colmiHrvValueSampleDaoConfig, this);
        this.colmiHrvSummarySampleDao = new ColmiHrvSummarySampleDao(this.colmiHrvSummarySampleDaoConfig, this);
        this.huaweiActivitySampleDao = new HuaweiActivitySampleDao(this.huaweiActivitySampleDaoConfig, this);
        this.huaweiWorkoutSummarySampleDao = new HuaweiWorkoutSummarySampleDao(this.huaweiWorkoutSummarySampleDaoConfig, this);
        this.huaweiWorkoutDataSampleDao = new HuaweiWorkoutDataSampleDao(this.huaweiWorkoutDataSampleDaoConfig, this);
        this.huaweiWorkoutPaceSampleDao = new HuaweiWorkoutPaceSampleDao(this.huaweiWorkoutPaceSampleDaoConfig, this);
        this.calendarSyncStateDao = new CalendarSyncStateDao(this.calendarSyncStateDaoConfig, this);
        this.alarmDao = new AlarmDao(this.alarmDaoConfig, this);
        this.reminderDao = new ReminderDao(this.reminderDaoConfig, this);
        this.worldClockDao = new WorldClockDao(this.worldClockDaoConfig, this);
        this.contactDao = new ContactDao(this.contactDaoConfig, this);
        this.appSpecificNotificationSettingDao = new AppSpecificNotificationSettingDao(this.appSpecificNotificationSettingDaoConfig, this);
        this.cyclingSampleDao = new CyclingSampleDao(this.cyclingSampleDaoConfig, this);
        this.notificationFilterDao = new NotificationFilterDao(this.notificationFilterDaoConfig, this);
        this.notificationFilterEntryDao = new NotificationFilterEntryDao(this.notificationFilterEntryDaoConfig, this);
        this.baseActivitySummaryDao = new BaseActivitySummaryDao(this.baseActivitySummaryDaoConfig, this);
        this.batteryLevelDao = new BatteryLevelDao(this.batteryLevelDaoConfig, this);
        registerDao(UserAttributes.class, this.userAttributesDao);
        registerDao(User.class, this.userDao);
        registerDao(DeviceAttributes.class, this.deviceAttributesDao);
        registerDao(Device.class, this.deviceDao);
        registerDao(Tag.class, this.tagDao);
        registerDao(ActivityDescription.class, this.activityDescriptionDao);
        registerDao(ActivityDescTagLink.class, this.activityDescTagLinkDao);
        registerDao(MakibesHR3ActivitySample.class, this.makibesHR3ActivitySampleDao);
        registerDao(MiBandActivitySample.class, this.miBandActivitySampleDao);
        registerDao(HuamiExtendedActivitySample.class, this.huamiExtendedActivitySampleDao);
        registerDao(HuamiStressSample.class, this.huamiStressSampleDao);
        registerDao(HuamiSpo2Sample.class, this.huamiSpo2SampleDao);
        registerDao(HuamiHeartRateManualSample.class, this.huamiHeartRateManualSampleDao);
        registerDao(HuamiHeartRateMaxSample.class, this.huamiHeartRateMaxSampleDao);
        registerDao(HuamiHeartRateRestingSample.class, this.huamiHeartRateRestingSampleDao);
        registerDao(HuamiPaiSample.class, this.huamiPaiSampleDao);
        registerDao(HuamiSleepRespiratoryRateSample.class, this.huamiSleepRespiratoryRateSampleDao);
        registerDao(XiaomiActivitySample.class, this.xiaomiActivitySampleDao);
        registerDao(XiaomiSleepTimeSample.class, this.xiaomiSleepTimeSampleDao);
        registerDao(XiaomiSleepStageSample.class, this.xiaomiSleepStageSampleDao);
        registerDao(XiaomiManualSample.class, this.xiaomiManualSampleDao);
        registerDao(XiaomiDailySummarySample.class, this.xiaomiDailySummarySampleDao);
        registerDao(CmfActivitySample.class, this.cmfActivitySampleDao);
        registerDao(CmfStressSample.class, this.cmfStressSampleDao);
        registerDao(CmfSpo2Sample.class, this.cmfSpo2SampleDao);
        registerDao(CmfSleepSessionSample.class, this.cmfSleepSessionSampleDao);
        registerDao(CmfSleepStageSample.class, this.cmfSleepStageSampleDao);
        registerDao(CmfHeartRateSample.class, this.cmfHeartRateSampleDao);
        registerDao(CmfWorkoutGpsSample.class, this.cmfWorkoutGpsSampleDao);
        registerDao(PebbleHealthActivitySample.class, this.pebbleHealthActivitySampleDao);
        registerDao(PebbleHealthActivityOverlay.class, this.pebbleHealthActivityOverlayDao);
        registerDao(PebbleMisfitSample.class, this.pebbleMisfitSampleDao);
        registerDao(PebbleMorpheuzSample.class, this.pebbleMorpheuzSampleDao);
        registerDao(HPlusHealthActivityOverlay.class, this.hPlusHealthActivityOverlayDao);
        registerDao(HPlusHealthActivitySample.class, this.hPlusHealthActivitySampleDao);
        registerDao(No1F1ActivitySample.class, this.no1F1ActivitySampleDao);
        registerDao(XWatchActivitySample.class, this.xWatchActivitySampleDao);
        registerDao(ZeTimeActivitySample.class, this.zeTimeActivitySampleDao);
        registerDao(ID115ActivitySample.class, this.iD115ActivitySampleDao);
        registerDao(JYouActivitySample.class, this.jYouActivitySampleDao);
        registerDao(WatchXPlusActivitySample.class, this.watchXPlusActivitySampleDao);
        registerDao(WatchXPlusHealthActivityOverlay.class, this.watchXPlusHealthActivityOverlayDao);
        registerDao(TLW64ActivitySample.class, this.tLW64ActivitySampleDao);
        registerDao(LefunActivitySample.class, this.lefunActivitySampleDao);
        registerDao(LefunBiometricSample.class, this.lefunBiometricSampleDao);
        registerDao(LefunSleepSample.class, this.lefunSleepSampleDao);
        registerDao(SonySWR12Sample.class, this.sonySWR12SampleDao);
        registerDao(BangleJSActivitySample.class, this.bangleJSActivitySampleDao);
        registerDao(CasioGBX100ActivitySample.class, this.casioGBX100ActivitySampleDao);
        registerDao(FitProActivitySample.class, this.fitProActivitySampleDao);
        registerDao(PineTimeActivitySample.class, this.pineTimeActivitySampleDao);
        registerDao(WithingsSteelHRActivitySample.class, this.withingsSteelHRActivitySampleDao);
        registerDao(HybridHRActivitySample.class, this.hybridHRActivitySampleDao);
        registerDao(VivomoveHrActivitySample.class, this.vivomoveHrActivitySampleDao);
        registerDao(GarminFitFile.class, this.garminFitFileDao);
        registerDao(GarminActivitySample.class, this.garminActivitySampleDao);
        registerDao(GarminStressSample.class, this.garminStressSampleDao);
        registerDao(GarminBodyEnergySample.class, this.garminBodyEnergySampleDao);
        registerDao(GarminSpo2Sample.class, this.garminSpo2SampleDao);
        registerDao(GarminSleepStageSample.class, this.garminSleepStageSampleDao);
        registerDao(GarminEventSample.class, this.garminEventSampleDao);
        registerDao(GarminHrvSummarySample.class, this.garminHrvSummarySampleDao);
        registerDao(GarminHrvValueSample.class, this.garminHrvValueSampleDao);
        registerDao(GarminRespiratoryRateSample.class, this.garminRespiratoryRateSampleDao);
        registerDao(GarminHeartRateRestingSample.class, this.garminHeartRateRestingSampleDao);
        registerDao(PendingFile.class, this.pendingFileDao);
        registerDao(Wena3EnergySample.class, this.wena3EnergySampleDao);
        registerDao(Wena3BehaviorSample.class, this.wena3BehaviorSampleDao);
        registerDao(Wena3CaloriesSample.class, this.wena3CaloriesSampleDao);
        registerDao(Wena3ActivitySample.class, this.wena3ActivitySampleDao);
        registerDao(Wena3HeartRateSample.class, this.wena3HeartRateSampleDao);
        registerDao(Wena3Vo2Sample.class, this.wena3Vo2SampleDao);
        registerDao(Wena3StressSample.class, this.wena3StressSampleDao);
        registerDao(FemometerVinca2TemperatureSample.class, this.femometerVinca2TemperatureSampleDao);
        registerDao(MiScaleWeightSample.class, this.miScaleWeightSampleDao);
        registerDao(ColmiActivitySample.class, this.colmiActivitySampleDao);
        registerDao(ColmiHeartRateSample.class, this.colmiHeartRateSampleDao);
        registerDao(ColmiSpo2Sample.class, this.colmiSpo2SampleDao);
        registerDao(ColmiStressSample.class, this.colmiStressSampleDao);
        registerDao(ColmiSleepSessionSample.class, this.colmiSleepSessionSampleDao);
        registerDao(ColmiSleepStageSample.class, this.colmiSleepStageSampleDao);
        registerDao(ColmiHrvValueSample.class, this.colmiHrvValueSampleDao);
        registerDao(ColmiHrvSummarySample.class, this.colmiHrvSummarySampleDao);
        registerDao(HuaweiActivitySample.class, this.huaweiActivitySampleDao);
        registerDao(HuaweiWorkoutSummarySample.class, this.huaweiWorkoutSummarySampleDao);
        registerDao(HuaweiWorkoutDataSample.class, this.huaweiWorkoutDataSampleDao);
        registerDao(HuaweiWorkoutPaceSample.class, this.huaweiWorkoutPaceSampleDao);
        registerDao(CalendarSyncState.class, this.calendarSyncStateDao);
        registerDao(Alarm.class, this.alarmDao);
        registerDao(Reminder.class, this.reminderDao);
        registerDao(WorldClock.class, this.worldClockDao);
        registerDao(Contact.class, this.contactDao);
        registerDao(AppSpecificNotificationSetting.class, this.appSpecificNotificationSettingDao);
        registerDao(CyclingSample.class, this.cyclingSampleDao);
        registerDao(NotificationFilter.class, this.notificationFilterDao);
        registerDao(NotificationFilterEntry.class, this.notificationFilterEntryDao);
        registerDao(BaseActivitySummary.class, this.baseActivitySummaryDao);
        registerDao(BatteryLevel.class, this.batteryLevelDao);
    }

    public void clear() {
        this.userAttributesDaoConfig.getIdentityScope().clear();
        this.userDaoConfig.getIdentityScope().clear();
        this.deviceAttributesDaoConfig.getIdentityScope().clear();
        this.deviceDaoConfig.getIdentityScope().clear();
        this.tagDaoConfig.getIdentityScope().clear();
        this.activityDescriptionDaoConfig.getIdentityScope().clear();
        this.activityDescTagLinkDaoConfig.getIdentityScope().clear();
        this.makibesHR3ActivitySampleDaoConfig.getIdentityScope().clear();
        this.miBandActivitySampleDaoConfig.getIdentityScope().clear();
        this.huamiExtendedActivitySampleDaoConfig.getIdentityScope().clear();
        this.huamiStressSampleDaoConfig.getIdentityScope().clear();
        this.huamiSpo2SampleDaoConfig.getIdentityScope().clear();
        this.huamiHeartRateManualSampleDaoConfig.getIdentityScope().clear();
        this.huamiHeartRateMaxSampleDaoConfig.getIdentityScope().clear();
        this.huamiHeartRateRestingSampleDaoConfig.getIdentityScope().clear();
        this.huamiPaiSampleDaoConfig.getIdentityScope().clear();
        this.huamiSleepRespiratoryRateSampleDaoConfig.getIdentityScope().clear();
        this.xiaomiActivitySampleDaoConfig.getIdentityScope().clear();
        this.xiaomiSleepTimeSampleDaoConfig.getIdentityScope().clear();
        this.xiaomiSleepStageSampleDaoConfig.getIdentityScope().clear();
        this.xiaomiManualSampleDaoConfig.getIdentityScope().clear();
        this.xiaomiDailySummarySampleDaoConfig.getIdentityScope().clear();
        this.cmfActivitySampleDaoConfig.getIdentityScope().clear();
        this.cmfStressSampleDaoConfig.getIdentityScope().clear();
        this.cmfSpo2SampleDaoConfig.getIdentityScope().clear();
        this.cmfSleepSessionSampleDaoConfig.getIdentityScope().clear();
        this.cmfSleepStageSampleDaoConfig.getIdentityScope().clear();
        this.cmfHeartRateSampleDaoConfig.getIdentityScope().clear();
        this.cmfWorkoutGpsSampleDaoConfig.getIdentityScope().clear();
        this.pebbleHealthActivitySampleDaoConfig.getIdentityScope().clear();
        this.pebbleHealthActivityOverlayDaoConfig.getIdentityScope().clear();
        this.pebbleMisfitSampleDaoConfig.getIdentityScope().clear();
        this.pebbleMorpheuzSampleDaoConfig.getIdentityScope().clear();
        this.hPlusHealthActivityOverlayDaoConfig.getIdentityScope().clear();
        this.hPlusHealthActivitySampleDaoConfig.getIdentityScope().clear();
        this.no1F1ActivitySampleDaoConfig.getIdentityScope().clear();
        this.xWatchActivitySampleDaoConfig.getIdentityScope().clear();
        this.zeTimeActivitySampleDaoConfig.getIdentityScope().clear();
        this.iD115ActivitySampleDaoConfig.getIdentityScope().clear();
        this.jYouActivitySampleDaoConfig.getIdentityScope().clear();
        this.watchXPlusActivitySampleDaoConfig.getIdentityScope().clear();
        this.watchXPlusHealthActivityOverlayDaoConfig.getIdentityScope().clear();
        this.tLW64ActivitySampleDaoConfig.getIdentityScope().clear();
        this.lefunActivitySampleDaoConfig.getIdentityScope().clear();
        this.lefunBiometricSampleDaoConfig.getIdentityScope().clear();
        this.lefunSleepSampleDaoConfig.getIdentityScope().clear();
        this.sonySWR12SampleDaoConfig.getIdentityScope().clear();
        this.bangleJSActivitySampleDaoConfig.getIdentityScope().clear();
        this.casioGBX100ActivitySampleDaoConfig.getIdentityScope().clear();
        this.fitProActivitySampleDaoConfig.getIdentityScope().clear();
        this.pineTimeActivitySampleDaoConfig.getIdentityScope().clear();
        this.withingsSteelHRActivitySampleDaoConfig.getIdentityScope().clear();
        this.hybridHRActivitySampleDaoConfig.getIdentityScope().clear();
        this.vivomoveHrActivitySampleDaoConfig.getIdentityScope().clear();
        this.garminFitFileDaoConfig.getIdentityScope().clear();
        this.garminActivitySampleDaoConfig.getIdentityScope().clear();
        this.garminStressSampleDaoConfig.getIdentityScope().clear();
        this.garminBodyEnergySampleDaoConfig.getIdentityScope().clear();
        this.garminSpo2SampleDaoConfig.getIdentityScope().clear();
        this.garminSleepStageSampleDaoConfig.getIdentityScope().clear();
        this.garminEventSampleDaoConfig.getIdentityScope().clear();
        this.garminHrvSummarySampleDaoConfig.getIdentityScope().clear();
        this.garminHrvValueSampleDaoConfig.getIdentityScope().clear();
        this.garminRespiratoryRateSampleDaoConfig.getIdentityScope().clear();
        this.garminHeartRateRestingSampleDaoConfig.getIdentityScope().clear();
        this.pendingFileDaoConfig.getIdentityScope().clear();
        this.wena3EnergySampleDaoConfig.getIdentityScope().clear();
        this.wena3BehaviorSampleDaoConfig.getIdentityScope().clear();
        this.wena3CaloriesSampleDaoConfig.getIdentityScope().clear();
        this.wena3ActivitySampleDaoConfig.getIdentityScope().clear();
        this.wena3HeartRateSampleDaoConfig.getIdentityScope().clear();
        this.wena3Vo2SampleDaoConfig.getIdentityScope().clear();
        this.wena3StressSampleDaoConfig.getIdentityScope().clear();
        this.femometerVinca2TemperatureSampleDaoConfig.getIdentityScope().clear();
        this.miScaleWeightSampleDaoConfig.getIdentityScope().clear();
        this.colmiActivitySampleDaoConfig.getIdentityScope().clear();
        this.colmiHeartRateSampleDaoConfig.getIdentityScope().clear();
        this.colmiSpo2SampleDaoConfig.getIdentityScope().clear();
        this.colmiStressSampleDaoConfig.getIdentityScope().clear();
        this.colmiSleepSessionSampleDaoConfig.getIdentityScope().clear();
        this.colmiSleepStageSampleDaoConfig.getIdentityScope().clear();
        this.colmiHrvValueSampleDaoConfig.getIdentityScope().clear();
        this.colmiHrvSummarySampleDaoConfig.getIdentityScope().clear();
        this.huaweiActivitySampleDaoConfig.getIdentityScope().clear();
        this.huaweiWorkoutSummarySampleDaoConfig.getIdentityScope().clear();
        this.huaweiWorkoutDataSampleDaoConfig.getIdentityScope().clear();
        this.huaweiWorkoutPaceSampleDaoConfig.getIdentityScope().clear();
        this.calendarSyncStateDaoConfig.getIdentityScope().clear();
        this.alarmDaoConfig.getIdentityScope().clear();
        this.reminderDaoConfig.getIdentityScope().clear();
        this.worldClockDaoConfig.getIdentityScope().clear();
        this.contactDaoConfig.getIdentityScope().clear();
        this.appSpecificNotificationSettingDaoConfig.getIdentityScope().clear();
        this.cyclingSampleDaoConfig.getIdentityScope().clear();
        this.notificationFilterDaoConfig.getIdentityScope().clear();
        this.notificationFilterEntryDaoConfig.getIdentityScope().clear();
        this.baseActivitySummaryDaoConfig.getIdentityScope().clear();
        this.batteryLevelDaoConfig.getIdentityScope().clear();
    }

    public UserAttributesDao getUserAttributesDao() {
        return this.userAttributesDao;
    }

    public UserDao getUserDao() {
        return this.userDao;
    }

    public DeviceAttributesDao getDeviceAttributesDao() {
        return this.deviceAttributesDao;
    }

    public DeviceDao getDeviceDao() {
        return this.deviceDao;
    }

    public TagDao getTagDao() {
        return this.tagDao;
    }

    public ActivityDescriptionDao getActivityDescriptionDao() {
        return this.activityDescriptionDao;
    }

    public ActivityDescTagLinkDao getActivityDescTagLinkDao() {
        return this.activityDescTagLinkDao;
    }

    public MakibesHR3ActivitySampleDao getMakibesHR3ActivitySampleDao() {
        return this.makibesHR3ActivitySampleDao;
    }

    public MiBandActivitySampleDao getMiBandActivitySampleDao() {
        return this.miBandActivitySampleDao;
    }

    public HuamiExtendedActivitySampleDao getHuamiExtendedActivitySampleDao() {
        return this.huamiExtendedActivitySampleDao;
    }

    public HuamiStressSampleDao getHuamiStressSampleDao() {
        return this.huamiStressSampleDao;
    }

    public HuamiSpo2SampleDao getHuamiSpo2SampleDao() {
        return this.huamiSpo2SampleDao;
    }

    public HuamiHeartRateManualSampleDao getHuamiHeartRateManualSampleDao() {
        return this.huamiHeartRateManualSampleDao;
    }

    public HuamiHeartRateMaxSampleDao getHuamiHeartRateMaxSampleDao() {
        return this.huamiHeartRateMaxSampleDao;
    }

    public HuamiHeartRateRestingSampleDao getHuamiHeartRateRestingSampleDao() {
        return this.huamiHeartRateRestingSampleDao;
    }

    public HuamiPaiSampleDao getHuamiPaiSampleDao() {
        return this.huamiPaiSampleDao;
    }

    public HuamiSleepRespiratoryRateSampleDao getHuamiSleepRespiratoryRateSampleDao() {
        return this.huamiSleepRespiratoryRateSampleDao;
    }

    public XiaomiActivitySampleDao getXiaomiActivitySampleDao() {
        return this.xiaomiActivitySampleDao;
    }

    public XiaomiSleepTimeSampleDao getXiaomiSleepTimeSampleDao() {
        return this.xiaomiSleepTimeSampleDao;
    }

    public XiaomiSleepStageSampleDao getXiaomiSleepStageSampleDao() {
        return this.xiaomiSleepStageSampleDao;
    }

    public XiaomiManualSampleDao getXiaomiManualSampleDao() {
        return this.xiaomiManualSampleDao;
    }

    public XiaomiDailySummarySampleDao getXiaomiDailySummarySampleDao() {
        return this.xiaomiDailySummarySampleDao;
    }

    public CmfActivitySampleDao getCmfActivitySampleDao() {
        return this.cmfActivitySampleDao;
    }

    public CmfStressSampleDao getCmfStressSampleDao() {
        return this.cmfStressSampleDao;
    }

    public CmfSpo2SampleDao getCmfSpo2SampleDao() {
        return this.cmfSpo2SampleDao;
    }

    public CmfSleepSessionSampleDao getCmfSleepSessionSampleDao() {
        return this.cmfSleepSessionSampleDao;
    }

    public CmfSleepStageSampleDao getCmfSleepStageSampleDao() {
        return this.cmfSleepStageSampleDao;
    }

    public CmfHeartRateSampleDao getCmfHeartRateSampleDao() {
        return this.cmfHeartRateSampleDao;
    }

    public CmfWorkoutGpsSampleDao getCmfWorkoutGpsSampleDao() {
        return this.cmfWorkoutGpsSampleDao;
    }

    public PebbleHealthActivitySampleDao getPebbleHealthActivitySampleDao() {
        return this.pebbleHealthActivitySampleDao;
    }

    public PebbleHealthActivityOverlayDao getPebbleHealthActivityOverlayDao() {
        return this.pebbleHealthActivityOverlayDao;
    }

    public PebbleMisfitSampleDao getPebbleMisfitSampleDao() {
        return this.pebbleMisfitSampleDao;
    }

    public PebbleMorpheuzSampleDao getPebbleMorpheuzSampleDao() {
        return this.pebbleMorpheuzSampleDao;
    }

    public HPlusHealthActivityOverlayDao getHPlusHealthActivityOverlayDao() {
        return this.hPlusHealthActivityOverlayDao;
    }

    public HPlusHealthActivitySampleDao getHPlusHealthActivitySampleDao() {
        return this.hPlusHealthActivitySampleDao;
    }

    public No1F1ActivitySampleDao getNo1F1ActivitySampleDao() {
        return this.no1F1ActivitySampleDao;
    }

    public XWatchActivitySampleDao getXWatchActivitySampleDao() {
        return this.xWatchActivitySampleDao;
    }

    public ZeTimeActivitySampleDao getZeTimeActivitySampleDao() {
        return this.zeTimeActivitySampleDao;
    }

    public ID115ActivitySampleDao getID115ActivitySampleDao() {
        return this.iD115ActivitySampleDao;
    }

    public JYouActivitySampleDao getJYouActivitySampleDao() {
        return this.jYouActivitySampleDao;
    }

    public WatchXPlusActivitySampleDao getWatchXPlusActivitySampleDao() {
        return this.watchXPlusActivitySampleDao;
    }

    public WatchXPlusHealthActivityOverlayDao getWatchXPlusHealthActivityOverlayDao() {
        return this.watchXPlusHealthActivityOverlayDao;
    }

    public TLW64ActivitySampleDao getTLW64ActivitySampleDao() {
        return this.tLW64ActivitySampleDao;
    }

    public LefunActivitySampleDao getLefunActivitySampleDao() {
        return this.lefunActivitySampleDao;
    }

    public LefunBiometricSampleDao getLefunBiometricSampleDao() {
        return this.lefunBiometricSampleDao;
    }

    public LefunSleepSampleDao getLefunSleepSampleDao() {
        return this.lefunSleepSampleDao;
    }

    public SonySWR12SampleDao getSonySWR12SampleDao() {
        return this.sonySWR12SampleDao;
    }

    public BangleJSActivitySampleDao getBangleJSActivitySampleDao() {
        return this.bangleJSActivitySampleDao;
    }

    public CasioGBX100ActivitySampleDao getCasioGBX100ActivitySampleDao() {
        return this.casioGBX100ActivitySampleDao;
    }

    public FitProActivitySampleDao getFitProActivitySampleDao() {
        return this.fitProActivitySampleDao;
    }

    public PineTimeActivitySampleDao getPineTimeActivitySampleDao() {
        return this.pineTimeActivitySampleDao;
    }

    public WithingsSteelHRActivitySampleDao getWithingsSteelHRActivitySampleDao() {
        return this.withingsSteelHRActivitySampleDao;
    }

    public HybridHRActivitySampleDao getHybridHRActivitySampleDao() {
        return this.hybridHRActivitySampleDao;
    }

    public VivomoveHrActivitySampleDao getVivomoveHrActivitySampleDao() {
        return this.vivomoveHrActivitySampleDao;
    }

    public GarminFitFileDao getGarminFitFileDao() {
        return this.garminFitFileDao;
    }

    public GarminActivitySampleDao getGarminActivitySampleDao() {
        return this.garminActivitySampleDao;
    }

    public GarminStressSampleDao getGarminStressSampleDao() {
        return this.garminStressSampleDao;
    }

    public GarminBodyEnergySampleDao getGarminBodyEnergySampleDao() {
        return this.garminBodyEnergySampleDao;
    }

    public GarminSpo2SampleDao getGarminSpo2SampleDao() {
        return this.garminSpo2SampleDao;
    }

    public GarminSleepStageSampleDao getGarminSleepStageSampleDao() {
        return this.garminSleepStageSampleDao;
    }

    public GarminEventSampleDao getGarminEventSampleDao() {
        return this.garminEventSampleDao;
    }

    public GarminHrvSummarySampleDao getGarminHrvSummarySampleDao() {
        return this.garminHrvSummarySampleDao;
    }

    public GarminHrvValueSampleDao getGarminHrvValueSampleDao() {
        return this.garminHrvValueSampleDao;
    }

    public GarminRespiratoryRateSampleDao getGarminRespiratoryRateSampleDao() {
        return this.garminRespiratoryRateSampleDao;
    }

    public GarminHeartRateRestingSampleDao getGarminHeartRateRestingSampleDao() {
        return this.garminHeartRateRestingSampleDao;
    }

    public PendingFileDao getPendingFileDao() {
        return this.pendingFileDao;
    }

    public Wena3EnergySampleDao getWena3EnergySampleDao() {
        return this.wena3EnergySampleDao;
    }

    public Wena3BehaviorSampleDao getWena3BehaviorSampleDao() {
        return this.wena3BehaviorSampleDao;
    }

    public Wena3CaloriesSampleDao getWena3CaloriesSampleDao() {
        return this.wena3CaloriesSampleDao;
    }

    public Wena3ActivitySampleDao getWena3ActivitySampleDao() {
        return this.wena3ActivitySampleDao;
    }

    public Wena3HeartRateSampleDao getWena3HeartRateSampleDao() {
        return this.wena3HeartRateSampleDao;
    }

    public Wena3Vo2SampleDao getWena3Vo2SampleDao() {
        return this.wena3Vo2SampleDao;
    }

    public Wena3StressSampleDao getWena3StressSampleDao() {
        return this.wena3StressSampleDao;
    }

    public FemometerVinca2TemperatureSampleDao getFemometerVinca2TemperatureSampleDao() {
        return this.femometerVinca2TemperatureSampleDao;
    }

    public MiScaleWeightSampleDao getMiScaleWeightSampleDao() {
        return this.miScaleWeightSampleDao;
    }

    public ColmiActivitySampleDao getColmiActivitySampleDao() {
        return this.colmiActivitySampleDao;
    }

    public ColmiHeartRateSampleDao getColmiHeartRateSampleDao() {
        return this.colmiHeartRateSampleDao;
    }

    public ColmiSpo2SampleDao getColmiSpo2SampleDao() {
        return this.colmiSpo2SampleDao;
    }

    public ColmiStressSampleDao getColmiStressSampleDao() {
        return this.colmiStressSampleDao;
    }

    public ColmiSleepSessionSampleDao getColmiSleepSessionSampleDao() {
        return this.colmiSleepSessionSampleDao;
    }

    public ColmiSleepStageSampleDao getColmiSleepStageSampleDao() {
        return this.colmiSleepStageSampleDao;
    }

    public ColmiHrvValueSampleDao getColmiHrvValueSampleDao() {
        return this.colmiHrvValueSampleDao;
    }

    public ColmiHrvSummarySampleDao getColmiHrvSummarySampleDao() {
        return this.colmiHrvSummarySampleDao;
    }

    public HuaweiActivitySampleDao getHuaweiActivitySampleDao() {
        return this.huaweiActivitySampleDao;
    }

    public HuaweiWorkoutSummarySampleDao getHuaweiWorkoutSummarySampleDao() {
        return this.huaweiWorkoutSummarySampleDao;
    }

    public HuaweiWorkoutDataSampleDao getHuaweiWorkoutDataSampleDao() {
        return this.huaweiWorkoutDataSampleDao;
    }

    public HuaweiWorkoutPaceSampleDao getHuaweiWorkoutPaceSampleDao() {
        return this.huaweiWorkoutPaceSampleDao;
    }

    public CalendarSyncStateDao getCalendarSyncStateDao() {
        return this.calendarSyncStateDao;
    }

    public AlarmDao getAlarmDao() {
        return this.alarmDao;
    }

    public ReminderDao getReminderDao() {
        return this.reminderDao;
    }

    public WorldClockDao getWorldClockDao() {
        return this.worldClockDao;
    }

    public ContactDao getContactDao() {
        return this.contactDao;
    }

    public AppSpecificNotificationSettingDao getAppSpecificNotificationSettingDao() {
        return this.appSpecificNotificationSettingDao;
    }

    public CyclingSampleDao getCyclingSampleDao() {
        return this.cyclingSampleDao;
    }

    public NotificationFilterDao getNotificationFilterDao() {
        return this.notificationFilterDao;
    }

    public NotificationFilterEntryDao getNotificationFilterEntryDao() {
        return this.notificationFilterEntryDao;
    }

    public BaseActivitySummaryDao getBaseActivitySummaryDao() {
        return this.baseActivitySummaryDao;
    }

    public BatteryLevelDao getBatteryLevelDao() {
        return this.batteryLevelDao;
    }
}
