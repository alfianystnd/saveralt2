package io.wax911.emojify.util;

import io.wax911.emojify.contract.model.IEmoji;
import io.wax911.emojify.contract.util.trie.Matches;
import io.wax911.emojify.util.trie.Node;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* compiled from: EmojiTrie.kt */
@Metadata(m858d1 = {"\u00002\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u001e\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0019\n\u0002\b\u0005\u0018\u00002\u00020\u0001B\u0015\u0012\f\u0010\u0002\u001a\b\u0012\u0004\u0012\u00020\u00040\u0003¢\u0006\u0004\b\u0005\u0010\u0006J&\u0010\u000f\u001a\u00020\u00102\b\u0010\u0011\u001a\u0004\u0018\u00010\u00122\b\b\u0002\u0010\u0013\u001a\u00020\n2\b\b\u0002\u0010\u0014\u001a\u00020\nH\u0007J&\u0010\u0015\u001a\u0004\u0018\u00010\u00042\u0006\u0010\u0016\u001a\u00020\u00122\b\b\u0002\u0010\u0013\u001a\u00020\n2\b\b\u0002\u0010\u0014\u001a\u00020\nH\u0007R\u000e\u0010\u0007\u001a\u00020\bX\u0082\u0004¢\u0006\u0002\n\u0000R\u001a\u0010\t\u001a\u00020\nX\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\u000b\u0010\f\"\u0004\b\r\u0010\u000e¨\u0006\u0017"}, m859d2 = {"Lio/wax911/emojify/util/EmojiTrie;", "", "emojis", "", "Lio/wax911/emojify/contract/model/IEmoji;", "<init>", "(Ljava/util/Collection;)V", "root", "Lio/wax911/emojify/util/trie/Node;", "maxDepth", "", "getMaxDepth", "()I", "setMaxDepth", "(I)V", "isEmoji", "Lio/wax911/emojify/contract/util/trie/Matches;", "sequence", "", "start", "end", "getEmoji", "unicode", "emojify_release"}, m860k = 1, m861mv = {2, 0, 0}, m863xi = 48)
/* loaded from: classes19.dex */
public final class EmojiTrie {
    private int maxDepth;
    private final Node root;

