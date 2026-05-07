package id.icapps.savera.service.devices.qhybrid.requests.fossil.file;

import android.bluetooth.BluetoothGattCharacteristic;
import id.icapps.savera.service.devices.qhybrid.file.FileHandle;
import id.icapps.savera.service.devices.qhybrid.requests.fossil.FossilRequest;
import id.icapps.savera.service.devices.qhybrid.requests.fossil_hr.file.ResultCode;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;

/* loaded from: classes9.dex */
public class FileDeleteRequest extends FossilRequest {
    private boolean finished;
    private short handle;

    public FileDeleteRequest(short handle) {
        this.finished = false;
        this.handle = handle;
        ByteBuffer buffer = createBuffer();
        buffer.putShort(handle);
        this.data = buffer.array();
    }

    public FileDeleteRequest(FileHandle handle) {
        this(handle.getHandle());
    }

    @Override // id.icapps.savera.service.devices.qhybrid.requests.Request
    public void handleResponse(BluetoothGattCharacteristic characteristic) {
        super.handleResponse(characteristic);
        if (!characteristic.getUuid().toString().equals("3dda0003-957f-7d4a-34a6-74696673696d")) {
            throw new RuntimeException("wrong response UUID");
        }
        byte[] value = characteristic.getValue();
        if (value.length != 4) {
            throw new RuntimeException("wrong response length");
        }
        if (value[0] != -117) {
            throw new RuntimeException("wrong response start");
        }
        ByteBuffer buffer = ByteBuffer.wrap(value);
        buffer.order(ByteOrder.LITTLE_ENDIAN);
        if (buffer.getShort(1) != this.handle) {
            throw new RuntimeException("wrong response handle");
        }
        byte status = buffer.get(3);
        ResultCode code = ResultCode.fromCode(status);
        if (!code.inidicatesSuccess()) {
            throw new RuntimeException("wrong response status: " + code + "(" + ((int) status) + ")");
        }
        this.finished = true;
    }

    @Override // id.icapps.savera.service.devices.qhybrid.requests.fossil.FossilRequest
    public boolean isFinished() {
        return this.finished;
    }

    @Override // id.icapps.savera.service.devices.qhybrid.requests.Request
    public byte[] getStartSequence() {
        return new byte[]{11};
    }

    @Override // id.icapps.savera.service.devices.qhybrid.requests.Request
    public int getPayloadLength() {
        return 3;
    }
}
