package id.icapps.savera.util;

import android.content.Context;
import id.icapps.savera.impl.GBDeviceCandidate;

/* loaded from: classes3.dex */
public interface BondingInterface {
    boolean getAttemptToConnect();

    Context getContext();

    GBDeviceCandidate getCurrentTarget();

    String getMacAddress();

    void onBondingComplete(boolean z);

    void registerBroadcastReceivers();

    void unregisterBroadcastReceivers();
}
