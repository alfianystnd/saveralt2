package id.icapps.savera.service.devices.huawei.requests;

import android.location.Location;
import id.icapps.savera.devices.huawei.HuaweiPacket;
import id.icapps.savera.devices.huawei.packets.GpsAndTime;
import id.icapps.savera.service.devices.huawei.HuaweiSupportProvider;
import id.icapps.savera.service.devices.huawei.requests.Request;
import id.icapps.savera.service.devices.pebble.webview.CurrentPosition;
import java.util.Calendar;
import java.util.List;

/* loaded from: classes10.dex */
public class SendGpsAndTimeToDeviceRequest extends Request {
    public SendGpsAndTimeToDeviceRequest(HuaweiSupportProvider support) {
        super(support);
        this.serviceId = (byte) 24;
        this.commandId = (byte) 7;
    }

    @Override // id.icapps.savera.service.devices.huawei.requests.Request
    protected List<byte[]> createRequest() throws Request.RequestCreationException {
        try {
            Location location = new CurrentPosition().getLastKnownLocation();
            return new GpsAndTime.CurrentGPSRequest(this.paramsProvider, ((int) (Calendar.getInstance().getTime().getTime() / 1000)) - 60, location.getLatitude(), location.getLongitude()).serialize();
        } catch (HuaweiPacket.CryptoException e) {
            throw new Request.RequestCreationException(e);
        }
    }
}
