package id.icapps.savera.service.devices.casio.gbx100;

import android.bluetooth.BluetoothGatt;
import android.bluetooth.BluetoothGattCharacteristic;
import android.content.SharedPreferences;
import id.icapps.savera.GBApplication;
import id.icapps.savera.activities.devicesettings.DeviceSettingsPreferenceConst;
import id.icapps.savera.devices.casio.CasioConstants;
import id.icapps.savera.service.btle.AbstractBTLEOperation;
import id.icapps.savera.service.btle.TransactionBuilder;
import id.icapps.savera.service.devices.casio.Casio2C2DSupport;
import id.icapps.savera.service.devices.miband.operations.OperationStatus;
import id.icapps.savera.util.BcdUtil;
import java.io.IOException;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes15.dex */
public class GetConfigurationOperation extends AbstractBTLEOperation<CasioGBX100DeviceSupport> {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) GetConfigurationOperation.class);
    private final boolean mFirstConnect;
    private final CasioGBX100DeviceSupport support;

    public GetConfigurationOperation(CasioGBX100DeviceSupport support, boolean firstconnect) {
        super(support);
        this.support = support;
        this.mFirstConnect = firstconnect;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.service.btle.AbstractBTLEOperation
    public void prePerform() throws IOException {
        super.prePerform();
        getDevice().setBusyTask("GetConfigurationOperation starting...");
    }

    @Override // id.icapps.savera.service.btle.AbstractBTLEOperation
    protected void doPerform() throws IOException {
        byte[] command = {Casio2C2DSupport.FEATURE_SETTING_FOR_USER_PROFILE};
        TransactionBuilder builder = performInitialized("getConfiguration");
        builder.setCallback(this);
        this.support.writeAllFeaturesRequest(builder, command);
        builder.queue(getQueue());
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.service.btle.AbstractBTLEOperation
    public void operationFinished() {
        this.operationStatus = OperationStatus.FINISHED;
        unsetBusy();
        if (getDevice() != null) {
            try {
                TransactionBuilder builder = performInitialized("finished operation");
                builder.wait(0);
                builder.setCallback(null);
                builder.queue(getQueue());
            } catch (IOException ex) {
                LOG.info("Error resetting Gatt callback: " + ex.getMessage());
            }
        }
        this.support.onGetConfigurationFinished();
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

    @Override // id.icapps.savera.service.btle.AbstractBTLEOperation, id.icapps.savera.service.btle.GattCallback
    public boolean onCharacteristicChanged(BluetoothGatt gatt, BluetoothGattCharacteristic characteristic) {
        boolean right;
        UUID characteristicUUID = characteristic.getUuid();
        byte[] data = characteristic.getValue();
        if (data.length == 0) {
            return true;
        }
        if (characteristicUUID.equals(CasioConstants.CASIO_ALL_FEATURES_CHARACTERISTIC_UUID)) {
            if (data[0] == 69) {
                if ((data[1] & 1) == 1) {
                }
                right = (data[1] & 2) == 2;
                byte[] compData = new byte[data.length];
                for (int i = 0; i < data.length; i++) {
                    compData[i] = (byte) (~data[i]);
                }
                int fromBcd8 = BcdUtil.fromBcd8(compData[2]) + (BcdUtil.fromBcd8(compData[3]) * 100);
                int fromBcd82 = BcdUtil.fromBcd8(compData[4]) + (BcdUtil.fromBcd8(compData[5]) * 100);
                int fromBcd83 = BcdUtil.fromBcd8(compData[6]) + (BcdUtil.fromBcd8(compData[7]) * 100);
                BcdUtil.fromBcd8(compData[8]);
                BcdUtil.fromBcd8(compData[9]);
                SharedPreferences prefs = GBApplication.getDeviceSpecificSharedPrefs(getDevice().getAddress());
                SharedPreferences.Editor editor = prefs.edit();
                editor.putString(DeviceSettingsPreferenceConst.PREF_WEARLOCATION, right ? "right" : "left");
                editor.apply();
                requestBasicSettings();
                return true;
            }
            if (data[0] == 19) {
                if ((data[1] & 1) == 1) {
                }
                boolean autolight = (data[1] & 4) == 0;
                boolean key_vibration = data[10] == 1;
                right = (2 & data[1]) == 0;
                SharedPreferences prefs2 = GBApplication.getDeviceSpecificSharedPrefs(getDevice().getAddress());
                SharedPreferences.Editor editor2 = prefs2.edit();
                editor2.putBoolean(DeviceSettingsPreferenceConst.PREF_AUTOLIGHT, autolight);
                editor2.putBoolean(DeviceSettingsPreferenceConst.PREF_KEY_VIBRATION, key_vibration);
                editor2.putBoolean(DeviceSettingsPreferenceConst.PREF_OPERATING_SOUNDS, right);
                editor2.apply();
                LOG.info("GetConfigurationOperation finished");
                operationFinished();
                if (this.mFirstConnect) {
                    this.support.syncProfile();
                }
                return true;
            }
        }
        LOG.info("Unhandled characteristic changed: " + characteristicUUID);
        return super.onCharacteristicChanged(gatt, characteristic);
    }

    @Override // id.icapps.savera.service.btle.AbstractBTLEOperation, id.icapps.savera.service.btle.GattCallback
    public boolean onCharacteristicRead(BluetoothGatt gatt, BluetoothGattCharacteristic characteristic, int status) {
        return super.onCharacteristicRead(gatt, characteristic, status);
    }
}
