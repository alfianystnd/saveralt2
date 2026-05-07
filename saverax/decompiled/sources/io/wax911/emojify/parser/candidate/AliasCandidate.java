package io.wax911.emojify.parser.candidate;

import io.wax911.emojify.contract.model.IEmoji;
import io.wax911.emojify.util.Fitzpatrick;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* compiled from: AliasCandidate.kt */
@Metadata(m858d1 = {"\u0000\u001e\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0002\b\u000b\b\u0000\u0018\u00002\u00020\u0001B+\b\u0000\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\b\u0010\u0004\u001a\u0004\u0018\u00010\u0005\u0012\u0006\u0010\u0006\u001a\u00020\u0007\u0012\u0006\u0010\b\u001a\u00020\u0007¢\u0006\u0004\b\t\u0010\nR\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u000b\u0010\fR\u0013\u0010\u0004\u001a\u0004\u0018\u00010\u0005¢\u0006\b\n\u0000\u001a\u0004\b\r\u0010\u000eR\u0011\u0010\u0006\u001a\u00020\u0007¢\u0006\b\n\u0000\u001a\u0004\b\u000f\u0010\u0010R\u0011\u0010\b\u001a\u00020\u0007¢\u0006\b\n\u0000\u001a\u0004\b\u0011\u0010\u0010¨\u0006\u0012"}, m859d2 = {"Lio/wax911/emojify/parser/candidate/AliasCandidate;", "", "emoji", "Lio/wax911/emojify/contract/model/IEmoji;", "fitzpatrick", "Lio/wax911/emojify/util/Fitzpatrick;", "startIndex", "", "endIndex", "<init>", "(Lio/wax911/emojify/contract/model/IEmoji;Lio/wax911/emojify/util/Fitzpatrick;II)V", "getEmoji", "()Lio/wax911/emojify/contract/model/IEmoji;", "getFitzpatrick", "()Lio/wax911/emojify/util/Fitzpatrick;", "getStartIndex", "()I", "getEndIndex", "emojify_release"}, m860k = 1, m861mv = {2, 0, 0}, m863xi = 48)
/* loaded from: classes19.dex */
public final class AliasCandidate {
    private final IEmoji emoji;
    private final int endIndex;
    private final Fitzpatrick fitzpatrick;
    private final int startIndex;

    public AliasCandidate(IEmoji emoji, Fitzpatrick fitzpatrick, int startIndex, int endIndex) {
        Intrinsics.checkNotNullParameter(emoji, "emoji");
        this.emoji = emoji;
        this.fitzpatrick = fitzpatrick;
        this.startIndex = startIndex;
        this.endIndex = endIndex;
    }

    public final IEmoji getEmoji() {
        return this.emoji;
    }

    public final Fitzpatrick getFitzpatrick() {
        return this.fitzpatrick;
    }

    public final int getStartIndex() {
        return this.startIndex;
    }

    public final int getEndIndex() {
        return this.endIndex;
    }
}
