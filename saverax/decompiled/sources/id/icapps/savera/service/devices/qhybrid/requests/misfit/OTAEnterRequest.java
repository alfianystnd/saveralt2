package id.icapps.savera.service.devices.qhybrid.requests.misfit;

import android.bluetooth.BluetoothGattCharacteristic;
import id.icapps.savera.devices.pebble.PebbleColor;
import id.icapps.savera.service.devices.qhybrid.requests.Request;

/* loaded from: classes9.dex */
public class OTAEnterRequest extends Request {
    public boolean success = false;

    @Override // id.icapps.savera.service.devices.qhybrid.requests.Request
    public byte[] getStartSequence() {
        return new byte[]{2, PebbleColor.Folly, 8};
    }

    @Override // id.icapps.savera.service.devices.qhybrid.requests.Request
    public void handleResponse(BluetoothGattCharacteristic characteristic) {
        byte[] result = characteristic.getValue();
        this.success = result[2] == 9;
    }
}
