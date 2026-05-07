package id.icapps.savera.service.devices.huawei.requests;

import id.icapps.savera.devices.huawei.HuaweiPacket;
import id.icapps.savera.devices.huawei.packets.FileDownloadService0A;
import id.icapps.savera.devices.huawei.packets.FileDownloadService2C;
import id.icapps.savera.service.devices.huawei.HuaweiFileDownloadManager;
import id.icapps.savera.service.devices.huawei.HuaweiSupportProvider;
import id.icapps.savera.service.devices.huawei.requests.Request;
import java.util.List;

/* loaded from: classes10.dex */
public class GetFileInfoRequest extends Request {
    public byte fileId;
    public int fileLength;
    public int maxBlockSize;
    public boolean newSync;
    public boolean noEncrypt;
    private final HuaweiFileDownloadManager.FileRequest request;
    public byte timeout;

    public GetFileInfoRequest(HuaweiSupportProvider support, HuaweiFileDownloadManager.FileRequest request) {
        super(support);
        if (request.isNewSync()) {
            this.serviceId = (byte) 44;
            this.commandId = (byte) 3;
        } else {
            this.serviceId = (byte) 10;
            this.commandId = (byte) 3;
        }
        this.request = request;
    }

    @Override // id.icapps.savera.service.devices.huawei.requests.Request
    protected List<byte[]> createRequest() throws Request.RequestCreationException {
        try {
            if (this.request.isNewSync()) {
                return new FileDownloadService2C.FileInfo.Request(this.paramsProvider, this.request.getFileId()).serialize();
            }
            return new FileDownloadService0A.FileInfo.Request(this.paramsProvider, this.request.getFilename()).serialize();
        } catch (HuaweiPacket.CryptoException e) {
            throw new Request.RequestCreationException(e);
        }
    }

    @Override // id.icapps.savera.service.devices.huawei.requests.Request
    protected void processResponse() throws Request.ResponseParseException {
        if (this.receivedPacket instanceof FileDownloadService0A.FileInfo.Response) {
            this.newSync = false;
            this.fileLength = ((FileDownloadService0A.FileInfo.Response) this.receivedPacket).fileLength;
        } else {
            if (this.receivedPacket instanceof FileDownloadService2C.FileInfo.Response) {
                this.newSync = true;
                FileDownloadService2C.FileInfo.Response packet = (FileDownloadService2C.FileInfo.Response) this.receivedPacket;
                this.fileId = packet.fileId;
                this.timeout = packet.timeout;
                this.maxBlockSize = packet.maxBlockSize;
                this.noEncrypt = packet.noEncrypt;
                return;
            }
            throw new Request.ResponseTypeMismatchException(this.receivedPacket, FileDownloadService2C.FileInfo.Response.class);
        }
    }
}
