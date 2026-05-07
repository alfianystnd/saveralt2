package id.icapps.savera.service.devices.sonyswr12.entities.control;

import id.icapps.savera.service.devices.sonyswr12.util.ByteArrayWriter;

/* loaded from: classes8.dex */
public class ControlPointWithValue extends ControlPoint {
    protected final int value;

    public ControlPointWithValue(CommandCode commandCode, int value) {
        super(commandCode);
        if (value < 0 || value > 65535) {
            throw new IllegalArgumentException("command value out of range " + value);
        }
        this.value = value;
    }

    public final byte[] toByteArray() {
        ByteArrayWriter byteArrayWriter = getValueWriter();
        byteArrayWriter.appendUint16(this.value);
        return byteArrayWriter.getByteArray();
    }
}
