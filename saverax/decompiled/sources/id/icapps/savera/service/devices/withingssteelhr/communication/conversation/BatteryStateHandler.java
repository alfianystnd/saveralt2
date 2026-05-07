package id.icapps.savera.service.devices.withingssteelhr.communication.conversation;

import id.icapps.savera.deviceevents.GBDeviceEventBatteryInfo;
import id.icapps.savera.model.BatteryState;
import id.icapps.savera.service.devices.withingssteelhr.WithingsSteelHRDeviceSupport;
import id.icapps.savera.service.devices.withingssteelhr.communication.datastructures.BatteryValues;
import id.icapps.savera.service.devices.withingssteelhr.communication.message.Message;

/* loaded from: classes12.dex */
public class BatteryStateHandler extends AbstractResponseHandler {
    public BatteryStateHandler(WithingsSteelHRDeviceSupport support) {
        super(support);
    }

    @Override // id.icapps.savera.service.devices.withingssteelhr.communication.conversation.ResponseHandler
    public void handleResponse(Message response) {
        handleBatteryState((BatteryValues) response.getStructureByType(BatteryValues.class));
    }

    private void handleBatteryState(BatteryValues batteryValues) {
        if (batteryValues == null) {
            return;
        }
        GBDeviceEventBatteryInfo batteryInfo = new GBDeviceEventBatteryInfo();
        batteryInfo.level = batteryValues.getPercent();
        switch (batteryValues.getStatus()) {
            case 0:
                batteryInfo.state = BatteryState.BATTERY_CHARGING;
                break;
            case 1:
                batteryInfo.state = BatteryState.BATTERY_LOW;
                break;
            default:
                batteryInfo.state = BatteryState.BATTERY_NORMAL;
                break;
        }
        batteryInfo.voltage = batteryValues.getVolt();
        this.support.evaluateGBDeviceEvent(batteryInfo);
    }
}
