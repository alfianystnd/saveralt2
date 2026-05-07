package id.icapps.savera.service.devices.huawei.requests;

import id.icapps.savera.devices.huawei.HuaweiPacket;
import id.icapps.savera.devices.huawei.packets.FileDownloadService0A;
import id.icapps.savera.service.devices.huawei.HuaweiSupportProvider;
import id.icapps.savera.service.devices.huawei.requests.Request;
import java.util.List;

/* loaded from: classes10.dex */
public class GetFileParametersRequest extends Request {
    private int maxBlockSize;
    private int timeout;
    private final boolean truSleep;

    public GetFileParametersRequest(HuaweiSupportProvider support, boolean truSleep) {
        super(support);
        this.serviceId = (byte) 10;
        this.commandId = (byte) 2;
        this.truSleep = truSleep;
    }

    @Override // id.icapps.savera.service.devices.huawei.requests.Request
    protected List<byte[]> createRequest() throws Request.RequestCreationException {
        try {
            return new FileDownloadService0A.FileParameters.Request(this.paramsProvider, this.truSleep).serialize();
        } catch (HuaweiPacket.CryptoException e) {
            throw new Request.RequestCreationException(e);
        }
    }

    @Override // id.icapps.savera.service.devices.huawei.requests.Request
    protected void processResponse() throws Request.ResponseParseException {
        if (!(this.receivedPacket instanceof FileDownloadService0A.FileParameters.Response)) {
            throw new Request.ResponseTypeMismatchException(this.receivedPacket, FileDownloadService0A.FileParameters.Response.class);
        }
        this.maxBlockSize = ((FileDownloadService0A.FileParameters.Response) this.receivedPacket).maxBlockSize;
        this.timeout = ((FileDownloadService0A.FileParameters.Response) this.receivedPacket).timeout;
    }

    public int getMaxBlockSize() {
        return this.maxBlockSize;
    }

    public int getTimeout() {
        return this.timeout;
    }
}
