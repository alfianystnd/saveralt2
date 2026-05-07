package id.icapps.savera.service.devices.lefun.requests;

import id.icapps.savera.devices.lefun.commands.FeaturesCommand;
import id.icapps.savera.service.btle.TransactionBuilder;
import id.icapps.savera.service.devices.lefun.LefunDeviceSupport;
import id.icapps.savera.service.devices.miband.operations.OperationStatus;

/* loaded from: classes10.dex */
public class SetEnabledFeaturesRequest extends Request {
    private FeaturesCommand cmd;

    public SetEnabledFeaturesRequest(LefunDeviceSupport support, TransactionBuilder builder) {
        super(support, builder);
    }

    public FeaturesCommand getCmd() {
        return this.cmd;
    }

    public void setCmd(FeaturesCommand cmd) {
        this.cmd = cmd;
    }

    @Override // id.icapps.savera.service.devices.lefun.requests.Request
    public byte[] createRequest() {
        this.cmd.setOp((byte) 1);
        return this.cmd.serialize();
    }

    @Override // id.icapps.savera.service.devices.lefun.requests.Request
    public void handleResponse(byte[] data) {
        FeaturesCommand cmd = new FeaturesCommand();
        cmd.deserialize(data);
        if (cmd.getOp() == 1 && !cmd.isSetSuccess()) {
            reportFailure("Could not set enabled features");
        }
        this.operationStatus = OperationStatus.FINISHED;
    }

    @Override // id.icapps.savera.service.devices.lefun.requests.Request
    public int getCommandId() {
        return 8;
    }
}
