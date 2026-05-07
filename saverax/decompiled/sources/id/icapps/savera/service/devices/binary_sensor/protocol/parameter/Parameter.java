package id.icapps.savera.service.devices.binary_sensor.protocol.parameter;

import id.icapps.savera.service.devices.binary_sensor.protocol.constants.ParameterId;
import java.nio.ByteBuffer;

/* loaded from: classes17.dex */
public class Parameter {
    ParameterId parameterId;
    byte[] payload;

    public Parameter(ParameterId parameterId, byte... payload) {
        this.parameterId = parameterId;
        this.payload = payload;
    }

    public ParameterId getParameterId() {
        return this.parameterId;
    }

    public int getPayloadLength() {
        return this.payload.length;
    }

    public byte[] encode() {
        ByteBuffer buffer = ByteBuffer.allocate(this.payload.length + 4);
        buffer.put(this.parameterId.getParameterIdByte()).put((byte) this.payload.length).put((byte) 0).put((byte) 0).put(this.payload);
        return buffer.array();
    }

    public static Parameter decode(ParameterId parameterId, byte[] payload) {
        if (parameterId == ParameterId.PARAMETER_ID_RESULT_CODE) {
            return ResultCode.decode(payload);
        }
        if (parameterId == ParameterId.PARAMETER_ID_REPORT_STATUS) {
            return ReportStatus.decode(payload);
        }
        if (parameterId == ParameterId.PARAMETER_ID_SENSOR_STATUS) {
            return SensorState.decode(payload);
        }
        if (parameterId == ParameterId.PARAMETER_ID_SENSOR_TYPE) {
            return SensorType.decode(payload);
        }
        return null;
    }
}
