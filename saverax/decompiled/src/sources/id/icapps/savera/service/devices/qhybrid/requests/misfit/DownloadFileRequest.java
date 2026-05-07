package id.icapps.savera.service.devices.qhybrid.requests.misfit;

import android.bluetooth.BluetoothGattCharacteristic;
import id.icapps.savera.service.devices.qhybrid.requests.fossil_hr.file.ResultCode;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.zip.CRC32;

/* loaded from: classes9.dex */
public class DownloadFileRequest extends FileRequest {
    ByteBuffer buffer = null;
    public byte[] file = null;
    public int fileHandle;
    public int size;
    public long timeStamp;

    public DownloadFileRequest(short handle) {
        init(handle, 0, 65535);
    }

    public DownloadFileRequest(short handle, int offset, int length) {
        init(handle, offset, length);
    }

    private void init(short handle, int offset, int length) {
        ByteBuffer buffer = createBuffer();
        buffer.putShort(handle);
        buffer.putInt(offset);
        buffer.putInt(length);
        this.data = buffer.array();
        this.fileHandle = handle;
        this.timeStamp = System.currentTimeMillis();
    }

    @Override // id.icapps.savera.service.devices.qhybrid.requests.misfit.FileRequest, id.icapps.savera.service.devices.qhybrid.requests.Request
    public byte[] getStartSequence() {
        return new byte[]{1};
    }

    @Override // id.icapps.savera.service.devices.qhybrid.requests.Request
    public int getPayloadLength() {
        return 11;
    }

    @Override // id.icapps.savera.service.devices.qhybrid.requests.Request
    public void handleResponse(BluetoothGattCharacteristic characteristic) {
        super.handleResponse(characteristic);
        byte[] data = characteristic.getValue();
        if (characteristic.getUuid().toString().equals("3dda0003-957f-7d4a-34a6-74696673696d")) {
            if (this.buffer == null) {
                this.buffer = ByteBuffer.allocate(4096);
                ByteBuffer buffer1 = ByteBuffer.wrap(data);
                buffer1.order(ByteOrder.LITTLE_ENDIAN);
                this.status = buffer1.get(3);
                short realHandle = buffer1.getShort(1);
                ResultCode code = ResultCode.fromCode(this.status);
                if (!code.inidicatesSuccess()) {
                    log("wrong status: " + code + "   (" + this.status + ")");
                    return;
                } else if (realHandle != this.fileHandle) {
                    log("wrong handle: " + ((int) realHandle));
                    this.completed = true;
                    return;
                } else {
                    log("handle: " + ((int) realHandle));
                    return;
                }
            }
            this.completed = true;
            return;
        }
        if (characteristic.getUuid().toString().equals("3dda0004-957f-7d4a-34a6-74696673696d")) {
            this.buffer.put(data, 1, data.length - 1);
            if ((data[0] & Byte.MIN_VALUE) != 0) {
                ByteBuffer buffer12 = ByteBuffer.allocate(this.buffer.position());
                buffer12.put(this.buffer.array(), 0, this.buffer.position());
                buffer12.order(ByteOrder.LITTLE_ENDIAN);
                this.file = buffer12.array();
                CRC32 crc = new CRC32();
                crc.update(this.file, 0, this.file.length - 4);
                this.size = this.file.length;
                log("file content: " + bytesToString(this.file));
                if (crc.getValue() != cutBits(buffer12.getInt(this.size - 4))) {
                    log("checksum invalid    expected: " + buffer12.getInt(this.size - 4) + "   actual: " + crc.getValue());
                }
            }
        }
    }

    long cutBits(int value) {
        return value & 4294967295L;
    }

    private String bytesToString(byte[] bytes) {
        StringBuilder s = new StringBuilder();
        for (byte b : bytes) {
            s.append("0123456789ABCDEF".charAt((b >> 4) & 15));
            s.append("0123456789ABCDEF".charAt((b >> 0) & 15));
        }
        return s.toString();
    }
}
