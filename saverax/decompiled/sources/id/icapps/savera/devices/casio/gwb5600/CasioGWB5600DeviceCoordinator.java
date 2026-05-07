package id.icapps.savera.devices.casio.gwb5600;

import id.icapps.savera.C1661R;
import id.icapps.savera.devices.casio.Casio2C2DDeviceCoordinator;
import id.icapps.savera.entities.DaoSession;
import id.icapps.savera.entities.Device;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.service.DeviceSupport;
import id.icapps.savera.service.devices.casio.gwb5600.CasioGWB5600DeviceSupport;
import java.util.regex.Pattern;

/* loaded from: classes9.dex */
public class CasioGWB5600DeviceCoordinator extends Casio2C2DDeviceCoordinator {
    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator
    protected Pattern getSupportedDeviceName() {
        return Pattern.compile("CASIO GW-B5600");
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public int getBondingStyle() {
        return 1;
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public int[] getSupportedDeviceSpecificSettings(GBDevice device) {
        return new int[]{C1661R.xml.devicesettings_timeformat, C1661R.xml.devicesettings_dateformat_day_month_order, C1661R.xml.devicesettings_operating_sounds, C1661R.xml.devicesettings_hourly_chime_enable, C1661R.xml.devicesettings_autolight, C1661R.xml.devicesettings_light_duration_longer, C1661R.xml.devicesettings_power_saving, C1661R.xml.devicesettings_casio_connection_duration, C1661R.xml.devicesettings_time_sync};
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public String[] getSupportedLanguageSettings(GBDevice device) {
        return new String[]{"auto", "en_US", "es_ES", "fr_FR", "de_DE", "it_IT", "ru_RU"};
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator
    protected void deleteDevice(GBDevice gbDevice, Device device, DaoSession session) {
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public int getAlarmSlotCount(GBDevice device) {
        return 5;
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public int getMaximumReminderMessageLength() {
        return 18;
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public int getReminderSlotCount(GBDevice device) {
        return 5;
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public Class<? extends DeviceSupport> getDeviceSupportClass() {
        return CasioGWB5600DeviceSupport.class;
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public int getDeviceNameResource() {
        return C1661R.string.devicetype_casiogwb5600;
    }
}
