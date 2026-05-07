package org.ahocorasick.trie;

/* loaded from: classes19.dex */
public abstract class Token {
    private String fragment;

    public abstract Emit getEmit();

    public abstract boolean isMatch();

    public Token(String fragment) {
        this.fragment = fragment;
    }

    public String getFragment() {
        return this.fragment;
    }
}
