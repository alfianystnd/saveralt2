package id.icapps.savera.service.devices.moondrop;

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

/* loaded from: classes13.dex */
public class MoondropSpaceTravelIOThread extends BtClassicIoThread {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) MoondropSpaceTravelIOThread.class);
    private final MoondropSpaceTravelProtocol protocol;

    public MoondropSpaceTravelIOThread(GBDevice device, Context context, MoondropSpaceTravelProtocol protocol, MoondropSpaceTravelDeviceSupport support, BluetoothAdapter adapter) {
        super(device, context, protocol, support, adapter);
        this.protocol = protocol;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.service.btclassic.BtClassicIoThread
    public void initialize() {
        write(this.protocol.encodeGetEqualizerPreset());
        write(this.protocol.encodeGetTouchActions());
        setUpdateState(GBDevice.State.INITIALIZED);
    }

    @Override // id.icapps.savera.service.btclassic.BtClassicIoThread
    protected byte[] parseIncoming(InputStream stream) throws IOException {
        byte[] buffer = new byte[1048576];
        int bytes = stream.read(buffer);
        LOG.debug("read " + bytes + " bytes. " + C2505GB.hexdump(buffer, 0, bytes));
        return Arrays.copyOf(buffer, bytes);
    }
}
