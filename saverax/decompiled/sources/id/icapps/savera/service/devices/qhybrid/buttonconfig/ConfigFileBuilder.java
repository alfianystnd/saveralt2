package id.icapps.savera.service.devices.qhybrid.buttonconfig;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.zip.CRC32;

/* loaded from: classes12.dex */
public class ConfigFileBuilder {
    private ConfigPayload[] configs;

    public ConfigFileBuilder(ConfigPayload[] configs) {
        this.configs = configs;
    }

    public byte[] build(boolean appendChecksum) {
        int payloadSize = 0;
        for (ConfigPayload payload : this.configs) {
            payloadSize += payload.getData().length;
        }
        int headerSize = 0;
        for (ConfigPayload payload2 : this.configs) {
            headerSize += payload2.getHeader().length + 3;
        }
        ByteBuffer buffer = ByteBuffer.allocate(headerSize + 4 + 1 + payloadSize + 1 + (appendChecksum ? 4 : 0));
        buffer.order(ByteOrder.LITTLE_ENDIAN);
        buffer.put(new byte[]{1, 0, 0});
        buffer.put((byte) this.configs.length);
        int buttonIndex = 0;
        for (ConfigPayload payload3 : this.configs) {
            buttonIndex += 16;
            buffer.put((byte) buttonIndex);
            buffer.put((byte) 1);
            buffer.put(payload3.getHeader());
            buffer.put((byte) 0);
        }
        ArrayList<ConfigPayload> distinctPayloads = new ArrayList<>(3);
        for (int payloadIndex = 0; payloadIndex < this.configs.length; payloadIndex++) {
            int compareTo = 0;
            while (true) {
                if (compareTo < distinctPayloads.size()) {
                    if (this.configs[payloadIndex].equals(distinctPayloads.get(compareTo))) {
                        break;
                    }
                    compareTo++;
                } else {
                    distinctPayloads.add(this.configs[payloadIndex]);
                    break;
                }
            }
        }
        int payloadIndex2 = distinctPayloads.size();
        buffer.put((byte) payloadIndex2);
        Iterator<ConfigPayload> it = distinctPayloads.iterator();
        while (it.hasNext()) {
            ConfigPayload payload4 = it.next();
            buffer.put(payload4.getData());
        }
        buffer.put((byte) 0);
        ByteBuffer buffer2 = ByteBuffer.allocate(buffer.position() + (appendChecksum ? 4 : 0));
        buffer2.order(ByteOrder.LITTLE_ENDIAN);
        buffer2.put(buffer.array(), 0, buffer.position());
        if (!appendChecksum) {
            return buffer2.array();
        }
        CRC32 crc = new CRC32();
        crc.update(buffer.array(), 0, buffer.position());
        buffer2.putInt((int) crc.getValue());
        return buffer2.array();
    }
}
