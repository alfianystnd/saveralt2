package id.icapps.savera.service.devices.xiaomi;

import id.icapps.savera.service.devices.xiaomi.activity.XiaomiActivityFileFetcher;

/* compiled from: D8$$SyntheticClass */
/* loaded from: classes12.dex */
public final /* synthetic */ class XiaomiBleSupport$1$$ExternalSyntheticLambda1 implements XiaomiChannelHandler {
    public final /* synthetic */ XiaomiActivityFileFetcher f$0;

    @Override // id.icapps.savera.service.devices.xiaomi.XiaomiChannelHandler
    public final void handle(byte[] bArr) {
        this.f$0.addChunk(bArr);
    }
}
