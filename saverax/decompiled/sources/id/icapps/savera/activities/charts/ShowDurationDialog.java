package id.icapps.savera.activities.charts;

import android.app.Dialog;
import android.content.Context;
import android.os.Bundle;
import android.widget.TextView;
import id.icapps.savera.C1661R;

/* loaded from: classes15.dex */
public class ShowDurationDialog extends Dialog {
    private TextView durationLabel;
    private final String mDuration;

    /* JADX INFO: Access modifiers changed from: package-private */
    public ShowDurationDialog(String duration, Context context) {
        super(context);
        this.mDuration = duration;
    }

    @Override // android.app.Dialog
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(C1661R.layout.activity_charts_durationdialog);
        this.durationLabel = (TextView) findViewById(C1661R.id.charts_duration_label);
        setDuration(this.mDuration);
    }

    public void setDuration(String duration) {
        if (this.mDuration != null) {
            this.durationLabel.setText(duration);
        } else {
            this.durationLabel.setText("");
        }
    }
}
