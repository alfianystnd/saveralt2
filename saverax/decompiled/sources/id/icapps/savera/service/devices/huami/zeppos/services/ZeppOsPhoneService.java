package id.icapps.savera.service.devices.huami.zeppos.services;

import android.bluetooth.BluetoothAdapter;
import id.icapps.savera.activities.devicesettings.DeviceSettingsPreferenceConst;
import id.icapps.savera.deviceevents.GBDeviceEventUpdatePreferences;
import id.icapps.savera.service.btle.TransactionBuilder;
import id.icapps.savera.service.devices.huami.zeppos.AbstractZeppOsService;
import id.icapps.savera.service.devices.huami.zeppos.ZeppOsSupport;
import id.icapps.savera.util.Prefs;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes9.dex */
public class ZeppOsPhoneService extends AbstractZeppOsService {
    public static final byte CMD_CAPABILITIES_REQUEST = 1;
    public static final byte CMD_CAPABILITIES_RESPONSE = 2;
    public static final byte CMD_ENABLED_REQUEST = 6;
    public static final byte CMD_ENABLED_RESPONSE = 7;
    public static final byte CMD_ENABLED_SET = 8;
    public static final byte CMD_ENABLED_SET_ACK = 9;
    public static final byte CMD_PAIRED_GET = 3;
    public static final byte CMD_PAIRED_RET = 4;
    public static final byte CMD_START_PAIR = 5;
    private static final short ENDPOINT = 11;
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) ZeppOsPhoneService.class);
    public static final String PREF_VERSION = "zepp_os_phone_service_version";
    private int version;

    public ZeppOsPhoneService(ZeppOsSupport support) {
        super(support, true);
        this.version = 0;
    }

    @Override // id.icapps.savera.service.devices.huami.zeppos.AbstractZeppOsService
    public short getEndpoint() {
        return (short) 11;
    }

    @Override // id.icapps.savera.service.devices.huami.zeppos.AbstractZeppOsService
    public void handlePayload(byte[] payload) {
        switch (payload[0]) {
            case 2:
                byte pairedStatus = payload[1];
                this.version = pairedStatus;
                getSupport().evaluateGBDeviceEvent(new GBDeviceEventUpdatePreferences(PREF_VERSION, Integer.valueOf(this.version)));
                if (this.version != 1) {
                    LOG.warn("Unsupported phone service version {}", Integer.valueOf(this.version));
                    return;
                } else {
                    LOG.info("Phone version={}", Integer.valueOf(this.version));
                    return;
                }
            case 4:
                byte pairedStatus2 = payload[1];
                LOG.info("Got phone pair status = {}", Byte.valueOf(pairedStatus2));
                return;
            case 7:
                if (payload.length != 4) {
                    LOG.error("Unexpected phone enabled payload size {}", Integer.valueOf(payload.length));
                    return;
                }
                if (payload[1] != 1 || payload[2] != 1) {
                    LOG.error("Unexpected phone enabled bytes");
                    return;
                }
                Boolean phoneEnabled = booleanFromByte(payload[3]);
                if (phoneEnabled == null) {
                    LOG.error("Unexpected phone enabled byte");
                    return;
                } else {
                    LOG.info("Got phone enabled = {}", phoneEnabled);
                    getSupport().evaluateGBDeviceEvent(new GBDeviceEventUpdatePreferences(DeviceSettingsPreferenceConst.PREF_BLUETOOTH_CALLS_ENABLED, phoneEnabled));
                    return;
                }
            case 9:
                LOG.info("Got phone enabled set ack, status = {}", Byte.valueOf(payload[1]));
                return;
            default:
                LOG.warn("Unexpected phone byte {}", String.format("0x%02x", Byte.valueOf(payload[0])));
                return;
        }
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    @Override // id.icapps.savera.service.devices.huami.zeppos.AbstractZeppOsService
    public boolean onSendConfiguration(String config, Prefs prefs) {
        char c;
        switch (config.hashCode()) {
            case 144616198:
                if (config.equals(DeviceSettingsPreferenceConst.PREF_BLUETOOTH_CALLS_ENABLED)) {
                    c = 1;
                    break;
                }
                c = 65535;
                break;
            case 1031135541:
                if (config.equals(DeviceSettingsPreferenceConst.PREF_BLUETOOTH_CALLS_PAIR)) {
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
                if (!isSupported()) {
                    LOG.warn("Phone service is not supported.");
                    return false;
                }
                startPairing();
                return true;
            case 1:
                boolean bluetoothCallsEnabled = prefs.getBoolean(DeviceSettingsPreferenceConst.PREF_BLUETOOTH_CALLS_ENABLED, false);
                LOG.info("Setting bluetooth calls enabled = {}", Boolean.valueOf(bluetoothCallsEnabled));
                setEnabled(bluetoothCallsEnabled);
                return true;
            default:
                return false;
        }
    }

    @Override // id.icapps.savera.service.devices.huami.zeppos.AbstractZeppOsService
    public void initialize(TransactionBuilder builder) {
    }

    public boolean isSupported() {
        return this.version == 1;
    }

    public void requestCapabilities(TransactionBuilder builder) {
        write(builder, (byte) 1);
    }

    public void getPairedStatus() {
        String bluetoothName = getBluetoothName();
        if (bluetoothName == null) {
            LOG.error("bluetoothName is null");
            return;
        }
        byte[] nameBytes = bluetoothName.getBytes(StandardCharsets.UTF_8);
        ByteBuffer buf = ByteBuffer.allocate(nameBytes.length + 2).order(ByteOrder.LITTLE_ENDIAN);
        buf.put((byte) 3);
        buf.put(nameBytes);
        buf.put((byte) 0);
        write("get paired status", buf.array());
    }

    public void startPairing() {
        String bluetoothName = getBluetoothName();
        if (bluetoothName == null) {
            LOG.error("bluetoothName is null");
            return;
        }
        byte[] nameBytes = bluetoothName.getBytes(StandardCharsets.UTF_8);
        ByteBuffer buf = ByteBuffer.allocate(nameBytes.length + 2).order(ByteOrder.LITTLE_ENDIAN);
        buf.put((byte) 5);
        buf.put(nameBytes);
        buf.put((byte) 0);
        write("start phone pairing", buf.array());
    }

    public void requestEnabled(TransactionBuilder builder) {
        write(builder, (byte) 6);
    }

    public void setEnabled(boolean z) {
        write("set phone enabled", new byte[]{8, 1, 1, z ? (byte) 1 : (byte) 0});
    }

    public String getBluetoothName() {
        BluetoothAdapter bluetoothAdapter = BluetoothAdapter.getDefaultAdapter();
        if (bluetoothAdapter == null) {
            LOG.error("bluetoothAdapter is null");
            return null;
        }
        return bluetoothAdapter.getName();
    }

    public static boolean isSupported(Prefs devicePrefs) {
        return devicePrefs.getInt(PREF_VERSION, 0) == 1;
    }
}
