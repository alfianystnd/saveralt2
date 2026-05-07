package p010j$.io;

import java.io.BufferedReader;
import p010j$.util.stream.Stream;

/* compiled from: D8$$SyntheticClass */
/* loaded from: classes18.dex */
public final /* synthetic */ class BufferedReaderRetargetClass {
    /* JADX WARN: Multi-variable type inference failed */
    public static /* synthetic */ Stream lines(BufferedReader bufferedReader) {
        return bufferedReader instanceof BufferedReaderRetargetInterface ? ((BufferedReaderRetargetInterface) bufferedReader).lines() : DesugarBufferedReader.lines(bufferedReader);
    }
}
