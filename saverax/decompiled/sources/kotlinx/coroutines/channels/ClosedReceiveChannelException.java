package kotlinx.coroutines.channels;

import id.icapps.savera.util.C2505GB;
import java.util.NoSuchElementException;
import kotlin.Metadata;

/* compiled from: Channel.kt */
@Metadata(m858d1 = {"\u0000\u0016\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0002\u0018\u00002\u00060\u0001j\u0002`\u0002B\u000f\u0012\b\u0010\u0003\u001a\u0004\u0018\u00010\u0004¢\u0006\u0002\u0010\u0005¨\u0006\u0006"}, m859d2 = {"Lkotlinx/coroutines/channels/ClosedReceiveChannelException;", "Ljava/util/NoSuchElementException;", "Lkotlin/NoSuchElementException;", C2505GB.DISPLAY_MESSAGE_MESSAGE, "", "(Ljava/lang/String;)V", "kotlinx-coroutines-core"}, m860k = 1, m861mv = {1, 6, 0}, m863xi = 48)
/* loaded from: classes19.dex */
public final class ClosedReceiveChannelException extends NoSuchElementException {
    public ClosedReceiveChannelException(String message) {
        super(message);
    }
}
