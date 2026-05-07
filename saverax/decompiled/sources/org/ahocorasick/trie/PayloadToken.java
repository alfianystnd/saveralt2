package org.ahocorasick.trie;

/* loaded from: classes19.dex */
public abstract class PayloadToken<T> {
    private String fragment;

    public abstract PayloadEmit<T> getEmit();

    public abstract boolean isMatch();

    public PayloadToken(String fragment) {
        this.fragment = fragment;
    }

    public String getFragment() {
        return this.fragment;
    }
}
