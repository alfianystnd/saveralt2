package id.icapps.savera.service.devices.sonyswr12.entities.control;

import id.icapps.savera.service.devices.sonyswr12.util.ByteArrayWriter;
import id.icapps.savera.service.devices.sonyswr12.util.UIntBitWriter;

/* loaded from: classes8.dex */
public final class ControlPointLowVibration extends ControlPoint {
    public boolean incomingCall;
    public boolean notification;
    public boolean smartWakeUp;

    public ControlPointLowVibration(boolean isEnabled) {
        super(CommandCode.LOW_VIBRATION);
        this.smartWakeUp = isEnabled;
        this.incomingCall = isEnabled;
        this.notification = isEnabled;
    }

    public final byte[] toByteArray() {
        UIntBitWriter uIntBitWriter = new UIntBitWriter(16);
        uIntBitWriter.append(13, 0);
        uIntBitWriter.appendBoolean(this.smartWakeUp);
        uIntBitWriter.appendBoolean(this.incomingCall);
        uIntBitWriter.appendBoolean(this.notification);
        ByteArrayWriter byteArrayWriter = getValueWriter();
        byteArrayWriter.appendUint16((int) uIntBitWriter.getValue());
        return byteArrayWriter.getByteArray();
    }
}
