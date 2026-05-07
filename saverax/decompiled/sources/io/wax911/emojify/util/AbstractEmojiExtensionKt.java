package io.wax911.emojify.util;

import io.wax911.emojify.contract.model.IEmoji;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* compiled from: AbstractEmojiExtension.kt */
@Metadata(m858d1 = {"\u0000\u0012\n\u0000\n\u0002\u0010\u000e\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\u001a\u0014\u0010\u0000\u001a\u00020\u0001*\u00020\u00022\b\u0010\u0003\u001a\u0004\u0018\u00010\u0004¨\u0006\u0005"}, m859d2 = {"getUnicode", "", "Lio/wax911/emojify/contract/model/IEmoji;", "fitzpatrick", "Lio/wax911/emojify/util/Fitzpatrick;", "emojify_release"}, m860k = 2, m861mv = {2, 0, 0}, m863xi = 48)
/* loaded from: classes19.dex */
public final class AbstractEmojiExtensionKt {
    public static final String getUnicode(IEmoji $this$getUnicode, Fitzpatrick fitzpatrick) throws UnsupportedOperationException {
        Intrinsics.checkNotNullParameter($this$getUnicode, "<this>");
        if (!$this$getUnicode.getSupportsFitzpatrick()) {
            throw new UnsupportedOperationException("Cannot get the unicode with a fitzpatrick modifier,\nthe emoji doesn't support fitzpatrick.");
        }
        if (fitzpatrick == null) {
            return $this$getUnicode.getUnicode();
        }
        return $this$getUnicode.getUnicode() + fitzpatrick.getUnicode();
    }
}
