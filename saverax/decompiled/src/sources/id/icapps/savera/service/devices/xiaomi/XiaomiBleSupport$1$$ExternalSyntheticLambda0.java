package id.icapps.savera.service.devices.xiaomi;

/* compiled from: D8$$SyntheticClass */
/* loaded from: classes12.dex */
public final /* synthetic */ class XiaomiBleSupport$1$$ExternalSyntheticLambda0 implements XiaomiChannelHandler {
    public final /* synthetic */ XiaomiSupport f$0;

    public /* synthetic */ XiaomiBleSupport$1$$ExternalSyntheticLambda0(XiaomiSupport xiaomiSupport) {
        this.f$0 = xiaomiSupport;
    }

    @Override // id.icapps.savera.service.devices.xiaomi.XiaomiChannelHandler
    public final void handle(byte[] bArr) {
        this.f$0.handleCommandBytes(bArr);
    }
}
