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
public abstract class FileLookupRequest extends FossilRequest {
    private FossilWatchAdapter adapter;
    private ByteBuffer fileBuffer;
    private byte[] fileData;
    private byte fileType;
    private short handle = -1;
    protected boolean finished = false;

    /* loaded from: classes9.dex */
    public enum FILE_LOOKUP_ERROR {
        FILE_EMPTY
    }

    public abstract void handleFileLookup(short s);

    public abstract void handleFileLookupError(FILE_LOOKUP_ERROR file_lookup_error);

    public FileLookupRequest(FileHandle fileHandle, FossilWatchAdapter adapter) {
        this.fileType = fileHandle.getMajorHandle();
        this.adapter = adapter;
        this.data = createBuffer().put(this.fileType).array();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public FossilWatchAdapter getAdapter() {
        return this.adapter;
    }

    public short getHandle() {
        if (!this.finished) {
            throw new UnsupportedOperationException("File lookup not finished");
        }
        return this.handle;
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
            if ((first & 15) == 2) {
                ByteBuffer buffer = ByteBuffer.wrap(value);
                buffer.order(ByteOrder.LITTLE_ENDIAN);
                buffer.getShort(1);
                int size = buffer.getInt(4);
                byte status = buffer.get(3);
                ResultCode code = ResultCode.fromCode(status);
                if (!code.inidicatesSuccess()) {
                    throw new RuntimeException("file lookup error: " + code + "   (" + ((int) status) + ")");
                }
                log("file size: " + size);
                if (size == 0) {
                    handleFileLookupError(FILE_LOOKUP_ERROR.FILE_EMPTY);
                    this.finished = true;
                    return;
                } else {
                    this.fileBuffer = ByteBuffer.allocate(size);
                    return;
                }
            }
            if ((first & 15) == 8) {
                this.finished = true;
                ByteBuffer buffer2 = ByteBuffer.wrap(value);
                buffer2.order(ByteOrder.LITTLE_ENDIAN);
                CRC32 crc = new CRC32();
                crc.update(this.fileData);
                int crcExpected = buffer2.getInt(8);
                if (((int) crc.getValue()) != crcExpected) {
                    throw new RuntimeException("handle: " + ((int) this.handle) + "   expected: " + ((int) this.handle));
                }
                ByteBuffer dataBuffer = ByteBuffer.wrap(this.fileData);
                dataBuffer.order(ByteOrder.LITTLE_ENDIAN);
                this.handle = dataBuffer.getShort(0);
                handleFileLookup(this.handle);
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
        return new byte[]{2, -1};
    }

    @Override // id.icapps.savera.service.devices.qhybrid.requests.Request
    public int getPayloadLength() {
        return 3;
    }
}
