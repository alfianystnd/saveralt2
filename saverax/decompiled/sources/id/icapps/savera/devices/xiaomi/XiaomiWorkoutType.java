package id.icapps.savera.devices.xiaomi;

import id.icapps.savera.C1661R;
import id.icapps.savera.GBApplication;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.service.devices.xiaomi.XiaomiPreferences;
import id.icapps.savera.util.Prefs;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

/* loaded from: classes11.dex */
public class XiaomiWorkoutType {
    private final int code;
    private final String name;

    public XiaomiWorkoutType(int code, String name) {
        this.code = code;
        this.name = name;
    }

    public int getCode() {
        return this.code;
    }

    public String getName() {
        return this.name;
    }

    public static int mapWorkoutName(int code) {
        switch (code) {
            case 1:
                return C1661R.string.activity_type_outdoor_running;
            case 2:
                return C1661R.string.activity_type_walking;
            case 3:
                return C1661R.string.activity_type_hiking;
            case 4:
                return C1661R.string.activity_type_trekking;
            case 5:
                return C1661R.string.activity_type_trail_run;
            case 6:
                return C1661R.string.activity_type_outdoor_cycling;
            case 501:
                return C1661R.string.activity_type_wrestling;
            default:
                return -1;
        }
    }

    public static Collection<XiaomiWorkoutType> getWorkoutTypesSupportedByDevice(GBDevice device) {
        String string;
        Prefs prefs = new Prefs(GBApplication.getDeviceSpecificSharedPrefs(device.getAddress()));
        List<String> codes = prefs.getList(XiaomiPreferences.PREF_WORKOUT_TYPES, Collections.emptyList());
        List<XiaomiWorkoutType> ret = new ArrayList<>(codes.size());
        for (String code : codes) {
            int codeInt = Integer.parseInt(code);
            int codeNameStringRes = mapWorkoutName(codeInt);
            if (codeNameStringRes != -1) {
                string = GBApplication.getContext().getString(codeNameStringRes);
            } else {
                string = GBApplication.getContext().getString(C1661R.string.widget_unknown_workout, code);
            }
            ret.add(new XiaomiWorkoutType(codeInt, string));
        }
        return ret;
    }
}
