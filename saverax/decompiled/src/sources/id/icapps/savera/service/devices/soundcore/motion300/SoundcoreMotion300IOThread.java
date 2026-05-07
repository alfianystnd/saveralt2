package id.icapps.savera.service.devices.soundcore.motion300;

import android.bluetooth.BluetoothAdapter;
import android.content.Context;
import android.os.Handler;
import android.os.ParcelUuid;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.service.btclassic.BtClassicIoThread;
import id.icapps.savera.util.GB;
import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes16.dex */
public class SoundcoreMotion300IOThread extends BtClassicIoThread {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) SoundcoreMotion300IOThread.class);
    private final Handler handler;
    private final SoundcoreMotion300Protocol protocol;

    public SoundcoreMotion300IOThread(GBDevice device, Context context, SoundcoreMotion300Protocol protocol, SoundcoreMotion300DeviceSupport support, BluetoothAdapter adapter) {
        super(device, context, protocol, support, adapter);
        this.handler = new Handler();
        this.protocol = protocol;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.service.btclassic.BtClassicIoThread
    public void initialize() {
        setUpdateState(GBDevice.State.INITIALIZING);
        this.handler.postDelayed(new Runnable() { // from class: id.icapps.savera.service.devices.soundcore.motion300.SoundcoreMotion300IOThread$$ExternalSyntheticLambda0
            @Override // java.lang.Runnable
            public final void run() {
                SoundcoreMotion300IOThread.this.m706x69a4521d();
            }
        }, 500L);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$initialize$0$id-icapps-savera-service-devices-soundcore-motion300-SoundcoreMotion300IOThread, reason: not valid java name */
    public /* synthetic */ void m706x69a4521d() {
        write(this.protocol.encodeGetDeviceInfo());
    }

    @Override // id.icapps.savera.service.btclassic.BtClassicIoThread
    protected UUID getUuidToConnect(ParcelUuid[] uuids) {
        return UUID.fromString("0cf12d31-fac3-4553-bd80-d6832e7b3135");
    }

    @Override // id.icapps.savera.service.btclassic.BtClassicIoThread
    protected byte[] parseIncoming(InputStream stream) throws IOException {
        byte[] buffer = new byte[1048576];
        int bytes = stream.read(buffer);
        LOG.debug("read " + bytes + " bytes. " + GB.hexdump(buffer, 0, bytes));
        return Arrays.copyOf(buffer, bytes);
    }
}
