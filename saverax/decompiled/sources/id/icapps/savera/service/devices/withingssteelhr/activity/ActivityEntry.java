package id.icapps.savera.service.devices.withingssteelhr.activity;

/* loaded from: classes15.dex */
public class ActivityEntry {
    private int calories;
    private int distance;
    private int duration;
    private int heartrate;
    private boolean isHeartrate;
    private int rawIntensity;
    private int rawKind = -1;
    private int steps;
    private int timestamp;

    public int getTimestamp() {
        return this.timestamp;
    }

    public void setTimestamp(int timestamp) {
        this.timestamp = timestamp;
    }

    public int getDuration() {
        return this.duration;
    }

    public void setDuration(int duration) {
        this.duration = duration;
    }

    public int getHeartrate() {
        return this.heartrate;
    }

    public void setIsHeartrate(int heartrate) {
        this.heartrate = heartrate;
    }

    public int getRawKind() {
        return this.rawKind;
    }

    public void setRawKind(int rawKind) {
        this.rawKind = rawKind;
    }

    public int getSteps() {
        return this.steps;
    }

    public void setSteps(int steps) {
        this.steps = steps;
    }

    public int getCalories() {
        return this.calories;
    }

    public void setCalories(int calories) {
        this.calories = calories;
    }

    public int getDistance() {
        return this.distance;
    }

    public void setDistance(int distance) {
        this.distance = distance;
    }

    public int getRawIntensity() {
        return this.rawIntensity;
    }

    public void setRawIntensity(int rawIntensity) {
        this.rawIntensity = rawIntensity;
    }

    public boolean isHeartrate() {
        return this.isHeartrate;
    }

    public void setIsHeartrate(boolean heartrate) {
        this.isHeartrate = heartrate;
    }
}
