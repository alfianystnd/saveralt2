package id.icapps.savera.service.devices.huawei.requests;

import id.icapps.savera.devices.huawei.HuaweiPacket;
import id.icapps.savera.devices.huawei.packets.Notifications;
import id.icapps.savera.service.devices.huawei.HuaweiSupportProvider;
import id.icapps.savera.service.devices.huawei.requests.Request;
import java.util.List;

/* loaded from: classes10.dex */
public class StopNotificationRequest extends Request {
    public StopNotificationRequest(HuaweiSupportProvider support) {
        super(support);
        this.serviceId = (byte) 2;
        this.commandId = (byte) 1;
        this.addToResponse = false;
    }

    @Override // id.icapps.savera.service.devices.huawei.requests.Request
    protected List<byte[]> createRequest() throws Request.RequestCreationException {
        try {
            return new Notifications.NotificationActionRequest(this.paramsProvider, this.supportProvider.getNotificationId(), (byte) 12, this.supportProvider.getHuaweiCoordinator().getContentFormat(), null, null, null, null).serialize();
        } catch (HuaweiPacket.CryptoException e) {
            throw new Request.RequestCreationException(e);
        }
    }
}
