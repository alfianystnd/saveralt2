package id.icapps.savera.service.devices.qc35;

import android.content.SharedPreferences;
import id.icapps.savera.GBApplication;
import id.icapps.savera.activities.devicesettings.DeviceSettingsPreferenceConst;
import id.icapps.savera.deviceevents.GBDeviceEvent;
import id.icapps.savera.deviceevents.GBDeviceEventBatteryInfo;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.BatteryState;
import id.icapps.savera.service.serial.GBDeviceProtocol;
import id.icapps.savera.util.StringUtils;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes6.dex */
public class QC35Protocol extends GBDeviceProtocol {
    Logger logger;

    /* JADX INFO: Access modifiers changed from: protected */
    public QC35Protocol(GBDevice device) {
        super(device);
        this.logger = LoggerFactory.getLogger(getClass());
    }

    @Override // id.icapps.savera.service.serial.GBDeviceProtocol
    public GBDeviceEvent[] decodeResponse(byte[] responseData) {
        this.logger.debug("response: {}", StringUtils.bytesToHex(responseData));
        ArrayList<GBDeviceEvent> events = new ArrayList<>();
        ByteBuffer buffer = ByteBuffer.wrap(responseData);
        while (buffer.remaining() > 0) {
            int first = buffer.get();
            int second = buffer.get();
            int third = buffer.get();
            int length = buffer.get();
            byte[] data = new byte[length];
            buffer.get(data);
            if (first == 2 && second == 2 && third == 3) {
                GBDeviceEventBatteryInfo batteryInfo = new GBDeviceEventBatteryInfo();
                batteryInfo.level = data[0];
                batteryInfo.state = BatteryState.BATTERY_NORMAL;
                events.add(batteryInfo);
            }
        }
        return (GBDeviceEvent[]) events.toArray(new GBDeviceEvent[0]);
    }

    @Override // id.icapps.savera.service.serial.GBDeviceProtocol
    public byte[] encodeTestNewFunction() {
        return new byte[]{2, 2, 1, 0};
    }

    @Override // id.icapps.savera.service.serial.GBDeviceProtocol
    public byte[] encodeSendConfiguration(String config) {
        SharedPreferences prefs = GBApplication.getDeviceSpecificSharedPrefs(getDevice().getAddress());
        if (config.equals(DeviceSettingsPreferenceConst.PREF_QC35_NOISE_CANCELLING_LEVEL)) {
            int level = prefs.getInt(config, 0);
            if (level == 2) {
                level = 1;
            } else if (level == 1) {
                level = 3;
            }
            return new byte[]{1, 6, 2, 1, (byte) level};
        }
        return null;
    }
}
