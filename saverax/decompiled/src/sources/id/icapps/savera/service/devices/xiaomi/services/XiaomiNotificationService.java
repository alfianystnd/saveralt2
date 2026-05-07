package id.icapps.savera.service.devices.xiaomi.services;

import android.graphics.drawable.Drawable;
import android.os.Build;
import ch.qos.logback.classic.spi.CallerData;
import id.icapps.savera.BuildConfig;
import id.icapps.savera.activities.devicesettings.DeviceSettingsPreferenceConst;
import id.icapps.savera.deviceevents.GBDeviceEventCallControl;
import id.icapps.savera.deviceevents.GBDeviceEventNotificationControl;
import id.icapps.savera.deviceevents.GBDeviceEventUpdatePreferences;
import id.icapps.savera.devices.huami.HuamiConst;
import id.icapps.savera.model.CallSpec;
import id.icapps.savera.model.CannedMessagesSpec;
import id.icapps.savera.model.NotificationSpec;
import id.icapps.savera.proto.xiaomi.XiaomiProto;
import id.icapps.savera.service.devices.xiaomi.XiaomiBitmapUtils;
import id.icapps.savera.service.devices.xiaomi.XiaomiPreferences;
import id.icapps.savera.service.devices.xiaomi.XiaomiSupport;
import id.icapps.savera.service.devices.xiaomi.services.XiaomiDataUploadService;
import id.icapps.savera.util.LimitedQueue;
import id.icapps.savera.util.NotificationUtils;
import id.icapps.savera.util.Prefs;
import id.icapps.savera.util.StringUtils;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.Locale;
import java.util.Queue;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes6.dex */
public class XiaomiNotificationService extends AbstractXiaomiService implements XiaomiDataUploadService.Callback {
    public static final int CMD_CALL_IGNORE = 5;
    public static final int CMD_CALL_REJECT = 2;
    public static final int CMD_CALL_REPLY_ACK = 14;
    public static final int CMD_CALL_REPLY_SEND = 13;
    public static final int CMD_CANNED_MESSAGES_GET = 9;
    public static final int CMD_CANNED_MESSAGES_SET = 12;
    public static final int CMD_NOTIFICATION_DISMISS = 1;
    public static final int CMD_NOTIFICATION_ICON_QUERY = 16;
    public static final int CMD_NOTIFICATION_ICON_REQUEST = 15;
    public static final int CMD_NOTIFICATION_SEND = 0;
    public static final int CMD_OPEN_ON_PHONE = 8;
    public static final int CMD_SCREEN_ON_ON_NOTIFICATIONS_GET = 6;
    public static final int CMD_SCREEN_ON_ON_NOTIFICATIONS_SET = 7;
    public static final int COMMAND_TYPE = 7;
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) XiaomiNotificationService.class);
    private static final SimpleDateFormat TIMESTAMP_SDF = new SimpleDateFormat("yyyyMMdd'T'HHmmss", Locale.ROOT);
    private String iconPackageName;
    private final LimitedQueue<Integer, String> mNotificationKey;
    private final LimitedQueue<Integer, String> mNotificationPackageName;
    private final Queue<String> mPackages;

    public XiaomiNotificationService(XiaomiSupport support) {
        super(support);
        this.mPackages = new LinkedList();
        this.mNotificationPackageName = new LimitedQueue<>(128);
        this.mNotificationKey = new LimitedQueue<>(128);
    }

    @Override // id.icapps.savera.service.devices.xiaomi.services.AbstractXiaomiService
    public void initialize() {
        getSupport().sendCommand("get screen on on notifications", 7, 6);
        requestCannedMessages();
    }

    @Override // id.icapps.savera.service.devices.xiaomi.services.AbstractXiaomiService
    public void handleCommand(XiaomiProto.Command cmd) {
        GBDeviceEventCallControl deviceEvtCallControl = new GBDeviceEventCallControl();
        GBDeviceEventNotificationControl deviceEvtNotificationControl = new GBDeviceEventNotificationControl();
        switch (cmd.getSubtype()) {
            case 1:
                LOG.info("Watch dismiss {} notifications", Integer.valueOf(cmd.getNotification().getNotificationDismiss().getNotificationIdCount()));
                for (XiaomiProto.NotificationId notificationId : cmd.getNotification().getNotificationDismiss().getNotificationIdList()) {
                    LOG.debug("Watch dismiss {}", Integer.valueOf(notificationId.getId()));
                    deviceEvtNotificationControl.handle = notificationId.getId();
                    deviceEvtNotificationControl.event = GBDeviceEventNotificationControl.Event.DISMISS;
                    getSupport().evaluateGBDeviceEvent(deviceEvtNotificationControl);
                }
                return;
            case 2:
                LOG.debug("Reject call");
                deviceEvtCallControl.event = GBDeviceEventCallControl.Event.REJECT;
                getSupport().evaluateGBDeviceEvent(deviceEvtCallControl);
                return;
            case 3:
            case 4:
            case 7:
            case 10:
            case 11:
            case 12:
            case 14:
            default:
                LOG.warn("Unhandled notification command {}", Integer.valueOf(cmd.getSubtype()));
                return;
            case 5:
                LOG.debug("Ignore call");
                deviceEvtCallControl.event = GBDeviceEventCallControl.Event.IGNORE;
                getSupport().evaluateGBDeviceEvent(deviceEvtCallControl);
                return;
            case 6:
                boolean screenOnOnNotifications = cmd.getNotification().getScreenOnOnNotifications();
                LOG.debug("Got screen on on notifications: {}", Boolean.valueOf(screenOnOnNotifications));
                GBDeviceEventUpdatePreferences eventUpdatePreferences = new GBDeviceEventUpdatePreferences(DeviceSettingsPreferenceConst.PREF_SCREEN_ON_ON_NOTIFICATIONS, Boolean.valueOf(screenOnOnNotifications)).withPreference(XiaomiPreferences.FEAT_SCREEN_ON_ON_NOTIFICATIONS, true);
                getSupport().evaluateGBDeviceEvent(eventUpdatePreferences);
                return;
            case 8:
                LOG.debug("Open on phone {}", Integer.valueOf(cmd.getNotification().getOpenOnPhone().getId()));
                deviceEvtNotificationControl.handle = cmd.getNotification().getOpenOnPhone().getId();
                deviceEvtNotificationControl.event = GBDeviceEventNotificationControl.Event.OPEN;
                getSupport().evaluateGBDeviceEvent(deviceEvtNotificationControl);
                break;
            case 9:
                break;
            case 13:
                handleCannedSmsReply(cmd.getNotification().getNotificationReply());
                return;
            case 15:
                handleNotificationIconRequest(cmd.getNotification().getNotificationIconRequest());
                return;
            case 16:
                handleNotificationIconQuery(cmd.getNotification().getNotificationIconQuery());
                return;
        }
        handleCannedMessages(cmd.getNotification().getCannedMessages());
    }

    @Override // id.icapps.savera.service.devices.xiaomi.services.AbstractXiaomiService
    public boolean onSendConfiguration(String config, Prefs prefs) {
        char c;
        switch (config.hashCode()) {
            case -44035947:
                if (config.equals(DeviceSettingsPreferenceConst.PREF_SCREEN_ON_ON_NOTIFICATIONS)) {
                    c = 0;
                    break;
                }
            default:
                c = 65535;
                break;
        }
        switch (c) {
            case 0:
                setScreenOnOnNotifications();
                return true;
            default:
                return super.onSendConfiguration(config, prefs);
        }
    }

    public void onNotification(NotificationSpec notificationSpec) {
        if (!getDevicePrefs().getBoolean(DeviceSettingsPreferenceConst.PREF_SEND_APP_NOTIFICATIONS, true)) {
            LOG.debug("App notifications disabled - ignoring");
            return;
        }
        XiaomiProto.Notification3.Builder notification3 = XiaomiProto.Notification3.newBuilder().setId(notificationSpec.getId()).setUnknown4("").setTimestamp(TIMESTAMP_SDF.format(new Date(notificationSpec.when)));
        if (notificationSpec.sourceAppId != null) {
            notification3.setPackage(notificationSpec.sourceAppId);
        } else {
            notification3.setPackage(BuildConfig.APPLICATION_ID);
        }
        this.mNotificationPackageName.add(Integer.valueOf(notificationSpec.getId()), notificationSpec.sourceAppId);
        this.mNotificationKey.add(Integer.valueOf(notificationSpec.getId()), notificationSpec.key);
        this.mPackages.add(notification3.getPackage());
        if (this.mPackages.size() > 32) {
            this.mPackages.poll();
        }
        String senderOrTitle = StringUtils.getFirstOf(notificationSpec.sender, notificationSpec.title);
        if (!senderOrTitle.isEmpty()) {
            notification3.setTitle(senderOrTitle);
        }
        if (notificationSpec.body != null) {
            notification3.setBody(notificationSpec.body);
        }
        if (notificationSpec.sourceName != null) {
            notification3.setAppName(notificationSpec.sourceName);
        } else {
            notification3.setAppName(HuamiConst.PREF_BUTTON_ACTION_SELECTION_OFF);
        }
        if (notificationSpec.key != null) {
            notification3.setKey(notificationSpec.key);
            notification3.setOpenOnPhone(true);
        }
        XiaomiProto.Notification2 notification2 = XiaomiProto.Notification2.newBuilder().setNotification3(notification3).build();
        XiaomiProto.Notification notification = XiaomiProto.Notification.newBuilder().setNotification2(notification2).build();
        getSupport().sendCommand("send notification " + notificationSpec.getId(), XiaomiProto.Command.newBuilder().setType(7).setSubtype(0).setNotification(notification).build());
    }

    public void onDeleteNotification(int id2) {
        if (!getDevicePrefs().getBoolean(DeviceSettingsPreferenceConst.PREF_SEND_APP_NOTIFICATIONS, true)) {
            LOG.debug("App notifications disabled - ignoring delete");
            return;
        }
        if (this.mNotificationPackageName.lookup(Integer.valueOf(id2)) == null) {
            LOG.warn("Unable to lookup notification {} to delete", Integer.valueOf(id2));
            return;
        }
        XiaomiProto.NotificationId notificationId = XiaomiProto.NotificationId.newBuilder().setId(id2).setPackage(this.mNotificationPackageName.lookup(Integer.valueOf(id2))).setKey(this.mNotificationKey.lookup(Integer.valueOf(id2))).build();
        XiaomiProto.NotificationDismiss notificationDismiss = XiaomiProto.NotificationDismiss.newBuilder().addNotificationId(notificationId).build();
        XiaomiProto.Notification notification = XiaomiProto.Notification.newBuilder().setNotificationDismiss(notificationDismiss).build();
        getSupport().sendCommand("delete notification " + id2, XiaomiProto.Command.newBuilder().setType(7).setSubtype(1).setNotification(notification).build());
    }

    public void onSetCallState(CallSpec callSpec) {
        if (callSpec.command == 3) {
            return;
        }
        if (callSpec.command != 2) {
            XiaomiProto.NotificationDismiss.Builder notification4 = XiaomiProto.NotificationDismiss.newBuilder().addNotificationId(XiaomiProto.NotificationId.newBuilder().setId(0).setPackage("phone"));
            XiaomiProto.Notification notification = XiaomiProto.Notification.newBuilder().setNotificationDismiss(notification4).build();
            getSupport().sendCommand("send call end", XiaomiProto.Command.newBuilder().setType(7).setSubtype(1).setNotification(notification).build());
            return;
        }
        XiaomiProto.Notification3.Builder notification3 = XiaomiProto.Notification3.newBuilder().setId(0).setUnknown4("").setIsCall(true).setRepliesAllowed(canSendSms()).setTimestamp(TIMESTAMP_SDF.format(new Date()));
        notification3.setPackage("phone");
        notification3.setAppName("phone");
        if (callSpec.name != null) {
            notification3.setTitle(callSpec.name);
        } else {
            notification3.setTitle(CallerData.NA);
        }
        if (callSpec.number != null) {
            notification3.setBody(callSpec.number);
        } else {
            notification3.setBody(CallerData.NA);
        }
        XiaomiProto.Notification2 notification2 = XiaomiProto.Notification2.newBuilder().setNotification3(notification3).build();
        XiaomiProto.Notification notification5 = XiaomiProto.Notification.newBuilder().setNotification2(notification2).build();
        getSupport().sendCommand("send call", XiaomiProto.Command.newBuilder().setType(7).setSubtype(0).setNotification(notification5).build());
    }

    private void setScreenOnOnNotifications() {
        Prefs prefs = getDevicePrefs();
        boolean screenOnOnNotificationsEnabled = prefs.getBoolean(DeviceSettingsPreferenceConst.PREF_SCREEN_ON_ON_NOTIFICATIONS, true);
        LOG.info("Setting screen on on notification: {}", Boolean.valueOf(screenOnOnNotificationsEnabled));
        getSupport().sendCommand("set screen on on notification", XiaomiProto.Command.newBuilder().setType(7).setSubtype(7).setNotification(XiaomiProto.Notification.newBuilder().setScreenOnOnNotifications(screenOnOnNotificationsEnabled).build()).build());
    }

    public void onSetCannedMessages(CannedMessagesSpec cannedMessagesSpec) {
        if (cannedMessagesSpec.type != 1) {
            LOG.warn("Got unsupported canned messages type: {}", Integer.valueOf(cannedMessagesSpec.type));
            return;
        }
        int i = 0;
        int minReplies = getDevicePrefs().getInt(XiaomiPreferences.PREF_CANNED_MESSAGES_MIN, 0);
        int maxReplies = getDevicePrefs().getInt(XiaomiPreferences.PREF_CANNED_MESSAGES_MAX, 0);
        if (maxReplies == 0) {
            LOG.warn("Attempting to set canned messages, but max replies is 0");
            return;
        }
        XiaomiProto.CannedMessages.Builder cannedMessagesBuilder = XiaomiProto.CannedMessages.newBuilder().setMinReplies(minReplies).setMaxReplies(maxReplies);
        int i2 = 0;
        String[] strArr = cannedMessagesSpec.cannedMessages;
        int length = strArr.length;
        while (true) {
            if (i >= length) {
                break;
            }
            String cannedMessage = strArr[i];
            if (i2 >= maxReplies) {
                LOG.warn("Got too many canned messages ({}), limit is {}", Integer.valueOf(cannedMessagesSpec.cannedMessages.length), Integer.valueOf(maxReplies));
                break;
            } else {
                cannedMessagesBuilder.addReply(cannedMessage);
                i2++;
                i++;
            }
        }
        while (i2 < minReplies) {
            cannedMessagesBuilder.addReply("-");
            i2++;
        }
        XiaomiProto.Notification.Builder notificationBuilder = XiaomiProto.Notification.newBuilder().setCannedMessages(cannedMessagesBuilder);
        getSupport().sendCommand("set canned messages", XiaomiProto.Command.newBuilder().setType(7).setSubtype(12).setNotification(notificationBuilder).build());
    }

    public void requestCannedMessages() {
        getSupport().sendCommand("get canned messages", XiaomiProto.Command.newBuilder().setType(7).setSubtype(9).setNotification(XiaomiProto.Notification.newBuilder().setUnknown8(1)).build());
    }

    public void handleCannedMessages(XiaomiProto.CannedMessages cannedMessages) {
        LOG.info("Got {} canned messages", Integer.valueOf(cannedMessages.getReplyCount()));
        int minReplies = cannedMessages.getMinReplies();
        int maxReplies = cannedMessages.getMaxReplies();
        GBDeviceEventUpdatePreferences gbDeviceEventUpdatePreferences = new GBDeviceEventUpdatePreferences().withPreference(XiaomiPreferences.PREF_CANNED_MESSAGES_MIN, Integer.valueOf(minReplies)).withPreference(XiaomiPreferences.PREF_CANNED_MESSAGES_MAX, Integer.valueOf(maxReplies));
        int i = 1;
        for (String reply : cannedMessages.getReplyList()) {
            gbDeviceEventUpdatePreferences.withPreference("canned_message_dismisscall_" + i, reply);
            i++;
            if (i > maxReplies || i > 16) {
                LOG.warn("Got too many canned messages ({})", Integer.valueOf(i));
                break;
            }
        }
        for (int j = i; j <= maxReplies; j++) {
            gbDeviceEventUpdatePreferences.withPreference("canned_message_dismisscall_" + j, null);
        }
        getSupport().evaluateGBDeviceEvent(gbDeviceEventUpdatePreferences);
    }

    public boolean canSendSms() {
        return Build.VERSION.SDK_INT < 23 || getSupport().getContext().checkSelfPermission("android.permission.SEND_SMS") == 0;
    }

    private void handleNotificationIconQuery(XiaomiProto.NotificationIconPackage notificationIconPackage) {
        LOG.debug("Watch querying notification icon for {}", notificationIconPackage.getPackage());
        this.iconPackageName = notificationIconPackage.getPackage();
        if (NotificationUtils.getAppIcon(getSupport().getContext(), this.iconPackageName) == null) {
            Iterator<String> it = this.mPackages.iterator();
            while (true) {
                if (!it.hasNext()) {
                    break;
                }
                String fullPackage = it.next();
                if (fullPackage.startsWith(this.iconPackageName)) {
                    this.iconPackageName = fullPackage;
                    break;
                }
            }
            if (this.iconPackageName.equals(notificationIconPackage.getPackage())) {
                LOG.warn("Failed to match a full package for {}", this.iconPackageName);
                return;
            } else if (NotificationUtils.getAppIcon(getSupport().getContext(), this.iconPackageName) == null) {
                LOG.warn("Failed to find icon for {} and {}", notificationIconPackage.getPackage(), this.iconPackageName);
                return;
            }
        }
        getSupport().sendCommand("send notification reply for " + this.iconPackageName, XiaomiProto.Command.newBuilder().setType(7).setSubtype(15).setNotification(XiaomiProto.Notification.newBuilder().setNotificationIconReply(notificationIconPackage)).build());
    }

    private void handleCannedSmsReply(XiaomiProto.NotificationReply notificationReply) {
        String phoneNumber = notificationReply.getNumber();
        if (phoneNumber == null) {
            LOG.warn("Missing phone number for sms reply");
            ackSmsReply(false);
            return;
        }
        String message = notificationReply.getMessage();
        if (message == null) {
            LOG.warn("Missing message for sms reply");
            ackSmsReply(false);
            return;
        }
        LOG.debug("Sending SMS message '{}' to number '{}' and rejecting call", message, phoneNumber);
        GBDeviceEventNotificationControl devEvtNotificationControl = new GBDeviceEventNotificationControl();
        devEvtNotificationControl.handle = -1L;
        devEvtNotificationControl.phoneNumber = phoneNumber;
        devEvtNotificationControl.reply = message;
        devEvtNotificationControl.event = GBDeviceEventNotificationControl.Event.REPLY;
        getSupport().evaluateGBDeviceEvent(devEvtNotificationControl);
        GBDeviceEventCallControl rejectCallCmd = new GBDeviceEventCallControl(GBDeviceEventCallControl.Event.REJECT);
        getSupport().evaluateGBDeviceEvent(rejectCallCmd);
        ackSmsReply(true);
    }

    private void ackSmsReply(boolean z) {
        getSupport().sendCommand("ack sms reply success=" + z, XiaomiProto.Command.newBuilder().setType(7).setSubtype(14).setNotification(XiaomiProto.Notification.newBuilder().setNotificationReplyStatus(!z ? 1 : 0)).build());
    }

    private void handleNotificationIconRequest(XiaomiProto.NotificationIconRequest notificationIconRequest) {
        if (this.iconPackageName == null) {
            LOG.warn("No icon package name");
            return;
        }
        int status = notificationIconRequest.getStatus();
        int pixelFormat = notificationIconRequest.getPixelFormat();
        int size = notificationIconRequest.getSize();
        LOG.debug("Got notification icon request for size {} for {}, status={}, pixelFormat={} ({})", Integer.valueOf(size), this.iconPackageName, Integer.valueOf(status), XiaomiBitmapUtils.getPixelFormatString(pixelFormat), Integer.valueOf(pixelFormat));
        if (status != 0) {
            return;
        }
        Drawable icon = NotificationUtils.getAppIcon(getSupport().getContext(), this.iconPackageName);
        if (icon == null) {
            LOG.warn("Failed to get icon for {}", this.iconPackageName);
            return;
        }
        byte[] bitmap = XiaomiBitmapUtils.convertToPixelFormat(pixelFormat, icon, size, size);
        if (bitmap == null || bitmap.length == 0) {
            LOG.error("Failed to convert app icon");
        } else {
            getSupport().getDataUploadService().setCallback(this);
            getSupport().getDataUploadService().requestUpload((byte) 50, bitmap);
        }
    }

    @Override // id.icapps.savera.service.devices.xiaomi.services.XiaomiDataUploadService.Callback
    public void onUploadFinish(boolean success) {
        LOG.debug("Notification icon upload finished: {}", Boolean.valueOf(success));
        getSupport().getConnectionSpecificSupport().runOnQueue("notification icon upload finish", new Runnable() { // from class: id.icapps.savera.service.devices.xiaomi.services.XiaomiNotificationService$$ExternalSyntheticLambda0
            @Override // java.lang.Runnable
            public final void run() {
                XiaomiNotificationService.this.m713x6dba0180();
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$onUploadFinish$0$id-icapps-savera-service-devices-xiaomi-services-XiaomiNotificationService, reason: not valid java name */
    public /* synthetic */ void m713x6dba0180() {
        getSupport().getDataUploadService().setCallback(null);
    }

    @Override // id.icapps.savera.service.devices.xiaomi.services.XiaomiDataUploadService.Callback
    public void onUploadProgress(int progressPercent) {
        LOG.debug("Notification icon upload progress: {}", Integer.valueOf(progressPercent));
    }
}
