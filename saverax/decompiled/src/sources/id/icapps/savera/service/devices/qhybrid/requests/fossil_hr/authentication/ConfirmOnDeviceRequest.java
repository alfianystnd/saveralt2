package id.icapps.savera.service.devices.qhybrid.requests.fossil_hr.authentication;

import android.bluetooth.BluetoothGattCharacteristic;
import id.icapps.savera.devices.makibeshr3.MakibesHR3Constants;

/* loaded from: classes15.dex */
public class ConfirmOnDeviceRequest extends AuthenticationRequest {
    protected boolean isFinished = false;

    @Override // id.icapps.savera.service.devices.qhybrid.requests.Request
    public byte[] getStartSequence() {
        return new byte[]{2, 6, 48, MakibesHR3Constants.CMD_SET_SEDENTARY_REMINDER, 0, 0, 0};
    }

    @Override // id.icapps.savera.service.devices.qhybrid.requests.Request
    public void handleResponse(BluetoothGattCharacteristic characteristic) {
        if (!characteristic.getUuid().equals(getRequestUUID())) {
            throw new RuntimeException("wrong characteristic responded to authentication");
        }
        byte[] value = characteristic.getValue();
        if (value.length != 4) {
            throw new RuntimeException("wrong authentication response length");
        }
        if (value[0] != 3 || value[1] != 6 || value[2] != 0) {
            throw new RuntimeException("wrong authentication response bytes");
        }
        onResult(value[3] == 1);
        this.isFinished = true;
    }

    public void onResult(boolean confirmationSuccess) {
    }

    @Override // id.icapps.savera.service.devices.qhybrid.requests.fossil.FossilRequest
    public boolean isFinished() {
        return this.isFinished;
    }
}
