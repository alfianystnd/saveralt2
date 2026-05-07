package kotlinx.coroutines.sync;

import ch.qos.logback.core.net.SyslogConstants;
import id.icapps.savera.activities.BackupRestoreProgressActivity;
import id.icapps.savera.devices.pebble.PebbleIconID;
import kotlin.Metadata;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.jvm.internal.ContinuationImpl;
import kotlin.coroutines.jvm.internal.DebugMetadata;

/* JADX INFO: Access modifiers changed from: package-private */
/* compiled from: Semaphore.kt */
@Metadata(m860k = 3, m861mv = {1, 6, 0}, m863xi = SyslogConstants.LOG_LOCAL6)
@DebugMetadata(m873c = "kotlinx.coroutines.sync.SemaphoreKt", m874f = "Semaphore.kt", m875i = {0, 0}, m876l = {PebbleIconID.SUNSET}, m877m = "withPermit", m878n = {"$this$withPermit", BackupRestoreProgressActivity.EXTRA_ACTION}, m879s = {"L$0", "L$1"})
/* loaded from: classes19.dex */
public final class SemaphoreKt$withPermit$1<T> extends ContinuationImpl {
    Object L$0;
    Object L$1;
    int label;
    /* synthetic */ Object result;

    /* JADX INFO: Access modifiers changed from: package-private */
    public SemaphoreKt$withPermit$1(Continuation<? super SemaphoreKt$withPermit$1> continuation) {
        super(continuation);
    }

    @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
    public final Object invokeSuspend(Object obj) {
        this.result = obj;
        this.label |= Integer.MIN_VALUE;
        return SemaphoreKt.withPermit(null, null, this);
    }
}
