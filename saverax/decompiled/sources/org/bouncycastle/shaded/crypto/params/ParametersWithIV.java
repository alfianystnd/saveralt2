package org.bouncycastle.shaded.crypto.params;

import org.bouncycastle.shaded.crypto.CipherParameters;

/* loaded from: classes4.dex */
public class ParametersWithIV implements CipherParameters {

    /* renamed from: iv */
    private byte[] f906iv;
    private CipherParameters parameters;

    public ParametersWithIV(CipherParameters parameters, byte[] iv) {
        this(parameters, iv, 0, iv.length);
    }

    public ParametersWithIV(CipherParameters parameters, byte[] iv, int ivOff, int ivLen) {
        this.f906iv = new byte[ivLen];
        this.parameters = parameters;
        System.arraycopy(iv, ivOff, this.f906iv, 0, ivLen);
    }

    public byte[] getIV() {
        return this.f906iv;
    }

    public CipherParameters getParameters() {
        return this.parameters;
    }
}
