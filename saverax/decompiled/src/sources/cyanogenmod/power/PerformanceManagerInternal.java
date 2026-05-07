package cyanogenmod.power;

import android.content.Intent;

/* loaded from: classes19.dex */
public interface PerformanceManagerInternal {
    void activityResumed(Intent intent);

    void cpuBoost(int i);

    void launchBoost(int i, String str);
}
