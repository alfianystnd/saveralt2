package org.bouncycastle.shaded.crypto.paddings;

import java.security.SecureRandom;
import org.bouncycastle.shaded.crypto.InvalidCipherTextException;

/* loaded from: classes11.dex */
public interface BlockCipherPadding {
    int addPadding(byte[] bArr, int i);

    String getPaddingName();

    void init(SecureRandom secureRandom) throws IllegalArgumentException;

    int padCount(byte[] bArr) throws InvalidCipherTextException;
}
