package kotlin.io;

import ch.qos.logback.core.joran.action.Action;
import java.io.File;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* compiled from: Utils.kt */
@Metadata(m858d1 = {"\u0000\u0012\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\b\u0002\u0018\u00002\u00020\u0001B\r\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0002\u0010\u0004¨\u0006\u0005"}, m859d2 = {"Lkotlin/io/TerminateException;", "Lkotlin/io/FileSystemException;", Action.FILE_ATTRIBUTE, "Ljava/io/File;", "(Ljava/io/File;)V", "kotlin-stdlib"}, m860k = 1, m861mv = {1, 8, 0}, m863xi = 48)
/* loaded from: classes19.dex */
final class TerminateException extends FileSystemException {
    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    public TerminateException(File file) {
        super(file, null, null, 6, null);
        Intrinsics.checkNotNullParameter(file, "file");
    }
}
