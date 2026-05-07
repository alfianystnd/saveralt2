package id.icapps.savera.service.devices.qhybrid.requests.fossil.file;

import id.icapps.savera.service.devices.qhybrid.adapter.fossil.FossilWatchAdapter;
import id.icapps.savera.service.devices.qhybrid.file.FileHandle;

/* loaded from: classes9.dex */
public abstract class FileGetRequest extends FileGetRawRequest {
    public abstract void handleFileData(byte[] bArr);

    public FileGetRequest(short handle, FossilWatchAdapter adapter) {
        super(handle, adapter);
    }

    public FileGetRequest(FileHandle handle, FossilWatchAdapter adapter) {
        super(handle, adapter);
    }

    @Override // id.icapps.savera.service.devices.qhybrid.requests.fossil.file.FileGetRawRequest
    public void handleFileRawData(byte[] fileData) {
        byte[] file = new byte[(fileData.length - 12) - 4];
        System.arraycopy(fileData, 12, file, 0, file.length);
        handleFileData(file);
    }
}
