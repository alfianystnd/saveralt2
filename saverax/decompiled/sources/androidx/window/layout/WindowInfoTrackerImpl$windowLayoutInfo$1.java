package androidx.window.layout;

import android.app.Activity;
import kotlin.Metadata;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.jvm.internal.DebugMetadata;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.Intrinsics;
import kotlinx.coroutines.channels.Channel;
import kotlinx.coroutines.flow.FlowCollector;

/* compiled from: WindowInfoTrackerImpl.kt */
@Metadata(m858d1 = {"\u0000\u000e\n\u0000\n\u0002\u0010\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\u0010\u0000\u001a\u00020\u0001*\b\u0012\u0004\u0012\u00020\u00030\u0002H\u008a@"}, m859d2 = {"<anonymous>", "", "Lkotlinx/coroutines/flow/FlowCollector;", "Landroidx/window/layout/WindowLayoutInfo;"}, m860k = 3, m861mv = {1, 6, 0}, m863xi = 48)
@DebugMetadata(m873c = "androidx.window.layout.WindowInfoTrackerImpl$windowLayoutInfo$1", m874f = "WindowInfoTrackerImpl.kt", m875i = {0, 0, 1, 1}, m876l = {54, 55}, m877m = "invokeSuspend", m878n = {"$this$flow", "listener", "$this$flow", "listener"}, m879s = {"L$0", "L$1", "L$0", "L$1"})
/* loaded from: classes.dex */
final class WindowInfoTrackerImpl$windowLayoutInfo$1 extends SuspendLambda implements Function2<FlowCollector<? super WindowLayoutInfo>, Continuation<? super Unit>, Object> {
    final /* synthetic */ Activity $activity;
    private /* synthetic */ Object L$0;
    Object L$1;
    Object L$2;
    int label;
    final /* synthetic */ WindowInfoTrackerImpl this$0;

    /* JADX INFO: Access modifiers changed from: package-private */
    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    public WindowInfoTrackerImpl$windowLayoutInfo$1(WindowInfoTrackerImpl windowInfoTrackerImpl, Activity activity, Continuation<? super WindowInfoTrackerImpl$windowLayoutInfo$1> continuation) {
        super(2, continuation);
        this.this$0 = windowInfoTrackerImpl;
        this.$activity = activity;
    }

    @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
    public final Continuation<Unit> create(Object obj, Continuation<?> continuation) {
        WindowInfoTrackerImpl$windowLayoutInfo$1 windowInfoTrackerImpl$windowLayoutInfo$1 = new WindowInfoTrackerImpl$windowLayoutInfo$1(this.this$0, this.$activity, continuation);
        windowInfoTrackerImpl$windowLayoutInfo$1.L$0 = obj;
        return windowInfoTrackerImpl$windowLayoutInfo$1;
    }

    @Override // kotlin.jvm.functions.Function2
    public final Object invoke(FlowCollector<? super WindowLayoutInfo> flowCollector, Continuation<? super Unit> continuation) {
        return ((WindowInfoTrackerImpl$windowLayoutInfo$1) create(flowCollector, continuation)).invokeSuspend(Unit.INSTANCE);
    }

