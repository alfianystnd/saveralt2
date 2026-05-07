package id.icapps.savera.service.receivers;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import id.icapps.savera.GBApplication;
import id.icapps.savera.model.RecordedDataTypes;
import java.util.Date;
import org.apache.commons.lang3.time.DateUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes8.dex */
public class GBAutoFetchReceiver extends BroadcastReceiver {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) GBAutoFetchReceiver.class);
    private Date lastSync = new Date();

    @Override // android.content.BroadcastReceiver
    public void onReceive(Context context, Intent intent) {
        synchronized (this) {
            Date now = new Date();
            long timeSinceLast = now.getTime() - this.lastSync.getTime();
            if (timeSinceLast < 2500) {
                LOG.warn("Throttling auto fetch by {}, last one was {}ms ago", intent.getAction(), Long.valueOf(timeSinceLast));
                return;
            }
            Date nextSync = DateUtils.addMinutes(this.lastSync, GBApplication.getPrefs().getInt("auto_fetch_interval_limit", 0));
            if (nextSync.before(now)) {
                LOG.info("Trigger auto fetch by {}", intent.getAction());
                GBApplication.deviceService().onFetchRecordedData(RecordedDataTypes.TYPE_SYNC);
                this.lastSync = now;
            }
        }
    }
}
