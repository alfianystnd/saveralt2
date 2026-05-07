package id.icapps.savera.service.devices.huami.zeppos.services;

import android.text.TextUtils;
import id.icapps.savera.activities.devicesettings.DeviceSettingsPreferenceConst;
import id.icapps.savera.activities.devicesettings.DeviceSettingsUtils;
import id.icapps.savera.deviceevents.GBDeviceEventUpdatePreferences;
import id.icapps.savera.devices.miband.MiBandConst;
import id.icapps.savera.service.btle.TransactionBuilder;
import id.icapps.savera.service.devices.huami.zeppos.AbstractZeppOsService;
import id.icapps.savera.service.devices.huami.zeppos.ZeppOsSupport;
import id.icapps.savera.util.Prefs;
import id.icapps.savera.util.StringUtils;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes9.dex */
public class ZeppOsShortcutCardsService extends AbstractZeppOsService {
    public static final byte CMD_CAPABILITIES_REQUEST = 1;
    public static final byte CMD_CAPABILITIES_RESPONSE = 2;
    public static final byte CMD_ENABLED_SET = 9;
    public static final byte CMD_ENABLED_SET_ACK = 10;
    public static final byte CMD_LIST_GET = 7;
    public static final byte CMD_LIST_RET = 8;
    private static final short ENDPOINT = 9;
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) ZeppOsShortcutCardsService.class);
    public static final String PREF_VERSION = "zepp_os_shortcut_cards_version";
    private int maxCards;
    private int version;

    /* loaded from: classes9.dex */
    public enum ShortcutCard {
        WEATHER("2", MiBandConst.MI_1),
        AQI("2", "2"),
        FORECAST("2", "3"),
        PAI("3", MiBandConst.MI_1),
        ALARM("4", MiBandConst.MI_1),
        SLEEP("5", MiBandConst.MI_1),
        HEARTRATE("6", MiBandConst.MI_1),
        ACTIVITY("7", MiBandConst.MI_1),
        SPO2("8", MiBandConst.MI_1),
        PHONE("9", MiBandConst.MI_1),
        EVENTS("10", MiBandConst.MI_1),
        STRESS("11", MiBandConst.MI_1),
        THERMOMETER("12", MiBandConst.MI_1),
        WORLDCLOCK("13", MiBandConst.MI_1),
        TODO("17", MiBandConst.MI_1),
        COUNTDOWN("18", MiBandConst.MI_1),
        LAST_WORKOUT("19", MiBandConst.MI_1),
        TOTAL_WORKOUT("19", "2"),
        WORKOUT_STATUS("19", "3"),
        VO2_MAX("19", "4"),
        MUSIC("20", MiBandConst.MI_1),
        CYCLE_TRACKING("21", MiBandConst.MI_1),
        ONE_TAP_MEASURING("22", MiBandConst.MI_1),
        BREATHING("24", MiBandConst.MI_1),
        STOPWATCH("25", MiBandConst.MI_1),
        ZEPP_COACH("27", MiBandConst.MI_1),
        RECOMMENDATION("28", MiBandConst.MI_1),
        BODY_COMPOSITION("33", MiBandConst.MI_1),
        READINESS("34", MiBandConst.MI_1),
        ALEXA("35", MiBandConst.MI_1),
        ZEPP_PAY("37", MiBandConst.MI_1),
        CALORIES("38", MiBandConst.MI_1),
        HRV("1047865", MiBandConst.MI_1);

        private final String appNum;
        private final String cardNum;

        ShortcutCard(String appNum, String cardNum) {
            this.appNum = appNum;
            this.cardNum = cardNum;
        }

        public String getAppNum() {
            return this.appNum;
        }

        public String getCardNum() {
            return this.cardNum;
        }

        public static ShortcutCard fromCodes(String appNum, String cardNum) {
            for (ShortcutCard value : values()) {
                if (value.getAppNum().equals(appNum) && value.getCardNum().equals(cardNum)) {
                    return value;
                }
            }
            return null;
        }
    }

    public ZeppOsShortcutCardsService(ZeppOsSupport support) {
        super(support, true);
        this.version = 0;
        this.maxCards = 0;
    }

    @Override // id.icapps.savera.service.devices.huami.zeppos.AbstractZeppOsService
    public short getEndpoint() {
        return (short) 9;
    }

    @Override // id.icapps.savera.service.devices.huami.zeppos.AbstractZeppOsService
    public void handlePayload(byte[] payload) {
        switch (payload[0]) {
            case 2:
                this.version = payload[1];
                getSupport().evaluateGBDeviceEvent(new GBDeviceEventUpdatePreferences(PREF_VERSION, Integer.valueOf(this.version)));
                if (this.version != 3 && this.version != 4) {
                    LOG.warn("Unsupported shortcut cards service version {}", Integer.valueOf(this.version));
                    return;
                } else {
                    this.maxCards = payload[2] & 255;
                    LOG.info("Shortcut cards version={}, maxCards={}", Integer.valueOf(this.version), Integer.valueOf(this.maxCards));
                    return;
                }
            case 8:
                LOG.info("Got shortcut cards list");
                parseShortcutCards(payload);
                return;
            case 10:
                LOG.info("Got enabled shortcut cards ack, status = {}", Byte.valueOf(payload[1]));
                return;
            default:
                LOG.warn("Unexpected shortcut cards byte {}", String.format("0x%02x", Byte.valueOf(payload[0])));
                return;
        }
    }

    @Override // id.icapps.savera.service.devices.huami.zeppos.AbstractZeppOsService
    public boolean onSendConfiguration(String config, Prefs prefs) {
        char c;
        switch (config.hashCode()) {
            case -1390923155:
                if (config.equals(DeviceSettingsPreferenceConst.SHORTCUT_CARDS_SORTABLE)) {
                    c = 0;
                    break;
                }
            default:
                c = 65535;
                break;
        }
        switch (c) {
            case 0:
                List<String> shortcutCards = prefs.getList(DeviceSettingsPreferenceConst.SHORTCUT_CARDS_SORTABLE, Collections.emptyList());
                LOG.info("Setting shortcut cards to {}", shortcutCards);
                setShortcutCards(shortcutCards);
                return true;
            default:
                return false;
        }
    }

    @Override // id.icapps.savera.service.devices.huami.zeppos.AbstractZeppOsService
    public void initialize(TransactionBuilder builder) {
        requestCapabilities(builder);
        requestShortcutCards(builder);
    }

    public void requestCapabilities(TransactionBuilder builder) {
        write(builder, (byte) 1);
    }

    public void requestShortcutCards(TransactionBuilder builder) {
        write(builder, (byte) 7);
    }

    public void parseShortcutCards(byte[] payload) {
        String cardPrefValue;
        ByteBuffer buf = ByteBuffer.wrap(payload).order(ByteOrder.LITTLE_ENDIAN);
        buf.get();
        int numCards = buf.get() & 255;
        List<String> allCards = new ArrayList<>();
        List<String> enabledCards = new ArrayList<>();
        for (int i = 0; i < numCards; i++) {
            String appNum = StringUtils.untilNullTerminator(buf);
            String cardNum = StringUtils.untilNullTerminator(buf);
            boolean enabled = buf.get() == 1;
            StringUtils.untilNullTerminator(buf);
            ShortcutCard card = ShortcutCard.fromCodes(appNum, cardNum);
            if (card != null) {
                cardPrefValue = card.name().toLowerCase(Locale.ROOT);
            } else {
                LOG.warn("Unknown shortcut card [{}, {}]", appNum, cardNum);
                cardPrefValue = appNum + "/" + cardNum;
            }
            allCards.add(cardPrefValue);
            if (enabled) {
                enabledCards.add(cardPrefValue);
            }
        }
        GBDeviceEventUpdatePreferences evt = new GBDeviceEventUpdatePreferences().withPreference(DeviceSettingsPreferenceConst.SHORTCUT_CARDS_SORTABLE, TextUtils.join(",", enabledCards)).withPreference(DeviceSettingsUtils.getPrefPossibleValuesKey(DeviceSettingsPreferenceConst.SHORTCUT_CARDS_SORTABLE), TextUtils.join(",", allCards));
        getSupport().evaluateGBDeviceEvent(evt);
    }

    public void setShortcutCards(List<String> cardsPrefValue) {
        String appNum;
        String cardNum;
        if (this.maxCards == 0) {
            LOG.warn("maxCards == 0, refusing");
            return;
        }
        List<String> cards = new ArrayList<>(cardsPrefValue);
        if (cards.size() > this.maxCards) {
            LOG.warn("Number of cards {} > maxCards {}, truncating", Integer.valueOf(cards.size()), Integer.valueOf(this.maxCards));
            cards.subList(this.maxCards, cards.size()).clear();
        }
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        baos.write(9);
        baos.write(cards.size());
        for (String cardPrefValue : cards) {
            try {
                ShortcutCard card = ShortcutCard.valueOf(cardPrefValue.toUpperCase(Locale.ROOT));
                appNum = card.getAppNum();
                cardNum = card.getCardNum();
            } catch (IllegalArgumentException e) {
                Matcher matcher = Pattern.compile("^([0-9a-fA-F]+)/([0-9a-fA-F]+)$").matcher(cardPrefValue);
                if (matcher.find()) {
                    String appNum2 = matcher.group(1);
                    String group = matcher.group(2);
                    appNum = appNum2;
                    cardNum = group;
                } else {
                    LOG.warn("Unexpected format for shortcut cards pref value {}", cardPrefValue);
                    return;
                }
            }
            try {
                baos.write(appNum.getBytes(StandardCharsets.UTF_8));
                baos.write(0);
                baos.write(cardNum.getBytes(StandardCharsets.UTF_8));
                baos.write(0);
                baos.write(1);
                baos.write(0);
            } catch (IOException e2) {
                throw new RuntimeException(e2);
            }
        }
        write("set enabled shortcut cards", baos.toByteArray());
    }

    public static boolean isSupported(Prefs devicePrefs) {
        int version = devicePrefs.getInt(PREF_VERSION, 0);
        return version == 3 || version == 4;
    }
}
