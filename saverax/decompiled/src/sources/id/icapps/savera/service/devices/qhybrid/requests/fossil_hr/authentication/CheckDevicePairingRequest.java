package id.icapps.savera.service.devices.qhybrid.requests.fossil_hr.authentication;

import android.bluetooth.BluetoothGattCharacteristic;
import id.icapps.savera.service.devices.qhybrid.requests.fossil.FossilRequest;
import java.util.UUID;

/* loaded from: classes15.dex */
public class CheckDevicePairingRequest extends FossilRequest {
    protected boolean isFinished = false;

    @Override // id.icapps.savera.service.devices.qhybrid.requests.Request
    public byte[] getStartSequence() {
        return new byte[]{1, 22};
    }

    @Override // id.icapps.savera.service.devices.qhybrid.requests.Request
    public void handleResponse(BluetoothGattCharacteristic characteristic) {
        if (!characteristic.getUuid().equals(getRequestUUID())) {
            throw new RuntimeException("wrong characteristic responded to pairing");
        }
        byte[] value = characteristic.getValue();
        if (value.length != 3) {
            throw new RuntimeException("wrong pairing response length");
        }
        if (value[0] != 3 || value[1] != 22) {
            throw new RuntimeException("wrong pairing response bytes");
        }
        onResult(value[2] == 1);
        this.isFinished = true;
    }

    public void onResult(boolean confirmationSuccess) {
    }

    @Override // id.icapps.savera.service.devices.qhybrid.requests.fossil.FossilRequest
    public boolean isFinished() {
        return this.isFinished;
    }

    @Override // id.icapps.savera.service.devices.qhybrid.requests.fossil.FossilRequest, id.icapps.savera.service.devices.qhybrid.requests.Request
    public UUID getRequestUUID() {
        return UUID.fromString("3dda0002-957f-7d4a-34a6-74696673696d");
    }
}
