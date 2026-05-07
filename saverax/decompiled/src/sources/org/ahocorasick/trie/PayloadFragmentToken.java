package org.ahocorasick.trie;

/* loaded from: classes19.dex */
public class PayloadFragmentToken<T> extends PayloadToken<T> {
    public PayloadFragmentToken(String fragment) {
        super(fragment);
    }

    @Override // org.ahocorasick.trie.PayloadToken
    public boolean isMatch() {
        return false;
    }

    @Override // org.ahocorasick.trie.PayloadToken
    public PayloadEmit<T> getEmit() {
        return null;
    }
}
