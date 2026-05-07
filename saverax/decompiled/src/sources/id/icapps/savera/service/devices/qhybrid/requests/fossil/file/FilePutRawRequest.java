package id.icapps.savera.service.devices.qhybrid.requests.fossil.file;

import android.bluetooth.BluetoothGattCharacteristic;
import id.icapps.savera.service.btle.TransactionBuilder;
import id.icapps.savera.service.devices.qhybrid.adapter.fossil.FossilWatchAdapter;
import id.icapps.savera.service.devices.qhybrid.file.FileHandle;
import id.icapps.savera.service.devices.qhybrid.requests.fossil.FossilRequest;
import id.icapps.savera.service.devices.qhybrid.requests.fossil_hr.file.ResultCode;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.ArrayList;
import java.util.UUID;
import java.util.zip.CRC32;

/* loaded from: classes9.dex */
public class FilePutRawRequest extends FossilRequest {
    private FossilWatchAdapter adapter;
    byte[] file;
    int fullCRC;
    private short handle;
    public ArrayList<byte[]> packets;
    public UploadState state;

    /* loaded from: classes9.dex */
    public enum UploadState {
        INITIALIZED,
        UPLOADING,
        CLOSING,
        UPLOADED
    }

    public FilePutRawRequest(short handle, byte[] file, FossilWatchAdapter adapter) {
        this.packets = new ArrayList<>();
        this.handle = handle;
        this.adapter = adapter;
        int fileLength = file.length;
        ByteBuffer buffer = createBuffer();
        buffer.putShort(1, handle);
        buffer.putInt(3, 0);
        buffer.putInt(7, fileLength);
        buffer.putInt(11, fileLength);
        this.data = buffer.array();
        this.file = file;
        this.state = UploadState.INITIALIZED;
    }

    public FilePutRawRequest(FileHandle handle, byte[] file, FossilWatchAdapter adapter) {
        this(handle.getHandle(), file, adapter);
    }

    public short getHandle() {
        return this.handle;
    }

    @Override // id.icapps.savera.service.devices.qhybrid.requests.Request
    public void handleResponse(BluetoothGattCharacteristic characteristic) {
        byte[] value = characteristic.getValue();
        if (characteristic.getUuid().toString().equals("3dda0003-957f-7d4a-34a6-74696673696d")) {
            int responseType = value[0] & 15;
            log("response: " + responseType);
            switch (responseType) {
                case 3:
                    if (value.length != 5 || (value[0] & 15) != 3) {
                        throw new RuntimeException("wrong answer header");
                    }
                    this.state = UploadState.UPLOADING;
                    TransactionBuilder transactionBuilder = new TransactionBuilder("file upload");
                    BluetoothGattCharacteristic uploadCharacteristic = this.adapter.getDeviceSupport().getCharacteristic(UUID.fromString("3dda0004-957f-7d4a-34a6-74696673696d"));
                    prepareFilePackets(this.file);
                    int packetCount = this.packets.size();
                    for (int i = 0; i < packetCount; i++) {
                        byte[] packet = this.packets.get(i);
                        transactionBuilder.write(uploadCharacteristic, packet);
                        onPacketWritten(transactionBuilder, i, packetCount);
                    }
                    transactionBuilder.queue(this.adapter.getDeviceSupport().getQueue());
                    return;
                case 4:
                    if (value.length == 9) {
                        return;
                    }
                    if (value.length != 4 || (value[0] & 15) != 4) {
                        throw new RuntimeException("wrong file closing header");
                    }
                    ByteBuffer buffer = ByteBuffer.wrap(value);
                    buffer.order(ByteOrder.LITTLE_ENDIAN);
                    short handle = buffer.getShort(1);
                    if (handle != this.handle) {
                        onFilePut(false);
                        throw new RuntimeException("wrong file closing handle");
                    }
                    byte status = buffer.get(3);
                    ResultCode code = ResultCode.fromCode(status);
                    if (!code.inidicatesSuccess()) {
                        onFilePut(false);
                        throw new RuntimeException("wrong closing status: " + code + "   (" + ((int) status) + ")");
                    }
                    this.state = UploadState.UPLOADED;
                    onFilePut(true);
                    log("uploaded file");
                    return;
                case 5:
                case 6:
                case 7:
                default:
                    return;
                case 8:
                    if (value.length == 4) {
                        return;
                    }
                    ByteBuffer buffer2 = ByteBuffer.wrap(value);
                    buffer2.order(ByteOrder.LITTLE_ENDIAN);
                    short handle2 = buffer2.getShort(1);
                    int crc = buffer2.getInt(8);
                    byte status2 = value[3];
                    ResultCode code2 = ResultCode.fromCode(status2);
                    if (!code2.inidicatesSuccess()) {
                        throw new RuntimeException("upload status: " + code2 + "   (" + ((int) status2) + ")");
                    }
                    if (handle2 != this.handle) {
                        throw new RuntimeException("wrong response handle");
                    }
                    if (crc != this.fullCRC) {
                        throw new RuntimeException("file upload exception: wrong crc");
                    }
                    ByteBuffer buffer22 = ByteBuffer.allocate(3);
                    buffer22.order(ByteOrder.LITTLE_ENDIAN);
                    buffer22.put((byte) 4);
                    buffer22.putShort(this.handle);
                    new TransactionBuilder("file close").write(this.adapter.getDeviceSupport().getCharacteristic(UUID.fromString("3dda0003-957f-7d4a-34a6-74696673696d")), buffer22.array()).queue(this.adapter.getDeviceSupport().getQueue());
                    this.state = UploadState.CLOSING;
                    return;
                case 9:
                    onFilePut(false);
                    throw new RuntimeException("file put timeout");
            }
        }
    }

    @Override // id.icapps.savera.service.devices.qhybrid.requests.fossil.FossilRequest
    public boolean isFinished() {
        return this.state == UploadState.UPLOADED;
    }

    private void prepareFilePackets(byte[] file) {
        int maxPacketSize = this.adapter.getMTU() - 4;
        CRC32 fullCRC = new CRC32();
        fullCRC.update(file);
        this.fullCRC = (int) fullCRC.getValue();
        int packetCount = (int) Math.ceil(file.length / maxPacketSize);
        for (int i = 0; i < packetCount; i++) {
            int currentPacketLength = Math.min(maxPacketSize, file.length - (i * maxPacketSize));
            byte[] packet = new byte[currentPacketLength + 1];
            packet[0] = (byte) i;
            System.arraycopy(file, i * maxPacketSize, packet, 1, currentPacketLength);
            this.packets.add(packet);
        }
    }

    public void onFilePut(boolean success) {
    }

    public void onPacketWritten(TransactionBuilder transactionBuilder, int packetNr, int packetCount) {
    }

    @Override // id.icapps.savera.service.devices.qhybrid.requests.Request
    public byte[] getStartSequence() {
        return new byte[]{3};
    }

    @Override // id.icapps.savera.service.devices.qhybrid.requests.Request
    public int getPayloadLength() {
        return 15;
    }

    @Override // id.icapps.savera.service.devices.qhybrid.requests.fossil.FossilRequest, id.icapps.savera.service.devices.qhybrid.requests.Request
    public UUID getRequestUUID() {
        return UUID.fromString("3dda0003-957f-7d4a-34a6-74696673696d");
    }
}
