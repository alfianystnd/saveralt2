package id.icapps.savera.service.devices.lefun.requests;

import id.icapps.savera.devices.lefun.commands.ProfileCommand;
import id.icapps.savera.model.ActivityUser;
import id.icapps.savera.service.btle.TransactionBuilder;
import id.icapps.savera.service.devices.lefun.LefunDeviceSupport;
import id.icapps.savera.service.devices.miband.operations.OperationStatus;

/* loaded from: classes10.dex */
public class SetProfileRequest extends Request {
    private ActivityUser user;

    public SetProfileRequest(LefunDeviceSupport support, TransactionBuilder builder) {
        super(support, builder);
    }

    public ActivityUser getUser() {
        return this.user;
    }

    public void setUser(ActivityUser user) {
        this.user = user;
    }

    @Override // id.icapps.savera.service.devices.lefun.requests.Request
    public byte[] createRequest() {
        ProfileCommand cmd = new ProfileCommand();
        byte b = 1;
        cmd.setOp((byte) 1);
        if (this.user.getGender() == 0) {
            b = 0;
        }
        cmd.setGender(b);
        cmd.setHeight((byte) this.user.getHeightCm());
        cmd.setWeight((byte) this.user.getWeightKg());
        cmd.setAge((byte) this.user.getAge());
        return cmd.serialize();
    }

    @Override // id.icapps.savera.service.devices.lefun.requests.Request
    public void handleResponse(byte[] data) {
        ProfileCommand cmd = new ProfileCommand();
        cmd.deserialize(data);
        if (cmd.getOp() == 1 && !cmd.isSetSuccess()) {
            reportFailure("Could not set profile");
        }
        this.operationStatus = OperationStatus.FINISHED;
    }

    @Override // id.icapps.savera.service.devices.lefun.requests.Request
    public int getCommandId() {
        return 6;
    }
}
