package id.icapps.savera.service.devices.sony.wena3.protocol.packets.settings;

import id.icapps.savera.service.devices.sony.wena3.protocol.Wena3Packetable;
import id.icapps.savera.service.devices.sony.wena3.protocol.packets.settings.defines.MenuIconId;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.ArrayList;
import java.util.List;

/* loaded from: classes9.dex */
public class MenuIconSetting implements Wena3Packetable {
    public final List<MenuIconId> iconList = new ArrayList();

    @Override // id.icapps.savera.service.devices.sony.wena3.protocol.Wena3Packetable
    public byte[] toByteArray() {
        ByteBuffer buf = ByteBuffer.allocate(this.iconList.size() + 1).order(ByteOrder.LITTLE_ENDIAN);
        buf.put((byte) 25);
        for (MenuIconId id2 : this.iconList) {
            buf.put(id2.value);
        }
        return buf.array();
    }
}
