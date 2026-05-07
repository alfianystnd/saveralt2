package id.icapps.savera.service.devices.divoom;

import android.bluetooth.BluetoothAdapter;
import android.content.Context;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.service.btclassic.BtClassicIoThread;
import id.icapps.savera.util.C2505GB;
import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes14.dex */
public class PixooIOThread extends BtClassicIoThread {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) PixooIOThread.class);
    private final PixooProtocol mPixooProtocol;

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.service.btclassic.BtClassicIoThread
    public void initialize() {
        write(this.mPixooProtocol.encodeReqestAlarms());
        setUpdateState(GBDevice.State.INITIALIZED);
    }

    public PixooIOThread(GBDevice device, Context context, PixooProtocol deviceProtocol, PixooSupport PixooSupport, BluetoothAdapter bluetoothAdapter) {
        super(device, context, deviceProtocol, PixooSupport, bluetoothAdapter);
        this.mPixooProtocol = deviceProtocol;
    }

    @Override // id.icapps.savera.service.btclassic.BtClassicIoThread
    protected byte[] parseIncoming(InputStream inStream) throws IOException {
        byte[] buffer = new byte[1048576];
        int bytes = inStream.read(buffer);
        LOG.debug("read " + bytes + " bytes. " + C2505GB.hexdump(buffer, 0, bytes));
        return Arrays.copyOf(buffer, bytes);
    }
}
