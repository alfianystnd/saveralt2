package id.icapps.savera.service.devices.withingssteelhr.communication.notification;

import id.icapps.savera.model.NotificationSpec;
import id.icapps.savera.model.NotificationType;
import id.icapps.savera.service.devices.withingssteelhr.WithingsSteelHRDeviceSupport;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes13.dex */
public class NotificationProvider {
    private static NotificationProvider instance;
    private static final Logger logger = LoggerFactory.getLogger((Class<?>) NotificationProvider.class);
    private final Map<Integer, NotificationSpec> pendingNotifications = new HashMap();
    private final WithingsSteelHRDeviceSupport support;

    public static NotificationProvider getInstance(WithingsSteelHRDeviceSupport support) {
        if (instance == null) {
            instance = new NotificationProvider(support);
        }
        return instance;
    }

    private NotificationProvider(WithingsSteelHRDeviceSupport support) {
        this.support = support;
    }

    public void notifyClient(NotificationSpec spec) {
        NotificationSource notificationSource = new NotificationSource(spec.getId(), (byte) 0, (byte) 2, mapNotificationType(spec.type), (byte) 1);
        this.pendingNotifications.put(Integer.valueOf(notificationSource.getNotificationUID()), spec);
        this.support.sendAncsNotificationSourceNotification(notificationSource);
    }

    public void handleNotificationAttributeRequest(GetNotificationAttributes request) {
        logger.debug("Request has ID: " + request.getNotificationUID());
        NotificationSpec spec = this.pendingNotifications.get(Integer.valueOf(request.getNotificationUID()));
        if (spec == null) {
            logger.info("No pending notification with notificationUID " + request.getNotificationUID());
            NotificationSource notificationSource = new NotificationSource(request.getNotificationUID(), (byte) 2, (byte) 2, (byte) 0, (byte) 1);
            this.support.sendAncsNotificationSourceNotification(notificationSource);
            return;
        }
        GetNotificationAttributesResponse response = new GetNotificationAttributesResponse(request.getNotificationUID());
        List<RequestedNotificationAttribute> requestedAttributes = request.getAttributes();
        logger.debug(requestedAttributes.size() + " attributes requested.");
        boolean complete = false;
        for (RequestedNotificationAttribute requestedAttribute : requestedAttributes) {
            NotificationAttribute attribute = new NotificationAttribute();
            attribute.setAttributeID(requestedAttribute.getAttributeID());
            attribute.setAttributeMaxLength(requestedAttribute.getAttributeMaxLength());
            logger.debug("Handling attribute " + ((int) attribute.getAttributeID()) + " with maxLength " + ((int) attribute.getAttributeLength()));
            String value = "";
            if (requestedAttribute.getAttributeID() == 0) {
                value = spec.sourceAppId;
            }
            if (requestedAttribute.getAttributeID() == 1) {
                complete = true;
                value = spec.sender != null ? spec.sender : spec.phoneNumber != null ? spec.phoneNumber : spec.sourceName != null ? spec.sourceName : "Unknown";
            }
            if (requestedAttribute.getAttributeID() == 2) {
                complete = true;
                value = spec.title != null ? spec.title : spec.subject != null ? spec.subject : StringUtils.SPACE;
            }
            if (requestedAttribute.getAttributeID() == 3) {
                complete = true;
                value = spec.body != null ? spec.body : StringUtils.SPACE;
            }
            if (value != null) {
                String value2 = value.replace(StringUtils.f882LF, StringUtils.SPACE).replace(StringUtils.f881CR, StringUtils.SPACE);
                if (requestedAttribute.getAttributeMaxLength() == 0 || requestedAttribute.getAttributeMaxLength() >= value2.length()) {
                    attribute.setValue(value2);
                } else {
                    attribute.setValue(value2.substring(0, requestedAttribute.getAttributeMaxLength()));
                }
            }
            logger.debug("Sending attribute " + ((int) attribute.getAttributeID()) + " with value " + attribute.getValue());
            response.addAttribute(attribute);
        }
        this.support.sendAncsDataSourceNotification(response);
        if (complete) {
            this.pendingNotifications.remove(Integer.valueOf(request.getNotificationUID()));
        }
    }

    public NotificationSpec getNotificationSpecForSourceAppId(String sourceAppId) {
        for (NotificationSpec notificationSpec : this.pendingNotifications.values()) {
            if (notificationSpec.sourceAppId != null && notificationSpec.sourceAppId.equalsIgnoreCase(sourceAppId)) {
                return notificationSpec;
            }
        }
        return null;
    }

    private byte mapNotificationType(NotificationType type) {
        switch (type) {
            case GENERIC_ALARM_CLOCK:
            case BUSINESS_CALENDAR:
            case GENERIC_CALENDAR:
                return (byte) 5;
            case GENERIC_EMAIL:
            case YAHOO_MAIL:
            case GOOGLE_INBOX:
            case GMAIL:
            case OUTLOOK:
                return (byte) 6;
            case GENERIC_NAVIGATION:
                return (byte) 10;
            case GENERIC_PHONE:
                return (byte) 1;
            case MAILBOX:
                return (byte) 2;
            case LINE:
            case RIOT:
            case SIGNAL:
            case WIRE:
            case SKYPE:
            case SLACK:
            case SNAPCHAT:
            case TELEGRAM:
            case THREEMA:
            case KONTALK:
            case ANTOX:
            case DISCORD:
            case TRANSIT:
            case TWITTER:
            case VIBER:
            case WECHAT:
            case WHATSAPP:
            case FACEBOOK:
            case FACEBOOK_MESSENGER:
            case LINKEDIN:
            case HIPCHAT:
            case INSTAGRAM:
            case KAKAO_TALK:
            case GENERIC_SMS:
            case GOOGLE_MESSENGER:
            case GOOGLE_HANGOUTS:
                return (byte) 4;
            default:
                return (byte) 0;
        }
    }
}
