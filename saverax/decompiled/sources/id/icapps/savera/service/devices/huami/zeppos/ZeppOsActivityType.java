package id.icapps.savera.service.devices.huami.zeppos;

import androidx.appcompat.app.AppCompatDelegate;
import ch.qos.logback.core.net.SyslogConstants;
import id.icapps.savera.devices.hplus.HPlusWeatherCode;
import id.icapps.savera.devices.huami.HuamiExtendedSampleProvider;
import id.icapps.savera.devices.pebble.PebbleIconID;
import id.icapps.savera.model.ActivityKind;
import id.icapps.savera.model.ActivityUser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes10.dex */
public enum ZeppOsActivityType {
    AerobicCombo(51, ActivityKind.AEROBIC_COMBO),
    Aerobics(AppCompatDelegate.FEATURE_SUPPORT_ACTION_BAR_OVERLAY, ActivityKind.AEROBICS),
    AirWalker(144, ActivityKind.AIR_WALKER),
    Archery(93, ActivityKind.ARCHERY),
    ArtisticSwimming(156, ActivityKind.ARTISTIC_SWIMMING),
    Badminton(92, ActivityKind.BADMINTON),
    Ballet(71, ActivityKind.BALLET),
    BallroomDance(75, ActivityKind.BALLROOM_DANCE),
    Baseball(79, ActivityKind.BASEBALL),
    Basketball(85, ActivityKind.BASKETBALL),
    BattleRope(167, ActivityKind.BATTLE_ROPE),
    BeachVolleyball(HuamiExtendedSampleProvider.TYPE_CUSTOM_REM_SLEEP, ActivityKind.BEACH_VOLLEYBALL),
    BellyDance(72, ActivityKind.BELLY_DANCE),
    Billiards(151, ActivityKind.BILLIARDS),
    bmx(48, ActivityKind.BMX),
    BoardGame(177, ActivityKind.BOARD_GAME),
    Bocce(170, ActivityKind.BOCCE),
    Bowling(80, ActivityKind.BOWLING),
    Boxing(97, ActivityKind.BOXING),
    Breaking(SyslogConstants.LOG_LOCAL5, ActivityKind.BREAKING),
    Bridge(SyslogConstants.LOG_LOCAL6, ActivityKind.BRIDGE),
    CardioCombat(PebbleIconID.NOTIFICATION_IOS_PHOTOS, ActivityKind.CARDIO_COMBAT),
    Checkers(174, ActivityKind.CHECKERS),
    Chess(173, ActivityKind.CHESS),
    CoreTraining(50, ActivityKind.CORE_TRAINING),
    Cricket(78, ActivityKind.CRICKET),
    CrossTraining(130, ActivityKind.CROSS_TRAINING),
    Curling(41, ActivityKind.CURLING),
    Dance(76, ActivityKind.DANCE),
    Darts(117, ActivityKind.DARTS),
    Dodgeball(HPlusWeatherCode.PARTLY_CLOUDY_NIGHT, ActivityKind.DODGEBALL),
    DragonBoat(138, ActivityKind.DRAGON_BOAT),
    Driving(132, ActivityKind.DRIVING),
    Elliptical(9, ActivityKind.ELLIPTICAL_TRAINER),
    Esports(189, ActivityKind.ESPORTS),
    Esquestrian(94, ActivityKind.HORSE_RIDING),
    Fencing(148, ActivityKind.FENCING),
    Finswimming(155, ActivityKind.FINSWIMMING),
    Fishing(64, ActivityKind.FISHING),
    Flexibility(55, ActivityKind.FLEXIBILITY),
    Flowriding(172, ActivityKind.FLOWRIDING),
    FolkDance(146, ActivityKind.FOLK_DANCE),
    Freestyle(5, ActivityKind.FREE_TRAINING),
    Frisbee(PebbleIconID.NOTIFICATION_SLACK, ActivityKind.FRISBEE),
    Futsal(164, ActivityKind.FUTSAL),
    Gateball(87, ActivityKind.GATEBALL),
    Gymnastics(59, ActivityKind.GYMNASTICS),
    HackySack(169, ActivityKind.HACKY_SACK),
    Handball(91, ActivityKind.HANDBALL),
    HIIT(49, ActivityKind.HIIT),
    HipHop(165, ActivityKind.HIP_HOP),
    HorizontalBar(149, ActivityKind.HORIZONTAL_BAR),
    HulaHoop(115, ActivityKind.HULA_HOOP),
    IceHockey(158, ActivityKind.ICE_HOCKEY),
    IceSkating(44, ActivityKind.ICE_SKATING),
    IndoorCycling(8, ActivityKind.INDOOR_CYCLING),
    IndoorFitness(24, ActivityKind.INDOOR_FITNESS),
    IndoorIceSkating(45, ActivityKind.INDOOR_ICE_SKATING),
    JaiAlai(171, ActivityKind.JAI_ALAI),
    JazzDance(PebbleIconID.NOTIFICATION_GOOGLE_PHOTOS, ActivityKind.JAZZ_DANCE),
    Judo(98, ActivityKind.JUDO),
    Jujitsu(147, ActivityKind.JUJITSU),
    JumpRope(21, ActivityKind.JUMP_ROPING),
    Karate(96, ActivityKind.KARATE),
    Kayaking(140, ActivityKind.KAYAKING),
    Kendo(95, ActivityKind.KENDO),
    Kickboxing(104, ActivityKind.KICKBOXING),
    KiteFlying(HuamiExtendedSampleProvider.TYPE_CHARGING, ActivityKind.KITE_FLYING),
    LatinDance(112, ActivityKind.LATIN_DANCE),
    MartialArts(103, ActivityKind.MARTIAL_ARTS),
    MassGymnastics(PebbleIconID.NOTIFICATION_AMAZON, ActivityKind.MASS_GYMNASTICS),
    ModernDance(185, ActivityKind.MODERN_DANCE),
    MuayThai(101, ActivityKind.MUAY_THAI),
    OutdoorCycling(4, ActivityKind.OUTDOOR_CYCLING),
    OutdoorHiking(15, ActivityKind.HIKING),
    OutdoorRunning(1, ActivityKind.OUTDOOR_RUNNING),
    OutdoorSwimming(7, ActivityKind.SWIMMING_OPENWATER),
    ParallelBars(150, ActivityKind.PARALLEL_BARS),
    Parkour(129, ActivityKind.PARKOUR),
    Pilates(61, ActivityKind.PILATES),
    PoleDance(166, ActivityKind.POLE_DANCE),
    PoolSwimming(6, ActivityKind.POOL_SWIM),
    RaceWalking(131, ActivityKind.RACE_WALKING),
    RockClimbing(70, ActivityKind.ROCK_CLIMBING),
    RollerSkating(69, ActivityKind.ROLLER_SKATING),
    Rowing(23, ActivityKind.ROWING),
    Sailing(65, ActivityKind.SAILING),
    SepakTakraw(SyslogConstants.LOG_LOCAL3, ActivityKind.SEPAK_TAKRAW),
    Shuffleboard(SyslogConstants.LOG_LOCAL4, ActivityKind.SHUFFLEBOARD),
    Shuttlecock(162, ActivityKind.SHUTTLECOCK),
    Skateboarding(67, ActivityKind.SKATEBOARDING),
    Snorkeling(157, ActivityKind.SNORKELING),
    Soccer(191, ActivityKind.SOCCER),
    Softball(86, ActivityKind.SOFTBALL),
    SomatosensoryGame(163, ActivityKind.SOMATOSENSORY_GAME),
    Spinning(143, ActivityKind.SPINNING),
    SquareDance(73, ActivityKind.SQUARE_DANCE),
    Squash(81, ActivityKind.SQUASH),
    StairClimber(54, ActivityKind.STAIR_CLIMBER),
    Stepper(57, ActivityKind.STEPPER),
    StreetDance(74, ActivityKind.STREET_DANCE),
    Strength(52, ActivityKind.STRENGTH_TRAINING),
    Stretching(53, ActivityKind.STRETCHING),
    Swinging(159, ActivityKind.SWING),
    TableFootball(161, ActivityKind.TABLE_FOOTBALL),
    TableTennis(89, ActivityKind.TABLE_TENNIS),
    TaiChi(100, ActivityKind.TAI_CHI),
    Taekwondo(102, ActivityKind.TAEKWONDO),
    Tennis(17, ActivityKind.TENNIS),
    Treadmill(2, ActivityKind.TREADMILL),
    TugOfWar(119, ActivityKind.TUG_OF_WAR),
    Volleyball(88, ActivityKind.VOLLEYBALL),
    Walking(3, ActivityKind.WALKING),
    WallBall(145, ActivityKind.WALL_BALL),
    WaterPolo(HPlusWeatherCode.OVERCAST_NIGHT, ActivityKind.WATER_POLO),
    WaterRowing(66, ActivityKind.ROWING),
    Weiqi(ActivityUser.defaultUserHeightCm, ActivityKind.WEIQI),
    Wrestling(99, ActivityKind.WRESTLING),
    Yoga(60, ActivityKind.YOGA),
    Zumba(77, ActivityKind.ZUMBA);

    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) ZeppOsActivityType.class);
    private final ActivityKind activityKind;
    private final byte code;

    ZeppOsActivityType(int code, ActivityKind activityKind) {
        this.code = (byte) code;
        this.activityKind = activityKind;
    }

    public byte getCode() {
        return this.code;
    }

    public ActivityKind toActivityKind() {
        switch (ordinal()) {
            case 5:
                return ActivityKind.BADMINTON;
            case 9:
                return ActivityKind.BASKETBALL;
            case 25:
                return ActivityKind.CRICKET;
            case 33:
                return ActivityKind.ELLIPTICAL_TRAINER;
            case 42:
            case 56:
                return ActivityKind.EXERCISE;
            case 55:
                return ActivityKind.INDOOR_CYCLING;
            case 62:
                return ActivityKind.JUMP_ROPING;
            case PebbleIconID.TV_SHOW /* 73 */:
                return ActivityKind.CYCLING;
            case PebbleIconID.BASKETBALL /* 74 */:
                return ActivityKind.HIKING;
            case PebbleIconID.DISMISSED_PHONE_CALL /* 75 */:
                return ActivityKind.RUNNING;
            case 76:
                return ActivityKind.SWIMMING_OPENWATER;
            case PebbleIconID.NOTIFICATION_LIGHTHOUSE /* 81 */:
                return ActivityKind.SWIMMING;
            case PebbleIconID.LOCATION /* 82 */:
            case 112:
                return ActivityKind.WALKING;
            case PebbleIconID.SETTINGS /* 83 */:
                return ActivityKind.CLIMBING;
            case PebbleIconID.SUNSET /* 85 */:
                return ActivityKind.ROWING_MACHINE;
            case 92:
                return ActivityKind.SOCCER;
            case 101:
                return ActivityKind.STRENGTH_TRAINING;
            case 105:
                return ActivityKind.PINGPONG;
            case AppCompatDelegate.FEATURE_SUPPORT_ACTION_BAR_OVERLAY /* 109 */:
                return ActivityKind.TREADMILL;
            case HuamiExtendedSampleProvider.TYPE_CHARGING /* 118 */:
                return ActivityKind.YOGA;
            default:
                LOG.warn("Unmapped workout type {}", this);
                return ActivityKind.UNKNOWN;
        }
    }

    public static ZeppOsActivityType fromCode(byte code) {
        for (ZeppOsActivityType type : values()) {
            if (type.getCode() == code) {
                return type;
            }
        }
        return null;
    }
}
