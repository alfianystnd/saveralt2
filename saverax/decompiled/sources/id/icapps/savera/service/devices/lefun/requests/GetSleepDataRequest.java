package id.icapps.savera.service.devices.lefun.requests;

import id.icapps.savera.devices.lefun.commands.GetSleepDataCommand;
import id.icapps.savera.service.devices.lefun.LefunDeviceSupport;

/* loaded from: classes10.dex */
public class GetSleepDataRequest extends MultiFetchRequest {
    private int daysAgo;

    public GetSleepDataRequest(LefunDeviceSupport support) {
        super(support);
    }

    public int getDaysAgo() {
        return this.daysAgo;
    }

    public void setDaysAgo(int daysAgo) {
        this.daysAgo = daysAgo;
    }

    @Override // id.icapps.savera.service.devices.lefun.requests.Request
    public byte[] createRequest() {
        GetSleepDataCommand cmd = new GetSleepDataCommand();
        cmd.setDaysAgo((byte) this.daysAgo);
        return cmd.serialize();
    }

    @Override // id.icapps.savera.service.devices.lefun.requests.Request
    public void handleResponse(byte[] data) {
        GetSleepDataCommand cmd = new GetSleepDataCommand();
        cmd.deserialize(data);
        if (this.daysAgo != (cmd.getDaysAgo() & 255)) {
            throw new IllegalArgumentException("Mismatching days ago");
        }
        if (this.totalRecords == -1) {
            this.totalRecords = cmd.getTotalRecords() & 255;
        } else if (this.totalRecords != (cmd.getTotalRecords() & 255)) {
            throw new IllegalArgumentException("Total records mismatch");
        }
        if (this.totalRecords != 0) {
            int currentRecord = cmd.getCurrentRecord() & 255;
            if (this.lastRecord + 1 != currentRecord) {
                throw new IllegalArgumentException("Records received out of sequence");
            }
            this.lastRecord = currentRecord;
            getSupport().handleSleepData(cmd);
        } else {
            this.lastRecord = this.totalRecords;
        }
        if (this.lastRecord == this.totalRecords) {
            operationFinished();
        }
    }

    @Override // id.icapps.savera.service.devices.lefun.requests.Request
    public int getCommandId() {
        return 21;
    }

    @Override // id.icapps.savera.service.devices.lefun.requests.MultiFetchRequest
    protected String getOperationName() {
        return "Getting sleep data";
    }
}
