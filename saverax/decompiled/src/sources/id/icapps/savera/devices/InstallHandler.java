package id.icapps.savera.devices;

import id.icapps.savera.activities.InstallActivity;
import id.icapps.savera.impl.GBDevice;

/* loaded from: classes3.dex */
public interface InstallHandler {
    boolean isValid();

    void onStartInstall(GBDevice gBDevice);

    void validateInstallation(InstallActivity installActivity, GBDevice gBDevice);
}
