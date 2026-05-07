package id.icapps.savera.service.devices.huawei.requests;

import id.icapps.savera.devices.huawei.HuaweiPacket;
import id.icapps.savera.devices.huawei.packets.Notifications;
import id.icapps.savera.model.CallSpec;
import id.icapps.savera.model.NotificationSpec;
import id.icapps.savera.model.NotificationType;
import id.icapps.savera.service.devices.huawei.HuaweiSupportProvider;
import id.icapps.savera.service.devices.huawei.requests.Request;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes10.dex */
public class SendNotificationRequest extends Request {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) SendNotificationRequest.class);
    private HuaweiPacket packet;

    public SendNotificationRequest(HuaweiSupportProvider support) {
        super(support);
        this.serviceId = (byte) 2;
        this.commandId = (byte) 1;
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    public static byte getNotificationType(NotificationType type) {
        char c;
        String genericType = type.getGenericType();
        switch (genericType.hashCode()) {
            case -263204672:
                if (genericType.equals("generic_chat")) {
                    c = 2;
                    break;
                }
                c = 65535;
                break;
            case -80148009:
                if (genericType.equals("generic")) {
                    c = 0;
                    break;
                }
                c = 65535;
                break;
            case 432585524:
                if (genericType.equals("generic_email")) {
                    c = 3;
                    break;
                }
                c = 65535;
                break;
            case 927963861:
                if (genericType.equals("generic_social")) {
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
            case 1:
            case 2:
                return Byte.MAX_VALUE;
            case 3:
                return (byte) 15;
            default:
                return (byte) 2;
        }
    }

    public void buildNotificationTLVFromNotificationSpec(NotificationSpec notificationSpec) {
        String title;
        String body;
        if (notificationSpec.title != null) {
            title = notificationSpec.title;
        } else {
            title = notificationSpec.sourceName;
        }
        String body2 = notificationSpec.body;
        if (body2 != null && body2.length() > this.supportProvider.getHuaweiCoordinator().getContentLength()) {
            body = notificationSpec.body.substring(0, this.supportProvider.getHuaweiCoordinator().getContentLength() - 13) + "...";
        } else {
            body = body2;
        }
        this.packet = new Notifications.NotificationActionRequest(this.paramsProvider, this.supportProvider.getNotificationId(), getNotificationType(notificationSpec.type), this.supportProvider.getHuaweiCoordinator().getContentFormat(), title, notificationSpec.sender, body, notificationSpec.sourceAppId);
    }

    public void buildNotificationTLVFromCallSpec(CallSpec callSpec) {
        this.packet = new Notifications.NotificationActionRequest(this.paramsProvider, this.supportProvider.getNotificationId(), (byte) 1, this.supportProvider.getHuaweiCoordinator().getContentFormat(), callSpec.name, callSpec.name, callSpec.name, null);
    }

    @Override // id.icapps.savera.service.devices.huawei.requests.Request
    protected List<byte[]> createRequest() throws Request.RequestCreationException {
        try {
            return this.packet.serialize();
        } catch (HuaweiPacket.CryptoException e) {
            throw new Request.RequestCreationException(e);
        }
    }

    @Override // id.icapps.savera.service.devices.huawei.requests.Request
    protected void processResponse() {
        LOG.debug("handle Notification");
    }
}
