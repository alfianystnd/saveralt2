package id.icapps.savera.activities;

import android.os.Bundle;
import android.text.method.LinkMovementMethod;
import android.widget.TextView;
import id.icapps.savera.BuildConfig;
import id.icapps.savera.R;

/* loaded from: classes5.dex */
public class AboutActivity extends AbstractGBActivity {
    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.activities.AbstractGBActivity, androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_about);
        TextView about_version = (TextView) findViewById(R.id.about_version);
        TextView about_hash = (TextView) findViewById(R.id.about_hash);
        about_version.setText(String.format(getString(R.string.about_version), BuildConfig.VERSION_NAME));
        about_hash.setText(String.format(getString(R.string.about_hash), BuildConfig.GIT_HASH_SHORT));
        TextView link1 = (TextView) findViewById(R.id.links1);
        link1.setMovementMethod(LinkMovementMethod.getInstance());
        TextView link2 = (TextView) findViewById(R.id.links2);
        link2.setMovementMethod(LinkMovementMethod.getInstance());
        TextView link3 = (TextView) findViewById(R.id.links3);
        link3.setMovementMethod(LinkMovementMethod.getInstance());
    }
}
