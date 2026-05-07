package id.icapps.savera.service.devices.garmin.messages;

import id.icapps.savera.service.devices.garmin.messages.GFDIMessage;
import java.util.Map;

/* loaded from: classes8.dex */
public class SetDeviceSettingsMessage extends GFDIMessage {
    private final Map<GarminDeviceSetting, Object> settings;

    /* loaded from: classes8.dex */
    public enum GarminDeviceSetting {
        DEVICE_NAME,
        CURRENT_TIME,
        DAYLIGHT_SAVINGS_TIME_OFFSET,
        TIME_ZONE_OFFSET,
        NEXT_DAYLIGHT_SAVINGS_START,
        NEXT_DAYLIGHT_SAVINGS_END,
        AUTO_UPLOAD_ENABLED,
        WEATHER_CONDITIONS_ENABLED,
        WEATHER_ALERTS_ENABLED
    }

    public SetDeviceSettingsMessage(Map<GarminDeviceSetting, Object> settings) {
        this.garminMessage = GFDIMessage.GarminMessage.DEVICE_SETTINGS;
        this.settings = settings;
        int settingsCount = settings.size();
        if (settingsCount == 0) {
            throw new IllegalArgumentException("Empty settings");
        }
        if (settingsCount > 255) {
            throw new IllegalArgumentException("Too many settings");
        }
    }

    @Override // id.icapps.savera.service.devices.garmin.messages.GFDIMessage
    protected boolean generateOutgoing() {
        MessageWriter messageWriter = new MessageWriter(this.response);
        messageWriter.writeShort(0);
        messageWriter.writeShort(this.garminMessage.getId());
        messageWriter.writeByte(this.settings.size());
        for (Map.Entry<GarminDeviceSetting, Object> entry : this.settings.entrySet()) {
            messageWriter.writeByte(entry.getKey().ordinal());
            Object value = entry.getValue();
            if (value instanceof String) {
                messageWriter.writeString((String) value);
            } else if (value instanceof Integer) {
                messageWriter.writeByte(4);
                messageWriter.writeInt(((Integer) value).intValue());
            } else if (value instanceof Boolean) {
                messageWriter.writeByte(1);
                messageWriter.writeByte(Boolean.TRUE.equals(value) ? 1 : 0);
            } else {
                throw new IllegalArgumentException("Unsupported setting value type " + value);
            }
        }
        return true;
    }
}
