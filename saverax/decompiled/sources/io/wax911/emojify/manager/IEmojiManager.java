package io.wax911.emojify.manager;

import io.wax911.emojify.contract.model.IEmoji;
import io.wax911.emojify.contract.util.trie.Matches;
import java.util.Collection;
import kotlin.Metadata;

/* compiled from: IEmojiManager.kt */
@Metadata(m858d1 = {"\u00004\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u001e\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0010\u000e\n\u0002\b\u0005\n\u0002\u0010\u000b\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0019\n\u0002\b\u0002\b`\u0018\u00002\u00020\u0001J\u001a\u0010\u0007\u001a\n\u0012\u0004\u0012\u00020\u0004\u0018\u00010\u00032\b\u0010\b\u001a\u0004\u0018\u00010\tH&J\u0014\u0010\n\u001a\u0004\u0018\u00010\u00042\b\u0010\u000b\u001a\u0004\u0018\u00010\tH&J\u0014\u0010\f\u001a\u0004\u0018\u00010\u00042\b\u0010\r\u001a\u0004\u0018\u00010\tH&J\u0012\u0010\u000e\u001a\u00020\u000f2\b\u0010\u0010\u001a\u0004\u0018\u00010\tH&J\u0012\u0010\u0011\u001a\u00020\u000f2\b\u0010\u0010\u001a\u0004\u0018\u00010\tH&J\u0010\u0010\u000e\u001a\u00020\u00122\u0006\u0010\u0013\u001a\u00020\u0014H&J\u000e\u0010\u0015\u001a\b\u0012\u0004\u0012\u00020\t0\u0003H&R\u0018\u0010\u0002\u001a\b\u0012\u0004\u0012\u00020\u00040\u0003X¦\u0004¢\u0006\u0006\u001a\u0004\b\u0005\u0010\u0006¨\u0006\u0016"}, m859d2 = {"Lio/wax911/emojify/manager/IEmojiManager;", "", "emojiList", "", "Lio/wax911/emojify/contract/model/IEmoji;", "getEmojiList", "()Ljava/util/Collection;", "getForTag", "tag", "", "getForAlias", "alias", "getByUnicode", "unicode", "isEmoji", "", "string", "isOnlyEmojis", "Lio/wax911/emojify/contract/util/trie/Matches;", "sequence", "", "getAllTags", "emojify_release"}, m860k = 1, m861mv = {2, 0, 0}, m863xi = 48)
/* loaded from: classes19.dex */
public interface IEmojiManager {
    Collection<String> getAllTags();

    IEmoji getByUnicode(String unicode);

    Collection<IEmoji> getEmojiList();

    IEmoji getForAlias(String alias);

    Collection<IEmoji> getForTag(String tag);

    Matches isEmoji(char[] sequence);

    boolean isEmoji(String string);

    boolean isOnlyEmojis(String string);
}
