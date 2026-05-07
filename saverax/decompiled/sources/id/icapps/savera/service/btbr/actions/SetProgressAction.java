package id.icapps.savera.service.btbr.actions;

import android.bluetooth.BluetoothSocket;
import android.content.Context;
import android.content.Intent;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import id.icapps.savera.model.ActivitySummaryEntries;
import id.icapps.savera.util.C2505GB;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes17.dex */
public class SetProgressAction extends PlainAction {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) SetProgressAction.class);
    private final Context context;
    private final boolean ongoing;
    private final int percentage;
    private final String text;

    public SetProgressAction(String text, boolean ongoing, int percentage, Context context) {
        this.text = text;
        this.ongoing = ongoing;
        this.percentage = percentage;
        this.context = context;
    }

    @Override // id.icapps.savera.service.btbr.BtBRAction
    public boolean run(BluetoothSocket unused) {
        LOG.info(toString());
        C2505GB.updateInstallNotification(this.text, this.ongoing, this.percentage, this.context);
        LocalBroadcastManager broadcastManager = LocalBroadcastManager.getInstance(this.context);
        broadcastManager.sendBroadcast(new Intent(C2505GB.ACTION_SET_PROGRESS_BAR).putExtra("progress", this.percentage));
        return true;
    }

    @Override // id.icapps.savera.service.btbr.actions.PlainAction, id.icapps.savera.service.btbr.BtBRAction
    public String toString() {
        return getCreationTime() + ": " + getClass().getSimpleName() + ": " + this.text + "; " + this.percentage + ActivitySummaryEntries.UNIT_PERCENTAGE;
    }
}
