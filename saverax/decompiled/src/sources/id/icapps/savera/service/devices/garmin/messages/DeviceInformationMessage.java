package id.icapps.savera.service.devices.garmin.messages;

import android.bluetooth.BluetoothAdapter;
import android.os.Build;
import id.icapps.savera.deviceevents.GBDeviceEvent;
import id.icapps.savera.deviceevents.GBDeviceEventVersionInfo;
import id.icapps.savera.service.devices.garmin.messages.GFDIMessage;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/* loaded from: classes8.dex */
public class DeviceInformationMessage extends GFDIMessage {
    private final String bluetoothFriendlyName;
    private final String deviceModel;
    private final String deviceName;
    private final int incomingMaxPacketSize;
    private final int incomingProductNumber;
    private final int incomingProtocolVersion;
    private final int incomingSoftwareVersion;
    private final String incomingUnitNumber;
    final int ourUnitNumber = -1;
    final int ourSoftwareVersion = 7791;
    final int ourMaxPacketSize = -1;
    private final int ourProtocolVersion = 150;
    private final int ourProductNumber = -1;

    public DeviceInformationMessage(GFDIMessage.GarminMessage garminMessage, int protocolVersion, int productNumber, String unitNumber, int softwareVersion, int maxPacketSize, String bluetoothFriendlyName, String deviceName, String deviceModel) {
        this.garminMessage = garminMessage;
        this.incomingProtocolVersion = protocolVersion;
        this.incomingProductNumber = productNumber;
        this.incomingUnitNumber = unitNumber;
        this.incomingSoftwareVersion = softwareVersion;
        this.incomingMaxPacketSize = maxPacketSize;
        this.bluetoothFriendlyName = bluetoothFriendlyName;
        this.deviceName = deviceName;
        this.deviceModel = deviceModel;
        GFDIMessage.setMaxPacketSize(maxPacketSize);
        this.statusMessage = getStatusMessage();
    }

    public static DeviceInformationMessage parseIncoming(GFDIMessage.MessageReader reader, GFDIMessage.GarminMessage garminMessage) {
        int protocolVersion = reader.readShort();
        int productNumber = reader.readShort();
        String unitNumber = Long.toString(reader.readInt() & 4294967295L);
        int softwareVersion = reader.readShort();
        int maxPacketSize = reader.readShort();
        String bluetoothFriendlyName = reader.readString();
        String deviceName = reader.readString();
        String deviceModel = reader.readString();
        return new DeviceInformationMessage(garminMessage, protocolVersion, productNumber, unitNumber, softwareVersion, maxPacketSize, bluetoothFriendlyName, deviceName, deviceModel);
    }

    @Override // id.icapps.savera.service.devices.garmin.messages.GFDIMessage
    protected boolean generateOutgoing() {
        String bluetoothName;
        int protocolFlags = this.incomingProtocolVersion / 100 == 1 ? 1 : 0;
        MessageWriter writer = new MessageWriter(this.response);
        writer.writeShort(0);
        writer.writeShort(GFDIMessage.GarminMessage.RESPONSE.getId());
        writer.writeShort(this.garminMessage.getId());
        writer.writeByte(GFDIMessage.Status.ACK.ordinal());
        writer.writeShort(150);
        writer.writeShort(-1);
        writer.writeInt(-1);
        writer.writeShort(7791);
        writer.writeShort(-1);
        try {
            bluetoothName = BluetoothAdapter.getDefaultAdapter().getName();
        } catch (Exception e) {
            LOG.error("Failed to get bluetooth name", (Throwable) e);
            bluetoothName = "Unknown";
        }
        writer.writeString(bluetoothName);
        writer.writeString(Build.MANUFACTURER);
        writer.writeString(Build.DEVICE);
        writer.writeByte(protocolFlags);
        return true;
    }

    @Override // id.icapps.savera.service.devices.garmin.messages.GFDIMessage
    public List<GBDeviceEvent> getGBDeviceEvent() {
        LOG.info("Received device information: protocol {}, product {}, unit {}, SW {}, max packet {}, BT name {}, device name {}, device model {}", Integer.valueOf(this.incomingProtocolVersion), Integer.valueOf(this.incomingProductNumber), this.incomingUnitNumber, getSoftwareVersionStr(), Integer.valueOf(this.incomingMaxPacketSize), this.bluetoothFriendlyName, this.deviceName, this.deviceModel);
        GBDeviceEventVersionInfo versionCmd = new GBDeviceEventVersionInfo();
        versionCmd.fwVersion = getSoftwareVersionStr();
        versionCmd.hwVersion = this.deviceModel;
        return Collections.singletonList(versionCmd);
    }

    private String getSoftwareVersionStr() {
        int softwareVersionMajor = this.incomingSoftwareVersion / 100;
        int softwareVersionMinor = this.incomingSoftwareVersion % 100;
        return String.format(Locale.ROOT, "%d.%02d", Integer.valueOf(softwareVersionMajor), Integer.valueOf(softwareVersionMinor));
    }
}
