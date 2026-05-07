package id.icapps.savera.service.devices.huawei.requests;

import android.content.SharedPreferences;
import id.icapps.savera.GBApplication;
import id.icapps.savera.activities.devicesettings.DeviceSettingsPreferenceConst;
import id.icapps.savera.devices.huawei.HuaweiPacket;
import id.icapps.savera.devices.huawei.packets.DisconnectNotification;
import id.icapps.savera.service.devices.huawei.HuaweiSupportProvider;
import id.icapps.savera.service.devices.huawei.requests.Request;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes10.dex */
public class SetDisconnectNotification extends Request {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) SetDisconnectNotification.class);

    public SetDisconnectNotification(HuaweiSupportProvider support) {
        super(support);
        this.serviceId = (byte) 11;
        this.commandId = (byte) 3;
        this.addToResponse = false;
    }

    @Override // id.icapps.savera.service.devices.huawei.requests.Request
    protected List<byte[]> createRequest() throws Request.RequestCreationException {
        SharedPreferences sharedPrefs = GBApplication.getDeviceSpecificSharedPrefs(this.supportProvider.getDeviceMac());
        boolean notificationEnable = sharedPrefs.getBoolean(DeviceSettingsPreferenceConst.PREF_DISCONNECTNOTIF_NOSHED, true);
        if (notificationEnable) {
            LOG.info("Attempting to enable disconnect notification");
        } else {
            LOG.info("Attempting to disable disconnect notification");
        }
        try {
            return new DisconnectNotification.DisconnectNotificationSetting.Request(this.paramsProvider, notificationEnable).serialize();
        } catch (HuaweiPacket.CryptoException e) {
            throw new Request.RequestCreationException(e);
        }
    }
}
