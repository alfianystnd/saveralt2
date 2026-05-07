package id.icapps.savera.service.devices.qhybrid.requests.fossil.microapp;

/* compiled from: MicroAppCommand.java */
/* loaded from: classes13.dex */
class StreamCommand implements MicroAppCommand {
    private byte type;

    public StreamCommand(byte type) {
        this.type = type;
    }

    @Override // id.icapps.savera.service.devices.qhybrid.requests.fossil.microapp.MicroAppCommand
    public byte[] getData() {
        return new byte[]{-117, 0, this.type};
    }
}
