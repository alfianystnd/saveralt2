package id.icapps.savera.service.devices.qhybrid.requests.fossil.microapp;

import id.icapps.savera.devices.makibeshr3.MakibesHR3Constants;
import java.nio.ByteBuffer;

/* compiled from: MicroAppCommand.java */
/* loaded from: classes13.dex */
class VibrateCommand implements MicroAppCommand {
    private VibrationType vibrationType;

    public VibrateCommand(VibrationType vibrationType) {
        this.vibrationType = vibrationType;
    }

    @Override // id.icapps.savera.service.devices.qhybrid.requests.fossil.microapp.MicroAppCommand
    public byte[] getData() {
        return ByteBuffer.wrap(new byte[]{MakibesHR3Constants.CMD_SET_DATE_TIME, 0, 0}).put(2, this.vibrationType.getValue()).array();
    }
}
