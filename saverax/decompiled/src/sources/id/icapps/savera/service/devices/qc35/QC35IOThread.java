package id.icapps.savera.service.devices.qc35;

import android.bluetooth.BluetoothAdapter;
import android.content.Context;
import android.os.ParcelUuid;
import id.icapps.savera.activities.devicesettings.DeviceSettingsPreferenceConst;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.service.btclassic.BtClassicIoThread;
import id.icapps.savera.service.serial.AbstractSerialDeviceSupport;
import java.io.IOException;
import java.io.InputStream;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes6.dex */
public class QC35IOThread extends BtClassicIoThread {
    byte[] buffer;
    private Logger logger;
    QC35Protocol protocol;

    public QC35IOThread(GBDevice gbDevice, Context context, QC35Protocol deviceProtocol, AbstractSerialDeviceSupport deviceSupport, BluetoothAdapter btAdapter) {
        super(gbDevice, context, deviceProtocol, deviceSupport, btAdapter);
        this.buffer = new byte[1024];
        this.logger = LoggerFactory.getLogger(getClass());
        this.protocol = deviceProtocol;
    }

    @Override // id.icapps.savera.service.btclassic.BtClassicIoThread
    protected UUID getUuidToConnect(ParcelUuid[] uuids) {
        return UUID.fromString("00001101-0000-1000-8000-00805f9b34fb");
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.service.btclassic.BtClassicIoThread
    public void initialize() {
        super.initialize();
        byte[] connectPayload = {0, 1, 1, 0};
        byte[] ncPayload = this.protocol.encodeSendConfiguration(DeviceSettingsPreferenceConst.PREF_QC35_NOISE_CANCELLING_LEVEL);
        byte[] batteryPayload = {2, 2, 1, 0};
        byte[] packet = new byte[connectPayload.length + ncPayload.length + batteryPayload.length];
        System.arraycopy(connectPayload, 0, packet, 0, connectPayload.length);
        System.arraycopy(ncPayload, 0, packet, connectPayload.length, ncPayload.length);
        System.arraycopy(batteryPayload, 0, packet, ncPayload.length + connectPayload.length, batteryPayload.length);
        getDevice().setFirmwareVersion("0");
        write(packet);
    }

    @Override // id.icapps.savera.service.btclassic.BtClassicIoThread
    protected byte[] parseIncoming(InputStream inStream) throws IOException {
        int size = inStream.read(this.buffer);
        this.logger.debug("read bytes: {}", Integer.valueOf(size));
        byte[] actual = new byte[size];
        System.arraycopy(this.buffer, 0, actual, 0, size);
        return actual;
    }
}
