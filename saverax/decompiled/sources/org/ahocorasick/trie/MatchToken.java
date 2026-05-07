package org.ahocorasick.trie;

/* loaded from: classes19.dex */
public class MatchToken extends Token {
    private final Emit emit;

    public MatchToken(String fragment, Emit emit) {
        super(fragment);
        this.emit = emit;
    }

    @Override // org.ahocorasick.trie.Token
    public boolean isMatch() {
        return true;
    }

    @Override // org.ahocorasick.trie.Token
    public Emit getEmit() {
        return this.emit;
    }
}
