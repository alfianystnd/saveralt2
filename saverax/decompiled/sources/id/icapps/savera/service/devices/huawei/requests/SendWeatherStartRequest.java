package id.icapps.savera.service.devices.huawei.requests;

import id.icapps.savera.devices.huawei.HuaweiPacket;
import id.icapps.savera.devices.huawei.packets.Weather;
import id.icapps.savera.service.devices.huawei.HuaweiSupportProvider;
import id.icapps.savera.service.devices.huawei.requests.Request;
import id.icapps.savera.util.C2505GB;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes10.dex */
public class SendWeatherStartRequest extends Request {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) SendWeatherStartRequest.class);
    public int response;
    private Weather.Settings weatherSettings;

    public SendWeatherStartRequest(HuaweiSupportProvider support, Weather.Settings weatherSettings) {
        super(support);
        this.response = -1;
        this.serviceId = (byte) 15;
        this.commandId = (byte) 9;
        this.weatherSettings = weatherSettings;
    }

    @Override // id.icapps.savera.service.devices.huawei.requests.Request
    protected List<byte[]> createRequest() throws Request.RequestCreationException {
        try {
            return new Weather.WeatherStart.Request(this.paramsProvider).serialize();
        } catch (HuaweiPacket.CryptoException e) {
            throw new Request.RequestCreationException(e);
        }
    }

    @Override // id.icapps.savera.service.devices.huawei.requests.Request
    protected void processResponse() throws Request.ResponseParseException {
        if (this.receivedPacket instanceof Weather.WeatherStart.Response) {
            if (!((Weather.WeatherStart.Response) this.receivedPacket).success) {
                stopChain();
                C2505GB.toast(this.supportProvider.getContext(), "Received non-ok status for WeatherStart response", 0, 1);
                LOG.info("Received non-ok status for WeatherStart response");
                return;
            }
            this.weatherSettings.weatherSupported = true;
            return;
        }
        stopChain();
        C2505GB.toast(this.supportProvider.getContext(), "WeatherStart response is not of type WeatherStart response", 0, 3);
        LOG.error("WeatherStart response is not of type WeatherStart response");
    }
}
