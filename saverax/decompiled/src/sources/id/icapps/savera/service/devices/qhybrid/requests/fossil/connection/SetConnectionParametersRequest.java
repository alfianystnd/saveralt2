package id.icapps.savera.service.devices.qhybrid.requests.fossil.connection;

import android.bluetooth.BluetoothGattCharacteristic;
import id.icapps.savera.devices.hplus.HPlusConstants;
import id.icapps.savera.service.devices.qhybrid.requests.fossil.FossilRequest;
import java.util.UUID;

/* loaded from: classes16.dex */
public class SetConnectionParametersRequest extends FossilRequest {
    private boolean finished = false;

    @Override // id.icapps.savera.service.devices.qhybrid.requests.fossil.FossilRequest
    public boolean isFinished() {
        return this.finished;
    }

    @Override // id.icapps.savera.service.devices.qhybrid.requests.fossil.FossilRequest, id.icapps.savera.service.devices.qhybrid.requests.Request
    public UUID getRequestUUID() {
        return UUID.fromString("3dda0002-957f-7d4a-34a6-74696673696d");
    }

    @Override // id.icapps.savera.service.devices.qhybrid.requests.Request
    public void handleResponse(BluetoothGattCharacteristic characteristic) {
        super.handleResponse(characteristic);
        this.finished = true;
    }

    @Override // id.icapps.savera.service.devices.qhybrid.requests.Request
    public byte[] getStartSequence() {
        return new byte[]{2, 9, 12, 0, 12, 0, HPlusConstants.CMD_SET_GENDER, 0, 88, 2};
    }

    @Override // id.icapps.savera.service.devices.qhybrid.requests.Request
    public boolean isBasicRequest() {
        return false;
    }
}
