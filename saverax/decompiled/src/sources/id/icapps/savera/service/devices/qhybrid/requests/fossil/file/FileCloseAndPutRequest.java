package id.icapps.savera.service.devices.qhybrid.requests.fossil.file;

import id.icapps.savera.service.devices.qhybrid.adapter.fossil.FossilWatchAdapter;
import id.icapps.savera.service.devices.qhybrid.file.FileHandle;
import id.icapps.savera.service.devices.qhybrid.requests.fossil.FossilRequest;

/* loaded from: classes9.dex */
public class FileCloseAndPutRequest extends FileCloseRequest {
    FossilWatchAdapter adapter;
    byte[] data;

    public FileCloseAndPutRequest(FileHandle fileHandle, byte[] data, FossilWatchAdapter adapter) {
        super(fileHandle);
        this.adapter = adapter;
        this.data = data;
    }

    @Override // id.icapps.savera.service.devices.qhybrid.requests.fossil.file.FileCloseRequest
    public void onPrepare() {
        super.onPrepare();
        this.adapter.queueWrite((FossilRequest) new FilePutRequest(getHandle(), this.data, this.adapter) { // from class: id.icapps.savera.service.devices.qhybrid.requests.fossil.file.FileCloseAndPutRequest.1
            @Override // id.icapps.savera.service.devices.qhybrid.requests.fossil.file.FilePutRawRequest
            public void onFilePut(boolean success) {
                super.onFilePut(success);
                FileCloseAndPutRequest.this.onFilePut(success);
            }
        }, false);
    }

    public void onFilePut(boolean success) {
    }
}
