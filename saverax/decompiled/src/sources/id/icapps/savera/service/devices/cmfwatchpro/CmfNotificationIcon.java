package id.icapps.savera.service.devices.cmfwatchpro;

import id.icapps.savera.model.NotificationSpec;

/* loaded from: classes6.dex */
public enum CmfNotificationIcon {
    GENERIC_SMS(0),
    WHATSAPP(8),
    SNAPCHAT(9),
    WHATSAPP_BUSINESS(10),
    TRUECALLER(11),
    TELEGRAM(12),
    FACEBOOK_MESSENGER(13),
    IMO(14),
    CALLAPP(15),
    FACEBOOK(17),
    INSTAGRAM(18),
    TIKTOK(19),
    LINE(20),
    DISCORD(21),
    GOOGLE_VOICE(22),
    GMAIL(27),
    OUTLOOK(29),
    UNKNOWN(255);

    private final byte code;

    CmfNotificationIcon(int code) {
        this.code = (byte) code;
    }

    public byte getCode() {
        return this.code;
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    public static CmfNotificationIcon forNotification(NotificationSpec notificationSpec) {
        char c;
        if (notificationSpec.type == null) {
            return UNKNOWN;
        }
        try {
            return valueOf(notificationSpec.type.name());
        } catch (IllegalArgumentException e) {
            String genericType = notificationSpec.type.getGenericType();
            switch (genericType.hashCode()) {
                case -263204672:
                    if (genericType.equals("generic_chat")) {
                        c = 0;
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
                        c = 2;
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
                    return GENERIC_SMS;
                case 1:
                    return GMAIL;
                case 2:
                    return TRUECALLER;
                default:
                    return UNKNOWN;
            }
        }
    }
}
