package id.icapps.savera.service.devices.sony.wena3.protocol.packets.settings;

import id.icapps.savera.service.devices.sony.wena3.protocol.Wena3Packetable;
import id.icapps.savera.service.devices.sony.wena3.protocol.packets.settings.defines.HomeIconId;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;

/* loaded from: classes9.dex */
public class HomeIconOrderSetting implements Wena3Packetable {
    public final HomeIconId center;
    public final HomeIconId left;
    public final HomeIconId right;

    public HomeIconOrderSetting(HomeIconId left, HomeIconId center, HomeIconId right) {
        this.left = left;
        this.center = center;
        this.right = right;
    }

    @Override // id.icapps.savera.service.devices.sony.wena3.protocol.Wena3Packetable
    public byte[] toByteArray() {
        return ByteBuffer.allocate(7).order(ByteOrder.LITTLE_ENDIAN).put((byte) 27).putShort(this.left.value).putShort(this.center.value).putShort(this.right.value).array();
    }
}
