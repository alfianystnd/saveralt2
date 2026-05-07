package id.icapps.savera.service.devices.huawei.requests;

import id.icapps.savera.devices.huawei.HuaweiPacket;
import id.icapps.savera.devices.huawei.packets.Weather;
import id.icapps.savera.service.devices.huawei.HuaweiSupportProvider;
import id.icapps.savera.service.devices.huawei.requests.Request;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes10.dex */
public class SendWeatherSunMoonSupportRequest extends Request {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) SendWeatherSunMoonSupportRequest.class);
    private Weather.Settings settings;

    public SendWeatherSunMoonSupportRequest(HuaweiSupportProvider support, Weather.Settings settings) {
        super(support);
        this.serviceId = (byte) 15;
        this.commandId = (byte) 10;
        this.settings = settings;
    }

    @Override // id.icapps.savera.service.devices.huawei.requests.Request
    protected List<byte[]> createRequest() throws Request.RequestCreationException {
        try {
            return new Weather.WeatherSunMoonSupport.Request(this.paramsProvider).serialize();
        } catch (HuaweiPacket.CryptoException e) {
            throw new Request.RequestCreationException(e);
        }
    }

    @Override // id.icapps.savera.service.devices.huawei.requests.Request
    protected void processResponse() throws Request.ResponseParseException {
        if (this.receivedPacket instanceof Weather.WeatherSunMoonSupport.Response) {
            this.settings.sunRiseSetSupported = ((Weather.WeatherSunMoonSupport.Response) this.receivedPacket).sunRiseSetSupported;
            this.settings.moonPhaseSupported = ((Weather.WeatherSunMoonSupport.Response) this.receivedPacket).moonPhaseSupported;
            return;
        }
        LOG.error("WeatherExtendedSupport response is not of type WeatherExtendedSupport response");
    }
}
