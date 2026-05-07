package id.icapps.savera.service.devices.qhybrid.requests.fossil.button;

import id.icapps.savera.service.devices.qhybrid.adapter.fossil.FossilWatchAdapter;
import id.icapps.savera.service.devices.qhybrid.buttonconfig.ConfigPayload;
import id.icapps.savera.service.devices.qhybrid.file.FileHandle;
import id.icapps.savera.service.devices.qhybrid.requests.fossil.file.FileGetRequest;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;

/* loaded from: classes13.dex */
public class ButtonConfigurationGetRequest extends FileGetRequest {
    public ButtonConfigurationGetRequest(FossilWatchAdapter adapter) {
        super(FileHandle.SETTINGS_BUTTONS, adapter);
    }

    @Override // id.icapps.savera.service.devices.qhybrid.requests.fossil.file.FileGetRequest
    public void handleFileData(byte[] fileData) {
        log("fileData");
        ByteBuffer buffer = ByteBuffer.wrap(fileData);
        buffer.order(ByteOrder.LITTLE_ENDIAN);
        int i = buffer.get(3);
        ConfigPayload[] configs = new ConfigPayload[i];
        buffer.position(4);
        for (int i2 = 0; i2 < i; i2++) {
            int buttonIndex = buffer.get() >> 4;
            int entryCount = buffer.get();
            buffer.get();
            short appId = buffer.getShort();
            buffer.position((buffer.position() + (entryCount * 5)) - 3);
            try {
                configs[buttonIndex - 1] = ConfigPayload.fromId(appId);
            } catch (RuntimeException e) {
                configs[buttonIndex - 1] = null;
            }
        }
        onConfigurationsGet(configs);
    }

    public void onConfigurationsGet(ConfigPayload[] configs) {
    }
}
