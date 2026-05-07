package id.icapps.savera.service.devices.qhybrid.requests.fossil_hr.file;

import id.icapps.savera.service.devices.qhybrid.adapter.fossil_hr.FossilHRWatchAdapter;
import id.icapps.savera.service.devices.qhybrid.file.FileHandle;
import id.icapps.savera.service.devices.qhybrid.requests.fossil.FossilRequest;
import id.icapps.savera.service.devices.qhybrid.requests.fossil.file.FileLookupRequest;

/* loaded from: classes13.dex */
public abstract class FileEncryptedLookupAndGetRequest extends FileLookupRequest {
    public abstract void handleFileData(byte[] bArr);

    public FileEncryptedLookupAndGetRequest(FileHandle fileHandle, FossilHRWatchAdapter adapter) {
        super(fileHandle, adapter);
    }

    @Override // id.icapps.savera.service.devices.qhybrid.requests.fossil.file.FileLookupRequest
    public void handleFileLookup(short fileHandle) {
        getAdapter().queueWrite((FossilRequest) new FileEncryptedGetRequest(getHandle(), (FossilHRWatchAdapter) getAdapter()) { // from class: id.icapps.savera.service.devices.qhybrid.requests.fossil_hr.file.FileEncryptedLookupAndGetRequest.1
            @Override // id.icapps.savera.service.devices.qhybrid.requests.fossil_hr.file.FileEncryptedGetRequest
            public void handleFileData(byte[] fileData) {
                FileEncryptedLookupAndGetRequest.this.handleFileData(fileData);
            }
        }, true);
    }
}
