package id.icapps.savera.externalevents;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.media.AudioManager;
import android.os.Handler;
import android.os.Looper;
import android.telephony.TelephonyManager;
import id.icapps.savera.GBApplication;
import id.icapps.savera.activities.devicesettings.DeviceSettingsPreferenceConst;
import id.icapps.savera.model.CallSpec;
import id.icapps.savera.util.Prefs;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes14.dex */
public class PhoneCallReceiver extends BroadcastReceiver {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) PhoneCallReceiver.class);
    private static int mLastState = 0;
    private static String mSavedNumber;
    private int mLastRingerMode;
    private boolean mRestoreMutedCall = false;
    private final Handler delayHandler = new Handler(Looper.getMainLooper());

    @Override // android.content.BroadcastReceiver
    public void onReceive(Context context, Intent intent) {
        TelephonyManager tm = (TelephonyManager) context.getSystemService("phone");
        if (intent.getAction().equals("android.intent.action.NEW_OUTGOING_CALL")) {
            mSavedNumber = intent.getExtras().getString("android.intent.extra.PHONE_NUMBER");
            return;
        }
        if (intent.getAction().equals("id.icapps.savera.MUTE_CALL")) {
            if (mLastState != 1) {
                return;
            }
            AudioManager audioManager = (AudioManager) context.getSystemService("audio");
            this.mLastRingerMode = audioManager.getRingerMode();
            try {
                audioManager.setRingerMode(0);
            } catch (SecurityException e) {
                LOG.error("SecurityException when trying to set ringer (no permission granted :/ ?), not setting it then.");
            }
            this.mRestoreMutedCall = true;
            return;
        }
        if (intent.hasExtra("incoming_number")) {
            String number = intent.getExtras().getString("incoming_number");
            int state = tm.getCallState();
            onCallStateChanged(context, state, number);
        }
    }

    public void onCallStateChanged(Context context, int state, String number) {
        if (mLastState == state) {
            return;
        }
        int callCommand = 0;
        switch (state) {
            case 0:
                if (mLastState == 1) {
                    callCommand = 6;
                } else {
                    callCommand = 6;
                }
                if (this.mRestoreMutedCall) {
                    this.mRestoreMutedCall = false;
                    AudioManager audioManager = (AudioManager) context.getSystemService("audio");
                    audioManager.setRingerMode(this.mLastRingerMode);
                    break;
                }
                break;
            case 1:
                mSavedNumber = number;
                callCommand = 2;
                break;
            case 2:
                if (mLastState == 1) {
                    callCommand = 5;
                    break;
                } else {
                    callCommand = 3;
                    mSavedNumber = number;
                    break;
                }
        }
        if (callCommand != 0) {
            Prefs prefs = GBApplication.getPrefs();
            if ("never".equals(prefs.getString("notification_mode_calls", "always"))) {
                return;
            }
            int dndSuppressed = 0;
            switch (GBApplication.getGrantedInterruptionFilter()) {
                case 2:
                    if (!GBApplication.isPriorityNumber(8, mSavedNumber)) {
                        dndSuppressed = 1;
                        break;
                    }
                    break;
                case 3:
                case 4:
                    dndSuppressed = 1;
                    break;
            }
            if (prefs.getBoolean("notification_filter", false) && dndSuppressed == 1) {
                return;
            }
            CallSpec callSpec = new CallSpec();
            callSpec.number = mSavedNumber;
            callSpec.command = callCommand;
            callSpec.dndSuppressed = dndSuppressed;
            int callDelay = prefs.getInt(DeviceSettingsPreferenceConst.PREF_NOTIFICATION_DELAY_CALLS, 0);
            if (callCommand == 2) {
                if (callDelay <= 0) {
                    GBApplication.deviceService().onSetCallState(callSpec);
                } else {
                    scheduleOnSetCallState(callSpec, callDelay);
                }
            } else {
                if (callCommand == 5 || callCommand == 6) {
                    unscheduleAllOnSetCallState();
                }
                GBApplication.deviceService().onSetCallState(callSpec);
            }
        }
        mLastState = state;
    }

    private void scheduleOnSetCallState(final CallSpec callSpec, int delaySeconds) {
        Runnable runnable = new Runnable() { // from class: id.icapps.savera.externalevents.PhoneCallReceiver.1
            @Override // java.lang.Runnable
            public void run() {
                GBApplication.deviceService().onSetCallState(callSpec);
            }
        };
        this.delayHandler.postDelayed(runnable, delaySeconds * 1000);
    }

    private void unscheduleAllOnSetCallState() {
        this.delayHandler.removeCallbacksAndMessages(null);
    }
}
