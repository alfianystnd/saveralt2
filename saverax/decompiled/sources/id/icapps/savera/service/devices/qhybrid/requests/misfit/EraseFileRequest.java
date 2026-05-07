package id.icapps.savera.service.devices.qhybrid.requests.misfit;

import android.bluetooth.BluetoothGattCharacteristic;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;

/* loaded from: classes9.dex */
public class EraseFileRequest extends FileRequest {
    public short deletedHandle;
    public short fileHandle;

    public EraseFileRequest(short handle) {
        this.fileHandle = handle;
        ByteBuffer buffer = createBuffer();
        buffer.putShort(handle);
        this.data = buffer.array();
    }

    @Override // id.icapps.savera.service.devices.qhybrid.requests.Request
    public void handleResponse(BluetoothGattCharacteristic characteristic) {
        super.handleResponse(characteristic);
        if (!characteristic.getUuid().toString().equals(getRequestUUID().toString())) {
            log("wrong descriptor");
            return;
        }
        ByteBuffer buffer = ByteBuffer.wrap(characteristic.getValue());
        buffer.order(ByteOrder.LITTLE_ENDIAN);
        this.deletedHandle = buffer.getShort(1);
        this.status = buffer.get(3);
        log("file " + ((int) this.deletedHandle) + " erased: " + this.status);
    }

    @Override // id.icapps.savera.service.devices.qhybrid.requests.Request
    public int getPayloadLength() {
        return 3;
    }

    @Override // id.icapps.savera.service.devices.qhybrid.requests.misfit.FileRequest, id.icapps.savera.service.devices.qhybrid.requests.Request
    public byte[] getStartSequence() {
        return new byte[]{3};
    }
}
