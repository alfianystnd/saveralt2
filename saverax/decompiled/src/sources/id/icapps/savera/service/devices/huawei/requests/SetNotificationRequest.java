package id.icapps.savera.service.devices.huawei.requests;

import id.icapps.savera.GBApplication;
import id.icapps.savera.activities.devicesettings.DeviceSettingsPreferenceConst;
import id.icapps.savera.devices.huawei.HuaweiPacket;
import id.icapps.savera.devices.huawei.packets.Notifications;
import id.icapps.savera.service.devices.huawei.HuaweiSupportProvider;
import id.icapps.savera.service.devices.huawei.requests.Request;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes10.dex */
public class SetNotificationRequest extends Request {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) SetNotificationRequest.class);

    public SetNotificationRequest(HuaweiSupportProvider support) {
        super(support);
        this.serviceId = (byte) 2;
        this.commandId = (byte) 4;
    }

    @Override // id.icapps.savera.service.devices.huawei.requests.Request
    protected boolean requestSupported() {
        return this.supportProvider.getHuaweiCoordinator().supportsNotification();
    }

    @Override // id.icapps.savera.service.devices.huawei.requests.Request
    protected List<byte[]> createRequest() throws Request.RequestCreationException {
        boolean status = GBApplication.getDeviceSpecificSharedPrefs(this.supportProvider.getDevice().getAddress()).getBoolean(DeviceSettingsPreferenceConst.PREF_NOTIFICATION_ENABLE, false);
        try {
            return new Notifications.NotificationStateRequest(this.paramsProvider, status).serialize();
        } catch (HuaweiPacket.CryptoException e) {
            throw new Request.RequestCreationException(e);
        }
    }

    @Override // id.icapps.savera.service.devices.huawei.requests.Request
    protected void processResponse() {
        LOG.debug("handle Set Notification");
    }
}
