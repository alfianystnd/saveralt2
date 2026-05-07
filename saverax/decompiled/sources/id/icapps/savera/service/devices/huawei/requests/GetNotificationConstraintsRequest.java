package id.icapps.savera.service.devices.huawei.requests;

import id.icapps.savera.devices.huawei.HuaweiPacket;
import id.icapps.savera.devices.huawei.packets.Notifications;
import id.icapps.savera.service.devices.huawei.HuaweiSupportProvider;
import id.icapps.savera.service.devices.huawei.requests.Request;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes10.dex */
public class GetNotificationConstraintsRequest extends Request {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) GetNotificationConstraintsRequest.class);

    public GetNotificationConstraintsRequest(HuaweiSupportProvider support) {
        super(support);
        this.serviceId = (byte) 2;
        this.commandId = (byte) 2;
    }

    @Override // id.icapps.savera.service.devices.huawei.requests.Request
    protected boolean requestSupported() {
        return this.supportProvider.getHuaweiCoordinator().supportsNotificationAlert() && this.supportProvider.getProtocolVersion() == 2;
    }

    @Override // id.icapps.savera.service.devices.huawei.requests.Request
    protected List<byte[]> createRequest() throws Request.RequestCreationException {
        try {
            return new Notifications.NotificationConstraints.Request(this.paramsProvider).serialize();
        } catch (HuaweiPacket.CryptoException e) {
            throw new Request.RequestCreationException(e);
        }
    }

    @Override // id.icapps.savera.service.devices.huawei.requests.Request
    protected void processResponse() throws Request.ResponseParseException {
        LOG.debug("handle Get Notification Constraint");
        if (!(this.receivedPacket instanceof Notifications.NotificationConstraints.Response)) {
            throw new Request.ResponseTypeMismatchException(this.receivedPacket, Notifications.NotificationConstraints.Response.class);
        }
        this.supportProvider.getHuaweiCoordinator().saveNotificationConstraints(((Notifications.NotificationConstraints.Response) this.receivedPacket).constraints);
    }
}
