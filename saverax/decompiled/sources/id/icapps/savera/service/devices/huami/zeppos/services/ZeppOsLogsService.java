package id.icapps.savera.service.devices.huami.zeppos.services;

import id.icapps.savera.activities.devicesettings.DeviceSettingsPreferenceConst;
import id.icapps.savera.deviceevents.GBDeviceEventUpdatePreferences;
import id.icapps.savera.service.btle.TransactionBuilder;
import id.icapps.savera.service.devices.huami.zeppos.AbstractZeppOsService;
import id.icapps.savera.service.devices.huami.zeppos.ZeppOsSupport;
import id.icapps.savera.util.C2505GB;
import id.icapps.savera.util.Prefs;
import id.icapps.savera.util.StringUtils;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashSet;
import java.util.Set;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes9.dex */
public class ZeppOsLogsService extends AbstractZeppOsService {
    public static final byte CMD_CAPABILITIES_REQUEST = 1;
    public static final byte CMD_CAPABILITIES_RESPONSE = 2;
    public static final byte CMD_LOGS_DATA = 7;
    public static final byte CMD_LOGS_START = 3;
    public static final byte CMD_LOGS_START_ACK = 4;
    public static final byte CMD_LOGS_STOP = 5;
    public static final byte CMD_LOGS_STOP_ACK = 6;
    public static final byte CMD_UNKNOWN_8 = 8;
    public static final byte CMD_UNKNOWN_9 = 9;
    private static final short ENDPOINT = 58;
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) ZeppOsLogsService.class);
    public static final String PREF_VERSION = "zepp_os_logs_version";
    private String logsType;
    private final SimpleDateFormat sdf;
    private final Set<Byte> sessions;

    public ZeppOsLogsService(ZeppOsSupport support) {
        super(support, false);
        this.sessions = new HashSet();
        this.sdf = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss");
    }

    @Override // id.icapps.savera.service.devices.huami.zeppos.AbstractZeppOsService
    public short getEndpoint() {
        return ENDPOINT;
    }

    @Override // id.icapps.savera.service.devices.huami.zeppos.AbstractZeppOsService
    public void handlePayload(byte[] payload) {
        switch (payload[0]) {
            case 2:
                handleCapabilitiesResponse(payload);
                return;
            case 3:
            case 5:
            default:
                LOG.warn("Unexpected logs payload byte {}", String.format("0x%02x", Byte.valueOf(payload[0])));
                return;
            case 4:
                if (payload[1] != 1) {
                    LOG.warn("Failed to start logs, status = {}", Byte.valueOf(payload[1]));
                    C2505GB.toast(getContext(), "Failed to start logs", 0, 2);
                    return;
                } else {
                    byte sessionId = payload[2];
                    LOG.info("Got logs start ack, sessionId = {}", Byte.valueOf(sessionId));
                    C2505GB.toast(getContext(), "App logs started", 0, 1);
                    this.sessions.add(Byte.valueOf(sessionId));
                    return;
                }
            case 6:
                LOG.info("Got logs stop ack, status = {}", Byte.valueOf(payload[1]));
                C2505GB.toast(getContext(), "App logs stopped", 0, 1);
                return;
            case 7:
                handleLogsData(payload);
                return;
            case 8:
                LOG.info("Got unknown 8, replying with unknown 9");
                write("reply logs unknown 9", (byte) 9);
                return;
        }
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    @Override // id.icapps.savera.service.devices.huami.zeppos.AbstractZeppOsService
    public boolean onSendConfiguration(String config, Prefs prefs) {
        char c;
        switch (config.hashCode()) {
            case -1403487156:
                if (config.equals(DeviceSettingsPreferenceConst.PREF_APP_LOGS_START)) {
                    c = 0;
                    break;
                }
                c = 65535;
                break;
            case -1153652008:
                if (config.equals(DeviceSettingsPreferenceConst.PREF_APP_LOGS_STOP)) {
                    c = 1;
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
                start();
                return true;
            case 1:
                stop();
                return true;
            default:
                return false;
        }
    }

    @Override // id.icapps.savera.service.devices.huami.zeppos.AbstractZeppOsService
    public void initialize(TransactionBuilder builder) {
        requestCapabilities(builder);
    }

    public void requestCapabilities(TransactionBuilder builder) {
        write(builder, (byte) 1);
    }

    public void start() {
        if (this.logsType == null) {
            LOG.error("logsType is null");
            return;
        }
        LOG.info("Starting logs");
        byte[] logsTypeBytes = this.logsType.getBytes(StandardCharsets.UTF_8);
        ByteBuffer buf = ByteBuffer.allocate(logsTypeBytes.length + 1 + 1).order(ByteOrder.LITTLE_ENDIAN);
        buf.put((byte) 3);
        buf.put(logsTypeBytes);
        buf.put((byte) 0);
        write("start logs", buf.array());
    }

    public void stop() {
        LOG.info("Stopping {} log sessions", Integer.valueOf(this.sessions.size()));
        for (Byte session : this.sessions) {
            stop(session.byteValue());
        }
    }

    private void stop(byte sessionId) {
        ByteBuffer buf = ByteBuffer.allocate(3).order(ByteOrder.LITTLE_ENDIAN);
        buf.put((byte) 5);
        buf.put((byte) 0);
        buf.put(sessionId);
        write("stop logs session " + ((int) sessionId), buf.array());
    }

    private void handleCapabilitiesResponse(byte[] payload) {
        int version = payload[1] & 255;
        if (version != 1) {
            LOG.warn("Unsupported logs service version {}", Integer.valueOf(version));
            return;
        }
        byte var1 = payload[2];
        if (var1 != 1) {
            LOG.warn("Unexpected value for var1 '{}'", Byte.valueOf(var1));
        }
        byte var2 = payload[3];
        if (var2 != 0) {
            LOG.warn("Unexpected value for var2 '{}'", Byte.valueOf(var2));
        }
        this.logsType = StringUtils.untilNullTerminator(payload, 4);
        LOG.info("Logs version={}, var1={}, var2={}, logsType={}", Integer.valueOf(version), Byte.valueOf(var1), Byte.valueOf(var2), this.logsType);
        getSupport().evaluateGBDeviceEvent(new GBDeviceEventUpdatePreferences(PREF_VERSION, Integer.valueOf(version)));
    }

    private void handleLogsData(byte[] payload) {
        ByteBuffer buf = ByteBuffer.wrap(payload).order(ByteOrder.LITTLE_ENDIAN);
        buf.get();
        buf.get();
        byte sessionId = buf.get();
        if (!this.sessions.contains(Byte.valueOf(sessionId))) {
            LOG.warn("Got log data for unknown session {}", Byte.valueOf(sessionId));
        }
        String appIdDecimal = StringUtils.untilNullTerminator(buf);
        byte unknown1 = buf.get();
        if (unknown1 != 0) {
            LOG.warn("Unexpected value for unknown1 = {}", Byte.valueOf(unknown1));
        }
        long timestampMillis = buf.getLong();
        byte unknown2 = buf.get();
        if (unknown2 != 2) {
            LOG.warn("Unexpected value for unknown2 = {}", Byte.valueOf(unknown2));
        }
        String message = StringUtils.untilNullTerminator(buf);
        if (buf.position() < buf.limit()) {
            LOG.warn("There are {} log data bytes still in the buffer", Integer.valueOf(buf.limit() - buf.position()));
        }
        LOG.info("Log entry - {} [{}] - {}", this.sdf.format(new Date(timestampMillis)), appIdDecimal, message);
    }

    public static boolean isSupported(Prefs devicePrefs) {
        return devicePrefs.getInt(PREF_VERSION, 0) == 1;
    }
}
