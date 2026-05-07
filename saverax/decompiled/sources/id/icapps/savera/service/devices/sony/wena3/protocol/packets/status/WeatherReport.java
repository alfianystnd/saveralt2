package id.icapps.savera.service.devices.sony.wena3.protocol.packets.status;

import id.icapps.savera.service.devices.sony.wena3.protocol.Wena3Packetable;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.List;

/* loaded from: classes5.dex */
public class WeatherReport implements Wena3Packetable {
    static final /* synthetic */ boolean $assertionsDisabled = false;
    public final List<WeatherDay> fiveDays;

    public WeatherReport(List<WeatherDay> fiveDays) {
        this.fiveDays = fiveDays;
        if (this.fiveDays.size() != 5) {
            throw new AssertionError();
        }
    }

    @Override // id.icapps.savera.service.devices.sony.wena3.protocol.Wena3Packetable
    public byte[] toByteArray() {
        ByteBuffer buf = ByteBuffer.allocate(21).order(ByteOrder.LITTLE_ENDIAN).put((byte) 3);
        for (int i = 0; i < 5; i++) {
            WeatherDay current = this.fiveDays.get(i);
            buf.put(current.day.packed());
            buf.put(current.night.packed());
            buf.put((byte) (current.temperatureMinimum + 100));
            buf.put((byte) (current.temperatureMaximum + 100));
        }
        return buf.array();
    }
}
