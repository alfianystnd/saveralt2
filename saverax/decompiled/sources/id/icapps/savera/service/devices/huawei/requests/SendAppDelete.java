package id.icapps.savera.service.devices.huawei.requests;

import id.icapps.savera.devices.huawei.HuaweiPacket;
import id.icapps.savera.devices.huawei.packets.App;
import id.icapps.savera.service.devices.huawei.HuaweiSupportProvider;
import id.icapps.savera.service.devices.huawei.requests.Request;
import java.util.List;

/* loaded from: classes10.dex */
public class SendAppDelete extends Request {
    private final String packageName;

    public SendAppDelete(HuaweiSupportProvider support, String packageName) {
        super(support);
        this.serviceId = (byte) 42;
        this.commandId = (byte) 1;
        this.packageName = packageName;
    }

    @Override // id.icapps.savera.service.devices.huawei.requests.Request
    protected List<byte[]> createRequest() throws Request.RequestCreationException {
        try {
            return new App.AppDelete.Request(this.paramsProvider, this.packageName).serialize();
        } catch (HuaweiPacket.CryptoException e) {
            throw new Request.RequestCreationException(e);
        }
    }
}
