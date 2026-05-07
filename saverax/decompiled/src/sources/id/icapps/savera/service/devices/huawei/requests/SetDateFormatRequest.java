package id.icapps.savera.service.devices.huawei.requests;

import android.text.format.DateFormat;
import id.icapps.savera.GBApplication;
import id.icapps.savera.activities.devicesettings.DeviceSettingsPreferenceConst;
import id.icapps.savera.devices.huawei.HuaweiPacket;
import id.icapps.savera.devices.huawei.packets.DeviceConfig;
import id.icapps.savera.service.devices.huawei.HuaweiSupportProvider;
import id.icapps.savera.service.devices.huawei.requests.Request;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes10.dex */
public class SetDateFormatRequest extends Request {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) SetDateFormatRequest.class);

    public SetDateFormatRequest(HuaweiSupportProvider support) {
        super(support);
        this.serviceId = (byte) 1;
        this.commandId = (byte) 4;
    }

    @Override // id.icapps.savera.service.devices.huawei.requests.Request
    protected boolean requestSupported() {
        return this.supportProvider.getHuaweiCoordinator().supportsDateFormat();
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    @Override // id.icapps.savera.service.devices.huawei.requests.Request
    protected List<byte[]> createRequest() throws Request.RequestCreationException {
        char c;
        int date;
        int time = 1;
        String timeFormat = GBApplication.getDeviceSpecificSharedPrefs(this.supportProvider.getDevice().getAddress()).getString(DeviceSettingsPreferenceConst.PREF_TIMEFORMAT, "auto");
        if (timeFormat.equals("auto")) {
            if (DateFormat.is24HourFormat(GBApplication.getContext())) {
                time = 2;
            }
        } else if (timeFormat.equals(DeviceSettingsPreferenceConst.PREF_TIMEFORMAT_24H)) {
            time = 2;
        }
        String dateFormat = GBApplication.getDeviceSpecificSharedPrefs(this.supportProvider.getDevice().getAddress()).getString(DeviceSettingsPreferenceConst.PREF_DATEFORMAT, "MM/dd/yyyy");
        switch (dateFormat.hashCode()) {
            case -650712384:
                if (dateFormat.equals("dd/MM/yyyy")) {
                    c = 2;
                    break;
                }
                c = 65535;
                break;
            case 1900521056:
                if (dateFormat.equals("dd.MM.yyyy")) {
                    c = 1;
                    break;
                }
                c = 65535;
                break;
            case 2087096576:
                if (dateFormat.equals("MM/dd/yyyy")) {
                    c = 0;
                    break;
                }
                c = 65535;
                break;
            default:
                c = 65535;
                break;
        }
        switch (c) {
            case 0:
                date = 2;
                break;
            case 1:
            case 2:
                date = 3;
                break;
            default:
                date = 1;
                break;
        }
        try {
            return new DeviceConfig.DateFormat.Request(this.paramsProvider, (byte) date, (byte) time).serialize();
        } catch (HuaweiPacket.CryptoException e) {
            throw new Request.RequestCreationException(e);
        }
    }

    @Override // id.icapps.savera.service.devices.huawei.requests.Request
    protected void processResponse() {
        LOG.debug("handle Set Date Format");
    }
}
