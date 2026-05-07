package no.nordicsemi.android.dfu;

import android.content.Context;
import android.content.Intent;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;

/* loaded from: classes19.dex */
public class DfuServiceController implements DfuController {
    private boolean mAborted;
    private final LocalBroadcastManager mBroadcastManager;
    private boolean mPaused;

    /* JADX INFO: Access modifiers changed from: package-private */
    public DfuServiceController(Context context) {
        this.mBroadcastManager = LocalBroadcastManager.getInstance(context);
    }

    @Override // no.nordicsemi.android.dfu.DfuController
    public void pause() {
        if (!this.mAborted && !this.mPaused) {
            this.mPaused = true;
            Intent pauseAction = new Intent(DfuBaseService.BROADCAST_ACTION);
            pauseAction.putExtra(DfuBaseService.EXTRA_ACTION, 0);
            this.mBroadcastManager.sendBroadcast(pauseAction);
        }
    }

    @Override // no.nordicsemi.android.dfu.DfuController
    public void resume() {
        if (!this.mAborted && this.mPaused) {
            this.mPaused = false;
            Intent pauseAction = new Intent(DfuBaseService.BROADCAST_ACTION);
            pauseAction.putExtra(DfuBaseService.EXTRA_ACTION, 1);
            this.mBroadcastManager.sendBroadcast(pauseAction);
        }
    }

    @Override // no.nordicsemi.android.dfu.DfuController
    public void abort() {
        if (!this.mAborted) {
            this.mAborted = true;
            this.mPaused = false;
            Intent pauseAction = new Intent(DfuBaseService.BROADCAST_ACTION);
            pauseAction.putExtra(DfuBaseService.EXTRA_ACTION, 2);
            this.mBroadcastManager.sendBroadcast(pauseAction);
        }
    }

    public boolean isPaused() {
        return this.mPaused;
    }

    public boolean isAborted() {
        return this.mAborted;
    }
}