    /* JADX WARN: Failed to find 'out' block for switch in B:3:0x0006. Please report as an issue. */
    /* JADX WARN: Multi-variable type inference failed */
    /* JADX WARN: Removed duplicated region for block: B:12:0x0079 A[RETURN] */
    /* JADX WARN: Removed duplicated region for block: B:13:0x007a  */
    /* JADX WARN: Removed duplicated region for block: B:17:0x0087 A[Catch: all -> 0x00b1, TRY_LEAVE, TryCatch #0 {all -> 0x00b1, blocks: (B:15:0x007f, B:17:0x0087), top: B:14:0x007f }] */
    /* JADX WARN: Removed duplicated region for block: B:21:0x00a4  */
    /* JADX WARN: Type inference failed for: r1v0, types: [int] */
    /* JADX WARN: Type inference failed for: r1v12 */
    /* JADX WARN: Type inference failed for: r1v13 */
    /* JADX WARN: Type inference failed for: r1v9, types: [androidx.window.layout.WindowInfoTrackerImpl$windowLayoutInfo$1] */
    /* JADX WARN: Unsupported multi-entry loop pattern (BACK_EDGE: B:20:0x00a0 -> B:10:0x0067). Please report as a decompilation issue!!! */
    @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    public final java.lang.Object invokeSuspend(java.lang.Object r10) {
        /*
            r9 = this;
            java.lang.Object r0 = kotlin.coroutines.intrinsics.IntrinsicsKt.getCOROUTINE_SUSPENDED()
            int r1 = r9.label
            switch(r1) {
                case 0: goto L39;
                case 1: goto L24;
                case 2: goto L11;
                default: goto L9;
            }
        L9:
            java.lang.IllegalStateException r10 = new java.lang.IllegalStateException
            java.lang.String r0 = "call to 'resume' before 'invoke' with coroutine"
            r10.<init>(r0)
            throw r10
        L11:
            r1 = r9
            java.lang.Object r2 = r1.L$2
            kotlinx.coroutines.channels.ChannelIterator r2 = (kotlinx.coroutines.channels.ChannelIterator) r2
            java.lang.Object r3 = r1.L$1
            androidx.core.util.Consumer r3 = (androidx.core.util.Consumer) r3
            java.lang.Object r4 = r1.L$0
            kotlinx.coroutines.flow.FlowCollector r4 = (kotlinx.coroutines.flow.FlowCollector) r4
            kotlin.ResultKt.throwOnFailure(r10)     // Catch: java.lang.Throwable -> Lb7
            r5 = r2
            goto La3
        L24:
            r1 = r9
            java.lang.Object r2 = r1.L$2
            kotlinx.coroutines.channels.ChannelIterator r2 = (kotlinx.coroutines.channels.ChannelIterator) r2
            java.lang.Object r3 = r1.L$1
            androidx.core.util.Consumer r3 = (androidx.core.util.Consumer) r3
            java.lang.Object r4 = r1.L$0
            kotlinx.coroutines.flow.FlowCollector r4 = (kotlinx.coroutines.flow.FlowCollector) r4
            kotlin.ResultKt.throwOnFailure(r10)     // Catch: java.lang.Throwable -> Lb7
            r5 = r2
            r2 = r1
            r1 = r0
            r0 = r10
            goto L7f
        L39:
            kotlin.ResultKt.throwOnFailure(r10)
            r1 = r9
            java.lang.Object r2 = r1.L$0
            r4 = r2
            kotlinx.coroutines.flow.FlowCollector r4 = (kotlinx.coroutines.flow.FlowCollector) r4
            kotlinx.coroutines.channels.BufferOverflow r2 = kotlinx.coroutines.channels.BufferOverflow.DROP_OLDEST
            r3 = 4
            r5 = 10
            r6 = 0
            kotlinx.coroutines.channels.Channel r2 = kotlinx.coroutines.channels.ChannelKt.Channel$default(r5, r2, r6, r3, r6)
            androidx.window.layout.WindowInfoTrackerImpl$windowLayoutInfo$1$$ExternalSyntheticLambda0 r3 = new androidx.window.layout.WindowInfoTrackerImpl$windowLayoutInfo$1$$ExternalSyntheticLambda0
            r3.<init>()
            androidx.window.layout.WindowInfoTrackerImpl r5 = r1.this$0
            androidx.window.layout.WindowBackend r5 = androidx.window.layout.WindowInfoTrackerImpl.access$getWindowBackend$p(r5)
            android.app.Activity r6 = r1.$activity
            androidx.profileinstaller.ProfileInstallReceiver$$ExternalSyntheticLambda0 r7 = new androidx.profileinstaller.ProfileInstallReceiver$$ExternalSyntheticLambda0
            r7.<init>()
            r5.registerLayoutChangeCallback(r6, r7, r3)
            kotlinx.coroutines.channels.ChannelIterator r5 = r2.iterator()     // Catch: java.lang.Throwable -> Lb7
        L67:
            r2 = r1
            kotlin.coroutines.Continuation r2 = (kotlin.coroutines.Continuation) r2     // Catch: java.lang.Throwable -> Lb7
            r1.L$0 = r4     // Catch: java.lang.Throwable -> Lb7
            r1.L$1 = r3     // Catch: java.lang.Throwable -> Lb7
            r1.L$2 = r5     // Catch: java.lang.Throwable -> Lb7
            r6 = 1
            r1.label = r6     // Catch: java.lang.Throwable -> Lb7
            java.lang.Object r2 = r5.hasNext(r2)     // Catch: java.lang.Throwable -> Lb7
            if (r2 != r0) goto L7a
            return r0
        L7a:
            r8 = r0
            r0 = r10
            r10 = r2
            r2 = r1
            r1 = r8
        L7f:
            java.lang.Boolean r10 = (java.lang.Boolean) r10     // Catch: java.lang.Throwable -> Lb1
            boolean r10 = r10.booleanValue()     // Catch: java.lang.Throwable -> Lb1
            if (r10 == 0) goto La4
            java.lang.Object r10 = r5.next()     // Catch: java.lang.Throwable -> Lb1
            androidx.window.layout.WindowLayoutInfo r10 = (androidx.window.layout.WindowLayoutInfo) r10     // Catch: java.lang.Throwable -> Lb1
            r6 = r2
            kotlin.coroutines.Continuation r6 = (kotlin.coroutines.Continuation) r6     // Catch: java.lang.Throwable -> Lb1
            r2.L$0 = r4     // Catch: java.lang.Throwable -> Lb1
            r2.L$1 = r3     // Catch: java.lang.Throwable -> Lb1
            r2.L$2 = r5     // Catch: java.lang.Throwable -> Lb1
            r7 = 2
            r2.label = r7     // Catch: java.lang.Throwable -> Lb1
            java.lang.Object r6 = r4.emit(r10, r6)     // Catch: java.lang.Throwable -> Lb1
            if (r6 != r1) goto La0
            return r1
        La0:
            r10 = r0
            r0 = r1
            r1 = r2
        La3:
            goto L67
        La4:
            androidx.window.layout.WindowInfoTrackerImpl r10 = r2.this$0
            androidx.window.layout.WindowBackend r10 = androidx.window.layout.WindowInfoTrackerImpl.access$getWindowBackend$p(r10)
            r10.unregisterLayoutChangeCallback(r3)
            kotlin.Unit r10 = kotlin.Unit.INSTANCE
            return r10
        Lb1:
            r10 = move-exception
            r1 = r2
            r8 = r0
            r0 = r10
            r10 = r8
            goto Lb8
        Lb7:
            r0 = move-exception
        Lb8:
            androidx.window.layout.WindowInfoTrackerImpl r2 = r1.this$0
            androidx.window.layout.WindowBackend r2 = androidx.window.layout.WindowInfoTrackerImpl.access$getWindowBackend$p(r2)
            r2.unregisterLayoutChangeCallback(r3)
            throw r0
        */
        throw new UnsupportedOperationException("Method not decompiled: androidx.window.layout.WindowInfoTrackerImpl$windowLayoutInfo$1.invokeSuspend(java.lang.Object):java.lang.Object");
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* renamed from: invokeSuspend$lambda-0, reason: not valid java name */
    public static final void m1085invokeSuspend$lambda0(Channel $channel, WindowLayoutInfo info) {
        Intrinsics.checkNotNullExpressionValue(info, "info");
        $channel.mo2774trySendJP2dKIU(info);
    }
}
