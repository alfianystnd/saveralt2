package id.icapps.savera.service.devices.huawei.requests;

import android.content.SharedPreferences;
import id.icapps.savera.GBApplication;
import id.icapps.savera.activities.devicesettings.DeviceSettingsPreferenceConst;
import id.icapps.savera.devices.huawei.HuaweiConstants;
import id.icapps.savera.devices.huawei.HuaweiPacket;
import id.icapps.savera.devices.huawei.HuaweiUtil;
import id.icapps.savera.devices.huawei.packets.DeviceConfig;
import id.icapps.savera.service.devices.huawei.HuaweiSupportProvider;
import id.icapps.savera.service.devices.huawei.requests.Request;
import id.icapps.savera.util.AlarmUtils;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes10.dex */
public class SendDndAddRequest extends Request {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) SendDndAddRequest.class);

    public SendDndAddRequest(HuaweiSupportProvider support) {
        super(support);
        this.serviceId = (byte) 1;
        this.commandId = (byte) 12;
    }

    @Override // id.icapps.savera.service.devices.huawei.requests.Request
    protected boolean requestSupported() {
        return this.supportProvider.getHuaweiCoordinator().supportsDoNotDisturb(this.supportProvider.getDevice());
    }

    @Override // id.icapps.savera.service.devices.huawei.requests.Request
    protected List<byte[]> createRequest() throws Request.RequestCreationException {
        SharedPreferences sharedPrefs = GBApplication.getDeviceSpecificSharedPrefs(this.supportProvider.getDeviceMac());
        int dndLiftWristType = sharedPrefs.getInt(HuaweiConstants.PREF_HUAWEI_DND_LIFT_WRIST_TYPE, 0);
        boolean statusDndLiftWrist = sharedPrefs.getBoolean(DeviceSettingsPreferenceConst.PREF_DO_NOT_DISTURB_LIFT_WRIST, false);
        String dndSwitch = sharedPrefs.getString(DeviceSettingsPreferenceConst.PREF_DO_NOT_DISTURB, "off");
        boolean dndEnable = !dndSwitch.equals("off");
        String startStr = sharedPrefs.getString(DeviceSettingsPreferenceConst.PREF_DO_NOT_DISTURB_START, "00:00");
        if (dndSwitch.equals("automatic")) {
            startStr = "00:00";
        }
        byte[] start = HuaweiUtil.timeToByte(startStr);
        String endStr = sharedPrefs.getString(DeviceSettingsPreferenceConst.PREF_DO_NOT_DISTURB_END, "23:59");
        if (dndSwitch.equals("automatic")) {
            endStr = "23:59";
        }
        byte[] end = HuaweiUtil.timeToByte(endStr);
        int cycle = AlarmUtils.createRepetitionMask(sharedPrefs.getBoolean(DeviceSettingsPreferenceConst.PREF_DO_NOT_DISTURB_MO, true), sharedPrefs.getBoolean(DeviceSettingsPreferenceConst.PREF_DO_NOT_DISTURB_TU, true), sharedPrefs.getBoolean(DeviceSettingsPreferenceConst.PREF_DO_NOT_DISTURB_WE, true), sharedPrefs.getBoolean(DeviceSettingsPreferenceConst.PREF_DO_NOT_DISTURB_TH, true), sharedPrefs.getBoolean(DeviceSettingsPreferenceConst.PREF_DO_NOT_DISTURB_FR, true), sharedPrefs.getBoolean(DeviceSettingsPreferenceConst.PREF_DO_NOT_DISTURB_SA, true), sharedPrefs.getBoolean(DeviceSettingsPreferenceConst.PREF_DO_NOT_DISTURB_SU, true));
        try {
            return new DeviceConfig.DndAddRequest(this.paramsProvider, dndEnable, start, end, cycle, statusDndLiftWrist ? dndLiftWristType : 0, this.supportProvider.getHuaweiCoordinator().supportsQueryDndLiftWristDisturbType()).serialize();
        } catch (HuaweiPacket.CryptoException e) {
            throw new Request.RequestCreationException(e);
        }
    }

    @Override // id.icapps.savera.service.devices.huawei.requests.Request
    protected void processResponse() {
        LOG.debug("handle DND Add");
    }
}
