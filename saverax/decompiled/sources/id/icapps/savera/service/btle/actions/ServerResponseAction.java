package id.icapps.savera.service.btle.actions;

import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothGattServer;
import id.icapps.savera.Logging;
import id.icapps.savera.service.btle.BtLEServerAction;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes3.dex */
public class ServerResponseAction extends BtLEServerAction {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) ServerResponseAction.class);
    private final int offset;
    private final int requestId;
    private final int status;
    private final byte[] value;

    public ServerResponseAction(BluetoothDevice device, int requestId, int status, int offset, byte[] data) {
        super(device);
        this.value = data;
        this.requestId = requestId;
        this.status = status;
        this.offset = offset;
    }

    @Override // id.icapps.savera.service.btle.BtLEServerAction
    public boolean run(BluetoothGattServer server) {
        return writeValue(server, getDevice(), this.requestId, this.status, this.offset, this.value);
    }

    protected boolean writeValue(BluetoothGattServer gattServer, BluetoothDevice device, int requestId, int status, int offset, byte[] value) {
        if (LOG.isDebugEnabled()) {
            LOG.debug("writing to server: " + device.getAddress() + ": " + Logging.formatBytes(value));
        }
        return gattServer.sendResponse(device, requestId, 0, offset, value);
    }

    protected final byte[] getValue() {
        return this.value;
    }

    @Override // id.icapps.savera.service.btle.BtLEServerAction
    public boolean expectsResult() {
        return false;
    }
}
