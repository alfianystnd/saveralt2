package id.icapps.savera.model;

/* loaded from: classes15.dex */
public class NavigationInfoSpec {
    public static final int ACTION_CONTINUE = 1;
    public static final int ACTION_FINISH = 17;
    public static final int ACTION_KEEP_LEFT = 8;
    public static final int ACTION_KEEP_RIGHT = 9;
    public static final int ACTION_MERGE = 18;
    public static final int ACTION_OFFROUTE = 12;
    public static final int ACTION_ROUNDABOUT_LEFT = 14;
    public static final int ACTION_ROUNDABOUT_RIGHT = 13;
    public static final int ACTION_ROUNDABOUT_STRAIGHT = 15;
    public static final int ACTION_ROUNDABOUT_UTURN = 16;
    public static final int ACTION_TURN_LEFT = 2;
    public static final int ACTION_TURN_LEFT_SHARPLY = 4;
    public static final int ACTION_TURN_LEFT_SLIGHTLY = 3;
    public static final int ACTION_TURN_RIGHT = 5;
    public static final int ACTION_TURN_RIGHT_SHARPLY = 7;
    public static final int ACTION_TURN_RIGHT_SLIGHTLY = 6;
    public static final int ACTION_UTURN_LEFT = 10;
    public static final int ACTION_UTURN_RIGHT = 11;
    public String ETA;
    public String distanceToTurn;
    public String instruction;
    public int nextAction;
}
