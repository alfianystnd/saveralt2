package id.icapps.savera.service.devices.qhybrid.requests.fossil_hr.authentication;

import android.bluetooth.BluetoothGattCharacteristic;
import id.icapps.savera.service.btle.TransactionBuilder;
import id.icapps.savera.service.devices.qhybrid.adapter.fossil_hr.FossilHRWatchAdapter;
import id.icapps.savera.service.devices.qhybrid.requests.fossil_hr.file.ResultCode;
import java.nio.ByteBuffer;
import java.security.InvalidAlgorithmParameterException;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.util.Random;
import javax.crypto.BadPaddingException;
import javax.crypto.Cipher;
import javax.crypto.IllegalBlockSizeException;
import javax.crypto.NoSuchPaddingException;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;

/* loaded from: classes15.dex */
public class VerifyPrivateKeyRequest extends AuthenticationRequest {
    private final FossilHRWatchAdapter adapter;
    private boolean isFinished = false;
    private byte[] key;
    private byte[] randomPhoneNumber;

    public VerifyPrivateKeyRequest(byte[] key, FossilHRWatchAdapter adapter) {
        this.adapter = adapter;
        this.key = key;
    }

    @Override // id.icapps.savera.service.devices.qhybrid.requests.Request
    public void handleResponse(BluetoothGattCharacteristic characteristic) {
        super.handleResponse(characteristic);
        byte[] value = characteristic.getValue();
        ByteBuffer buffer = ByteBuffer.wrap(value);
        if (value[1] != 1) {
            if (value[1] == 2) {
                ResultCode code = ResultCode.fromCode(value[2]);
                handleAuthenticationResult(code.inidicatesSuccess());
                if (!code.inidicatesSuccess()) {
                    throw new RuntimeException("Authentication error: " + code + "   (" + ((int) value[2]) + ")");
                }
                this.isFinished = true;
                return;
            }
            return;
        }
        try {
            byte[] bytesToDecrypt = new byte[16];
            buffer.position(4);
            buffer.get(bytesToDecrypt, 0, 16);
            SecretKeySpec keySpec = new SecretKeySpec(this.key, "AES");
            Cipher cipher = Cipher.getInstance("AES/CBC/NoPadding");
            cipher.init(2, keySpec, new IvParameterSpec(new byte[]{0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0}));
            byte[] result = cipher.doFinal(bytesToDecrypt);
            byte[] bytesToEncrypt = new byte[16];
            System.arraycopy(result, 0, bytesToEncrypt, 8, 8);
            System.arraycopy(result, 8, bytesToEncrypt, 0, 8);
            byte[] watchRandomNumber = new byte[8];
            System.arraycopy(result, 0, watchRandomNumber, 0, 8);
            this.adapter.setWatchRandomNumber(watchRandomNumber);
            this.adapter.setPhoneRandomNumber(this.randomPhoneNumber);
            Cipher cipher2 = Cipher.getInstance("AES/CBC/NoPadding");
            cipher2.init(1, keySpec, new IvParameterSpec(new byte[]{0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0}));
            byte[] result2 = cipher2.doFinal(bytesToEncrypt);
            byte[] payload = new byte[19];
            payload[0] = 2;
            payload[1] = 2;
            payload[2] = 1;
            System.arraycopy(result2, 0, payload, 3, 16);
            try {
                new TransactionBuilder("send encrypted random numbers").write(characteristic, payload).queue(this.adapter.getDeviceSupport().getQueue());
            } catch (InvalidAlgorithmParameterException e) {
                e = e;
                throw new RuntimeException(e);
            } catch (InvalidKeyException e2) {
                e = e2;
                throw new RuntimeException(e);
            } catch (NoSuchAlgorithmException e3) {
                e = e3;
                throw new RuntimeException(e);
            } catch (BadPaddingException e4) {
                e = e4;
                throw new RuntimeException(e);
            } catch (IllegalBlockSizeException e5) {
                e = e5;
                throw new RuntimeException(e);
            } catch (NoSuchPaddingException e6) {
                e = e6;
                throw new RuntimeException(e);
            }
        } catch (InvalidAlgorithmParameterException | InvalidKeyException | NoSuchAlgorithmException | BadPaddingException | IllegalBlockSizeException | NoSuchPaddingException e7) {
            e = e7;
        }
    }

    protected void handleAuthenticationResult(boolean success) {
    }

    @Override // id.icapps.savera.service.devices.qhybrid.requests.fossil.FossilRequest
    public boolean isFinished() {
        return this.isFinished;
    }

    @Override // id.icapps.savera.service.devices.qhybrid.requests.Request
    public byte[] getStartSequence() {
        ByteBuffer buffer = ByteBuffer.allocate(11);
        buffer.put((byte) 2);
        buffer.put((byte) 1);
        buffer.put((byte) 1);
        this.randomPhoneNumber = new byte[8];
        new Random().nextBytes(this.randomPhoneNumber);
        buffer.put(this.randomPhoneNumber);
        return buffer.array();
    }
}
