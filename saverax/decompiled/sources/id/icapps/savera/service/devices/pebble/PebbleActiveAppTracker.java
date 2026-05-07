package id.icapps.savera.service.devices.pebble;

import java.util.UUID;

/* loaded from: classes8.dex */
public class PebbleActiveAppTracker {
    private UUID mPreviousRunningApp = null;
    private UUID mCurrentRunningApp = null;

    public UUID getPreviousRunningApp() {
        return this.mPreviousRunningApp;
    }

    public UUID getCurrentRunningApp() {
        return this.mCurrentRunningApp;
    }

    public void markAppClosed(UUID app) {
        if (this.mCurrentRunningApp == app) {
            if (this.mPreviousRunningApp != null) {
                markAppOpened(this.mPreviousRunningApp);
            } else {
                this.mCurrentRunningApp = null;
            }
        }
    }

    public void markAppOpened(UUID openedApp) {
        if (openedApp.equals(this.mCurrentRunningApp)) {
            return;
        }
        this.mPreviousRunningApp = this.mCurrentRunningApp;
        this.mCurrentRunningApp = openedApp;
    }
}
