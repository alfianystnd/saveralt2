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
import java.nio.charset.StandardCharsets;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes9.dex */
public class ZeppOsFtpServerService extends AbstractZeppOsService {
    private static final short ENDPOINT = 6;
    public static final byte FTP_CMD_INFO = 3;
    public static final byte FTP_CMD_START = 1;
    public static final byte FTP_CMD_STOP = 2;
    public static final byte FTP_INFO_STARTED = 2;
    public static final byte FTP_INFO_STOP = 0;
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) ZeppOsFtpServerService.class);
    private Callback mCallback;

    /* loaded from: classes9.dex */
    public interface Callback {
        void onFtpServerStart(String str, String str2);

        void onFtpServerStop();
    }

    public ZeppOsFtpServerService(ZeppOsSupport support) {
        super(support, true);
        this.mCallback = null;
    }

    @Override // id.icapps.savera.service.devices.huami.zeppos.AbstractZeppOsService
    public short getEndpoint() {
        return (short) 6;
    }

    @Override // id.icapps.savera.service.devices.huami.zeppos.AbstractZeppOsService
    public void handlePayload(byte[] payload) {
        switch (payload[0]) {
            case 3:
                switch (payload[1]) {
                    case 0:
                        LOG.info("FTP Server stopped");
                        if (this.mCallback != null) {
                            this.mCallback.onFtpServerStop();
                        } else {
                            C2505GB.toast("FTP Server stopped", 0, 1);
                        }
                        GBDeviceEventUpdatePreferences wifiStoppedEvent = new GBDeviceEventUpdatePreferences().withPreference(DeviceSettingsPreferenceConst.FTP_SERVER_STATUS, "Stopped");
                        getSupport().evaluateGBDeviceEvent(wifiStoppedEvent);
                        return;
                    case 1:
                    default:
                        LOG.warn("Unexpected FTP info byte {}", String.format("0x%02x", Byte.valueOf(payload[1])));
                        return;
                    case 2:
                        String address = StringUtils.untilNullTerminator(payload, 2);
                        if (address != null) {
                            String username = StringUtils.untilNullTerminator(payload, address.length() + 2 + 1);
                            if (username == null) {
                                LOG.error("Unable to parse username from FTP info payload");
                                return;
                            }
                            LOG.info("FTP Server started, address = {}, username = {}", address, username);
                            if (this.mCallback == null) {
                                C2505GB.toast("FTP Server started", 0, 1);
                            } else {
                                this.mCallback.onFtpServerStart(address, username);
                            }
                            GBDeviceEventUpdatePreferences wifiStartedEvent = new GBDeviceEventUpdatePreferences().withPreference(DeviceSettingsPreferenceConst.FTP_SERVER_ADDRESS, address).withPreference(DeviceSettingsPreferenceConst.FTP_SERVER_USERNAME, username).withPreference(DeviceSettingsPreferenceConst.FTP_SERVER_STATUS, "Started");
                            getSupport().evaluateGBDeviceEvent(wifiStartedEvent);
                            return;
                        }
                        LOG.error("Unable to parse address from FTP info payload");
                        return;
                }
            default:
                LOG.warn("Unexpected FTP byte {}", String.format("0x%02x", Byte.valueOf(payload[0])));
                return;
        }
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    @Override // id.icapps.savera.service.devices.huami.zeppos.AbstractZeppOsService
    public boolean onSendConfiguration(String config, Prefs prefs) {
        char c;
        switch (config.hashCode()) {
            case -1137056395:
                if (config.equals(DeviceSettingsPreferenceConst.FTP_SERVER_USERNAME)) {
                    c = 4;
                    break;
                }
                c = 65535;
                break;
            case -1103443887:
                if (config.equals(DeviceSettingsPreferenceConst.FTP_SERVER_STATUS)) {
                    c = 5;
                    break;
                }
                c = 65535;
                break;
            case -1037873073:
                if (config.equals(DeviceSettingsPreferenceConst.FTP_SERVER_ROOT_DIR)) {
                    c = 2;
                    break;
                }
                c = 65535;
                break;
            case 754158625:
                if (config.equals(DeviceSettingsPreferenceConst.FTP_SERVER_STOP)) {
                    c = 1;
                    break;
                }
                c = 65535;
                break;
            case 902410101:
                if (config.equals(DeviceSettingsPreferenceConst.FTP_SERVER_ADDRESS)) {
                    c = 3;
                    break;
                }
                c = 65535;
                break;
            case 1904067619:
                if (config.equals(DeviceSettingsPreferenceConst.FTP_SERVER_START)) {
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
                startFtpServer(prefs.getString(DeviceSettingsPreferenceConst.FTP_SERVER_ROOT_DIR, ""));
                return true;
            case 1:
                stopFtpServer();
                return true;
            case 2:
            case 3:
            case 4:
            case 5:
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

    public void startFtpServer(String rootDir) {
        LOG.info("Starting FTP Server, rootDir={}", rootDir);
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try {
            baos.write(1);
            if (!StringUtils.isNullOrEmpty(rootDir)) {
                baos.write(rootDir.getBytes(StandardCharsets.UTF_8));
                baos.write(0);
            }
            write("start ftp server", baos.toByteArray());
        } catch (Exception e) {
            LOG.error("Failed to create command", (Throwable) e);
        }
    }

    public void stopFtpServer() {
        LOG.info("Stopping FTP Server");
        write("stop ftp server", (byte) 2);
    }
}
