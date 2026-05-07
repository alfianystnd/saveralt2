package id.icapps.savera.model;

import id.icapps.savera.devices.SampleProvider;

/* loaded from: classes15.dex */
public interface ActivitySample extends TimeStamped {
    public static final int NOT_MEASURED = -1;

    int getActiveCalories();

    int getDistanceCm();

    int getHeartRate();

    float getIntensity();

    ActivityKind getKind();

    SampleProvider<?> getProvider();

    int getRawIntensity();

    int getRawKind();

    int getSteps();

    void setHeartRate(int i);
}
