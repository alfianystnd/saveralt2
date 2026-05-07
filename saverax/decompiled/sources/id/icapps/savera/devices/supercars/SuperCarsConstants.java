package id.icapps.savera.devices.supercars;

import id.icapps.savera.devices.huawei.packets.P2P;
import id.icapps.savera.devices.makibeshr3.MakibesHR3Constants;
import java.util.UUID;

/* loaded from: classes5.dex */
public class SuperCarsConstants {
    public static final Enum[][] tricks_circle_left;
    public static final Enum[][] tricks_circle_right;
    public static final Enum[][] tricks_u_turn_left;
    public static final Enum[][] tricks_u_turn_right;
    public static final byte[] aes_key = {P2P.f534id, 82, 42, 91, MakibesHR3Constants.CMD_SET_LOST_REMINDER, 110, 73, 44, 8, 9, 10, -99, -115, 42, 35, -8};
    public static final UUID SERVICE_UUID_FFF = UUID.fromString("0000fff0-0000-1000-8000-00805f9b34fb");
    public static final UUID CHARACTERISTIC_UUID_FFF1 = UUID.fromString("d44bc439-abfd-45a2-b575-925416129600");
    public static final UUID CHARACTERISTIC_UUID_FFF2 = UUID.fromString("d44bc439-abfd-45a2-b575-92541612960a");
    public static final UUID CHARACTERISTIC_UUID_FFF3 = UUID.fromString("d44bc439-abfd-45a2-b575-92541612960b");
    public static final UUID CHARACTERISTIC_UUID_FFF4 = UUID.fromString("d44bc439-abfd-45a2-b575-925416129601");
    public static final UUID SERVICE_UUID_FD = UUID.fromString("0000fd00-0000-1000-8000-00805f9b34fb");
    public static final UUID CHARACTERISTIC_UUID_FD1 = UUID.fromString("0000fd01-0000-1000-8000-00805f9b34fb");
    public static final UUID CHARACTERISTIC_UUID_FD2 = UUID.fromString("0000fd02-0000-1000-8000-00805f9b34fb");
    static Enum[] fwd_r = {Movement.UP, Direction.RIGHT};
    static Enum[] fwd_l = {Movement.UP, Direction.LEFT};
    static Enum[] stop = {Movement.IDLE, Direction.CENTER};

    /* loaded from: classes5.dex */
    public enum Direction {
        LEFT,
        RIGHT,
        CENTER
    }

    /* loaded from: classes5.dex */
    public enum Light {
        ON,
        OFF
    }

    /* loaded from: classes5.dex */
    public enum Movement {
        UP,
        DOWN,
        IDLE
    }

    /* loaded from: classes5.dex */
    public enum Speed {
        NORMAL,
        TURBO
    }

    /* loaded from: classes5.dex */
    public enum Tricks {
        OFF,
        CIRCLE_RIGHT,
        CIRCLE_LEFT,
        U_TURN_LEFT,
        U_TURN_RIGHT
    }

    static {
        Enum[] enumArr = fwd_r;
        tricks_circle_right = new Enum[][]{enumArr, enumArr, enumArr, enumArr, enumArr, enumArr, enumArr, enumArr, enumArr, enumArr, enumArr, enumArr, enumArr, enumArr, enumArr, enumArr, enumArr, enumArr, enumArr, enumArr, enumArr, enumArr, enumArr, enumArr, enumArr, enumArr, enumArr, enumArr, enumArr, enumArr, stop};
        Enum[] enumArr2 = fwd_l;
        tricks_circle_left = new Enum[][]{enumArr2, enumArr2, enumArr2, enumArr2, enumArr2, enumArr2, enumArr2, enumArr2, enumArr2, enumArr2, enumArr2, enumArr2, enumArr2, enumArr2, enumArr2, enumArr2, enumArr2, enumArr2, enumArr2, enumArr2, enumArr2, enumArr2, enumArr2, enumArr2, enumArr2, enumArr2, enumArr2, enumArr2, enumArr2, enumArr2, stop};
        Enum[] enumArr3 = fwd_r;
        tricks_u_turn_right = new Enum[][]{enumArr3, enumArr3, enumArr3, enumArr3, enumArr3, enumArr3, enumArr3, enumArr3, enumArr3, enumArr3, enumArr3, enumArr3, enumArr3, enumArr3, enumArr3, enumArr3, enumArr3, enumArr3, enumArr3, enumArr3, stop};
        Enum[] enumArr4 = fwd_l;
        tricks_u_turn_left = new Enum[][]{enumArr4, enumArr4, enumArr4, enumArr4, enumArr4, enumArr4, enumArr4, enumArr4, enumArr4, enumArr4, enumArr4, enumArr4, enumArr4, enumArr4, enumArr4, enumArr4, enumArr4, enumArr4, enumArr4, enumArr4, stop};
    }

    public static final Enum[][] get_trick(Tricks trick) {
        switch (trick.ordinal()) {
            case 1:
                return tricks_circle_right;
            case 2:
                return tricks_circle_left;
            case 3:
                return tricks_u_turn_left;
            case 4:
                return tricks_u_turn_right;
            default:
                return tricks_circle_right;
        }
    }
}
