package id.icapps.savera.service.devices.withingssteelhr.communication.datastructures;

import id.icapps.savera.util.StringUtils;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes6.dex */
public class ProbeReply extends WithingsStructure {
    private static final Logger logger = LoggerFactory.getLogger((Class<?>) ProbeReply.class);
    private int firmwareVersion;
    private String mId;
    private String mac;
    private String name;
    private String secret;
    private int yetUnknown1;
    private int yetUnknown2;
    private int yetUnknown3;
    private int yetUnknown4;

    public int getYetUnknown1() {
        return this.yetUnknown1;
    }

    public String getName() {
        return this.name;
    }

    public String getMac() {
        return this.mac;
    }

    public String getSecret() {
        return this.secret;
    }

    public int getYetUnknown2() {
        return this.yetUnknown2;
    }

    public String getmId() {
        return this.mId;
    }

    public int getYetUnknown3() {
        return this.yetUnknown3;
    }

    public int getFirmwareVersion() {
        return this.firmwareVersion;
    }

    public int getYetUnknown4() {
        return this.yetUnknown4;
    }

    @Override // id.icapps.savera.service.devices.withingssteelhr.communication.datastructures.WithingsStructure
    public short getLength() {
        int length = (this.name != null ? this.name.getBytes(StandardCharsets.UTF_8).length : 0) + 1;
        return (short) (length + (this.mac != null ? this.mac.getBytes().length : 0) + 1 + (this.secret != null ? this.secret.getBytes().length : 0) + 1 + (this.mId != null ? this.mId.getBytes().length : 0) + 1 + 24);
    }

    @Override // id.icapps.savera.service.devices.withingssteelhr.communication.datastructures.WithingsStructure
    protected void fillinTypeSpecificData(ByteBuffer buffer) {
    }

    @Override // id.icapps.savera.service.devices.withingssteelhr.communication.datastructures.WithingsStructure
    public void fillFromRawDataAsBuffer(ByteBuffer rawDataBuffer) {
        try {
            this.yetUnknown1 = rawDataBuffer.getInt();
            this.name = getNextString(rawDataBuffer);
            this.mac = getNextString(rawDataBuffer);
            this.secret = getNextString(rawDataBuffer);
            this.yetUnknown2 = rawDataBuffer.getInt();
            this.mId = getNextString(rawDataBuffer);
            this.yetUnknown3 = rawDataBuffer.getInt();
            this.firmwareVersion = rawDataBuffer.getInt();
            this.yetUnknown4 = rawDataBuffer.getInt();
        } catch (Exception e) {
            logger.warn("Could not handle buffer with data " + StringUtils.bytesToHex(rawDataBuffer.array()));
        }
    }

    @Override // id.icapps.savera.service.devices.withingssteelhr.communication.datastructures.WithingsStructure
    public short getType() {
        return (short) 257;
    }
}
