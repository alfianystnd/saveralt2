package id.icapps.savera.service.devices.binary_sensor.protocol.constants;

/* loaded from: classes16.dex */
public enum SensorState {
    SENSOR_STATE_CLOSED,
    SENSOR_STATE_OPEN;

    public byte getSensorStateByte() {
        return (byte) ordinal();
    }

    public static SensorState fromSensorStateByte(byte sensorState) {
        for (SensorState value : values()) {
            if (value.getSensorStateByte() == sensorState) {
                return value;
            }
        }
        return null;
    }
}
