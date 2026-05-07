package androidx.camera.video;

import android.net.Uri;
import androidx.core.util.Preconditions;

/* loaded from: classes.dex */
public abstract class OutputResults {
    public abstract Uri getOutputUri();

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: of */
    public static OutputResults m189of(Uri outputUri) {
        Preconditions.checkNotNull(outputUri, "OutputUri cannot be null.");
        return new AutoValue_OutputResults(outputUri);
    }
}
