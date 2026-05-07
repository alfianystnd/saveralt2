package id.icapps.savera.service.btle;

import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothGatt;
import android.bluetooth.BluetoothGattCharacteristic;
import android.bluetooth.BluetoothGattDescriptor;
import android.bluetooth.BluetoothGattService;
import android.content.Context;
import id.icapps.savera.Logging;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.service.AbstractDeviceSupport;
import id.icapps.savera.service.btle.actions.CheckInitializedAction;
import id.icapps.savera.service.btle.profiles.AbstractBleProfile;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes11.dex */
public abstract class AbstractBTLEDeviceSupport extends AbstractDeviceSupport implements GattCallback, GattServerCallback {
    public static final String BASE_UUID = "0000%s-0000-1000-8000-00805f9b34fb";
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) AbstractBTLEDeviceSupport.class);
    private final Logger logger;
    private Map<UUID, BluetoothGattCharacteristic> mAvailableCharacteristics;
    private BtLEQueue mQueue;
    private int mMTU = 23;
    private final Set<UUID> mSupportedServices = new HashSet(4);
    private final Set<BluetoothGattService> mSupportedServerServices = new HashSet(4);
    private final List<AbstractBleProfile<?>> mSupportedProfiles = new ArrayList();
    private final Object characteristicsMonitor = new Object();
    private BleIntentApi bleApi = null;

    public AbstractBTLEDeviceSupport(Logger logger) {
        this.logger = logger;
        if (logger == null) {
            throw new IllegalArgumentException("logger must not be null");
        }
    }

    @Override // id.icapps.savera.service.DeviceSupport
    public boolean connect() {
        if (this.mQueue == null) {
            this.mQueue = new BtLEQueue(getBluetoothAdapter(), getDevice(), this, this, getContext(), this.mSupportedServerServices);
            if (this.bleApi != null) {
                this.bleApi.setQueue(this.mQueue);
            }
            this.mQueue.setAutoReconnect(getAutoReconnect());
            this.mQueue.setScanReconnect(getScanReconnect());
            this.mQueue.setImplicitGattCallbackModify(getImplicitCallbackModify());
            this.mQueue.setSendWriteRequestResponse(getSendWriteRequestResponse());
        }
        return this.mQueue.connect();
    }

    public void disconnect() {
        if (this.mQueue != null) {
            this.mQueue.disconnect();
        }
    }

    public BleIntentApi getBleApi() {
        return this.bleApi;
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSendConfiguration(String config) {
        if (this.bleApi != null) {
            this.bleApi.onSendConfiguration(config);
        }
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.service.DeviceSupport
    public void setContext(GBDevice gbDevice, BluetoothAdapter btAdapter, Context context) {
        super.setContext(gbDevice, btAdapter, context);
        if (BleIntentApi.isEnabled(gbDevice)) {
            this.bleApi = new BleIntentApi(context, gbDevice);
            this.bleApi.handleBLEApiPrefs();
        }
    }

    public boolean getImplicitCallbackModify() {
        return false;
    }

    public boolean getSendWriteRequestResponse() {
        return true;
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.service.DeviceSupport
    public void setAutoReconnect(boolean enable) {
        super.setAutoReconnect(enable);
        if (this.mQueue != null) {
            this.mQueue.setAutoReconnect(enable);
        }
    }

    protected TransactionBuilder initializeDevice(TransactionBuilder builder) {
        return builder;
    }

    @Override // id.icapps.savera.service.DeviceSupport
    public void dispose() {
        if (this.mQueue != null) {
            this.mQueue.dispose();
            this.mQueue = null;
        }
        if (this.bleApi != null) {
            this.bleApi.dispose();
        }
    }

    public TransactionBuilder createTransactionBuilder(String taskName) {
        return new TransactionBuilder(taskName);
    }

    public TransactionBuilder performInitialized(String taskName) throws IOException {
        if (!isConnected()) {
            LOG.debug("Connecting to device for {}", taskName);
            if (!connect()) {
                throw new IOException("1: Unable to connect to device: " + getDevice());
            }
        }
        if (!isInitialized()) {
            LOG.debug("Initializing device for {}", taskName);
            TransactionBuilder builder = createTransactionBuilder("Initialize device");
            builder.add(new CheckInitializedAction(this.gbDevice));
            initializeDevice(builder).queue(getQueue());
        }
        return createTransactionBuilder(taskName);
    }

    public ServerTransactionBuilder createServerTransactionBuilder(String taskName) {
        return new ServerTransactionBuilder(taskName);
    }

    public ServerTransactionBuilder performServer(String taskName) throws IOException {
        if (!isConnected() && !connect()) {
            throw new IOException("1: Unable to connect to device: " + getDevice());
        }
        return createServerTransactionBuilder(taskName);
    }

    public void performConnected(Transaction transaction) throws IOException {
        if (!isConnected() && !connect()) {
            throw new IOException("2: Unable to connect to device: " + getDevice());
        }
        getQueue().add(transaction);
    }

    public void performImmediately(TransactionBuilder builder) throws IOException {
        if (!isConnected()) {
            throw new IOException("Not connected to device: " + getDevice());
        }
        getQueue().insert(builder.getTransaction());
    }

    public BtLEQueue getQueue() {
        return this.mQueue;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void addSupportedService(UUID aSupportedService) {
        this.mSupportedServices.add(aSupportedService);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void addSupportedProfile(AbstractBleProfile<?> profile) {
        this.mSupportedProfiles.add(profile);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void addSupportedServerService(BluetoothGattService service) {
        this.mSupportedServerServices.add(service);
    }

    public BluetoothGattCharacteristic getCharacteristic(UUID uuid) {
        synchronized (this.characteristicsMonitor) {
            if (this.mAvailableCharacteristics == null) {
                return null;
            }
            return this.mAvailableCharacteristics.get(uuid);
        }
    }

    private void gattServicesDiscovered(List<BluetoothGattService> discoveredGattServices) {
        if (discoveredGattServices == null) {
            this.logger.warn("No gatt services discovered: null!");
            return;
        }
        Set<UUID> supportedServices = getSupportedServices();
        Map<UUID, BluetoothGattCharacteristic> newCharacteristics = new HashMap<>();
        for (BluetoothGattService service : discoveredGattServices) {
            if (this.bleApi != null) {
                this.bleApi.addService(service);
            }
            if (supportedServices.contains(service.getUuid())) {
                this.logger.debug("discovered supported service: {}: {}", BleNamesResolver.resolveServiceName(service.getUuid().toString()), service.getUuid());
                List<BluetoothGattCharacteristic> characteristics = service.getCharacteristics();
                if (characteristics == null || characteristics.isEmpty()) {
                    this.logger.warn("Supported LE service {} did not return any characteristics", service.getUuid());
                } else {
                    HashMap<UUID, BluetoothGattCharacteristic> intmAvailableCharacteristics = new HashMap<>(characteristics.size());
                    for (BluetoothGattCharacteristic characteristic : characteristics) {
                        intmAvailableCharacteristics.put(characteristic.getUuid(), characteristic);
                        this.logger.info("    characteristic: {}: {}", BleNamesResolver.resolveCharacteristicName(characteristic.getUuid().toString()), characteristic.getUuid());
                    }
                    newCharacteristics.putAll(intmAvailableCharacteristics);
                    synchronized (this.characteristicsMonitor) {
                        this.mAvailableCharacteristics = newCharacteristics;
                    }
                }
            } else {
                this.logger.debug("discovered unsupported service: {}: {}", BleNamesResolver.resolveServiceName(service.getUuid().toString()), service.getUuid());
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public Set<UUID> getSupportedServices() {
        return this.mSupportedServices;
    }

    public void logMessageContent(byte[] value) {
        this.logger.info("RECEIVED DATA WITH LENGTH: {}", value != null ? Integer.valueOf(value.length) : "(null)");
        Logging.logBytes(this.logger, value);
    }

    @Override // id.icapps.savera.service.btle.GattCallback
    public void onConnectionStateChange(BluetoothGatt gatt, int status, int newState) {
        for (AbstractBleProfile<?> profile : this.mSupportedProfiles) {
            profile.onConnectionStateChange(gatt, status, newState);
        }
    }

    @Override // id.icapps.savera.service.btle.GattCallback
    public void onServicesDiscovered(BluetoothGatt gatt) {
        gattServicesDiscovered(gatt.getServices());
        if (getDevice().getState().compareTo(GBDevice.State.INITIALIZING) >= 0) {
            this.logger.warn("Services discovered, but device state is already " + getDevice().getState() + " for device: " + getDevice() + ", so ignoring");
            return;
        }
        TransactionBuilder builder = createTransactionBuilder("Initializing device");
        if (this.bleApi != null) {
            this.bleApi.initializeDevice(builder);
        }
        initializeDevice(builder).queue(getQueue());
    }

    @Override // id.icapps.savera.service.btle.GattCallback
    public boolean onCharacteristicRead(BluetoothGatt gatt, BluetoothGattCharacteristic characteristic, int status) {
        if (this.bleApi != null) {
            this.bleApi.onCharacteristicChanged(characteristic);
        }
        for (AbstractBleProfile<?> profile : this.mSupportedProfiles) {
            if (profile.onCharacteristicRead(gatt, characteristic, status)) {
                return true;
            }
        }
        return false;
    }

    @Override // id.icapps.savera.service.btle.GattCallback
    public boolean onCharacteristicWrite(BluetoothGatt gatt, BluetoothGattCharacteristic characteristic, int status) {
        for (AbstractBleProfile<?> profile : this.mSupportedProfiles) {
            if (profile.onCharacteristicWrite(gatt, characteristic, status)) {
                return true;
            }
        }
        return false;
    }

    @Override // id.icapps.savera.service.btle.GattCallback
    public boolean onDescriptorRead(BluetoothGatt gatt, BluetoothGattDescriptor descriptor, int status) {
        for (AbstractBleProfile<?> profile : this.mSupportedProfiles) {
            if (profile.onDescriptorRead(gatt, descriptor, status)) {
                return true;
            }
        }
        return false;
    }

    @Override // id.icapps.savera.service.btle.GattCallback
    public boolean onDescriptorWrite(BluetoothGatt gatt, BluetoothGattDescriptor descriptor, int status) {
        for (AbstractBleProfile<?> profile : this.mSupportedProfiles) {
            if (profile.onDescriptorWrite(gatt, descriptor, status)) {
                return true;
            }
        }
        return false;
    }

    public boolean onCharacteristicChanged(BluetoothGatt gatt, BluetoothGattCharacteristic characteristic) {
        if (this.bleApi != null) {
            this.bleApi.onCharacteristicChanged(characteristic);
        }
        for (AbstractBleProfile<?> profile : this.mSupportedProfiles) {
            if (profile.onCharacteristicChanged(gatt, characteristic)) {
                return true;
            }
        }
        return false;
    }

    @Override // id.icapps.savera.service.btle.GattCallback
    public void onReadRemoteRssi(BluetoothGatt gatt, int rssi, int status) {
        for (AbstractBleProfile<?> profile : this.mSupportedProfiles) {
            profile.onReadRemoteRssi(gatt, rssi, status);
        }
    }

    @Override // id.icapps.savera.service.btle.GattCallback
    public void onMtuChanged(BluetoothGatt gatt, int mtu, int status) {
        this.mMTU = mtu;
    }

    @Override // id.icapps.savera.service.btle.GattServerCallback
    public void onConnectionStateChange(BluetoothDevice device, int status, int newState) {
    }

    @Override // id.icapps.savera.service.btle.GattServerCallback
    public boolean onCharacteristicReadRequest(BluetoothDevice device, int requestId, int offset, BluetoothGattCharacteristic characteristic) {
        return false;
    }

    @Override // id.icapps.savera.service.btle.GattServerCallback
    public boolean onCharacteristicWriteRequest(BluetoothDevice device, int requestId, BluetoothGattCharacteristic characteristic, boolean preparedWrite, boolean responseNeeded, int offset, byte[] value) {
        return false;
    }

    @Override // id.icapps.savera.service.btle.GattServerCallback
    public boolean onDescriptorReadRequest(BluetoothDevice device, int requestId, int offset, BluetoothGattDescriptor descriptor) {
        return false;
    }

    @Override // id.icapps.savera.service.btle.GattServerCallback
    public boolean onDescriptorWriteRequest(BluetoothDevice device, int requestId, BluetoothGattDescriptor descriptor, boolean preparedWrite, boolean responseNeeded, int offset, byte[] value) {
        return false;
    }

    public int getMTU() {
        return this.mMTU;
    }
}
