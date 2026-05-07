package id.icapps.savera.service.devices.sony.wena3.protocol.packets.settings;

import id.icapps.savera.service.devices.sony.wena3.protocol.Wena3Packetable;
import id.icapps.savera.service.devices.sony.wena3.protocol.packets.settings.defines.DeviceButtonActionId;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;

/* loaded from: classes9.dex */
public class DeviceButtonActionSetting implements Wena3Packetable {
    public final DeviceButtonActionId doubleClick;
    public final DeviceButtonActionId longPress;

    public DeviceButtonActionSetting(DeviceButtonActionId longPress, DeviceButtonActionId doubleClick) {
        this.longPress = longPress;
        this.doubleClick = doubleClick;
    }

    @Override // id.icapps.savera.service.devices.sony.wena3.protocol.Wena3Packetable
    public byte[] toByteArray() {
        return ByteBuffer.allocate(5).order(ByteOrder.LITTLE_ENDIAN).put((byte) 28).putShort(this.longPress.value).putShort(this.doubleClick.value).array();
    }
}
