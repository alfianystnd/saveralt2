package id.icapps.savera.service.devices.binary_sensor.protocol.message;

import id.icapps.savera.service.devices.binary_sensor.protocol.constants.MessageId;
import id.icapps.savera.service.devices.binary_sensor.protocol.constants.ReportState;
import id.icapps.savera.service.devices.binary_sensor.protocol.constants.SensorType;
import id.icapps.savera.service.devices.binary_sensor.protocol.parameter.Parameter;
import id.icapps.savera.service.devices.binary_sensor.protocol.parameter.ReportStatus;

/* loaded from: classes5.dex */
public class SetSensorRequest extends Message {
    public SetSensorRequest(SensorType sensorType, ReportState reportState) {
        super(MessageId.MESSAGE_ID_SET_SENSOR_REQUEST, new Parameter[]{new id.icapps.savera.service.devices.binary_sensor.protocol.parameter.SensorType(sensorType), new ReportStatus(reportState)});
    }
}
