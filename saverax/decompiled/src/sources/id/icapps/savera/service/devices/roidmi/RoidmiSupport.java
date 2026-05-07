package id.icapps.savera.service.devices.roidmi;

import android.os.Handler;
import id.icapps.savera.devices.roidmi.RoidmiConst;
import id.icapps.savera.model.DeviceService;
import id.icapps.savera.model.DeviceType;
import id.icapps.savera.service.serial.AbstractSerialDeviceSupport;
import id.icapps.savera.service.serial.GBDeviceIoThread;
import id.icapps.savera.service.serial.GBDeviceProtocol;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes4.dex */
public class RoidmiSupport extends AbstractSerialDeviceSupport {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) RoidmiSupport.class);
    private final Handler handler = new Handler();
    private int infoRequestTries = 0;
    private final Runnable infosRunnable = new Runnable() { // from class: id.icapps.savera.service.devices.roidmi.RoidmiSupport.1
        @Override // java.lang.Runnable
        public void run() {
            RoidmiSupport.access$012(RoidmiSupport.this, 1);
            boolean infoMissing = false;
            try {
                if (RoidmiSupport.this.getDevice().getExtraInfo(DeviceService.EXTRA_LED_COLOR) == null) {
                    infoMissing = true;
                    RoidmiSupport.this.onSendConfiguration(RoidmiConst.ACTION_GET_LED_COLOR);
                }
                if (RoidmiSupport.this.getDevice().getExtraInfo(DeviceService.EXTRA_FM_FREQUENCY) == null) {
                    infoMissing = true;
                    RoidmiSupport.this.onSendConfiguration(RoidmiConst.ACTION_GET_FM_FREQUENCY);
                }
                if (RoidmiSupport.this.getDevice().getType() == DeviceType.ROIDMI3 && RoidmiSupport.this.getDevice().getBatteryVoltage() == -1.0f) {
                    infoMissing = true;
                    RoidmiSupport.this.onSendConfiguration(RoidmiConst.ACTION_GET_VOLTAGE);
                }
                if (infoMissing) {
                    if (RoidmiSupport.this.infoRequestTries < 6) {
                        RoidmiSupport.this.requestDeviceInfos((RoidmiSupport.this.infoRequestTries * 120) + 500);
                    } else {
                        RoidmiSupport.LOG.error("Failed to get Roidmi infos after 6 tries");
                    }
                }
            } catch (Exception e) {
                RoidmiSupport.LOG.error("Failed to get Roidmi infos", (Throwable) e);
            }
        }
    };

    static /* synthetic */ int access$012(RoidmiSupport x0, int x1) {
        int i = x0.infoRequestTries + x1;
        x0.infoRequestTries = i;
        return i;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void requestDeviceInfos(int delayMillis) {
        this.handler.postDelayed(this.infosRunnable, delayMillis);
    }

    @Override // id.icapps.savera.service.DeviceSupport
    public boolean connect() {
        getDeviceIOThread().start();
        requestDeviceInfos(1500);
        return true;
    }

    @Override // id.icapps.savera.service.serial.AbstractSerialDeviceSupport
    protected GBDeviceProtocol createDeviceProtocol() {
        DeviceType deviceType = getDevice().getType();
        switch (deviceType) {
            case ROIDMI:
                return new Roidmi1Protocol(getDevice());
            case ROIDMI3:
                return new Roidmi3Protocol(getDevice());
            default:
                LOG.error("Unsupported device type {} with key = {}", deviceType, deviceType.name());
                return null;
        }
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    @Override // id.icapps.savera.service.serial.AbstractSerialDeviceSupport, id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSendConfiguration(String config) {
        char c;
        LOG.debug("onSendConfiguration " + config);
        RoidmiIoThread roidmiIoThread = getDeviceIOThread();
        RoidmiProtocol roidmiProtocol = (RoidmiProtocol) getDeviceProtocol();
        switch (config.hashCode()) {
            case 629224298:
                if (config.equals(RoidmiConst.ACTION_GET_VOLTAGE)) {
                    c = 2;
                    break;
                }
                c = 65535;
                break;
            case 631391547:
                if (config.equals(RoidmiConst.ACTION_GET_LED_COLOR)) {
                    c = 0;
                    break;
                }
                c = 65535;
                break;
            case 1192069736:
                if (config.equals(RoidmiConst.ACTION_GET_FM_FREQUENCY)) {
                    c = 1;
                    break;
                }
                c = 65535;
                break;
            default:
                c = 65535;
                break;
        }
        switch (c) {
            case 0:
                roidmiIoThread.write(roidmiProtocol.encodeGetLedColor());
                return;
            case 1:
                roidmiIoThread.write(roidmiProtocol.encodeGetFmFrequency());
                return;
            case 2:
                roidmiIoThread.write(roidmiProtocol.encodeGetVoltage());
                return;
            default:
                LOG.error("Invalid Roidmi configuration " + config);
                return;
        }
    }

    @Override // id.icapps.savera.service.serial.AbstractSerialDeviceSupport
    protected GBDeviceIoThread createDeviceIOThread() {
        return new RoidmiIoThread(getDevice(), getContext(), (RoidmiProtocol) getDeviceProtocol(), this, getBluetoothAdapter());
    }

    @Override // id.icapps.savera.service.serial.AbstractSerialDeviceSupport
    public synchronized RoidmiIoThread getDeviceIOThread() {
        return (RoidmiIoThread) super.getDeviceIOThread();
    }

    @Override // id.icapps.savera.service.DeviceSupport
    public boolean useAutoConnect() {
        return false;
    }
}
