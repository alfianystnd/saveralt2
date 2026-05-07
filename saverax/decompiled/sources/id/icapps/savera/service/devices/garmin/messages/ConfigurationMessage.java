package id.icapps.savera.service.devices.garmin.messages;

import id.icapps.savera.deviceevents.GBDeviceEvent;
import id.icapps.savera.deviceevents.GBDeviceEventUpdatePreferences;
import id.icapps.savera.devices.garmin.GarminPreferences;
import id.icapps.savera.devices.vivomovehr.GarminCapability;
import id.icapps.savera.service.devices.garmin.deviceevents.CapabilitiesDeviceEvent;
import id.icapps.savera.service.devices.garmin.messages.GFDIMessage;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/* loaded from: classes8.dex */
public class ConfigurationMessage extends GFDIMessage {
    private final Set<GarminCapability> capabilities;
    private final byte[] incomingConfigurationPayload;
    public final Set<GarminCapability> OUR_CAPABILITIES = GarminCapability.ALL_CAPABILITIES;
    private final byte[] ourConfigurationPayload = GarminCapability.setToBinary(this.OUR_CAPABILITIES);

    public ConfigurationMessage(GFDIMessage.GarminMessage garminMessage, byte[] configurationPayload) {
        this.garminMessage = garminMessage;
        if (configurationPayload.length > 255) {
            throw new IllegalArgumentException("Too long payload");
        }
        this.incomingConfigurationPayload = configurationPayload;
        this.capabilities = GarminCapability.setFromBinary(configurationPayload);
        LOG.info("Received configuration message; capabilities: {}", GarminCapability.setToString(this.capabilities));
        this.statusMessage = getStatusMessage();
    }

    public static ConfigurationMessage parseIncoming(GFDIMessage.MessageReader reader, GFDIMessage.GarminMessage garminMessage) {
        int numBytes = reader.readByte();
        return new ConfigurationMessage(garminMessage, reader.readBytes(numBytes));
    }

    @Override // id.icapps.savera.service.devices.garmin.messages.GFDIMessage
    public List<GBDeviceEvent> getGBDeviceEvent() {
        Set<Object> capabilitiesPref = new HashSet<>();
        for (GarminCapability capability : this.capabilities) {
            capabilitiesPref.add(capability.name());
        }
        return Arrays.asList(new CapabilitiesDeviceEvent(this.capabilities), new GBDeviceEventUpdatePreferences(GarminPreferences.PREF_GARMIN_CAPABILITIES, capabilitiesPref));
    }

    @Override // id.icapps.savera.service.devices.garmin.messages.GFDIMessage
    protected boolean generateOutgoing() {
        MessageWriter writer = new MessageWriter(this.response);
        writer.writeShort(0);
        writer.writeShort(this.garminMessage.getId());
        writer.writeByte(this.ourConfigurationPayload.length);
        writer.writeBytes(this.ourConfigurationPayload);
        return true;
    }
}
