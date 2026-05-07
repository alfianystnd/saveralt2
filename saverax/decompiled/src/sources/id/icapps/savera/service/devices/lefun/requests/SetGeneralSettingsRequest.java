package id.icapps.savera.service.devices.lefun.requests;

import id.icapps.savera.devices.lefun.commands.SettingsCommand;
import id.icapps.savera.service.btle.TransactionBuilder;
import id.icapps.savera.service.devices.lefun.LefunDeviceSupport;
import id.icapps.savera.service.devices.miband.operations.OperationStatus;

/* loaded from: classes10.dex */
public class SetGeneralSettingsRequest extends Request {
    private byte amPm;
    private byte units;

    public SetGeneralSettingsRequest(LefunDeviceSupport support, TransactionBuilder builder) {
        super(support, builder);
    }

    public byte getAmPm() {
        return this.amPm;
    }

    public void setAmPm(byte amPm) {
        this.amPm = amPm;
    }

    public byte getUnits() {
        return this.units;
    }

    public void setUnits(byte units) {
        this.units = units;
    }

    @Override // id.icapps.savera.service.devices.lefun.requests.Request
    public byte[] createRequest() {
        SettingsCommand cmd = new SettingsCommand();
        cmd.setOp((byte) 1);
        cmd.setOption1((byte) -1);
        cmd.setAmPmIndicator(this.amPm);
        cmd.setMeasurementUnit(this.units);
        return cmd.serialize();
    }

    @Override // id.icapps.savera.service.devices.lefun.requests.Request
    public void handleResponse(byte[] data) {
        SettingsCommand cmd = new SettingsCommand();
        cmd.deserialize(data);
        if (cmd.getOp() == 1 && !cmd.isSetSuccess()) {
            reportFailure("Could not set settings");
        }
        this.operationStatus = OperationStatus.FINISHED;
    }

    @Override // id.icapps.savera.service.devices.lefun.requests.Request
    public int getCommandId() {
        return 2;
    }
}
