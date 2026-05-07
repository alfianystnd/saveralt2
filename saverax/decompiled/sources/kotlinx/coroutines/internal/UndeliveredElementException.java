package kotlinx.coroutines.internal;

import id.icapps.savera.util.C2505GB;
import kotlin.Metadata;

/* compiled from: OnUndeliveredElement.kt */
@Metadata(m858d1 = {"\u0000\u001c\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0010\u0003\n\u0002\b\u0002\b\u0000\u0018\u00002\u00060\u0001j\u0002`\u0002B\u0015\u0012\u0006\u0010\u0003\u001a\u00020\u0004\u0012\u0006\u0010\u0005\u001a\u00020\u0006¢\u0006\u0002\u0010\u0007¨\u0006\b"}, m859d2 = {"Lkotlinx/coroutines/internal/UndeliveredElementException;", "Ljava/lang/RuntimeException;", "Lkotlin/RuntimeException;", C2505GB.DISPLAY_MESSAGE_MESSAGE, "", "cause", "", "(Ljava/lang/String;Ljava/lang/Throwable;)V", "kotlinx-coroutines-core"}, m860k = 1, m861mv = {1, 6, 0}, m863xi = 48)
/* loaded from: classes19.dex */
public final class UndeliveredElementException extends RuntimeException {
    public UndeliveredElementException(String message, Throwable cause) {
        super(message, cause);
    }
}
