package id.icapps.savera.service.devices.soundcore.liberty;

import android.bluetooth.BluetoothAdapter;
import android.content.Context;
import android.os.ParcelUuid;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.service.btclassic.BtClassicIoThread;
import id.icapps.savera.service.serial.AbstractSerialDeviceSupport;
import id.icapps.savera.util.C2505GB;
import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes4.dex */
public class SoundcoreLibertyIOThread extends BtClassicIoThread {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) SoundcoreLibertyIOThread.class);
    private final SoundcoreLibertyProtocol mSoundcoreProtocol;
    private final UUID mUuidToConnect;

    public SoundcoreLibertyIOThread(GBDevice gbDevice, Context context, SoundcoreLibertyProtocol deviceProtocol, UUID uuidToConnect, AbstractSerialDeviceSupport deviceSupport, BluetoothAdapter btAdapter) {
        super(gbDevice, context, deviceProtocol, deviceSupport, btAdapter);
        this.mSoundcoreProtocol = deviceProtocol;
        this.mUuidToConnect = uuidToConnect;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.service.btclassic.BtClassicIoThread
    public void initialize() {
        write(this.mSoundcoreProtocol.encodeDeviceInfoRequest());
        setUpdateState(GBDevice.State.INITIALIZED);
    }

    @Override // id.icapps.savera.service.btclassic.BtClassicIoThread
    protected UUID getUuidToConnect(ParcelUuid[] uuids) {
        return this.mUuidToConnect;
    }

    @Override // id.icapps.savera.service.btclassic.BtClassicIoThread
    protected byte[] parseIncoming(InputStream inStream) throws IOException {
        byte[] buffer = new byte[1048576];
        int bytes = inStream.read(buffer);
        LOG.debug("read {} bytes. {}", Integer.valueOf(bytes), C2505GB.hexdump(buffer, 0, bytes));
        return Arrays.copyOf(buffer, bytes);
    }
}
