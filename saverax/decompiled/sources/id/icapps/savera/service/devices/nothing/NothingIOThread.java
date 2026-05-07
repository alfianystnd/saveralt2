package id.icapps.savera.service.devices.nothing;

import android.bluetooth.BluetoothAdapter;
import android.content.Context;
import android.os.ParcelUuid;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.service.btclassic.BtClassicIoThread;
import id.icapps.savera.util.C2505GB;
import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes15.dex */
public class NothingIOThread extends BtClassicIoThread {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) NothingIOThread.class);
    private final NothingProtocol mNothingProtocol;

    @Override // id.icapps.savera.service.btclassic.BtClassicIoThread
    protected UUID getUuidToConnect(ParcelUuid[] uuids) {
        return this.mNothingProtocol.UUID_DEVICE_CTRL;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.service.btclassic.BtClassicIoThread
    public void initialize() {
        write(this.mNothingProtocol.encodeBatteryStatusReq());
        write(this.mNothingProtocol.encodeAudioModeStatusReq());
        setUpdateState(GBDevice.State.INITIALIZED);
    }

    public NothingIOThread(GBDevice device, Context context, NothingProtocol deviceProtocol, Ear1Support ear1Support, BluetoothAdapter bluetoothAdapter) {
        super(device, context, deviceProtocol, ear1Support, bluetoothAdapter);
        this.mNothingProtocol = deviceProtocol;
    }

    @Override // id.icapps.savera.service.btclassic.BtClassicIoThread
    protected byte[] parseIncoming(InputStream inStream) throws IOException {
        byte[] buffer = new byte[1048576];
        int bytes = inStream.read(buffer);
        LOG.debug("read " + bytes + " bytes. " + C2505GB.hexdump(buffer, 0, bytes));
        return Arrays.copyOf(buffer, bytes);
    }
}
