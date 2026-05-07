package id.icapps.savera.service.devices.garmin.messages;

import id.icapps.savera.service.devices.garmin.messages.GFDIMessage;

/* loaded from: classes8.dex */
public class SystemEventMessage extends GFDIMessage {
    private final GarminSystemEventType eventType;
    private final Object value;

    /* loaded from: classes8.dex */
    public enum GarminSystemEventType {
        SYNC_COMPLETE,
        SYNC_FAIL,
        FACTORY_RESET,
        PAIR_START,
        PAIR_COMPLETE,
        PAIR_FAIL,
        HOST_DID_ENTER_FOREGROUND,
        HOST_DID_ENTER_BACKGROUND,
        SYNC_READY,
        NEW_DOWNLOAD_AVAILABLE,
        DEVICE_SOFTWARE_UPDATE,
        DEVICE_DISCONNECT,
        TUTORIAL_COMPLETE,
        SETUP_WIZARD_START,
        SETUP_WIZARD_COMPLETE,
        SETUP_WIZARD_SKIPPED,
        TIME_UPDATED
    }

    public SystemEventMessage(GarminSystemEventType eventType, Object value) {
        this.eventType = eventType;
        this.value = value;
        this.garminMessage = GFDIMessage.GarminMessage.SYSTEM_EVENT;
    }

    @Override // id.icapps.savera.service.devices.garmin.messages.GFDIMessage
    protected boolean generateOutgoing() {
        MessageWriter writer = new MessageWriter(this.response);
        writer.writeShort(0);
        writer.writeShort(this.garminMessage.getId());
        writer.writeByte(this.eventType.ordinal());
        if (this.value instanceof String) {
            writer.writeString((String) this.value);
            return true;
        }
        if (this.value instanceof Integer) {
            writer.writeByte(((Integer) this.value).intValue());
            return true;
        }
        throw new IllegalArgumentException("Unsupported event value type " + this.value);
    }
}
