package id.icapps.savera.service.devices.test;

import android.os.Handler;
import id.icapps.savera.devices.test.TestDeviceCoordinator;
import id.icapps.savera.devices.test.TestFeature;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.DeviceService;
import id.icapps.savera.service.AbstractDeviceSupport;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes3.dex */
public class TestDeviceSupport extends AbstractDeviceSupport {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) TestDeviceSupport.class);
    private final Handler handler = new Handler();

    @Override // id.icapps.savera.service.DeviceSupport
    public boolean connect() {
        LOG.info("Connecting");
        getDevice().setState(GBDevice.State.CONNECTING);
        getDevice().sendDeviceUpdateIntent(getContext());
        this.handler.postDelayed(new Runnable() { // from class: id.icapps.savera.service.devices.test.TestDeviceSupport$$ExternalSyntheticLambda0
            @Override // java.lang.Runnable
            public final void run() {
                TestDeviceSupport.this.m707xd28aa8bb();
            }
        }, 1000L);
        return true;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$connect$0$id-icapps-savera-service-devices-test-TestDeviceSupport, reason: not valid java name */
    public /* synthetic */ void m707xd28aa8bb() {
        LOG.info("Initialized");
        getDevice().setFirmwareVersion("1.0.0");
        getDevice().setFirmwareVersion2("N/A");
        getDevice().setModel("0.1.7");
        if (getCoordinator().supportsLedColor()) {
            getDevice().setExtraInfo(DeviceService.EXTRA_LED_COLOR, -13606429);
        } else {
            getDevice().setExtraInfo(DeviceService.EXTRA_LED_COLOR, null);
        }
        if (getCoordinator().supports(getDevice(), TestFeature.FM_FREQUENCY)) {
            getDevice().setExtraInfo(DeviceService.EXTRA_FM_FREQUENCY, Float.valueOf(90.2f));
        } else {
            getDevice().setExtraInfo(DeviceService.EXTRA_FM_FREQUENCY, null);
        }
        getDevice().setState(GBDevice.State.INITIALIZED);
        getDevice().sendDeviceUpdateIntent(getContext());
    }

    @Override // id.icapps.savera.service.DeviceSupport
    public void dispose() {
    }

    @Override // id.icapps.savera.service.DeviceSupport
    public boolean useAutoConnect() {
        return false;
    }

    protected TestDeviceCoordinator getCoordinator() {
        return (TestDeviceCoordinator) getDevice().getDeviceCoordinator();
    }
}
