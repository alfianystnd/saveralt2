package id.icapps.savera.service.devices.lefun.requests;

import id.icapps.savera.devices.lefun.commands.StartPpgSensingCommand;
import id.icapps.savera.service.btle.TransactionBuilder;
import id.icapps.savera.service.devices.lefun.LefunDeviceSupport;
import id.icapps.savera.service.devices.miband.operations.OperationStatus;

/* loaded from: classes10.dex */
public class StartPpgRequest extends Request {
    int ppgType;

    public StartPpgRequest(LefunDeviceSupport support, TransactionBuilder builder) {
        super(support, builder);
    }

    public int getPpgType() {
        return this.ppgType;
    }

    public void setPpgType(int ppgType) {
        this.ppgType = ppgType;
    }

    @Override // id.icapps.savera.service.devices.lefun.requests.Request
    public byte[] createRequest() {
        StartPpgSensingCommand cmd = new StartPpgSensingCommand();
        cmd.setPpgType(this.ppgType);
        return cmd.serialize();
    }

    @Override // id.icapps.savera.service.devices.lefun.requests.Request
    public int getCommandId() {
        return 15;
    }

    @Override // id.icapps.savera.service.devices.lefun.requests.Request
    public void handleResponse(byte[] data) {
        StartPpgSensingCommand cmd = new StartPpgSensingCommand();
        cmd.deserialize(data);
        if (!cmd.isSetSuccess() || cmd.getPpgType() != this.ppgType) {
            reportFailure("Could not start PPG sensing");
        }
        this.operationStatus = OperationStatus.FINISHED;
    }
}
