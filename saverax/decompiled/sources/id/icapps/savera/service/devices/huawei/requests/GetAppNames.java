package id.icapps.savera.service.devices.huawei.requests;

import id.icapps.savera.devices.huawei.HuaweiPacket;
import id.icapps.savera.devices.huawei.packets.App;
import id.icapps.savera.service.devices.huawei.HuaweiSupportProvider;
import id.icapps.savera.service.devices.huawei.requests.Request;
import java.util.List;

/* loaded from: classes10.dex */
public class GetAppNames extends Request {
    public GetAppNames(HuaweiSupportProvider support) {
        super(support);
        this.serviceId = (byte) 42;
        this.commandId = (byte) 3;
    }

    @Override // id.icapps.savera.service.devices.huawei.requests.Request
    protected List<byte[]> createRequest() throws Request.RequestCreationException {
        try {
            return new App.AppNames.Request(this.paramsProvider).serialize();
        } catch (HuaweiPacket.CryptoException e) {
            throw new Request.RequestCreationException(e);
        }
    }

    @Override // id.icapps.savera.service.devices.huawei.requests.Request
    protected void processResponse() throws Request.ResponseParseException {
        if (!(this.receivedPacket instanceof App.AppNames.Response)) {
            throw new Request.ResponseTypeMismatchException(this.receivedPacket, App.AppNames.Response.class);
        }
        App.AppNames.Response resp = (App.AppNames.Response) this.receivedPacket;
        this.supportProvider.getHuaweiAppManager().setInstalledAppList(resp.appInfoList);
    }
}
