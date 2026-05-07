package id.icapps.savera.service.devices.sony.wena3.protocol.logic;

import androidx.appcompat.app.AppCompatDelegate;
import androidx.constraintlayout.core.motion.utils.TypedValues;
import androidx.core.view.PointerIconCompat;
import ch.qos.logback.core.net.SyslogConstants;
import id.icapps.savera.devices.hplus.HPlusWeatherCode;
import id.icapps.savera.devices.pebble.PebbleIconID;

/* loaded from: classes13.dex */
public class ActivityPacketCrc {
    private static final int CRC_INITIAL_VALUE = 65535;
    private static final int[] CRC_TABLE = {0, 32773, 32783, 10, 32795, 30, 20, 32785, 32819, 54, 60, 32825, 40, 32813, 32807, 34, 32867, 102, AppCompatDelegate.FEATURE_SUPPORT_ACTION_BAR, 32873, 120, 32893, 32887, PebbleIconID.NOTIFICATION_IOS_PHOTOS, 80, 32853, 32863, 90, 32843, 78, 68, 32833, 32963, 198, 204, 32969, 216, 32989, 32983, 210, 240, 33013, 33023, 250, 33003, 238, 228, 32993, SyslogConstants.LOG_LOCAL4, 32933, 32943, 170, 32955, 190, 180, 32945, 32915, 150, 156, 32921, SyslogConstants.LOG_LOCAL1, 32909, 32903, 130, 33155, 390, 396, 33161, HPlusWeatherCode.LIGHT_TO_MODERATE_SNOW, 33181, 33175, 402, 432, 33205, 33215, 442, 33195, 430, TypedValues.CycleType.TYPE_EASING, 33185, 480, 33253, 33263, 490, 33275, 510, 500, 33265, 33235, 470, 476, 33241, HPlusWeatherCode.SHOWER_SNOW_NIGHT, 33229, 33223, 450, 320, 33093, 33103, 330, 33115, HPlusWeatherCode.SHOWER_RAIN_NIGHT, 340, 33105, 33139, 374, 380, 33145, 360, 33133, 33127, 354, 33059, 294, 300, 33065, 312, 33085, 33079, 306, 272, 33045, 33055, 282, 33035, 270, 260, 33025, 33539, 774, 780, 33545, 792, 33565, 33559, 786, 816, 33589, 33599, 826, 33579, 814, 804, 33569, 864, 33637, 33647, 874, 33659, 894, 884, 33649, 33619, 854, 860, 33625, 840, 33613, 33607, 834, 960, 33733, 33743, 970, 33755, 990, 980, 33745, 33779, PointerIconCompat.TYPE_HORIZONTAL_DOUBLE_ARROW, PointerIconCompat.TYPE_GRAB, 33785, 1000, 33773, 33767, 994, 33699, 934, 940, 33705, 952, 33725, 33719, 946, 912, 33685, 33695, 922, 33675, 910, 900, 33665, 640, 33413, 33423, 650, 33435, 670, 660, 33425, 33459, 694, TypedValues.TransitionType.TYPE_DURATION, 33465, 680, 33453, 33447, 674, 33507, 742, 748, 33513, 760, 33533, 33527, 754, 720, 33493, 33503, 730, 33483, 718, 708, 33473, 33347, 582, 588, 33353, 600, 33373, 33367, 594, 624, 33397, 33407, 634, 33387, 622, TypedValues.MotionType.TYPE_QUANTIZE_INTERPOLATOR_ID, 33377, 544, 33317, 33327, 554, 33339, 574, 564, 33329, 33299, 534, 540, 33305, 520, 33293, 33287, 514};
    private int result = 65535;

    public void next(byte i) {
        this.result = CRC_TABLE[(i & 255) ^ (this.result >>> 8)] ^ ((this.result << 8) & 65535);
    }

    public void next(byte[] b) {
        for (byte v : b) {
            next(v);
        }
    }

    public int getResult() {
        return this.result;
    }
}
