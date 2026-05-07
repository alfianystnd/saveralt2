package id.icapps.savera.service.devices.roidmi;

import android.bluetooth.BluetoothAdapter;
import android.content.Context;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.service.btclassic.BtClassicIoThread;
import id.icapps.savera.util.C2505GB;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes4.dex */
public class RoidmiIoThread extends BtClassicIoThread {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) RoidmiIoThread.class);
    private final byte[] HEADER;
    private final byte[] TRAILER;

    public RoidmiIoThread(GBDevice gbDevice, Context context, RoidmiProtocol roidmiProtocol, RoidmiSupport roidmiSupport, BluetoothAdapter roidmiBtAdapter) {
        super(gbDevice, context, roidmiProtocol, roidmiSupport, roidmiBtAdapter);
        this.HEADER = roidmiProtocol.packetHeader();
        this.TRAILER = roidmiProtocol.packetTrailer();
    }

    @Override // id.icapps.savera.service.btclassic.BtClassicIoThread
    protected byte[] parseIncoming(InputStream inputStream) throws IOException {
        ByteArrayOutputStream msgStream = new ByteArrayOutputStream();
        boolean finished = false;
        byte[] incoming = new byte[1];
        while (!finished) {
            inputStream.read(incoming);
            msgStream.write(incoming);
            byte[] arr = msgStream.toByteArray();
            if (arr.length > this.HEADER.length) {
                int expectedLength = this.HEADER.length + this.TRAILER.length + arr[this.HEADER.length] + 2;
                if (arr.length == expectedLength) {
                    finished = true;
                }
            }
        }
        byte[] msgArray = msgStream.toByteArray();
        LOG.debug("Packet: " + C2505GB.hexdump(msgArray, 0, msgArray.length));
        return msgArray;
    }
}
