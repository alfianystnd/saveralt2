package kotlinx.coroutines.channels;

import id.icapps.savera.devices.pebble.PebbleIconID;
import kotlin.Metadata;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.jvm.internal.ContinuationImpl;
import kotlin.coroutines.jvm.internal.DebugMetadata;

/* JADX INFO: Access modifiers changed from: package-private */
/* compiled from: Deprecated.kt */
@Metadata(m860k = 3, m861mv = {1, 6, 0}, m863xi = 48)
@DebugMetadata(m873c = "kotlinx.coroutines.channels.ChannelsKt__DeprecatedKt", m874f = "Deprecated.kt", m875i = {0, 0}, m876l = {PebbleIconID.DISMISSED_PHONE_CALL}, m877m = "firstOrNull", m878n = {"$this$consume$iv", "iterator"}, m879s = {"L$0", "L$1"})
/* loaded from: classes19.dex */
public final class ChannelsKt__DeprecatedKt$firstOrNull$1<E> extends ContinuationImpl {
    Object L$0;
    Object L$1;
    int label;
    /* synthetic */ Object result;

    /* JADX INFO: Access modifiers changed from: package-private */
    public ChannelsKt__DeprecatedKt$firstOrNull$1(Continuation<? super ChannelsKt__DeprecatedKt$firstOrNull$1> continuation) {
        super(continuation);
    }

    @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
    public final Object invokeSuspend(Object obj) {
        Object firstOrNull;
        this.result = obj;
        this.label |= Integer.MIN_VALUE;
        firstOrNull = ChannelsKt__DeprecatedKt.firstOrNull(null, this);
        return firstOrNull;
    }
}
