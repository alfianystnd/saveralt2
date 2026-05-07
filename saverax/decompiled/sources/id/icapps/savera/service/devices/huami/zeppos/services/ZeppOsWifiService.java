package id.icapps.savera.service.devices.huami.zeppos.services;

import id.icapps.savera.activities.devicesettings.DeviceSettingsPreferenceConst;
import id.icapps.savera.deviceevents.GBDeviceEventUpdatePreferences;
import id.icapps.savera.service.btle.TransactionBuilder;
import id.icapps.savera.service.devices.huami.zeppos.AbstractZeppOsService;
import id.icapps.savera.service.devices.huami.zeppos.ZeppOsSupport;
import id.icapps.savera.util.C2505GB;
import id.icapps.savera.util.Prefs;
import id.icapps.savera.util.StringUtils;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes9.dex */
public class ZeppOsWifiService extends AbstractZeppOsService {
    private static final short ENDPOINT = 3;
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) ZeppOsWifiService.class);
    public static final byte WIFI_CMD_HOTSPOT_START = 17;
    public static final byte WIFI_CMD_HOTSPOT_STATE = 19;
    public static final byte WIFI_CMD_HOTSPOT_STOP = 18;
    private Callback mCallback;

    /* loaded from: classes9.dex */
    public interface Callback {
        void onWifiHotspotStart();

        void onWifiHotspotStop();
    }

    public ZeppOsWifiService(ZeppOsSupport support) {
        super(support, true);
        this.mCallback = null;
    }

    @Override // id.icapps.savera.service.devices.huami.zeppos.AbstractZeppOsService
    public short getEndpoint() {
        return (short) 3;
    }

    @Override // id.icapps.savera.service.devices.huami.zeppos.AbstractZeppOsService
    public void handlePayload(byte[] payload) {
        String stateStr;
        switch (payload[0]) {
            case 19:
                LOG.info("Wi-Fi hotspot state = {}", Byte.valueOf(payload[1]));
                String stateHex = String.format(Locale.ROOT, "0x%02x", Byte.valueOf(payload[1]));
                switch (payload[1]) {
                    case 0:
                        stateStr = "Stopped (" + stateHex + ")";
                        if (this.mCallback != null) {
                            this.mCallback.onWifiHotspotStop();
                            break;
                        }
                        break;
                    case 1:
                    default:
                        stateStr = "Unknown (" + stateHex + ")";
                        break;
                    case 2:
                        stateStr = "Started (" + stateHex + ")";
                        if (this.mCallback != null) {
                            this.mCallback.onWifiHotspotStart();
                            break;
                        }
                        break;
                }
                if (this.mCallback == null) {
                    C2505GB.toast("Wi-Fi hotspot state: " + stateStr, 0, 1);
                }
                GBDeviceEventUpdatePreferences evt = new GBDeviceEventUpdatePreferences().withPreference(DeviceSettingsPreferenceConst.WIFI_HOTSPOT_STATUS, stateStr);
                getSupport().evaluateGBDeviceEvent(evt);
                return;
            default:
                LOG.warn("Unexpected Wi-Fi byte {}", String.format("0x%02x", Byte.valueOf(payload[0])));
                return;
        }
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    @Override // id.icapps.savera.service.devices.huami.zeppos.AbstractZeppOsService
    public boolean onSendConfiguration(String config, Prefs prefs) {
        char c;
        switch (config.hashCode()) {
            case -78371000:
                if (config.equals(DeviceSettingsPreferenceConst.WIFI_HOTSPOT_START)) {
                    c = 0;
                    break;
                }
                c = 65535;
                break;
            case 551660501:
                if (config.equals(DeviceSettingsPreferenceConst.WIFI_HOTSPOT_SSID)) {
                    c = 2;
                    break;
                }
                c = 65535;
                break;
            case 551661660:
                if (config.equals(DeviceSettingsPreferenceConst.WIFI_HOTSPOT_STOP)) {
                    c = 1;
                    break;
                }
                c = 65535;
                break;
            case 1612031477:
                if (config.equals(DeviceSettingsPreferenceConst.WIFI_HOTSPOT_PASSWORD)) {
                    c = 3;
                    break;
                }
                c = 65535;
                break;
            case 1865468364:
                if (config.equals(DeviceSettingsPreferenceConst.WIFI_HOTSPOT_STATUS)) {
                    c = 4;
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
                String ssid = prefs.getString(DeviceSettingsPreferenceConst.WIFI_HOTSPOT_SSID, "");
                if (StringUtils.isNullOrEmpty(ssid)) {
                    LOG.error("Wi-Fi hotspot SSID not specified");
                    return true;
                }
                String password = prefs.getString(DeviceSettingsPreferenceConst.WIFI_HOTSPOT_PASSWORD, "");
                if (StringUtils.isNullOrEmpty(password) || password.length() < 8) {
                    LOG.error("Wi-Fi hotspot password is not valid");
                    return true;
                }
                startWifiHotspot(ssid, password);
                return true;
            case 1:
                stopWifiHotspot();
                return true;
            case 2:
            case 3:
            case 4:
                return true;
            default:
                return false;
        }
    }

    @Override // id.icapps.savera.service.devices.huami.zeppos.AbstractZeppOsService
    public void initialize(TransactionBuilder builder) {
    }

    public void setCallback(Callback callback) {
        this.mCallback = callback;
    }

    public void removeCallback() {
        this.mCallback = null;
    }

    public void startWifiHotspot(String ssid, String password) {
        LOG.info("Starting Wi-Fi hotspot SSID={}", ssid);
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try {
            baos.write(17);
            baos.write(ssid.getBytes(StandardCharsets.UTF_8));
            baos.write(0);
            baos.write(password.getBytes(StandardCharsets.UTF_8));
            baos.write(0);
            baos.write(C2505GB.NOTIFICATION_CHANNEL_ID.getBytes(StandardCharsets.UTF_8));
            baos.write(0);
            write("start wifi hotspot", baos.toByteArray());
        } catch (IOException e) {
            LOG.error("Failed to create command", (Throwable) e);
        }
    }

    public void stopWifiHotspot() {
        LOG.info("Stopping Wi-Fi hotspot");
        write("start wifi hotspot", (byte) 18);
    }
}
