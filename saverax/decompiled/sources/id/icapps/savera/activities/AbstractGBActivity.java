package id.icapps.savera.activities;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import id.icapps.savera.C1661R;
import id.icapps.savera.GBApplication;
import id.icapps.savera.util.AndroidUtils;
import java.util.Locale;

/* loaded from: classes5.dex */
public abstract class AbstractGBActivity extends AppCompatActivity implements GBActivity {
    public static final int NONE = 0;
    public static final int NO_ACTIONBAR = 1;
    private boolean isLanguageInvalid = false;
    private final BroadcastReceiver mReceiver = new BroadcastReceiver() { // from class: id.icapps.savera.activities.AbstractGBActivity.1
        /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            char c;
            String action = intent.getAction();
            if (action == null) {
                return;
            }
            switch (action.hashCode()) {
                case -565442869:
                    if (action.equals(GBApplication.ACTION_LANGUAGE_CHANGE)) {
                        c = 0;
                        break;
                    }
                    c = 65535;
                    break;
                case 370938491:
                    if (action.equals(GBApplication.ACTION_QUIT)) {
                        c = 2;
                        break;
                    }
                    c = 65535;
                    break;
                case 995900178:
                    if (action.equals(GBApplication.ACTION_THEME_CHANGE)) {
                        c = 1;
                        break;
                    }
                    c = 65535;
                    break;
                default:
                    c = 65535;
                    break;
            }
            switch (c) {
                case 0:
                    AbstractGBActivity.this.setLanguage(GBApplication.getLanguage(), true);
                    return;
                case 1:
                    AbstractGBActivity.this.recreate();
                    return;
                case 2:
                    AbstractGBActivity.this.finish();
                    return;
                default:
                    return;
            }
        }
    };

    @Override // id.icapps.savera.activities.GBActivity
    public void setLanguage(Locale language, boolean invalidateLanguage) {
        if (invalidateLanguage) {
            this.isLanguageInvalid = true;
        }
        AndroidUtils.setLanguage(this, language);
    }

    public static void init(GBActivity activity) {
        init(activity, 0);
    }

    public static void init(GBActivity activity, int flags) {
        if (GBApplication.areDynamicColorsEnabled()) {
            if (GBApplication.isDarkThemeEnabled()) {
                if ((flags & 1) != 0) {
                    if (GBApplication.isAmoledBlackEnabled()) {
                        activity.setTheme(C1661R.style.GadgetbridgeThemeDynamicDarkAmoled_NoActionBar);
                    } else {
                        activity.setTheme(C1661R.style.GadgetbridgeThemeDynamicDark_NoActionBar);
                    }
                } else if (GBApplication.isAmoledBlackEnabled()) {
                    activity.setTheme(C1661R.style.GadgetbridgeThemeDynamicDarkAmoled);
                } else {
                    activity.setTheme(C1661R.style.GadgetbridgeThemeDynamicDark);
                }
            } else if ((flags & 1) != 0) {
                activity.setTheme(C1661R.style.GadgetbridgeThemeDynamicLight_NoActionBar);
            } else {
                activity.setTheme(C1661R.style.GadgetbridgeThemeDynamicLight);
            }
        } else if (GBApplication.isDarkThemeEnabled()) {
            if ((flags & 1) != 0) {
                if (GBApplication.isAmoledBlackEnabled()) {
                    activity.setTheme(C1661R.style.GadgetbridgeThemeBlack_NoActionBar);
                } else {
                    activity.setTheme(C1661R.style.GadgetbridgeThemeDark_NoActionBar);
                }
            } else if (GBApplication.isAmoledBlackEnabled()) {
                activity.setTheme(C1661R.style.GadgetbridgeThemeBlack);
            } else {
                activity.setTheme(C1661R.style.GadgetbridgeThemeDark);
            }
        } else if ((flags & 1) != 0) {
            activity.setTheme(C1661R.style.GadgetbridgeTheme_NoActionBar);
        } else {
            activity.setTheme(C1661R.style.GadgetbridgeTheme);
        }
        activity.setLanguage(GBApplication.getLanguage(), false);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    public void onCreate(Bundle savedInstanceState) {
        IntentFilter filterLocal = new IntentFilter();
        filterLocal.addAction(GBApplication.ACTION_QUIT);
        filterLocal.addAction(GBApplication.ACTION_LANGUAGE_CHANGE);
        filterLocal.addAction(GBApplication.ACTION_THEME_CHANGE);
        LocalBroadcastManager.getInstance(this).registerReceiver(this.mReceiver, filterLocal);
        init(this);
        super.onCreate(savedInstanceState);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onResume() {
        super.onResume();
        if (this.isLanguageInvalid) {
            this.isLanguageInvalid = false;
            recreate();
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onDestroy() {
        LocalBroadcastManager.getInstance(this).unregisterReceiver(this.mReceiver);
        super.onDestroy();
    }
}
