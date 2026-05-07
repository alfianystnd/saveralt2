package id.icapps.savera.model;

import id.icapps.savera.entities.Device;
import id.icapps.savera.entities.User;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.List;

/* loaded from: classes15.dex */
public class ActivityTrack {
    private Date baseTime;
    private Device device;
    private String name;
    private User user;
    private List<ActivityPoint> currentSegment = new ArrayList();
    private List<List<ActivityPoint>> segments = new ArrayList<List<ActivityPoint>>() { // from class: id.icapps.savera.model.ActivityTrack.1
        {
            add(ActivityTrack.this.currentSegment);
        }
    };

    public void setBaseTime(Date baseTime) {
        this.baseTime = baseTime;
    }

    public Device getDevice() {
        return this.device;
    }

    public void setDevice(Device device) {
        this.device = device;
    }

    public User getUser() {
        return this.user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public void addTrackPoint(ActivityPoint point) {
        this.currentSegment.add(point);
    }

    public void addTrackPoints(Collection<ActivityPoint> points) {
        this.currentSegment.addAll(points);
    }

    public void startNewSegment() {
        if (!this.currentSegment.isEmpty()) {
            this.currentSegment = new ArrayList();
            this.segments.add(this.currentSegment);
        }
    }

    public List<List<ActivityPoint>> getSegments() {
        return this.segments;
    }

    public Date getBaseTime() {
        return this.baseTime;
    }

    public String getName() {
        return this.name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
