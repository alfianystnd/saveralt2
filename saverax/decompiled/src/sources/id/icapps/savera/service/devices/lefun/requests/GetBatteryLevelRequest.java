package id.icapps.savera.service.devices.lefun.requests;

import id.icapps.savera.deviceevents.GBDeviceEventBatteryInfo;
import id.icapps.savera.devices.lefun.commands.GetBatteryLevelCommand;
import id.icapps.savera.service.btle.TransactionBuilder;
import id.icapps.savera.service.devices.lefun.LefunDeviceSupport;
import id.icapps.savera.service.devices.miband.operations.OperationStatus;

/* loaded from: classes10.dex */
public class GetBatteryLevelRequest extends Request {
    public GetBatteryLevelRequest(LefunDeviceSupport support, TransactionBuilder builder) {
        super(support, builder);
    }

    @Override // id.icapps.savera.service.devices.lefun.requests.Request
    public byte[] createRequest() {
        GetBatteryLevelCommand cmd = new GetBatteryLevelCommand();
        return cmd.serialize();
    }

    @Override // id.icapps.savera.service.devices.lefun.requests.Request
    public void handleResponse(byte[] data) {
        GetBatteryLevelCommand cmd = new GetBatteryLevelCommand();
        cmd.deserialize(data);
        GBDeviceEventBatteryInfo batteryInfo = new GBDeviceEventBatteryInfo();
        batteryInfo.level = (short) (cmd.getBatteryLevel() & 255);
        getSupport().evaluateGBDeviceEvent(batteryInfo);
        this.operationStatus = OperationStatus.FINISHED;
    }

    @Override // id.icapps.savera.service.devices.lefun.requests.Request
    public int getCommandId() {
        return 3;
    }
}
