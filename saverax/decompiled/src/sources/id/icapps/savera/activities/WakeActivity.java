package id.icapps.savera.activities;

import android.app.Activity;
import android.app.KeyguardManager;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;

/* loaded from: classes5.dex */
public class WakeActivity extends Activity {
    public static void start(Context context) {
        Intent intent = new Intent(context, (Class<?>) WakeActivity.class);
        intent.addFlags(268435456);
        intent.addFlags(32768);
        intent.addFlags(8388608);
        intent.addFlags(65536);
        context.startActivity(intent);
    }

    private void dismissKeyguard() {
        if (Build.VERSION.SDK_INT >= 27) {
            setTurnScreenOn(true);
            KeyguardManager keyguardManager = (KeyguardManager) getSystemService("keyguard");
            keyguardManager.requestDismissKeyguard(this, null);
            return;
        }
        getWindow().addFlags(6291456);
    }

    @Override // android.app.Activity
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(null);
        dismissKeyguard();
        onBackPressed();
    }
}
