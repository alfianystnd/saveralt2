package no.nordicsemi.android.dfu;

import android.bluetooth.BluetoothGatt;
import android.content.Intent;
import no.nordicsemi.android.dfu.DfuCallback;
import no.nordicsemi.android.dfu.internal.exception.DeviceDisconnectedException;
import no.nordicsemi.android.dfu.internal.exception.DfuException;
import no.nordicsemi.android.dfu.internal.exception.UploadAbortedException;

/* loaded from: classes19.dex */
class DfuServiceProvider implements DfuCallback {
    private boolean mAborted;
    private BaseDfuImpl mImpl;
    private boolean mPaused;

    /* JADX INFO: Access modifiers changed from: package-private */
    public DfuService getServiceImpl(Intent intent, DfuBaseService service, BluetoothGatt gatt) throws DfuException, DeviceDisconnectedException, UploadAbortedException {
        try {
            this.mImpl = new ButtonlessDfuWithBondSharingImpl(intent, service);
            if (this.mImpl.isClientCompatible(intent, gatt)) {
                return this.mImpl;
            }
            this.mImpl = new ButtonlessDfuWithoutBondSharingImpl(intent, service);
            if (this.mImpl.isClientCompatible(intent, gatt)) {
                BaseDfuImpl baseDfuImpl = this.mImpl;
                if (this.mImpl != null) {
                    if (this.mPaused) {
                        this.mImpl.pause();
                    }
                    if (this.mAborted) {
                        this.mImpl.abort();
                    }
                }
                return baseDfuImpl;
            }
            this.mImpl = new SecureDfuImpl(intent, service);
            if (this.mImpl.isClientCompatible(intent, gatt)) {
                BaseDfuImpl baseDfuImpl2 = this.mImpl;
                if (this.mImpl != null) {
                    if (this.mPaused) {
                        this.mImpl.pause();
                    }
                    if (this.mAborted) {
                        this.mImpl.abort();
                    }
                }
                return baseDfuImpl2;
            }
            this.mImpl = new LegacyButtonlessDfuImpl(intent, service);
            if (this.mImpl.isClientCompatible(intent, gatt)) {
                BaseDfuImpl baseDfuImpl3 = this.mImpl;
                if (this.mImpl != null) {
                    if (this.mPaused) {
                        this.mImpl.pause();
                    }
                    if (this.mAborted) {
                        this.mImpl.abort();
                    }
                }
                return baseDfuImpl3;
            }
            this.mImpl = new LegacyDfuImpl(intent, service);
            if (this.mImpl.isClientCompatible(intent, gatt)) {
                BaseDfuImpl baseDfuImpl4 = this.mImpl;
                if (this.mImpl != null) {
                    if (this.mPaused) {
                        this.mImpl.pause();
                    }
                    if (this.mAborted) {
                        this.mImpl.abort();
                    }
                }
                return baseDfuImpl4;
            }
            boolean enableUnsafeExperimentalButtonlessDfuService = intent.getBooleanExtra(DfuBaseService.EXTRA_UNSAFE_EXPERIMENTAL_BUTTONLESS_DFU, false);
            if (enableUnsafeExperimentalButtonlessDfuService) {
                this.mImpl = new ExperimentalButtonlessDfuImpl(intent, service);
                if (this.mImpl.isClientCompatible(intent, gatt)) {
                    BaseDfuImpl baseDfuImpl5 = this.mImpl;
                    if (this.mImpl != null) {
                        if (this.mPaused) {
                            this.mImpl.pause();
                        }
                        if (this.mAborted) {
                            this.mImpl.abort();
                        }
                    }
                    return baseDfuImpl5;
                }
            }
            if (this.mImpl == null) {
                return null;
            }
            if (this.mPaused) {
                this.mImpl.pause();
            }
            if (!this.mAborted) {
                return null;
            }
            this.mImpl.abort();
            return null;
        } finally {
            if (this.mImpl != null) {
                if (this.mPaused) {
                    this.mImpl.pause();
                }
                if (this.mAborted) {
                    this.mImpl.abort();
                }
            }
        }
    }

    @Override // no.nordicsemi.android.dfu.DfuCallback
    public DfuCallback.DfuGattCallback getGattCallback() {
        if (this.mImpl != null) {
            return this.mImpl.getGattCallback();
        }
        return null;
    }

    @Override // no.nordicsemi.android.dfu.DfuCallback
    public void onBondStateChanged(int state) {
        if (this.mImpl != null) {
            this.mImpl.onBondStateChanged(state);
        }
    }

    @Override // no.nordicsemi.android.dfu.DfuController
    public void pause() {
        this.mPaused = true;
    }

    @Override // no.nordicsemi.android.dfu.DfuController
    public void resume() {
        this.mPaused = false;
    }

    @Override // no.nordicsemi.android.dfu.DfuController
    public void abort() {
        this.mAborted = true;
        if (this.mImpl != null) {
            this.mImpl.abort();
        }
    }
}
