package id.icapps.savera.service.receivers;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.telecom.TelecomManager;
import android.telephony.TelephonyManager;
import com.android.internal.telephony.ITelephony;
import id.icapps.savera.GBApplication;
import id.icapps.savera.deviceevents.GBDeviceEventCallControl;
import java.lang.reflect.Method;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes8.dex */
public class GBCallControlReceiver extends BroadcastReceiver {
    public static final String ACTION_CALLCONTROL = "id.icapps.savera.callcontrol";
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) GBCallControlReceiver.class);
    private Context mContext = GBApplication.getContext();

    @Override // android.content.BroadcastReceiver
    public void onReceive(Context context, Intent intent) {
        GBDeviceEventCallControl.Event callCmd = GBDeviceEventCallControl.Event.values()[intent.getIntExtra("event", 0)];
        if (GBApplication.isRunningPieOrLater()) {
            handleCallCmdTelecomManager(callCmd);
            return;
        }
        switch (callCmd) {
            case END:
            case REJECT:
            case START:
                try {
                    TelephonyManager telephonyManager = (TelephonyManager) context.getSystemService("phone");
                    Class clazz = Class.forName(telephonyManager.getClass().getName());
                    Method method = clazz.getDeclaredMethod("getITelephony", new Class[0]);
                    method.setAccessible(true);
                    ITelephony telephonyService = (ITelephony) method.invoke(telephonyManager, new Object[0]);
                    if (callCmd != GBDeviceEventCallControl.Event.END && callCmd != GBDeviceEventCallControl.Event.REJECT) {
                        telephonyService.answerRingingCall();
                        return;
                    }
                    telephonyService.endCall();
                    return;
                } catch (Exception e) {
                    LOG.warn("could not start or hangup call");
                    return;
                }
            default:
                return;
        }
    }

    public void handleCallCmdTelecomManager(GBDeviceEventCallControl.Event callCmd) {
        try {
            TelecomManager tm = (TelecomManager) this.mContext.getSystemService("telecom");
            if (callCmd != GBDeviceEventCallControl.Event.END && callCmd != GBDeviceEventCallControl.Event.REJECT) {
                if (callCmd == GBDeviceEventCallControl.Event.START || callCmd == GBDeviceEventCallControl.Event.ACCEPT) {
                    tm.acceptRingingCall();
                }
            }
            tm.endCall();
        } catch (SecurityException e) {
            LOG.warn("no permission to start or hangup call");
        } catch (Exception e2) {
            LOG.warn("could not start or hangup call");
        }
    }
}
