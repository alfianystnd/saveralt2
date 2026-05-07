package id.icapps.savera.service.devices.qhybrid.requests.fossil_hr.configuration;

import id.icapps.savera.deviceevents.GBDeviceEventBatteryInfo;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.BatteryState;
import id.icapps.savera.model.GenericItem;
import id.icapps.savera.service.devices.qhybrid.QHybridSupport;
import id.icapps.savera.service.devices.qhybrid.adapter.fossil_hr.FossilHRWatchAdapter;
import id.icapps.savera.service.devices.qhybrid.file.FileHandle;
import id.icapps.savera.service.devices.qhybrid.requests.fossil.configuration.ConfigurationPutRequest;
import id.icapps.savera.service.devices.qhybrid.requests.fossil.file.FileLookupRequest;
import id.icapps.savera.service.devices.qhybrid.requests.fossil_hr.file.FileEncryptedInterface;
import id.icapps.savera.service.devices.qhybrid.requests.fossil_hr.file.FileEncryptedLookupAndGetRequest;
import id.icapps.savera.util.C2505GB;

/* loaded from: classes17.dex */
public class ConfigurationGetRequest extends FileEncryptedLookupAndGetRequest implements FileEncryptedInterface {
    public ConfigurationGetRequest(FossilHRWatchAdapter adapter) {
        super(FileHandle.CONFIGURATION, adapter);
    }

    @Override // id.icapps.savera.service.devices.qhybrid.requests.fossil_hr.file.FileEncryptedLookupAndGetRequest
    public void handleFileData(byte[] fileData) {
        byte[] data = new byte[(fileData.length - 12) - 4];
        System.arraycopy(fileData, 12, data, 0, data.length);
        log("config file: " + getAdapter().arrayToString(fileData));
        log("config file: " + getAdapter().arrayToString(data));
        GBDevice device = getAdapter().getDeviceSupport().getDevice();
        ConfigurationPutRequest.ConfigItem[] items = id.icapps.savera.service.devices.qhybrid.requests.fossil.configuration.ConfigurationPutRequest.parsePayload(data);
        for (ConfigurationPutRequest.ConfigItem item : items) {
            if (item instanceof ConfigurationPutRequest.VibrationStrengthConfigItem) {
                device.addDeviceInfo(new GenericItem(QHybridSupport.ITEM_VIBRATION_STRENGTH, String.valueOf(((ConfigurationPutRequest.VibrationStrengthConfigItem) item).getValue())));
            } else if (item instanceof ConfigurationPutRequest.DailyStepGoalConfigItem) {
                device.addDeviceInfo(new GenericItem(QHybridSupport.ITEM_STEP_GOAL, String.valueOf(((ConfigurationPutRequest.DailyStepGoalConfigItem) item).getValue())));
            } else if (item instanceof ConfigurationPutRequest.CurrentStepCountConfigItem) {
                device.addDeviceInfo(new GenericItem(QHybridSupport.ITEM_STEP_COUNT, String.valueOf(((ConfigurationPutRequest.CurrentStepCountConfigItem) item).getValue())));
            } else if (item instanceof ConfigurationPutRequest.TimezoneOffsetConfigItem) {
                device.addDeviceInfo(new GenericItem(QHybridSupport.ITEM_TIMEZONE_OFFSET, String.valueOf(((ConfigurationPutRequest.TimezoneOffsetConfigItem) item).getValue())));
            } else if (item instanceof ConfigurationPutRequest.BatteryConfigItem) {
                device.setBatteryLevel((short) ((ConfigurationPutRequest.BatteryConfigItem) item).getBatteryPercentage());
                device.setBatteryVoltage(((ConfigurationPutRequest.BatteryConfigItem) item).getBatteryVoltage() / 1000.0f);
                GBDeviceEventBatteryInfo batteryInfo = new GBDeviceEventBatteryInfo();
                batteryInfo.level = (short) ((ConfigurationPutRequest.BatteryConfigItem) item).getBatteryPercentage();
                batteryInfo.state = BatteryState.BATTERY_NORMAL;
                getAdapter().getDeviceSupport().handleGBDeviceEvent(batteryInfo);
            } else if (item instanceof ConfigurationPutRequest.HeartRateMeasurementModeItem) {
                device.addDeviceInfo(new GenericItem(QHybridSupport.ITEM_HEART_RATE_MEASUREMENT_MODE, String.valueOf(((ConfigurationPutRequest.HeartRateMeasurementModeItem) item).getValue())));
            }
        }
        device.sendDeviceUpdateIntent(getAdapter().getContext());
        handleConfiguration(items);
    }

    @Override // id.icapps.savera.service.devices.qhybrid.requests.fossil.file.FileLookupRequest
    public void handleFileLookupError(FileLookupRequest.FILE_LOOKUP_ERROR error) {
        if (error == FileLookupRequest.FILE_LOOKUP_ERROR.FILE_EMPTY) {
            C2505GB.toast("config file empty", 1, 3);
            return;
        }
        throw new RuntimeException("strange lookup stuff");
    }

    protected void handleConfiguration(ConfigurationPutRequest.ConfigItem[] items) {
    }
}
