package id.icapps.savera.service.devices.huami.zeppos.services;

import de.cketti.library.changelog.ChangeLog;
import id.icapps.savera.activities.devicesettings.DeviceSettingsUtils;
import id.icapps.savera.deviceevents.GBDeviceEventUpdatePreferences;
import id.icapps.savera.devices.huami.HuamiConst;
import id.icapps.savera.service.btle.TransactionBuilder;
import id.icapps.savera.service.devices.huami.zeppos.AbstractZeppOsService;
import id.icapps.savera.service.devices.huami.zeppos.ZeppOsMenuType;
import id.icapps.savera.service.devices.huami.zeppos.ZeppOsSupport;
import id.icapps.savera.util.MapUtils;
import id.icapps.savera.util.Prefs;
import id.icapps.savera.util.StringUtils;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;
import org.json.JSONException;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import p010j$.util.Objects;

/* loaded from: classes9.dex */
public class ZeppOsDisplayItemsService extends AbstractZeppOsService {
    public static final byte CMD_CAPABILITIES_REQUEST = 1;
    public static final byte CMD_CAPABILITIES_RESPONSE = 2;
    public static final byte CMD_CREATE = 5;
    public static final byte CMD_CREATE_ACK = 6;
    public static final byte CMD_REQUEST = 3;
    public static final byte CMD_RESPONSE = 4;
    public static final byte DISPLAY_ITEMS_CONTROL_CENTER = 3;
    public static final byte DISPLAY_ITEMS_MENU = 1;
    public static final byte DISPLAY_ITEMS_SECTION_DISABLED = 3;
    public static final byte DISPLAY_ITEMS_SECTION_MAIN = 1;
    public static final byte DISPLAY_ITEMS_SECTION_MORE = 2;
    public static final byte DISPLAY_ITEMS_SHORTCUTS = 2;
    private static final short ENDPOINT = 38;
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) ZeppOsDisplayItemsService.class);

    public ZeppOsDisplayItemsService(ZeppOsSupport support) {
        super(support, true);
    }

    @Override // id.icapps.savera.service.devices.huami.zeppos.AbstractZeppOsService
    public short getEndpoint() {
        return ENDPOINT;
    }

    @Override // id.icapps.savera.service.devices.huami.zeppos.AbstractZeppOsService
    public void handlePayload(byte[] payload) {
        switch (payload[0]) {
            case 4:
                decodeAndUpdateDisplayItems(payload);
                return;
            case 5:
            default:
                LOG.warn("Unexpected display items payload byte {}", String.format("0x%02x", Byte.valueOf(payload[0])));
                return;
            case 6:
                LOG.info("Display items set ACK, type = {}, status = {}", Byte.valueOf(payload[1]), Byte.valueOf(payload[2]));
                return;
        }
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    @Override // id.icapps.savera.service.devices.huami.zeppos.AbstractZeppOsService
    public boolean onSendConfiguration(String config, Prefs prefs) {
        char c;
        byte menuType;
        switch (config.hashCode()) {
            case -2027574035:
                if (config.equals(HuamiConst.PREF_SHORTCUTS)) {
                    c = 2;
                    break;
                }
                c = 65535;
                break;
            case -1695397110:
                if (config.equals(HuamiConst.PREF_SHORTCUTS_SORTABLE)) {
                    c = 3;
                    break;
                }
                c = 65535;
                break;
            case -1475982845:
                if (config.equals(HuamiConst.PREF_DISPLAY_ITEMS)) {
                    c = 0;
                    break;
                }
                c = 65535;
                break;
            case -1229823552:
                if (config.equals(HuamiConst.PREF_CONTROL_CENTER_SORTABLE)) {
                    c = 4;
                    break;
                }
                c = 65535;
                break;
            case 2126644916:
                if (config.equals(HuamiConst.PREF_DISPLAY_ITEMS_SORTABLE)) {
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
            case 1:
                menuType = 1;
                break;
            case 2:
            case 3:
                menuType = 2;
                break;
            case 4:
                menuType = 3;
                break;
            default:
                return false;
        }
        setDisplayItems(menuType, new ArrayList(prefs.getList(DeviceSettingsUtils.getPrefPossibleValuesKey(config), Collections.emptyList())), new ArrayList(prefs.getList(config, Collections.emptyList())), FlagsMap.fromPrefValue(prefs.getString(config + "_flags", "{}")));
        return true;
    }

    @Override // id.icapps.savera.service.devices.huami.zeppos.AbstractZeppOsService
    public void initialize(TransactionBuilder builder) {
        requestItems(builder, (byte) 1);
        requestItems(builder, (byte) 2);
        if (getCoordinator().supportsControlCenter()) {
            requestItems(builder, (byte) 3);
        }
    }

    public void requestItems(TransactionBuilder builder, byte type) {
        LOG.info("Requesting display items type={}", Byte.valueOf(type));
        write(builder, new byte[]{3, type});
    }

    private void decodeAndUpdateDisplayItems(byte[] payloadd) {
        String prefKey;
        Map<String, String> idMap;
        boolean menuHasMoreSection;
        int type;
        String allScreensPrefKey;
        ByteBuffer buf;
        int numberScreens;
        ByteBuffer buf2 = ByteBuffer.wrap(payloadd).order(ByteOrder.LITTLE_ENDIAN);
        buf2.get();
        int type2 = buf2.get();
        int numberScreens2 = buf2.getShort();
        LOG.info("Got {} display items of type {}", Integer.valueOf(numberScreens2), Integer.valueOf(type2));
        switch (type2) {
            case 1:
                prefKey = HuamiConst.PREF_DISPLAY_ITEMS_SORTABLE;
                idMap = ZeppOsMenuType.displayItemNameLookup;
                break;
            case 2:
                prefKey = HuamiConst.PREF_SHORTCUTS_SORTABLE;
                idMap = ZeppOsMenuType.shortcutsNameLookup;
                break;
            case 3:
                prefKey = HuamiConst.PREF_CONTROL_CENTER_SORTABLE;
                idMap = ZeppOsMenuType.controlCenterNameLookup;
                break;
            default:
                LOG.error("Unknown display items type {}", String.format("0x%x", Integer.valueOf(type2)));
                return;
        }
        String allScreensPrefKey2 = DeviceSettingsUtils.getPrefPossibleValuesKey(prefKey);
        if (type2 == 1) {
            menuHasMoreSection = getCoordinator().mainMenuHasMoreSection();
        } else {
            menuHasMoreSection = false;
        }
        String[] mainScreensArr = new String[numberScreens2];
        String[] moreScreensArr = new String[numberScreens2];
        List<String> allScreens = new LinkedList<>();
        FlagsMap flagsMap = new FlagsMap();
        if (menuHasMoreSection) {
            allScreens.add("more");
        }
        int i = 0;
        while (i < numberScreens2) {
            String screenId = StringUtils.untilNullTerminator(buf2);
            String screenNameOrId = idMap.containsKey(screenId) ? idMap.get(screenId) : screenId;
            allScreens.add(screenNameOrId);
            int screenSectionVal = buf2.get();
            int screenPosition = buf2.get();
            Map<String, String> idMap2 = idMap;
            int flags = buf2.get();
            if (flags == 0) {
                type = type2;
                allScreensPrefKey = allScreensPrefKey2;
            } else {
                type = type2;
                allScreensPrefKey = allScreensPrefKey2;
                Flags flagsObj = new Flags();
                flagsObj.value = flags;
                if ((flags & 2) != 0 || (flags & 4) != 0) {
                    flagsObj.version = StringUtils.untilNullTerminator(buf2);
                    if ((flags & 2) != 0 && (flags & 4) != 0) {
                        flagsObj.unk = StringUtils.untilNullTerminator(buf2);
                    }
                }
                flagsMap.put(screenId, flagsObj);
            }
            if (screenPosition >= numberScreens2) {
                buf = buf2;
                LOG.warn("Invalid screen position {}, ignoring", Integer.valueOf(screenPosition));
                numberScreens = numberScreens2;
            } else {
                buf = buf2;
                switch (screenSectionVal) {
                    case 1:
                        if (mainScreensArr[screenPosition] != null) {
                            LOG.warn("Duplicate position {} for main section", Integer.valueOf(screenPosition));
                        }
                        mainScreensArr[screenPosition] = screenNameOrId;
                        numberScreens = numberScreens2;
                        break;
                    case 2:
                        if (moreScreensArr[screenPosition] != null) {
                            LOG.warn("Duplicate position {} for more section", Integer.valueOf(screenPosition));
                        }
                        moreScreensArr[screenPosition] = screenNameOrId;
                        numberScreens = numberScreens2;
                        break;
                    case 3:
                        numberScreens = numberScreens2;
                        break;
                    default:
                        numberScreens = numberScreens2;
                        LOG.warn("Unknown screen section {}, ignoring", String.format("0x%02x", Integer.valueOf(screenSectionVal)));
                        break;
                }
            }
            i++;
            idMap = idMap2;
            type2 = type;
            allScreensPrefKey2 = allScreensPrefKey;
            buf2 = buf;
            numberScreens2 = numberScreens;
        }
        String allScreensPrefKey3 = allScreensPrefKey2;
        List<String> screens = new ArrayList<>(Arrays.asList(mainScreensArr));
        if (menuHasMoreSection) {
            screens.add("more");
            screens.addAll(Arrays.asList(moreScreensArr));
        }
        screens.removeAll(Collections.singleton(null));
        String allScreensPrefValue = StringUtils.join(",", (String[]) allScreens.toArray(new String[0])).toString();
        String prefValue = StringUtils.join(",", (String[]) screens.toArray(new String[0])).toString();
        GBDeviceEventUpdatePreferences eventUpdatePreferences = new GBDeviceEventUpdatePreferences().withPreference(prefKey + "_flags", flagsMap.toPrefValue()).withPreference(allScreensPrefKey3, allScreensPrefValue).withPreference(prefKey, prefValue);
        evaluateGBDeviceEvent(eventUpdatePreferences);
    }

    private void setDisplayItems(byte menuType, List<String> allSettings, List<String> enabledList, FlagsMap flags) {
        try {
            TransactionBuilder builder = new TransactionBuilder("set display items type " + ((int) menuType));
            setDisplayItems(builder, menuType, allSettings, enabledList, flags);
            builder.queue(getSupport().getQueue());
        } catch (Exception e) {
            LOG.error("Failed to set display items", (Throwable) e);
        }
    }

    private void setDisplayItems(TransactionBuilder builder, byte menuType, List<String> allSettings, List<String> enabledList, FlagsMap flagsMap) {
        boolean hasMoreSection;
        Map<String, String> idMap;
        String str;
        byte pos;
        List<String> enabledList2;
        byte sectionKey;
        List<String> enabledList3 = enabledList;
        boolean isMainMenu = menuType == 1;
        boolean isShortcuts = menuType == 2;
        switch (menuType) {
            case 1:
                LOG.info("Setting menu items");
                hasMoreSection = getCoordinator().mainMenuHasMoreSection();
                idMap = MapUtils.reverse(ZeppOsMenuType.displayItemNameLookup);
                break;
            case 2:
                LOG.info("Setting shortcuts");
                hasMoreSection = false;
                idMap = MapUtils.reverse(ZeppOsMenuType.shortcutsNameLookup);
                break;
            case 3:
                LOG.info("Setting control center");
                hasMoreSection = false;
                idMap = MapUtils.reverse(ZeppOsMenuType.controlCenterNameLookup);
                break;
            default:
                LOG.warn("Unknown menu type {}", Byte.valueOf(menuType));
                return;
        }
        if (allSettings.isEmpty()) {
            LOG.warn("List of all display items is missing");
            return;
        }
        if (flagsMap == null) {
            LOG.error("Flags map is missing");
            return;
        }
        if (isMainMenu && !enabledList3.contains("settings")) {
            enabledList3.add("settings");
        }
        if (isShortcuts && enabledList.size() > 10) {
            LOG.warn("Truncating shortcuts list to 10");
            enabledList3 = enabledList3.subList(0, 10);
        }
        LOG.info("Setting display items (shortcuts={}): {}", Boolean.valueOf(isShortcuts), enabledList3);
        int numItems = allSettings.size();
        if (hasMoreSection) {
            numItems--;
        }
        int flagsOverhead = 0;
        for (Map.Entry<String, Flags> e : flagsMap.entrySet()) {
            if (e.getValue().version != null) {
                flagsOverhead += e.getValue().version.getBytes(StandardCharsets.UTF_8).length + 1;
            }
            if (e.getValue().unk != null) {
                flagsOverhead += e.getValue().unk.getBytes(StandardCharsets.UTF_8).length + 1;
            }
        }
        ByteBuffer buf = ByteBuffer.allocate((numItems * 12) + 4 + flagsOverhead);
        buf.order(ByteOrder.LITTLE_ENDIAN);
        buf.put((byte) 5);
        buf.put(menuType);
        buf.putShort((short) numItems);
        byte pos2 = 0;
        boolean inMoreSection = false;
        Pattern ID_REGEX = Pattern.compile("^[0-9A-F]{8}$");
        Iterator<String> it = enabledList3.iterator();
        while (true) {
            String str2 = "more";
            if (it.hasNext()) {
                String name = it.next();
                if (name.equals("more")) {
                    inMoreSection = true;
                    pos2 = 0;
                } else {
                    String id2 = idMap.containsKey(name) ? (String) Objects.requireNonNull(idMap.get(name)) : name;
                    if (!ID_REGEX.matcher(id2).find()) {
                        LOG.error("Screen item id '{}' is not 8-char hex string", id2);
                        isMainMenu = isMainMenu;
                    } else {
                        boolean isMainMenu2 = isMainMenu;
                        if (inMoreSection) {
                            sectionKey = 2;
                        } else {
                            sectionKey = 1;
                        }
                        buf.put(id2.getBytes(StandardCharsets.UTF_8));
                        buf.put((byte) 0);
                        buf.put(sectionKey);
                        byte pos3 = (byte) (pos2 + 1);
                        buf.put(pos2);
                        Flags flags = (Flags) flagsMap.get(id2);
                        if (flags == null || flags.value == 0) {
                            buf.put((byte) 0);
                        } else {
                            buf.put((byte) flags.value);
                            if (flags.version != null) {
                                buf.put(flags.version.getBytes(StandardCharsets.UTF_8));
                                buf.put((byte) 0);
                            }
                            if (flags.unk != null) {
                                buf.put(flags.unk.getBytes(StandardCharsets.UTF_8));
                                buf.put((byte) 0);
                            }
                        }
                        pos2 = pos3;
                        isMainMenu = isMainMenu2;
                    }
                }
            } else {
                byte pos4 = 0;
                for (String name2 : allSettings) {
                    if (enabledList3.contains(name2)) {
                        str = str2;
                    } else if (name2.equals(str2)) {
                        str = str2;
                    } else {
                        String id3 = idMap.containsKey(name2) ? (String) Objects.requireNonNull(idMap.get(name2)) : name2;
                        if (!ID_REGEX.matcher(id3).find()) {
                            str = str2;
                            LOG.error("Screen item id '{}' is not 8-char hex string", id3);
                        } else {
                            String str3 = str2;
                            buf.put(id3.getBytes(StandardCharsets.UTF_8));
                            buf.put((byte) 0);
                            buf.put((byte) 3);
                            byte pos5 = (byte) (pos4 + 1);
                            buf.put(pos4);
                            Flags flags2 = (Flags) flagsMap.get(id3);
                            if (flags2 == null || flags2.value == 0) {
                                pos = pos5;
                                enabledList2 = enabledList3;
                                buf.put((byte) 0);
                            } else {
                                pos = pos5;
                                buf.put((byte) flags2.value);
                                if (flags2.version == null) {
                                    enabledList2 = enabledList3;
                                } else {
                                    enabledList2 = enabledList3;
                                    buf.put(flags2.version.getBytes(StandardCharsets.UTF_8));
                                    buf.put((byte) 0);
                                }
                                if (flags2.unk != null) {
                                    buf.put(flags2.unk.getBytes(StandardCharsets.UTF_8));
                                    buf.put((byte) 0);
                                }
                            }
                            str2 = str3;
                            pos4 = pos;
                            enabledList3 = enabledList2;
                        }
                    }
                    str2 = str;
                    enabledList3 = enabledList3;
                }
                write(builder, buf.array());
                return;
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: classes9.dex */
    public static class Flags {
        private String unk;
        private int value;
        private String version;

        private Flags() {
            this.value = 0;
            this.version = null;
            this.unk = null;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: classes9.dex */
    public static class FlagsMap extends HashMap<String, Flags> {
        private FlagsMap() {
        }

        /* JADX INFO: Access modifiers changed from: private */
        public String toPrefValue() {
            JSONObject jsonObject = new JSONObject();
            for (Map.Entry<String, Flags> e : entrySet()) {
                JSONObject entryObj = new JSONObject();
                try {
                    entryObj.put("value", e.getValue().value);
                    if (e.getValue().version != null) {
                        entryObj.put(ChangeLog.ReleaseTag.ATTRIBUTE_VERSION, e.getValue().version);
                    }
                    if (e.getValue().unk != null) {
                        entryObj.put("unk", e.getValue().unk);
                    }
                    jsonObject.put(e.getKey(), entryObj);
                } catch (JSONException ex) {
                    ZeppOsDisplayItemsService.LOG.error("This should never happen", (Throwable) ex);
                    return null;
                }
            }
            return jsonObject.toString();
        }

        /* JADX INFO: Access modifiers changed from: private */
        public static FlagsMap fromPrefValue(String value) {
            FlagsMap flagsMap = new FlagsMap();
            try {
                JSONObject flagsMapObj = new JSONObject(value);
                Iterator<String> keys = flagsMapObj.keys();
                while (keys.hasNext()) {
                    String id2 = keys.next();
                    JSONObject flagsObj = flagsMapObj.getJSONObject(id2);
                    Flags flags = new Flags();
                    if (flagsObj.has("value")) {
                        flags.value = flagsObj.getInt("value");
                    }
                    if (flagsObj.has(ChangeLog.ReleaseTag.ATTRIBUTE_VERSION)) {
                        flags.version = flagsObj.getString(ChangeLog.ReleaseTag.ATTRIBUTE_VERSION);
                    }
                    if (flagsObj.has("unk")) {
                        flags.unk = flagsObj.getString("unk");
                    }
                    flagsMap.put(id2, flags);
                }
                return flagsMap;
            } catch (JSONException ex) {
                ZeppOsDisplayItemsService.LOG.error("This should never happen", (Throwable) ex);
                return null;
            }
        }
    }
}
