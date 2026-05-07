package id.icapps.savera.service.devices.huami.zeppos.services;

import android.os.Handler;
import android.text.TextUtils;
import id.icapps.savera.activities.devicesettings.DeviceSettingsPreferenceConst;
import id.icapps.savera.activities.devicesettings.DeviceSettingsUtils;
import id.icapps.savera.deviceevents.GBDeviceEventUpdatePreferences;
import id.icapps.savera.devices.huami.zeppos.ZeppOsCoordinator;
import id.icapps.savera.model.WeatherSpec;
import id.icapps.savera.service.btle.TransactionBuilder;
import id.icapps.savera.service.devices.huami.zeppos.AbstractZeppOsService;
import id.icapps.savera.service.devices.huami.zeppos.ZeppOsSupport;
import id.icapps.savera.util.C2505GB;
import id.icapps.savera.util.Prefs;
import id.icapps.savera.util.StringUtils;
import java.io.ByteArrayOutputStream;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes9.dex */
public class ZeppOsAlexaService extends AbstractZeppOsService {
    private static final byte CMD_CAPABILITIES_REQUEST = 32;
    private static final byte CMD_CAPABILITIES_RESPONSE = 33;
    private static final byte CMD_END = 2;
    private static final byte CMD_ERROR = 15;
    private static final byte CMD_LANGUAGES_REQUEST = 16;
    private static final byte CMD_LANGUAGES_RESPONSE = 17;
    private static final byte CMD_REPLY_COMPLEX = 8;
    private static final byte CMD_REPLY_SIMPLE = 9;
    private static final byte CMD_REPLY_VOICE = 10;
    private static final byte CMD_REPLY_VOICE_MORE = 11;
    private static final byte CMD_SET_LANGUAGE = 18;
    private static final byte CMD_SET_LANGUAGE_ACK = 19;
    private static final byte CMD_START = 1;
    private static final byte CMD_START_ACK = 3;
    private static final byte CMD_TRIGGERED = 6;
    private static final byte CMD_VOICE_DATA = 5;
    private static final byte COMPLEX_REPLY_REMINDER = 2;
    private static final byte COMPLEX_REPLY_RICH_TEXT = 6;
    private static final byte COMPLEX_REPLY_WEATHER = 1;
    private static final short ENDPOINT = 17;
    private static final byte ERROR_NO_INTERNET = 3;
    private static final byte ERROR_UNAUTHORIZED = 6;
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) ZeppOsAlexaService.class);
    public static final String PREF_VERSION = "zepp_os_alexa_version";
    private final Handler handler;
    final ByteArrayOutputStream voiceBuffer;

    public ZeppOsAlexaService(ZeppOsSupport support) {
        super(support, true);
        this.handler = new Handler();
        this.voiceBuffer = new ByteArrayOutputStream();
    }

    @Override // id.icapps.savera.service.devices.huami.zeppos.AbstractZeppOsService
    public short getEndpoint() {
        return (short) 17;
    }

    @Override // id.icapps.savera.service.devices.huami.zeppos.AbstractZeppOsService
    public void handlePayload(byte[] payload) {
        switch (payload[0]) {
            case 1:
                handleStart(payload);
                return;
            case 2:
                handleEnd(payload);
                return;
            case 5:
                handleVoiceData(payload);
                return;
            case 17:
                handleLanguagesResponse(payload);
                return;
            case 19:
                LOG.info("Alexa set language ack, status = {}", Byte.valueOf(payload[1]));
                return;
            case 33:
                handleCapabilitiesResponse(payload);
                return;
            default:
                LOG.warn("Unexpected alexa byte {}", String.format("0x%02x", Byte.valueOf(payload[0])));
                return;
        }
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    @Override // id.icapps.savera.service.devices.huami.zeppos.AbstractZeppOsService
    public boolean onSendConfiguration(String config, Prefs prefs) {
        char c;
        switch (config.hashCode()) {
            case -1903000305:
                if (config.equals(DeviceSettingsPreferenceConst.PREF_VOICE_SERVICE_LANGUAGE)) {
                    c = 0;
                    break;
                }
                c = 65535;
                break;
            case -983663969:
                if (config.equals("zepp_os_alexa_btn_send_complex")) {
                    c = 3;
                    break;
                }
                c = 65535;
                break;
            case 688979538:
                if (config.equals("zepp_os_alexa_btn_trigger")) {
                    c = 1;
                    break;
                }
                c = 65535;
                break;
            case 1113530851:
                if (config.equals("zepp_os_alexa_btn_send_simple")) {
                    c = 2;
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
                String alexaLanguage = prefs.getString(DeviceSettingsPreferenceConst.PREF_VOICE_SERVICE_LANGUAGE, null);
                LOG.info("Setting alexa language to {}", alexaLanguage);
                setLanguage(alexaLanguage);
                return true;
            case 1:
                C2505GB.toast("Alexa cmd trigger", 0, 1);
                sendCmdTriggered();
                return true;
            case 2:
                C2505GB.toast("Alexa simple reply", 0, 1);
                String simpleText = prefs.getString("zepp_os_alexa_reply_text", null);
                sendReply(simpleText);
                return true;
            case 3:
                C2505GB.toast("Alexa complex reply", 0, 1);
                String title = prefs.getString("zepp_os_alexa_reply_title", null);
                String subtitle = prefs.getString("zepp_os_alexa_reply_subtitle", null);
                String text = prefs.getString("zepp_os_alexa_reply_text", null);
                sendReply(title, subtitle, text);
                return true;
            default:
                return false;
        }
    }

    @Override // id.icapps.savera.service.devices.huami.zeppos.AbstractZeppOsService
    public void initialize(TransactionBuilder builder) {
        if (ZeppOsCoordinator.experimentalFeatures(getSupport().getDevice())) {
            requestCapabilities(builder);
            requestLanguages(builder);
        }
    }

    public void requestCapabilities(TransactionBuilder builder) {
        write(builder, (byte) 32);
    }

    public void requestLanguages(TransactionBuilder builder) {
        write(builder, (byte) 16);
    }

    public void sendReply(String text) {
        LOG.debug("Sending alexa simple text reply '{}'", text);
        byte[] textBytes = StringUtils.ensureNotNull(text).getBytes(StandardCharsets.UTF_8);
        ByteBuffer buf = ByteBuffer.allocate(textBytes.length + 2).order(ByteOrder.LITTLE_ENDIAN);
        buf.put((byte) 9);
        buf.put(textBytes);
        buf.put((byte) 0);
        write("send simple text reply", buf.array());
    }

    public void sendReply(String title, String subtitle, String text) {
        LOG.debug("Sending alexa complex text reply '{}', '{}', '{}'", title, subtitle, text);
        byte[] titleBytes = StringUtils.ensureNotNull(title).getBytes(StandardCharsets.UTF_8);
        byte[] subtitleBytes = StringUtils.ensureNotNull(subtitle).getBytes(StandardCharsets.UTF_8);
        byte[] textBytes = StringUtils.ensureNotNull(text).getBytes(StandardCharsets.UTF_8);
        int messageLength = titleBytes.length + subtitleBytes.length + textBytes.length + 3;
        ByteBuffer buf = ByteBuffer.allocate(messageLength + 7).order(ByteOrder.LITTLE_ENDIAN);
        buf.put((byte) 8);
        buf.putShort((short) 6);
        buf.putInt(messageLength);
        buf.put(titleBytes);
        buf.put((byte) 0);
        buf.put(subtitleBytes);
        buf.put((byte) 0);
        buf.put(textBytes);
        buf.put((byte) 0);
        write("send complex text reply", buf.array());
    }

    public void sendReply(WeatherSpec weather) {
        LOG.warn("Reply with weather not fully implemented");
    }

    public void sendReplyReminder() {
    }

    public void sendReplyAlarm() {
    }

    public void sendVoiceReply(List<byte[]> voiceFrames) {
        try {
            TransactionBuilder builder = getSupport().performInitialized("send voice reply");
            for (byte[] bArr : voiceFrames) {
            }
            builder.queue(getSupport().getQueue());
        } catch (Exception e) {
            LOG.error("Failed to send voice reply", (Throwable) e);
        }
    }

    public void setLanguage(String language) {
        if (language == null) {
            LOG.warn("Alexa language is null");
            return;
        }
        byte[] languageBytes = language.replace("_", "-").getBytes(StandardCharsets.UTF_8);
        ByteBuffer buf = ByteBuffer.allocate(languageBytes.length + 2).order(ByteOrder.LITTLE_ENDIAN);
        buf.put((byte) 18);
        buf.put(languageBytes);
        buf.put((byte) 0);
        write("set alexa language", buf.array());
    }

    public void sendError(byte errorCode, String errorMessage) {
        byte[] messageBytes = StringUtils.ensureNotNull(errorMessage).getBytes(StandardCharsets.UTF_8);
        ByteBuffer buf = ByteBuffer.allocate(messageBytes.length + 3).order(ByteOrder.LITTLE_ENDIAN);
        buf.put((byte) 15);
        buf.put(errorCode);
        buf.put(messageBytes);
        buf.put((byte) 0);
        write("send alexa error", buf.array());
    }

    public void sendStartAck() {
        write("send alexa start ack", new byte[]{3, 0});
    }

    public void sendCmdTriggered() {
        write("alexa cmd triggered", (byte) 6);
    }

    public void sendVoiceMore() {
        write("alexa request more voice", (byte) 11);
    }

    private void handleCapabilitiesResponse(byte[] payload) {
        int version = payload[1] & 255;
        if (version != 3) {
            LOG.warn("Unsupported alexa service version {}", Integer.valueOf(version));
            return;
        }
        byte var1 = payload[2];
        if (var1 != 1) {
            LOG.warn("Unexpected value for var1 '{}'", Byte.valueOf(var1));
        }
        byte var2 = payload[3];
        if (var1 != 1) {
            LOG.warn("Unexpected value for var2 '{}'", Byte.valueOf(var2));
        }
        getSupport().evaluateGBDeviceEvent(new GBDeviceEventUpdatePreferences(PREF_VERSION, Integer.valueOf(version)));
        LOG.info("Alexa version={}, var1={}, var2={}", Integer.valueOf(version), Byte.valueOf(var1), Byte.valueOf(var2));
    }

    private void handleStart(byte[] payload) {
        byte var1 = payload[1];
        byte var2 = payload[2];
        byte var3 = payload[3];
        byte var4 = payload[4];
        String params = StringUtils.untilNullTerminator(payload, 5);
        LOG.info("Alexa starting: var1={}, var2={}, var3={}, var4={}, params={}", Byte.valueOf(var1), Byte.valueOf(var2), Byte.valueOf(var3), Byte.valueOf(var4), params);
        this.handler.postDelayed(new Runnable() { // from class: id.icapps.savera.service.devices.huami.zeppos.services.ZeppOsAlexaService$$ExternalSyntheticLambda0
            @Override // java.lang.Runnable
            public final void run() {
                ZeppOsAlexaService.this.sendStartAck();
            }
        }, 700L);
    }

    private void handleEnd(byte[] payload) {
        this.voiceBuffer.reset();
    }

    private void handleVoiceData(byte[] payload) {
        LOG.info("Got {} bytes of voice data", Integer.valueOf(payload.length));
    }

    private void handleLanguagesResponse(byte[] payload) {
        String currentLanguage = StringUtils.untilNullTerminator(payload, 2);
        int pos = currentLanguage.length() + 2 + 1;
        int pos2 = pos + 1;
        int numLanguages = payload[pos] & 255;
        List<String> allLanguages = new ArrayList<>();
        for (int i = 0; i < numLanguages; i++) {
            String language = StringUtils.untilNullTerminator(payload, pos2);
            allLanguages.add(language);
            pos2 = language.length() + pos2 + 1;
        }
        LOG.info("Got alexa language = {}, supported languages = {}", currentLanguage, allLanguages);
        GBDeviceEventUpdatePreferences evt = new GBDeviceEventUpdatePreferences().withPreference(DeviceSettingsPreferenceConst.PREF_VOICE_SERVICE_LANGUAGE, currentLanguage.replace("-", "_")).withPreference(DeviceSettingsUtils.getPrefPossibleValuesKey(DeviceSettingsPreferenceConst.PREF_VOICE_SERVICE_LANGUAGE), TextUtils.join(",", allLanguages).replace("-", "_"));
        getSupport().evaluateGBDeviceEvent(evt);
    }

    public static boolean isSupported(Prefs devicePrefs) {
        return devicePrefs.getInt(PREF_VERSION, 0) == 3;
    }
}
