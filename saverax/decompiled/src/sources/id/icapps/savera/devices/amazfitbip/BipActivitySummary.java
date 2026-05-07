package id.icapps.savera.devices.amazfitbip;

import id.icapps.savera.entities.BaseActivitySummary;

/* loaded from: classes13.dex */
public class BipActivitySummary extends BaseActivitySummary {
    private long activeTimeSeconds;
    private float ascentMeters;
    private int averageHR;
    private int averagePace;
    private int averageStride;
    private float caloriesBurnt;
    private float descentMeters;
    private float distanceMeters;
    private float maxAltitude;
    private int maxLatitude;
    private int maxLongitude;
    private float maxPace;
    private float maxSpeed;
    private float minAltitude;
    private int minLatitude;
    private int minLongitude;
    private float minPace;
    private long steps;
    private long timeAscent;
    private long timeDescent;
    private long timeFlat;
    private float totalStride;
    private int version;

    public void setVersion(int version) {
        this.version = version;
    }

    public int getVersion() {
        return this.version;
    }

    public void setDistanceMeters(float distanceMeters) {
        this.distanceMeters = distanceMeters;
    }

    public void setAscentMeters(float ascentMeters) {
        this.ascentMeters = ascentMeters;
    }

    public void setDescentMeters(float descentMeters) {
        this.descentMeters = descentMeters;
    }

    public void setMinAltitude(float minAltitude) {
        this.minAltitude = minAltitude;
    }

    public void setMaxAltitude(float maxAltitude) {
        this.maxAltitude = maxAltitude;
    }

    public void setMinLatitude(int minLatitude) {
        this.minLatitude = minLatitude;
    }

    public void setMaxLatitude(int maxLatitude) {
        this.maxLatitude = maxLatitude;
    }

    public void setMinLongitude(int minLongitude) {
        this.minLongitude = minLongitude;
    }

    public void setMaxLongitude(int maxLongitude) {
        this.maxLongitude = maxLongitude;
    }

    public void setSteps(long steps) {
        this.steps = steps;
    }

    public void setActiveTimeSeconds(long activeTimeSeconds) {
        this.activeTimeSeconds = activeTimeSeconds;
    }

    public void setCaloriesBurnt(float caloriesBurnt) {
        this.caloriesBurnt = caloriesBurnt;
    }

    public void setMaxSpeed(float maxSpeed) {
        this.maxSpeed = maxSpeed;
    }

    public void setMinPace(float minPace) {
        this.minPace = minPace;
    }

    public void setMaxPace(float maxPace) {
        this.maxPace = maxPace;
    }

    public void setTotalStride(float totalStride) {
        this.totalStride = totalStride;
    }

    public float getTotalStride() {
        return this.totalStride;
    }

    public void setTimeAscent(long timeAscent) {
        this.timeAscent = timeAscent;
    }

    public long getTimeAscent() {
        return this.timeAscent;
    }

    public void setTimeDescent(long timeDescent) {
        this.timeDescent = timeDescent;
    }

    public long getTimeDescent() {
        return this.timeDescent;
    }

    public void setTimeFlat(long timeFlat) {
        this.timeFlat = timeFlat;
    }

    public long getTimeFlat() {
        return this.timeFlat;
    }

    public void setAverageHR(int averageHR) {
        this.averageHR = averageHR;
    }

    public int getAverageHR() {
        return this.averageHR;
    }

    public void setAveragePace(int averagePace) {
        this.averagePace = averagePace;
    }

    public int getAveragePace() {
        return this.averagePace;
    }

    public void setAverageStride(int averageStride) {
        this.averageStride = averageStride;
    }

    public int getAverageStride() {
        return this.averageStride;
    }
}
