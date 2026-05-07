package id.icapps.savera.service.devices.withingssteelhr.activity;

import id.icapps.savera.model.ActivityKind;
import java.util.Locale;

/* loaded from: classes15.dex */
public enum WithingsActivityType {
    WALKING(1),
    RUNNING(2),
    HIKING(3),
    BIKING(6),
    SWIMMING(7),
    SURFING(8),
    KITESURFING(9),
    WINDSURFING(10),
    TENNIS(12),
    PINGPONG(13),
    SQUASH(14),
    BADMINTON(15),
    WEIGHTLIFTING(16),
    GYMNASTICS(17),
    ELLIPTICAL(18),
    PILATES(19),
    BASKETBALL(20),
    SOCCER(21),
    FOOTBALL(22),
    RUGBY(23),
    VOLLEYBALL(24),
    GOLFING(227),
    YOGA(28),
    DANCING(29),
    BOXING(30),
    SKIING(34),
    SNOWBOARDING(35),
    ROWING(0),
    ZUMBA(188),
    BASEBALL(191),
    HANDBALL(192),
    HOCKEY(193),
    ICEHOCKEY(194),
    CLIMBING(195),
    ICESKATING(196),
    RIDING(26),
    OTHER(36);

    private final int code;

    WithingsActivityType(int typeCode) {
        this.code = typeCode;
    }

    public static WithingsActivityType fromCode(int withingsCode) {
        for (WithingsActivityType type : values()) {
            if (type.code == withingsCode) {
                return type;
            }
        }
        throw new RuntimeException("No matching WithingsActivityType for code: " + withingsCode);
    }

    public int getCode() {
        return this.code;
    }

    public ActivityKind toActivityKind() {
        switch (this) {
            case WALKING:
                return ActivityKind.WALKING;
            case RUNNING:
                return ActivityKind.RUNNING;
            case HIKING:
                return ActivityKind.HIKING;
            case BIKING:
                return ActivityKind.CYCLING;
            case SWIMMING:
                return ActivityKind.SWIMMING;
            case SURFING:
                return ActivityKind.ACTIVITY;
            case KITESURFING:
                return ActivityKind.ACTIVITY;
            case WINDSURFING:
                return ActivityKind.ACTIVITY;
            case TENNIS:
                return ActivityKind.ACTIVITY;
            case PINGPONG:
                return ActivityKind.PINGPONG;
            case SQUASH:
                return ActivityKind.ACTIVITY;
            case BADMINTON:
                return ActivityKind.BADMINTON;
            case WEIGHTLIFTING:
                return ActivityKind.ACTIVITY;
            case GYMNASTICS:
                return ActivityKind.EXERCISE;
            case ELLIPTICAL:
                return ActivityKind.ELLIPTICAL_TRAINER;
            case PILATES:
                return ActivityKind.YOGA;
            case BASKETBALL:
                return ActivityKind.BASKETBALL;
            case SOCCER:
                return ActivityKind.SOCCER;
            case FOOTBALL:
                return ActivityKind.ACTIVITY;
            case RUGBY:
                return ActivityKind.ACTIVITY;
            case VOLLEYBALL:
                return ActivityKind.ACTIVITY;
            case GOLFING:
                return ActivityKind.ACTIVITY;
            case YOGA:
                return ActivityKind.YOGA;
            case DANCING:
                return ActivityKind.ACTIVITY;
            case BOXING:
                return ActivityKind.ACTIVITY;
            case SKIING:
                return ActivityKind.ACTIVITY;
            case SNOWBOARDING:
                return ActivityKind.ACTIVITY;
            case ROWING:
                return ActivityKind.ROWING_MACHINE;
            case ZUMBA:
                return ActivityKind.ACTIVITY;
            case BASEBALL:
                return ActivityKind.CRICKET;
            case HANDBALL:
                return ActivityKind.ACTIVITY;
            case HOCKEY:
                return ActivityKind.ACTIVITY;
            case ICEHOCKEY:
                return ActivityKind.ACTIVITY;
            case CLIMBING:
                return ActivityKind.CLIMBING;
            case ICESKATING:
                return ActivityKind.ACTIVITY;
            default:
                return ActivityKind.UNKNOWN;
        }
    }

    public static WithingsActivityType fromPrefValue(String prefValue) {
        for (WithingsActivityType type : values()) {
            if (type.name().toLowerCase(Locale.ROOT).equals(prefValue.replace("_", "").toLowerCase(Locale.ROOT))) {
                return type;
            }
        }
        throw new RuntimeException("No matching WithingsActivityType for pref value: " + prefValue);
    }
}
