package id.icapps.savera.service.devices.binary_sensor.protocol.message;

import id.icapps.savera.service.devices.binary_sensor.protocol.constants.MessageId;
import id.icapps.savera.service.devices.binary_sensor.protocol.constants.SensorType;
import id.icapps.savera.service.devices.binary_sensor.protocol.parameter.Parameter;

/* loaded from: classes5.dex */
public class GetSensorRequest extends Message {
    public GetSensorRequest(SensorType sensorType) {
        super(MessageId.MESSAGE_ID_GET_SENSOR_REQUEST, new Parameter[]{new id.icapps.savera.service.devices.binary_sensor.protocol.parameter.SensorType(sensorType)});
    }
}
