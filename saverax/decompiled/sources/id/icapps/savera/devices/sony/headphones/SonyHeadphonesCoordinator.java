package id.icapps.savera.devices.sony.headphones;

import id.icapps.savera.C1661R;
import id.icapps.savera.GBException;
import id.icapps.savera.activities.devicesettings.DeviceSpecificSettings;
import id.icapps.savera.activities.devicesettings.DeviceSpecificSettingsCustomizer;
import id.icapps.savera.activities.devicesettings.DeviceSpecificSettingsScreen;
import id.icapps.savera.devices.AbstractBLClassicDeviceCoordinator;
import id.icapps.savera.entities.DaoSession;
import id.icapps.savera.entities.Device;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.BatteryConfig;
import id.icapps.savera.service.DeviceSupport;
import id.icapps.savera.service.devices.sony.headphones.SonyHeadphonesSupport;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/* loaded from: classes13.dex */
public abstract class SonyHeadphonesCoordinator extends AbstractBLClassicDeviceCoordinator {
    @Override // id.icapps.savera.devices.DeviceCoordinator
    public String getManufacturer() {
        return "Sony";
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public DeviceSpecificSettingsCustomizer getDeviceSpecificSettingsCustomizer(GBDevice device) {
        return new SonyHeadphonesSettingsCustomizer(device);
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public boolean suggestUnbindBeforePair() {
        return false;
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator
    protected void deleteDevice(GBDevice gbDevice, Device device, DaoSession session) throws GBException {
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public boolean supportsPowerOff() {
        return supports(SonyHeadphonesCapabilities.PowerOffFromPhone);
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public int getBatteryCount() {
        if (supports(SonyHeadphonesCapabilities.BatterySingle)) {
            if (supports(SonyHeadphonesCapabilities.BatteryDual) || supports(SonyHeadphonesCapabilities.BatteryDual2)) {
                throw new IllegalStateException("A device can't have both single and dual battery");
            }
            if (supports(SonyHeadphonesCapabilities.BatteryCase)) {
                throw new IllegalStateException("Devices with single battery + case are not supported by the protocol");
            }
        }
        int batteryCount = 0;
        if (supports(SonyHeadphonesCapabilities.BatterySingle)) {
            batteryCount = 0 + 1;
        }
        if (supports(SonyHeadphonesCapabilities.BatteryCase)) {
            batteryCount++;
        }
        if (supports(SonyHeadphonesCapabilities.BatteryDual) || supports(SonyHeadphonesCapabilities.BatteryDual2)) {
            return batteryCount + 2;
        }
        return batteryCount;
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public BatteryConfig[] getBatteryConfig(GBDevice device) {
        List<BatteryConfig> batteries = new ArrayList<>(3);
        if (supports(SonyHeadphonesCapabilities.BatterySingle)) {
            batteries.add(new BatteryConfig(batteries.size()));
        }
        if (supports(SonyHeadphonesCapabilities.BatteryCase)) {
            batteries.add(new BatteryConfig(batteries.size(), C1661R.drawable.ic_tws_case, C1661R.string.battery_case));
        }
        if (supports(SonyHeadphonesCapabilities.BatteryDual) || supports(SonyHeadphonesCapabilities.BatteryDual2)) {
            batteries.add(new BatteryConfig(batteries.size(), C1661R.drawable.ic_galaxy_buds_l, C1661R.string.left_earbud));
            batteries.add(new BatteryConfig(batteries.size(), C1661R.drawable.ic_galaxy_buds_r, C1661R.string.right_earbud));
        }
        return (BatteryConfig[]) batteries.toArray(new BatteryConfig[0]);
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public DeviceSpecificSettings getDeviceSpecificSettings(GBDevice device) {
        DeviceSpecificSettings deviceSpecificSettings = new DeviceSpecificSettings();
        if (supports(SonyHeadphonesCapabilities.AmbientSoundControl) || supports(SonyHeadphonesCapabilities.AmbientSoundControl2)) {
            if (supports(SonyHeadphonesCapabilities.WindNoiseReduction)) {
                deviceSpecificSettings.addRootScreen(C1661R.xml.f388x1b108778);
            } else {
                deviceSpecificSettings.addRootScreen(C1661R.xml.devicesettings_sony_headphones_ambient_sound_control);
            }
            if (supports(SonyHeadphonesCapabilities.AncOptimizer)) {
                deviceSpecificSettings.addRootScreen(C1661R.xml.devicesettings_sony_headphones_anc_optimizer);
            }
        }
        if (supports(SonyHeadphonesCapabilities.AdaptiveVolumeControl)) {
            deviceSpecificSettings.addRootScreen(C1661R.xml.devicesettings_sony_headphones_adaptive_volume_control);
        }
        if (supports(SonyHeadphonesCapabilities.SpeakToChatConfig)) {
            deviceSpecificSettings.addRootScreen(C1661R.xml.devicesettings_sony_headphones_speak_to_chat_with_settings);
        } else if (supports(SonyHeadphonesCapabilities.SpeakToChatEnabled)) {
            deviceSpecificSettings.addRootScreen(C1661R.xml.devicesettings_sony_headphones_speak_to_chat_simple);
        }
        addSettingsUnderHeader(deviceSpecificSettings, C1661R.xml.devicesettings_header_other, new LinkedHashMap<SonyHeadphonesCapabilities, Integer>() { // from class: id.icapps.savera.devices.sony.headphones.SonyHeadphonesCoordinator.1
            {
                put(SonyHeadphonesCapabilities.AudioSettingsOnlyOnSbcCodec, Integer.valueOf(C1661R.xml.devicesettings_sony_warning_wh1000xm3));
                put(SonyHeadphonesCapabilities.EqualizerSimple, Integer.valueOf(C1661R.xml.devicesettings_sony_headphones_equalizer));
                put(SonyHeadphonesCapabilities.EqualizerWithCustomBands, Integer.valueOf(C1661R.xml.devicesettings_sony_headphones_equalizer_with_custom_bands));
                put(SonyHeadphonesCapabilities.SoundPosition, Integer.valueOf(C1661R.xml.devicesettings_sony_headphones_sound_position));
                put(SonyHeadphonesCapabilities.SurroundMode, Integer.valueOf(C1661R.xml.devicesettings_sony_headphones_surround_mode));
                put(SonyHeadphonesCapabilities.AudioUpsampling, Integer.valueOf(C1661R.xml.devicesettings_sony_headphones_audio_upsampling));
                put(SonyHeadphonesCapabilities.Volume, Integer.valueOf(C1661R.xml.devicesettings_volume));
            }
        });
        List<Integer> callsAndNotif = deviceSpecificSettings.addRootScreen(DeviceSpecificSettingsScreen.CALLS_AND_NOTIFICATIONS);
        callsAndNotif.add(Integer.valueOf(C1661R.xml.devicesettings_headphones));
        addSettingsUnderHeader(deviceSpecificSettings, C1661R.xml.devicesettings_header_system, new LinkedHashMap<SonyHeadphonesCapabilities, Integer>() { // from class: id.icapps.savera.devices.sony.headphones.SonyHeadphonesCoordinator.2
            {
                put(SonyHeadphonesCapabilities.WideAreaTap, Integer.valueOf(C1661R.xml.devicesettings_sony_headphones_wide_area_tap));
                put(SonyHeadphonesCapabilities.ButtonModesLeftRight, Integer.valueOf(C1661R.xml.devicesettings_sony_headphones_button_modes_left_right));
                put(SonyHeadphonesCapabilities.AmbientSoundControlButtonMode, Integer.valueOf(C1661R.xml.f387xb895df04));
                put(SonyHeadphonesCapabilities.QuickAccess, Integer.valueOf(C1661R.xml.devicesettings_sony_headphones_quick_access));
                put(SonyHeadphonesCapabilities.TouchSensorSingle, Integer.valueOf(C1661R.xml.devicesettings_sony_headphones_touch_sensor_single));
                put(SonyHeadphonesCapabilities.PauseWhenTakenOff, Integer.valueOf(C1661R.xml.devicesettings_sony_headphones_pause_when_taken_off));
                put(SonyHeadphonesCapabilities.AutomaticPowerOffWhenTakenOff, Integer.valueOf(C1661R.xml.devicesettings_automatic_power_off_when_taken_off));
                put(SonyHeadphonesCapabilities.AutomaticPowerOffByTime, Integer.valueOf(C1661R.xml.devicesettings_automatic_power_off_by_time));
                put(SonyHeadphonesCapabilities.VoiceNotifications, Integer.valueOf(C1661R.xml.devicesettings_sony_headphones_notifications_voice_guide));
            }
        });
        deviceSpecificSettings.addRootScreen(C1661R.xml.devicesettings_header_developer);
        deviceSpecificSettings.addRootScreen(C1661R.xml.devicesettings_sony_headphones_protocol_version);
        deviceSpecificSettings.addRootScreen(C1661R.xml.devicesettings_sony_headphones_device_info);
        return deviceSpecificSettings;
    }

    public List<SonyHeadphonesCapabilities> getCapabilities() {
        return Collections.emptyList();
    }

    public boolean supports(SonyHeadphonesCapabilities capability) {
        return getCapabilities().contains(capability);
    }

    private void addSettingsUnderHeader(DeviceSpecificSettings deviceSpecificSettings, int header, Map<SonyHeadphonesCapabilities, Integer> capabilities) {
        Set<SonyHeadphonesCapabilities> supportedCapabilities = new HashSet<>(capabilities.keySet());
        for (SonyHeadphonesCapabilities capability : capabilities.keySet()) {
            if (!supports(capability)) {
                supportedCapabilities.remove(capability);
            }
        }
        if (supportedCapabilities.isEmpty()) {
            return;
        }
        deviceSpecificSettings.addRootScreen(header);
        for (Map.Entry<SonyHeadphonesCapabilities, Integer> capabilitiesSetting : capabilities.entrySet()) {
            if (supports(capabilitiesSetting.getKey())) {
                deviceSpecificSettings.addRootScreen(capabilitiesSetting.getValue().intValue());
            }
        }
    }

    public boolean preferServiceV2() {
        return false;
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public Class<? extends DeviceSupport> getDeviceSupportClass() {
        return SonyHeadphonesSupport.class;
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public int getDefaultIconResource() {
        return C1661R.drawable.ic_device_sony_overhead;
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public int getDisabledIconResource() {
        return C1661R.drawable.ic_device_sony_overhead_disabled;
    }
}
