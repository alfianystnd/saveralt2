package id.icapps.savera.service.devices.qhybrid.requests.misfit;

import android.bluetooth.BluetoothGattCharacteristic;
import id.icapps.savera.service.devices.qhybrid.requests.Request;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;

/* loaded from: classes9.dex */
public class ActivityPointGetRequest extends Request {
    public int activityPoint;

    @Override // id.icapps.savera.service.devices.qhybrid.requests.Request
    public byte[] getStartSequence() {
        return new byte[]{1, 6};
    }

    @Override // id.icapps.savera.service.devices.qhybrid.requests.Request
    public void handleResponse(BluetoothGattCharacteristic characteristic) {
        super.handleResponse(characteristic);
        byte[] value = characteristic.getValue();
        if (value.length != 6) {
            return;
        }
        ByteBuffer wrap = ByteBuffer.wrap(value);
        wrap.order(ByteOrder.LITTLE_ENDIAN);
        this.activityPoint = wrap.getInt(2) >> 8;
    }
}
