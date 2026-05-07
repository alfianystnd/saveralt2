package id.icapps.savera.model;

import java.util.Date;

/* loaded from: classes15.dex */
public class ActivityPoint {
    private String description;
    private int heartRate;
    private GPSCoordinate location;
    private Date time;
    private float speed = -1.0f;
    private int cadence = -1;

    public ActivityPoint() {
    }

    public ActivityPoint(Date time) {
        this.time = time;
    }

    public Date getTime() {
        return this.time;
    }

    public void setTime(Date time) {
        this.time = time;
    }

    public String getDescription() {
        return this.description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public GPSCoordinate getLocation() {
        return this.location;
    }

    public void setLocation(GPSCoordinate location) {
        this.location = location;
    }

    public int getHeartRate() {
        return this.heartRate;
    }

    public void setHeartRate(int heartRate) {
        this.heartRate = heartRate;
    }

    public float getSpeed() {
        return this.speed;
    }

    public void setSpeed(float speed) {
        this.speed = speed;
    }

    public int getCadence() {
        return this.cadence;
    }

    public void setCadence(int cadence) {
        this.cadence = cadence;
    }
}
