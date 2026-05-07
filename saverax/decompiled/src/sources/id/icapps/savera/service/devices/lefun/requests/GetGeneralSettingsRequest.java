package id.icapps.savera.service.devices.lefun.requests;

import id.icapps.savera.devices.lefun.commands.SettingsCommand;
import id.icapps.savera.service.btle.TransactionBuilder;
import id.icapps.savera.service.devices.lefun.LefunDeviceSupport;
import id.icapps.savera.service.devices.miband.operations.OperationStatus;

/* loaded from: classes10.dex */
public class GetGeneralSettingsRequest extends Request {
    public GetGeneralSettingsRequest(LefunDeviceSupport support, TransactionBuilder builder) {
        super(support, builder);
    }

    @Override // id.icapps.savera.service.devices.lefun.requests.Request
    public byte[] createRequest() {
        SettingsCommand cmd = new SettingsCommand();
        cmd.setOp((byte) 0);
        return cmd.serialize();
    }

    @Override // id.icapps.savera.service.devices.lefun.requests.Request
    public void handleResponse(byte[] data) {
        SettingsCommand cmd = new SettingsCommand();
        cmd.deserialize(data);
        if (cmd.getOp() == 0) {
            getSupport().receiveGeneralSettings(cmd.getAmPmIndicator() & 255, cmd.getMeasurementUnit() & 255);
        }
        this.operationStatus = OperationStatus.FINISHED;
    }

    @Override // id.icapps.savera.service.devices.lefun.requests.Request
    public int getCommandId() {
        return 2;
    }
}
