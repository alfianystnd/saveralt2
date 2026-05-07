package org.ahocorasick.trie;

/* loaded from: classes19.dex */
public class FragmentToken extends Token {
    public FragmentToken(String fragment) {
        super(fragment);
    }

    @Override // org.ahocorasick.trie.Token
    public boolean isMatch() {
        return false;
    }

    @Override // org.ahocorasick.trie.Token
    public Emit getEmit() {
        return null;
    }
}
