package id.icapps.savera.util;

import android.content.Context;
import android.content.pm.LauncherActivityInfo;
import android.content.pm.LauncherApps;
import android.content.pm.PackageManager;
import android.graphics.drawable.Drawable;
import android.os.UserHandle;
import android.os.UserManager;
import id.icapps.savera.C1661R;
import id.icapps.savera.model.CallSpec;
import id.icapps.savera.model.NotificationSpec;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes3.dex */
public class NotificationUtils {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) NotificationUtils.class);

    public static String getPreferredTextFor(NotificationSpec notificationSpec, int lengthBody, int lengthSubject, Context context) {
        switch (notificationSpec.type) {
            case GENERIC_ALARM_CLOCK:
                return StringUtils.getFirstOf(notificationSpec.title, notificationSpec.subject);
            case GENERIC_SMS:
            case GENERIC_EMAIL:
                return formatText(notificationSpec.sender, notificationSpec.subject, notificationSpec.body, lengthBody, lengthSubject, context);
            case GENERIC_NAVIGATION:
                return StringUtils.getFirstOf(notificationSpec.title, notificationSpec.body);
            case CONVERSATIONS:
            case FACEBOOK_MESSENGER:
            case GOOGLE_MESSENGER:
            case GOOGLE_HANGOUTS:
            case HIPCHAT:
            case KAKAO_TALK:
            case LINE:
            case RIOT:
            case SIGNAL:
            case WIRE:
            case SKYPE:
            case SNAPCHAT:
            case TELEGRAM:
            case THREEMA:
            case KONTALK:
            case ANTOX:
            case TWITTER:
            case WHATSAPP:
            case VIBER:
            case WECHAT:
                return StringUtils.ensureNotNull(notificationSpec.body);
            default:
                return "";
        }
    }

    public static String formatSender(String sender, Context context) {
        return (sender == null || sender.length() == 0) ? "" : context.getString(C1661R.string.StringUtils_sender, sender);
    }

    public static String formatText(String sender, String subject, String body, int lengthBody, int lengthSubject, Context context) {
        String fBody = StringUtils.truncate(body, lengthBody);
        String fSubject = StringUtils.truncate(subject, lengthSubject);
        String fSender = formatSender(sender, context);
        StringBuilder builder = StringUtils.join(org.apache.commons.lang3.StringUtils.SPACE, fBody, fSubject, fSender);
        return builder.toString().trim();
    }

    public static String getPreferredTextFor(CallSpec callSpec) {
        return StringUtils.getFirstOf(callSpec.name, callSpec.number);
    }

    public static Drawable getAppIcon(Context context, String packageName) {
        try {
            return context.getPackageManager().getApplicationIcon(packageName);
        } catch (PackageManager.NameNotFoundException e) {
            LOG.warn("Failed to find icon for {}, attempting fallback", packageName);
            LauncherActivityInfo launcherActivityInfo = getLauncherActivityInfo(context, packageName);
            if (launcherActivityInfo != null) {
                return launcherActivityInfo.getIcon(0);
            }
            return null;
        }
    }

    public static String getApplicationLabel(Context context, String packageName) {
        PackageManager pm = context.getPackageManager();
        try {
            return pm.getApplicationLabel(pm.getApplicationInfo(packageName, 0)).toString();
        } catch (PackageManager.NameNotFoundException e) {
            LOG.warn("Failed to find application label for {}, attempting fallback", packageName);
            LauncherActivityInfo launcherActivityInfo = getLauncherActivityInfo(context, packageName);
            if (launcherActivityInfo != null) {
                return launcherActivityInfo.getLabel().toString();
            }
            return null;
        }
    }

    private static LauncherActivityInfo getLauncherActivityInfo(Context context, String packageName) {
        try {
            LauncherApps launcherAppsService = (LauncherApps) context.getSystemService("launcherapps");
            UserManager userManager = (UserManager) context.getSystemService("user");
            List<UserHandle> userProfiles = userManager.getUserProfiles();
            for (int i = 1; i < userProfiles.size(); i++) {
                UserHandle userHandle = userProfiles.get(i);
                List<LauncherActivityInfo> activityList = launcherAppsService.getActivityList(packageName, userHandle);
                if (!activityList.isEmpty()) {
                    LOG.debug("Found {} launcher activity infos for {} in user {}", Integer.valueOf(activityList.size()), packageName, userHandle);
                    return activityList.get(0);
                }
            }
            LOG.warn("Failed to find launcher activity info for {}", packageName);
            return null;
        } catch (Exception e) {
            LOG.error("Error during launcher activity info search", (Throwable) e);
            return null;
        }
    }
}
