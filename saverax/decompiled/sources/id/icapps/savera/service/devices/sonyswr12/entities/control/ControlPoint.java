package id.icapps.savera.service.devices.sonyswr12.entities.control;

import id.icapps.savera.service.devices.sonyswr12.util.ByteArrayWriter;

/* loaded from: classes8.dex */
public abstract class ControlPoint {
    protected final CommandCode code;

    public ControlPoint(CommandCode code) {
        this.code = code;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public final ByteArrayWriter getValueWriter() {
        ByteArrayWriter byteArrayWriter = new ByteArrayWriter();
        byteArrayWriter.appendUint8(this.code.value);
        return byteArrayWriter;
    }
}
