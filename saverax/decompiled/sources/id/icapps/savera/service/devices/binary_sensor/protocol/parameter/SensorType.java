package id.icapps.savera.service.devices.binary_sensor.protocol.parameter;

import id.icapps.savera.service.devices.binary_sensor.protocol.constants.ParameterId;

/* loaded from: classes17.dex */
public class SensorType extends Parameter {
    id.icapps.savera.service.devices.binary_sensor.protocol.constants.SensorType sensorType;

    public SensorType(id.icapps.savera.service.devices.binary_sensor.protocol.constants.SensorType sensorType) {
        super(ParameterId.PARAMETER_ID_SENSOR_TYPE, sensorType.getSensorTypeByte());
        this.sensorType = sensorType;
    }

    public static SensorType decode(byte[] data) {
        return new SensorType(id.icapps.savera.service.devices.binary_sensor.protocol.constants.SensorType.fromSensorTypeByte(data[0]));
    }
}
