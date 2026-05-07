package id.icapps.savera.service.devices.qhybrid.requests.fossil.file;

import android.bluetooth.BluetoothGattCharacteristic;
import id.icapps.savera.service.devices.qhybrid.adapter.fossil.FossilWatchAdapter;
import id.icapps.savera.service.devices.qhybrid.file.FileHandle;
import id.icapps.savera.service.devices.qhybrid.requests.fossil.FossilRequest;
import id.icapps.savera.service.devices.qhybrid.requests.fossil_hr.file.ResultCode;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.UUID;
import java.util.zip.CRC32;

/* loaded from: classes9.dex */
public abstract class FileGetRawRequest extends FossilRequest {
    private FossilWatchAdapter adapter;
    private ByteBuffer fileBuffer;
    private byte[] fileData;
    private boolean finished;
    private byte majorHandle;
    private byte minorHandle;

    public abstract void handleFileRawData(byte[] bArr);

    public FileGetRawRequest(byte majorHandle, byte minorHandle, FossilWatchAdapter adapter) {
        this.finished = false;
        this.majorHandle = majorHandle;
        this.minorHandle = minorHandle;
        this.adapter = adapter;
        this.data = createBuffer().put(minorHandle).put(majorHandle).putInt(0).putInt(-1).array();
    }

    public FileGetRawRequest(FileHandle handle, FossilWatchAdapter adapter) {
        this(handle.getMajorHandle(), handle.getMinorHandle(), adapter);
    }

    public FileGetRawRequest(short handle, FossilWatchAdapter adapter) {
        this((byte) ((handle >> 8) & 255), (byte) handle, adapter);
    }

    public FossilWatchAdapter getAdapter() {
        return this.adapter;
    }

    @Override // id.icapps.savera.service.devices.qhybrid.requests.fossil.FossilRequest
    public boolean isFinished() {
        return this.finished;
    }

    @Override // id.icapps.savera.service.devices.qhybrid.requests.Request
    public void handleResponse(BluetoothGattCharacteristic characteristic) {
        byte[] value = characteristic.getValue();
        byte first = value[0];
        if (characteristic.getUuid().toString().equals("3dda0003-957f-7d4a-34a6-74696673696d")) {
            if ((first & 15) == 1) {
                ByteBuffer buffer = ByteBuffer.wrap(value);
                buffer.order(ByteOrder.LITTLE_ENDIAN);
                short minorHandle = buffer.get(1);
                short majorHandle = buffer.get(2);
                int size = buffer.getInt(4);
                byte status = buffer.get(3);
                ResultCode code = ResultCode.fromCode(status);
                if (!code.inidicatesSuccess()) {
                    throw new RuntimeException("FileGet error: " + code + "   (" + ((int) status) + ")");
                }
                if (this.minorHandle != minorHandle) {
                    throw new RuntimeException("minor handle: " + ((int) minorHandle) + "   expected: " + ((int) this.minorHandle));
                }
                if (this.majorHandle != majorHandle) {
                    throw new RuntimeException("major handle: " + ((int) majorHandle) + "   expected: " + ((int) this.majorHandle));
                }
                log("file size: " + size);
                this.fileBuffer = ByteBuffer.allocate(size);
                return;
            }
            if ((first & 15) == 8) {
                this.finished = true;
                ByteBuffer buffer2 = ByteBuffer.wrap(value);
                buffer2.order(ByteOrder.LITTLE_ENDIAN);
                buffer2.getShort(1);
                if (this.minorHandle != this.minorHandle) {
                    throw new RuntimeException("minor handle: " + ((int) this.minorHandle) + "   expected: " + ((int) this.minorHandle));
                }
                if (this.majorHandle != this.majorHandle) {
                    throw new RuntimeException("major handle: " + ((int) this.majorHandle) + "   expected: " + ((int) this.majorHandle));
                }
                CRC32 crc = new CRC32();
                crc.update(this.fileData);
                int crcExpected = buffer2.getInt(8);
                if (((int) crc.getValue()) != crcExpected) {
                    throw new RuntimeException("crc: " + crc.getValue() + "   expected: " + crcExpected);
                }
                handleFileRawData(this.fileData);
                return;
            }
            return;
        }
        if (characteristic.getUuid().toString().equals("3dda0004-957f-7d4a-34a6-74696673696d")) {
            this.fileBuffer.put(value, 1, value.length - 1);
            if ((first & 128) == 128) {
                this.fileData = this.fileBuffer.array();
            }
        }
    }

    @Override // id.icapps.savera.service.devices.qhybrid.requests.fossil.FossilRequest, id.icapps.savera.service.devices.qhybrid.requests.Request
    public UUID getRequestUUID() {
        return UUID.fromString("3dda0003-957f-7d4a-34a6-74696673696d");
    }

    @Override // id.icapps.savera.service.devices.qhybrid.requests.Request
    public byte[] getStartSequence() {
        return new byte[]{1};
    }

    @Override // id.icapps.savera.service.devices.qhybrid.requests.Request
    public int getPayloadLength() {
        return 11;
    }
}
