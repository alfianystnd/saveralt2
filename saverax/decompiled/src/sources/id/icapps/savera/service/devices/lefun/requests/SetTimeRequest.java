package id.icapps.savera.service.devices.lefun.requests;

import id.icapps.savera.devices.lefun.commands.TimeCommand;
import id.icapps.savera.service.btle.TransactionBuilder;
import id.icapps.savera.service.devices.lefun.LefunDeviceSupport;
import id.icapps.savera.service.devices.miband.operations.OperationStatus;
import java.util.Calendar;

/* loaded from: classes10.dex */
public class SetTimeRequest extends Request {
    public SetTimeRequest(LefunDeviceSupport support, TransactionBuilder builder) {
        super(support, builder);
    }

    @Override // id.icapps.savera.service.devices.lefun.requests.Request
    public byte[] createRequest() {
        TimeCommand cmd = new TimeCommand();
        Calendar c = Calendar.getInstance();
        cmd.setOp((byte) 1);
        cmd.setYear((byte) (c.get(1) - 2000));
        cmd.setMonth((byte) (c.get(2) + 1));
        cmd.setDay((byte) c.get(5));
        cmd.setHour((byte) c.get(11));
        cmd.setMinute((byte) c.get(12));
        cmd.setSecond((byte) c.get(13));
        return cmd.serialize();
    }

    @Override // id.icapps.savera.service.devices.lefun.requests.Request
    public void handleResponse(byte[] data) {
        TimeCommand cmd = new TimeCommand();
        cmd.deserialize(data);
        if (cmd.getOp() == 1 && !cmd.isSetSuccess()) {
            reportFailure("Could not set time");
        }
        this.operationStatus = OperationStatus.FINISHED;
    }

    @Override // id.icapps.savera.service.devices.lefun.requests.Request
    public int getCommandId() {
        return 4;
    }
}
