package id.icapps.savera.service.devices.huawei.requests;

import id.icapps.savera.devices.huawei.HuaweiPacket;
import id.icapps.savera.devices.huawei.packets.Watchface;
import id.icapps.savera.service.devices.huawei.HuaweiSupportProvider;
import id.icapps.savera.service.devices.huawei.requests.Request;
import java.util.List;

/* loaded from: classes10.dex */
public class SendWatchfaceConfirm extends Request {
    private String fileName;

    public SendWatchfaceConfirm(HuaweiSupportProvider support, String filename) {
        super(support);
        this.serviceId = (byte) 39;
        this.commandId = (byte) 5;
        this.fileName = filename;
        this.addToResponse = false;
    }

    @Override // id.icapps.savera.service.devices.huawei.requests.Request
    protected List<byte[]> createRequest() throws Request.RequestCreationException {
        try {
            return new Watchface.WatchfaceConfirm.Request(this.paramsProvider, this.fileName).serialize();
        } catch (HuaweiPacket.CryptoException e) {
            throw new Request.RequestCreationException(e);
        }
    }
}
