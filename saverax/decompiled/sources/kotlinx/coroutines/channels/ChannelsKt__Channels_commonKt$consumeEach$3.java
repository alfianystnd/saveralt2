package kotlinx.coroutines.channels;

import ch.qos.logback.core.net.SyslogConstants;
import id.icapps.savera.activities.BackupRestoreProgressActivity;
import kotlin.Metadata;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.jvm.internal.ContinuationImpl;
import kotlin.coroutines.jvm.internal.DebugMetadata;
import kotlin.jvm.functions.Function1;

/* JADX INFO: Access modifiers changed from: package-private */
/* compiled from: Channels.common.kt */
@Metadata(m860k = 3, m861mv = {1, 6, 0}, m863xi = SyslogConstants.LOG_LOCAL6)
@DebugMetadata(m873c = "kotlinx.coroutines.channels.ChannelsKt__Channels_commonKt", m874f = "Channels.common.kt", m875i = {0, 0}, m876l = {129}, m877m = "consumeEach", m878n = {BackupRestoreProgressActivity.EXTRA_ACTION, "channel$iv"}, m879s = {"L$0", "L$1"})
/* loaded from: classes19.dex */
public final class ChannelsKt__Channels_commonKt$consumeEach$3<E> extends ContinuationImpl {
    Object L$0;
    Object L$1;
    Object L$2;
    int label;
    /* synthetic */ Object result;

    /* JADX INFO: Access modifiers changed from: package-private */
    public ChannelsKt__Channels_commonKt$consumeEach$3(Continuation<? super ChannelsKt__Channels_commonKt$consumeEach$3> continuation) {
        super(continuation);
    }

    @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
    public final Object invokeSuspend(Object obj) {
        this.result = obj;
        this.label |= Integer.MIN_VALUE;
        return ChannelsKt__Channels_commonKt.consumeEach((BroadcastChannel) null, (Function1) null, this);
    }
}
