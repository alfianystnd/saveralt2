package id.icapps.savera.service.devices.withingssteelhr.communication.datastructures;

import java.nio.ByteBuffer;

/* loaded from: classes6.dex */
public class Probe extends WithingsStructure {
    private short app;

    /* renamed from: os */
    private short f727os;
    private long version;

    public Probe(short os, short app, long version) {
        this.f727os = os;
        this.app = app;
        this.version = version;
    }

    @Override // id.icapps.savera.service.devices.withingssteelhr.communication.datastructures.WithingsStructure
    public short getLength() {
        return (short) 10;
    }

    @Override // id.icapps.savera.service.devices.withingssteelhr.communication.datastructures.WithingsStructure
    protected void fillinTypeSpecificData(ByteBuffer buffer) {
        buffer.put((byte) (this.f727os & 255));
        buffer.put((byte) (this.app & 255));
        buffer.putInt((int) (this.version & 4294967295L));
    }

    @Override // id.icapps.savera.service.devices.withingssteelhr.communication.datastructures.WithingsStructure
    public short getType() {
        return (short) 298;
    }
}
