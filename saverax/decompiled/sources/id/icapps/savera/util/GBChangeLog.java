package id.icapps.savera.util;

import android.content.Context;
import android.content.DialogInterface;
import android.util.SparseArray;
import android.view.View;
import android.webkit.WebView;
import androidx.appcompat.app.AlertDialog;
import com.bumptech.glide.load.Key;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import de.cketti.library.changelog.ChangeLog;
import id.icapps.savera.C1661R;
import id.icapps.savera.GBApplication;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes3.dex */
public class GBChangeLog extends ChangeLog {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) GBChangeLog.class);

    public GBChangeLog(Context context, String css) {
        super(context, css);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // de.cketti.library.changelog.ChangeLog
    public SparseArray<ChangeLog.ReleaseItem> getMasterChangeLog(boolean full) {
        if (GBApplication.isNightly()) {
            try {
                return super.getMasterChangeLog(full);
            } catch (Exception e) {
                LOG.error("Failed to read git changelog for nightly", (Throwable) e);
            }
        }
        return super.getMasterChangeLog(full);
    }

    public AlertDialog getMaterialLogDialog() {
        return getMaterialDialog(isFirstRunEver());
    }

    public AlertDialog getMaterialFullLogDialog() {
        return getMaterialDialog(true);
    }

    public boolean hasChanges(boolean full) {
        return !getChangeLog(full).isEmpty();
    }

    protected AlertDialog getMaterialDialog(boolean full) {
        WebView wv = new WebView(this.mContext);
        wv.setBackgroundColor(0);
        wv.loadDataWithBaseURL(null, getLog(full), "text/html", Key.STRING_CHARSET_NAME, null);
        MaterialAlertDialogBuilder builder = new MaterialAlertDialogBuilder(this.mContext);
        builder.setTitle((CharSequence) this.mContext.getResources().getString(full ? C1661R.string.changelog_full_title : C1661R.string.changelog_title)).setView((View) wv).setCancelable(false).setPositiveButton((CharSequence) this.mContext.getResources().getString(C1661R.string.changelog_ok_button), new DialogInterface.OnClickListener() { // from class: id.icapps.savera.util.GBChangeLog.1
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialog, int which) {
                GBChangeLog.this.updateVersionInPreferences();
            }
        });
        if (!full) {
            builder.setNegativeButton(C1661R.string.changelog_show_full, new DialogInterface.OnClickListener() { // from class: id.icapps.savera.util.GBChangeLog.2
                @Override // android.content.DialogInterface.OnClickListener
                public void onClick(DialogInterface dialog, int id2) {
                    GBChangeLog.this.getMaterialFullLogDialog().show();
                }
            });
        }
        return builder.create();
    }

    public static GBChangeLog createChangeLog(Context context) {
        String css = ChangeLog.DEFAULT_CSS + "body { color: " + AndroidUtils.getTextColorHex(context) + "; }";
        return new GBChangeLog(context, css);
    }
}
