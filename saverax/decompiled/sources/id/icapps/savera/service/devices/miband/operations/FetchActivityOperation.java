package id.icapps.savera.service.devices.miband.operations;

import android.bluetooth.BluetoothGatt;
import android.bluetooth.BluetoothGattCharacteristic;
import id.icapps.savera.C1661R;
import id.icapps.savera.GBApplication;
import id.icapps.savera.database.DBHandler;
import id.icapps.savera.database.DBHelper;
import id.icapps.savera.devices.miband.MiBandDateConverter;
import id.icapps.savera.devices.miband.MiBandSampleProvider;
import id.icapps.savera.devices.miband.MiBandService;
import id.icapps.savera.entities.Device;
import id.icapps.savera.entities.MiBandActivitySample;
import id.icapps.savera.entities.User;
import id.icapps.savera.service.btle.TransactionBuilder;
import id.icapps.savera.service.btle.actions.SetDeviceBusyAction;
import id.icapps.savera.service.devices.miband.MiBandSupport;
import id.icapps.savera.util.C2505GB;
import id.icapps.savera.util.DateTimeUtils;
import id.icapps.savera.util.Prefs;
import java.io.IOException;
import java.text.DateFormat;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes17.dex */
public class FetchActivityOperation extends AbstractMiBand1Operation {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) FetchActivityOperation.class);
    private static final byte[] fetch = {6};
    private final int activityMetadataLength;
    private ActivityStruct activityStruct;
    private final boolean hasExtendedActivityData;
    private final boolean hasPacketCounter;

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: classes17.dex */
    public class ActivityStruct {
        private final byte[] activityDataHolder;
        private final int activityDataHolderSize;
        private int lastNotifiedProgress;
        private int maxDataPacketLength;
        private int activityDataHolderProgress = 0;
        private int activityDataRemainingBytes = 0;
        private int activityDataUntilNextHeader = 0;
        private GregorianCalendar activityDataTimestampProgress = null;
        private GregorianCalendar activityDataTimestampToAck = null;

        ActivityStruct(int activityDataHolderSize, int maxDataPacketLength) {
            this.activityDataHolderSize = activityDataHolderSize;
            this.maxDataPacketLength = maxDataPacketLength;
            this.activityDataHolder = new byte[activityDataHolderSize];
        }

        boolean hasRoomFor(byte[] value) {
            return this.activityDataRemainingBytes >= value.length;
        }

        boolean isValidData(byte[] value) {
            return value.length == this.maxDataPacketLength || value.length == this.activityDataRemainingBytes;
        }

        boolean isBufferFull() {
            return this.activityDataHolderSize == this.activityDataHolderProgress;
        }

        public void buffer(byte[] value) {
            System.arraycopy(value, 0, this.activityDataHolder, this.activityDataHolderProgress, value.length);
            this.activityDataHolderProgress += value.length;
            this.activityDataRemainingBytes -= value.length;
            validate();
        }

        private void validate() {
            C2505GB.assertThat(this.activityDataRemainingBytes >= 0, "Illegal state, remaining bytes is negative");
        }

        boolean isFirstChunk() {
            return this.activityDataTimestampProgress == null;
        }

        void startNewBlock(GregorianCalendar timestamp, int dataUntilNextHeader) {
            C2505GB.assertThat(timestamp != null, "Timestamp must not be null");
            if (isFirstChunk()) {
                this.activityDataTimestampProgress = timestamp;
            } else if (timestamp.getTimeInMillis() < this.activityDataTimestampProgress.getTimeInMillis()) {
                FetchActivityOperation.LOG.warn("Got bogus timestamp: " + timestamp.getTime() + " that is smaller than the previous timestamp: " + this.activityDataTimestampProgress.getTime());
            } else {
                this.activityDataTimestampProgress = timestamp;
            }
            this.activityDataTimestampToAck = (GregorianCalendar) timestamp.clone();
            this.activityDataUntilNextHeader = dataUntilNextHeader;
            this.activityDataRemainingBytes = dataUntilNextHeader;
            validate();
        }

        boolean isBlockFinished() {
            return this.activityDataRemainingBytes == 0;
        }

        void bufferFlushed(int minutes) {
            this.activityDataTimestampProgress.add(12, minutes);
            this.activityDataHolderProgress = 0;
            this.lastNotifiedProgress = 0;
        }
    }

    public FetchActivityOperation(MiBandSupport support) throws IOException {
        super(support);
        this.activityMetadataLength = 11;
        if (support == null) {
            throw new IOException("MiBandSupport was null");
        }
        if (support.getDeviceInfo() == null) {
            throw new IOException("MiBandSupport getDeviceInfo returned null");
        }
        this.hasExtendedActivityData = support.getDeviceInfo().supportsHeartrate();
        this.hasPacketCounter = support.getDeviceInfo().getProfileVersion() >= 33556224;
        int activityDataHolderSize = getBytesPerMinuteOfActivityData() * 60 * 4;
        int maxDataPacketLength = this.hasPacketCounter ? this.hasExtendedActivityData ? 16 : 18 : 20;
        this.activityStruct = new ActivityStruct(activityDataHolderSize, maxDataPacketLength);
    }

    @Override // id.icapps.savera.service.devices.miband.operations.AbstractMiBandOperation
    protected void enableNeededNotifications(TransactionBuilder builder, boolean enable) {
    }

    /* JADX WARN: Multi-variable type inference failed */
    @Override // id.icapps.savera.service.btle.AbstractBTLEOperation
    protected void doPerform() throws IOException {
        TransactionBuilder builder = performInitialized("fetch activity data");
        ((MiBandSupport) getSupport()).setLowLatency(builder);
        builder.add(new SetDeviceBusyAction(getDevice(), getContext().getString(C1661R.string.busy_task_fetch_activity_data), getContext()));
        builder.write(getCharacteristic(MiBandService.UUID_CHARACTERISTIC_CONTROL_POINT), fetch);
        builder.queue(getQueue());
    }

    @Override // id.icapps.savera.service.btle.AbstractBTLEOperation, id.icapps.savera.service.btle.GattCallback
    public boolean onCharacteristicChanged(BluetoothGatt gatt, BluetoothGattCharacteristic characteristic) {
        UUID characteristicUUID = characteristic.getUuid();
        if (MiBandService.UUID_CHARACTERISTIC_ACTIVITY_DATA.equals(characteristicUUID)) {
            handleActivityNotif(characteristic.getValue());
            return true;
        }
        return super.onCharacteristicChanged(gatt, characteristic);
    }

    private void handleActivityFetchFinish() throws IOException {
        LOG.info("Fetching activity data has finished.");
        this.activityStruct = null;
        operationFinished();
        unsetBusy();
        C2505GB.signalActivityDataFinish(getDevice());
    }

    /* JADX WARN: Multi-variable type inference failed */
    private void handleActivityNotif(byte[] value) {
        if (!isOperationRunning()) {
            LOG.error("ignoring activity data notification because operation is not running. Data length: " + value.length);
            ((MiBandSupport) getSupport()).logMessageContent(value);
            return;
        }
        if (value.length == 11) {
            handleActivityMetadata(value);
        } else if (this.hasPacketCounter) {
            byte[] valueChopped = new byte[value.length - 1];
            System.arraycopy(value, 1, valueChopped, 0, value.length - 1);
            bufferActivityData(valueChopped);
        } else {
            bufferActivityData(value);
        }
        if (LOG.isDebugEnabled()) {
            LOG.debug("activity data: length: " + value.length + ", remaining bytes: " + this.activityStruct.activityDataRemainingBytes);
        }
        int progress = (int) (((this.activityStruct.activityDataUntilNextHeader - this.activityStruct.activityDataRemainingBytes) / this.activityStruct.activityDataUntilNextHeader) * 100.0f);
        if (progress - this.activityStruct.lastNotifiedProgress >= 8) {
            this.activityStruct.lastNotifiedProgress = progress;
            C2505GB.updateTransferNotification(null, getContext().getString(C1661R.string.busy_task_fetch_activity_data), true, progress, getContext());
        }
        if (this.activityStruct.isBlockFinished()) {
            sendAckDataTransfer(this.activityStruct.activityDataTimestampToAck, this.activityStruct.activityDataUntilNextHeader);
            C2505GB.updateTransferNotification(null, "", false, 100, getContext());
        }
    }

    private void handleActivityMetadata(byte[] value) {
        if (value.length != 11) {
            return;
        }
        int dataType = value[0];
        GregorianCalendar timestamp = MiBandDateConverter.rawBytesToCalendar(value, 1, getDevice().getAddress());
        int totalDataToRead = ((value[7] & 255) | ((value[8] & 255) << 8)) * (dataType == 1 ? getBytesPerMinuteOfActivityData() : 1);
        int dataUntilNextHeader = (((value[10] & 255) << 8) | (value[9] & 255)) * (dataType == 1 ? getBytesPerMinuteOfActivityData() : 1);
        if (this.activityStruct.isFirstChunk() && dataUntilNextHeader != 0) {
            C2505GB.updateTransferNotification(getContext().getString(C1661R.string.busy_task_fetch_activity_data), getContext().getString(C1661R.string.user_feedback_miband_activity_data_transfer, DateTimeUtils.formatDurationHoursMinutes(totalDataToRead / getBytesPerMinuteOfActivityData(), TimeUnit.MINUTES), DateFormat.getDateTimeInstance().format(timestamp.getTime())), true, 0, getContext());
        }
        LOG.info("total data to read: " + totalDataToRead + " len: " + (totalDataToRead / getBytesPerMinuteOfActivityData()) + " minute(s)");
        LOG.info("data to read until next header: " + dataUntilNextHeader + " len: " + (dataUntilNextHeader / getBytesPerMinuteOfActivityData()) + " minute(s)");
        LOG.info("TIMESTAMP: " + DateFormat.getDateTimeInstance().format(timestamp.getTime()) + " magic byte: " + dataUntilNextHeader);
        this.activityStruct.startNewBlock(timestamp, dataUntilNextHeader);
    }

    private int getBytesPerMinuteOfActivityData() {
        return this.hasExtendedActivityData ? 4 : 3;
    }

    /* JADX WARN: Multi-variable type inference failed */
    private void bufferActivityData(byte[] value) {
        if (!this.activityStruct.hasRoomFor(value)) {
            C2505GB.toast(getContext(), "error buffering activity data: remaining bytes: " + this.activityStruct.activityDataRemainingBytes + ", received: " + value.length, 1, 3);
            try {
                TransactionBuilder builder = performInitialized("send stop sync data");
                builder.write(getCharacteristic(MiBandService.UUID_CHARACTERISTIC_CONTROL_POINT), new byte[]{17});
                builder.queue(getQueue());
                C2505GB.updateTransferNotification(null, "Data transfer failed", false, 0, getContext());
                handleActivityFetchFinish();
                return;
            } catch (IOException e) {
                LOG.error("error stopping activity sync", (Throwable) e);
                return;
            }
        }
        if (!this.activityStruct.isValidData(value)) {
            LOG.warn("GOT UNEXPECTED ACTIVITY DATA WITH LENGTH: " + value.length + ", EXPECTED LENGTH: " + this.activityStruct.activityDataRemainingBytes);
            ((MiBandSupport) getSupport()).logMessageContent(value);
        } else {
            this.activityStruct.buffer(value);
            if (this.activityStruct.isBufferFull()) {
                flushActivityDataHolder();
            }
        }
    }

    /* JADX WARN: Multi-variable type inference failed */
    private void flushActivityDataHolder() {
        byte heartrate;
        Device device;
        if (this.activityStruct == null) {
            LOG.debug("nothing to flush, struct is already null");
            return;
        }
        int bpm = getBytesPerMinuteOfActivityData();
        LOG.debug("flushing activity data samples: " + (this.activityStruct.activityDataHolderProgress / bpm));
        byte heartrate2 = 0;
        try {
            DBHandler dbHandler = GBApplication.acquireDB();
            try {
                MiBandSampleProvider provider = new MiBandSampleProvider(getDevice(), dbHandler.getDaoSession());
                User user = DBHelper.getUser(dbHandler.getDaoSession());
                Device device2 = DBHelper.getDevice(getDevice(), dbHandler.getDaoSession());
                int minutes = 0;
                try {
                    int timestampInSeconds = (int) (this.activityStruct.activityDataTimestampProgress.getTimeInMillis() / 1000);
                    try {
                        if (this.activityStruct.activityDataHolderProgress % bpm != 0) {
                            throw new IllegalStateException("Unexpected data, progress should be multiple of " + bpm + ": " + this.activityStruct.activityDataHolderProgress);
                        }
                        int numSamples = this.activityStruct.activityDataHolderProgress / bpm;
                        MiBandActivitySample[] samples = new MiBandActivitySample[numSamples];
                        int i = 0;
                        while (i < this.activityStruct.activityDataHolderProgress) {
                            byte category = this.activityStruct.activityDataHolder[i];
                            byte intensity = this.activityStruct.activityDataHolder[i + 1];
                            byte steps = this.activityStruct.activityDataHolder[i + 2];
                            if (this.hasExtendedActivityData) {
                                try {
                                    heartrate2 = this.activityStruct.activityDataHolder[i + 3];
                                } catch (Throwable th) {
                                    th = th;
                                    this.activityStruct.bufferFlushed(minutes);
                                    throw th;
                                }
                            }
                            try {
                                MiBandActivitySample sample = ((MiBandSupport) getSupport()).createActivitySample(device2, user, timestampInSeconds, provider);
                                User user2 = user;
                                try {
                                    sample.setRawIntensity(intensity & 255);
                                    sample.setSteps(steps & 255);
                                    sample.setRawKind(category & 255);
                                    sample.setHeartRate(heartrate2 & 255);
                                    samples[minutes] = sample;
                                    if (LOG.isDebugEnabled()) {
                                        heartrate = heartrate2;
                                        try {
                                            device = device2;
                                            try {
                                                LOG.debug("sample: " + samples[minutes]);
                                            } catch (Throwable th2) {
                                                th = th2;
                                                this.activityStruct.bufferFlushed(minutes);
                                                throw th;
                                            }
                                        } catch (Throwable th3) {
                                            th = th3;
                                        }
                                    } else {
                                        heartrate = heartrate2;
                                        device = device2;
                                    }
                                    minutes++;
                                    timestampInSeconds += 60;
                                    i += bpm;
                                    user = user2;
                                    heartrate2 = heartrate;
                                    device2 = device;
                                } catch (Throwable th4) {
                                    th = th4;
                                }
                            } catch (Throwable th5) {
                                th = th5;
                            }
                        }
                        provider.addGBActivitySamples(samples);
                        this.activityStruct.bufferFlushed(minutes);
                        if (dbHandler != null) {
                            dbHandler.close();
                        }
                    } catch (Throwable th6) {
                        th = th6;
                    }
                } catch (Throwable th7) {
                    th = th7;
                }
            } finally {
            }
        } catch (Exception ex) {
            C2505GB.toast(getContext(), ex.getMessage(), 1, 3, ex);
        }
    }

    /* JADX WARN: Multi-variable type inference failed */
    private void sendAckDataTransfer(Calendar time, int bytesTransferred) {
        byte[] ackTime = MiBandDateConverter.calendarToRawBytes(time, getDevice().getAddress());
        Prefs prefs = GBApplication.getDevicePrefs(getDevice());
        byte[] ackChecksum = {(byte) (bytesTransferred & 255), (byte) ((bytesTransferred >> 8) & 255)};
        if (prefs.getBoolean("keep_activity_data_on_device", false)) {
            ackChecksum = new byte[]{(byte) ((~bytesTransferred) & 255), (byte) (((~bytesTransferred) >> 8) & 255)};
        }
        byte[] ack = {10, ackTime[0], ackTime[1], ackTime[2], ackTime[3], ackTime[4], ackTime[5], ackChecksum[0], ackChecksum[1]};
        try {
            TransactionBuilder builder = performInitialized("send acknowledge");
            builder.write(getCharacteristic(MiBandService.UUID_CHARACTERISTIC_CONTROL_POINT), ack);
            builder.queue(getQueue());
            flushActivityDataHolder();
            if (getDevice().isBusy() && bytesTransferred == 0) {
                if (prefs.getBoolean("keep_activity_data_on_device", false)) {
                    TransactionBuilder builder2 = performInitialized("send acknowledge");
                    builder2.write(getCharacteristic(MiBandService.UUID_CHARACTERISTIC_CONTROL_POINT), new byte[]{17});
                    ((MiBandSupport) getSupport()).setHighLatency(builder2);
                    builder2.queue(getQueue());
                }
                handleActivityFetchFinish();
            }
        } catch (IOException ex) {
            LOG.error("Unable to send ack to MI", (Throwable) ex);
        }
    }
}
