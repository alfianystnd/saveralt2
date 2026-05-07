package id.icapps.savera.service.devices.qhybrid.requests.fossil_hr.application;

import id.icapps.savera.service.devices.qhybrid.adapter.fossil_hr.FossilHRWatchAdapter;
import id.icapps.savera.service.devices.qhybrid.file.FileHandle;
import id.icapps.savera.service.devices.qhybrid.requests.fossil.file.FileLookupAndGetRequest;
import id.icapps.savera.service.devices.qhybrid.requests.fossil.file.FileLookupRequest;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/* loaded from: classes5.dex */
public class ApplicationsListRequest extends FileLookupAndGetRequest {
    public ApplicationsListRequest(FossilHRWatchAdapter adapter) {
        super(FileHandle.APP_CODE, adapter);
    }

    @Override // id.icapps.savera.service.devices.qhybrid.requests.fossil.file.FileLookupAndGetRequest
    public void handleFileData(byte[] fileData) {
        ArrayList<ApplicationInformation> applicationInfos = new ArrayList<>();
        ByteBuffer buffer = ByteBuffer.wrap(fileData);
        buffer.order(ByteOrder.LITTLE_ENDIAN);
        buffer.position(12);
        while (buffer.remaining() > 4) {
            buffer.getShort();
            buffer.get();
            int nameLength = buffer.get() - 1;
            byte[] nameBuffer = new byte[nameLength];
            buffer.get(nameBuffer);
            String name = new String(nameBuffer);
            buffer.get();
            byte handle = buffer.get();
            int hash = buffer.getInt();
            String version = String.format("%d.%d", Byte.valueOf(buffer.get()), Byte.valueOf(buffer.get()));
            buffer.get();
            buffer.get();
            applicationInfos.add(new ApplicationInformation(name, version, hash, handle));
        }
        Collections.sort(applicationInfos);
        handleApplicationsList(applicationInfos);
    }

    public void handleApplicationsList(List<ApplicationInformation> installedApplications) {
    }

    @Override // id.icapps.savera.service.devices.qhybrid.requests.fossil.file.FileLookupRequest
    public void handleFileLookupError(FileLookupRequest.FILE_LOOKUP_ERROR error) {
    }
}
