package org.bouncycastle.shaded.crypto;

/* loaded from: classes14.dex */
public interface SkippingCipher {
    long getPosition();

    long seekTo(long j);

    long skip(long j);
}