    /* JADX WARN: Removed duplicated region for block: B:15:0x0066  */
    /* JADX WARN: Removed duplicated region for block: B:18:0x006b  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    public EmojiTrie(java.util.Collection<? extends io.wax911.emojify.contract.model.IEmoji> r20) {
        /*
            r19 = this;
            r0 = r19
            r1 = r20
            java.lang.String r2 = "emojis"
            kotlin.jvm.internal.Intrinsics.checkNotNullParameter(r1, r2)
            r19.<init>()
            io.wax911.emojify.util.trie.Node r2 = new io.wax911.emojify.util.trie.Node
            r2.<init>()
            r0.root = r2
            r2 = 0
            r3 = r1
            java.lang.Iterable r3 = (java.lang.Iterable) r3
            r4 = 0
            java.util.Iterator r5 = r3.iterator()
        L1d:
            boolean r6 = r5.hasNext()
            if (r6 == 0) goto L7d
            java.lang.Object r6 = r5.next()
            r7 = r6
            io.wax911.emojify.contract.model.IEmoji r7 = (io.wax911.emojify.contract.model.IEmoji) r7
            r8 = 0
            r9 = 0
            io.wax911.emojify.util.trie.Node r9 = r0.root
            java.lang.String r10 = r7.getUnicode()
            char[] r10 = r10.toCharArray()
            java.lang.String r11 = "toCharArray(...)"
            kotlin.jvm.internal.Intrinsics.checkNotNullExpressionValue(r10, r11)
            int r11 = r10.length
            int r2 = kotlin.ranges.RangesKt.coerceAtLeast(r2, r11)
            r11 = r10
            r12 = 0
            int r13 = r11.length
            r15 = 0
        L44:
            if (r15 >= r13) goto L74
            char r16 = r11[r15]
            r17 = r16
            r18 = 0
            if (r9 == 0) goto L59
            r14 = r17
            boolean r17 = r9.hasChild$emojify_release(r14)
            if (r17 != 0) goto L5b
            r17 = 1
            goto L5d
        L59:
            r14 = r17
        L5b:
            r17 = 0
        L5d:
            if (r17 == 0) goto L64
            if (r9 == 0) goto L64
            r9.addChild$emojify_release(r14)
        L64:
            if (r9 == 0) goto L6b
            io.wax911.emojify.util.trie.Node r17 = r9.getChild$emojify_release(r14)
            goto L6d
        L6b:
            r17 = 0
        L6d:
            r9 = r17
            int r15 = r15 + 1
            goto L44
        L74:
            if (r9 == 0) goto L7a
            r9.setEmoji$emojify_release(r7)
        L7a:
            goto L1d
        L7d:
            r0.maxDepth = r2
            return
        */
        throw new UnsupportedOperationException("Method not decompiled: io.wax911.emojify.util.EmojiTrie.<init>(java.util.Collection):void");
    }

    public final int getMaxDepth() {
        return this.maxDepth;
    }

    public final void setMaxDepth(int i) {
        this.maxDepth = i;
    }

    public static /* synthetic */ Matches isEmoji$default(EmojiTrie emojiTrie, char[] cArr, int i, int i2, int i3, Object obj) throws ArrayIndexOutOfBoundsException {
        if ((i3 & 2) != 0) {
            i = 0;
        }
        if ((i3 & 4) != 0) {
            i2 = cArr != null ? cArr.length : 0;
        }
        return emojiTrie.isEmoji(cArr, i, i2);
    }

    public final Matches isEmoji(char[] sequence, int start, int end) throws ArrayIndexOutOfBoundsException {
        if (sequence == null) {
            return Matches.POSSIBLY.INSTANCE;
        }
        if (start < 0 || start > end || end > sequence.length) {
            throw new ArrayIndexOutOfBoundsException("start " + start + ", end " + end + ", length " + sequence.length);
        }
        Node tree = this.root;
        int index = start;
        while (true) {
            if (index < end) {
                if ((tree == null || tree.hasChild$emojify_release(sequence[index])) ? false : true) {
                    return Matches.IMPOSSIBLE.INSTANCE;
                }
                tree = tree != null ? tree.getChild$emojify_release(sequence[index]) : null;
                index++;
            } else {
                if (tree != null && tree.isEndOfEmoji$emojify_release()) {
                    return Matches.EXACTLY.INSTANCE;
                }
                return Matches.POSSIBLY.INSTANCE;
            }
        }
    }

    public final Matches isEmoji(char[] sequence) throws ArrayIndexOutOfBoundsException {
        return isEmoji$default(this, sequence, 0, 0, 6, null);
    }

    public final Matches isEmoji(char[] sequence, int start) throws ArrayIndexOutOfBoundsException {
        return isEmoji$default(this, sequence, start, 0, 4, null);
    }

    public static /* synthetic */ IEmoji getEmoji$default(EmojiTrie emojiTrie, char[] cArr, int i, int i2, int i3, Object obj) throws ArrayIndexOutOfBoundsException {
        if ((i3 & 2) != 0) {
            i = 0;
        }
        if ((i3 & 4) != 0) {
            i2 = cArr.length;
        }
        return emojiTrie.getEmoji(cArr, i, i2);
    }

    public final IEmoji getEmoji(char[] unicode, int start, int end) throws ArrayIndexOutOfBoundsException {
        Intrinsics.checkNotNullParameter(unicode, "unicode");
        if (start < 0 || start > end || end > unicode.length) {
            throw new ArrayIndexOutOfBoundsException("start " + start + ", end " + end + ", length " + unicode.length);
        }
        Node tree = this.root;
        int index = start;
        while (true) {
            Node node = null;
            if (index < end) {
                boolean z = false;
                if (tree != null && !tree.hasChild$emojify_release(unicode[index])) {
                    z = true;
                }
                if (z) {
                    return null;
                }
                if (tree != null) {
                    node = tree.getChild$emojify_release(unicode[index]);
                }
                tree = node;
                index++;
            } else {
                if (tree != null) {
                    return tree.getEmoji();
                }
                return null;
            }
        }
    }

    public final IEmoji getEmoji(char[] unicode) throws ArrayIndexOutOfBoundsException {
        Intrinsics.checkNotNullParameter(unicode, "unicode");
        return getEmoji$default(this, unicode, 0, 0, 6, null);
    }

    public final IEmoji getEmoji(char[] unicode, int start) throws ArrayIndexOutOfBoundsException {
        Intrinsics.checkNotNullParameter(unicode, "unicode");
        return getEmoji$default(this, unicode, start, 0, 4, null);
    }
}
