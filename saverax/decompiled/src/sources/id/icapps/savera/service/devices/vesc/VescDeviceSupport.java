package id.icapps.savera.service.devices.vesc;

import android.bluetooth.BluetoothGatt;
import android.bluetooth.BluetoothGattCharacteristic;
import android.bluetooth.BluetoothGattDescriptor;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import id.icapps.savera.GBApplication;
import id.icapps.savera.activities.devicesettings.DeviceSettingsPreferenceConst;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.DeviceType;
import id.icapps.savera.service.btle.TransactionBuilder;
import id.icapps.savera.service.btle.actions.SetDeviceStateAction;
import id.icapps.savera.util.CheckSums;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes3.dex */
public class VescDeviceSupport extends VescBaseDeviceSupport {
    public static final String ACTION_GOT_VALUES = "id.icapps.savera.vesc.action.GOT_VALUES";
    public static final String COMMAND_GET_VALUES = "id.icapps.savera.vesc.command.GET_VALUES";
    public static final String COMMAND_SET_BREAK_CURRENT = "id.icapps.savera.vesc.command.SET_BREAK_CURRENT";
    public static final String COMMAND_SET_CURRENT = "id.icapps.savera.vesc.command.SET_CURRENT";
    public static final String COMMAND_SET_RPM = "id.icapps.savera.vesc.command.SET_RPM";
    public static final String EXTRA_CURRENT = "EXTRA_CURRENT";
    public static final String EXTRA_RPM = "EXTRA_RPM";
    public static final String EXTRA_VOLTAGE = "EXTRA_VOLTAGE";
    private DeviceType deviceType;
    BluetoothGattCharacteristic serialReadCharacteristic;
    BluetoothGattCharacteristic serialWriteCharacteristic;
    private Logger logger = LoggerFactory.getLogger(getClass());
    private ByteBuffer responseBuffer = ByteBuffer.allocate(100);
    BroadcastReceiver commandReceiver = new BroadcastReceiver() { // from class: id.icapps.savera.service.devices.vesc.VescDeviceSupport.1
        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            if (intent.getAction().equals(VescDeviceSupport.COMMAND_SET_RPM)) {
                VescDeviceSupport.this.setRPM(intent.getIntExtra(VescDeviceSupport.EXTRA_RPM, 0));
                return;
            }
            if (intent.getAction().equals(VescDeviceSupport.COMMAND_SET_BREAK_CURRENT)) {
                VescDeviceSupport.this.setBreakCurrent(intent.getIntExtra(VescDeviceSupport.EXTRA_CURRENT, 0));
            } else if (intent.getAction().equals(VescDeviceSupport.COMMAND_SET_CURRENT)) {
                VescDeviceSupport.this.setCurrent(intent.getIntExtra(VescDeviceSupport.EXTRA_CURRENT, 0));
            } else if (intent.getAction().equals(VescDeviceSupport.COMMAND_GET_VALUES)) {
                VescDeviceSupport.this.getValues();
            }
        }
    };

    public VescDeviceSupport(DeviceType type) {
        this.responseBuffer.order(ByteOrder.BIG_ENDIAN);
        this.deviceType = type;
        addSupportedService(UUID.fromString("0000ffe0-0000-1000-8000-00805f9b34fb"));
        addSupportedService(UUID.fromString("0000ffe0-0000-1000-8000-00805f9b34fb"));
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onFetchRecordedData(int dataTypes) {
        getValues();
    }

    @Override // id.icapps.savera.service.btle.AbstractBTLEDeviceSupport
    protected TransactionBuilder initializeDevice(TransactionBuilder builder) {
        this.logger.debug("initializing device");
        builder.add(new SetDeviceStateAction(getDevice(), GBDevice.State.INITIALIZING, getContext()));
        initBroadcast();
        this.serialWriteCharacteristic = getCharacteristic(UUID.fromString("0000ffe0-0000-1000-8000-00805f9b34fb"));
        this.serialReadCharacteristic = getCharacteristic(UUID.fromString("0000ffe1-0000-1000-8000-00805f9b34fb"));
        if (this.serialWriteCharacteristic == null || this.serialReadCharacteristic == null) {
            this.serialWriteCharacteristic = getCharacteristic(UUID.fromString("0000ffe1-0000-1000-8000-00805f9b34fb"));
            this.serialReadCharacteristic = getCharacteristic(UUID.fromString("0000ffe1-0000-1000-8000-00805f9b34fb"));
        }
        builder.notify(this.serialReadCharacteristic, true);
        return builder.add(new SetDeviceStateAction(getDevice(), GBDevice.State.INITIALIZED, getContext()));
    }

    @Override // id.icapps.savera.service.btle.AbstractBTLEDeviceSupport, id.icapps.savera.service.btle.GattCallback
    public boolean onDescriptorWrite(BluetoothGatt gatt, BluetoothGattDescriptor descriptor, int status) {
        super.onDescriptorWrite(gatt, descriptor, status);
        getValues();
        return true;
    }

    @Override // id.icapps.savera.service.btle.AbstractBTLEDeviceSupport, id.icapps.savera.service.btle.GattCallback
    public boolean onCharacteristicChanged(BluetoothGatt gatt, BluetoothGattCharacteristic characteristic) {
        handleRxCharacteristic(characteristic);
        return true;
    }

    private void handleRxCharacteristic(BluetoothGattCharacteristic characteristic) {
        short length;
        if (characteristic != this.serialReadCharacteristic) {
            return;
        }
        this.responseBuffer.put(characteristic.getValue());
        int oldPosition = this.responseBuffer.position();
        this.responseBuffer.position(0);
        byte lengthType = this.responseBuffer.get();
        if (lengthType == 2) {
            length = this.responseBuffer.get();
        } else if (lengthType == 3) {
            length = this.responseBuffer.getShort();
        } else {
            return;
        }
        if (length == oldPosition - 5) {
            this.responseBuffer.position(oldPosition);
            handleResponseBuffer(this.responseBuffer);
            oldPosition = 0;
        }
        this.responseBuffer.position(oldPosition);
    }

    private void handleResponseBuffer(ByteBuffer responseBuffer) {
        int bufferLength = responseBuffer.position();
        int payloadStartPosition = responseBuffer.get(0);
        byte[] payload = new byte[(bufferLength - 3) - payloadStartPosition];
        System.arraycopy(responseBuffer.array(), payloadStartPosition, payload, 0, payload.length);
        CheckSums.getCRC16(payload, 0);
        responseBuffer.getShort(bufferLength - 3);
        byte responseType = payload[0];
        if (responseType == 4) {
            handleResponseValues(responseBuffer);
        }
    }

    private void handleResponseValues(ByteBuffer valueBuffer) {
        valueBuffer.position(3);
        buffer_get_float16(valueBuffer, 10.0d);
        buffer_get_float16(valueBuffer, 10.0d);
        buffer_get_float32(valueBuffer, 100.0d);
        buffer_get_float32(valueBuffer, 100.0d);
        buffer_get_float32(valueBuffer, 100.0d);
        buffer_get_float32(valueBuffer, 100.0d);
        buffer_get_float16(valueBuffer, 1000.0d);
        buffer_get_float32(valueBuffer, 1.0d);
        float v_in = buffer_get_float16(valueBuffer, 10.0d);
        buffer_get_float32(valueBuffer, 10000.0d);
        buffer_get_float32(valueBuffer, 10000.0d);
        buffer_get_float32(valueBuffer, 10000.0d);
        buffer_get_float32(valueBuffer, 10000.0d);
        buffer_get_int32(valueBuffer);
        buffer_get_int32(valueBuffer);
        handleBatteryVoltage(v_in);
        Intent intent = new Intent(ACTION_GOT_VALUES);
        intent.putExtra(EXTRA_VOLTAGE, v_in);
    }

    void handleBatteryVoltage(float voltage) {
        SharedPreferences prefs = GBApplication.getDeviceSpecificSharedPrefs(getDevice().getAddress());
        float minimalVoltage = Float.parseFloat(prefs.getString(DeviceSettingsPreferenceConst.PREF_VESC_MINIMUM_VOLTAGE, "-1"));
        float maximalVoltage = Float.parseFloat(prefs.getString(DeviceSettingsPreferenceConst.PREF_VESC_MAXIMUM_VOLTAGE, "-1"));
        if (minimalVoltage == -1.0f || maximalVoltage == -1.0f) {
            return;
        }
        float voltageAboveMinimum = voltage - minimalVoltage;
        float voltageRange = maximalVoltage - minimalVoltage;
        float fullness = voltageAboveMinimum / voltageRange;
        int fullnessPercent = (int) (100.0f * fullness);
        getDevice().setBatteryLevel(Math.min(Math.max(fullnessPercent, 0), 100));
        getDevice().setBatteryVoltage(voltage);
        getDevice().sendDeviceUpdateIntent(getContext());
    }

    float buffer_get_float16(ByteBuffer buffer, double scale) {
        return (float) (buffer.getShort() / scale);
    }

    float buffer_get_float32(ByteBuffer buffer, double scale) {
        return (float) (buffer.getInt() / scale);
    }

    int buffer_get_int32(ByteBuffer buffer) {
        return buffer.getInt();
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onTestNewFunction() {
        getValues();
    }

    private void getDecodedADC() {
        buildAndQueryPacket(CommandType.COMM_GET_DECODED_ADC, new Object[0]);
    }

    private void initBroadcast() {
        LocalBroadcastManager broadcastManager = LocalBroadcastManager.getInstance(getContext());
        IntentFilter filter = new IntentFilter();
        filter.addAction(COMMAND_SET_RPM);
        filter.addAction(COMMAND_SET_CURRENT);
        filter.addAction(COMMAND_SET_BREAK_CURRENT);
        filter.addAction(COMMAND_GET_VALUES);
        broadcastManager.registerReceiver(this.commandReceiver, filter);
    }

    @Override // id.icapps.savera.service.btle.AbstractBTLEDeviceSupport, id.icapps.savera.service.DeviceSupport
    public void dispose() {
        super.dispose();
        LocalBroadcastManager.getInstance(getContext()).unregisterReceiver(this.commandReceiver);
    }

    public void setCurrent(int currentMillisAmperes) {
        buildAndQueryPacket(CommandType.COMM_SET_CURRENT, Integer.valueOf(currentMillisAmperes));
    }

    public void setBreakCurrent(int breakCurrentMillisAmperes) {
        buildAndQueryPacket(CommandType.COMM_SET_CURRENT_BRAKE, Integer.valueOf(breakCurrentMillisAmperes));
    }

    public void getValues() {
        buildAndQueryPacket(CommandType.COMM_GET_VALUES, new Object[0]);
    }

    public void setRPM(int rpm) {
        buildAndQueryPacket(CommandType.COMM_SET_RPM, Integer.valueOf(rpm));
    }

    public void buildAndQueryPacket(CommandType commandType, Object... args) {
        byte[] data = buildPacket(commandType, args);
        queryPacket(data);
    }

    public void queryPacket(byte[] data) {
        new TransactionBuilder("write serial packet").write(this.serialWriteCharacteristic, data).queue(getQueue());
    }

    public byte[] buildPacket(CommandType commandType, Object... args) {
        int dataLength = 0;
        for (Object arg : args) {
            if (arg instanceof Integer) {
                dataLength += 4;
            } else if (arg instanceof Short) {
                dataLength += 2;
            }
        }
        ByteBuffer buffer = ByteBuffer.allocate(dataLength);
        for (Object arg2 : args) {
            if (arg2 instanceof Integer) {
                buffer.putInt(((Integer) arg2).intValue());
            }
            if (arg2 instanceof Short) {
                buffer.putShort(((Short) arg2).shortValue());
            }
        }
        return buildPacket(commandType, buffer.array());
    }

    public byte[] buildPacket(CommandType commandType, byte[] data) {
        return buildPacket(commandType.getCommandByte(), data);
    }

    private byte[] buildPacket(byte commandByte, byte[] data) {
        byte[] contents = new byte[data.length + 1];
        contents[0] = commandByte;
        System.arraycopy(data, 0, contents, 1, data.length);
        return buildPacket(contents);
    }

    private byte[] buildPacket(byte[] contents) {
        int dataLength = contents.length;
        ByteBuffer buffer = ByteBuffer.allocate((dataLength < 256 ? 5 : 6) + dataLength);
        if (dataLength < 256) {
            buffer.put((byte) 2);
            buffer.put((byte) dataLength);
        } else {
            buffer.put((byte) 3);
            buffer.putShort((short) dataLength);
        }
        buffer.put(contents);
        buffer.putShort((short) CheckSums.getCRC16(contents, 0));
        buffer.put((byte) 3);
        return buffer.array();
    }
}
