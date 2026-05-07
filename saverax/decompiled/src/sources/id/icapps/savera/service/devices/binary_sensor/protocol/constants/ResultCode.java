package id.icapps.savera.service.devices.binary_sensor.protocol.constants;

/* loaded from: classes16.dex */
public enum ResultCode {
    RESULT_CODE_SUCCESS,
    RESULT_CODE_FAILURE;

    public byte getResultCodeByte() {
        return (byte) ordinal();
    }

    public static ResultCode fromResultCodeByte(byte resultCode) {
        for (ResultCode value : values()) {
            if (value.getResultCodeByte() == resultCode) {
                return value;
            }
        }
        return null;
    }
}
