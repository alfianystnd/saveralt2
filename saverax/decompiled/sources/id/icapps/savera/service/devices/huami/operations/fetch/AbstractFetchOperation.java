package id.icapps.savera.service.devices.huami.operations.fetch;

import android.bluetooth.BluetoothGatt;
import android.bluetooth.BluetoothGattCharacteristic;
import android.content.SharedPreferences;
import id.icapps.savera.C1661R;
import id.icapps.savera.GBApplication;
import id.icapps.savera.Logging;
import id.icapps.savera.devices.huami.HuamiCoordinator;
import id.icapps.savera.devices.huami.HuamiService;
import id.icapps.savera.service.btle.BLETypeConversions;
import id.icapps.savera.service.btle.TransactionBuilder;
import id.icapps.savera.service.btle.actions.SetDeviceBusyAction;
import id.icapps.savera.service.devices.huami.AbstractHuamiOperation;
import id.icapps.savera.service.devices.huami.HuamiSupport;
import id.icapps.savera.service.devices.huami.zeppos.ZeppOsSupport;
import id.icapps.savera.util.C2505GB;
import id.icapps.savera.util.CheckSums;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.text.DateFormat;
import java.util.Arrays;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes9.dex */
public abstract class AbstractFetchOperation extends AbstractHuamiOperation {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) AbstractFetchOperation.class);
    protected final ByteArrayOutputStream buffer;
    protected BluetoothGattCharacteristic characteristicActivityData;
    protected BluetoothGattCharacteristic characteristicFetch;
    protected int expectedDataLength;
    protected int fetchCount;
    protected byte lastPacketCounter;
    protected boolean operationValid;
    protected Calendar startTimestamp;

    protected abstract String getLastSyncTimeKey();

    protected abstract boolean processBufferedData();

    protected abstract void startFetching(TransactionBuilder transactionBuilder);

    protected abstract String taskDescription();

    public AbstractFetchOperation(HuamiSupport support) {
        super(support);
        this.expectedDataLength = 0;
        this.buffer = new ByteArrayOutputStream(1024);
        this.operationValid = true;
    }

    @Override // id.icapps.savera.service.devices.miband.operations.AbstractMiBandOperation
    protected void enableNeededNotifications(TransactionBuilder builder, boolean enable) {
        if (!enable) {
            builder.notify(this.characteristicFetch, false);
            builder.notify(this.characteristicActivityData, false);
        }
    }

    @Override // id.icapps.savera.service.btle.AbstractBTLEOperation
    protected void doPerform() throws IOException {
        startFetching();
    }

    protected void startFetching() throws IOException {
        this.expectedDataLength = 0;
        this.lastPacketCounter = (byte) -1;
        TransactionBuilder builder = performInitialized(getName());
        if (this.fetchCount == 0) {
            builder.add(new SetDeviceBusyAction(getDevice(), taskDescription(), getContext()));
        }
        this.fetchCount++;
        this.characteristicActivityData = getCharacteristic(HuamiService.UUID_CHARACTERISTIC_5_ACTIVITY_DATA);
        builder.notify(this.characteristicActivityData, false);
        this.characteristicFetch = getCharacteristic(HuamiService.UUID_UNKNOWN_CHARACTERISTIC4);
        builder.notify(this.characteristicFetch, true);
        startFetching(builder);
        builder.queue(getQueue());
    }

    @Override // id.icapps.savera.service.btle.AbstractBTLEOperation, id.icapps.savera.service.btle.GattCallback
    public boolean onCharacteristicChanged(BluetoothGatt gatt, BluetoothGattCharacteristic characteristic) {
        UUID characteristicUUID = characteristic.getUuid();
        if (HuamiService.UUID_CHARACTERISTIC_5_ACTIVITY_DATA.equals(characteristicUUID)) {
            handleActivityData(characteristic.getValue());
            return true;
        }
        if (HuamiService.UUID_UNKNOWN_CHARACTERISTIC4.equals(characteristicUUID)) {
            handleActivityMetadata(characteristic.getValue());
            return true;
        }
        return super.onCharacteristicChanged(gatt, characteristic);
    }

    /* JADX WARN: Multi-variable type inference failed */
    protected final void onOperationFinished() {
        AbstractFetchOperation nextFetchOperation = ((HuamiSupport) getSupport()).getNextFetchOperation();
        if (nextFetchOperation != null) {
            LOG.debug("Performing next operation {}", nextFetchOperation.getName());
            try {
                nextFetchOperation.perform();
                return;
            } catch (IOException e) {
                C2505GB.toast(getContext(), "Failed to run next fetch operation", 0, 3, e);
                return;
            }
        }
        LOG.debug("All operations finished");
        C2505GB.updateTransferNotification(null, "", false, 100, getContext());
        C2505GB.signalActivityDataFinish(getDevice());
        operationFinished();
        unsetBusy();
    }

    protected boolean validChecksum(int crc32) {
        return crc32 == CheckSums.getCRC32(this.buffer.toByteArray());
    }

    /* JADX WARN: Multi-variable type inference failed */
    protected void handleActivityData(byte[] value) {
        LOG.debug("{} data: {}", getName(), Logging.formatBytes(value));
        if (!isOperationRunning()) {
            LOG.error("ignoring {} notification because operation is not running. Data length: {}", getName(), Integer.valueOf(value.length));
            ((HuamiSupport) getSupport()).logMessageContent(value);
        } else if (((byte) (this.lastPacketCounter + 1)) == value[0]) {
            this.lastPacketCounter = (byte) (this.lastPacketCounter + 1);
            bufferActivityData(value);
        } else {
            C2505GB.toast("Error " + getName() + ", invalid package counter: " + ((int) value[0]) + ", last was: " + ((int) this.lastPacketCounter), 1, 3);
            this.operationValid = false;
        }
    }

    protected void bufferActivityData(byte[] value) {
        this.buffer.write(value, 1, value.length - 1);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    /* JADX WARN: Multi-variable type inference failed */
    public void startFetching(TransactionBuilder builder, byte fetchType, GregorianCalendar sinceWhen) {
        HuamiSupport support = (HuamiSupport) getSupport();
        byte[] fetchBytes = BLETypeConversions.join(new byte[]{1, fetchType}, support.getTimeBytes(sinceWhen, support.getFetchOperationsTimeUnit()));
        builder.write(this.characteristicFetch, fetchBytes);
    }

    private void handleActivityMetadata(byte[] value) {
        if (value.length < 3) {
            LOG.warn("Activity metadata too short: {}", Logging.formatBytes(value));
            onOperationFinished();
            return;
        }
        if (value[0] != 16) {
            LOG.warn("Activity metadata not a response: {}", Logging.formatBytes(value));
            onOperationFinished();
            return;
        }
        switch (value[1]) {
            case 1:
                handleStartDateResponse(value);
                return;
            case 2:
                handleFetchDataResponse(value);
                return;
            case 3:
                LOG.info("Got reply to COMMAND_ACK_ACTIVITY_DATA");
                onOperationFinished();
                return;
            default:
                LOG.warn("Unexpected activity metadata: {}", Logging.formatBytes(value));
                onOperationFinished();
                return;
        }
    }

    /* JADX WARN: Multi-variable type inference failed */
    private void handleStartDateResponse(byte[] value) {
        if (value[2] != 1) {
            LOG.warn("Start date unsuccessful response: {}", Logging.formatBytes(value));
            onOperationFinished();
            return;
        }
        if (value.length != 15 && value.length != 16 && value[15] != 0) {
            LOG.warn("Start date response length: {}", Logging.formatBytes(value));
            onOperationFinished();
            return;
        }
        this.expectedDataLength = BLETypeConversions.toUint32(Arrays.copyOfRange(value, 3, 7));
        Calendar startTimestamp = ((HuamiSupport) getSupport()).fromTimeBytes(Arrays.copyOfRange(value, 7, value.length));
        if (this.expectedDataLength == 0) {
            LOG.info("No data to fetch since {}", startTimestamp.getTime());
            sendAck(true);
            return;
        }
        setStartTimestamp(startTimestamp);
        LOG.info("Will transfer {} packets since {}", Integer.valueOf(this.expectedDataLength), startTimestamp.getTime());
        C2505GB.updateTransferNotification(taskDescription(), getContext().getString(C1661R.string.FetchActivityOperation_about_to_transfer_since, DateFormat.getDateTimeInstance().format(startTimestamp.getTime())), true, 0, getContext());
        TransactionBuilder step2builder = createTransactionBuilder(getName() + " Step 2");
        step2builder.notify(this.characteristicActivityData, true);
        step2builder.write(this.characteristicFetch, new byte[]{2});
        try {
            performImmediately(step2builder);
        } catch (IOException e) {
            C2505GB.toast(getContext(), "Error starting fetch step 2: " + e.getMessage(), 1, 3, e);
            onOperationFinished();
        }
    }

    private void handleFetchDataResponse(byte[] value) {
        boolean keepActivityDataOnDevice = true;
        if (value[2] != 1) {
            LOG.warn("Fetch data unsuccessful response: {}", Logging.formatBytes(value));
            onOperationFinished();
            return;
        }
        if (value.length != 3 && value.length != 7) {
            LOG.warn("Fetch data unexpected metadata length: {}", Logging.formatBytes(value));
            onOperationFinished();
            return;
        }
        if (value.length == 7 && !validChecksum(BLETypeConversions.toUint32(value, 3))) {
            LOG.warn("Data checksum invalid");
            if (isZeppOs()) {
                sendAck(true);
                return;
            } else {
                onOperationFinished();
                return;
            }
        }
        boolean success = this.operationValid && processBufferedData();
        if (success && !HuamiCoordinator.getKeepActivityDataOnDevice(getDevice().getAddress())) {
            keepActivityDataOnDevice = false;
        }
        if (isZeppOs() || !keepActivityDataOnDevice) {
            sendAck(keepActivityDataOnDevice);
        } else {
            onOperationFinished();
        }
    }

    protected void sendAck(boolean keepDataOnDevice) {
        byte[] ackBytes;
        if (isZeppOs()) {
            LOG.debug("Sending ack, keepDataOnDevice = {}", Boolean.valueOf(keepDataOnDevice));
            byte ackByte = (byte) (keepDataOnDevice ? 9 : 1);
            ackBytes = new byte[]{3, ackByte};
        } else {
            LOG.debug("Sending ack, simple");
            ackBytes = new byte[]{3};
        }
        try {
            TransactionBuilder builder = createTransactionBuilder(getName() + " end");
            builder.write(this.characteristicFetch, ackBytes);
            performImmediately(builder);
        } catch (IOException e) {
            LOG.error("Failed to send ack", (Throwable) e);
        }
    }

    private void setStartTimestamp(Calendar startTimestamp) {
        this.startTimestamp = startTimestamp;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public Calendar getLastStartTimestamp() {
        return this.startTimestamp;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void saveLastSyncTimestamp(GregorianCalendar timestamp) {
        SharedPreferences.Editor editor = GBApplication.getDeviceSpecificSharedPrefs(getDevice().getAddress()).edit();
        editor.putLong(getLastSyncTimeKey(), timestamp.getTimeInMillis());
        editor.apply();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public GregorianCalendar getLastSuccessfulSyncTime() {
        long timeStampMillis = GBApplication.getDeviceSpecificSharedPrefs(getDevice().getAddress()).getLong(getLastSyncTimeKey(), 0L);
        if (timeStampMillis != 0) {
            GregorianCalendar calendar = BLETypeConversions.createCalendar();
            calendar.setTimeInMillis(timeStampMillis);
            return calendar;
        }
        GregorianCalendar calendar2 = BLETypeConversions.createCalendar();
        calendar2.add(5, -100);
        return calendar2;
    }

    protected boolean isZeppOs() {
        return getSupport() instanceof ZeppOsSupport;
    }
}
