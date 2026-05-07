package org.ahocorasick.trie;

import java.util.Collection;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;
import java.util.concurrent.LinkedBlockingDeque;
import org.ahocorasick.interval.IntervalTree;
import org.ahocorasick.trie.handler.DefaultPayloadEmitHandler;
import org.ahocorasick.trie.handler.PayloadEmitHandler;
import org.ahocorasick.trie.handler.StatefulPayloadEmitHandler;

/* loaded from: classes19.dex */
public class PayloadTrie<T> {
    private final PayloadState<T> rootState = new PayloadState<>();
    private final TrieConfig trieConfig;

    protected PayloadTrie(TrieConfig trieConfig) {
        this.trieConfig = trieConfig;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void addKeyword(String keyword, T emit) {
        if (keyword.isEmpty()) {
            return;
        }
        addState(keyword).addEmit(new Payload<>(keyword, emit));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void addKeyword(String keyword) {
        if (keyword.isEmpty()) {
            return;
        }
        addState(keyword).addEmit(new Payload<>(keyword, null));
    }

    private PayloadState<T> addState(String keyword) {
        PayloadState<T> state = getRootState();
        for (char c : keyword.toCharArray()) {
            Character character = Character.valueOf(c);
            Character adjustedChar = Character.valueOf(isCaseInsensitive() ? Character.toLowerCase(character.charValue()) : character.charValue());
            state = state.addState(adjustedChar);
        }
        return state;
    }

    public Collection<PayloadToken<T>> tokenize(String text) {
        Collection<PayloadToken<T>> tokens = new LinkedList<>();
        Collection<PayloadEmit<T>> collectedEmits = parseText(text);
        int lastCollectedPosition = -1;
        for (PayloadEmit<T> emit : collectedEmits) {
            if (emit.getStart() - lastCollectedPosition > 1) {
                tokens.add(createFragment(emit, text, lastCollectedPosition));
            }
            tokens.add(createMatch(emit, text));
            lastCollectedPosition = emit.getEnd();
        }
        if (text.length() - lastCollectedPosition > 1) {
            tokens.add(createFragment(null, text, lastCollectedPosition));
        }
        return tokens;
    }

    private PayloadToken<T> createFragment(PayloadEmit<T> emit, String text, int lastCollectedPosition) {
        return new PayloadFragmentToken(text.substring(lastCollectedPosition + 1, emit == null ? text.length() : emit.getStart()));
    }

    private PayloadToken<T> createMatch(PayloadEmit<T> emit, String text) {
        return new PayloadMatchToken(text.substring(emit.getStart(), emit.getEnd() + 1), emit);
    }

    public Collection<PayloadEmit<T>> parseText(CharSequence text) {
        return parseText(text, (StatefulPayloadEmitHandler) new DefaultPayloadEmitHandler());
    }

    public Collection<PayloadEmit<T>> parseText(CharSequence text, StatefulPayloadEmitHandler<T> emitHandler) {
        parseText(text, (PayloadEmitHandler) emitHandler);
        List<PayloadEmit<T>> collectedEmits = emitHandler.getEmits();
        if (!this.trieConfig.isAllowOverlaps()) {
            IntervalTree intervalTree = new IntervalTree(collectedEmits);
            intervalTree.removeOverlaps(collectedEmits);
        }
        return collectedEmits;
    }

    public boolean containsMatch(CharSequence text) {
        return firstMatch(text) != null;
    }

    public void parseText(CharSequence text, PayloadEmitHandler<T> emitHandler) {
        PayloadState<T> currentState = getRootState();
        for (int position = 0; position < text.length(); position++) {
            char character = text.charAt(position);
            if (this.trieConfig.isCaseInsensitive()) {
                character = Character.toLowerCase(character);
            }
            currentState = getState(currentState, Character.valueOf(character));
            Collection<Payload<T>> payloads = currentState.emit();
            if (processEmits(text, position, payloads, emitHandler) && this.trieConfig.isStopOnHit()) {
                return;
            }
        }
    }

    public PayloadEmit<T> firstMatch(CharSequence text) {
        if (!this.trieConfig.isAllowOverlaps()) {
            Collection<PayloadEmit<T>> parseText = parseText(text);
            if (parseText != null && !parseText.isEmpty()) {
                return parseText.iterator().next();
            }
            return null;
        }
        PayloadState<T> currentState = getRootState();
        for (int position = 0; position < text.length(); position++) {
            char character = text.charAt(position);
            if (this.trieConfig.isCaseInsensitive()) {
                character = Character.toLowerCase(character);
            }
            currentState = getState(currentState, Character.valueOf(character));
            Collection<Payload<T>> payloads = currentState.emit();
            if (payloads != null && !payloads.isEmpty()) {
                for (Payload<T> payload : payloads) {
                    PayloadEmit<T> emit = new PayloadEmit<>((position - payload.getKeyword().length()) + 1, position, payload.getKeyword(), payload.getData());
                    if (this.trieConfig.isOnlyWholeWords()) {
                        if (!isPartialMatch(text, emit)) {
                            return emit;
                        }
                    } else {
                        return emit;
                    }
                }
            }
        }
        return null;
    }

    private boolean isPartialMatch(CharSequence searchText, PayloadEmit<T> emit) {
        if (emit.getStart() == 0 || !Character.isAlphabetic(searchText.charAt(emit.getStart() - 1))) {
            return emit.getEnd() + 1 != searchText.length() && Character.isAlphabetic(searchText.charAt(emit.getEnd() + 1));
        }
        return true;
    }

    private boolean isPartialMatchWhiteSpaceSeparated(CharSequence searchText, PayloadEmit<T> emit) {
        long size = searchText.length();
        if (emit.getStart() == 0 || Character.isWhitespace(searchText.charAt(emit.getStart() - 1))) {
            return (((long) (emit.getEnd() + 1)) == size || Character.isWhitespace(searchText.charAt(emit.getEnd() + 1))) ? false : true;
        }
        return true;
    }

    private PayloadState<T> getState(PayloadState<T> currentState, Character character) {
        PayloadState<T> newCurrentState = currentState.nextState(character);
        while (newCurrentState == null) {
            currentState = currentState.failure();
            newCurrentState = currentState.nextState(character);
        }
        return newCurrentState;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void constructFailureStates() {
        Queue<PayloadState<T>> queue = new LinkedBlockingDeque<>();
        PayloadState<T> startState = getRootState();
        for (PayloadState<T> depthOneState : startState.getStates()) {
            depthOneState.setFailure(startState);
            queue.add(depthOneState);
        }
        while (!queue.isEmpty()) {
            PayloadState<T> currentState = queue.remove();
            for (Character transition : currentState.getTransitions()) {
                PayloadState<T> targetState = currentState.nextState(transition);
                queue.add(targetState);
                PayloadState<T> traceFailureState = currentState.failure();
                while (traceFailureState.nextState(transition) == null) {
                    traceFailureState = traceFailureState.failure();
                }
                PayloadState<T> newFailureState = traceFailureState.nextState(transition);
                targetState.setFailure(newFailureState);
                targetState.addEmit(newFailureState.emit());
            }
        }
    }

    private boolean processEmits(CharSequence text, int position, Collection<Payload<T>> payloads, PayloadEmitHandler<T> emitHandler) {
        boolean emitted = false;
        for (Payload<T> payload : payloads) {
            boolean z = true;
            PayloadEmit<T> payloadEmit = new PayloadEmit<>((position - payload.getKeyword().length()) + 1, position, payload.getKeyword(), payload.getData());
            if (!this.trieConfig.isOnlyWholeWords() || !isPartialMatch(text, payloadEmit)) {
                if (!this.trieConfig.isOnlyWholeWordsWhiteSpaceSeparated() || !isPartialMatchWhiteSpaceSeparated(text, payloadEmit)) {
                    if (!emitHandler.emit(payloadEmit) && !emitted) {
                        z = false;
                    }
                    emitted = z;
                    if (emitted && this.trieConfig.isStopOnHit()) {
                        break;
                    }
                }
            }
        }
        return emitted;
    }

    private boolean isCaseInsensitive() {
        return this.trieConfig.isCaseInsensitive();
    }

    private PayloadState<T> getRootState() {
        return this.rootState;
    }

    public static <T> PayloadTrieBuilder<T> builder() {
        return new PayloadTrieBuilder<>();
    }

    /* loaded from: classes19.dex */
    public static class PayloadTrieBuilder<T> {
        private final PayloadTrie<T> trie;
        private final TrieConfig trieConfig;

        private PayloadTrieBuilder() {
            this.trieConfig = new TrieConfig();
            this.trie = new PayloadTrie<>(this.trieConfig);
        }

        public PayloadTrieBuilder<T> ignoreCase() {
            this.trieConfig.setCaseInsensitive(true);
            return this;
        }

        public PayloadTrieBuilder<T> ignoreOverlaps() {
            this.trieConfig.setAllowOverlaps(false);
            return this;
        }

        public PayloadTrieBuilder<T> addKeyword(String keyword) {
            this.trie.addKeyword(keyword);
            return this;
        }

        public PayloadTrieBuilder<T> addKeyword(String keyword, T payload) {
            this.trie.addKeyword(keyword, payload);
            return this;
        }

        public PayloadTrieBuilder<T> addKeywords(Collection<Payload<T>> keywords) {
            for (Payload<T> payload : keywords) {
                this.trie.addKeyword(payload.getKeyword(), payload.getData());
            }
            return this;
        }

        public PayloadTrieBuilder<T> onlyWholeWords() {
            this.trieConfig.setOnlyWholeWords(true);
            return this;
        }

        public PayloadTrieBuilder<T> onlyWholeWordsWhiteSpaceSeparated() {
            this.trieConfig.setOnlyWholeWordsWhiteSpaceSeparated(true);
            return this;
        }

        public PayloadTrieBuilder<T> stopOnHit() {
            ((PayloadTrie) this.trie).trieConfig.setStopOnHit(true);
            return this;
        }

        public PayloadTrie<T> build() {
            this.trie.constructFailureStates();
            return this.trie;
        }

        @Deprecated
        public PayloadTrieBuilder<T> caseInsensitive() {
            return ignoreCase();
        }

        @Deprecated
        public PayloadTrieBuilder<T> removeOverlaps() {
            return ignoreOverlaps();
        }
    }
}
