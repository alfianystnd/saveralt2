package id.icapps.savera.service.devices.huami.operations.init;

import android.bluetooth.BluetoothGatt;
import android.bluetooth.BluetoothGattCharacteristic;
import id.icapps.savera.C1661R;
import id.icapps.savera.GBApplication;
import id.icapps.savera.devices.hplus.HPlusConstants;
import id.icapps.savera.devices.huami.Huami2021Service;
import id.icapps.savera.devices.huami.HuamiService;
import id.icapps.savera.devices.huawei.packets.P2P;
import id.icapps.savera.devices.liveview.LiveviewConstants;
import id.icapps.savera.devices.makibeshr3.MakibesHR3Constants;
import id.icapps.savera.devices.pebble.PebbleColor;
import id.icapps.savera.devices.zetime.ZeTimeConstants;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.service.btle.TransactionBuilder;
import id.icapps.savera.service.btle.actions.SetDeviceStateAction;
import id.icapps.savera.service.devices.casio.Casio2C2DSupport;
import id.icapps.savera.service.devices.huami.Huami2021ChunkedDecoder;
import id.icapps.savera.service.devices.huami.Huami2021ChunkedEncoder;
import id.icapps.savera.service.devices.huami.Huami2021Handler;
import id.icapps.savera.service.devices.huami.HuamiSupport;
import id.icapps.savera.util.C2505GB;
import id.icapps.savera.util.CryptoUtils;
import id.icapps.savera.util.ECDH_B163;
import java.util.Random;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes8.dex */
public class InitOperation2021 extends InitOperation implements Huami2021Handler {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) InitOperation2021.class);
    private final byte[] finalSharedSessionAES;
    private final Huami2021ChunkedDecoder huami2021ChunkedDecoder;
    private final Huami2021ChunkedEncoder huami2021ChunkedEncoder;
    private byte[] privateEC;
    private byte[] publicEC;
    private byte[] remotePublicEC;
    private final byte[] remoteRandom;
    private byte[] sharedEC;

    public InitOperation2021(boolean needsAuth, byte authFlags, byte cryptFlags, HuamiSupport support, TransactionBuilder builder, Huami2021ChunkedEncoder huami2021ChunkedEncoder, Huami2021ChunkedDecoder huami2021ChunkedDecoder) {
        super(needsAuth, authFlags, cryptFlags, support, builder);
        this.privateEC = new byte[24];
        this.remotePublicEC = new byte[48];
        this.remoteRandom = new byte[16];
        this.finalSharedSessionAES = new byte[16];
        this.huami2021ChunkedEncoder = huami2021ChunkedEncoder;
        this.huami2021ChunkedDecoder = huami2021ChunkedDecoder;
        this.huami2021ChunkedDecoder.setHuami2021Handler(this);
    }

    private void testAuth() {
        byte[] secretKey = getSecretKey();
        this.privateEC = new byte[]{11, LiveviewConstants.MSG_GETSCREENMODE, -71, -26, 28, 35, P2P.f534id, 14, HPlusConstants.CMD_SET_ALLDAY_HRM, -63, 110, HPlusConstants.DATA_VERSION1, MakibesHR3Constants.RPRT_REVERSE_FIND_DEVICE, PebbleColor.WindsorTan, HPlusConstants.DATA_STATS, PebbleColor.Orange, -75, MakibesHR3Constants.CMD_85, -102, MakibesHR3Constants.CMD_SEND_NOTIFICATION, -20, 17, 64, 39};
        this.remotePublicEC = new byte[]{-26, 1, 106, -70, 29, PebbleColor.LavenderIndigo, -84, 15, 12, Byte.MAX_VALUE, 15, -9, PebbleColor.Purple, 36, 62, 102, 98, -75, PebbleColor.DarkCandyAppleRed, Casio2C2DSupport.FEATURE_ADVERTISE_PARAMETER_MANAGER, 1, 0, 0, 0, -83, -118, 75, PebbleColor.Inchworm, PebbleColor.BlueMoon, 106, 30, -3, PebbleColor.LavenderIndigo, MakibesHR3Constants.CMD_SEND_NOTIFICATION, ZeTimeConstants.CMD_AUTO_HEARTRATE, PebbleColor.CobaltBlue, 98, -75, HPlusConstants.CMD_SET_UNITS, HPlusConstants.CMD_SET_ALLDAY_HRM, 81, 62, 61, 87, 5, 0, 0, 0};
        this.publicEC = ECDH_B163.ecdh_generate_public(this.privateEC);
        this.sharedEC = ECDH_B163.ecdh_generate_shared(this.privateEC, this.remotePublicEC);
        LOG.warn("publicEC: " + C2505GB.hexdump(this.publicEC));
        LOG.warn("privateEC: " + C2505GB.hexdump(this.privateEC));
        LOG.warn("remotepubEC: " + C2505GB.hexdump(this.remotePublicEC));
        LOG.warn("sharedEC: " + C2505GB.hexdump(this.sharedEC));
        for (int i = 0; i < 16; i++) {
            this.finalSharedSessionAES[i] = (byte) (this.sharedEC[i + 8] ^ secretKey[i]);
        }
        LOG.warn("finalSharedAES: " + C2505GB.hexdump(this.finalSharedSessionAES));
    }

    @Override // id.icapps.savera.service.devices.huami.operations.init.InitOperation, id.icapps.savera.service.btle.AbstractBTLEOperation
    protected void doPerform() {
        this.huamiSupport.enableNotifications(this.builder, true);
        this.builder.add(new SetDeviceStateAction(getDevice(), GBDevice.State.INITIALIZING, getContext()));
        generateKeyPair();
        byte[] sendPubkeyCommand = new byte[52];
        sendPubkeyCommand[0] = 4;
        sendPubkeyCommand[1] = 2;
        sendPubkeyCommand[2] = 0;
        sendPubkeyCommand[3] = 2;
        System.arraycopy(this.publicEC, 0, sendPubkeyCommand, 4, 48);
        this.huami2021ChunkedEncoder.write(this.builder, Huami2021Service.CHUNKED2021_ENDPOINT_AUTH, sendPubkeyCommand, true, false);
    }

    private void generateKeyPair() {
        Random r = new Random();
        r.nextBytes(this.privateEC);
        this.publicEC = ECDH_B163.ecdh_generate_public(this.privateEC);
    }

    @Override // id.icapps.savera.service.devices.huami.operations.init.InitOperation, id.icapps.savera.service.btle.AbstractBTLEOperation
    public TransactionBuilder performInitialized(String taskName) {
        throw new UnsupportedOperationException("This IS the initialization class, you cannot call this method");
    }

    @Override // id.icapps.savera.service.devices.huami.operations.init.InitOperation, id.icapps.savera.service.btle.AbstractBTLEOperation, id.icapps.savera.service.btle.GattCallback
    public boolean onCharacteristicChanged(BluetoothGatt gatt, BluetoothGattCharacteristic characteristic) {
        UUID characteristicUUID = characteristic.getUuid();
        if (!HuamiService.UUID_CHARACTERISTIC_CHUNKEDTRANSFER_2021_READ.equals(characteristicUUID)) {
            LOG.info("Unhandled characteristic changed: " + characteristicUUID);
            return super.onCharacteristicChanged(gatt, characteristic);
        }
        byte[] value = characteristic.getValue();
        if (value.length <= 1 || value[0] != 3) {
            boolean needsAck = super.onCharacteristicChanged(gatt, characteristic);
            return needsAck;
        }
        boolean needsAck2 = this.huami2021ChunkedDecoder.decode(value);
        if (needsAck2) {
            this.huamiSupport.sendChunkedAck();
        }
        return true;
    }

    @Override // id.icapps.savera.service.devices.huami.Huami2021Handler
    public void handle2021Payload(short type, byte[] payload) {
        if (type != 130) {
            this.huamiSupport.handle2021Payload(type, payload);
            return;
        }
        if (payload[0] != 16 || payload[1] != 4 || payload[2] != 1) {
            if (payload[0] == 16 && payload[1] == 5 && payload[2] == 1) {
                LOG.debug("Auth Success");
                try {
                    TransactionBuilder builder = createTransactionBuilder("Authenticated, now initialize phase 2");
                    builder.add(new SetDeviceStateAction(getDevice(), GBDevice.State.INITIALIZING, getContext()));
                    builder.setCallback(null);
                    this.huamiSupport.enableFurtherNotifications(builder, true);
                    this.huamiSupport.setCurrentTimeWithService(builder);
                    this.huamiSupport.requestDeviceInfo(builder);
                    this.huamiSupport.phase2Initialize(builder);
                    this.huamiSupport.phase3Initialize(builder);
                    this.huamiSupport.setInitialized(builder);
                    this.huamiSupport.performImmediately(builder);
                    return;
                } catch (Exception e) {
                    LOG.error("failed initializing device", (Throwable) e);
                    return;
                }
            }
            if (payload[0] == 16 && payload[1] == 5 && payload[2] == 37) {
                LOG.error("Authentication failed, disconnecting");
                C2505GB.toast(getContext(), C1661R.string.authentication_failed_check_key, 1, 2);
                GBDevice device = getDevice();
                if (device != null) {
                    GBApplication.deviceService(device).disconnect();
                    return;
                }
                return;
            }
            LOG.warn("Unhandled auth payload: {}", C2505GB.hexdump(payload));
            return;
        }
        LOG.debug("Got remote random + public key");
        System.arraycopy(payload, 3, this.remoteRandom, 0, 16);
        System.arraycopy(payload, 19, this.remotePublicEC, 0, 48);
        this.sharedEC = ECDH_B163.ecdh_generate_shared(this.privateEC, this.remotePublicEC);
        int encryptedSequenceNumber = (this.sharedEC[0] & 255) | ((this.sharedEC[1] & 255) << 8) | ((this.sharedEC[2] & 255) << 16) | ((this.sharedEC[3] & 255) << 24);
        byte[] secretKey = getSecretKey();
        for (int i = 0; i < 16; i++) {
            this.finalSharedSessionAES[i] = (byte) (this.sharedEC[i + 8] ^ secretKey[i]);
        }
        LOG.debug("Shared Session Key: {}", C2505GB.hexdump(this.finalSharedSessionAES));
        this.huami2021ChunkedEncoder.setEncryptionParameters(encryptedSequenceNumber, this.finalSharedSessionAES);
        this.huami2021ChunkedDecoder.setEncryptionParameters(this.finalSharedSessionAES);
        try {
            byte[] encryptedRandom1 = CryptoUtils.encryptAES(this.remoteRandom, secretKey);
            byte[] encryptedRandom2 = CryptoUtils.encryptAES(this.remoteRandom, this.finalSharedSessionAES);
            if (encryptedRandom1.length == 16 && encryptedRandom2.length == 16) {
                byte[] command = new byte[33];
                command[0] = 5;
                System.arraycopy(encryptedRandom1, 0, command, 1, 16);
                System.arraycopy(encryptedRandom2, 0, command, 17, 16);
                TransactionBuilder builder2 = createTransactionBuilder("Sending double encryted random to device");
                this.huami2021ChunkedEncoder.write(builder2, Huami2021Service.CHUNKED2021_ENDPOINT_AUTH, command, true, false);
                this.huamiSupport.performImmediately(builder2);
            }
        } catch (Exception e2) {
            LOG.error("AES encryption failed", (Throwable) e2);
        }
    }
}
