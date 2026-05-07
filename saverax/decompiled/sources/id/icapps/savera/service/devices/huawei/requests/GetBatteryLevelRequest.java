package id.icapps.savera.service.devices.huawei.requests;

import id.icapps.savera.C1661R;
import id.icapps.savera.GBApplication;
import id.icapps.savera.deviceevents.GBDeviceEventBatteryInfo;
import id.icapps.savera.devices.huawei.HuaweiPacket;
import id.icapps.savera.devices.huawei.packets.DeviceConfig;
import id.icapps.savera.model.BatteryState;
import id.icapps.savera.service.devices.huawei.HuaweiSupportProvider;
import id.icapps.savera.service.devices.huawei.requests.Request;
import id.icapps.savera.util.C2505GB;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes10.dex */
public class GetBatteryLevelRequest extends Request {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) GetBatteryLevelRequest.class);

    public GetBatteryLevelRequest(HuaweiSupportProvider support) {
        super(support);
        this.serviceId = (byte) 1;
        this.commandId = (byte) 8;
    }

    @Override // id.icapps.savera.service.devices.huawei.requests.Request
    protected List<byte[]> createRequest() throws Request.RequestCreationException {
        try {
            return new DeviceConfig.BatteryLevel.Request(this.paramsProvider).serialize();
        } catch (HuaweiPacket.CryptoException e) {
            throw new Request.RequestCreationException(e);
        }
    }

    @Override // id.icapps.savera.service.devices.huawei.requests.Request
    protected void processResponse() throws Request.ResponseParseException {
        LOG.debug("handle Battery Level");
        if (!(this.receivedPacket instanceof DeviceConfig.BatteryLevel.Response)) {
            throw new Request.ResponseTypeMismatchException(this.receivedPacket, DeviceConfig.BatteryLevel.Response.class);
        }
        byte batteryLevel = ((DeviceConfig.BatteryLevel.Response) this.receivedPacket).level;
        getDevice().setBatteryLevel(batteryLevel);
        GBDeviceEventBatteryInfo batteryInfo = new GBDeviceEventBatteryInfo();
        batteryInfo.state = BatteryState.BATTERY_NORMAL;
        batteryInfo.level = batteryLevel & 255;
        this.supportProvider.evaluateGBDeviceEvent(batteryInfo);
        if (GBApplication.getDevicePrefs(getDevice()).getBatteryPollingEnabled() && !this.supportProvider.startBatteryRunnerDelayed()) {
            C2505GB.toast(getContext(), C1661R.string.battery_polling_failed_start, 0, 3);
            LOG.error("Failed to start the battery polling");
        }
    }
}
