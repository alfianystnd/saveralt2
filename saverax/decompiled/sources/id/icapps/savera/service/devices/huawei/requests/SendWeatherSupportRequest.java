package id.icapps.savera.service.devices.huawei.requests;

import id.icapps.savera.devices.huawei.HuaweiPacket;
import id.icapps.savera.devices.huawei.packets.Weather;
import id.icapps.savera.service.devices.huawei.HuaweiSupportProvider;
import id.icapps.savera.service.devices.huawei.requests.Request;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes10.dex */
public class SendWeatherSupportRequest extends Request {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) SendWeatherSupportRequest.class);
    private Weather.Settings settings;

    public SendWeatherSupportRequest(HuaweiSupportProvider support, Weather.Settings settings) {
        super(support);
        this.serviceId = (byte) 15;
        this.commandId = (byte) 2;
        this.settings = settings;
    }

    @Override // id.icapps.savera.service.devices.huawei.requests.Request
    protected List<byte[]> createRequest() throws Request.RequestCreationException {
        try {
            return new Weather.WeatherSupport.Request(this.paramsProvider).serialize();
        } catch (HuaweiPacket.CryptoException e) {
            throw new Request.RequestCreationException(e);
        }
    }

    @Override // id.icapps.savera.service.devices.huawei.requests.Request
    protected void processResponse() throws Request.ResponseParseException {
        if (this.receivedPacket instanceof Weather.WeatherSupport.Response) {
            this.settings.weatherSupported = ((Weather.WeatherSupport.Response) this.receivedPacket).weatherSupported;
            this.settings.windSupported = ((Weather.WeatherSupport.Response) this.receivedPacket).windSupported;
            this.settings.pm25Supported = ((Weather.WeatherSupport.Response) this.receivedPacket).pm25Supported;
            this.settings.temperatureSupported = ((Weather.WeatherSupport.Response) this.receivedPacket).temperatureSupported;
            this.settings.locationNameSupported = ((Weather.WeatherSupport.Response) this.receivedPacket).locationNameSupported;
            this.settings.currentTemperatureSupported = ((Weather.WeatherSupport.Response) this.receivedPacket).currentTemperatureSupported;
            this.settings.unitSupported = ((Weather.WeatherSupport.Response) this.receivedPacket).unitSupported;
            this.settings.airQualityIndexSupported = ((Weather.WeatherSupport.Response) this.receivedPacket).airQualityIndexSupported;
            return;
        }
        LOG.error("WeatherSupport response is not of type WeatherSupport response");
    }
}
