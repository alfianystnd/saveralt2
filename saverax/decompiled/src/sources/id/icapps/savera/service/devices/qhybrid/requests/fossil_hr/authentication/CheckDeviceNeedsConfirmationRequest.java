package id.icapps.savera.service.devices.qhybrid.requests.fossil_hr.authentication;

import android.bluetooth.BluetoothGattCharacteristic;

/* loaded from: classes15.dex */
public abstract class CheckDeviceNeedsConfirmationRequest extends AuthenticationRequest {
    private boolean isFinished = false;

    public abstract void onResult(boolean z);

    @Override // id.icapps.savera.service.devices.qhybrid.requests.Request
    public byte[] getStartSequence() {
        return new byte[]{1, 7};
    }

    @Override // id.icapps.savera.service.devices.qhybrid.requests.Request
    public void handleResponse(BluetoothGattCharacteristic characteristic) {
        if (!characteristic.getUuid().equals(getRequestUUID())) {
            throw new RuntimeException("wrong characteristic responded to authentication");
        }
        byte[] value = characteristic.getValue();
        if (value.length != 3) {
            throw new RuntimeException("wrong authentication response length");
        }
        if (value[0] != 3 || value[1] != 7) {
            throw new RuntimeException("wrong authentication response bytes");
        }
        onResult(value[2] == 0);
        this.isFinished = true;
    }

    @Override // id.icapps.savera.service.devices.qhybrid.requests.fossil.FossilRequest
    public boolean isFinished() {
        return this.isFinished;
    }
}
