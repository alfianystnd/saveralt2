package id.icapps.savera.service.devices.casio.gbx100;

import android.bluetooth.BluetoothGatt;
import android.bluetooth.BluetoothGattCharacteristic;
import id.icapps.savera.devices.casio.CasioConstants;
import id.icapps.savera.devices.huawei.packets.P2P;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.service.btle.AbstractBTLEOperation;
import id.icapps.savera.service.btle.TransactionBuilder;
import id.icapps.savera.service.btle.actions.SetDeviceStateAction;
import id.icapps.savera.service.devices.casio.Casio2C2DSupport;
import java.io.IOException;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import p010j$.time.ZonedDateTime;

/* loaded from: classes15.dex */
public class InitOperation extends AbstractBTLEOperation<CasioGBX100DeviceSupport> {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) InitOperation.class);
    private final TransactionBuilder builder;
    private final boolean mFirstConnect;
    private final boolean mNeedsGetConfiguration;
    private boolean mWriteAllFeaturesInitPending;
    private final CasioGBX100DeviceSupport support;

    public InitOperation(CasioGBX100DeviceSupport support, TransactionBuilder builder, boolean firstConnect, boolean needsGetConfiguration) {
        super(support);
        this.mWriteAllFeaturesInitPending = false;
        this.builder = builder;
        this.support = support;
        this.mFirstConnect = firstConnect;
        this.mNeedsGetConfiguration = needsGetConfiguration;
        LOG.info("mFirstConnect: " + this.mFirstConnect);
        builder.setCallback(this);
    }

    private void writeAllFeaturesRequest(byte[] arr) {
        try {
            TransactionBuilder builder = createTransactionBuilder("writeAllFeaturesRequest");
            builder.setCallback(this);
            this.support.writeAllFeaturesRequest(builder, arr);
            this.support.performImmediately(builder);
        } catch (IOException e) {
            LOG.error("Error writing all features: " + e.getMessage());
        }
    }

    private void writeAllFeatures(byte[] arr) {
        try {
            TransactionBuilder builder = createTransactionBuilder("writeAllFeatures");
            builder.setCallback(this);
            this.support.writeAllFeatures(builder, arr);
            this.support.performImmediately(builder);
        } catch (IOException e) {
            LOG.error("Error writing all features: " + e.getMessage());
        }
    }

    private void writeAllFeaturesInit(TransactionBuilder builder) {
        byte[] arr = {0, 1};
        this.mWriteAllFeaturesInitPending = true;
        if (builder != null) {
            this.support.writeAllFeatures(builder, arr);
        } else {
            writeAllFeatures(arr);
        }
    }

    private void writeAllFeaturesInit() {
        writeAllFeaturesInit(null);
    }

    private void requestWatchName(TransactionBuilder builder) {
        this.support.writeAllFeaturesRequest(builder, new byte[]{35});
    }

    private void requestWatchName() {
        writeAllFeaturesRequest(new byte[]{35});
    }

    private void requestBleConfiguration() {
        writeAllFeaturesRequest(new byte[]{16});
    }

    private void requestBleSettings() {
        writeAllFeaturesRequest(new byte[]{17});
    }

    private void requestAdvertisingParameters() {
        writeAllFeaturesRequest(new byte[]{Casio2C2DSupport.FEATURE_ADVERTISE_PARAMETER_MANAGER});
    }

    private void requestConnectionParameters() {
        writeAllFeaturesRequest(new byte[]{58});
    }

    private void requestModuleId() {
        writeAllFeaturesRequest(new byte[]{38});
    }

    private void requestWatchCondition() {
        writeAllFeaturesRequest(new byte[]{40});
    }

    private void requestVersionInformation() {
        writeAllFeaturesRequest(new byte[]{32});
    }

    private void requestDstWatchState() {
        writeAllFeaturesRequest(new byte[]{29});
    }

    private void requestDstSetting() {
        writeAllFeaturesRequest(new byte[]{30});
    }

    private void writeAppInformation() {
        byte[] arr = new byte[12];
        arr[0] = 34;
        for (int i = 0; i < 10; i++) {
            arr[i + 1] = (byte) (i & 255);
        }
        arr[11] = 2;
        writeAllFeatures(arr);
    }

    private void writeBleSettings(byte[] data) {
        if (data.length < 14) {
            return;
        }
        data[12] = Byte.MIN_VALUE;
        data[13] = 30;
        writeAllFeatures(data);
    }

    private void writeAdvertisingParameters() {
        byte[] arr = {Casio2C2DSupport.FEATURE_ADVERTISE_PARAMETER_MANAGER, 80, 0, 10, 64, 1, 5, 5, 64, 6, 10, 2, -96, 0, 5, 64, 1, 5, 28, 0};
        writeAllFeatures(arr);
    }

    private void writeConnectionParameters() {
        byte[] arr = {58, 0, P2P.f534id, 1, 64, 1, 4, 0, -36, 5};
        writeAllFeatures(arr);
    }

    private void enableAllFeatures(boolean enable) {
        try {
            TransactionBuilder builder = createTransactionBuilder("notifyAllFeatures");
            builder.setCallback(this);
            enableAllFeatures(builder, enable);
            this.support.performImmediately(builder);
        } catch (IOException e) {
            LOG.error("Error setting notification value on all features: " + e.getMessage());
        }
    }

    private void enableAllFeatures(TransactionBuilder builder, boolean enable) {
        builder.notify(getCharacteristic(CasioConstants.CASIO_ALL_FEATURES_CHARACTERISTIC_UUID), enable);
    }

    @Override // id.icapps.savera.service.btle.AbstractBTLEOperation
    protected void doPerform() throws IOException {
        this.builder.add(new SetDeviceStateAction(getDevice(), GBDevice.State.INITIALIZING, getContext()));
        enableAllFeatures(this.builder, true);
        requestWatchName(this.builder);
    }

    @Override // id.icapps.savera.service.btle.AbstractBTLEOperation
    public TransactionBuilder performInitialized(String taskName) throws IOException {
        throw new UnsupportedOperationException("This IS the initialization class, you cannot call this method");
    }

    @Override // id.icapps.savera.service.btle.AbstractBTLEOperation, id.icapps.savera.service.btle.GattCallback
    public boolean onCharacteristicChanged(BluetoothGatt gatt, BluetoothGattCharacteristic characteristic) {
        UUID characteristicUUID = characteristic.getUuid();
        byte[] data = characteristic.getValue();
        if (data.length == 0) {
            return true;
        }
        if (this.mWriteAllFeaturesInitPending) {
            getQueue().abortCurrentTransaction();
            this.mWriteAllFeaturesInitPending = false;
        }
        if (characteristicUUID.equals(CasioConstants.CASIO_ALL_FEATURES_CHARACTERISTIC_UUID)) {
            if (data[0] == 35) {
                LOG.debug("Got watch name, requesting BLE features; should write CASIO_APP_INFORMATION");
                writeAppInformation();
                if (this.mFirstConnect) {
                    requestBleConfiguration();
                }
            } else if (data[0] == 16) {
                LOG.debug("Got BLE features, requesting BLE settings");
                requestBleSettings();
            } else if (data[0] == 17) {
                LOG.debug("Got BLE settings, requesting advertisement parameters; should write BLE settings");
                writeBleSettings(data);
                requestAdvertisingParameters();
            } else if (data[0] == 59) {
                LOG.debug("Got advertisement parameters, requesting connection parameters; should write advertisement parameters");
                writeAdvertisingParameters();
                requestConnectionParameters();
            } else if (data[0] == 58) {
                LOG.debug("Got connection parameters, requesting module ID; should write connection parameters");
                writeConnectionParameters();
                requestModuleId();
            } else if (data[0] == 38) {
                LOG.debug("Got module ID, requesting watch condition");
                requestWatchCondition();
            } else if (data[0] == 40) {
                LOG.debug("Got watch condition, requesting version information");
                requestVersionInformation();
            } else if (data[0] == 32) {
                LOG.debug("Got version information, requesting DST watch state");
                requestDstWatchState();
            } else if (data[0] == 29) {
                LOG.debug("Got DST watch state, requesting DST setting; should write DST watch state");
                requestDstSetting();
            } else if (data[0] == 30) {
                LOG.debug("Got DST setting, waiting...; should write DST setting and location and radio information");
            } else if (data[0] == 71) {
                if (data[1] == 2) {
                    LOG.debug("We need to bond here. This is actually the request for the link loss service.");
                    try {
                        TransactionBuilder builder = createTransactionBuilder("writeCurrentTime");
                        this.support.writeCurrentTime(builder, ZonedDateTime.now());
                        writeAllFeaturesInit(builder);
                        this.support.performImmediately(builder);
                    } catch (IOException e) {
                        LOG.error("Error setting device to initialized: " + e.getMessage());
                    }
                } else if (data[1] == 1) {
                    this.support.setInitialized();
                }
            } else if (data[0] == 61) {
                LOG.info("Init operation done.");
                this.support.setInitialized();
                if (this.mFirstConnect) {
                    this.support.disconnect();
                    this.support.reconnectDelayed();
                } else if (this.mNeedsGetConfiguration) {
                    this.support.onReadConfiguration(null);
                } else {
                    this.support.syncProfile();
                }
            }
            return true;
        }
        LOG.info("Unhandled characteristic changed: " + characteristicUUID);
        return super.onCharacteristicChanged(gatt, characteristic);
    }

    @Override // id.icapps.savera.service.btle.AbstractBTLEOperation, id.icapps.savera.service.btle.GattCallback
    public boolean onCharacteristicRead(BluetoothGatt gatt, BluetoothGattCharacteristic characteristic, int status) {
        return super.onCharacteristicRead(gatt, characteristic, status);
    }
}
