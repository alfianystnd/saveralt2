package id.icapps.savera.service.devices.liveview;

import android.bluetooth.BluetoothAdapter;
import android.content.Context;
import id.icapps.savera.devices.liveview.LiveviewConstants;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.service.btclassic.BtClassicIoThread;
import id.icapps.savera.service.serial.GBDeviceProtocol;
import id.icapps.savera.util.C2505GB;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes10.dex */
public class LiveviewIoThread extends BtClassicIoThread {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) LiveviewIoThread.class);
    private static final UUID SERIAL = UUID.fromString("00001101-0000-1000-8000-00805F9B34FB");

    /* loaded from: classes10.dex */
    private enum ReaderState {
        ID,
        HEADER_LEN,
        HEADER,
        PAYLOAD
    }

    public LiveviewIoThread(GBDevice gbDevice, Context context, GBDeviceProtocol lvProtocol, LiveviewSupport lvSupport, BluetoothAdapter lvBtAdapter) {
        super(gbDevice, context, lvProtocol, lvSupport, lvBtAdapter);
    }

    @Override // id.icapps.savera.service.btclassic.BtClassicIoThread
    protected byte[] parseIncoming(InputStream inputStream) throws IOException {
        ByteArrayOutputStream msgStream = new ByteArrayOutputStream();
        boolean finished = false;
        ReaderState state = ReaderState.ID;
        byte[] incoming = new byte[1];
        while (!finished) {
            inputStream.read(incoming);
            msgStream.write(incoming);
            switch (state) {
                case ID:
                    state = ReaderState.HEADER_LEN;
                    incoming = new byte[1];
                    break;
                case HEADER_LEN:
                    int headerSize = incoming[0] & 255;
                    state = ReaderState.HEADER;
                    incoming = new byte[headerSize];
                    break;
                case HEADER:
                    int payloadSize = getLastInt(msgStream);
                    if (payloadSize < 0 || payloadSize > 8000) {
                        throw new IOException();
                    }
                    state = ReaderState.PAYLOAD;
                    incoming = new byte[payloadSize];
                    break;
                    break;
                case PAYLOAD:
                    finished = true;
                    break;
            }
        }
        byte[] msgArray = msgStream.toByteArray();
        LOG.debug("received: " + C2505GB.hexdump(msgArray, 0, msgArray.length));
        return msgArray;
    }

    private int getLastInt(ByteArrayOutputStream stream) {
        byte[] array = stream.toByteArray();
        ByteBuffer buffer = ByteBuffer.wrap(array, array.length - 4, 4);
        buffer.order(LiveviewConstants.BYTE_ORDER);
        return buffer.getInt();
    }
}
