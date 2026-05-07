package id.icapps.savera.service.devices.sony.wena3.protocol.packets.settings;

import id.icapps.savera.service.devices.sony.wena3.protocol.Wena3Packetable;
import id.icapps.savera.service.devices.sony.wena3.protocol.packets.settings.defines.StatusPageId;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.ArrayList;
import java.util.List;

/* loaded from: classes9.dex */
public class StatusPageOrderSetting implements Wena3Packetable {
    public final List<StatusPageId> pages = new ArrayList();

    @Override // id.icapps.savera.service.devices.sony.wena3.protocol.Wena3Packetable
    public byte[] toByteArray() {
        ByteBuffer buf = ByteBuffer.allocate(this.pages.size() + 1).order(ByteOrder.LITTLE_ENDIAN);
        buf.put((byte) 24);
        for (StatusPageId id2 : this.pages) {
            buf.put(id2.value);
        }
        return buf.array();
    }
}
