package androidx.fragment.app;

import android.os.Bundle;
import ch.qos.logback.core.pattern.parser.Parser;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* compiled from: FragmentTransaction.kt */
@Metadata(m858d1 = {"\u0000\"\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\u001a;\u0010\u0000\u001a\u00020\u0001\"\n\b\u0000\u0010\u0002\u0018\u0001*\u00020\u0003*\u00020\u00012\b\b\u0001\u0010\u0004\u001a\u00020\u00052\n\b\u0002\u0010\u0006\u001a\u0004\u0018\u00010\u00072\n\b\u0002\u0010\b\u001a\u0004\u0018\u00010\tH\u0086\b\u001a-\u0010\u0000\u001a\u00020\u0001\"\n\b\u0000\u0010\u0002\u0018\u0001*\u00020\u0003*\u00020\u00012\u0006\u0010\u0006\u001a\u00020\u00072\n\b\u0002\u0010\b\u001a\u0004\u0018\u00010\tH\u0086\b\u001a;\u0010\n\u001a\u00020\u0001\"\n\b\u0000\u0010\u0002\u0018\u0001*\u00020\u0003*\u00020\u00012\b\b\u0001\u0010\u0004\u001a\u00020\u00052\n\b\u0002\u0010\u0006\u001a\u0004\u0018\u00010\u00072\n\b\u0002\u0010\b\u001a\u0004\u0018\u00010\tH\u0086\b¨\u0006\u000b"}, m859d2 = {"add", "Landroidx/fragment/app/FragmentTransaction;", "F", "Landroidx/fragment/app/Fragment;", "containerViewId", "", "tag", "", "args", "Landroid/os/Bundle;", Parser.REPLACE_CONVERTER_WORD, "fragment-ktx_release"}, m860k = 2, m861mv = {1, 8, 0}, m863xi = 48)
/* loaded from: classes.dex */
public final class FragmentTransactionKt {
    public static /* synthetic */ FragmentTransaction add$default(FragmentTransaction $this$add_u24default, int containerViewId, String tag, Bundle args, int i, Object obj) {
        if ((i & 2) != 0) {
            tag = null;
        }
        if ((i & 4) != 0) {
            args = null;
        }
        Intrinsics.reifiedOperationMarker(4, "F");
        return $this$add_u24default.add(containerViewId, Fragment.class, args, tag);
    }

    public static final /* synthetic */ <F extends Fragment> FragmentTransaction add(FragmentTransaction $this$add, int containerViewId, String tag, Bundle args) {
        Intrinsics.reifiedOperationMarker(4, "F");
        return $this$add.add(containerViewId, Fragment.class, args, tag);
    }

    public static /* synthetic */ FragmentTransaction add$default(FragmentTransaction $this$add_u24default, String tag, Bundle args, int i, Object obj) {
        if ((i & 2) != 0) {
            args = null;
        }
        Intrinsics.reifiedOperationMarker(4, "F");
        return $this$add_u24default.add(Fragment.class, args, tag);
    }

    public static final /* synthetic */ <F extends Fragment> FragmentTransaction add(FragmentTransaction $this$add, String tag, Bundle args) {
        Intrinsics.reifiedOperationMarker(4, "F");
        return $this$add.add(Fragment.class, args, tag);
    }

    public static /* synthetic */ FragmentTransaction replace$default(FragmentTransaction $this$replace_u24default, int containerViewId, String tag, Bundle args, int i, Object obj) {
        if ((i & 2) != 0) {
            tag = null;
        }
        if ((i & 4) != 0) {
            args = null;
        }
        Intrinsics.reifiedOperationMarker(4, "F");
        return $this$replace_u24default.replace(containerViewId, Fragment.class, args, tag);
    }

    public static final /* synthetic */ <F extends Fragment> FragmentTransaction replace(FragmentTransaction $this$replace, int containerViewId, String tag, Bundle args) {
        Intrinsics.reifiedOperationMarker(4, "F");
        return $this$replace.replace(containerViewId, Fragment.class, args, tag);
    }
}
