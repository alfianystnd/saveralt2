package id.icapps.savera.service.devices.qhybrid.requests.fossil_hr.configuration;

import id.icapps.savera.service.devices.qhybrid.adapter.fossil_hr.FossilHRWatchAdapter;
import id.icapps.savera.service.devices.qhybrid.requests.fossil.configuration.ConfigurationPutRequest;
import id.icapps.savera.service.devices.qhybrid.requests.fossil_hr.file.FileEncryptedPutRequest;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;

/* loaded from: classes17.dex */
public class ConfigurationPutRequest extends FileEncryptedPutRequest {
    public ConfigurationPutRequest(ConfigurationPutRequest.ConfigItem item, FossilHRWatchAdapter adapter) {
        super((short) 2048, createFileContent(new ConfigurationPutRequest.ConfigItem[]{item}), adapter);
    }

    public ConfigurationPutRequest(ConfigurationPutRequest.ConfigItem[] items, FossilHRWatchAdapter adapter) {
        super((short) 2048, createFileContent(items), adapter);
    }

    private static byte[] createFileContent(ConfigurationPutRequest.ConfigItem[] items) {
        int overallSize = items.length * 3;
        for (ConfigurationPutRequest.ConfigItem configItem : items) {
            overallSize += configItem.getItemSize();
        }
        ByteBuffer buffer = ByteBuffer.allocate(overallSize);
        buffer.order(ByteOrder.LITTLE_ENDIAN);
        for (ConfigurationPutRequest.ConfigItem item : items) {
            buffer.putShort(item.getId());
            buffer.put((byte) item.getItemSize());
            buffer.put(item.getContent());
        }
        return buffer.array();
    }
}
