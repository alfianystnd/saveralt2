package id.icapps.savera.service.btbr.actions;

import android.bluetooth.BluetoothSocket;
import id.icapps.savera.Logging;
import id.icapps.savera.service.btbr.BtBRAction;
import java.io.IOException;
import java.io.OutputStream;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes17.dex */
public class WriteAction extends BtBRAction {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) WriteAction.class);
    private OutputStream mOutputStream = null;
    private final byte[] value;

    public WriteAction(byte[] value) {
        this.value = value;
    }

    @Override // id.icapps.savera.service.btbr.BtBRAction
    public boolean run(BluetoothSocket socket) {
        try {
            this.mOutputStream = socket.getOutputStream();
            if (this.mOutputStream == null) {
                LOG.error("mOutStream is null");
                return false;
            }
            return writeValue(this.value);
        } catch (IOException e) {
            LOG.error("Can not get the output stream");
            return false;
        }
    }

    protected boolean writeValue(byte[] value) {
        if (LOG.isDebugEnabled()) {
            LOG.debug("writing to socket: " + Logging.formatBytes(value));
        }
        try {
            this.mOutputStream.write(value);
            this.mOutputStream.flush();
            return true;
        } catch (IOException e) {
            LOG.error("Error writing to socket: ", (Throwable) e);
            return false;
        }
    }

    protected final byte[] getValue() {
        return this.value;
    }

    @Override // id.icapps.savera.service.btbr.BtBRAction
    public boolean expectsResult() {
        return true;
    }
}
