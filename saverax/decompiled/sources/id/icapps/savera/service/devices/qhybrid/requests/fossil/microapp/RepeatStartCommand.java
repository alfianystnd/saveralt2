package id.icapps.savera.service.devices.qhybrid.requests.fossil.microapp;

/* compiled from: MicroAppCommand.java */
/* loaded from: classes13.dex */
class RepeatStartCommand implements MicroAppCommand {
    private byte count;

    public RepeatStartCommand(byte count) {
        this.count = count;
    }

    @Override // id.icapps.savera.service.devices.qhybrid.requests.fossil.microapp.MicroAppCommand
    public byte[] getData() {
        return new byte[]{-122, 0, this.count};
    }
}
