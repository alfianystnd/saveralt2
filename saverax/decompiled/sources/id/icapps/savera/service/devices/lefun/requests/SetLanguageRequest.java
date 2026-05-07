package id.icapps.savera.service.devices.lefun.requests;

import id.icapps.savera.devices.lefun.commands.SetLanguageCommand;
import id.icapps.savera.service.btle.TransactionBuilder;
import id.icapps.savera.service.devices.lefun.LefunDeviceSupport;
import id.icapps.savera.service.devices.miband.operations.OperationStatus;

/* loaded from: classes10.dex */
public class SetLanguageRequest extends Request {
    private byte language;

    public SetLanguageRequest(LefunDeviceSupport support, TransactionBuilder builder) {
        super(support, builder);
    }

    public byte getLanguage() {
        return this.language;
    }

    public void setLanguage(byte language) {
        this.language = language;
    }

    @Override // id.icapps.savera.service.devices.lefun.requests.Request
    public byte[] createRequest() {
        SetLanguageCommand cmd = new SetLanguageCommand();
        cmd.setLanguage(this.language);
        return cmd.serialize();
    }

    @Override // id.icapps.savera.service.devices.lefun.requests.Request
    public void handleResponse(byte[] data) {
        SetLanguageCommand cmd = new SetLanguageCommand();
        cmd.deserialize(data);
        if (!cmd.isSetSuccess()) {
            reportFailure("Could not set language");
        }
        this.operationStatus = OperationStatus.FINISHED;
    }

    @Override // id.icapps.savera.service.devices.lefun.requests.Request
    public int getCommandId() {
        return 33;
    }
}
