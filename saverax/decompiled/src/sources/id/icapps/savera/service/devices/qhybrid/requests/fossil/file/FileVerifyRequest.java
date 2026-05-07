package id.icapps.savera.service.devices.qhybrid.requests.fossil.file;

import android.bluetooth.BluetoothGattCharacteristic;
import id.icapps.savera.service.devices.qhybrid.file.FileHandle;
import id.icapps.savera.service.devices.qhybrid.requests.fossil.FossilRequest;
import id.icapps.savera.service.devices.qhybrid.requests.fossil_hr.file.ResultCode;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;

/* loaded from: classes9.dex */
public class FileVerifyRequest extends FossilRequest {
    private FileHandle handle;
    private boolean isFinished = false;

    public FileVerifyRequest(FileHandle fileHandle) {
        this.handle = fileHandle;
        ByteBuffer buffer = createBuffer();
        buffer.putShort(fileHandle.getHandle());
        this.data = buffer.array();
    }

    public FileHandle getHandle() {
        return this.handle;
    }

    @Override // id.icapps.savera.service.devices.qhybrid.requests.Request
    public void handleResponse(BluetoothGattCharacteristic characteristic) {
        super.handleResponse(characteristic);
        if (!characteristic.getUuid().toString().equals(getRequestUUID().toString())) {
            throw new RuntimeException("wrong response UUID");
        }
        byte[] value = characteristic.getValue();
        byte type = (byte) (value[0] & 15);
        if (type == 10) {
            return;
        }
        if (type == 4) {
            if (value.length != 4) {
                throw new RuntimeException("wrong response length");
            }
            ByteBuffer buffer = ByteBuffer.wrap(value);
            buffer.order(ByteOrder.LITTLE_ENDIAN);
            if (this.handle.getHandle() != buffer.getShort(1)) {
                throw new RuntimeException("wrong response handle");
            }
            byte status = buffer.get(3);
            ResultCode code = ResultCode.fromCode(status);
            if (!code.inidicatesSuccess()) {
                throw new RuntimeException("wrong response status: " + code + "   (" + ((int) status) + ")");
            }
            this.isFinished = true;
            onPrepare();
            return;
        }
        throw new RuntimeException("wrong response type");
    }

    public void onPrepare() {
    }

    @Override // id.icapps.savera.service.devices.qhybrid.requests.Request
    public byte[] getStartSequence() {
        return new byte[]{4};
    }

    @Override // id.icapps.savera.service.devices.qhybrid.requests.Request
    public int getPayloadLength() {
        return 3;
    }

    @Override // id.icapps.savera.service.devices.qhybrid.requests.fossil.FossilRequest
    public boolean isFinished() {
        return this.isFinished;
    }
}
