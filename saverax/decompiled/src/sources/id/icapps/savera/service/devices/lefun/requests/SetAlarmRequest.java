package id.icapps.savera.service.devices.lefun.requests;

import id.icapps.savera.devices.lefun.commands.AlarmCommand;
import id.icapps.savera.service.btle.TransactionBuilder;
import id.icapps.savera.service.devices.lefun.LefunDeviceSupport;
import id.icapps.savera.service.devices.miband.operations.OperationStatus;

/* loaded from: classes10.dex */
public class SetAlarmRequest extends Request {
    private int dayOfWeek;
    private boolean enabled;
    private int hour;
    private int index;
    private int minute;

    public SetAlarmRequest(LefunDeviceSupport support, TransactionBuilder builder) {
        super(support, builder);
    }

    public int getIndex() {
        return this.index;
    }

    public void setIndex(int index) {
        this.index = index;
    }

    public boolean isEnabled() {
        return this.enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public int getDayOfWeek() {
        return this.dayOfWeek;
    }

    public void setDayOfWeek(int dayOfWeek) {
        this.dayOfWeek = dayOfWeek;
    }

    public int getHour() {
        return this.hour;
    }

    public void setHour(int hour) {
        this.hour = hour;
    }

    public int getMinute() {
        return this.minute;
    }

    public void setMinute(int minute) {
        this.minute = minute;
    }

    @Override // id.icapps.savera.service.devices.lefun.requests.Request
    public byte[] createRequest() {
        AlarmCommand cmd = new AlarmCommand();
        cmd.setOp((byte) 1);
        cmd.setIndex((byte) this.index);
        cmd.setEnabled(this.enabled);
        cmd.setNumOfSnoozes((byte) 0);
        cmd.setHour((byte) this.hour);
        cmd.setMinute((byte) this.minute);
        for (int i = 0; i < 6; i++) {
            if ((this.dayOfWeek & (1 << i)) != 0) {
                cmd.setDayOfWeek(i + 1, true);
            }
        }
        int i2 = this.dayOfWeek;
        if ((i2 & 64) != 0) {
            cmd.setDayOfWeek(0, true);
        }
        return cmd.serialize();
    }

    @Override // id.icapps.savera.service.devices.lefun.requests.Request
    public void handleResponse(byte[] data) {
        AlarmCommand cmd = new AlarmCommand();
        cmd.deserialize(data);
        if (cmd.getOp() != 1 || cmd.getIndex() != this.index || !cmd.isSetSuccess()) {
            reportFailure("Could not set alarm");
        }
        this.operationStatus = OperationStatus.FINISHED;
    }

    @Override // id.icapps.savera.service.devices.lefun.requests.Request
    public int getCommandId() {
        return 5;
    }
}
