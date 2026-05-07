package id.icapps.savera.devices.lenovo;

/* loaded from: classes14.dex */
public enum DataType {
    STEPS(new byte[]{0, 0}),
    SLEEP(new byte[]{0, 1}),
    HEART_RATE(new byte[]{0, 2}),
    BLOOD_PRESSURE(new byte[]{0, 6}),
    INFRARED_TEMPERATURE(new byte[]{0, 8}),
    ENVIRONMENT_TEMPERATURE(new byte[]{0, 9}),
    AIR_PRESSURE(new byte[]{0, 10});

    private final byte[] value;

    DataType(byte[] value) {
        this.value = value;
    }

    public byte[] getValue() {
        return this.value;
    }

    public static DataType getType(int value) {
        for (DataType type : values()) {
            int intVal = (type.getValue()[1] & 255) | ((type.getValue()[0] & 255) << 8);
            if (intVal == value) {
                return type;
            }
        }
        throw new RuntimeException("No value defined for " + value);
    }
}
