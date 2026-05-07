package id.icapps.savera.model;

import java.io.Serializable;
import java.util.Date;

/* loaded from: classes15.dex */
public interface ActivitySummary extends Serializable {
    int getActivityKind();

    long getDeviceId();

    Date getEndTime();

    String getGpxTrack();

    Long getId();

    String getName();

    Date getStartTime();

    String getSummaryData();

    long getUserId();
}
