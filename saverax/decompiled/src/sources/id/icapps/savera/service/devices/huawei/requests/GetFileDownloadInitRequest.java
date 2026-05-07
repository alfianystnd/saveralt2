package id.icapps.savera.service.devices.huawei.requests;

import id.icapps.savera.devices.huawei.HuaweiPacket;
import id.icapps.savera.devices.huawei.packets.FileDownloadService0A;
import id.icapps.savera.devices.huawei.packets.FileDownloadService2C;
import id.icapps.savera.service.devices.huawei.HuaweiFileDownloadManager;
import id.icapps.savera.service.devices.huawei.HuaweiSupportProvider;
import id.icapps.savera.service.devices.huawei.requests.Request;
import java.util.List;

/* loaded from: classes10.dex */
public class GetFileDownloadInitRequest extends Request {
    public byte fileId;
    public int fileSize;
    public HuaweiFileDownloadManager.FileType fileType;
    public String filename;
    public String[] filenames;
    public boolean newSync;
    final HuaweiFileDownloadManager.FileRequest request;

    public GetFileDownloadInitRequest(HuaweiSupportProvider support, HuaweiFileDownloadManager.FileRequest request) {
        super(support);
        if (request.isNewSync()) {
            this.serviceId = (byte) 44;
            this.commandId = (byte) 1;
        } else {
            this.serviceId = (byte) 10;
            this.commandId = (byte) 1;
        }
        this.request = request;
    }

    private FileDownloadService2C.FileType convertFileTypeTo2C(HuaweiFileDownloadManager.FileType type) {
        switch (type) {
            case SLEEP_STATE:
                return FileDownloadService2C.FileType.SLEEP_STATE;
            case SLEEP_DATA:
                return FileDownloadService2C.FileType.SLEEP_DATA;
            case GPS:
                return FileDownloadService2C.FileType.GPS;
            default:
                return FileDownloadService2C.FileType.UNKNOWN;
        }
    }

    private HuaweiFileDownloadManager.FileType convertFileTypeFrom2C(FileDownloadService2C.FileType type) {
        switch (type) {
            case SLEEP_STATE:
                return HuaweiFileDownloadManager.FileType.SLEEP_STATE;
            case SLEEP_DATA:
                return HuaweiFileDownloadManager.FileType.SLEEP_DATA;
            case GPS:
                return HuaweiFileDownloadManager.FileType.GPS;
            default:
                return HuaweiFileDownloadManager.FileType.UNKNOWN;
        }
    }

    @Override // id.icapps.savera.service.devices.huawei.requests.Request
    protected List<byte[]> createRequest() throws Request.RequestCreationException {
        try {
            if (this.request.isNewSync()) {
                FileDownloadService2C.FileType type = convertFileTypeTo2C(this.request.getFileType());
                if (type == FileDownloadService2C.FileType.UNKNOWN) {
                    throw new Request.RequestCreationException("Cannot convert type " + this.request.getFileType());
                }
                return new FileDownloadService2C.FileDownloadInit.Request(this.paramsProvider, this.request.getFilename(), type, this.request.getStartTime(), this.request.getEndTime()).serialize();
            }
            if (this.request.getFileType() == HuaweiFileDownloadManager.FileType.DEBUG) {
                return new FileDownloadService0A.FileDownloadInit.DebugFilesRequest(this.paramsProvider).serialize();
            }
            if (this.request.getFileType() == HuaweiFileDownloadManager.FileType.SLEEP_STATE) {
                return new FileDownloadService0A.FileDownloadInit.SleepFilesRequest(this.paramsProvider, this.request.getStartTime(), this.request.getEndTime()).serialize();
            }
            if (this.request.getFileType() == HuaweiFileDownloadManager.FileType.GPS) {
                return new FileDownloadService0A.FileDownloadInit.GpsFileRequest(this.paramsProvider, this.request.getWorkoutId()).serialize();
            }
            throw new Request.RequestCreationException("Unknown file type");
        } catch (HuaweiPacket.CryptoException e) {
            throw new Request.RequestCreationException(e);
        }
    }

    @Override // id.icapps.savera.service.devices.huawei.requests.Request
    protected void processResponse() throws Request.ResponseParseException {
        if (this.receivedPacket instanceof FileDownloadService0A.FileDownloadInit.Response) {
            this.newSync = false;
            this.filenames = ((FileDownloadService0A.FileDownloadInit.Response) this.receivedPacket).fileNames;
        } else {
            if (this.receivedPacket instanceof FileDownloadService2C.FileDownloadInit.Response) {
                this.newSync = true;
                FileDownloadService2C.FileDownloadInit.Response packet = (FileDownloadService2C.FileDownloadInit.Response) this.receivedPacket;
                this.filename = packet.fileName;
                this.fileType = convertFileTypeFrom2C(packet.fileType);
                this.fileId = packet.fileId;
                this.fileSize = packet.fileSize;
                return;
            }
            throw new Request.ResponseTypeMismatchException(this.receivedPacket, FileDownloadService2C.FileDownloadInit.Response.class);
        }
    }
}
