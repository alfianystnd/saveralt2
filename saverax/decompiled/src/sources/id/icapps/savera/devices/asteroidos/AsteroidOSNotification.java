package id.icapps.savera.devices.asteroidos;

import id.icapps.savera.GBApplication;
import id.icapps.savera.R;
import id.icapps.savera.model.CallSpec;
import id.icapps.savera.model.NotificationSpec;
import id.icapps.savera.model.NotificationType;
import java.util.Locale;

/* loaded from: classes10.dex */
public class AsteroidOSNotification {
    private String applicationName;
    private String body;
    private String icon;

    /* renamed from: id, reason: collision with root package name */
    private Integer f29id;
    private String packageName;
    private Boolean remove;
    private String summary;
    private VibrationStrength vibrationStrength;

    /* loaded from: classes10.dex */
    public enum VibrationStrength {
        STRONG,
        NORMAL,
        RINGTONE,
        NONE;

        @Override // java.lang.Enum
        public String toString() {
            return name().toLowerCase(Locale.ROOT);
        }
    }

    public AsteroidOSNotification(NotificationSpec spec) {
        this.packageName = null;
        this.applicationName = null;
        this.body = null;
        this.summary = null;
        this.icon = null;
        this.remove = false;
        this.vibrationStrength = VibrationStrength.NORMAL;
        this.body = spec.body;
        this.applicationName = spec.sourceName;
        this.summary = spec.subject;
        this.f29id = Integer.valueOf(spec.getId());
        this.packageName = spec.sourceAppId;
        this.icon = gbNotificationTypeToIcon(spec.type);
    }

    public AsteroidOSNotification(CallSpec callSpec) {
        this.packageName = null;
        this.applicationName = null;
        this.body = null;
        this.summary = null;
        this.icon = null;
        this.remove = false;
        this.vibrationStrength = VibrationStrength.NORMAL;
        switch (callSpec.command) {
            case 2:
                this.applicationName = GBApplication.getContext().getString(R.string.pref_screen_notification_profile_incoming_call);
                this.summary = callSpec.name;
                this.body = callSpec.number;
                this.vibrationStrength = VibrationStrength.RINGTONE;
                this.f29id = Integer.valueOf((callSpec.name + callSpec.number).hashCode());
                this.icon = "ios-call-outline";
                return;
            case 3:
                return;
            default:
                this.f29id = Integer.valueOf((callSpec.name + callSpec.number).hashCode());
                this.remove = true;
                return;
        }
    }

    public AsteroidOSNotification(int id2) {
        this.packageName = null;
        this.applicationName = null;
        this.body = null;
        this.summary = null;
        this.icon = null;
        this.remove = false;
        this.vibrationStrength = VibrationStrength.NORMAL;
        this.f29id = Integer.valueOf(id2);
        this.remove = true;
    }

    public String toString() {
        if (this.remove.booleanValue()) {
            return "<removed><id>" + this.f29id + "</id></removed>";
        }
        String retString = "<insert>";
        if (this.f29id != null) {
            retString = retString + "<id>" + this.f29id + "</id>";
        }
        String retString2 = retString + "<vb>" + this.vibrationStrength.toString() + "</vb>";
        if (this.packageName != null) {
            retString2 = retString2 + "<pn>" + this.packageName + "</pn>";
        }
        if (this.applicationName != null) {
            retString2 = retString2 + "<an>" + this.applicationName + "</an>";
        }
        if (this.icon != null) {
            retString2 = retString2 + "<ai>" + this.icon + "</ai>";
        }
        if (this.summary != null) {
            retString2 = retString2 + "<su>" + this.summary + "</su>";
        }
        if (this.body != null) {
            retString2 = retString2 + "<bo>" + this.body + "</bo>";
        }
        return retString2 + "</insert>";
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    public String gbNotificationTypeToIcon(NotificationType type) {
        char c;
        switch (type) {
            case FACEBOOK:
                return "logo-facebook";
            case INSTAGRAM:
                return "logo-instagram";
            case LINKEDIN:
                return "logo-linkedin";
            case SIGNAL:
                return "logo-signal";
            case SKYPE:
                return "logo-skype";
            case SNAPCHAT:
                return "logo-snapchat";
            case TWITTER:
                return "logo-twitter";
            case WHATSAPP:
                return "logo-whatsapp";
            case YAHOO_MAIL:
                return "logo-yahoo";
            default:
                String genericType = type.getGenericType();
                switch (genericType.hashCode()) {
                    case -880060872:
                        if (genericType.equals("generic_alarm_clock")) {
                            c = 3;
                            break;
                        }
                        c = 65535;
                        break;
                    case -263204672:
                        if (genericType.equals("generic_chat")) {
                            c = 5;
                            break;
                        }
                        c = 65535;
                        break;
                    case 432585524:
                        if (genericType.equals("generic_email")) {
                            c = 0;
                            break;
                        }
                        c = 65535;
                        break;
                    case 927963861:
                        if (genericType.equals("generic_social")) {
                            c = 4;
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
                        return "ios-mail-outline";
                    case 1:
                        return "ios-navigate-outline";
                    case 2:
                        return "ios-chatboxes-outline";
                    case 3:
                        return "ios-alarm-outline";
                    case 4:
                        return "ios-people-outline";
                    case 5:
                        return "ios-chatbubbles-outline";
                    default:
                        return "ios-notifications-outline";
                }
        }
    }
}
