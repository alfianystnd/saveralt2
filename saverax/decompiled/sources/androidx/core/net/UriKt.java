package androidx.core.net;

import android.net.Uri;
import ch.qos.logback.core.joran.action.Action;
import java.io.File;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* compiled from: Uri.kt */
@Metadata(m858d1 = {"\u0000\u0012\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0000\u001a\n\u0010\u0000\u001a\u00020\u0001*\u00020\u0002\u001a\r\u0010\u0003\u001a\u00020\u0002*\u00020\u0001H\u0086\b\u001a\r\u0010\u0003\u001a\u00020\u0002*\u00020\u0004H\u0086\b¨\u0006\u0005"}, m859d2 = {"toFile", "Ljava/io/File;", "Landroid/net/Uri;", "toUri", "", "core-ktx_release"}, m860k = 2, m861mv = {1, 8, 0}, m863xi = 48)
/* loaded from: classes.dex */
public final class UriKt {
    public static final Uri toUri(String $this$toUri) {
        return Uri.parse($this$toUri);
    }

    public static final Uri toUri(File $this$toUri) {
        return Uri.fromFile($this$toUri);
    }

    public static final File toFile(Uri $this$toFile) {
        if (!Intrinsics.areEqual($this$toFile.getScheme(), Action.FILE_ATTRIBUTE)) {
            throw new IllegalArgumentException(("Uri lacks 'file' scheme: " + $this$toFile).toString());
        }
        String path = $this$toFile.getPath();
        if (path != null) {
            return new File(path);
        }
        throw new IllegalArgumentException(("Uri path is null: " + $this$toFile).toString());
    }
}
