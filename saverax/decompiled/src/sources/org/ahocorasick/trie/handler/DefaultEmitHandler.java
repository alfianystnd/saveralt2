package org.ahocorasick.trie.handler;

import java.util.ArrayList;
import java.util.List;
import org.ahocorasick.trie.Emit;

/* loaded from: classes19.dex */
public class DefaultEmitHandler implements StatefulEmitHandler {
    private final List<Emit> emits = new ArrayList();

    @Override // org.ahocorasick.trie.handler.EmitHandler
    public boolean emit(Emit emit) {
        this.emits.add(emit);
        return true;
    }

    @Override // org.ahocorasick.trie.handler.StatefulEmitHandler
    public List<Emit> getEmits() {
        return this.emits;
    }
}
