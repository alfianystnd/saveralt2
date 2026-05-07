package id.icapps.savera.service.devices.huami.zeppos.services;

import id.icapps.savera.activities.devicesettings.DeviceSettingsPreferenceConst;
import id.icapps.savera.activities.devicesettings.DeviceSettingsUtils;
import id.icapps.savera.deviceevents.GBDeviceEventUpdatePreferences;
import id.icapps.savera.devices.miband.MiBandConst;
import id.icapps.savera.model.DeviceService;
import id.icapps.savera.service.btle.TransactionBuilder;
import id.icapps.savera.service.devices.huami.zeppos.AbstractZeppOsService;
import id.icapps.savera.service.devices.huami.zeppos.ZeppOsSupport;
import id.icapps.savera.util.MapUtils;
import id.icapps.savera.util.Prefs;
import id.icapps.savera.util.StringUtils;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes9.dex */
public class ZeppOsMorningUpdatesService extends AbstractZeppOsService {
    private static final byte CMD_CATEGORIES_REQUEST = 5;
    private static final byte CMD_CATEGORIES_RESPONSE = 6;
    private static final byte CMD_CATEGORIES_SET = 9;
    private static final byte CMD_CATEGORIES_SET_ACK = 10;
    private static final byte CMD_ENABLED_GET = 3;
    private static final byte CMD_ENABLED_RET = 4;
    private static final byte CMD_ENABLED_SET = 7;
    private static final byte CMD_ENABLED_SET_ACK = 8;
    private static final short ENDPOINT = 63;
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) ZeppOsMorningUpdatesService.class);
    private static final Map<Byte, String> MORNING_UPDATES_MAP = new HashMap<Byte, String>() { // from class: id.icapps.savera.service.devices.huami.zeppos.services.ZeppOsMorningUpdatesService.1
        {
            put((byte) 2, DeviceService.EXTRA_WEATHER);
            put((byte) 3, MiBandConst.PREF_MI2_DISPLAY_ITEM_BATTERY);
            put((byte) 4, "sleep");
            put((byte) 6, "event");
            put((byte) 7, "pai");
            put((byte) 8, "yesterdays_activity");
            put((byte) 9, "zepp_coach");
            put((byte) 10, "cycle_tracking");
        }
    };

    public ZeppOsMorningUpdatesService(ZeppOsSupport support) {
        super(support, false);
    }

    @Override // id.icapps.savera.service.devices.huami.zeppos.AbstractZeppOsService
    public short getEndpoint() {
        return ENDPOINT;
    }

    @Override // id.icapps.savera.service.devices.huami.zeppos.AbstractZeppOsService
    public void handlePayload(byte[] payload) {
        switch (payload[0]) {
            case 4:
                if (payload[1] != 1) {
                    LOG.warn("Unexpected morning updates enabled byte {}", Byte.valueOf(payload[1]));
                    return;
                }
                Boolean enabled = booleanFromByte(payload[2]);
                if (enabled == null) {
                    LOG.error("Unexpected morning updates enabled byte");
                    return;
                }
                GBDeviceEventUpdatePreferences gbDeviceEventUpdatePreferences = new GBDeviceEventUpdatePreferences().withPreference(DeviceSettingsUtils.getPrefKnownConfig(DeviceSettingsPreferenceConst.MORNING_UPDATES_ENABLED), true).withPreference(DeviceSettingsPreferenceConst.MORNING_UPDATES_ENABLED, enabled);
                getSupport().evaluateGBDeviceEvent(gbDeviceEventUpdatePreferences);
                LOG.info("Morning updates enabled = {}", enabled);
                return;
            case 5:
            case 7:
            case 9:
            default:
                LOG.warn("Unexpected morning updates byte {}", String.format("0x%02x", Byte.valueOf(payload[0])));
                return;
            case 6:
                LOG.info("Got morning update items from watch");
                decodeAndUpdateCategories(payload);
                return;
            case 8:
                LOG.info("Morning updates enabled set ack ACK, status = {}", Byte.valueOf(payload[1]));
                return;
            case 10:
                LOG.info("Morning updates categories set ack ACK, status = {}", Byte.valueOf(payload[1]));
                return;
        }
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    @Override // id.icapps.savera.service.devices.huami.zeppos.AbstractZeppOsService
    public boolean onSendConfiguration(String config, Prefs prefs) {
        char c;
        switch (config.hashCode()) {
            case -1584255407:
                if (config.equals(DeviceSettingsPreferenceConst.MORNING_UPDATES_ENABLED)) {
                    c = 0;
                    break;
                }
                c = 65535;
                break;
            case 245696780:
                if (config.equals(DeviceSettingsPreferenceConst.MORNING_UPDATES_CATEGORIES_SORTABLE)) {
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
                boolean morningUpdatesEnabled = prefs.getBoolean(config, false);
                LOG.info("Setting morning updates enabled = {}", Boolean.valueOf(morningUpdatesEnabled));
                setEnabled(morningUpdatesEnabled);
                return true;
            case 1:
                List<String> categories = new ArrayList<>(prefs.getList(config, Collections.emptyList()));
                List<String> allCategories = new ArrayList<>(prefs.getList(DeviceSettingsUtils.getPrefPossibleValuesKey(config), Collections.emptyList()));
                LOG.info("Setting morning updates categories = {}", categories);
                setCategories(categories, allCategories);
                return true;
            default:
                return false;
        }
    }

    @Override // id.icapps.savera.service.devices.huami.zeppos.AbstractZeppOsService
    public void initialize(TransactionBuilder builder) {
        getEnabled(builder);
        getCategories(builder);
    }

    public void getEnabled(TransactionBuilder builder) {
        write(builder, (byte) 3);
    }

    public void setEnabled(boolean enabled) {
        write("set morning updates enabled", new byte[]{7, bool(enabled)});
    }

    public void getCategories(TransactionBuilder builder) {
        write(builder, (byte) 5);
    }

    public void setCategories(List<String> categories, List<String> allCategories) {
        byte id2;
        List<String> categoriesSorted = new ArrayList<>(categories);
        for (String category : allCategories) {
            if (!categories.contains(category)) {
                categoriesSorted.add(category);
            }
        }
        Map<String, Byte> idMap = MapUtils.reverse(MORNING_UPDATES_MAP);
        ByteBuffer buf = ByteBuffer.allocate((categoriesSorted.size() * 3) + 2).order(ByteOrder.LITTLE_ENDIAN);
        buf.put((byte) 9);
        buf.put((byte) categoriesSorted.size());
        for (String category2 : categoriesSorted) {
            if (idMap.containsKey(category2)) {
                id2 = idMap.get(category2).byteValue();
            } else {
                Matcher matcher = Pattern.compile("^0[xX]([0-9a-fA-F]{1,2})$").matcher(category2);
                if (matcher.find()) {
                    id2 = (byte) Integer.parseInt(matcher.group(1), 16);
                } else {
                    LOG.warn("Unknown category {}, and failed to parse as hex, not setting", category2);
                    return;
                }
            }
            buf.put(id2);
            buf.put((byte) 0);
            buf.put(bool(categories.contains(category2)));
        }
        write("set morning updates categories", buf.array());
    }

    private void decodeAndUpdateCategories(byte[] payload) {
        String itemName;
        if (payload[1] != 1) {
            LOG.warn("Unexpected morning update items byte {}", Byte.valueOf(payload[1]));
            return;
        }
        int numCategories = payload[2];
        int expectedLength = (numCategories * 3) + 3;
        if (payload.length != expectedLength) {
            LOG.warn("Unexpected morning updates categories payload size {}, expected {}", Integer.valueOf(payload.length), Integer.valueOf(expectedLength));
            return;
        }
        List<String> enabledCategories = new ArrayList<>(numCategories);
        List<String> allCategories = new ArrayList<>(numCategories);
        for (int i = 3; i < expectedLength; i += 3) {
            if (!MORNING_UPDATES_MAP.containsKey(Byte.valueOf(payload[i]))) {
                itemName = String.format("0x%x", Byte.valueOf(payload[i]));
            } else {
                itemName = MORNING_UPDATES_MAP.get(Byte.valueOf(payload[i]));
            }
            allCategories.add(itemName);
            Boolean itemEnabled = booleanFromByte(payload[i + 2]);
            if (itemEnabled == null) {
                LOG.warn("Unexpected enabled byte {} for item at i={}", Byte.valueOf(payload[i + 2]), Integer.valueOf(i));
            } else if (itemEnabled.booleanValue()) {
                enabledCategories.add(itemName);
            }
        }
        String allCategoriesPrefKey = DeviceSettingsUtils.getPrefPossibleValuesKey(DeviceSettingsPreferenceConst.MORNING_UPDATES_CATEGORIES_SORTABLE);
        String allCategoriesPrefValue = StringUtils.join(",", (String[]) allCategories.toArray(new String[0])).toString();
        String prefValue = StringUtils.join(",", (String[]) enabledCategories.toArray(new String[0])).toString();
        GBDeviceEventUpdatePreferences eventUpdatePreferences = new GBDeviceEventUpdatePreferences().withPreference(DeviceSettingsUtils.getPrefKnownConfig(DeviceSettingsPreferenceConst.MORNING_UPDATES_CATEGORIES_SORTABLE), true).withPreference(allCategoriesPrefKey, allCategoriesPrefValue).withPreference(DeviceSettingsPreferenceConst.MORNING_UPDATES_CATEGORIES_SORTABLE, prefValue);
        getSupport().evaluateGBDeviceEvent(eventUpdatePreferences);
    }
}
