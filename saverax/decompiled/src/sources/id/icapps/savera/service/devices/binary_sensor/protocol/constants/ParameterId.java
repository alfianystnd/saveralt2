package id.icapps.savera.service.devices.binary_sensor.protocol.constants;

/* loaded from: classes16.dex */
public enum ParameterId {
    PARAMETER_ID_RESULT_CODE((byte) 0),
    PARAMETER_ID_CANCEL((byte) 1),
    PARAMETER_ID_SENSOR_TYPE((byte) 2),
    PARAMETER_ID_REPORT_STATUS((byte) 3),
    PARAMETER_ID_SENSOR_STATUS((byte) 10),
    PARAMETER_ID_MULTIPLE_SENSOR_STATUS((byte) 11),
    PARAMETER_ID_NAME((byte) 12);


    /* renamed from: id, reason: collision with root package name */
    private byte f201id;

    ParameterId(byte id2) {
        this.f201id = id2;
    }

    public byte getParameterIdByte() {
        return this.f201id;
    }

    public static ParameterId fromParameterIdByte(byte parameterId) {
        for (ParameterId id2 : values()) {
            if (id2.getParameterIdByte() == parameterId) {
                return id2;
            }
        }
        return null;
    }
}
