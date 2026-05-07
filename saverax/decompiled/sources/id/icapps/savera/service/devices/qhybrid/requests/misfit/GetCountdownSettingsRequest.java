package id.icapps.savera.service.devices.qhybrid.requests.misfit;

import android.bluetooth.BluetoothGattCharacteristic;
import id.icapps.savera.service.devices.qhybrid.requests.Request;
import java.nio.ByteBuffer;

/* loaded from: classes9.dex */
public class GetCountdownSettingsRequest extends Request {
    @Override // id.icapps.savera.service.devices.qhybrid.requests.Request
    public byte[] getStartSequence() {
        return new byte[]{1, 19, 1};
    }

    @Override // id.icapps.savera.service.devices.qhybrid.requests.Request
    public void handleResponse(BluetoothGattCharacteristic characteristic) {
        byte[] value = characteristic.getValue();
        if (value.length != 14) {
            return;
        }
        ByteBuffer buffer = ByteBuffer.wrap(value);
        m629j(buffer.getInt(3));
        m629j(buffer.getInt(7));
        byte progress = buffer.get(13);
        buffer.getShort(11);
        log("progress: " + ((int) progress));
    }

    /* renamed from: j */
    public static long m629j(int n) {
        if (n < 0) {
            return n + 4294967296L;
        }
        return n;
    }
}
