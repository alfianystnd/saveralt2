package id.icapps.savera.service.devices.huawei.requests;

import id.icapps.savera.devices.huawei.HuaweiPacket;
import id.icapps.savera.devices.huawei.packets.Weather;
import id.icapps.savera.service.devices.huawei.HuaweiSupportProvider;
import id.icapps.savera.service.devices.huawei.requests.Request;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes10.dex */
public class SendWeatherExtendedSupportRequest extends Request {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) SendWeatherExtendedSupportRequest.class);
    private Weather.Settings settings;

    public SendWeatherExtendedSupportRequest(HuaweiSupportProvider support, Weather.Settings settings) {
        super(support);
        this.serviceId = (byte) 15;
        this.commandId = (byte) 6;
        this.settings = settings;
    }

    @Override // id.icapps.savera.service.devices.huawei.requests.Request
    protected List<byte[]> createRequest() throws Request.RequestCreationException {
        try {
            return new Weather.WeatherExtendedSupport.Request(this.paramsProvider).serialize();
        } catch (HuaweiPacket.CryptoException e) {
            throw new Request.RequestCreationException(e);
        }
    }

    @Override // id.icapps.savera.service.devices.huawei.requests.Request
    protected void processResponse() throws Request.ResponseParseException {
        if (this.receivedPacket instanceof Weather.WeatherExtendedSupport.Response) {
            this.settings.timeSupported = ((Weather.WeatherExtendedSupport.Response) this.receivedPacket).timeSupported;
            this.settings.sourceSupported = ((Weather.WeatherExtendedSupport.Response) this.receivedPacket).sourceSupported;
            this.settings.weatherIconSupported = ((Weather.WeatherExtendedSupport.Response) this.receivedPacket).weatherIconSupported;
            return;
        }
        LOG.error("WeatherExtendedSupport response is not of type WeatherExtendedSupport response");
    }
}
