package id.icapps.savera.service.devices.galaxy_buds;

import android.bluetooth.BluetoothAdapter;
import android.content.Context;
import android.os.ParcelUuid;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.DeviceType;
import id.icapps.savera.service.btclassic.BtClassicIoThread;
import id.icapps.savera.util.C2505GB;
import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes13.dex */
public class GalaxyBudsIOThread extends BtClassicIoThread {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) GalaxyBudsIOThread.class);
    private final GalaxyBudsProtocol galaxyBudsProtocol;
    private final GBDevice gbDevice;

    @Override // id.icapps.savera.service.btclassic.BtClassicIoThread
    protected UUID getUuidToConnect(ParcelUuid[] uuids) {
        if (this.gbDevice.getType().equals(DeviceType.GALAXY_BUDS)) {
            return this.galaxyBudsProtocol.UUID_GALAXY_BUDS_DEVICE_CTRL;
        }
        return this.galaxyBudsProtocol.UUID_GALAXY_BUDS_LIVE_DEVICE_CTRL;
    }

    public GalaxyBudsIOThread(GBDevice device, Context context, GalaxyBudsProtocol deviceProtocol, GalaxyBudsDeviceSupport galaxyBudsDeviceSupport, BluetoothAdapter bluetoothAdapter) {
        super(device, context, deviceProtocol, galaxyBudsDeviceSupport, bluetoothAdapter);
        this.galaxyBudsProtocol = deviceProtocol;
        this.gbDevice = device;
    }

    @Override // id.icapps.savera.service.btclassic.BtClassicIoThread
    protected byte[] parseIncoming(InputStream inStream) throws IOException {
        byte[] buffer = new byte[1048576];
        int bytes = inStream.read(buffer);
        LOG.debug("read " + bytes + " bytes. " + C2505GB.hexdump(buffer, 0, bytes));
        return Arrays.copyOf(buffer, bytes);
    }
}
