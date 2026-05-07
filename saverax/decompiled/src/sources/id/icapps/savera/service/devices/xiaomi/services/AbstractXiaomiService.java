package id.icapps.savera.service.devices.xiaomi.services;

import android.content.Context;
import id.icapps.savera.GBApplication;
import id.icapps.savera.devices.xiaomi.XiaomiCoordinator;
import id.icapps.savera.proto.xiaomi.XiaomiProto;
import id.icapps.savera.service.devices.xiaomi.XiaomiSupport;
import id.icapps.savera.util.Prefs;
import id.icapps.savera.util.preferences.DevicePrefs;

/* loaded from: classes6.dex */
public abstract class AbstractXiaomiService {
    private final XiaomiSupport mSupport;

    public abstract void handleCommand(XiaomiProto.Command command);

    public AbstractXiaomiService(XiaomiSupport support) {
        this.mSupport = support;
    }

    public void setContext(Context context) {
    }

    public void initialize() {
    }

    public boolean onSendConfiguration(String config, Prefs prefs) {
        return false;
    }

    public XiaomiSupport getSupport() {
        return this.mSupport;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public XiaomiCoordinator getCoordinator() {
        return (XiaomiCoordinator) getSupport().getDevice().getDeviceCoordinator();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public DevicePrefs getDevicePrefs() {
        return GBApplication.getDevicePrefs(getSupport().getDevice());
    }

    public void onDisconnect() {
    }
}
