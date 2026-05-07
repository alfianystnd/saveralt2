package id.icapps.savera.service.devices.huawei.requests;

import id.icapps.savera.devices.huawei.HuaweiPacket;
import id.icapps.savera.devices.huawei.packets.App;
import id.icapps.savera.service.devices.huawei.HuaweiSupportProvider;
import id.icapps.savera.service.devices.huawei.requests.Request;
import java.util.List;

/* loaded from: classes10.dex */
public class GetAppInfoParams extends Request {
    public GetAppInfoParams(HuaweiSupportProvider support) {
        super(support);
        this.serviceId = (byte) 42;
        this.commandId = (byte) 6;
    }

    @Override // id.icapps.savera.service.devices.huawei.requests.Request
    protected boolean requestSupported() {
        return this.supportProvider.getHuaweiCoordinator().supportsAppParams();
    }

    @Override // id.icapps.savera.service.devices.huawei.requests.Request
    protected List<byte[]> createRequest() throws Request.RequestCreationException {
        try {
            return new App.AppInfoParams.Request(this.paramsProvider).serialize();
        } catch (HuaweiPacket.CryptoException e) {
            throw new Request.RequestCreationException(e);
        }
    }

    @Override // id.icapps.savera.service.devices.huawei.requests.Request
    protected void processResponse() throws Request.ResponseParseException {
        if (!(this.receivedPacket instanceof App.AppInfoParams.Response)) {
            throw new Request.ResponseTypeMismatchException(this.receivedPacket, App.AppInfoParams.Response.class);
        }
        App.AppInfoParams.Response resp = (App.AppInfoParams.Response) this.receivedPacket;
        this.supportProvider.getHuaweiCoordinator().setAppDeviceParams(resp.params);
    }
}
