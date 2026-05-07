package org.ahocorasick.trie;

import java.util.ArrayList;
import java.util.Collection;
import org.ahocorasick.trie.PayloadTrie;
import org.ahocorasick.trie.handler.EmitHandler;
import org.ahocorasick.trie.handler.PayloadEmitDelegateHandler;
import org.ahocorasick.trie.handler.StatefulEmitHandler;
import org.ahocorasick.trie.handler.StatefulPayloadEmitDelegateHandler;
import org.ahocorasick.trie.handler.StatefulPayloadEmitHandler;

/* loaded from: classes19.dex */
public class Trie {
    private final PayloadTrie<String> payloadTrie;

    private Trie(PayloadTrie<String> payloadTrie) {
        this.payloadTrie = payloadTrie;
    }

    public Collection<Token> tokenize(String text) {
        Collection<PayloadToken<String>> tokens = this.payloadTrie.tokenize(text);
        return asTokens(tokens);
    }

    private static Collection<Token> asTokens(Collection<PayloadToken<String>> tokens) {
        Collection<Token> result = new ArrayList<>();
        for (PayloadToken<String> payloadToken : tokens) {
            result.add(new DefaultToken(payloadToken));
        }
        return result;
    }

    private static Collection<Emit> asEmits(Collection<PayloadEmit<String>> emits) {
        Collection<Emit> result = new ArrayList<>();
        for (PayloadEmit<String> emit : emits) {
            result.add(asEmit(emit));
        }
        return result;
    }

    private static Emit asEmit(PayloadEmit<String> payloadEmit) {
        return new Emit(payloadEmit.getStart(), payloadEmit.getEnd(), payloadEmit.getKeyword());
    }

    public Collection<Emit> parseText(CharSequence text) {
        Collection<PayloadEmit<String>> parsedText = this.payloadTrie.parseText(text);
        return asEmits(parsedText);
    }

    public Collection<Emit> parseText(CharSequence text, StatefulEmitHandler emitHandler) {
        Collection<PayloadEmit<String>> parsedText = this.payloadTrie.parseText(text, (StatefulPayloadEmitHandler<String>) new StatefulPayloadEmitDelegateHandler(emitHandler));
        return asEmits(parsedText);
    }

    public boolean containsMatch(CharSequence text) {
        return firstMatch(text) != null;
    }

    public void parseText(CharSequence text, EmitHandler emitHandler) {
        this.payloadTrie.parseText(text, new PayloadEmitDelegateHandler(emitHandler));
    }

    public Emit firstMatch(CharSequence text) {
        PayloadEmit<String> payload = this.payloadTrie.firstMatch(text);
        if (payload == null) {
            return null;
        }
        return new Emit(payload.getStart(), payload.getEnd(), payload.getKeyword());
    }

    public static TrieBuilder builder() {
        return new TrieBuilder();
    }

    /* loaded from: classes19.dex */
    public static class TrieBuilder {
        private final PayloadTrie.PayloadTrieBuilder<String> delegate;

        private TrieBuilder() {
            this.delegate = PayloadTrie.builder();
        }

        public TrieBuilder ignoreCase() {
            this.delegate.ignoreCase();
            return this;
        }

        public TrieBuilder ignoreOverlaps() {
            this.delegate.ignoreOverlaps();
            return this;
        }

        public TrieBuilder addKeyword(String keyword) {
            this.delegate.addKeyword(keyword, null);
            return this;
        }

        public TrieBuilder addKeywords(String... keywords) {
            for (String keyword : keywords) {
                this.delegate.addKeyword(keyword, null);
            }
            return this;
        }

        public TrieBuilder addKeywords(Collection<String> keywords) {
            for (String keyword : keywords) {
                this.delegate.addKeyword(keyword, null);
            }
            return this;
        }

        public TrieBuilder onlyWholeWords() {
            this.delegate.onlyWholeWords();
            return this;
        }

        public TrieBuilder onlyWholeWordsWhiteSpaceSeparated() {
            this.delegate.onlyWholeWordsWhiteSpaceSeparated();
            return this;
        }

        public TrieBuilder stopOnHit() {
            this.delegate.stopOnHit();
            return this;
        }

        public Trie build() {
            PayloadTrie<String> payloadTrie = this.delegate.build();
            return new Trie(payloadTrie);
        }

        public TrieBuilder caseInsensitive() {
            return ignoreCase();
        }

        public TrieBuilder removeOverlaps() {
            return ignoreOverlaps();
        }
    }
}
