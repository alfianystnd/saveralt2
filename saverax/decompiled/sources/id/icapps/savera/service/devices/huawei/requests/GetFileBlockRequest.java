package id.icapps.savera.service.devices.huawei.requests;

import id.icapps.savera.devices.huawei.HuaweiPacket;
import id.icapps.savera.devices.huawei.packets.FileDownloadService0A;
import id.icapps.savera.devices.huawei.packets.FileDownloadService2C;
import id.icapps.savera.service.devices.huawei.HuaweiFileDownloadManager;
import id.icapps.savera.service.devices.huawei.HuaweiSupportProvider;
import id.icapps.savera.service.devices.huawei.requests.Request;
import java.util.List;

/* loaded from: classes10.dex */
public class GetFileBlockRequest extends Request {
    private final HuaweiFileDownloadManager.FileRequest request;

    public GetFileBlockRequest(HuaweiSupportProvider support, HuaweiFileDownloadManager.FileRequest request) {
        super(support);
        if (request.isNewSync()) {
            this.serviceId = (byte) 44;
            this.commandId = (byte) 4;
        } else {
            this.serviceId = (byte) 10;
            this.commandId = (byte) 4;
        }
        this.request = request;
    }

    @Override // id.icapps.savera.service.devices.huawei.requests.Request
    protected List<byte[]> createRequest() throws Request.RequestCreationException {
        try {
            if (this.request.isNewSync()) {
                return new FileDownloadService2C.RequestBlock(this.paramsProvider, this.request.getFileId(), this.request.getCurrentOffset(), this.request.getCurrentBlockSize(), this.request.isNoEncrypt()).serialize();
            }
            return new FileDownloadService0A.RequestBlock.Request(this.paramsProvider, this.request.getFilename(), this.request.getCurrentOffset(), this.request.getCurrentBlockSize()).serialize();
        } catch (HuaweiPacket.CryptoException e) {
            throw new Request.RequestCreationException(e);
        }
    }

    @Override // id.icapps.savera.service.devices.huawei.requests.Request
    protected void processResponse() throws Request.ResponseParseException {
    }
}
