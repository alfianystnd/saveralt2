package id.icapps.savera.model;

import id.icapps.savera.devices.pebble.PebbleColor;
import id.icapps.savera.devices.pebble.PebbleIconID;
import java.util.Arrays;
import java.util.Comparator;

/* loaded from: classes15.dex */
public enum NotificationType {
    UNKNOWN(1, PebbleColor.DarkCandyAppleRed),
    AMAZON(PebbleIconID.NOTIFICATION_AMAZON, (byte) -8),
    BBM(58, (byte) -43),
    CONVERSATIONS(77, PebbleColor.Inchworm),
    FACEBOOK(11, PebbleColor.CobaltBlue),
    FACEBOOK_MESSENGER(10, PebbleColor.BlueMoon),
    GENERIC_ALARM_CLOCK(13, (byte) -16),
    GENERIC_CALENDAR(21, PebbleColor.BlueMoon),
    GENERIC_EMAIL(19, PebbleColor.Orange),
    GENERIC_NAVIGATION(82, PebbleColor.Orange),
    GENERIC_PHONE(49, PebbleColor.JaegerGreen),
    GENERIC_SMS(45, PebbleColor.VividViolet),
    GMAIL(9, (byte) -16),
    GOOGLE_HANGOUTS(8, PebbleColor.JaegerGreen),
    GOOGLE_INBOX(61, PebbleColor.BlueMoon),
    GOOGLE_MAPS(112, PebbleColor.BlueMoon),
    GOOGLE_MESSENGER(76, PebbleColor.VividCerulean),
    GOOGLE_PHOTOS(PebbleIconID.NOTIFICATION_GOOGLE_PHOTOS, PebbleColor.BlueMoon),
    HIPCHAT(77, PebbleColor.CobaltBlue),
    INSTAGRAM(59, PebbleColor.CobaltBlue),
    KAKAO_TALK(79, (byte) -4),
    KIK(80, PebbleColor.IslamicGreen),
    LIGHTHOUSE(81, PebbleColor.PictonBlue),
    LINE(67, PebbleColor.IslamicGreen),
    LINKEDIN(115, PebbleColor.CobaltBlue),
    MAILBOX(60, PebbleColor.VividCerulean),
    OUTLOOK(64, PebbleColor.BlueMoon),
    BUSINESS_CALENDAR(21, PebbleColor.BlueMoon),
    RIOT(77, PebbleColor.LavenderIndigo),
    SIGNAL(77, PebbleColor.BlueMoon),
    WIRE(77, PebbleColor.BlueMoon),
    SKYPE(68, PebbleColor.VividCerulean),
    SLACK(PebbleIconID.NOTIFICATION_SLACK, PebbleColor.Folly),
    SNAPCHAT(69, (byte) -3),
    TELEGRAM(7, PebbleColor.VividCerulean),
    THREEMA(77, PebbleColor.JaegerGreen),
    KONTALK(77, PebbleColor.JaegerGreen),
    ANTOX(77, PebbleColor.JaegerGreen),
    DISCORD(77, (byte) -26),
    TRANSIT(82, PebbleColor.JaegerGreen),
    TWITTER(6, PebbleColor.BlueMoon),
    VIBER(70, PebbleColor.VividViolet),
    WECHAT(71, PebbleColor.KellyGreen),
    WHATSAPP(5, PebbleColor.IslamicGreen),
    YAHOO_MAIL(72, (byte) -46),
    COL_REMINDER(3, PebbleColor.IslamicGreen),
    DELTACHAT(77, PebbleColor.BlueMoon),
    ELEMENT(77, (byte) -51),
    ELEMENTX(77, (byte) -51),
    MOLLY(77, PebbleColor.LavenderIndigo);

    public final byte color;
    public final int icon;

    NotificationType(int icon, byte color) {
        this.icon = icon;
        this.color = color;
    }

    public String getFixedValue() {
        return name().toLowerCase();
    }

    public String getGenericType() {
        switch (ordinal()) {
            case 3:
            case 5:
            case 13:
            case 16:
            case 18:
            case 20:
            case 21:
            case 23:
            case 28:
            case 29:
            case 30:
            case 31:
            case 32:
            case 34:
            case 35:
            case 36:
            case 37:
            case 38:
            case 41:
            case 42:
            case 43:
            case 46:
            case 47:
            case 48:
            case 49:
                return "generic_chat";
            case 4:
            case 19:
            case 24:
            case 33:
            case 40:
                return "generic_social";
            case 6:
            case 7:
            case 8:
            case 9:
            case 10:
            case 11:
                return getFixedValue();
            case 12:
            case 14:
            case 25:
            case 26:
            case 44:
                return "generic_email";
            case 15:
            case 17:
            case 22:
            case 27:
            case 39:
            case 45:
            default:
                return "generic";
        }
    }

    public static NotificationType[] sortedValues() {
        NotificationType[] sorted = values();
        Arrays.sort(sorted, new Comparator<NotificationType>() { // from class: id.icapps.savera.model.NotificationType.1
            @Override // java.util.Comparator
            public int compare(NotificationType n1, NotificationType n2) {
                if (n1.equals(NotificationType.UNKNOWN)) {
                    return -1;
                }
                if (n2.equals(NotificationType.UNKNOWN)) {
                    return 1;
                }
                return n1.name().compareToIgnoreCase(n2.name());
            }
        });
        return sorted;
    }
}
