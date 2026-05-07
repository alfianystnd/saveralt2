package id.icapps.savera.service.devices.binary_sensor;

import android.bluetooth.BluetoothGatt;
import android.bluetooth.BluetoothGattCharacteristic;
import android.bluetooth.BluetoothGattDescriptor;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.service.btle.TransactionBuilder;
import id.icapps.savera.service.btle.actions.SetDeviceStateAction;
import id.icapps.savera.service.devices.binary_sensor.protocol.constants.MessageId;
import id.icapps.savera.service.devices.binary_sensor.protocol.constants.ParameterId;
import id.icapps.savera.service.devices.binary_sensor.protocol.constants.ReportState;
import id.icapps.savera.service.devices.binary_sensor.protocol.constants.SensorState;
import id.icapps.savera.service.devices.binary_sensor.protocol.constants.SensorType;
import id.icapps.savera.service.devices.binary_sensor.protocol.message.GetSensorRequest;
import id.icapps.savera.service.devices.binary_sensor.protocol.message.Response;
import id.icapps.savera.service.devices.binary_sensor.protocol.message.SetSensorRequest;
import id.icapps.savera.service.devices.binary_sensor.protocol.parameter.Parameter;
import id.icapps.savera.util.C2505GB;
import java.nio.ByteBuffer;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes9.dex */
public class BinarySensorSupport extends BinarySensorBaseSupport {
    public static final String ACTION_SENSOR_STATE_CHANGED = "id.icapps.savera.binary_sensor.STATE_CHANGED";
    public static final String ACTION_SENSOR_STATE_REQUEST = "id.icapps.savera.binary_sensor.STATE_REQUEST";
    public static final String BINARY_SENSOR_CONTROL_CHARACTERISTIC_UUID = "00002b2b-0000-1000-8000-00805f9b34fb";
    public static final String BINARY_SENSOR_RESPONSE_CHARACTERISTIC_UUID = "00002b2c-0000-1000-8000-00805f9b34fb";
    public static final String BINARY_SENSOR_SERVICE_UUID = "0000183b-0000-1000-8000-00805f9b34fb";
    private static final Logger logger = LoggerFactory.getLogger((Class<?>) BinarySensorSupport.class);
    private int sensorCount;
    private SensorState sensorState;
    BroadcastReceiver stateRequestReceiver;

    public BinarySensorSupport() {
        super(logger);
        this.sensorState = null;
        this.sensorCount = -1;
        this.stateRequestReceiver = new BroadcastReceiver() { // from class: id.icapps.savera.service.devices.binary_sensor.BinarySensorSupport.1
            @Override // android.content.BroadcastReceiver
            public void onReceive(Context context, Intent intent) {
                BinarySensorSupport.this.sendStateChangeIntent(false);
            }
        };
        addSupportedService(UUID.fromString(BINARY_SENSOR_SERVICE_UUID));
        LocalBroadcastManager.getInstance(getContext()).registerReceiver(this.stateRequestReceiver, new IntentFilter(ACTION_SENSOR_STATE_REQUEST));
    }

    @Override // id.icapps.savera.service.btle.AbstractBTLEDeviceSupport, id.icapps.savera.service.DeviceSupport
    public void dispose() {
        super.dispose();
        LocalBroadcastManager.getInstance(getContext()).unregisterReceiver(this.stateRequestReceiver);
    }

    @Override // id.icapps.savera.service.btle.AbstractBTLEDeviceSupport, id.icapps.savera.service.btle.GattCallback
    public boolean onCharacteristicChanged(BluetoothGatt gatt, BluetoothGattCharacteristic characteristic) {
        if (characteristic.getUuid().toString().equals(BINARY_SENSOR_RESPONSE_CHARACTERISTIC_UUID)) {
            handleResponseValue(characteristic.getValue());
            return true;
        }
        return false;
    }

