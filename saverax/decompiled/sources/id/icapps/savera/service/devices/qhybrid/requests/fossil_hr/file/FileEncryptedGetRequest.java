package id.icapps.savera.service.devices.qhybrid.requests.fossil_hr.file;

import android.bluetooth.BluetoothGattCharacteristic;
import id.icapps.savera.service.devices.qhybrid.adapter.fossil.FossilWatchAdapter;
import id.icapps.savera.service.devices.qhybrid.adapter.fossil_hr.FossilHRWatchAdapter;
import id.icapps.savera.service.devices.qhybrid.requests.fossil.FossilRequest;
import id.icapps.savera.util.C2505GB;
import id.icapps.savera.util.CRC32C;
import id.icapps.savera.util.StringUtils;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.security.InvalidAlgorithmParameterException;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.util.UUID;
import java.util.zip.CRC32;
import javax.crypto.BadPaddingException;
import javax.crypto.Cipher;
import javax.crypto.IllegalBlockSizeException;
import javax.crypto.NoSuchPaddingException;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;

/* loaded from: classes13.dex */
public abstract class FileEncryptedGetRequest extends FossilRequest implements FileEncryptedInterface {
    private FossilHRWatchAdapter adapter;
    private Cipher cipher;
    private ByteBuffer fileBuffer;
    private byte[] fileData;
    int fileSize;
    private boolean finished;
    private int ivIncrementor;
    private SecretKeySpec keySpec;
    private byte majorHandle;
    private byte minorHandle;
    private byte[] originalIv;
    private int packetCount;

    public abstract void handleFileData(byte[] bArr);

    public FileEncryptedGetRequest(byte majorHandle, byte minorHandle, FossilHRWatchAdapter adapter) {
        this.finished = false;
        this.packetCount = 0;
        this.ivIncrementor = 31;
        this.majorHandle = majorHandle;
        this.minorHandle = minorHandle;
        this.adapter = adapter;
        this.data = createBuffer().put(minorHandle).put(majorHandle).putInt(0).putInt(-1).array();
    }

    public FileEncryptedGetRequest(short handle, FossilHRWatchAdapter adapter) {
        this((byte) ((handle >> 8) & 255), (byte) handle, adapter);
    }

    private void initDecryption() {
        try {
            this.cipher = Cipher.getInstance("AES/CTR/NoPadding");
            try {
                this.keySpec = new SecretKeySpec(this.adapter.getSecretKey(), "AES");
                this.originalIv = new byte[16];
                byte[] phoneRandomNumber = this.adapter.getPhoneRandomNumber();
                byte[] watchRandomNumber = this.adapter.getWatchRandomNumber();
                System.arraycopy(phoneRandomNumber, 0, this.originalIv, 2, 6);
                System.arraycopy(watchRandomNumber, 0, this.originalIv, 9, 7);
                byte[] bArr = this.originalIv;
                bArr[7] = (byte) (bArr[7] + 1);
            } catch (IllegalAccessException e) {
                C2505GB.toast("error getting key: " + e.getMessage(), 1, 3, e);
            }
        } catch (NoSuchAlgorithmException | NoSuchPaddingException e2) {
            e2.printStackTrace();
        }
    }

    public FossilWatchAdapter getAdapter() {
        return this.adapter;
    }

    private byte[] incrementIV(byte[] iv, int amount) {
        byte[] incrementedIv = new byte[iv.length];
        System.arraycopy(iv, 0, incrementedIv, 0, iv.length);
        ByteBuffer buffer = ByteBuffer.wrap(incrementedIv);
        int number = buffer.getInt(12);
        buffer.position(12);
        buffer.putInt(number + amount);
        return buffer.array();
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
                initDecryption();
                short minorHandle = buffer.get(1);
                short majorHandle = buffer.get(2);
                this.fileSize = buffer.getInt(4);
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
                log("file size: " + this.fileSize);
                this.fileBuffer = ByteBuffer.allocate(this.fileSize);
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
                CRC32C c = new CRC32C();
                c.update(this.fileData, 0, this.fileData.length);
                int crcExpected = buffer2.getInt(8);
                if (((int) crc.getValue()) != crcExpected) {
                    throw new RuntimeException("crc: " + crc.getValue() + "   expected: " + crcExpected);
                }
                handleFileData(this.fileData);
                return;
            }
            return;
        }
        if (characteristic.getUuid().toString().equals("3dda0004-957f-7d4a-34a6-74696673696d")) {
            byte[] result = null;
            try {
                if (this.packetCount == 1) {
                    int testIvSummand = 30;
                    while (true) {
                        if (testIvSummand >= 48) {
                            break;
                        }
                        byte[] iv = incrementIV(this.originalIv, testIvSummand);
                        this.cipher.init(2, this.keySpec, new IvParameterSpec(iv));
                        result = this.cipher.doFinal(value);
                        int currentLength = (this.fileBuffer.position() + result.length) - 1;
                        byte expectedByte = currentLength == this.fileSize ? (byte) -127 : (byte) 1;
                        if (result[0] == expectedByte) {
                            this.ivIncrementor = testIvSummand;
                            log("iv summand: " + testIvSummand);
                            break;
                        } else {
                            log("no iv summand found");
                            testIvSummand++;
                        }
                    }
                } else {
                    byte[] iv2 = incrementIV(this.originalIv, this.ivIncrementor * this.packetCount);
                    this.cipher.init(2, this.keySpec, new IvParameterSpec(iv2));
                    result = this.cipher.doFinal(value);
                }
                log("decryption result: " + StringUtils.bytesToHex(result));
                this.packetCount++;
                this.fileBuffer.put(result, 1, result.length - 1);
                if ((result[0] & 128) == 128) {
                    this.fileData = this.fileBuffer.array();
                }
            } catch (InvalidAlgorithmParameterException | InvalidKeyException | BadPaddingException | IllegalBlockSizeException e) {
                e.printStackTrace();
                throw new RuntimeException(e);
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
