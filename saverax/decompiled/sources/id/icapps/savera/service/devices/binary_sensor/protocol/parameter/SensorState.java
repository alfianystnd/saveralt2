package id.icapps.savera.service.devices.binary_sensor.protocol.parameter;

import id.icapps.savera.service.devices.binary_sensor.protocol.constants.ParameterId;

/* loaded from: classes17.dex */
public class SensorState extends Parameter {
    int count;
    id.icapps.savera.service.devices.binary_sensor.protocol.constants.SensorState sensorState;

    public SensorState(id.icapps.savera.service.devices.binary_sensor.protocol.constants.SensorState sensorState, int count) {
        super(ParameterId.PARAMETER_ID_SENSOR_STATUS, sensorState.getSensorStateByte());
        this.sensorState = sensorState;
        this.count = count;
    }

    public id.icapps.savera.service.devices.binary_sensor.protocol.constants.SensorState getSensorState() {
        return this.sensorState;
    }

    public int getCount() {
        return this.count;
    }

    public static SensorState decode(byte[] data) {
        int dataInt = ((data[1] & 255) << 8) | (data[0] & 255);
        byte stateByte = (byte) (1 & (dataInt >> 11));
        int count = dataInt & 2047;
        return new SensorState(id.icapps.savera.service.devices.binary_sensor.protocol.constants.SensorState.fromSensorStateByte(stateByte), count);
    }
}
