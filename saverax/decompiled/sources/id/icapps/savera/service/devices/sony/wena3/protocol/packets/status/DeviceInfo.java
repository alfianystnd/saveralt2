package id.icapps.savera.service.devices.sony.wena3.protocol.packets.status;

import id.icapps.savera.deviceevents.GBDeviceEventVersionInfo;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;

/* loaded from: classes5.dex */
public class DeviceInfo {
    public final String firmwareName;
    public final String serialNo;

    public DeviceInfo(byte[] packet) {
        ByteBuffer buf = ByteBuffer.wrap(packet).order(ByteOrder.LITTLE_ENDIAN);
        byte[] fwNameStr = new byte[8];
        buf.get(fwNameStr);
        this.serialNo = Integer.toString(buf.getInt());
        this.firmwareName = new String(fwNameStr, StandardCharsets.UTF_8);
    }

    public GBDeviceEventVersionInfo toDeviceEvent() {
        GBDeviceEventVersionInfo gbDeviceEventVersionInfo = new GBDeviceEventVersionInfo();
        gbDeviceEventVersionInfo.fwVersion = this.firmwareName;
        gbDeviceEventVersionInfo.fwVersion2 = this.serialNo;
        return gbDeviceEventVersionInfo;
    }
}
