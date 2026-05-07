package id.icapps.savera.service.devices.huawei.requests;

import id.icapps.savera.devices.huawei.HuaweiPacket;
import id.icapps.savera.devices.huawei.packets.Watchface;
import id.icapps.savera.service.devices.huawei.HuaweiSupportProvider;
import id.icapps.savera.service.devices.huawei.requests.Request;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes10.dex */
public class GetWatchfacesNames extends Request {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) GetWatchfacesNames.class);
    List<Watchface.InstalledWatchfaceInfo> watchfaceInfoList;

    public GetWatchfacesNames(HuaweiSupportProvider support, List<Watchface.InstalledWatchfaceInfo> list) {
        super(support);
        this.serviceId = (byte) 39;
        this.commandId = (byte) 6;
        this.watchfaceInfoList = list;
    }

    @Override // id.icapps.savera.service.devices.huawei.requests.Request
    protected List<byte[]> createRequest() throws Request.RequestCreationException {
        try {
            return new Watchface.WatchfaceNameInfo.Request(this.paramsProvider, this.watchfaceInfoList).serialize();
        } catch (HuaweiPacket.CryptoException e) {
            throw new Request.RequestCreationException(e);
        }
    }

    @Override // id.icapps.savera.service.devices.huawei.requests.Request
    protected void processResponse() throws Request.ResponseParseException {
        if (!(this.receivedPacket instanceof Watchface.WatchfaceNameInfo.Response)) {
            throw new Request.ResponseTypeMismatchException(this.receivedPacket, Watchface.WatchfaceNameInfo.Response.class);
        }
        Watchface.WatchfaceNameInfo.Response resp = (Watchface.WatchfaceNameInfo.Response) this.receivedPacket;
        this.supportProvider.getHuaweiWatchfaceManager().setWatchfacesNames(resp.watchFaceNames);
    }
}
