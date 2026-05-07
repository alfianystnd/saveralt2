package id.icapps.savera.service.devices.qhybrid.requests.misfit;

import android.bluetooth.BluetoothGattCharacteristic;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;

/* loaded from: classes9.dex */
public class ListFilesRequest extends FileRequest {
    public int fileCount = -1;
    public int size = 0;
    private ByteBuffer buffer = null;
    private int length = 0;

    @Override // id.icapps.savera.service.devices.qhybrid.requests.Request
    public void handleResponse(BluetoothGattCharacteristic characteristic) {
        String uuid = characteristic.getUuid().toString();
        byte[] value = characteristic.getValue();
        if (uuid.equals("3dda0004-957f-7d4a-34a6-74696673696d")) {
            this.buffer.put(value, 1, value.length - 1);
            this.length += value.length - 1;
            if ((value[0] & Byte.MIN_VALUE) != 0) {
                ByteBuffer buffer2 = ByteBuffer.wrap(this.buffer.array(), 0, this.length);
                buffer2.order(ByteOrder.LITTLE_ENDIAN);
                this.fileCount = buffer2.get(0);
                this.size = buffer2.getInt(1);
                return;
            }
            return;
        }
        if (uuid.equals("3dda0003-957f-7d4a-34a6-74696673696d")) {
            if (this.buffer == null) {
                this.buffer = ByteBuffer.allocate(128);
            } else {
                this.completed = true;
            }
        }
    }

    @Override // id.icapps.savera.service.devices.qhybrid.requests.misfit.FileRequest, id.icapps.savera.service.devices.qhybrid.requests.Request
    public byte[] getStartSequence() {
        return new byte[]{5};
    }
}
