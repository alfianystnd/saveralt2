package id.icapps.savera.devices.miband;

import android.content.Context;
import cyanogenmod.externalviews.ExternalViewProviderService;
import id.icapps.savera.GBApplication;
import id.icapps.savera.R;
import id.icapps.savera.model.ActivityUser;
import id.icapps.savera.service.btle.profiles.alertnotification.AlertLevel;

/* loaded from: classes9.dex */
public class VibrationProfile {
    public static final String ID_ALARM_CLOCK;
    public static final String ID_LONG;
    public static final String ID_MEDIUM;
    public static final String ID_RING;
    public static final String ID_SHORT;
    public static final String ID_STACCATO;
    public static final String ID_WATERDROP;
    private int alertLevel = AlertLevel.MildAlert.getId();

    /* renamed from: id, reason: collision with root package name */
    private final String f176id;
    private final int[] onOffSequence;
    private final short repeat;

    static {
        Context CONTEXT = GBApplication.getContext();
        ID_STACCATO = CONTEXT.getString(R.string.p_staccato);
        ID_SHORT = CONTEXT.getString(R.string.p_short);
        ID_MEDIUM = CONTEXT.getString(R.string.p_medium);
        ID_LONG = CONTEXT.getString(R.string.p_long);
        ID_WATERDROP = CONTEXT.getString(R.string.p_waterdrop);
        ID_RING = CONTEXT.getString(R.string.p_ring);
        ID_ALARM_CLOCK = CONTEXT.getString(R.string.p_alarm_clock);
    }

    public static VibrationProfile getProfile(String id2, short repeat) {
        if (ID_STACCATO.equals(id2)) {
            return new VibrationProfile(id2, new int[]{100, 0}, repeat);
        }
        if (ID_SHORT.equals(id2)) {
            return new VibrationProfile(id2, new int[]{200, 200}, repeat);
        }
        if (ID_LONG.equals(id2)) {
            return new VibrationProfile(id2, new int[]{500, 1000}, repeat);
        }
        if (ID_WATERDROP.equals(id2)) {
            return new VibrationProfile(id2, new int[]{100, 1500}, repeat);
        }
        if (ID_RING.equals(id2)) {
            return new VibrationProfile(id2, new int[]{300, 200, 600, ActivityUser.defaultUserCaloriesBurntGoal}, repeat);
        }
        if (ID_ALARM_CLOCK.equals(id2)) {
            return new VibrationProfile(id2, new int[]{30, 35, 30, 35, 30, 35, 30, ExternalViewProviderService.Provider.DEFAULT_WINDOW_FLAGS}, repeat);
        }
        return new VibrationProfile(id2, new int[]{300, 600}, repeat);
    }

    public VibrationProfile(String id2, int[] onOffSequence, short repeat) {
        if (onOffSequence.length % 2 != 0) {
            throw new IllegalArgumentException("Each on duration must have a subsequent off duration");
        }
        this.f176id = id2;
        this.repeat = repeat;
        this.onOffSequence = onOffSequence;
    }

    public String getId() {
        return this.f176id;
    }

    public int[] getOnOffSequence() {
        return this.onOffSequence;
    }

    public short getRepeat() {
        return this.repeat;
    }

    public void setAlertLevel(int alertLevel) {
        this.alertLevel = alertLevel;
    }

    public int getAlertLevel() {
        return this.alertLevel;
    }
}
