package id.icapps.savera.service.devices.huami.zeppos;

import android.content.Context;
import id.icapps.savera.GBApplication;
import id.icapps.savera.deviceevents.GBDeviceEvent;
import id.icapps.savera.devices.DeviceCoordinator;
import id.icapps.savera.devices.huami.zeppos.ZeppOsCoordinator;
import id.icapps.savera.service.btle.TransactionBuilder;
import id.icapps.savera.service.devices.huami.zeppos.services.ZeppOsAlexaService;
import id.icapps.savera.util.Prefs;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes10.dex */
public abstract class AbstractZeppOsService {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) ZeppOsAlexaService.class);
    private boolean encrypted;
    private final ZeppOsSupport mSupport;

    public abstract short getEndpoint();

    public abstract void handlePayload(byte[] bArr);

    public AbstractZeppOsService(ZeppOsSupport support, boolean encryptedDefault) {
        this.mSupport = support;
        this.encrypted = encryptedDefault;
    }

    public final boolean isEncrypted() {
        return this.encrypted;
    }

    public final void setEncrypted(boolean encrypted) {
        if (encrypted != this.encrypted) {
            LOG.warn("Replacing encrypted flag for {}, {} -> {}", getClass().getSimpleName(), Boolean.valueOf(this.encrypted), Boolean.valueOf(encrypted));
        }
        this.encrypted = encrypted;
    }

    public boolean onSendConfiguration(String config, Prefs prefs) {
        return false;
    }

    public void initialize(TransactionBuilder builder) {
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public ZeppOsSupport getSupport() {
        return this.mSupport;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public ZeppOsCoordinator getCoordinator() {
        DeviceCoordinator coordinator = getSupport().getDevice().getDeviceCoordinator();
        return (ZeppOsCoordinator) coordinator;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public Prefs getDevicePrefs() {
        return new Prefs(GBApplication.getDeviceSpecificSharedPrefs(getSupport().getDevice().getAddress()));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void write(String taskName, byte b) {
        write(taskName, new byte[]{b});
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void write(String taskName, byte[] data) {
        this.mSupport.writeToChunked2021(taskName, getEndpoint(), data, isEncrypted());
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void write(TransactionBuilder builder, byte b) {
        write(builder, new byte[]{b});
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void write(TransactionBuilder builder, byte[] data) {
        this.mSupport.writeToChunked2021(builder, getEndpoint(), data, isEncrypted());
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void evaluateGBDeviceEvent(GBDeviceEvent event) {
        getSupport().evaluateGBDeviceEvent(event);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public Context getContext() {
        return getSupport().getContext();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public static Boolean booleanFromByte(byte b) {
        switch (b) {
            case 0:
                return false;
            case 1:
                return true;
            default:
                return null;
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public byte bool(boolean z) {
        return z ? (byte) 1 : (byte) 0;
    }
}
