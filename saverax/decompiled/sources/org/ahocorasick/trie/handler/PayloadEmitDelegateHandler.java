package org.ahocorasick.trie.handler;

import org.ahocorasick.trie.Emit;
import org.ahocorasick.trie.PayloadEmit;

/* loaded from: classes19.dex */
public class PayloadEmitDelegateHandler implements PayloadEmitHandler<String> {
    private EmitHandler handler;

    public PayloadEmitDelegateHandler(EmitHandler handler) {
        this.handler = handler;
    }

    @Override // org.ahocorasick.trie.handler.PayloadEmitHandler
    public boolean emit(PayloadEmit<String> emit) {
        Emit newEmit = new Emit(emit.getStart(), emit.getEnd(), emit.getKeyword());
        return this.handler.emit(newEmit);
    }
}
