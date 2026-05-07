package id.icapps.savera.service.devices.sony.wena3.protocol.packets.notification;

import id.icapps.savera.service.devices.sony.wena3.protocol.Wena3Packetable;

@Deprecated
/* loaded from: classes6.dex */
public class EndOfIncomingCall implements Wena3Packetable {
    @Override // id.icapps.savera.service.devices.sony.wena3.protocol.Wena3Packetable
    public byte[] toByteArray() {
        return new byte[]{1};
    }
}
