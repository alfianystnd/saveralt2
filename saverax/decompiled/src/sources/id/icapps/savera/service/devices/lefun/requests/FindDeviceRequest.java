package id.icapps.savera.service.devices.lefun.requests;

import id.icapps.savera.devices.lefun.commands.FindDeviceCommand;
import id.icapps.savera.service.btle.TransactionBuilder;
import id.icapps.savera.service.devices.lefun.LefunDeviceSupport;
import id.icapps.savera.service.devices.miband.operations.OperationStatus;

/* loaded from: classes10.dex */
public class FindDeviceRequest extends Request {
    public FindDeviceRequest(LefunDeviceSupport support, TransactionBuilder builder) {
        super(support, builder);
    }

    @Override // id.icapps.savera.service.devices.lefun.requests.Request
    public byte[] createRequest() {
        FindDeviceCommand cmd = new FindDeviceCommand();
        return cmd.serialize();
    }

    @Override // id.icapps.savera.service.devices.lefun.requests.Request
    public int getCommandId() {
        return 9;
    }

    @Override // id.icapps.savera.service.devices.lefun.requests.Request
    public void handleResponse(byte[] data) {
        FindDeviceCommand cmd = new FindDeviceCommand();
        cmd.deserialize(data);
        if (!cmd.isSuccess()) {
            reportFailure("Could not initiate find device");
        }
        this.operationStatus = OperationStatus.FINISHED;
    }
}
