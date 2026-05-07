package id.icapps.savera.service.devices.huawei.requests;

import id.icapps.savera.devices.huawei.HuaweiPacket;
import id.icapps.savera.devices.huawei.packets.Watchface;
import id.icapps.savera.service.devices.huawei.HuaweiSupportProvider;
import id.icapps.savera.service.devices.huawei.requests.Request;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes10.dex */
public class GetWatchfacesList extends Request {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) GetWatchfacesList.class);

    public GetWatchfacesList(HuaweiSupportProvider support) {
        super(support);
        this.serviceId = (byte) 39;
        this.commandId = (byte) 2;
    }

    @Override // id.icapps.savera.service.devices.huawei.requests.Request
    protected List<byte[]> createRequest() throws Request.RequestCreationException {
        try {
            return new Watchface.DeviceWatchInfo.Request(this.paramsProvider).serialize();
        } catch (HuaweiPacket.CryptoException e) {
            throw new Request.RequestCreationException(e);
        }
    }

    @Override // id.icapps.savera.service.devices.huawei.requests.Request
    protected void processResponse() throws Request.ResponseParseException {
        if (!(this.receivedPacket instanceof Watchface.DeviceWatchInfo.Response)) {
            throw new Request.ResponseTypeMismatchException(this.receivedPacket, Watchface.DeviceWatchInfo.Response.class);
        }
        Watchface.DeviceWatchInfo.Response resp = (Watchface.DeviceWatchInfo.Response) this.receivedPacket;
        this.supportProvider.getHuaweiWatchfaceManager().setInstalledWatchfaceInfoList(resp.watchfaceInfoList);
    }
}
