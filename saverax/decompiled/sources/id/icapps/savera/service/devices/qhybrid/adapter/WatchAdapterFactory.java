package id.icapps.savera.service.devices.qhybrid.adapter;

import id.icapps.savera.service.devices.qhybrid.QHybridSupport;
import id.icapps.savera.service.devices.qhybrid.adapter.fossil.FossilWatchAdapter;
import id.icapps.savera.service.devices.qhybrid.adapter.fossil_hr.FossilHRWatchAdapter;
import id.icapps.savera.service.devices.qhybrid.adapter.misfit.MisfitWatchAdapter;

/* loaded from: classes8.dex */
public final class WatchAdapterFactory {
    public final WatchAdapter createWatchAdapter(String firmwareVersion, QHybridSupport deviceSupport) {
        char hardwareVersion = firmwareVersion.charAt(2);
        if (hardwareVersion != '1' && !firmwareVersion.startsWith("IV0") && !firmwareVersion.startsWith("VA") && !firmwareVersion.startsWith("WA")) {
            char major = firmwareVersion.charAt(6);
            switch (major) {
                case '0':
                    return new MisfitWatchAdapter(deviceSupport);
                case '1':
                    return new MisfitWatchAdapter(deviceSupport);
                case '2':
                    return new FossilWatchAdapter(deviceSupport);
                default:
                    throw new UnsupportedOperationException("Firmware " + firmwareVersion + " not supported");
            }
        }
        return new FossilHRWatchAdapter(deviceSupport);
    }
}
