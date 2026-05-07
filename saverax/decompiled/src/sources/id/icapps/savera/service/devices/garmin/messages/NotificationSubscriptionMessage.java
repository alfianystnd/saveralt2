package id.icapps.savera.service.devices.garmin.messages;

import id.icapps.savera.deviceevents.GBDeviceEvent;
import id.icapps.savera.service.devices.garmin.deviceevents.NotificationSubscriptionDeviceEvent;
import id.icapps.savera.service.devices.garmin.messages.GFDIMessage;
import java.util.Collections;
import java.util.List;

/* loaded from: classes8.dex */
public class NotificationSubscriptionMessage extends GFDIMessage {
    private final boolean enable;
    private final int unk;

    public NotificationSubscriptionMessage(GFDIMessage.GarminMessage garminMessage, boolean enable, int unk) {
        this.garminMessage = garminMessage;
        this.enable = enable;
        this.unk = unk;
    }

    public static NotificationSubscriptionMessage parseIncoming(GFDIMessage.MessageReader reader, GFDIMessage.GarminMessage garminMessage) {
        boolean enable = reader.readByte() == 1;
        int unk = reader.readByte();
        return new NotificationSubscriptionMessage(garminMessage, enable, unk);
    }

    @Override // id.icapps.savera.service.devices.garmin.messages.GFDIMessage
    public List<GBDeviceEvent> getGBDeviceEvent() {
        NotificationSubscriptionDeviceEvent notificationSubscriptionDeviceEvent = new NotificationSubscriptionDeviceEvent();
        notificationSubscriptionDeviceEvent.enable = this.enable;
        return Collections.singletonList(notificationSubscriptionDeviceEvent);
    }

    @Override // id.icapps.savera.service.devices.garmin.messages.GFDIMessage
    protected boolean generateOutgoing() {
        return false;
    }
}
