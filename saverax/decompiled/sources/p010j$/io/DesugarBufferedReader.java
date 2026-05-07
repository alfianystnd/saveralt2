package p010j$.io;

import java.io.BufferedReader;
import java.util.Iterator;
import p010j$.util.Spliterators;
import p010j$.util.stream.Stream;
import p010j$.util.stream.StreamSupport;

/* loaded from: classes18.dex */
public final /* synthetic */ class DesugarBufferedReader {
    private DesugarBufferedReader() {
    }

    public static Stream lines(BufferedReader bufferedReader) {
        Iterator<String> iter = new DesugarBufferedReaderLinesIterator(bufferedReader);
        return StreamSupport.stream(Spliterators.spliteratorUnknownSize(iter, 272), false);
    }
}
