package id.icapps.savera.devices.qhybrid;

import id.icapps.savera.model.ActivityKind;
import java.util.HashMap;
import java.util.Map;

/* loaded from: classes13.dex */
public final class QHybridConstants {
    public static final String HYBRIDHR_WATCHFACE_VERSION = "1.12";
    public static final int HYBRID_HR_WATCHFACE_WIDGET_SIZE = 76;
    public static Map<String, String> KNOWN_WAPP_VERSIONS = new HashMap<String, String>() { // from class: id.icapps.savera.devices.qhybrid.QHybridConstants.1
        {
            put("buddyChallengeApp", "2.10");
            put("commuteApp", "2.5");
            put("launcherApp", "3.9");
            put("musicApp", "3.13");
            put("notificationsPanelApp", "3.7");
            put("ringPhoneApp", "3.8");
            put("settingApp", "3.13");
            put("stopwatchApp", "3.8");
            put("timerApp", "3.9");
            put("weatherApp", "3.11");
            put("wellnessApp", "3.16");
            put("AlexaApp", "3.11");
            put("navigationApp", "1.1");
        }
    };
    public static Map<Integer, ActivityKind> WORKOUT_TYPES_TO_ACTIVITY_KIND = new HashMap<Integer, ActivityKind>() { // from class: id.icapps.savera.devices.qhybrid.QHybridConstants.2
        {
            put(1, ActivityKind.RUNNING);
            put(2, ActivityKind.CYCLING);
            put(8, ActivityKind.WALKING);
            put(12, ActivityKind.HIKING);
        }
    };
}
