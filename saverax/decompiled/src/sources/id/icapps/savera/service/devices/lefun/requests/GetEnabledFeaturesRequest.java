package id.icapps.savera.service.devices.lefun.requests;

import id.icapps.savera.devices.lefun.commands.FeaturesCommand;
import id.icapps.savera.service.btle.TransactionBuilder;
import id.icapps.savera.service.devices.lefun.LefunDeviceSupport;
import id.icapps.savera.service.devices.miband.operations.OperationStatus;

/* loaded from: classes10.dex */
public class GetEnabledFeaturesRequest extends Request {
    public GetEnabledFeaturesRequest(LefunDeviceSupport support, TransactionBuilder builder) {
        super(support, builder);
    }

    @Override // id.icapps.savera.service.devices.lefun.requests.Request
    public byte[] createRequest() {
        FeaturesCommand cmd = new FeaturesCommand();
        cmd.setOp((byte) 0);
        return cmd.serialize();
    }

    @Override // id.icapps.savera.service.devices.lefun.requests.Request
    public void handleResponse(byte[] data) {
        FeaturesCommand cmd = new FeaturesCommand();
        cmd.deserialize(data);
        if (cmd.getOp() == 0) {
            getSupport().receiveEnabledFeaturesSetting(cmd);
        }
        this.operationStatus = OperationStatus.FINISHED;
    }

    @Override // id.icapps.savera.service.devices.lefun.requests.Request
    public int getCommandId() {
        return 8;
    }
}
