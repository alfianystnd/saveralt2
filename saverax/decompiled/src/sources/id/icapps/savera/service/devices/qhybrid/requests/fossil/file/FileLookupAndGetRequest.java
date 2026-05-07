package id.icapps.savera.service.devices.qhybrid.requests.fossil.file;

import id.icapps.savera.service.devices.qhybrid.adapter.fossil.FossilWatchAdapter;
import id.icapps.savera.service.devices.qhybrid.file.FileHandle;
import id.icapps.savera.service.devices.qhybrid.requests.fossil.FossilRequest;

/* loaded from: classes9.dex */
public abstract class FileLookupAndGetRequest extends FileLookupRequest {
    public abstract void handleFileData(byte[] bArr);

    public FileLookupAndGetRequest(FileHandle fileHandle, FossilWatchAdapter adapter) {
        super(fileHandle, adapter);
    }

    @Override // id.icapps.savera.service.devices.qhybrid.requests.fossil.file.FileLookupRequest
    public void handleFileLookup(short fileHandle) {
        getAdapter().queueWrite((FossilRequest) new FileGetRawRequest(getHandle(), getAdapter()) { // from class: id.icapps.savera.service.devices.qhybrid.requests.fossil.file.FileLookupAndGetRequest.1
            @Override // id.icapps.savera.service.devices.qhybrid.requests.fossil.file.FileGetRawRequest
            public void handleFileRawData(byte[] fileData) {
                FileLookupAndGetRequest.this.handleFileData(fileData);
            }
        }, true);
    }
}
