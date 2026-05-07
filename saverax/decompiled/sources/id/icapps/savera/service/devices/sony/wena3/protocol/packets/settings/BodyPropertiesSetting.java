package id.icapps.savera.service.devices.sony.wena3.protocol.packets.settings;

import id.icapps.savera.service.devices.sony.wena3.protocol.Wena3Packetable;
import id.icapps.savera.service.devices.sony.wena3.protocol.packets.settings.defines.GenderSetting;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;

/* loaded from: classes9.dex */
public class BodyPropertiesSetting implements Wena3Packetable {
    public final short dayOfBirth;
    public final GenderSetting gender;
    public final short height;
    public final short monthOfBirth;
    public final short weight;
    public final short yearOfBirth;

    public BodyPropertiesSetting(GenderSetting gender, short yearOfBirth, short monthOfBirth, short dayOfBirth, short height, short weight) {
        this.gender = gender;
        this.yearOfBirth = yearOfBirth;
        this.monthOfBirth = monthOfBirth;
        this.dayOfBirth = dayOfBirth;
        this.height = height;
        this.weight = weight;
    }

    @Override // id.icapps.savera.service.devices.sony.wena3.protocol.Wena3Packetable
    public byte[] toByteArray() {
        return ByteBuffer.allocate(10).order(ByteOrder.LITTLE_ENDIAN).put((byte) 29).put((byte) this.gender.ordinal()).putShort(this.yearOfBirth).put((byte) this.monthOfBirth).put((byte) this.dayOfBirth).putShort((short) (this.height * 10)).putShort((short) (this.weight * 10)).array();
    }
}
