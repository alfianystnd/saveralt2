package id.icapps.savera.service.devices.lefun.requests;

import id.icapps.savera.devices.lefun.commands.SedentaryReminderIntervalCommand;
import id.icapps.savera.service.btle.TransactionBuilder;
import id.icapps.savera.service.devices.lefun.LefunDeviceSupport;
import id.icapps.savera.service.devices.miband.operations.OperationStatus;

/* loaded from: classes10.dex */
public class GetSedentaryReminderIntervalRequest extends Request {
    public GetSedentaryReminderIntervalRequest(LefunDeviceSupport support, TransactionBuilder builder) {
        super(support, builder);
    }

    @Override // id.icapps.savera.service.devices.lefun.requests.Request
    public byte[] createRequest() {
        SedentaryReminderIntervalCommand cmd = new SedentaryReminderIntervalCommand();
        cmd.setOp((byte) 0);
        return cmd.serialize();
    }

    @Override // id.icapps.savera.service.devices.lefun.requests.Request
    public void handleResponse(byte[] data) {
        SedentaryReminderIntervalCommand cmd = new SedentaryReminderIntervalCommand();
        cmd.deserialize(data);
        if (cmd.getOp() == 0) {
            getSupport().receiveSedentaryReminderIntervalSetting(cmd.getSedentaryReminderInterval() & 255);
        }
        this.operationStatus = OperationStatus.FINISHED;
    }

    @Override // id.icapps.savera.service.devices.lefun.requests.Request
    public int getCommandId() {
        return 11;
    }
}
