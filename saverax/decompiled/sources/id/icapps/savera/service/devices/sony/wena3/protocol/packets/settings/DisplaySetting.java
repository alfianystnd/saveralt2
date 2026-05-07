package id.icapps.savera.service.devices.sony.wena3.protocol.packets.settings;

import id.icapps.savera.service.devices.sony.wena3.protocol.Wena3Packetable;
import id.icapps.savera.service.devices.sony.wena3.protocol.packets.settings.defines.DisplayDesign;
import id.icapps.savera.service.devices.sony.wena3.protocol.packets.settings.defines.DisplayOrientation;
import id.icapps.savera.service.devices.sony.wena3.protocol.packets.settings.defines.FontSize;
import id.icapps.savera.service.devices.sony.wena3.protocol.packets.settings.defines.Language;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;

/* loaded from: classes9.dex */
public class DisplaySetting implements Wena3Packetable {
    public final DisplayDesign design;
    public final int displayDuration;
    public final boolean displayOnRaiseWrist;
    public final FontSize fontSize;
    public final Language language;
    public final DisplayOrientation orientation;
    public final boolean weatherInStatusBar;

    public DisplaySetting(boolean displayOnRaiseWrist, Language language, int displayDuration, DisplayOrientation orientation, DisplayDesign design, FontSize fontSize, boolean weatherInStatusBar) {
        this.displayOnRaiseWrist = displayOnRaiseWrist;
        this.language = language;
        this.displayDuration = displayDuration;
        this.orientation = orientation;
        this.design = design;
        this.fontSize = fontSize;
        this.weatherInStatusBar = weatherInStatusBar;
    }

    @Override // id.icapps.savera.service.devices.sony.wena3.protocol.Wena3Packetable
    public byte[] toByteArray() {
        return ByteBuffer.allocate(8).order(ByteOrder.LITTLE_ENDIAN).put((byte) 26).put((byte) this.fontSize.ordinal()).put((byte) this.orientation.ordinal()).put((byte) this.language.ordinal()).put(this.displayOnRaiseWrist ? (byte) 1 : (byte) 0).put((byte) this.design.ordinal()).put(this.weatherInStatusBar ? (byte) 1 : (byte) 0).put((byte) this.displayDuration).array();
    }
}
