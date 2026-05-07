package id.icapps.savera.devices.xiaomi;

import android.text.TextUtils;
import com.google.protobuf.InvalidProtocolBufferException;
import id.icapps.savera.C1661R;
import id.icapps.savera.GBApplication;
import id.icapps.savera.activities.devicesettings.DeviceSettingsPreferenceConst;
import id.icapps.savera.capabilities.widgets.WidgetLayout;
import id.icapps.savera.capabilities.widgets.WidgetManager;
import id.icapps.savera.capabilities.widgets.WidgetPart;
import id.icapps.savera.capabilities.widgets.WidgetPartSubtype;
import id.icapps.savera.capabilities.widgets.WidgetScreen;
import id.icapps.savera.capabilities.widgets.WidgetType;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.proto.xiaomi.XiaomiProto;
import id.icapps.savera.service.devices.xiaomi.XiaomiPreferences;
import id.icapps.savera.util.C2505GB;
import id.icapps.savera.util.Prefs;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import p010j$.util.Objects;

/* loaded from: classes11.dex */
public class XiaomiWidgetManager implements WidgetManager {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) XiaomiWidgetManager.class);
    private final GBDevice device;

    public XiaomiWidgetManager(GBDevice device) {
        this.device = device;
    }

    @Override // id.icapps.savera.capabilities.widgets.WidgetManager
    public List<WidgetLayout> getSupportedWidgetLayouts() {
        List<WidgetLayout> layouts = new ArrayList<>();
        XiaomiProto.WidgetScreens widgetScreens = getRawWidgetScreens();
        if (!widgetScreens.hasWidgetsCapabilities() || !widgetScreens.getWidgetsCapabilities().hasSupportedLayoutStyles()) {
            return Collections.emptyList();
        }
        int supportedBitmap = getRawWidgetScreens().getWidgetsCapabilities().getSupportedLayoutStyles();
        for (int i = 0; i < 15; i++) {
            int layoutStyleId = 1 << i;
            if ((supportedBitmap & layoutStyleId) != 0) {
                layouts.add(fromRawLayout(layoutStyleId));
            }
        }
        return layouts;
    }

    private static Collection<WidgetPartSubtype> convertWorkoutTypesToPartSubtypes(Collection<XiaomiWorkoutType> workoutTypes) {
        List<WidgetPartSubtype> subtypes = new ArrayList<>(workoutTypes.size());
        for (XiaomiWorkoutType workoutType : workoutTypes) {
            subtypes.add(new WidgetPartSubtype(String.valueOf(workoutType.getCode()), workoutType.getName()));
        }
        Collections.sort(subtypes, new Comparator() { // from class: id.icapps.savera.devices.xiaomi.XiaomiWidgetManager$$ExternalSyntheticLambda1
            @Override // java.util.Comparator
            public final int compare(Object obj, Object obj2) {
                int compareToIgnoreCase;
                compareToIgnoreCase = ((WidgetPartSubtype) obj).getName().compareToIgnoreCase(((WidgetPartSubtype) obj2).getName());
                return compareToIgnoreCase;
            }
        });
        return subtypes;
    }

    @Override // id.icapps.savera.capabilities.widgets.WidgetManager
    public List<WidgetPart> getSupportedWidgetParts(WidgetType targetWidgetType) {
        List<WidgetPart> parts = new LinkedList<>();
        XiaomiProto.WidgetParts rawWidgetParts = getRawWidgetParts();
        Set<String> seenNames = new HashSet<>();
        Set<String> duplicatedNames = new HashSet<>();
        Collection<WidgetPartSubtype> subtypes = convertWorkoutTypesToPartSubtypes(XiaomiWorkoutType.getWorkoutTypesSupportedByDevice(getDevice()));
        for (XiaomiProto.WidgetPart widgetPart : rawWidgetParts.getWidgetPartList()) {
            WidgetPart convertedPart = fromRawWidgetPart(widgetPart, subtypes);
            if (convertedPart != null && convertedPart.getType().equals(targetWidgetType)) {
                String convertedPartName = convertedPart.getName();
                if (seenNames.contains(convertedPartName)) {
                    duplicatedNames.add(convertedPartName);
                } else {
                    seenNames.add(convertedPartName);
                }
                parts.add(convertedPart);
                seenNames.add(convertedPart.getName());
            }
        }
        for (WidgetPart part : parts) {
            if (duplicatedNames.contains(part.getFullName())) {
                part.setName(String.format(Locale.ROOT, "%s (%s)", part.getName(), part.getId()));
            }
        }
        Collections.sort(parts, new Comparator() { // from class: id.icapps.savera.devices.xiaomi.XiaomiWidgetManager$$ExternalSyntheticLambda0
            @Override // java.util.Comparator
            public final int compare(Object obj, Object obj2) {
                int compareToIgnoreCase;
                compareToIgnoreCase = ((WidgetPart) obj).getName().compareToIgnoreCase(((WidgetPart) obj2).getName());
                return compareToIgnoreCase;
            }
        });
        return parts;
    }

    private WidgetPart fromRawWidgetPart(XiaomiProto.WidgetPart widgetPart, Collection<WidgetPartSubtype> subtypes) {
        WidgetType type = fromRawWidgetType(widgetPart.getType());
        if (type == null) {
            LOG.warn("Unknown widget type {}", Integer.valueOf(widgetPart.getType()));
            return null;
        }
        String stringifiedId = String.valueOf(widgetPart.getId());
        WidgetPart convertedPart = new WidgetPart(stringifiedId, GBApplication.getContext().getString(C1661R.string.widget_name_untitled, stringifiedId), type);
        if (!TextUtils.isEmpty(widgetPart.getTitle())) {
            convertedPart.setName(widgetPart.getTitle());
        } else {
            XiaomiProto.WidgetPart resolvedPart = findRawPart(widgetPart.getType(), widgetPart.getId());
            if (resolvedPart != null) {
                convertedPart.setName(resolvedPart.getTitle());
            }
        }
        if (widgetPart.getFunction() == 16) {
            if (StringUtils.isBlank(convertedPart.getName())) {
                convertedPart.setName(GBApplication.getContext().getString(C1661R.string.menuitem_workout));
            }
            if (subtypes != null) {
                convertedPart.getSupportedSubtypes().addAll(subtypes);
                if (widgetPart.getSubType() != 0) {
                    String widgetSubtype = String.valueOf(widgetPart.getSubType());
                    Iterator<WidgetPartSubtype> it = subtypes.iterator();
                    while (true) {
                        if (!it.hasNext()) {
                            break;
                        }
                        WidgetPartSubtype availableSubtype = it.next();
                        if (availableSubtype.getId().equals(widgetSubtype)) {
                            convertedPart.setSubtype(availableSubtype);
                            break;
                        }
                    }
                }
            }
        }
        if ((widgetPart.getId() & 256) != 0) {
            convertedPart.setName(GBApplication.getContext().getString(C1661R.string.widget_name_colored_tile, convertedPart.getName()));
        }
        return convertedPart;
    }

    @Override // id.icapps.savera.capabilities.widgets.WidgetManager
    public List<WidgetScreen> getWidgetScreens() {
        XiaomiProto.WidgetScreens rawWidgetScreens = getRawWidgetScreens();
        List<WidgetScreen> convertedScreens = new ArrayList<>(rawWidgetScreens.getWidgetScreenCount());
        Collection<WidgetPartSubtype> workoutTypes = convertWorkoutTypesToPartSubtypes(XiaomiWorkoutType.getWorkoutTypesSupportedByDevice(getDevice()));
        for (XiaomiProto.WidgetScreen rawScreen : rawWidgetScreens.getWidgetScreenList()) {
            WidgetLayout layout = fromRawLayout(rawScreen.getLayout());
            List<WidgetPart> convertedParts = new ArrayList<>(rawScreen.getWidgetPartCount());
            for (XiaomiProto.WidgetPart rawPart : rawScreen.getWidgetPartList()) {
                WidgetPart convertedPart = fromRawWidgetPart(rawPart, workoutTypes);
                if (convertedPart == null) {
                    LOG.warn("Widget cannot be converted, result was null for following raw widget: {}", rawPart);
                } else {
                    convertedParts.add(convertedPart);
                }
            }
            convertedScreens.add(new WidgetScreen(String.valueOf(rawScreen.getId()), layout, convertedParts));
        }
        return convertedScreens;
    }

    @Override // id.icapps.savera.capabilities.widgets.WidgetManager
    public GBDevice getDevice() {
        return this.device;
    }

    @Override // id.icapps.savera.capabilities.widgets.WidgetManager
    public int getMinScreens() {
        return getRawWidgetScreens().getWidgetsCapabilities().getMinWidgets();
    }

    @Override // id.icapps.savera.capabilities.widgets.WidgetManager
    public int getMaxScreens() {
        return getRawWidgetScreens().getWidgetsCapabilities().getMaxWidgets();
    }

    @Override // id.icapps.savera.capabilities.widgets.WidgetManager
    public void saveScreen(WidgetScreen widgetScreen) {
        XiaomiProto.WidgetScreens rawWidgetScreens = getRawWidgetScreens();
        int layoutNum = toRawLayout(widgetScreen.getLayout());
        if (layoutNum == -1) {
            return;
        }
        XiaomiProto.WidgetScreen.Builder rawScreen = null;
        if (widgetScreen.getId() == null) {
            rawScreen = XiaomiProto.WidgetScreen.newBuilder().setId(rawWidgetScreens.getWidgetScreenCount() + 1);
        } else {
            Iterator<XiaomiProto.WidgetScreen> it = rawWidgetScreens.getWidgetScreenList().iterator();
            while (true) {
                if (!it.hasNext()) {
                    break;
                }
                XiaomiProto.WidgetScreen screen = it.next();
                if (String.valueOf(screen.getId()).equals(widgetScreen.getId())) {
                    rawScreen = XiaomiProto.WidgetScreen.newBuilder(screen);
                    break;
                }
                LOG.warn("Failed to find original screen for {}", widgetScreen.getId());
            }
            if (rawScreen == null) {
                rawScreen = XiaomiProto.WidgetScreen.newBuilder().setId(rawWidgetScreens.getWidgetScreenCount() + 1);
            }
        }
        rawScreen.setLayout(layoutNum);
        rawScreen.clearWidgetPart();
        Collection<XiaomiWorkoutType> workoutTypes = XiaomiWorkoutType.getWorkoutTypesSupportedByDevice(getDevice());
        for (WidgetPart newPart : widgetScreen.getParts()) {
            XiaomiProto.WidgetPart knownRawPart = findRawPart(toRawWidgetType(newPart.getType()), Integer.parseInt((String) Objects.requireNonNull(newPart.getId())));
            XiaomiProto.WidgetPart.Builder newRawPartBuilder = XiaomiProto.WidgetPart.newBuilder(knownRawPart);
            if (newPart.getSubtype() != null) {
                try {
                    int rawSubtype = Integer.parseInt(newPart.getSubtype().getId());
                    Iterator<XiaomiWorkoutType> it2 = workoutTypes.iterator();
                    while (true) {
                        if (it2.hasNext()) {
                            XiaomiWorkoutType workoutType = it2.next();
                            if (rawSubtype == workoutType.getCode()) {
                                newRawPartBuilder.setSubType(workoutType.getCode());
                                break;
                            }
                        }
                    }
                } catch (NumberFormatException e) {
                    LOG.error("Failed to convert workout type {} to a number, defaulting to 1", newPart.getSubtype());
                    newRawPartBuilder.setSubType(1);
                }
            }
            rawScreen.addWidgetPart(newRawPartBuilder);
        }
        XiaomiProto.WidgetScreens.Builder builder = XiaomiProto.WidgetScreens.newBuilder(rawWidgetScreens);
        if (rawScreen.getId() == rawWidgetScreens.getWidgetScreenCount() + 1) {
            builder.addWidgetScreen(rawScreen);
        } else {
            builder.clearWidgetScreen();
            for (XiaomiProto.WidgetScreen screen2 : rawWidgetScreens.getWidgetScreenList()) {
                if (screen2.getId() == rawScreen.getId()) {
                    builder.addWidgetScreen(rawScreen);
                } else {
                    builder.addWidgetScreen(screen2);
                }
            }
        }
        builder.setIsFullList(1);
        getPrefs().getPreferences().edit().putString(XiaomiPreferences.PREF_WIDGET_SCREENS, C2505GB.hexdump(builder.build().toByteArray())).apply();
    }

    @Override // id.icapps.savera.capabilities.widgets.WidgetManager
    public void deleteScreen(WidgetScreen widgetScreen) {
        if (widgetScreen.getId() == null) {
            LOG.warn("Can't delete screen without id");
            return;
        }
        XiaomiProto.WidgetScreens rawWidgetScreens = getRawWidgetScreens();
        XiaomiProto.WidgetScreens.Builder builder = XiaomiProto.WidgetScreens.newBuilder(rawWidgetScreens).clearWidgetScreen();
        int i = 1;
        for (XiaomiProto.WidgetScreen screen : rawWidgetScreens.getWidgetScreenList()) {
            if (!String.valueOf(screen.getId()).equals(widgetScreen.getId())) {
                builder.addWidgetScreen(XiaomiProto.WidgetScreen.newBuilder().mergeFrom((XiaomiProto.WidgetScreen.Builder) screen).setId(i).build());
                i++;
            }
        }
        getPrefs().getPreferences().edit().putString(XiaomiPreferences.PREF_WIDGET_SCREENS, C2505GB.hexdump(builder.build().toByteArray())).apply();
    }

    @Override // id.icapps.savera.capabilities.widgets.WidgetManager
    public void sendToDevice() {
        GBApplication.deviceService(getDevice()).onSendConfiguration(DeviceSettingsPreferenceConst.PREF_WIDGETS);
    }

    private Prefs getPrefs() {
        return new Prefs(GBApplication.getDeviceSpecificSharedPrefs(getDevice().getAddress()));
    }

    private WidgetType fromRawWidgetType(int rawType) {
        switch (rawType) {
            case 1:
                return WidgetType.SMALL;
            case 2:
                return WidgetType.WIDE;
            case 3:
                return WidgetType.TALL;
            case 4:
                return WidgetType.LARGE;
            case 5:
                return WidgetType.PORTRAIT_LARGE;
            default:
                LOG.warn("Unknown widget type {}", Integer.valueOf(rawType));
                return null;
        }
    }

    private int toRawWidgetType(WidgetType widgetType) {
        switch (widgetType) {
            case SMALL:
                return 1;
            case WIDE:
                return 2;
            case TALL:
                return 3;
            case LARGE:
                return 4;
            case PORTRAIT_LARGE:
                return 5;
            default:
                throw new IllegalArgumentException("Unknown widget type " + widgetType);
        }
    }

    private WidgetLayout fromRawLayout(int rawLayout) {
        switch (rawLayout) {
            case 1:
                return WidgetLayout.TOP_2_BOT_2;
            case 2:
                return WidgetLayout.TOP_1_BOT_2;
            case 4:
                return WidgetLayout.TOP_2_BOT_1;
            case 128:
                return WidgetLayout.TWO_BY_TWO_SINGLE;
            case 256:
                return WidgetLayout.TWO;
            case 512:
                return WidgetLayout.ONE_BY_TWO_SINGLE;
            case 1024:
                return WidgetLayout.TOP_2_BOT_2X2;
            case 2048:
                return WidgetLayout.TOP_2X2_BOT_2;
            case 4096:
                return WidgetLayout.TOP_1_BOT_2X2;
            case 8192:
                return WidgetLayout.TOP_2X2_BOT_1;
            case 16384:
                return WidgetLayout.TWO_BY_THREE_SINGLE;
            default:
                LOG.warn("Unknown widget screens layout {}", Integer.valueOf(rawLayout));
                return null;
        }
    }

    private int toRawLayout(WidgetLayout layout) {
        if (layout == null) {
            return -1;
        }
        switch (layout) {
            case TOP_2_BOT_2:
                return 1;
            case TOP_1_BOT_2:
                return 2;
            case TOP_2_BOT_1:
                return 4;
            case TWO_BY_TWO_SINGLE:
                return 128;
            case TWO:
                return 256;
            case ONE_BY_TWO_SINGLE:
                return 512;
            case TOP_2_BOT_2X2:
                return 1024;
            case TOP_2X2_BOT_2:
                return 2048;
            case TOP_1_BOT_2X2:
                return 4096;
            case TOP_2X2_BOT_1:
                return 8192;
            case TWO_BY_THREE_SINGLE:
                return 16384;
            default:
                LOG.warn("Widget layout {} cannot be converted to raw variant", layout);
                return -1;
        }
    }

    private XiaomiProto.WidgetPart findRawPart(int type, int id2) {
        XiaomiProto.WidgetParts rawWidgetParts = getRawWidgetParts();
        for (XiaomiProto.WidgetPart rawPart : rawWidgetParts.getWidgetPartList()) {
            if (rawPart.getType() == type && rawPart.getId() == id2) {
                return rawPart;
            }
        }
        return null;
    }

    private XiaomiProto.WidgetScreens getRawWidgetScreens() {
        String hex = getPrefs().getString(XiaomiPreferences.PREF_WIDGET_SCREENS, null);
        if (hex == null) {
            LOG.warn("raw widget screens hex is null");
            return XiaomiProto.WidgetScreens.newBuilder().build();
        }
        try {
            return XiaomiProto.WidgetScreens.parseFrom(C2505GB.hexStringToByteArray(hex));
        } catch (InvalidProtocolBufferException e) {
            LOG.warn("failed to parse raw widget screns hex");
            return XiaomiProto.WidgetScreens.newBuilder().build();
        }
    }

    private XiaomiProto.WidgetParts getRawWidgetParts() {
        String hex = getPrefs().getString(XiaomiPreferences.PREF_WIDGET_PARTS, null);
        if (hex == null) {
            LOG.warn("raw widget parts hex is null");
            return XiaomiProto.WidgetParts.newBuilder().build();
        }
        try {
            return XiaomiProto.WidgetParts.parseFrom(C2505GB.hexStringToByteArray(hex));
        } catch (InvalidProtocolBufferException e) {
            LOG.warn("failed to parse raw widget parts hex");
            return XiaomiProto.WidgetParts.newBuilder().build();
        }
    }
}
