package id.icapps.savera.service.devices.huawei.requests;

import id.icapps.savera.devices.huawei.HuaweiPacket;
import id.icapps.savera.devices.huawei.packets.Watchface;
import id.icapps.savera.service.devices.huawei.HuaweiSupportProvider;
import id.icapps.savera.service.devices.huawei.requests.Request;
import java.util.List;

/* loaded from: classes10.dex */
public class SendWatchfaceOperation extends Request {
    private String fileName;
    private byte operation;

    public SendWatchfaceOperation(HuaweiSupportProvider support, String filename, byte operation) {
        super(support);
        this.serviceId = (byte) 39;
        this.commandId = (byte) 3;
        this.fileName = filename;
        this.operation = operation;
    }

    @Override // id.icapps.savera.service.devices.huawei.requests.Request
    protected List<byte[]> createRequest() throws Request.RequestCreationException {
        try {
            return new Watchface.WatchfaceOperation.Request(this.paramsProvider, this.fileName, this.operation).serialize();
        } catch (HuaweiPacket.CryptoException e) {
            throw new Request.RequestCreationException(e);
        }
    }
}
