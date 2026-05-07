package id.icapps.savera.service.devices.huami.zeppos.services;

import android.graphics.Bitmap;
import android.graphics.drawable.Drawable;
import id.icapps.savera.BuildConfig;
import id.icapps.savera.activities.devicesettings.DeviceSettingsPreferenceConst;
import id.icapps.savera.deviceevents.GBDeviceEventCallControl;
import id.icapps.savera.deviceevents.GBDeviceEventNotificationControl;
import id.icapps.savera.model.CallSpec;
import id.icapps.savera.model.NotificationSpec;
import id.icapps.savera.model.NotificationType;
import id.icapps.savera.service.btle.BLETypeConversions;
import id.icapps.savera.service.btle.TransactionBuilder;
import id.icapps.savera.service.devices.huami.zeppos.AbstractZeppOsService;
import id.icapps.savera.service.devices.huami.zeppos.ZeppOsSupport;
import id.icapps.savera.service.devices.huami.zeppos.services.ZeppOsFileTransferService;
import id.icapps.savera.util.BitmapUtil;
import id.icapps.savera.util.LimitedQueue;
import id.icapps.savera.util.NotificationUtils;
import id.icapps.savera.util.StringUtils;
import java.io.ByteArrayOutputStream;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import org.apache.commons.lang3.ArrayUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes9.dex */
public class ZeppOsNotificationService extends AbstractZeppOsService {
    public static final short ENDPOINT = 30;
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) ZeppOsNotificationService.class);
    public static final byte NOTIFICATION_CALL_STATE_END = 2;
    public static final byte NOTIFICATION_CALL_STATE_START = 0;
    public static final byte NOTIFICATION_CMD_DISMISS = 5;
    public static final byte NOTIFICATION_CMD_ICON_REQUEST = 16;
    public static final byte NOTIFICATION_CMD_ICON_REQUEST_ACK = 17;
    public static final byte NOTIFICATION_CMD_REPLY = 4;
    public static final byte NOTIFICATION_CMD_REPLY_ACK = 6;
    public static final byte NOTIFICATION_CMD_SEND = 3;
    public static final byte NOTIFICATION_DISMISS_MUTE_CALL = 2;
    public static final byte NOTIFICATION_DISMISS_NOTIFICATION = 3;
    public static final byte NOTIFICATION_DISMISS_REJECT_CALL = 1;
    public static final byte NOTIFICATION_SUBCMD_DISMISS_FROM_PHONE = 2;
    public static final byte NOTIFICATION_SUBCMD_SHOW = 0;
    public static final byte NOTIFICATION_TYPE_CALL = 3;
    public static final byte NOTIFICATION_TYPE_NORMAL = -6;
    public static final byte NOTIFICATION_TYPE_SMS = 5;
    private final ZeppOsFileTransferService fileTransferService;
    private final LimitedQueue<Integer, Long> mNotificationReplyAction;

    public ZeppOsNotificationService(ZeppOsSupport support, ZeppOsFileTransferService fileTransferService) {
        super(support, true);
        this.mNotificationReplyAction = new LimitedQueue<>(16);
        this.fileTransferService = fileTransferService;
    }

    @Override // id.icapps.savera.service.devices.huami.zeppos.AbstractZeppOsService
    public short getEndpoint() {
        return (short) 30;
    }

    @Override // id.icapps.savera.service.devices.huami.zeppos.AbstractZeppOsService
    public void handlePayload(byte[] payload) {
        GBDeviceEventNotificationControl deviceEvtNotificationControl = new GBDeviceEventNotificationControl();
        GBDeviceEventCallControl deviceEvtCallControl = new GBDeviceEventCallControl();
        switch (payload[0]) {
            case 4:
                int notificationId = BLETypeConversions.toUint32(ArrayUtils.subarray(payload, 1, 5));
                Long replyHandle = this.mNotificationReplyAction.lookup(Integer.valueOf(notificationId));
                if (replyHandle == null) {
                    LOG.warn("Failed to find reply handle for notification ID {}", Integer.valueOf(notificationId));
                    return;
                }
                String replyMessage = StringUtils.untilNullTerminator(payload, 5);
                if (replyMessage == null) {
                    LOG.warn("Failed to parse reply message for notification ID {}", Integer.valueOf(notificationId));
                    return;
                }
                LOG.info("Got reply to notification {} with '{}'", Integer.valueOf(notificationId), replyMessage);
                deviceEvtNotificationControl.handle = replyHandle.longValue();
                deviceEvtNotificationControl.event = GBDeviceEventNotificationControl.Event.REPLY;
                deviceEvtNotificationControl.reply = replyMessage;
                evaluateGBDeviceEvent(deviceEvtNotificationControl);
                ackNotificationReply(notificationId);
                deleteNotification(notificationId);
                return;
            case 5:
                switch (payload[1]) {
                    case 1:
                        LOG.info("Reject call");
                        deviceEvtCallControl.event = GBDeviceEventCallControl.Event.REJECT;
                        evaluateGBDeviceEvent(deviceEvtCallControl);
                        return;
                    case 2:
                        LOG.info("Mute call");
                        deviceEvtCallControl.event = GBDeviceEventCallControl.Event.IGNORE;
                        evaluateGBDeviceEvent(deviceEvtCallControl);
                        return;
                    case 3:
                        int dismissNotificationId = BLETypeConversions.toUint32(ArrayUtils.subarray(payload, 2, 6));
                        LOG.info("Dismiss notification {}", Integer.valueOf(dismissNotificationId));
                        deviceEvtNotificationControl.handle = dismissNotificationId;
                        deviceEvtNotificationControl.event = GBDeviceEventNotificationControl.Event.DISMISS;
                        evaluateGBDeviceEvent(deviceEvtNotificationControl);
                        return;
                    default:
                        LOG.warn("Unexpected notification dismiss byte {}", String.format("0x%02x", Byte.valueOf(payload[1])));
                        return;
                }
            case 16:
                String packageName = StringUtils.untilNullTerminator(payload, 1);
                if (packageName == null) {
                    LOG.error("Failed to decode package name from payload");
                    return;
                }
                LOG.info("Got notification icon request for {}", packageName);
                int expectedLength = packageName.length() + 7;
                if (payload.length != expectedLength) {
                    LOG.error("Unexpected icon request payload length {}, expected {}", Integer.valueOf(payload.length), Integer.valueOf(expectedLength));
                    return;
                }
                int pos = packageName.length() + 1 + 1;
                byte iconFormat = payload[pos];
                int pos2 = pos + 1;
                int width = BLETypeConversions.toUint16(ArrayUtils.subarray(payload, pos2, pos2 + 2));
                int pos3 = pos2 + 2;
                int height = BLETypeConversions.toUint16(ArrayUtils.subarray(payload, pos3, pos3 + 2));
                sendIconForPackage(packageName, iconFormat, width, height);
                return;
            default:
                LOG.warn("Unexpected notification byte {}", String.format("0x%02x", Byte.valueOf(payload[0])));
                return;
        }
    }

    public int maxLength() {
        return 512;
    }

    public void setCallState(CallSpec callSpec) {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try {
            TransactionBuilder builder = new TransactionBuilder("send notification");
            baos.write(3);
            baos.write(BLETypeConversions.fromUint32(0));
            baos.write(3);
            if (callSpec.command == 2) {
                baos.write(0);
            } else if (callSpec.command == 5 || callSpec.command == 6) {
                baos.write(2);
            }
            baos.write(0);
            if (callSpec.name != null) {
                baos.write(callSpec.name.getBytes(StandardCharsets.UTF_8));
            }
            baos.write(0);
            baos.write(0);
            baos.write(0);
            if (callSpec.number != null) {
                baos.write(callSpec.number.getBytes(StandardCharsets.UTF_8));
            }
            baos.write(0);
            baos.write(callSpec.number != null ? 1 : 0);
            write(builder, baos.toByteArray());
            builder.queue(getSupport().getQueue());
        } catch (Exception e) {
            LOG.error("Failed to send call", (Throwable) e);
        }
    }

    public void sendNotification(NotificationSpec notificationSpec) {
        int i = 1;
        if (!getDevicePrefs().getBoolean(DeviceSettingsPreferenceConst.PREF_SEND_APP_NOTIFICATIONS, true)) {
            LOG.debug("App notifications disabled - ignoring");
            return;
        }
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        String senderOrTitle = StringUtils.getFirstOf(notificationSpec.sender, notificationSpec.title);
        try {
            TransactionBuilder builder = new TransactionBuilder("send notification");
            baos.write(3);
            baos.write(BLETypeConversions.fromUint32(notificationSpec.getId()));
            if (notificationSpec.type == NotificationType.GENERIC_SMS) {
                baos.write(5);
            } else {
                baos.write(-6);
            }
            baos.write(0);
            if (notificationSpec.sourceAppId != null) {
                baos.write(notificationSpec.sourceAppId.getBytes(StandardCharsets.UTF_8));
            } else {
                baos.write(BuildConfig.APPLICATION_ID.getBytes(StandardCharsets.UTF_8));
            }
            baos.write(0);
            if (!senderOrTitle.isEmpty()) {
                baos.write(senderOrTitle.getBytes(StandardCharsets.UTF_8));
            }
            baos.write(0);
            if (notificationSpec.body != null) {
                baos.write(StringUtils.truncate(notificationSpec.body, maxLength()).getBytes(StandardCharsets.UTF_8));
            }
            baos.write(0);
            if (notificationSpec.sourceName != null) {
                baos.write(notificationSpec.sourceName.getBytes(StandardCharsets.UTF_8));
            }
            baos.write(0);
            boolean hasReply = false;
            if (notificationSpec.attachedActions != null && notificationSpec.attachedActions.size() > 0) {
                for (int i2 = 0; i2 < notificationSpec.attachedActions.size(); i2++) {
                    NotificationSpec.Action action = notificationSpec.attachedActions.get(i2);
                    switch (action.type) {
                        case 1:
                        case 2:
                            hasReply = true;
                            this.mNotificationReplyAction.add(Integer.valueOf(notificationSpec.getId()), Long.valueOf(action.handle));
                            break;
                    }
                }
            }
            if (!hasReply) {
                i = 0;
            }
            baos.write((byte) i);
            write(builder, baos.toByteArray());
            builder.queue(getSupport().getQueue());
        } catch (Exception e) {
            LOG.error("Failed to send notification", (Throwable) e);
        }
    }

    public void deleteNotification(int id2) {
        if (!getDevicePrefs().getBoolean(DeviceSettingsPreferenceConst.PREF_SEND_APP_NOTIFICATIONS, true)) {
            LOG.debug("App notifications disabled - ignoring delete");
            return;
        }
        LOG.info("Deleting notification {} from band", Integer.valueOf(id2));
        ByteBuffer buf = ByteBuffer.allocate(12);
        buf.order(ByteOrder.LITTLE_ENDIAN);
        buf.put((byte) 3);
        buf.putInt(id2);
        buf.put((byte) -6);
        buf.put((byte) 2);
        buf.put((byte) 0);
        buf.put((byte) 0);
        buf.put((byte) 0);
        buf.put((byte) 0);
        buf.put((byte) 0);
        write("delete notification", buf.array());
    }

    private void ackNotificationReply(int notificationId) {
        ByteBuffer buf = ByteBuffer.allocate(9);
        buf.order(ByteOrder.LITTLE_ENDIAN);
        buf.put((byte) 6);
        buf.putInt(notificationId);
        buf.put((byte) 0);
        buf.put((byte) 0);
        buf.put((byte) 0);
        buf.put((byte) 0);
        write("ack notification reply", buf.array());
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void ackNotificationAfterIconSent(String queuedIconPackage) {
        LOG.info("Acknowledging icon send for {}", queuedIconPackage);
        ByteBuffer buf = ByteBuffer.allocate(queuedIconPackage.length() + 1 + 1 + 1);
        buf.order(ByteOrder.LITTLE_ENDIAN);
        buf.put((byte) 17);
        buf.put(queuedIconPackage.getBytes(StandardCharsets.UTF_8));
        buf.put((byte) 0);
        buf.put((byte) 1);
        write("ack icon send", buf.array());
    }

    private void sendIconForPackage(final String packageName, byte iconFormat, int width, int height) {
        String format;
        String tgaId;
        if (getSupport().getMTU() < 247) {
            LOG.warn("Sending icons requires high MTU, current MTU is {}", Integer.valueOf(getSupport().getMTU()));
            return;
        }
        switch (iconFormat) {
            case 4:
                format = "TGA_RGB565_GCNANOLITE";
                tgaId = "SOMHP";
                break;
            case 8:
                format = "TGA_RGB565_DAVE2D";
                tgaId = "SOMH6";
                break;
            default:
                LOG.error("Unknown icon format {}", String.format("0x%02x", Byte.valueOf(iconFormat)));
                return;
        }
        Drawable icon = NotificationUtils.getAppIcon(getContext(), packageName);
        if (icon == null) {
            LOG.warn("Failed to get icon for {}", packageName);
            return;
        }
        Bitmap bmp = BitmapUtil.toBitmap(icon);
        byte[] tgaIdBytes = new byte[46];
        System.arraycopy(tgaId.getBytes(StandardCharsets.UTF_8), 0, tgaIdBytes, 0, 5);
        byte[] tga565 = BitmapUtil.convertToTgaRGB565(bmp, width, height, tgaIdBytes);
        String url = String.format(Locale.ROOT, "notification://logo?app_id=%s&width=%d&height=%d&format=%s", packageName, Integer.valueOf(width), Integer.valueOf(height), format);
        String filename = String.format("logo_%s.tga", packageName.replace(".", "_"));
        this.fileTransferService.sendFile(url, filename, tga565, new ZeppOsFileTransferService.Callback() { // from class: id.icapps.savera.service.devices.huami.zeppos.services.ZeppOsNotificationService.1
            @Override // id.icapps.savera.service.devices.huami.zeppos.services.ZeppOsFileTransferService.Callback
            public void onFileUploadFinish(boolean success) {
                ZeppOsNotificationService.LOG.info("Finished sending icon, success={}", Boolean.valueOf(success));
                if (success) {
                    ZeppOsNotificationService.this.ackNotificationAfterIconSent(packageName);
                }
            }

            @Override // id.icapps.savera.service.devices.huami.zeppos.services.ZeppOsFileTransferService.Callback
            public void onFileUploadProgress(int progress) {
                ZeppOsNotificationService.LOG.trace("Icon send progress: {}", Integer.valueOf(progress));
            }

            @Override // id.icapps.savera.service.devices.huami.zeppos.services.ZeppOsFileTransferService.Callback
            public void onFileDownloadFinish(String url2, String filename2, byte[] data) {
                ZeppOsNotificationService.LOG.warn("Receiver unexpected file: url={} filename={} length={}", url2, filename2, Integer.valueOf(data.length));
            }
        });
        LOG.info("Queueing icon for {}", packageName);
    }
}
