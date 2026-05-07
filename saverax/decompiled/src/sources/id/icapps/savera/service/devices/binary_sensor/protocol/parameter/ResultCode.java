package id.icapps.savera.service.devices.binary_sensor.protocol.parameter;

import id.icapps.savera.service.devices.binary_sensor.protocol.constants.ParameterId;

/* loaded from: classes17.dex */
public class ResultCode extends Parameter {
    id.icapps.savera.service.devices.binary_sensor.protocol.constants.ResultCode resultCode;

    public ResultCode(id.icapps.savera.service.devices.binary_sensor.protocol.constants.ResultCode resultCode) {
        super(ParameterId.PARAMETER_ID_RESULT_CODE, resultCode.getResultCodeByte());
        this.resultCode = resultCode;
    }

    public static ResultCode decode(byte[] data) {
        return new ResultCode(id.icapps.savera.service.devices.binary_sensor.protocol.constants.ResultCode.fromResultCodeByte(data[0]));
    }
}
