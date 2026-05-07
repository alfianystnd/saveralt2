package id.icapps.savera.service.devices.sony.wena3.protocol.packets.status;

import id.icapps.savera.service.devices.sony.wena3.protocol.Wena3Packetable;
import id.icapps.savera.util.StringUtils;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;

/* loaded from: classes5.dex */
public class MusicInfo implements Wena3Packetable {
    public final String musicInfoText;

    public MusicInfo(String musicInfoText) {
        this.musicInfoText = musicInfoText;
    }

    @Override // id.icapps.savera.service.devices.sony.wena3.protocol.Wena3Packetable
    public byte[] toByteArray() {
        byte[] encodedString = StringUtils.truncate(this.musicInfoText.trim(), 99).getBytes(StandardCharsets.UTF_8);
        return ByteBuffer.allocate(encodedString.length + 2).order(ByteOrder.LITTLE_ENDIAN).put((byte) 5).put((byte) encodedString.length).put(encodedString).array();
    }
}
