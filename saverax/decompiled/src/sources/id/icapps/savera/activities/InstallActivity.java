package id.icapps.savera.activities;

import android.graphics.Bitmap;
import id.icapps.savera.model.ItemWithDetails;

/* loaded from: classes5.dex */
public interface InstallActivity {
    void clearInstallItems();

    CharSequence getInfoText();

    void setInfoText(String str);

    void setInstallEnabled(boolean z);

    void setInstallItem(ItemWithDetails itemWithDetails);

    void setPreview(Bitmap bitmap);
}
