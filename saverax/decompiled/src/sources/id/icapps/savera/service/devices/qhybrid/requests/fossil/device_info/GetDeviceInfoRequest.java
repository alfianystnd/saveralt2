package id.icapps.savera.service.devices.qhybrid.requests.fossil.device_info;

import id.icapps.savera.service.devices.qhybrid.adapter.fossil.FossilWatchAdapter;
import id.icapps.savera.service.devices.qhybrid.file.FileHandle;
import id.icapps.savera.service.devices.qhybrid.requests.fossil.file.FileGetRequest;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.ArrayList;

/* loaded from: classes10.dex */
public class GetDeviceInfoRequest extends FileGetRequest {

    /* loaded from: classes10.dex */
    enum INFO_CLASS {
        SUPPORTED_FILE_VERSIONS(10, SupportedFileVersionsInfo.class),
        DEVICE_SECURITY_VERSION(14, DeviceSecurityVersionInfo.class);

        private short identifier;
        private Class<? extends DeviceInfo> itemClass;

        INFO_CLASS(short identifier, Class cls) {
            this.identifier = identifier;
            this.itemClass = cls;
        }

        static INFO_CLASS getByIdentifier(short identifier) {
            for (INFO_CLASS infoClass : values()) {
                if (infoClass.getIdentifier() == identifier) {
                    return infoClass;
                }
            }
            return null;
        }

        public short getIdentifier() {
            return this.identifier;
        }

        public Class<? extends DeviceInfo> getItemClass() {
            return this.itemClass;
        }
    }

    public GetDeviceInfoRequest(FossilWatchAdapter adapter) {
        super(FileHandle.DEVICE_INFO, adapter);
    }

    @Override // id.icapps.savera.service.devices.qhybrid.requests.fossil.file.FileGetRequest
    public void handleFileData(byte[] fileData) {
        ByteBuffer buffer = ByteBuffer.wrap(fileData);
        buffer.order(ByteOrder.LITTLE_ENDIAN);
        ArrayList<DeviceInfo> deviceInfos = new ArrayList<>();
        while (buffer.remaining() > 0) {
            short type = buffer.getShort();
            int length = buffer.get();
            byte[] payload = new byte[length];
            buffer.get(payload);
            INFO_CLASS infoClass = INFO_CLASS.getByIdentifier(type);
            if (infoClass != null) {
                Class<? extends DeviceInfo> infoC = infoClass.getItemClass();
                try {
                    DeviceInfo info = infoC.newInstance();
                    info.parsePayload(payload);
                    deviceInfos.add(info);
                } catch (IllegalAccessException e) {
                    e.printStackTrace();
                } catch (InstantiationException e2) {
                    e2.printStackTrace();
                }
            }
        }
        handleDeviceInfos((DeviceInfo[]) deviceInfos.toArray(new DeviceInfo[0]));
    }

    public void handleDeviceInfos(DeviceInfo[] deviceInfos) {
        log("got infos");
    }
}
