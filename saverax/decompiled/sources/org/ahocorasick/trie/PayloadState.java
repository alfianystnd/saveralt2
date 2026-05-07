package org.ahocorasick.trie;

import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

/* loaded from: classes19.dex */
public class PayloadState<T> {
    private final int depth;
    private Set<Payload<T>> emits;
    private PayloadState<T> failure;
    private final PayloadState<T> rootState;
    private final Map<Character, PayloadState<T>> success;

    public PayloadState() {
        this(0);
    }

    public PayloadState(int depth) {
        this.success = new HashMap();
        this.depth = depth;
        this.rootState = depth == 0 ? this : null;
    }

    private PayloadState<T> nextState(Character character, boolean ignoreRootState) {
        PayloadState<T> nextState = this.success.get(character);
        if (!ignoreRootState && nextState == null && this.rootState != null) {
            return this.rootState;
        }
        return nextState;
    }

    public PayloadState<T> nextState(Character character) {
        return nextState(character, false);
    }

    public PayloadState<T> nextStateIgnoreRootState(Character character) {
        return nextState(character, true);
    }

    public PayloadState<T> addState(Character character) {
        PayloadState<T> nextState = nextStateIgnoreRootState(character);
        if (nextState == null) {
            PayloadState<T> nextState2 = new PayloadState<>(this.depth + 1);
            this.success.put(character, nextState2);
            return nextState2;
        }
        return nextState;
    }

    public int getDepth() {
        return this.depth;
    }

    public void addEmit(Payload<T> payload) {
        if (this.emits == null) {
            this.emits = new TreeSet();
        }
        this.emits.add(payload);
    }

    public void addEmit(Collection<Payload<T>> emits) {
        for (Payload<T> emit : emits) {
            addEmit(emit);
        }
    }

    public Collection<Payload<T>> emit() {
        return this.emits == null ? Collections.emptyList() : this.emits;
    }

    public PayloadState<T> failure() {
        return this.failure;
    }

    public void setFailure(PayloadState<T> failState) {
        this.failure = failState;
    }

    public Collection<PayloadState<T>> getStates() {
        return this.success.values();
    }

    public Collection<Character> getTransitions() {
        return this.success.keySet();
    }
}
