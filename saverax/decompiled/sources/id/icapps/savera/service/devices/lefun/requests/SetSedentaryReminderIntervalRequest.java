package id.icapps.savera.service.devices.lefun.requests;

import id.icapps.savera.devices.lefun.commands.SedentaryReminderIntervalCommand;
import id.icapps.savera.service.btle.TransactionBuilder;
import id.icapps.savera.service.devices.lefun.LefunDeviceSupport;
import id.icapps.savera.service.devices.miband.operations.OperationStatus;

/* loaded from: classes10.dex */
public class SetSedentaryReminderIntervalRequest extends Request {
    private int interval;

    public SetSedentaryReminderIntervalRequest(LefunDeviceSupport support, TransactionBuilder builder) {
        super(support, builder);
    }

    public int getInterval() {
        return this.interval;
    }

    public void setInterval(int interval) {
        this.interval = interval;
    }

    @Override // id.icapps.savera.service.devices.lefun.requests.Request
    public byte[] createRequest() {
        SedentaryReminderIntervalCommand cmd = new SedentaryReminderIntervalCommand();
        cmd.setOp((byte) 1);
        cmd.setSedentaryReminderInterval((byte) this.interval);
        return cmd.serialize();
    }

    @Override // id.icapps.savera.service.devices.lefun.requests.Request
    public void handleResponse(byte[] data) {
        SedentaryReminderIntervalCommand cmd = new SedentaryReminderIntervalCommand();
        cmd.deserialize(data);
        if (cmd.getOp() == 1 && !cmd.isSetSuccess()) {
            reportFailure("Could not set sedentary reminder interval");
        }
        this.operationStatus = OperationStatus.FINISHED;
    }

    @Override // id.icapps.savera.service.devices.lefun.requests.Request
    public int getCommandId() {
        return 11;
    }
}
