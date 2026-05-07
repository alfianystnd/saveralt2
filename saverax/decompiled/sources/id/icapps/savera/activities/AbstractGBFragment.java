package id.icapps.savera.activities;

import androidx.fragment.app.Fragment;

/* loaded from: classes5.dex */
public abstract class AbstractGBFragment extends Fragment {
    private boolean mVisibleInActivity;

    protected abstract CharSequence getTitle();

    /* JADX INFO: Access modifiers changed from: protected */
    public void onMadeVisibleInActivity() {
    }

    public void onMadeInvisibleInActivity() {
        this.mVisibleInActivity = false;
    }

    public boolean isVisibleInActivity() {
        return this.mVisibleInActivity;
    }

    public void onMadeVisibleInActivityInternal() {
        this.mVisibleInActivity = true;
        if (isVisible()) {
            onMadeVisibleInActivity();
        }
    }
}