    Response decodeResponse(byte[] value) {
        ByteBuffer buffer = ByteBuffer.wrap(value);
        buffer.get();
        buffer.get();
        byte messageIdByte = buffer.get();
        buffer.get();
        int parameterCount = buffer.get();
        Parameter[] parameters = new Parameter[parameterCount];
        MessageId messageId = MessageId.fromMessageIdByte(messageIdByte);
        for (int i = 0; i < parameterCount; i++) {
            byte parameterIdByte = buffer.get();
            int i2 = buffer.get();
            buffer.get();
            buffer.get();
            ParameterId parameterId = ParameterId.fromParameterIdByte(parameterIdByte);
            byte[] payload = new byte[i2];
            buffer.get(payload);
            parameters[i] = Parameter.decode(parameterId, payload);
        }
        return new Response(messageId, parameters);
    }

    void sendStateChangeIntent(boolean sendGlobally) {
        Intent intent = new Intent(ACTION_SENSOR_STATE_CHANGED);
        intent.putExtra("EXTRA_SENSOR_CLOSED", this.sensorState == SensorState.SENSOR_STATE_CLOSED);
        intent.putExtra("EXTRA_SENSOR_COUNT", this.sensorCount);
        LocalBroadcastManager.getInstance(getContext()).sendBroadcast(intent);
        if (sendGlobally) {
            getContext().sendBroadcast(intent);
        }
    }

    void handleResponseValue(byte[] value) {
        Response response = decodeResponse(value);
        for (Parameter parameter : response.getParameters()) {
            if (parameter instanceof id.icapps.savera.service.devices.binary_sensor.protocol.parameter.SensorState) {
                if (getDevice().getState() != GBDevice.State.INITIALIZED) {
                    new TransactionBuilder("set device state").add(new SetDeviceStateAction(getDevice(), GBDevice.State.INITIALIZED, getContext())).queue(getQueue());
                }
                id.icapps.savera.service.devices.binary_sensor.protocol.parameter.SensorState stateParameter = (id.icapps.savera.service.devices.binary_sensor.protocol.parameter.SensorState) parameter;
                logger.debug("sensor state: " + stateParameter.getSensorState() + "  count: " + stateParameter.getCount());
                this.sensorState = stateParameter.getSensorState();
                this.sensorCount = stateParameter.getCount();
                sendStateChangeIntent(true);
            }
        }
    }

    private void sendPacketToDevice(byte[] data, TransactionBuilder builder) {
        byte[] fullData = new byte[data.length + 1];
        fullData[0] = 0;
        System.arraycopy(data, 0, fullData, 1, data.length);
        builder.write(getCharacteristic(UUID.fromString(BINARY_SENSOR_CONTROL_CHARACTERISTIC_UUID)), fullData);
    }

    private void sendPacketToDevice(byte[] data) {
        TransactionBuilder builder = new TransactionBuilder("BSS control");
        sendPacketToDevice(data, builder);
        builder.queue(getQueue());
    }

    @Override // id.icapps.savera.service.btle.AbstractBTLEDeviceSupport, id.icapps.savera.service.btle.GattCallback
    public boolean onDescriptorWrite(BluetoothGatt gatt, BluetoothGattDescriptor descriptor, int status) {
        if (status != 0) {
            C2505GB.toast("error setting indication", 1, 3);
        }
        return true;
    }

    @Override // id.icapps.savera.service.btle.AbstractBTLEDeviceSupport
    protected TransactionBuilder initializeDevice(TransactionBuilder builder) {
        logger.debug("initializing device");
        builder.add(new SetDeviceStateAction(getDevice(), GBDevice.State.INITIALIZING, getContext())).notify(getCharacteristic(UUID.fromString(BINARY_SENSOR_RESPONSE_CHARACTERISTIC_UUID)), true);
        SetSensorRequest setSensorRequest = new SetSensorRequest(SensorType.SENSOR_TYPE_OPENING_CLOSING, ReportState.REPORT_STATUS_ENABLED);
        GetSensorRequest getSensorRequest = new GetSensorRequest(SensorType.SENSOR_TYPE_OPENING_CLOSING);
        sendPacketToDevice(getSensorRequest.encode(), builder);
        sendPacketToDevice(setSensorRequest.encode(), builder);
        return builder;
    }
}
