package id.icapps.savera.service.devices.casio.gb6900;

import android.bluetooth.BluetoothGatt;
import android.bluetooth.BluetoothGattCharacteristic;
import id.icapps.savera.devices.casio.CasioConstants;
import id.icapps.savera.model.Alarm;
import id.icapps.savera.service.btle.AbstractBTLEOperation;
import id.icapps.savera.service.btle.TransactionBuilder;
import id.icapps.savera.service.devices.miband.operations.OperationStatus;
import java.io.IOException;
import java.util.ArrayList;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes13.dex */
public class SetAlarmOperation extends AbstractBTLEOperation<CasioGB6900DeviceSupport> {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) SetAlarmOperation.class);
    private final ArrayList<? extends Alarm> mAlarms;

    public SetAlarmOperation(CasioGB6900DeviceSupport support, ArrayList<? extends Alarm> alarms) {
        super(support);
        this.mAlarms = alarms;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.service.btle.AbstractBTLEOperation
    public void prePerform() throws IOException {
        super.prePerform();
        getDevice().setBusyTask("SetAlarmOperation starting...");
    }

    private void getSettingForAlarm() {
        if (getDevice() != null) {
            try {
                TransactionBuilder builder = performInitialized("getSettingForAlarm");
                builder.setCallback(this);
                builder.read(getCharacteristic(CasioConstants.CASIO_SETTING_FOR_ALM_CHARACTERISTIC_UUID));
                builder.queue(getQueue());
            } catch (IOException ex) {
                LOG.info("Error retrieving alarm settings: " + ex.getMessage());
            }
        }
    }

    @Override // id.icapps.savera.service.btle.AbstractBTLEOperation
    protected void doPerform() throws IOException {
        getSettingForAlarm();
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
    }

    @Override // id.icapps.savera.service.btle.AbstractBTLEOperation, id.icapps.savera.service.btle.GattCallback
    public boolean onCharacteristicRead(BluetoothGatt gatt, BluetoothGattCharacteristic characteristic, int status) {
        UUID characteristicUUID = characteristic.getUuid();
        byte[] data = characteristic.getValue();
        if (data.length == 0) {
            return true;
        }
        if (characteristicUUID.equals(CasioConstants.CASIO_SETTING_FOR_ALM_CHARACTERISTIC_UUID)) {
            StringBuilder str = new StringBuilder("onCharacteristicRead: Received alarm settings: ");
            for (byte b : data) {
                str.append(String.format("0x%1x ", Byte.valueOf(b)));
            }
            LOG.info(str.toString());
            for (int i = 0; i < this.mAlarms.size(); i++) {
                Alarm alm = this.mAlarms.get(i);
                int i2 = i * 4;
                data[i2] = (byte) (data[i2] & (-97));
                if (alm.getEnabled()) {
                    int i3 = i * 4;
                    data[i3] = (byte) (data[i3] | 64);
                }
                if (alm.getRepetition() == 0) {
                    int i4 = i * 4;
                    data[i4] = (byte) (data[i4] | 32);
                }
                data[(i * 4) + 1] = 0;
                data[(i * 4) + 2] = (byte) alm.getHour();
                data[(i * 4) + 3] = (byte) alm.getMinute();
            }
            try {
                TransactionBuilder builder = performInitialized("setAlarm");
                builder.write(getCharacteristic(CasioConstants.CASIO_SETTING_FOR_ALM_CHARACTERISTIC_UUID), data);
                builder.queue(getQueue());
            } catch (IOException e) {
                LOG.error("Error setting alarm: " + e.getMessage());
            }
            operationFinished();
            return true;
        }
        return super.onCharacteristicRead(gatt, characteristic, status);
    }
}
