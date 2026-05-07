package id.icapps.savera.service.devices.lefun.requests;

import id.icapps.savera.devices.lefun.commands.GetPpgDataCommand;
import id.icapps.savera.service.devices.lefun.LefunDeviceSupport;

/* loaded from: classes10.dex */
public class GetPpgDataRequest extends MultiFetchRequest {
    private int ppgType;

    public GetPpgDataRequest(LefunDeviceSupport support) {
        super(support);
    }

    public int getPpgType() {
        return this.ppgType;
    }

    public void setPpgType(int ppgType) {
        this.ppgType = ppgType;
    }

    @Override // id.icapps.savera.service.devices.lefun.requests.Request
    public byte[] createRequest() {
        GetPpgDataCommand cmd = new GetPpgDataCommand();
        cmd.setPpgType(this.ppgType);
        return cmd.serialize();
    }

    @Override // id.icapps.savera.service.devices.lefun.requests.Request
    public void handleResponse(byte[] data) {
        GetPpgDataCommand cmd = new GetPpgDataCommand();
        cmd.deserialize(data);
        if (cmd.getPpgType() != this.ppgType) {
            throw new IllegalArgumentException("Mismatching PPG type");
        }
        if (this.totalRecords == -1) {
            this.totalRecords = cmd.getTotalRecords() & 65535;
        } else if (this.totalRecords != (cmd.getTotalRecords() & 65535)) {
            throw new IllegalArgumentException("Total records mismatch");
        }
        if (this.totalRecords != 0) {
            int currentRecord = cmd.getCurrentRecord() & 65535;
            if (this.lastRecord + 1 != currentRecord) {
                throw new IllegalArgumentException("Records received out of sequence");
            }
            this.lastRecord = currentRecord;
            getSupport().handlePpgData(cmd);
        } else {
            this.lastRecord = this.totalRecords;
        }
        if (this.lastRecord == this.totalRecords) {
            operationFinished();
        }
    }

    @Override // id.icapps.savera.service.devices.lefun.requests.Request
    public int getCommandId() {
        return 17;
    }

    @Override // id.icapps.savera.service.devices.lefun.requests.MultiFetchRequest
    protected String getOperationName() {
        return "Getting PPG data";
    }
}
