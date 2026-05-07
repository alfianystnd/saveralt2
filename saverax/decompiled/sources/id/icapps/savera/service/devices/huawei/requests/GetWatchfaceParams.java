package id.icapps.savera.service.devices.huawei.requests;

import id.icapps.savera.devices.huawei.HuaweiPacket;
import id.icapps.savera.devices.huawei.packets.Watchface;
import id.icapps.savera.service.devices.huawei.HuaweiSupportProvider;
import id.icapps.savera.service.devices.huawei.requests.Request;
import java.util.List;

/* loaded from: classes10.dex */
public class GetWatchfaceParams extends Request {
    public GetWatchfaceParams(HuaweiSupportProvider support) {
        super(support);
        this.serviceId = (byte) 39;
        this.commandId = (byte) 1;
    }

    @Override // id.icapps.savera.service.devices.huawei.requests.Request
    protected boolean requestSupported() {
        return this.supportProvider.getHuaweiCoordinator().supportsWatchfaceParams();
    }

    @Override // id.icapps.savera.service.devices.huawei.requests.Request
    protected List<byte[]> createRequest() throws Request.RequestCreationException {
        try {
            return new Watchface.WatchfaceParams.Request(this.paramsProvider).serialize();
        } catch (HuaweiPacket.CryptoException e) {
            throw new Request.RequestCreationException(e);
        }
    }

    @Override // id.icapps.savera.service.devices.huawei.requests.Request
    protected void processResponse() throws Request.ResponseParseException {
        if (!(this.receivedPacket instanceof Watchface.WatchfaceParams.Response)) {
            throw new Request.ResponseTypeMismatchException(this.receivedPacket, Watchface.WatchfaceParams.Response.class);
        }
        Watchface.WatchfaceParams.Response resp = (Watchface.WatchfaceParams.Response) this.receivedPacket;
        this.supportProvider.getHuaweiCoordinator().setWatchfaceDeviceParams(resp.params);
    }
}
