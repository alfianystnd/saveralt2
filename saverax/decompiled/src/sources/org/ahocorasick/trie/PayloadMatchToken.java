package org.ahocorasick.trie;

/* loaded from: classes19.dex */
public class PayloadMatchToken<T> extends PayloadToken<T> {
    private final PayloadEmit<T> emit;

    public PayloadMatchToken(String fragment, PayloadEmit<T> emit) {
        super(fragment);
        this.emit = emit;
    }

    @Override // org.ahocorasick.trie.PayloadToken
    public boolean isMatch() {
        return true;
    }

    @Override // org.ahocorasick.trie.PayloadToken
    public PayloadEmit<T> getEmit() {
        return this.emit;
    }
}
