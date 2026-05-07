package id.icapps.savera.service.devices.huawei.requests;

import id.icapps.savera.GBApplication;
import id.icapps.savera.devices.huawei.HuaweiConstants;
import id.icapps.savera.devices.huawei.HuaweiPacket;
import id.icapps.savera.devices.huawei.packets.FitnessData;
import id.icapps.savera.service.devices.huawei.HuaweiSupportProvider;
import id.icapps.savera.service.devices.huawei.requests.Request;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes10.dex */
public class SetSkinTemperatureMeasurement extends Request {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) SetSkinTemperatureMeasurement.class);

    public SetSkinTemperatureMeasurement(HuaweiSupportProvider support) {
        super(support);
        this.serviceId = (byte) 7;
        this.commandId = (byte) 42;
    }

    @Override // id.icapps.savera.service.devices.huawei.requests.Request
    protected List<byte[]> createRequest() throws Request.RequestCreationException {
        boolean temperatureSwitch = GBApplication.getDeviceSpecificSharedPrefs(getDevice().getAddress()).getBoolean(HuaweiConstants.PREF_HUAWEI_CONTINUOUS_SKIN_TEMPERATURE_MEASUREMENT, false);
        try {
            return new FitnessData.SkinTemperatureMeasurement.Request(this.paramsProvider, temperatureSwitch).serialize();
        } catch (HuaweiPacket.CryptoException e) {
            throw new Request.RequestCreationException(e);
        }
    }

    @Override // id.icapps.savera.service.devices.huawei.requests.Request
    protected void processResponse() {
        LOG.debug("handle Set SkinTemperatureMeasurement");
    }
}
