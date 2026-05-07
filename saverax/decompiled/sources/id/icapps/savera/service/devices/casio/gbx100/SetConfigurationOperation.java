package id.icapps.savera.service.devices.casio.gbx100;

import android.bluetooth.BluetoothGatt;
import android.bluetooth.BluetoothGattCharacteristic;
import android.content.SharedPreferences;
import id.icapps.savera.C1661R;
import id.icapps.savera.GBApplication;
import id.icapps.savera.activities.devicesettings.DeviceSettingsPreferenceConst;
import id.icapps.savera.devices.casio.CasioConstants;
import id.icapps.savera.model.ActivityUser;
import id.icapps.savera.service.btle.AbstractBTLEOperation;
import id.icapps.savera.service.btle.TransactionBuilder;
import id.icapps.savera.service.devices.casio.Casio2C2DSupport;
import id.icapps.savera.service.devices.miband.operations.OperationStatus;
import id.icapps.savera.util.BcdUtil;
import java.io.IOException;
import java.util.Arrays;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import p010j$.time.LocalDate;

/* loaded from: classes15.dex */
public class SetConfigurationOperation extends AbstractBTLEOperation<CasioGBX100DeviceSupport> {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) GetConfigurationOperation.class);
    private final CasioConstants.ConfigurationOption option;
    private final CasioGBX100DeviceSupport support;

    public SetConfigurationOperation(CasioGBX100DeviceSupport support, CasioConstants.ConfigurationOption option) {
        super(support);
        this.support = support;
        this.option = option;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.service.btle.AbstractBTLEOperation
    public void prePerform() throws IOException {
        super.prePerform();
        getDevice().setBusyTask("SetConfigurationOperation starting...");
    }

    @Override // id.icapps.savera.service.btle.AbstractBTLEOperation
    protected void doPerform() throws IOException {
        byte[] command = {Casio2C2DSupport.FEATURE_SETTING_FOR_USER_PROFILE};
        TransactionBuilder builder = performInitialized("getConfiguration");
        builder.setCallback(this);
        this.support.writeAllFeaturesRequest(builder, command);
        builder.queue(getQueue());
    }

    @Override // id.icapps.savera.service.btle.AbstractBTLEOperation, id.icapps.savera.service.btle.GattCallback
    public boolean onCharacteristicChanged(BluetoothGatt gatt, BluetoothGattCharacteristic characteristic) {
        boolean z;
        int i;
        UUID characteristicUUID = characteristic.getUuid();
        byte[] data = characteristic.getValue();
        if (data.length == 0) {
            return true;
        }
        if (characteristicUUID.equals(CasioConstants.CASIO_ALL_FEATURES_CHARACTERISTIC_UUID)) {
            byte[] oldData = new byte[data.length];
            System.arraycopy(data, 0, oldData, 0, data.length);
            if (data[0] == 69) {
                ActivityUser user = new ActivityUser();
                boolean all = this.option == CasioConstants.ConfigurationOption.OPTION_ALL;
                if (this.option == CasioConstants.ConfigurationOption.OPTION_GENDER || all) {
                    if (user.getGender() == 1) {
                        data[1] = (byte) (data[1] & (-2));
                    } else {
                        data[1] = (byte) (data[1] | 1);
                    }
                }
                for (int i2 = 2; i2 < data.length; i2++) {
                    data[i2] = (byte) (~data[i2]);
                }
                if (this.option == CasioConstants.ConfigurationOption.OPTION_HEIGHT || all) {
                    int height = user.getHeightCm();
                    data[2] = BcdUtil.toBcd8(height % 100);
                    data[3] = BcdUtil.toBcd8((height - (height % 100)) / 100);
                }
                if (this.option == CasioConstants.ConfigurationOption.OPTION_WEIGHT || all) {
                    int weight = user.getWeightKg();
                    data[4] = BcdUtil.toBcd8(weight % 100);
                    data[5] = BcdUtil.toBcd8((weight - (weight % 100)) / 100);
                }
                if (this.option == CasioConstants.ConfigurationOption.OPTION_WRIST || all) {
                    String location = GBApplication.getDeviceSpecificSharedPrefs(getDevice().getAddress()).getString(DeviceSettingsPreferenceConst.PREF_WEARLOCATION, "left");
                    if (location == "right") {
                        data[1] = (byte) (data[1] | 2);
                    } else {
                        data[1] = (byte) (data[1] & (-3));
                    }
                }
                if (this.option == CasioConstants.ConfigurationOption.OPTION_BIRTHDAY || all) {
                    LocalDate dateOfBirth = user.getDateOfBirth();
                    int year = dateOfBirth.getYear();
                    int month = dateOfBirth.getMonthValue();
                    int day = dateOfBirth.getDayOfMonth();
                    data[6] = BcdUtil.toBcd8(year % 100);
                    data[7] = BcdUtil.toBcd8((year - (year % 100)) / 100);
                    data[8] = BcdUtil.toBcd8(month);
                    data[9] = BcdUtil.toBcd8(day);
                }
                for (int i3 = 2; i3 < data.length; i3++) {
                    data[i3] = (byte) (~data[i3]);
                }
                int i4 = 0;
                while (true) {
                    if (i4 >= 8) {
                        i = 1;
                        break;
                    }
                    if (data[i4] == oldData[i4]) {
                        i4++;
                    } else {
                        i = 0;
                        break;
                    }
                }
                if (i != 0) {
                    LOG.info("No configuration update required");
                    requestTargetSettings();
                } else {
                    try {
                        TransactionBuilder builder = performInitialized("setConfiguration");
                        builder.setCallback(this);
                        this.support.writeAllFeatures(builder, data);
                        builder.queue(getQueue());
                    } catch (IOException e) {
                        LOG.info("Error writing configuration to Casio watch");
                    }
                }
                return true;
            }
            if (data[0] == 67) {
                ActivityUser user2 = new ActivityUser();
                boolean all2 = this.option == CasioConstants.ConfigurationOption.OPTION_ALL;
                if (this.option == CasioConstants.ConfigurationOption.OPTION_STEP_GOAL || all2) {
                    int steps = user2.getStepsGoal();
                    data[1] = (byte) (steps & 255);
                    data[2] = (byte) ((steps >> 8) & 255);
                }
                if (this.option == CasioConstants.ConfigurationOption.OPTION_DISTANCE_GOAL || all2) {
                    int distance = (user2.getDistanceGoalMeters() * 30) / 100;
                    data[6] = (byte) (distance & 255);
                    data[7] = (byte) ((distance >> 8) & 255);
                }
                if (this.option == CasioConstants.ConfigurationOption.OPTION_ACTIVITY_GOAL || all2) {
                    int time = user2.getActiveTimeGoalMinutes() * 30;
                    data[9] = (byte) (time & 255);
                    data[10] = (byte) ((time >> 8) & 255);
                }
                if (Arrays.equals(oldData, data)) {
                    LOG.info("No configuration update required");
                    requestBasicSettings();
                } else {
                    try {
                        TransactionBuilder builder2 = performInitialized("setConfiguration");
                        builder2.setCallback(this);
                        this.support.writeAllFeatures(builder2, data);
                        builder2.queue(getQueue());
                    } catch (IOException e2) {
                        LOG.info("Error writing configuration to Casio watch");
                    }
                }
                return true;
            }
            if (data[0] == 19) {
                SharedPreferences sharedPreferences = GBApplication.getDeviceSpecificSharedPrefs(getDevice().getAddress());
                String timeformat = GBApplication.getDevicePrefs(getDevice()).getTimeFormat();
                if (timeformat.equals(getContext().getString(C1661R.string.p_timeformat_24h))) {
                    data[1] = (byte) (data[1] | 1);
                } else {
                    data[1] = (byte) (data[1] & (-2));
                }
                boolean autolight = sharedPreferences.getBoolean(DeviceSettingsPreferenceConst.PREF_AUTOLIGHT, false);
                if (autolight) {
                    data[1] = (byte) (data[1] & (-5));
                } else {
                    data[1] = (byte) (data[1] | 4);
                }
                boolean key_vibration = sharedPreferences.getBoolean(DeviceSettingsPreferenceConst.PREF_KEY_VIBRATION, true);
                if (key_vibration) {
                    data[10] = 1;
                    z = false;
                } else {
                    z = false;
                    data[10] = 0;
                }
                boolean operating_sounds = sharedPreferences.getBoolean(DeviceSettingsPreferenceConst.PREF_OPERATING_SOUNDS, z);
                if (operating_sounds) {
                    data[1] = (byte) (data[1] & (-3));
                } else {
                    data[1] = (byte) (data[1] | 2);
                }
                if (Arrays.equals(oldData, data)) {
                    LOG.info("No configuration update required");
                    operationFinished();
                } else {
                    try {
                        TransactionBuilder builder3 = performInitialized("setConfiguration");
                        builder3.setCallback(this);
                        this.support.writeAllFeatures(builder3, data);
                        builder3.queue(getQueue());
                    } catch (IOException e3) {
                        LOG.info("Error writing configuration to Casio watch");
                    }
                }
                return true;
            }
        }
        LOG.info("Unhandled characteristic changed: " + characteristicUUID);
        return super.onCharacteristicChanged(gatt, characteristic);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.service.btle.AbstractBTLEOperation
    public void operationFinished() {
        LOG.info("SetConfigurationOperation finished");
        unsetBusy();
        this.operationStatus = OperationStatus.FINISHED;
        if (getDevice() != null) {
            try {
                TransactionBuilder builder = performInitialized("finished operation");
                builder.setCallback(null);
                builder.wait(0);
                builder.queue(getQueue());
            } catch (IOException ex) {
                LOG.info("Error resetting Gatt callback: " + ex.getMessage());
            }
        }
    }

    private void requestBasicSettings() {
        byte[] command = {19};
        try {
            TransactionBuilder builder = performInitialized("getConfiguration");
            builder.setCallback(this);
            this.support.writeAllFeaturesRequest(builder, command);
            builder.queue(getQueue());
        } catch (IOException e) {
            LOG.info("Error requesting Casio configuration");
        }
    }

    private void requestTargetSettings() {
        byte[] command = {67};
        try {
            TransactionBuilder builder = performInitialized("getConfiguration");
            builder.setCallback(this);
            this.support.writeAllFeaturesRequest(builder, command);
            builder.queue(getQueue());
        } catch (IOException e) {
            LOG.info("Error requesting Casio configuration");
        }
    }

    @Override // id.icapps.savera.service.btle.AbstractBTLEOperation, id.icapps.savera.service.btle.GattCallback
    public boolean onCharacteristicWrite(BluetoothGatt gatt, BluetoothGattCharacteristic characteristic, int status) {
        UUID characteristicUUID = characteristic.getUuid();
        byte[] data = characteristic.getValue();
        if (data.length == 0) {
            return true;
        }
        if (characteristicUUID.equals(CasioConstants.CASIO_ALL_FEATURES_CHARACTERISTIC_UUID)) {
            if (data[0] == 69) {
                requestTargetSettings();
                return true;
            }
            if (data[0] == 67) {
                requestBasicSettings();
                return true;
            }
            if (data[0] == 19) {
                operationFinished();
                return true;
            }
        }
        return super.onCharacteristicWrite(gatt, characteristic, status);
    }
}
