package id.icapps.savera.service.devices.garmin.messages;

import id.icapps.savera.model.NotificationType;
import id.icapps.savera.service.devices.garmin.messages.GFDIMessage;
import java.util.EnumSet;
import org.apache.commons.lang3.EnumUtils;
import p010j$.util.Objects;

/* loaded from: classes8.dex */
public class NotificationUpdateMessage extends GFDIMessage {
    private final int count;
    private final boolean hasActions;
    private final int notificationId;
    private final NotificationType notificationType;
    private final NotificationUpdateType notificationUpdateType;
    private final boolean useLegacyActions = false;

    /* JADX INFO: Access modifiers changed from: package-private */
    /* loaded from: classes8.dex */
    public enum NotificationCategory {
        OTHER,
        INCOMING_CALL,
        MISSED_CALL,
        VOICEMAIL,
        SOCIAL,
        SCHEDULE,
        EMAIL,
        NEWS,
        HEALTH_AND_FITNESS,
        BUSINESS_AND_FINANCE,
        LOCATION,
        ENTERTAINMENT,
        SMS
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* loaded from: classes8.dex */
    public enum NotificationFlag {
        BACKGROUND,
        FOREGROUND,
        UNK,
        ACTION_ACCEPT,
        ACTION_DECLINE
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* loaded from: classes8.dex */
    public enum NotificationPhoneFlags {
        LEGACY_ACTIONS,
        NEW_ACTIONS,
        HAS_ATTACHMENTS
    }

    /* loaded from: classes8.dex */
    public enum NotificationUpdateType {
        ADD,
        MODIFY,
        REMOVE
    }

    public NotificationUpdateMessage(NotificationUpdateType notificationUpdateType, NotificationType notificationType, int count, int notificationId, boolean hasActions) {
        this.garminMessage = GFDIMessage.GarminMessage.NOTIFICATION_UPDATE;
        this.notificationUpdateType = notificationUpdateType;
        this.notificationType = notificationType;
        this.count = count;
        this.notificationId = notificationId;
        this.hasActions = hasActions;
    }

    @Override // id.icapps.savera.service.devices.garmin.messages.GFDIMessage
    protected boolean generateOutgoing() {
        MessageWriter writer = new MessageWriter(this.response);
        writer.writeShort(0);
        writer.writeShort(this.garminMessage.getId());
        writer.writeByte(this.notificationUpdateType.ordinal());
        writer.writeByte(getCategoryFlags(this.notificationType));
        writer.writeByte(getCategoryValue(this.notificationType));
        writer.writeByte(this.count);
        writer.writeInt(this.notificationId);
        writer.writeByte(getNotificationPhoneFlags());
        return true;
    }

    private int getNotificationPhoneFlags() {
        EnumSet<NotificationPhoneFlags> flags = EnumSet.noneOf(NotificationPhoneFlags.class);
        if (this.hasActions) {
            flags.add(NotificationPhoneFlags.NEW_ACTIONS);
        }
        Objects.requireNonNull(this);
        return (int) EnumUtils.generateBitVector(NotificationPhoneFlags.class, flags);
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    private int getCategoryFlags(NotificationType notificationType) {
        char c;
        EnumSet<NotificationFlag> flags = EnumSet.noneOf(NotificationFlag.class);
        if (this.hasActions) {
            Objects.requireNonNull(this);
        }
        flags.add(NotificationFlag.ACTION_DECLINE);
        String genericType = notificationType.getGenericType();
        switch (genericType.hashCode()) {
            case -880060872:
                if (genericType.equals("generic_alarm_clock")) {
                    c = 6;
                    break;
                }
                c = 65535;
                break;
            case -263204672:
                if (genericType.equals("generic_chat")) {
                    c = 3;
                    break;
                }
                c = 65535;
                break;
            case -80148009:
                if (genericType.equals("generic")) {
                    c = 7;
                    break;
                }
                c = 65535;
                break;
            case 432585524:
                if (genericType.equals("generic_email")) {
                    c = 1;
                    break;
                }
                c = 65535;
                break;
            case 442608902:
                if (genericType.equals("generic_phone")) {
                    c = 0;
                    break;
                }
                c = 65535;
                break;
            case 927963861:
                if (genericType.equals("generic_social")) {
                    c = 5;
                    break;
                }
                c = 65535;
                break;
            case 1099903729:
                if (genericType.equals("generic_sms")) {
                    c = 2;
                    break;
                }
                c = 65535;
                break;
            case 1544395132:
                if (genericType.equals("generic_navigation")) {
                    c = 4;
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
            case 3:
                flags.add(NotificationFlag.FOREGROUND);
                break;
            case 4:
            case 5:
            case 6:
            case 7:
                flags.add(NotificationFlag.FOREGROUND);
                break;
        }
        return (int) EnumUtils.generateBitVector(NotificationFlag.class, flags);
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    private int getCategoryValue(NotificationType notificationType) {
        char c;
        String genericType = notificationType.getGenericType();
        switch (genericType.hashCode()) {
            case -880060872:
                if (genericType.equals("generic_alarm_clock")) {
                    c = 6;
                    break;
                }
                c = 65535;
                break;
            case -263204672:
                if (genericType.equals("generic_chat")) {
                    c = 3;
                    break;
                }
                c = 65535;
                break;
            case -80148009:
                if (genericType.equals("generic")) {
                    c = 7;
                    break;
                }
                c = 65535;
                break;
            case 432585524:
                if (genericType.equals("generic_email")) {
                    c = 1;
                    break;
                }
                c = 65535;
                break;
            case 442608902:
                if (genericType.equals("generic_phone")) {
                    c = 0;
                    break;
                }
                c = 65535;
                break;
            case 927963861:
                if (genericType.equals("generic_social")) {
                    c = 5;
                    break;
                }
                c = 65535;
                break;
            case 1099903729:
                if (genericType.equals("generic_sms")) {
                    c = 2;
                    break;
                }
                c = 65535;
                break;
            case 1544395132:
                if (genericType.equals("generic_navigation")) {
                    c = 4;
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
                return NotificationCategory.INCOMING_CALL.ordinal();
            case 1:
                return NotificationCategory.EMAIL.ordinal();
            case 2:
            case 3:
                return NotificationCategory.SMS.ordinal();
            case 4:
                return NotificationCategory.LOCATION.ordinal();
            case 5:
                return NotificationCategory.SOCIAL.ordinal();
            case 6:
            case 7:
                return NotificationCategory.OTHER.ordinal();
            default:
                return NotificationCategory.OTHER.ordinal();
        }
    }
}
