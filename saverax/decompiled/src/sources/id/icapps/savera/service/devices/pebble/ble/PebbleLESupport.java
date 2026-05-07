package id.icapps.savera.service.devices.pebble.ble;

import android.bluetooth.BluetoothDevice;
import android.content.Context;
import android.os.Handler;
import android.os.HandlerThread;
import id.icapps.savera.GBApplication;
import id.icapps.savera.impl.GBDevice;
import java.io.IOException;
import java.io.PipedInputStream;
import java.io.PipedOutputStream;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes11.dex */
public class PebbleLESupport {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) PebbleLESupport.class);
    public boolean clientOnly;
    private final BluetoothDevice mBtDevice;
    private int mMTULimit;
    private PebbleGATTClient mPebbleGATTClient;
    private PebbleGATTServer mPebbleGATTServer;
    private PipeReader mPipeReader;
    private Handler mWriteHandler;
    private HandlerThread mWriteHandlerThread;
    private final GBDevice mgbDevice;
    private int mMTU = 20;
    private boolean mIsConnected = false;
    private PipedInputStream mPipedInputStream = new PipedInputStream();
    private PipedOutputStream mPipedOutputStream = new PipedOutputStream();

    public PebbleLESupport(Context context, GBDevice gbDevice, BluetoothDevice btDevice, PipedInputStream pipedInputStream, PipedOutputStream pipedOutputStream) throws IOException {
        this.mMTULimit = Integer.MAX_VALUE;
        this.clientOnly = false;
        this.mgbDevice = gbDevice;
        this.mBtDevice = btDevice;
        try {
            pipedOutputStream.connect(this.mPipedInputStream);
            pipedInputStream.connect(this.mPipedOutputStream);
        } catch (IOException e) {
            LOG.warn("could not connect input stream");
        }
        this.mWriteHandlerThread = new HandlerThread("write handler thread");
        this.mWriteHandlerThread.start();
        this.mWriteHandler = new Handler(this.mWriteHandlerThread.getLooper());
        this.mMTULimit = GBApplication.getDevicePrefs(this.mgbDevice).getInt("pebble_mtu_limit", 512);
        this.mMTULimit = Math.max(this.mMTULimit, 20);
        this.mMTULimit = Math.min(this.mMTULimit, 512);
        this.clientOnly = GBApplication.getDevicePrefs(this.mgbDevice).getBoolean("pebble_gatt_clientonly", false);
        if (!this.clientOnly) {
            this.mPebbleGATTServer = new PebbleGATTServer(this, context, this.mBtDevice);
        }
        if (this.clientOnly || this.mPebbleGATTServer.initialize()) {
            this.mPebbleGATTClient = new PebbleGATTClient(this, context, this.mBtDevice);
            try {
                synchronized (this) {
                    wait(30000L);
                    if (this.mIsConnected) {
                        return;
                    }
                }
            } catch (InterruptedException e2) {
            }
        }
        close();
        throw new IOException("connection failed");
    }

    private void writeToPipedOutputStream(byte[] value, int offset, int count) {
        try {
            this.mPipedOutputStream.write(value, offset, count);
        } catch (IOException e) {
            LOG.warn("error writing to output stream", (Throwable) e);
        }
    }

    public synchronized void close() {
        destroyPipedInputReader();
        if (this.mPebbleGATTServer != null) {
            this.mPebbleGATTServer.close();
            this.mPebbleGATTServer = null;
        }
        if (this.mPebbleGATTClient != null) {
            this.mPebbleGATTClient.close();
            this.mPebbleGATTClient = null;
        }
        try {
            this.mPipedInputStream.close();
        } catch (IOException e) {
        }
        try {
            this.mPipedOutputStream.close();
        } catch (IOException e2) {
        }
        if (this.mWriteHandlerThread != null) {
            this.mWriteHandlerThread.quit();
        }
    }

    private synchronized void createPipedInputReader() {
        if (this.mPipeReader == null) {
            this.mPipeReader = new PipeReader();
        }
        if (!this.mPipeReader.isAlive()) {
            this.mPipeReader.start();
        }
    }

    private synchronized void destroyPipedInputReader() {
        if (this.mPipeReader != null) {
            this.mPipeReader.interrupt();
            try {
                this.mPipeReader.join();
            } catch (InterruptedException e) {
                LOG.error(e.getMessage());
            }
            this.mPipeReader = null;
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public void setMTU(int mtu) {
        this.mMTU = Math.min(mtu, this.mMTULimit);
    }

    public void handlePPoGATTPacket(byte[] value) {
        if (!this.mIsConnected) {
            this.mIsConnected = true;
            synchronized (this) {
                notify();
            }
        }
        int header = value[0] & 255;
        int command = header & 7;
        int serial = header >> 3;
        if (command == 1) {
            LOG.info("got ACK for serial = " + serial);
        }
        if (command == 2) {
            LOG.info("got command 0x02");
            if (value.length > 1) {
                sendDataToPebble(new byte[]{3, 25, 25});
                createPipedInputReader();
                return;
            } else {
                sendDataToPebble(new byte[]{3});
                return;
            }
        }
        if (command == 0) {
            LOG.info("got PPoGATT package serial = " + serial + " sending ACK");
            sendAckToPebble(serial);
            writeToPipedOutputStream(value, 1, value.length - 1);
        }
    }

    private void sendAckToPebble(int serial) {
        sendDataToPebble(new byte[]{(byte) (((serial << 3) | 1) & 255)});
    }

    /* JADX INFO: Access modifiers changed from: private */
    public synchronized void sendDataToPebble(final byte[] bytes) {
        if (this.mPebbleGATTServer != null) {
            this.mWriteHandler.post(new Runnable() { // from class: id.icapps.savera.service.devices.pebble.ble.PebbleLESupport.1
                @Override // java.lang.Runnable
                public void run() {
                    PebbleLESupport.this.mPebbleGATTServer.sendDataToPebble(bytes);
                }
            });
        } else {
            this.mWriteHandler.post(new Runnable() { // from class: id.icapps.savera.service.devices.pebble.ble.PebbleLESupport.2
                @Override // java.lang.Runnable
                public void run() {
                    PebbleLESupport.this.mPebbleGATTClient.sendDataToPebble(bytes);
                }
            });
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: classes11.dex */
    public class PipeReader extends Thread {
        int mmSequence;

        private PipeReader() {
            this.mmSequence = 0;
        }

        @Override // java.lang.Thread, java.lang.Runnable
        public void run() {
            byte[] buf = new byte[8192];
            while (true) {
                try {
                    int bytesRead = PebbleLESupport.this.mPipedInputStream.read(buf, 0, 4);
                    while (bytesRead < 4) {
                        bytesRead += PebbleLESupport.this.mPipedInputStream.read(buf, bytesRead, 4 - bytesRead);
                    }
                    int length = ((buf[0] & 255) << 8) | (buf[1] & 255);
                    int bytesRead2 = PebbleLESupport.this.mPipedInputStream.read(buf, 4, length);
                    while (bytesRead2 < length) {
                        bytesRead2 += PebbleLESupport.this.mPipedInputStream.read(buf, bytesRead2 + 4, length - bytesRead2);
                    }
                    int payloadToSend = bytesRead2 + 4;
                    int srcPos = 0;
                    while (payloadToSend > 0) {
                        int chunkSize = payloadToSend < PebbleLESupport.this.mMTU - 4 ? payloadToSend : PebbleLESupport.this.mMTU - 4;
                        byte[] outBuf = new byte[chunkSize + 1];
                        int i = this.mmSequence;
                        this.mmSequence = i + 1;
                        outBuf[0] = (byte) ((i << 3) & 255);
                        System.arraycopy(buf, srcPos, outBuf, 1, chunkSize);
                        PebbleLESupport.this.sendDataToPebble(outBuf);
                        srcPos += chunkSize;
                        payloadToSend -= chunkSize;
                    }
                } catch (IOException e) {
                    PebbleLESupport.LOG.info(e.getMessage());
                    Thread.currentThread().interrupt();
                    PebbleLESupport.LOG.info("Pipereader thread shut down");
                    return;
                }
            }
        }

        @Override // java.lang.Thread
        public void interrupt() {
            super.interrupt();
            try {
                PebbleLESupport.LOG.info("closing piped inputstream");
                PebbleLESupport.this.mPipedInputStream.close();
            } catch (IOException e) {
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public boolean isExpectedDevice(BluetoothDevice device) {
        if (!device.getAddress().equals(this.mBtDevice.getAddress())) {
            LOG.info("unhandled device: " + device.getAddress() + " , ignoring, will only talk to " + this.mBtDevice.getAddress());
            return false;
        }
        return true;
    }
}
