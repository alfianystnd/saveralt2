package io.wax911.emojify.util.trie;

import io.wax911.emojify.contract.model.IEmoji;
import java.util.HashMap;
import kotlin.Metadata;

/* compiled from: Node.kt */
@Metadata(m858d1 = {"\u00002\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\u0010\f\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0010\u000b\n\u0002\b\u0006\n\u0002\u0010\u0002\n\u0002\b\u0004\u0018\u00002\u00020\u0001B\u0007¢\u0006\u0004\b\u0002\u0010\u0003J\u0015\u0010\u0012\u001a\u00020\u000f2\u0006\u0010\u0013\u001a\u00020\u0006H\u0000¢\u0006\u0002\b\u0014J\u0015\u0010\u0015\u001a\u00020\u00162\u0006\u0010\u0013\u001a\u00020\u0006H\u0000¢\u0006\u0002\b\u0017J\u0017\u0010\u0018\u001a\u0004\u0018\u00010\u00002\u0006\u0010\u0013\u001a\u00020\u0006H\u0000¢\u0006\u0002\b\u0019R*\u0010\u0004\u001a\u001e\u0012\u0004\u0012\u00020\u0006\u0012\u0004\u0012\u00020\u00000\u0005j\u000e\u0012\u0004\u0012\u00020\u0006\u0012\u0004\u0012\u00020\u0000`\u0007X\u0082\u0004¢\u0006\u0002\n\u0000R\u001c\u0010\b\u001a\u0004\u0018\u00010\tX\u0080\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\n\u0010\u000b\"\u0004\b\f\u0010\rR\u0014\u0010\u000e\u001a\u00020\u000f8@X\u0080\u0004¢\u0006\u0006\u001a\u0004\b\u0010\u0010\u0011¨\u0006\u001a"}, m859d2 = {"Lio/wax911/emojify/util/trie/Node;", "", "<init>", "()V", "children", "Ljava/util/HashMap;", "", "Lkotlin/collections/HashMap;", "emoji", "Lio/wax911/emojify/contract/model/IEmoji;", "getEmoji$emojify_release", "()Lio/wax911/emojify/contract/model/IEmoji;", "setEmoji$emojify_release", "(Lio/wax911/emojify/contract/model/IEmoji;)V", "isEndOfEmoji", "", "isEndOfEmoji$emojify_release", "()Z", "hasChild", "child", "hasChild$emojify_release", "addChild", "", "addChild$emojify_release", "getChild", "getChild$emojify_release", "emojify_release"}, m860k = 1, m861mv = {2, 0, 0}, m863xi = 48)
/* loaded from: classes19.dex */
public final class Node {
    private final HashMap<Character, Node> children = new HashMap<>();
    private IEmoji emoji;

    /* renamed from: getEmoji$emojify_release, reason: from getter */
    public final IEmoji getEmoji() {
        return this.emoji;
    }

    public final void setEmoji$emojify_release(IEmoji iEmoji) {
        this.emoji = iEmoji;
    }

    public final boolean isEndOfEmoji$emojify_release() {
        return this.emoji != null;
    }

    public final boolean hasChild$emojify_release(char child) {
        return this.children.containsKey(Character.valueOf(child));
    }

    public final void addChild$emojify_release(char child) {
        this.children.put(Character.valueOf(child), new Node());
    }

    public final Node getChild$emojify_release(char child) {
        return this.children.get(Character.valueOf(child));
    }
}
