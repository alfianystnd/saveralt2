package id.icapps.savera.devices.qhybrid;

import java.io.Serializable;

/* loaded from: classes13.dex */
public class HybridHRWatchfaceSettings implements Serializable {
    private int displayTimeoutFull = 60;
    private int displayTimeoutPartial = 15;
    private boolean wristFlickHandsMoveRelative = true;
    private int wristFlickDuration = 2200;
    private int wristFlickMoveHour = 360;
    private int wristFlickMoveMinute = -360;
    private String toggleWidgetsEvent = "";
    private String toggleBacklightEvent = "";
    private String moveHandsEvent = "flick_away";
    private boolean powersaveDisplay = false;
    private boolean powersaveHands = false;
    private boolean lightUpOnNotification = false;

    public int getDisplayTimeoutFull() {
        return this.displayTimeoutFull;
    }

    public void setDisplayTimeoutFull(int displayTimeoutFull) {
        this.displayTimeoutFull = displayTimeoutFull;
    }

    public int getDisplayTimeoutPartial() {
        return this.displayTimeoutPartial;
    }

    public void setDisplayTimeoutPartial(int displayTimeoutPartial) {
        this.displayTimeoutPartial = displayTimeoutPartial;
    }

    public boolean isWristFlickHandsMoveRelative() {
        return this.wristFlickHandsMoveRelative;
    }

    public void setWristFlickHandsMoveRelative(boolean wristFlickHandsMoveRelative) {
        this.wristFlickHandsMoveRelative = wristFlickHandsMoveRelative;
    }

    public int getWristFlickDuration() {
        return this.wristFlickDuration;
    }

    public void setWristFlickDuration(int wristFlickDuration) {
        this.wristFlickDuration = wristFlickDuration;
    }

    public boolean getLightUpOnNotification() {
        return this.lightUpOnNotification;
    }

    public void setLightUpOnNotification(boolean lightUpOnNotification) {
        this.lightUpOnNotification = lightUpOnNotification;
    }

    public int getWristFlickMoveHour() {
        return this.wristFlickMoveHour;
    }

    public void setWristFlickMoveHour(int wristFlickMoveHour) {
        if (wristFlickMoveHour < -360) {
            this.wristFlickMoveHour = -360;
        } else if (wristFlickMoveHour > 360) {
            this.wristFlickMoveHour = 360;
        } else {
            this.wristFlickMoveHour = wristFlickMoveHour;
        }
    }

    public int getWristFlickMoveMinute() {
        return this.wristFlickMoveMinute;
    }

    public void setWristFlickMoveMinute(int wristFlickMoveMinute) {
        if (wristFlickMoveMinute < -360) {
            this.wristFlickMoveMinute = -360;
        } else if (wristFlickMoveMinute > 360) {
            this.wristFlickMoveMinute = 360;
        } else {
            this.wristFlickMoveMinute = wristFlickMoveMinute;
        }
    }

    public String getToggleWidgetsEvent() {
        return this.toggleWidgetsEvent;
    }

    public void setToggleWidgetsEvent(String event) {
        this.toggleWidgetsEvent = event;
    }

    public String getToggleBacklightEvent() {
        return this.toggleBacklightEvent;
    }

    public void setToggleBacklightEvent(String event) {
        this.toggleBacklightEvent = event;
    }

    public String getMoveHandsEvent() {
        return this.moveHandsEvent;
    }

    public void setMoveHandsEvent(String event) {
        this.moveHandsEvent = event;
    }

    public boolean getPowersaveDisplay() {
        return this.powersaveDisplay;
    }

    public void setPowersaveDisplay(boolean powersaveDisplay) {
        this.powersaveDisplay = powersaveDisplay;
    }

    public boolean getPowersaveHands() {
        return this.powersaveHands;
    }

    public void setPowersaveHands(boolean powersaveHands) {
        this.powersaveHands = powersaveHands;
    }
}
