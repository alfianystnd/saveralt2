package org.ahocorasick.trie;

/* loaded from: classes19.dex */
public class DefaultToken extends Token {
    private PayloadToken<String> payloadToken;

    public DefaultToken(PayloadToken<String> payloadToken) {
        super(payloadToken.getFragment());
        this.payloadToken = payloadToken;
    }

    @Override // org.ahocorasick.trie.Token
    public boolean isMatch() {
        return this.payloadToken.isMatch();
    }

    @Override // org.ahocorasick.trie.Token
    public Emit getEmit() {
        PayloadEmit<String> emit = this.payloadToken.getEmit();
        return new Emit(emit.getStart(), emit.getEnd(), emit.getKeyword());
    }
}
