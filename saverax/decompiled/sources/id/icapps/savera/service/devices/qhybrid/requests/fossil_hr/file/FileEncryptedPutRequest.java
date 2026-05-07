package id.icapps.savera.service.devices.qhybrid.requests.fossil_hr.file;

import android.bluetooth.BluetoothGattCharacteristic;
import id.icapps.savera.service.btle.TransactionBuilder;
import id.icapps.savera.service.devices.qhybrid.adapter.fossil_hr.FossilHRWatchAdapter;
import id.icapps.savera.service.devices.qhybrid.requests.fossil.FossilRequest;
import id.icapps.savera.util.C2505GB;
import id.icapps.savera.util.CRC32C;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.UUID;
import java.util.zip.CRC32;
import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;

/* loaded from: classes13.dex */
public class FileEncryptedPutRequest extends FossilRequest implements FileEncryptedInterface {
    private FossilHRWatchAdapter adapter;
    private byte[] file;
    private int fullCRC;
    private short handle;
    private ArrayList<byte[]> packets = new ArrayList<>();
    public UploadState state;

    /* loaded from: classes13.dex */
    public enum UploadState {
        INITIALIZED,
        UPLOADING,
        CLOSING,
        UPLOADED
    }

    public FileEncryptedPutRequest(short handle, byte[] file, FossilHRWatchAdapter adapter) {
        this.handle = handle;
        this.adapter = adapter;
        int fileLength = file.length + 16;
        ByteBuffer buffer = createBuffer();
        buffer.putShort(1, handle);
        buffer.putInt(3, 0);
        buffer.putInt(7, fileLength);
        buffer.putInt(11, fileLength);
        this.data = buffer.array();
        this.file = file;
        this.state = UploadState.INITIALIZED;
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
                    if (value.length == 5 && (value[0] & 15) == 3) {
                        this.state = UploadState.UPLOADING;
                        TransactionBuilder transactionBuilder = new TransactionBuilder("file upload");
                        BluetoothGattCharacteristic uploadCharacteristic = this.adapter.getDeviceSupport().getCharacteristic(UUID.fromString("3dda0004-957f-7d4a-34a6-74696673696d"));
                        prepareFilePackets(this.file);
                        try {
                            SecretKeySpec keySpec = new SecretKeySpec(this.adapter.getSecretKey(), "AES");
                            try {
                                Cipher cipher = Cipher.getInstance("AES/CTR/NoPadding");
                                byte[] fileIV = new byte[16];
                                byte[] phoneRandomNumber = this.adapter.getPhoneRandomNumber();
                                byte[] watchRandomNumber = this.adapter.getWatchRandomNumber();
                                System.arraycopy(phoneRandomNumber, 0, fileIV, 2, 6);
                                System.arraycopy(watchRandomNumber, 0, fileIV, 9, 7);
                                fileIV[7] = (byte) (fileIV[7] + 1);
                                cipher.init(1, keySpec, new IvParameterSpec(fileIV));
                                Iterator<byte[]> it = this.packets.iterator();
                                while (it.hasNext()) {
                                    byte[] packet = it.next();
                                    byte[] result = cipher.doFinal(packet);
                                    transactionBuilder.write(uploadCharacteristic, result);
                                }
                            } catch (Exception e) {
                                C2505GB.toast("error encrypting file", 1, 3, e);
                            }
                            transactionBuilder.queue(this.adapter.getDeviceSupport().getQueue());
                            return;
                        } catch (IllegalAccessException e2) {
                            C2505GB.toast("error getting key: " + e2.getMessage(), 1, 3, e2);
                            return;
                        }
                    }
                    throw new RuntimeException("wrong answer header");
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
                    if (code.inidicatesSuccess()) {
                        this.state = UploadState.UPLOADED;
                        onFilePut(true);
                        log("uploaded file");
                        return;
                    }
                    onFilePut(false);
                    throw new RuntimeException("wrong closing status: " + code + "   (" + ((int) status) + ")");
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
        ByteBuffer buffer = ByteBuffer.allocate(file.length + 12 + 4);
        buffer.order(ByteOrder.LITTLE_ENDIAN);
        buffer.putShort(this.handle);
        buffer.put((byte) 2);
        buffer.put((byte) 0);
        buffer.putInt(0);
        buffer.putInt(file.length);
        buffer.put(file);
        CRC32C crc = new CRC32C();
        crc.update(file, 0, file.length);
        buffer.putInt((int) crc.getValue());
        byte[] data = buffer.array();
        CRC32 fullCRC = new CRC32();
        fullCRC.update(data);
        this.fullCRC = (int) fullCRC.getValue();
        int packetCount = (int) Math.ceil(data.length / maxPacketSize);
        for (int i = 0; i < packetCount; i++) {
            int currentPacketLength = Math.min(maxPacketSize, data.length - (i * maxPacketSize));
            byte[] packet = new byte[currentPacketLength + 1];
            packet[0] = (byte) i;
            System.arraycopy(data, i * maxPacketSize, packet, 1, currentPacketLength);
            this.packets.add(packet);
        }
    }

    public void onFilePut(boolean success) {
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
