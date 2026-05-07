package id.icapps.savera.service.devices.qhybrid.requests.fossil.configuration;

import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.GenericItem;
import id.icapps.savera.service.devices.qhybrid.QHybridSupport;
import id.icapps.savera.service.devices.qhybrid.adapter.fossil.FossilWatchAdapter;
import id.icapps.savera.service.devices.qhybrid.file.FileHandle;
import id.icapps.savera.service.devices.qhybrid.requests.fossil.configuration.ConfigurationPutRequest;
import id.icapps.savera.service.devices.qhybrid.requests.fossil.file.FileGetRequest;

/* loaded from: classes4.dex */
public class ConfigurationGetRequest extends FileGetRequest {
    public ConfigurationGetRequest(FossilWatchAdapter adapter) {
        super(FileHandle.CONFIGURATION, adapter);
    }

    @Override // id.icapps.savera.service.devices.qhybrid.requests.fossil.file.FileGetRequest
    public void handleFileData(byte[] fileData) {
        GBDevice device = getAdapter().getDeviceSupport().getDevice();
        ConfigurationPutRequest.ConfigItem[] items = ConfigurationPutRequest.parsePayload(fileData);
        for (ConfigurationPutRequest.ConfigItem item : items) {
            if (item instanceof ConfigurationPutRequest.VibrationStrengthConfigItem) {
                device.addDeviceInfo(new GenericItem(QHybridSupport.ITEM_VIBRATION_STRENGTH, String.valueOf(((ConfigurationPutRequest.VibrationStrengthConfigItem) item).getValue())));
            } else if (item instanceof ConfigurationPutRequest.DailyStepGoalConfigItem) {
                device.addDeviceInfo(new GenericItem(QHybridSupport.ITEM_STEP_GOAL, String.valueOf(((ConfigurationPutRequest.DailyStepGoalConfigItem) item).getValue())));
            } else if (item instanceof ConfigurationPutRequest.CurrentStepCountConfigItem) {
                device.addDeviceInfo(new GenericItem(QHybridSupport.ITEM_STEP_COUNT, String.valueOf(((ConfigurationPutRequest.CurrentStepCountConfigItem) item).getValue())));
            } else if (item instanceof ConfigurationPutRequest.TimezoneOffsetConfigItem) {
                device.addDeviceInfo(new GenericItem(QHybridSupport.ITEM_TIMEZONE_OFFSET, String.valueOf(((ConfigurationPutRequest.TimezoneOffsetConfigItem) item).getValue())));
            }
        }
        device.sendDeviceUpdateIntent(getAdapter().getContext());
        handleConfigurationLoaded();
    }

    public void handleConfigurationLoaded() {
    }
}
