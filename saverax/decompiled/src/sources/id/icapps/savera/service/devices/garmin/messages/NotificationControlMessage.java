package id.icapps.savera.service.devices.garmin.messages;

import id.icapps.savera.deviceevents.GBDeviceEvent;
import id.icapps.savera.service.devices.garmin.NotificationsHandler;
import id.icapps.savera.service.devices.garmin.messages.GFDIMessage;
import id.icapps.savera.service.devices.garmin.messages.status.NotificationControlStatusMessage;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/* loaded from: classes8.dex */
public class NotificationControlMessage extends GFDIMessage {
    private String actionString;
    private final NotificationsHandler.NotificationCommand command;
    private List<GBDeviceEvent> gbDeviceEventList;
    private NotificationsHandler.LegacyNotificationAction legacyNotificationAction;
    private NotificationsHandler.NotificationAction notificationAction;
    private Map<NotificationsHandler.NotificationAttribute, Integer> notificationAttributesMap;
    private final int notificationId;

    public NotificationControlMessage(GFDIMessage.GarminMessage garminMessage, NotificationsHandler.NotificationCommand command, int notificationId, NotificationsHandler.NotificationAction notificationAction, String actionString) {
        this.garminMessage = garminMessage;
        this.command = command;
        this.notificationId = notificationId;
        this.notificationAction = notificationAction;
        this.actionString = actionString;
        this.statusMessage = new NotificationControlStatusMessage(garminMessage, GFDIMessage.Status.ACK, NotificationControlStatusMessage.NotificationChunkStatus.OK, NotificationControlStatusMessage.NotificationStatusCode.NO_ERROR);
    }

    public NotificationControlMessage(GFDIMessage.GarminMessage garminMessage, NotificationsHandler.NotificationCommand command, int notificationId, NotificationsHandler.LegacyNotificationAction legacyNotificationAction) {
        this.garminMessage = garminMessage;
        this.command = command;
        this.notificationId = notificationId;
        this.legacyNotificationAction = legacyNotificationAction;
        this.statusMessage = new NotificationControlStatusMessage(garminMessage, GFDIMessage.Status.ACK, NotificationControlStatusMessage.NotificationChunkStatus.OK, NotificationControlStatusMessage.NotificationStatusCode.NO_ERROR);
    }

    public NotificationControlMessage(GFDIMessage.GarminMessage garminMessage, NotificationsHandler.NotificationCommand command, int notificationId, Map<NotificationsHandler.NotificationAttribute, Integer> notificationAttributesMap) {
        this.garminMessage = garminMessage;
        this.command = command;
        this.notificationId = notificationId;
        this.notificationAttributesMap = notificationAttributesMap;
        this.statusMessage = new NotificationControlStatusMessage(garminMessage, GFDIMessage.Status.ACK, NotificationControlStatusMessage.NotificationChunkStatus.OK, NotificationControlStatusMessage.NotificationStatusCode.NO_ERROR);
    }

    public static NotificationControlMessage parseIncoming(GFDIMessage.MessageReader reader, GFDIMessage.GarminMessage garminMessage) {
        NotificationsHandler.NotificationCommand command = NotificationsHandler.NotificationCommand.fromCode(reader.readByte());
        int notificationId = reader.readInt();
        if (command == NotificationsHandler.NotificationCommand.GET_NOTIFICATION_ATTRIBUTES) {
            Map<NotificationsHandler.NotificationAttribute, Integer> notificationAttributesMap = createGetNotificationAttributesCommand(reader);
            return new NotificationControlMessage(garminMessage, command, notificationId, notificationAttributesMap);
        }
        if (command == NotificationsHandler.NotificationCommand.PERFORM_LEGACY_NOTIFICATION_ACTION) {
            NotificationsHandler.LegacyNotificationAction[] values = NotificationsHandler.LegacyNotificationAction.values();
            NotificationsHandler.LegacyNotificationAction legacyNotificationAction = values[reader.readByte()];
            return new NotificationControlMessage(garminMessage, command, notificationId, legacyNotificationAction);
        }
        if (command == NotificationsHandler.NotificationCommand.PERFORM_NOTIFICATION_ACTION) {
            int actionId = reader.readByte();
            NotificationsHandler.NotificationAction notificationAction = NotificationsHandler.NotificationAction.fromCode(actionId);
            String actionString = reader.readNullTerminatedString();
            return new NotificationControlMessage(garminMessage, command, notificationId, notificationAction, actionString);
        }
        LOG.warn("Unknown NotificationCommand in NotificationControlMessage");
        return null;
    }

    private static Map<NotificationsHandler.NotificationAttribute, Integer> createGetNotificationAttributesCommand(GFDIMessage.MessageReader reader) {
        int maxLength;
        Map<NotificationsHandler.NotificationAttribute, Integer> notificationAttributesMap = new LinkedHashMap<>();
        while (reader.remaining() > 0) {
            int attributeID = reader.readByte();
            NotificationsHandler.NotificationAttribute attribute = NotificationsHandler.NotificationAttribute.getByCode(attributeID);
            LOG.info("Requested attribute: {}", attribute);
            if (attribute == null) {
                LOG.error("Unknown notification attribute {}", Integer.valueOf(attributeID));
                return null;
            }
            if (attribute.hasLengthParam) {
                maxLength = reader.readShort();
            } else if (attribute.hasAdditionalParams) {
                maxLength = reader.readShort();
                reader.readByte();
            } else {
                maxLength = 0;
            }
            notificationAttributesMap.put(attribute, Integer.valueOf(maxLength));
        }
        return notificationAttributesMap;
    }

    public String getActionString() {
        return this.actionString;
    }

    public void addGbDeviceEvent(GBDeviceEvent gbDeviceEvent) {
        if (this.gbDeviceEventList == null) {
            this.gbDeviceEventList = new ArrayList();
        }
        this.gbDeviceEventList.add(gbDeviceEvent);
    }

    @Override // id.icapps.savera.service.devices.garmin.messages.GFDIMessage
    public List<GBDeviceEvent> getGBDeviceEvent() {
        if (this.gbDeviceEventList == null) {
            return Collections.emptyList();
        }
        return this.gbDeviceEventList;
    }

    public NotificationsHandler.LegacyNotificationAction getLegacyNotificationAction() {
        return this.legacyNotificationAction;
    }

    public NotificationsHandler.NotificationAction getNotificationAction() {
        return this.notificationAction;
    }

    public NotificationsHandler.NotificationCommand getCommand() {
        return this.command;
    }

    public int getNotificationId() {
        return this.notificationId;
    }

    public Map<NotificationsHandler.NotificationAttribute, Integer> getNotificationAttributesMap() {
        return this.notificationAttributesMap;
    }

    @Override // id.icapps.savera.service.devices.garmin.messages.GFDIMessage
    protected boolean generateOutgoing() {
        return false;
    }
}
