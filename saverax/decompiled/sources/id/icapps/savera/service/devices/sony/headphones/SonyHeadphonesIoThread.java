package id.icapps.savera.service.devices.sony.headphones;

import android.bluetooth.BluetoothAdapter;
import android.content.Context;
import android.os.Handler;
import android.os.ParcelUuid;
import id.icapps.savera.devices.sony.headphones.SonyHeadphonesCoordinator;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.service.btclassic.BtClassicIoThread;
import id.icapps.savera.service.devices.sony.headphones.protocol.Message;
import id.icapps.savera.util.C2505GB;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes15.dex */
public class SonyHeadphonesIoThread extends BtClassicIoThread {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) SonyHeadphonesIoThread.class);
    private final UUID btrfcommUuidV1;
    private final UUID btrfcommUuidV2;
    private final Handler handler;
    private int initRetries;
    private final Runnable initSendRunnable;
    private final SonyHeadphonesProtocol mProtocol;

    static /* synthetic */ int access$108(SonyHeadphonesIoThread x0) {
        int i = x0.initRetries;
        x0.initRetries = i + 1;
        return i;
    }

    public SonyHeadphonesIoThread(GBDevice gbDevice, Context context, SonyHeadphonesProtocol protocol, SonyHeadphonesSupport support, BluetoothAdapter btAdapter) {
        super(gbDevice, context, protocol, support, btAdapter);
        this.btrfcommUuidV1 = UUID.fromString("96CC203E-5068-46ad-B32D-E316F5E069BA");
        this.btrfcommUuidV2 = UUID.fromString("956C7B26-D49A-4BA8-B03F-B17D393CB6E2");
        this.handler = new Handler();
        this.initRetries = 0;
        this.initSendRunnable = new Runnable() { // from class: id.icapps.savera.service.devices.sony.headphones.SonyHeadphonesIoThread.1
            @Override // java.lang.Runnable
            public void run() {
                if (!SonyHeadphonesIoThread.this.mProtocol.hasProtocolImplementation()) {
                    if (SonyHeadphonesIoThread.access$108(SonyHeadphonesIoThread.this) < 2) {
                        SonyHeadphonesIoThread.LOG.warn("Init retry {}", Integer.valueOf(SonyHeadphonesIoThread.this.initRetries));
                        SonyHeadphonesIoThread.this.mProtocol.decreasePendingAcks();
                        SonyHeadphonesIoThread.this.write(SonyHeadphonesIoThread.this.mProtocol.encodeInit());
                        SonyHeadphonesIoThread.this.scheduleInitRetry();
                        return;
                    }
                    SonyHeadphonesIoThread.LOG.error("Failed to start headphones init after {} tries", Integer.valueOf(SonyHeadphonesIoThread.this.initRetries));
                    SonyHeadphonesIoThread.this.quit();
                }
            }
        };
        this.mProtocol = protocol;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.service.btclassic.BtClassicIoThread
    public void initialize() {
        write(this.mProtocol.encodeInit());
        scheduleInitRetry();
        setUpdateState(GBDevice.State.INITIALIZING);
    }

    @Override // id.icapps.savera.service.btclassic.BtClassicIoThread, id.icapps.savera.service.serial.GBDeviceIoThread
    public synchronized void write(byte[] bytes) {
        LOG.info("Writing {}", Message.fromBytes(bytes));
        super.write(bytes);
    }

    @Override // id.icapps.savera.service.btclassic.BtClassicIoThread
    protected byte[] parseIncoming(InputStream inputStream) throws IOException {
        ByteArrayOutputStream msgStream = new ByteArrayOutputStream();
        byte[] incoming = new byte[1];
        do {
            inputStream.read(incoming);
            if (incoming[0] == 62) {
                msgStream.reset();
            }
            msgStream.write(incoming);
        } while (incoming[0] != 60);
        LOG.trace("Raw message: {}", C2505GB.hexdump(msgStream.toByteArray()));
        return msgStream.toByteArray();
    }

    @Override // id.icapps.savera.service.btclassic.BtClassicIoThread
    protected UUID getUuidToConnect(ParcelUuid[] uuids) {
        boolean hasV1 = false;
        boolean hasV2 = false;
        boolean preferV2 = getCoordinator().preferServiceV2();
        for (ParcelUuid uuid : uuids) {
            if (uuid.getUuid().equals(this.btrfcommUuidV1)) {
                LOG.info("Found Sony UUID V1");
                hasV1 = true;
            } else if (uuid.getUuid().equals(this.btrfcommUuidV2)) {
                LOG.info("Found Sony UUID V2");
                hasV2 = true;
            }
        }
        if (hasV2) {
            LOG.info("Using Sony UUID V2");
            return this.btrfcommUuidV2;
        }
        if (hasV1) {
            LOG.info("Using Sony UUID V1");
            return this.btrfcommUuidV1;
        }
        LOG.warn("Failed to find a known Sony UUID, will fallback to {}", preferV2 ? "V2" : "V1");
        return preferV2 ? this.btrfcommUuidV2 : this.btrfcommUuidV1;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void scheduleInitRetry() {
        LOG.info("Scheduling init retry");
        this.handler.postDelayed(this.initSendRunnable, 1250L);
    }

    private SonyHeadphonesCoordinator getCoordinator() {
        return (SonyHeadphonesCoordinator) getDevice().getDeviceCoordinator();
    }
}
