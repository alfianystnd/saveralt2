package id.icapps.savera.deviceevents;

import id.icapps.savera.model.BatteryState;
import java.util.GregorianCalendar;

/* loaded from: classes8.dex */
public class GBDeviceEventBatteryInfo extends GBDeviceEvent {
    public GregorianCalendar lastChargeTime = null;
    public BatteryState state = BatteryState.UNKNOWN;
    public int batteryIndex = 0;
    public int level = 50;
    public int numCharges = -1;
    public float voltage = -1.0f;

    public boolean extendedInfoAvailable() {
        if (this.numCharges != -1 && this.lastChargeTime != null) {
            return true;
        }
        return false;
    }
}
