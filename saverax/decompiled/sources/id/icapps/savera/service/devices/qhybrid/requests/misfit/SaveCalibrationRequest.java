package id.icapps.savera.service.devices.qhybrid.requests.misfit;

import id.icapps.savera.devices.pebble.PebbleColor;
import id.icapps.savera.service.devices.qhybrid.requests.Request;

/* loaded from: classes9.dex */
public class SaveCalibrationRequest extends Request {
    @Override // id.icapps.savera.service.devices.qhybrid.requests.Request
    public byte[] getStartSequence() {
        return new byte[]{2, PebbleColor.FashionMagenta, 14};
    }
}
