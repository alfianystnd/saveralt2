package id.icapps.savera.service.devices.huami.zeppos.services;

import android.content.Context;
import android.text.TextUtils;
import id.icapps.savera.C1661R;
import id.icapps.savera.activities.devicesettings.DeviceSettingsPreferenceConst;
import id.icapps.savera.activities.devicesettings.DeviceSettingsUtils;
import id.icapps.savera.deviceevents.GBDeviceEventUpdatePreferences;
import id.icapps.savera.impl.GBDeviceApp;
import id.icapps.savera.service.btle.BLETypeConversions;
import id.icapps.savera.service.btle.TransactionBuilder;
import id.icapps.savera.service.devices.huami.zeppos.AbstractZeppOsService;
import id.icapps.savera.service.devices.huami.zeppos.ZeppOsSupport;
import id.icapps.savera.util.Prefs;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes9.dex */
public class ZeppOsWatchfaceService extends AbstractZeppOsService {
    public static final byte CMD_CURRENT_GET = 9;
    public static final byte CMD_CURRENT_RET = 10;
    public static final byte CMD_LIST_GET = 5;
    public static final byte CMD_LIST_RET = 6;
    public static final byte CMD_SET = 7;
    public static final byte CMD_SET_ACK = 8;
    public static final byte CMD_WATCHFACE_CHANGED = -1;
    private static final short ENDPOINT = 35;
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) ZeppOsWatchfaceService.class);
    final List<GBDeviceApp> watchfaces;

    /* loaded from: classes9.dex */
    public enum Watchface {
        RED_FANTASY(11576, C1661R.string.zepp_os_watchface_red_fantasy),
        MULTIPLE_DATA(11536, C1661R.string.zepp_os_watchface_multiple_data),
        RUSH(11575, C1661R.string.zepp_os_watchface_rush),
        MINIMALIST(11534, C1661R.string.zepp_os_watchface_minimalist),
        SIMPLICITY_DATA(11528, C1661R.string.zepp_os_watchface_simplicity_data),
        VIBRANT(11529, C1661R.string.zepp_os_watchface_vibrant),
        BUSINESS_STYLE(11533, C1661R.string.zepp_os_watchface_business_style),
        EMERALD_MOONLIGHT(11530, C1661R.string.zepp_os_watchface_emerald_moonlight),
        ROTATING_EARTH(11535, C1661R.string.zepp_os_watchface_rotating_earth),
        SUPERPOSITION(11532, C1661R.string.zepp_os_watchface_superposition),
        VAST_SKY(11702, C1661R.string.zepp_os_watchface_vast_sky),
        LIGHTNING_FLASH(11703, C1661R.string.zepp_os_watchface_lightning_flash),
        FREE_COMBINATION(11705, C1661R.string.zepp_os_watchface_free_combination),
        PURE_WHITE(11706, C1661R.string.zepp_os_watchface_pure_white),
        GUIDER(11707, C1661R.string.zepp_os_watchface_guider),
        CITY_OF_SPEED(11708, C1661R.string.zepp_os_watchface_city_of_speed),
        STARRY_SKY(11709, C1661R.string.zepp_os_watchface_starry_sky),
        THE_ULTIMA(11710, C1661R.string.zepp_os_watchface_the_ultima);

        private final int code;
        private final int nameResId;

        Watchface(int code, int nameResId) {
            this.code = code;
            this.nameResId = nameResId;
        }

        public int getCode() {
            return this.code;
        }

        public String getName(Context context) {
            return context.getString(this.nameResId);
        }

        public static Watchface fromCode(int code) {
            for (Watchface watchface : values()) {
                if (watchface.getCode() == code) {
                    return watchface;
                }
            }
            return null;
        }
    }

    public ZeppOsWatchfaceService(ZeppOsSupport support) {
        super(support, true);
        this.watchfaces = new ArrayList();
    }

    @Override // id.icapps.savera.service.devices.huami.zeppos.AbstractZeppOsService
    public short getEndpoint() {
        return ENDPOINT;
    }

    @Override // id.icapps.savera.service.devices.huami.zeppos.AbstractZeppOsService
    public void handlePayload(byte[] payload) {
        switch (payload[0]) {
            case -1:
                LOG.info("Watchface changed");
                requestCurrentWatchface();
                return;
            case 6:
                LOG.info("Got watchface list, status = {}", Byte.valueOf(payload[1]));
                if (payload[1] != 1) {
                    LOG.warn("Unexpected status byte {}", Byte.valueOf(payload[1]));
                    return;
                } else {
                    parseWatchfaceList(payload);
                    return;
                }
            case 8:
                LOG.info("Got watchface set ack, status = {}", Byte.valueOf(payload[1]));
                return;
            case 10:
                int watchface = BLETypeConversions.toUint32(payload, 1);
                String watchfaceHex = String.format(Locale.ROOT, "0x%08X", Integer.valueOf(watchface));
                LOG.info("Got current watchface = {}", watchfaceHex);
                getSupport().evaluateGBDeviceEvent(new GBDeviceEventUpdatePreferences(DeviceSettingsPreferenceConst.PREF_WATCHFACE, watchfaceHex));
                return;
            default:
                LOG.warn("Unexpected watchface byte {}", String.format("0x%02x", Byte.valueOf(payload[0])));
                return;
        }
    }

    @Override // id.icapps.savera.service.devices.huami.zeppos.AbstractZeppOsService
    public boolean onSendConfiguration(String config, Prefs prefs) {
        char c;
        switch (config.hashCode()) {
            case -280126548:
                if (config.equals(DeviceSettingsPreferenceConst.PREF_WATCHFACE)) {
                    c = 0;
                    break;
                }
            default:
                c = 65535;
                break;
        }
        switch (c) {
            case 0:
                String watchface = prefs.getString(DeviceSettingsPreferenceConst.PREF_WATCHFACE, null);
                LOG.info("Setting watchface to {}", watchface);
                setWatchface(watchface);
                return true;
            default:
                return false;
        }
    }

    @Override // id.icapps.savera.service.devices.huami.zeppos.AbstractZeppOsService
    public void initialize(TransactionBuilder builder) {
        requestWatchfaces(builder);
        requestCurrentWatchface(builder);
    }

    public List<GBDeviceApp> getWatchfaces() {
        return this.watchfaces;
    }

    public void requestWatchfaces(TransactionBuilder builder) {
        write(builder, (byte) 5);
    }

    public void requestCurrentWatchface() {
        try {
            TransactionBuilder builder = new TransactionBuilder("request current watchface");
            requestCurrentWatchface(builder);
            builder.queue(getSupport().getQueue());
        } catch (Exception e) {
            LOG.error("Failed to request current watchface", (Throwable) e);
        }
    }

    public void requestCurrentWatchface(TransactionBuilder builder) {
        write(builder, (byte) 9);
    }

    private void parseWatchfaceList(byte[] payload) {
        String watchfaceName;
        this.watchfaces.clear();
        ByteBuffer buf = ByteBuffer.wrap(payload).order(ByteOrder.LITTLE_ENDIAN);
        buf.get();
        buf.get();
        int numWatchfaces = buf.get() & 255;
        List<String> watchfacePrefValues = new ArrayList<>();
        for (int i = 0; i < numWatchfaces; i++) {
            int watchfaceCode = buf.getInt();
            Watchface watchface = Watchface.fromCode(watchfaceCode);
            if (watchface != null) {
                watchfaceName = watchface.getName(getContext());
                watchfacePrefValues.add(watchface.name().toLowerCase(Locale.ROOT));
            } else {
                watchfaceName = "";
                String watchfaceHex = String.format(Locale.ROOT, "0x%08X", Integer.valueOf(watchfaceCode));
                watchfacePrefValues.add(watchfaceHex);
                LOG.warn("Unknown watchface code {}", watchfaceHex);
            }
            this.watchfaces.add(new GBDeviceApp(UUID.fromString(String.format("%08x-0000-0000-0000-000000000000", Integer.valueOf(watchfaceCode))), watchfaceName, "", "", GBDeviceApp.Type.WATCHFACE));
        }
        GBDeviceEventUpdatePreferences evt = new GBDeviceEventUpdatePreferences().withPreference(DeviceSettingsUtils.getPrefPossibleValuesKey(DeviceSettingsPreferenceConst.PREF_WATCHFACE), TextUtils.join(",", watchfacePrefValues));
        getSupport().evaluateGBDeviceEvent(evt);
    }

    public void setWatchface(UUID uuid) {
        setWatchface(Integer.parseInt(uuid.toString().split("-")[0], 16));
    }

    public void setWatchface(String watchfacePrefValue) {
        int watchfaceInt;
        if (watchfacePrefValue == null) {
            LOG.warn("watchface is null");
            return;
        }
        try {
            Watchface watchfaceEnum = Watchface.valueOf(watchfacePrefValue.toUpperCase(Locale.ROOT));
            watchfaceInt = watchfaceEnum.getCode();
        } catch (IllegalArgumentException e) {
            Matcher matcher = Pattern.compile("^0[xX]([0-9a-fA-F]+)$").matcher(watchfacePrefValue);
            if (!matcher.find()) {
                LOG.warn("Failed to parse watchface '{}' as hex", watchfacePrefValue);
                return;
            }
            watchfaceInt = Integer.parseInt(matcher.group(1), 16);
        }
        setWatchface(watchfaceInt);
    }

    public void setWatchface(int watchfaceId) {
        ByteBuffer buf = ByteBuffer.allocate(5).order(ByteOrder.LITTLE_ENDIAN);
        buf.put((byte) 7);
        buf.putInt(watchfaceId);
        write("set watchface", buf.array());
    }
}
