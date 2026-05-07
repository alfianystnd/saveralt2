package id.icapps.savera.service.devices.garmin;

import android.util.SparseArray;
import id.icapps.savera.deviceevents.GBDeviceEventCallControl;
import id.icapps.savera.deviceevents.GBDeviceEventNotificationControl;
import id.icapps.savera.model.CallSpec;
import id.icapps.savera.model.NotificationSpec;
import id.icapps.savera.model.NotificationType;
import id.icapps.savera.service.devices.garmin.messages.GFDIMessage;
import id.icapps.savera.service.devices.garmin.messages.MessageWriter;
import id.icapps.savera.service.devices.garmin.messages.NotificationControlMessage;
import id.icapps.savera.service.devices.garmin.messages.NotificationDataMessage;
import id.icapps.savera.service.devices.garmin.messages.NotificationUpdateMessage;
import id.icapps.savera.service.devices.garmin.messages.status.NotificationDataStatusMessage;
import id.icapps.savera.util.LimitedQueue;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Queue;
import org.apache.commons.lang3.EnumUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes13.dex */
public class NotificationsHandler implements MessageHandler {
    private boolean enabled = false;
    private final LimitedQueue<Integer, Long> mNotificationReplyAction = new LimitedQueue<>(16);
    private final Queue<NotificationSpec> notificationSpecQueue = new LinkedList();
    private final Upload upload = new Upload();
    public static final SimpleDateFormat NOTIFICATION_DATE_FORMAT = new SimpleDateFormat("yyyyMMdd'T'HHmmss", Locale.ROOT);
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) NotificationsHandler.class);

    /* loaded from: classes13.dex */
    public enum LegacyNotificationAction {
        ACCEPT,
        REFUSE
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* loaded from: classes13.dex */
    public enum NotificationActionIconPosition {
        BOTTOM,
        RIGHT,
        LEFT
    }

    private static void encodeNotificationAttribute(NotificationSpec notificationSpec, Map.Entry<NotificationAttribute, Integer> entry, MessageWriter messageWriter) {
        messageWriter.writeByte(entry.getKey().code);
        byte[] bytes = entry.getKey().getNotificationSpecAttribute(notificationSpec, entry.getValue().intValue());
        messageWriter.writeShort(bytes.length);
        messageWriter.writeBytes(bytes);
    }

    private boolean addNotificationToQueue(NotificationSpec notificationSpec) {
        boolean found = false;
        Iterator<NotificationSpec> iterator = this.notificationSpecQueue.iterator();
        while (iterator.hasNext()) {
            NotificationSpec e = iterator.next();
            if (e.getId() == notificationSpec.getId()) {
                found = true;
                iterator.remove();
            }
        }
        this.notificationSpecQueue.offer(notificationSpec);
        return found;
    }

    public NotificationUpdateMessage onSetCallState(CallSpec callSpec) {
        if (!this.enabled) {
            return null;
        }
        int id2 = ((String) StringUtils.firstNonBlank(callSpec.number, "Gadgetbridge Call")).hashCode();
        if (callSpec.command == 2) {
            NotificationSpec callNotificationSpec = new NotificationSpec(id2);
            callNotificationSpec.phoneNumber = callSpec.number;
            callNotificationSpec.sourceAppId = callSpec.sourceAppId;
            callNotificationSpec.title = StringUtils.isEmpty(callSpec.name) ? callSpec.number : callSpec.name;
            callNotificationSpec.type = NotificationType.GENERIC_PHONE;
            callNotificationSpec.body = StringUtils.isEmpty(callSpec.name) ? callSpec.number : callSpec.name;
            callNotificationSpec.attachedActions = new ArrayList<>();
            callNotificationSpec.attachedActions.add(0, new NotificationSpec.Action());
            return onNotification(callNotificationSpec);
        }
        return onDeleteNotification(id2);
    }

    public NotificationUpdateMessage onNotification(NotificationSpec notificationSpec) {
        if (!this.enabled) {
            return null;
        }
        boolean isUpdate = addNotificationToQueue(notificationSpec);
        NotificationUpdateMessage.NotificationUpdateType notificationUpdateType = isUpdate ? NotificationUpdateMessage.NotificationUpdateType.MODIFY : NotificationUpdateMessage.NotificationUpdateType.ADD;
        if (this.notificationSpecQueue.size() > 10) {
            this.notificationSpecQueue.poll();
        }
        boolean hasActions = (notificationSpec.attachedActions == null || notificationSpec.attachedActions.isEmpty()) ? false : true;
        if (hasActions) {
            for (int i = 0; i < notificationSpec.attachedActions.size(); i++) {
                NotificationSpec.Action action = notificationSpec.attachedActions.get(i);
                if (action.type == 1 || action.type == 2) {
                    this.mNotificationReplyAction.add(Integer.valueOf(notificationSpec.getId()), Long.valueOf(action.handle));
                }
            }
        }
        return new NotificationUpdateMessage(notificationUpdateType, notificationSpec.type, getNotificationsCount(notificationSpec.type), notificationSpec.getId(), hasActions);
    }

    private int getNotificationsCount(NotificationType notificationType) {
        int count = 0;
        for (NotificationSpec e : this.notificationSpecQueue) {
            count += e.type == notificationType ? 1 : 0;
        }
        return count;
    }

    private NotificationSpec getNotificationSpecFromQueue(int id2) {
        for (NotificationSpec e : this.notificationSpecQueue) {
            if (e.getId() == id2) {
                return e;
            }
        }
        return null;
    }

    public NotificationUpdateMessage onDeleteNotification(int id2) {
        if (!this.enabled) {
            return null;
        }
        Iterator<NotificationSpec> iterator = this.notificationSpecQueue.iterator();
        while (iterator.hasNext()) {
            NotificationSpec e = iterator.next();
            if (e.getId() == id2) {
                iterator.remove();
                return new NotificationUpdateMessage(NotificationUpdateMessage.NotificationUpdateType.REMOVE, e.type, getNotificationsCount(e.type), id2, false);
            }
        }
        return null;
    }

    @Override // id.icapps.savera.service.devices.garmin.MessageHandler
    public GFDIMessage handle(GFDIMessage message) {
        if (!this.enabled) {
            return null;
        }
        if (message instanceof NotificationControlMessage) {
            NotificationSpec notificationSpec = getNotificationSpecFromQueue(((NotificationControlMessage) message).getNotificationId());
            if (notificationSpec != null) {
                switch (((NotificationControlMessage) message).getCommand()) {
                    case GET_NOTIFICATION_ATTRIBUTES:
                        return getNotificationDataMessage((NotificationControlMessage) message, notificationSpec);
                    case GET_APP_ATTRIBUTES:
                    default:
                        LOG.error("NOT SUPPORTED: {}", ((NotificationControlMessage) message).getCommand());
                        break;
                    case PERFORM_LEGACY_NOTIFICATION_ACTION:
                        LOG.info("Legacy Notification: {}", ((NotificationControlMessage) message).getLegacyNotificationAction());
                        break;
                    case PERFORM_NOTIFICATION_ACTION:
                        performNotificationAction((NotificationControlMessage) message, notificationSpec);
                        break;
                }
            }
        } else if (message instanceof NotificationDataStatusMessage) {
            return this.upload.processUploadProgress((NotificationDataStatusMessage) message);
        }
        return null;
    }

    private void performNotificationAction(NotificationControlMessage message, NotificationSpec notificationSpec) {
        GBDeviceEventNotificationControl deviceEvtNotificationControl = new GBDeviceEventNotificationControl();
        deviceEvtNotificationControl.handle = notificationSpec.getId();
        GBDeviceEventCallControl deviceEvtCallControl = new GBDeviceEventCallControl();
        switch (message.getNotificationAction()) {
            case REPLY_INCOMING_CALL:
                deviceEvtCallControl.event = GBDeviceEventCallControl.Event.REJECT;
                message.addGbDeviceEvent(deviceEvtCallControl);
                break;
            case REPLY_MESSAGES:
                break;
            case ACCEPT_INCOMING_CALL:
                deviceEvtCallControl.event = GBDeviceEventCallControl.Event.ACCEPT;
                message.addGbDeviceEvent(deviceEvtCallControl);
                return;
            case REJECT_INCOMING_CALL:
                deviceEvtCallControl.event = GBDeviceEventCallControl.Event.REJECT;
                message.addGbDeviceEvent(deviceEvtCallControl);
                return;
            case DISMISS_NOTIFICATION:
                deviceEvtNotificationControl.event = GBDeviceEventNotificationControl.Event.DISMISS;
                message.addGbDeviceEvent(deviceEvtNotificationControl);
                return;
            case BLOCK_APPLICATION:
                deviceEvtNotificationControl.event = GBDeviceEventNotificationControl.Event.MUTE;
                message.addGbDeviceEvent(deviceEvtNotificationControl);
                return;
            default:
                return;
        }
        deviceEvtNotificationControl.event = GBDeviceEventNotificationControl.Event.REPLY;
        deviceEvtNotificationControl.reply = message.getActionString();
        if (notificationSpec.type.equals(NotificationType.GENERIC_PHONE) || notificationSpec.type.equals(NotificationType.GENERIC_SMS)) {
            deviceEvtNotificationControl.phoneNumber = notificationSpec.phoneNumber;
        } else {
            deviceEvtNotificationControl.handle = this.mNotificationReplyAction.lookup(Integer.valueOf(notificationSpec.getId())).longValue();
        }
        message.addGbDeviceEvent(deviceEvtNotificationControl);
    }

    private NotificationDataMessage getNotificationDataMessage(NotificationControlMessage message, NotificationSpec notificationSpec) {
        MessageWriter messageWriter = new MessageWriter();
        messageWriter.writeByte(NotificationCommand.GET_NOTIFICATION_ATTRIBUTES.code);
        messageWriter.writeInt(message.getNotificationId());
        Map.Entry<NotificationAttribute, Integer> lastEntry = null;
        for (Map.Entry<NotificationAttribute, Integer> entry : message.getNotificationAttributesMap().entrySet()) {
            if (!NotificationAttribute.MESSAGE_SIZE.equals(entry.getKey())) {
                encodeNotificationAttribute(notificationSpec, entry, messageWriter);
            } else {
                lastEntry = entry;
            }
        }
        if (lastEntry != null) {
            encodeNotificationAttribute(notificationSpec, lastEntry, messageWriter);
        }
        NotificationFragment notificationFragment = new NotificationFragment(messageWriter.getBytes());
        return this.upload.setCurrentlyUploading(notificationFragment);
    }

    public void setEnabled(boolean enable) {
        this.enabled = enable;
    }

    /* loaded from: classes13.dex */
    public enum NotificationCommand {
        GET_NOTIFICATION_ATTRIBUTES(0),
        GET_APP_ATTRIBUTES(1),
        PERFORM_LEGACY_NOTIFICATION_ACTION(2),
        PERFORM_NOTIFICATION_ACTION(128);

        public final int code;

        NotificationCommand(int code) {
            this.code = code;
        }

        public static NotificationCommand fromCode(int code) {
            for (NotificationCommand value : values()) {
                if (value.code == code) {
                    return value;
                }
            }
            throw new IllegalArgumentException("Unknown notification command " + code);
        }
    }

    /* loaded from: classes13.dex */
    public enum NotificationAttribute {
        APP_IDENTIFIER(0),
        TITLE(1, true),
        SUBTITLE(2, true),
        MESSAGE(3, true),
        MESSAGE_SIZE(4),
        DATE(5),
        NEGATIVE_ACTION_LABEL(7),
        ACTIONS(127, false, true);

        private static final SparseArray<NotificationAttribute> valueByCode;
        public final int code;
        public final boolean hasAdditionalParams;
        public final boolean hasLengthParam;

        static {
            NotificationAttribute[] values = values();
            valueByCode = new SparseArray<>(values.length);
            for (NotificationAttribute value : values) {
                valueByCode.append(value.code, value);
            }
        }

        NotificationAttribute(int code) {
            this(code, false, false);
        }

        NotificationAttribute(int code, boolean hasLengthParam) {
            this(code, hasLengthParam, false);
        }

        NotificationAttribute(int code, boolean hasLengthParam, boolean hasAdditionalParams) {
            this.code = code;
            this.hasLengthParam = hasLengthParam;
            this.hasAdditionalParams = hasAdditionalParams;
        }

        public static NotificationAttribute getByCode(int code) {
            return valueByCode.get(code);
        }

        public byte[] getNotificationSpecAttribute(NotificationSpec notificationSpec, int maxLength) {
            String toReturn = "";
            switch (this) {
                case APP_IDENTIFIER:
                    toReturn = notificationSpec.sourceAppId != null ? notificationSpec.sourceAppId : "";
                    break;
                case TITLE:
                    if (NotificationType.GENERIC_SMS.equals(notificationSpec.type)) {
                        toReturn = notificationSpec.sender != null ? notificationSpec.sender : "";
                        break;
                    } else {
                        toReturn = notificationSpec.title != null ? notificationSpec.title : "";
                        break;
                    }
                case SUBTITLE:
                    toReturn = notificationSpec.subject != null ? notificationSpec.subject : "";
                    break;
                case MESSAGE:
                    toReturn = notificationSpec.body != null ? notificationSpec.body : "";
                    break;
                case MESSAGE_SIZE:
                    toReturn = Integer.toString(notificationSpec.body == null ? "".length() : notificationSpec.body.length());
                    break;
                case DATE:
                    long notificationTimestamp = notificationSpec.when == 0 ? System.currentTimeMillis() : notificationSpec.when;
                    toReturn = NotificationsHandler.NOTIFICATION_DATE_FORMAT.format(new Date(notificationTimestamp));
                    break;
                case ACTIONS:
                    toReturn = encodeNotificationActionsString(notificationSpec);
                    break;
            }
            if (maxLength == 0) {
                return toReturn.getBytes(StandardCharsets.UTF_8);
            }
            return toReturn.substring(0, Math.min(toReturn.length(), maxLength)).getBytes(StandardCharsets.UTF_8);
        }

        private String encodeNotificationActionsString(NotificationSpec notificationSpec) {
            List<byte[]> garminActions = new ArrayList<>();
            if (notificationSpec.type.equals(NotificationType.GENERIC_PHONE)) {
                garminActions.add(encodeNotificationAction(NotificationAction.REPLY_INCOMING_CALL, StringUtils.SPACE));
                garminActions.add(encodeNotificationAction(NotificationAction.REJECT_INCOMING_CALL, StringUtils.SPACE));
                garminActions.add(encodeNotificationAction(NotificationAction.ACCEPT_INCOMING_CALL, StringUtils.SPACE));
            }
            if (notificationSpec.attachedActions != null) {
                Iterator<NotificationSpec.Action> it = notificationSpec.attachedActions.iterator();
                while (it.hasNext()) {
                    NotificationSpec.Action action = it.next();
                    switch (action.type) {
                        case 1:
                        case 2:
                            garminActions.add(encodeNotificationAction(NotificationAction.REPLY_MESSAGES, action.title));
                            break;
                        case 3:
                            garminActions.add(encodeNotificationAction(NotificationAction.DISMISS_NOTIFICATION, action.title));
                            break;
                        case 5:
                            garminActions.add(encodeNotificationAction(NotificationAction.BLOCK_APPLICATION, action.title));
                            break;
                    }
                }
            }
            if (garminActions.isEmpty()) {
                return new String(new byte[]{0, 0, 0, 0});
            }
            try {
                ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
                try {
                    byteArrayOutputStream.write(garminActions.size());
                    for (byte[] item : garminActions) {
                        byteArrayOutputStream.write(item);
                    }
                    String byteArrayOutputStream2 = byteArrayOutputStream.toString();
                    byteArrayOutputStream.close();
                    return byteArrayOutputStream2;
                } finally {
                }
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }

        private byte[] encodeNotificationAction(NotificationAction notificationAction, String description) {
            ByteBuffer action = ByteBuffer.allocate(description.getBytes(StandardCharsets.UTF_8).length + 3);
            action.put((byte) notificationAction.code);
            if (notificationAction.notificationActionIconPosition == null) {
                action.put((byte) 0);
            } else {
                action.put((byte) EnumUtils.generateBitVector(NotificationActionIconPosition.class, notificationAction.notificationActionIconPosition));
            }
            action.put((byte) description.getBytes(StandardCharsets.UTF_8).length);
            action.put(description.getBytes());
            return action.array();
        }
    }

    /* loaded from: classes13.dex */
    public enum NotificationAction {
        REPLY_INCOMING_CALL(94, NotificationActionIconPosition.BOTTOM),
        REPLY_MESSAGES(95, NotificationActionIconPosition.BOTTOM),
        ACCEPT_INCOMING_CALL(96, NotificationActionIconPosition.RIGHT),
        REJECT_INCOMING_CALL(97, NotificationActionIconPosition.LEFT),
        DISMISS_NOTIFICATION(98, NotificationActionIconPosition.LEFT),
        BLOCK_APPLICATION(99, null);

        private final int code;
        private final NotificationActionIconPosition notificationActionIconPosition;

        NotificationAction(int code, NotificationActionIconPosition notificationActionIconPosition) {
            this.code = code;
            this.notificationActionIconPosition = notificationActionIconPosition;
        }

        public static NotificationAction fromCode(int code) {
            for (NotificationAction notificationAction : values()) {
                if (notificationAction.code == code) {
                    return notificationAction;
                }
            }
            throw new IllegalArgumentException("Unknown notification action code " + code);
        }
    }

    /* loaded from: classes13.dex */
    public static class Upload {
        private NotificationFragment currentlyUploading;

        public NotificationDataMessage setCurrentlyUploading(NotificationFragment currentlyUploading) {
            this.currentlyUploading = currentlyUploading;
            return currentlyUploading.take();
        }

        /* JADX INFO: Access modifiers changed from: private */
        public GFDIMessage processUploadProgress(NotificationDataStatusMessage notificationDataStatusMessage) {
            if (this.currentlyUploading == null) {
                NotificationsHandler.LOG.warn("Received Upload Progress but we are not sending any notification");
                return null;
            }
            if (!this.currentlyUploading.dataHolder.hasRemaining()) {
                this.currentlyUploading = null;
                NotificationsHandler.LOG.info("SENT ALL");
                return new NotificationDataStatusMessage(GFDIMessage.GarminMessage.NOTIFICATION_DATA, GFDIMessage.Status.ACK, NotificationDataStatusMessage.TransferStatus.OK);
            }
            if (notificationDataStatusMessage.canProceed()) {
                NotificationsHandler.LOG.info("SENDING NEXT CHUNK!!!");
                return this.currentlyUploading.take();
            }
            NotificationsHandler.LOG.warn("Cannot proceed with upload");
            this.currentlyUploading = null;
            return null;
        }
    }

    /* loaded from: classes13.dex */
    public static class NotificationFragment {
        private final ByteBuffer dataHolder;
        private final int dataSize;
        private final int maxBlockSize = 300;
        private int runningCrc;

        NotificationFragment(byte[] contents) {
            this.dataHolder = ByteBuffer.wrap(contents);
            this.dataSize = contents.length;
            this.dataHolder.flip();
            this.dataHolder.compact();
            setRunningCrc(0);
        }

        public int getDataSize() {
            return this.dataSize;
        }

        private int getMaxBlockSize() {
            return 300;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public NotificationDataMessage take() {
            int currentOffset = this.dataHolder.position();
            byte[] chunk = new byte[Math.min(this.dataHolder.remaining(), getMaxBlockSize())];
            this.dataHolder.get(chunk);
            setRunningCrc(ChecksumCalculator.computeCrc(getRunningCrc(), chunk, 0, chunk.length));
            return new NotificationDataMessage(chunk, getDataSize(), currentOffset, getRunningCrc());
        }

        private int getRunningCrc() {
            return this.runningCrc;
        }

        private void setRunningCrc(int runningCrc) {
            this.runningCrc = runningCrc;
        }
    }
}
