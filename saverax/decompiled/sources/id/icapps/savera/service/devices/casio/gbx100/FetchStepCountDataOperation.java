package id.icapps.savera.service.devices.casio.gbx100;

import android.bluetooth.BluetoothGatt;
import android.bluetooth.BluetoothGattCharacteristic;
import id.icapps.savera.C1661R;
import id.icapps.savera.devices.casio.CasioConstants;
import id.icapps.savera.entities.CasioGBX100ActivitySample;
import id.icapps.savera.model.ActivityKind;
import id.icapps.savera.model.ActivityUser;
import id.icapps.savera.service.btle.AbstractBTLEOperation;
import id.icapps.savera.service.btle.TransactionBuilder;
import id.icapps.savera.service.devices.miband.operations.OperationStatus;
import id.icapps.savera.util.C2505GB;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import p010j$.util.DesugarTimeZone;

/* loaded from: classes15.dex */
public class FetchStepCountDataOperation extends AbstractBTLEOperation<CasioGBX100DeviceSupport> {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) FetchStepCountDataOperation.class);
    private final CasioGBX100DeviceSupport support;

    public FetchStepCountDataOperation(CasioGBX100DeviceSupport support) {
        super(support);
        this.support = support;
    }

    private void enableRequiredNotifications(boolean enable) {
        try {
            TransactionBuilder builder = performInitialized("enableRequiredNotifications");
            builder.setCallback(this);
            builder.notify(getCharacteristic(CasioConstants.CASIO_DATA_REQUEST_SP_CHARACTERISTIC_UUID), enable);
            builder.notify(getCharacteristic(CasioConstants.CASIO_CONVOY_CHARACTERISTIC_UUID), enable);
            builder.queue(getQueue());
        } catch (IOException e) {
            LOG.error("Error enabling required notifications", (Throwable) e);
        }
    }

    private void requestStepCountData() {
        byte[] command = {0, 17, 0, 0, 0};
        try {
            TransactionBuilder builder = performInitialized("requestStepCountDate");
            builder.setCallback(this);
            builder.write(getCharacteristic(CasioConstants.CASIO_DATA_REQUEST_SP_CHARACTERISTIC_UUID), command);
            builder.queue(getQueue());
        } catch (IOException e) {
            LOG.error("Error requesting step count data", (Throwable) e);
        }
    }

    private void writeStepCountAck() {
        byte[] command = {4, 17, 0, 0, 0};
        try {
            TransactionBuilder builder = performInitialized("writeStepCountAck");
            builder.setCallback(this);
            builder.write(getCharacteristic(CasioConstants.CASIO_DATA_REQUEST_SP_CHARACTERISTIC_UUID), command);
            builder.queue(getQueue());
        } catch (IOException e) {
            LOG.error("Error writing step count ack", (Throwable) e);
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.service.btle.AbstractBTLEOperation
    public void prePerform() throws IOException {
        super.prePerform();
        getDevice().setBusyTask("FetchStepCountDataOperation starting...");
        C2505GB.updateTransferNotification(null, getContext().getString(C1661R.string.busy_task_fetch_activity_data), true, 0, getContext());
    }

    @Override // id.icapps.savera.service.btle.AbstractBTLEOperation
    protected void doPerform() throws IOException {
        enableRequiredNotifications(true);
        requestStepCountData();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.service.btle.AbstractBTLEOperation
    public void operationFinished() {
        LOG.info("FetchStepCountDataOperation finished");
        unsetBusy();
        C2505GB.updateTransferNotification(null, getContext().getString(C1661R.string.busy_task_fetch_activity_data), false, 100, getContext());
        C2505GB.signalActivityDataFinish(getDevice());
        this.operationStatus = OperationStatus.FINISHED;
        if (getDevice() != null) {
            try {
                TransactionBuilder builder = performInitialized("finished operation");
                builder.setCallback(null);
                builder.wait(0);
                builder.queue(getQueue());
            } catch (IOException ex) {
                LOG.error("Error resetting Gatt callback", (Throwable) ex);
            }
        }
    }

    @Override // id.icapps.savera.service.btle.AbstractBTLEOperation, id.icapps.savera.service.btle.GattCallback
    public boolean onCharacteristicChanged(BluetoothGatt gatt, BluetoothGattCharacteristic characteristic) {
        int stepCount;
        int ts_from;
        int yearOfBirth;
        int payloadLength;
        int type;
        byte[] data;
        int ts_from2;
        UUID characteristicUUID = characteristic.getUuid();
        byte[] data2 = characteristic.getValue();
        if (data2.length == 0) {
            return true;
        }
        if (characteristicUUID.equals(CasioConstants.CASIO_DATA_REQUEST_SP_CHARACTERISTIC_UUID)) {
            int length = 0;
            if (data2.length > 3) {
                length = (data2[2] & 255) | ((data2[3] & 255) << 8);
            }
            LOG.debug("Response is going to be {} bytes long", Integer.valueOf(length));
            C2505GB.updateTransferNotification(null, getContext().getString(C1661R.string.busy_task_fetch_activity_data), true, 10, getContext());
            return true;
        }
        if (characteristicUUID.equals(CasioConstants.CASIO_CONVOY_CHARACTERISTIC_UUID)) {
            if (data2.length < 18) {
                LOG.info("Data length too short.");
            } else {
                for (int i = 0; i < data2.length; i++) {
                    data2[i] = (byte) (~data2[i]);
                }
                int payloadLength2 = (data2[0] & 255) | ((data2[1] & 255) << 8);
                if (data2.length == payloadLength2 + 2) {
                    LOG.debug("Payload length and data length match.");
                } else {
                    LOG.warn("Payload length and data length do not match: {} vs. {}", Integer.valueOf(payloadLength2), Integer.valueOf(data2.length));
                }
                Calendar cal = Calendar.getInstance(DesugarTimeZone.getTimeZone("UTC"));
                ArrayList<CasioGBX100ActivitySample> stepCountData = new ArrayList<>();
                int year = data2[2];
                int month = data2[3] - 1;
                int day = data2[4];
                int hour = data2[5];
                byte b = data2[6];
                int stepCount2 = (data2[7] & 255) | ((data2[8] & 255) << 8) | ((data2[9] & 255) << 16) | ((data2[10] & 255) << 24);
                if (stepCount2 != -2) {
                    stepCount = stepCount2;
                } else {
                    stepCount = 0;
                }
                int calories = ((data2[12] & 255) << 8) | (data2[11] & 255);
                if (calories == 65534) {
                    calories = 0;
                }
                int type2 = ((data2[14] & 255) << 8) | (data2[13] & 255);
                byte b2 = data2[15];
                byte b3 = data2[16];
                LOG.debug("Current step count value: {}", Integer.valueOf(stepCount));
                LOG.debug("Current calories: {}", Integer.valueOf(calories));
                int stepCount3 = stepCount;
                cal.set(year + ActivityUser.defaultUserCaloriesBurntGoal, month, day, hour, 30, 0);
                int ts_to = (int) (cal.getTimeInMillis() / 1000);
                cal.set(year + ActivityUser.defaultUserCaloriesBurntGoal, month, day, 0, 0, 0);
                int ts_from3 = (int) (cal.getTimeInMillis() / 1000);
                CasioGBX100ActivitySample sum = this.support.getSumWithinRange(ts_from3, ts_to);
                int caloriesToday = sum.getCalories();
                int stepsToday = sum.getSteps();
                int ts_from4 = ts_from3;
                cal.set(year + ActivityUser.defaultUserCaloriesBurntGoal, month, day, hour, 30, 0);
                if (data2[17] != 0 || data2.length <= 18) {
                    ts_from = ts_from4;
                } else {
                    LOG.info("We got historic step count data.");
                    int index = 18;
                    boolean inPacket = false;
                    int packetIndex = 0;
                    int packetLength = 0;
                    int type3 = 0;
                    while (index < data2.length) {
                        if (inPacket) {
                            yearOfBirth = type2;
                            payloadLength = payloadLength2;
                            type = type3;
                        } else {
                            int type4 = data2[index];
                            int type5 = index + 1;
                            yearOfBirth = type2;
                            int yearOfBirth2 = data2[type5];
                            payloadLength = payloadLength2;
                            int packetLength2 = (yearOfBirth2 & 255) | ((data2[index + 2] & 255) << 8);
                            packetIndex = 0;
                            inPacket = true;
                            index += 3;
                            LOG.debug("Decoding packet with type: {} and length: {}", Integer.valueOf(type4), Integer.valueOf(packetLength2));
                            type = type4;
                            packetLength = packetLength2;
                        }
                        int count = (data2[index] & 255) | ((data2[index + 1] & 255) << 8);
                        if (count == 65534) {
                            count = 0;
                        }
                        boolean inPacket2 = inPacket;
                        UUID characteristicUUID2 = characteristicUUID;
                        LOG.debug("Got count {}", Integer.valueOf(count));
                        index += 2;
                        if (index >= data2.length) {
                            LOG.debug("End of packet.");
                        }
                        if (type == 4) {
                            cal.add(10, -1);
                            data = data2;
                            int ts = (int) (cal.getTimeInMillis() / 1000);
                            stepCountData.add(new CasioGBX100ActivitySample());
                            stepCountData.get(packetIndex / 2).setSteps(count);
                            stepCountData.get(packetIndex / 2).setTimestamp(ts);
                            if (count > 0) {
                                stepCountData.get(packetIndex / 2).setRawKind(ActivityKind.ACTIVITY.getCode());
                            } else {
                                stepCountData.get(packetIndex / 2).setRawKind(ActivityKind.NOT_MEASURED.getCode());
                            }
                            ts_from2 = ts_from4;
                            if (ts > ts_from2 && ts < ts_to) {
                                stepsToday += count;
                            }
                        } else {
                            data = data2;
                            ts_from2 = ts_from4;
                            if (type == 5 && stepCountData.get(packetIndex / 2).getSteps() > 0) {
                                stepCountData.get(packetIndex / 2).setCalories(count);
                                int ts2 = stepCountData.get(packetIndex / 2).getTimestamp();
                                if (ts2 > ts_from2 && ts2 < ts_to) {
                                    caloriesToday += count;
                                }
                            }
                        }
                        packetIndex += 2;
                        if (packetIndex < packetLength) {
                            inPacket = inPacket2;
                        } else {
                            inPacket = false;
                        }
                        ts_from4 = ts_from2;
                        type3 = type;
                        data2 = data;
                        type2 = yearOfBirth;
                        payloadLength2 = payloadLength;
                        characteristicUUID = characteristicUUID2;
                    }
                    ts_from = ts_from4;
                }
                int steps = stepCount3 - stepsToday;
                int cals = calories - caloriesToday;
                if (steps > 0 && cals > 0) {
                    cal.set(year + ActivityUser.defaultUserCaloriesBurntGoal, month, day, hour, 30, 0);
                    int ts3 = (int) (cal.getTimeInMillis() / 1000);
                    LOG.debug("Artificial timestamp: {} calories and {} steps", Integer.valueOf(cals), Integer.valueOf(steps));
                    CasioGBX100ActivitySample sample = new CasioGBX100ActivitySample();
                    sample.setSteps(steps);
                    sample.setCalories(cals);
                    sample.setTimestamp(ts3);
                    if (steps > 0) {
                        sample.setRawKind(ActivityKind.ACTIVITY.getCode());
                    } else {
                        sample.setRawKind(ActivityKind.NOT_MEASURED.getCode());
                    }
                    stepCountData.add(0, sample);
                }
                this.support.stepCountDataFetched(stepCount3, calories, stepCountData);
            }
            C2505GB.updateTransferNotification(null, getContext().getString(C1661R.string.busy_task_fetch_activity_data), true, 80, getContext());
            writeStepCountAck();
            return true;
        }
        LOG.warn("Unhandled characteristic changed: {}", characteristicUUID);
        return super.onCharacteristicChanged(gatt, characteristic);
    }

    @Override // id.icapps.savera.service.btle.AbstractBTLEOperation, id.icapps.savera.service.btle.GattCallback
    public boolean onCharacteristicWrite(BluetoothGatt gatt, BluetoothGattCharacteristic characteristic, int status) {
        UUID characteristicUUID = characteristic.getUuid();
        byte[] data = characteristic.getValue();
        if (data.length == 0) {
            return true;
        }
        if (characteristicUUID.equals(CasioConstants.CASIO_DATA_REQUEST_SP_CHARACTERISTIC_UUID)) {
            if (data[0] == 0) {
                LOG.debug("Request sent successfully");
            } else if (data[0] == 4) {
                LOG.debug("Read step count operation finished");
                enableRequiredNotifications(false);
                operationFinished();
            }
            return true;
        }
        return super.onCharacteristicWrite(gatt, characteristic, status);
    }
}
