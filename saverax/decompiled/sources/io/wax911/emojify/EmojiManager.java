package io.wax911.emojify;

import android.content.Context;
import android.content.res.AssetManager;
import ch.qos.logback.core.CoreConstants;
import id.icapps.savera.activities.files.FileManagerActivity;
import io.wax911.emojify.contract.model.IEmoji;
import io.wax911.emojify.contract.serializer.IEmojiDeserializer;
import io.wax911.emojify.contract.util.trie.Matches;
import io.wax911.emojify.manager.IEmojiManager;
import io.wax911.emojify.parser.EmojiParserKt;
import io.wax911.emojify.parser.candidate.UnicodeCandidate;
import io.wax911.emojify.util.EmojiTrie;
import java.io.IOException;
import java.io.InputStream;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import kotlin.Lazy;
import kotlin.LazyKt;
import kotlin.Metadata;
import kotlin.Result;
import kotlin.ResultKt;
import kotlin.collections.CollectionsKt;
import kotlin.io.CloseableKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.StringsKt;

/* compiled from: EmojiManager.kt */
@Metadata(m858d1 = {"\u0000L\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u001e\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0002\u0010\u000e\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0010#\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u000b\n\u0002\u0010\u000b\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0019\n\u0002\b\u0003\u0018\u0000 )2\u00020\u0001:\u0001)B\u0017\b\u0000\u0012\f\u0010\u0002\u001a\b\u0012\u0004\u0012\u00020\u00040\u0003¢\u0006\u0004\b\u0005\u0010\u0006J\u001a\u0010\u001a\u001a\n\u0012\u0004\u0012\u00020\u0004\u0018\u00010\u00032\b\u0010\u001b\u001a\u0004\u0018\u00010\u000bH\u0016J\u0014\u0010\u001c\u001a\u0004\u0018\u00010\u00042\b\u0010\u001d\u001a\u0004\u0018\u00010\u000bH\u0016J\u0010\u0010\u001e\u001a\u00020\u000b2\u0006\u0010\u001d\u001a\u00020\u000bH\u0007J\u0014\u0010\u001f\u001a\u0004\u0018\u00010\u00042\b\u0010 \u001a\u0004\u0018\u00010\u000bH\u0016J\u0012\u0010!\u001a\u00020\"2\b\u0010#\u001a\u0004\u0018\u00010\u000bH\u0016J\u0012\u0010$\u001a\u00020\"2\b\u0010#\u001a\u0004\u0018\u00010\u000bH\u0016J\u0010\u0010!\u001a\u00020%2\u0006\u0010&\u001a\u00020'H\u0016J\u000e\u0010(\u001a\b\u0012\u0004\u0012\u00020\u000b0\u0003H\u0016R\u001a\u0010\u0002\u001a\b\u0012\u0004\u0012\u00020\u00040\u0003X\u0096\u0004¢\u0006\b\n\u0000\u001a\u0004\b\u0007\u0010\bR7\u0010\t\u001a\u001e\u0012\u0004\u0012\u00020\u000b\u0012\u0004\u0012\u00020\u00040\nj\u000e\u0012\u0004\u0012\u00020\u000b\u0012\u0004\u0012\u00020\u0004`\f8BX\u0082\u0084\u0002¢\u0006\f\n\u0004\b\u000f\u0010\u0010\u001a\u0004\b\r\u0010\u000eRC\u0010\u0011\u001a*\u0012\u0004\u0012\u00020\u000b\u0012\n\u0012\b\u0012\u0004\u0012\u00020\u00040\u00120\nj\u0014\u0012\u0004\u0012\u00020\u000b\u0012\n\u0012\b\u0012\u0004\u0012\u00020\u00040\u0012`\f8BX\u0082\u0084\u0002¢\u0006\f\n\u0004\b\u0014\u0010\u0010\u001a\u0004\b\u0013\u0010\u000eR\u001b\u0010\u0015\u001a\u00020\u00168@X\u0080\u0084\u0002¢\u0006\f\n\u0004\b\u0019\u0010\u0010\u001a\u0004\b\u0017\u0010\u0018¨\u0006*"}, m859d2 = {"Lio/wax911/emojify/EmojiManager;", "Lio/wax911/emojify/manager/IEmojiManager;", "emojiList", "", "Lio/wax911/emojify/contract/model/IEmoji;", "<init>", "(Ljava/util/Collection;)V", "getEmojiList", "()Ljava/util/Collection;", "emojiByAlias", "Ljava/util/HashMap;", "", "Lkotlin/collections/HashMap;", "getEmojiByAlias", "()Ljava/util/HashMap;", "emojiByAlias$delegate", "Lkotlin/Lazy;", "emojiByTag", "", "getEmojiByTag", "emojiByTag$delegate", "emojiTrie", "Lio/wax911/emojify/util/EmojiTrie;", "getEmojiTrie$emojify_release", "()Lio/wax911/emojify/util/EmojiTrie;", "emojiTrie$delegate", "getForTag", "tag", "getForAlias", "alias", "trimAlias", "getByUnicode", "unicode", "isEmoji", "", "string", "isOnlyEmojis", "Lio/wax911/emojify/contract/util/trie/Matches;", "sequence", "", "getAllTags", "Companion", "emojify_release"}, m860k = 1, m861mv = {2, 0, 0}, m863xi = 48)
/* loaded from: classes19.dex */
public final class EmojiManager implements IEmojiManager {

    /* renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);
    private static final String DEFAULT_EMOJI_PATH = "emoticons/emoji.json";

    /* renamed from: emojiByAlias$delegate, reason: from kotlin metadata */
    private final Lazy emojiByAlias;

    /* renamed from: emojiByTag$delegate, reason: from kotlin metadata */
    private final Lazy emojiByTag;
    private final Collection<IEmoji> emojiList;

    /* renamed from: emojiTrie$delegate, reason: from kotlin metadata */
    private final Lazy emojiTrie;

    /* JADX WARN: Multi-variable type inference failed */
    public EmojiManager(Collection<? extends IEmoji> emojiList) {
        Intrinsics.checkNotNullParameter(emojiList, "emojiList");
        this.emojiList = emojiList;
        this.emojiByAlias = LazyKt.lazy(new Function0() { // from class: io.wax911.emojify.EmojiManager$$ExternalSyntheticLambda0
            @Override // kotlin.jvm.functions.Function0
            public final Object invoke() {
                HashMap emojiByAlias_delegate$lambda$2;
                emojiByAlias_delegate$lambda$2 = EmojiManager.emojiByAlias_delegate$lambda$2(EmojiManager.this);
                return emojiByAlias_delegate$lambda$2;
            }
        });
        this.emojiByTag = LazyKt.lazy(new Function0() { // from class: io.wax911.emojify.EmojiManager$$ExternalSyntheticLambda1
            @Override // kotlin.jvm.functions.Function0
            public final Object invoke() {
                HashMap emojiByTag_delegate$lambda$5;
                emojiByTag_delegate$lambda$5 = EmojiManager.emojiByTag_delegate$lambda$5(EmojiManager.this);
                return emojiByTag_delegate$lambda$5;
            }
        });
        this.emojiTrie = LazyKt.lazy(new Function0() { // from class: io.wax911.emojify.EmojiManager$$ExternalSyntheticLambda2
            @Override // kotlin.jvm.functions.Function0
            public final Object invoke() {
                EmojiTrie emojiTrie_delegate$lambda$6;
                emojiTrie_delegate$lambda$6 = EmojiManager.emojiTrie_delegate$lambda$6(EmojiManager.this);
                return emojiTrie_delegate$lambda$6;
            }
        });
    }

    @Override // io.wax911.emojify.manager.IEmojiManager
    public Collection<IEmoji> getEmojiList() {
        return this.emojiList;
    }

    private final HashMap<String, IEmoji> getEmojiByAlias() {
        return (HashMap) this.emojiByAlias.getValue();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final HashMap emojiByAlias_delegate$lambda$2(EmojiManager this$0) {
        HashMap aliasMap = new HashMap();
        Iterable $this$forEach$iv = this$0.getEmojiList();
        for (Object element$iv : $this$forEach$iv) {
            IEmoji emoji = (IEmoji) element$iv;
            Iterable aliases = emoji.getAliases();
            if (aliases != null) {
                Iterable $this$forEach$iv2 = aliases;
                for (Object element$iv2 : $this$forEach$iv2) {
                    String alias = (String) element$iv2;
                    aliasMap.put(alias, emoji);
                }
            }
        }
        return aliasMap;
    }

    private final HashMap<String, Set<IEmoji>> getEmojiByTag() {
        return (HashMap) this.emojiByTag.getValue();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final HashMap emojiByTag_delegate$lambda$5(EmojiManager this$0) {
        HashMap emojiTagMap = new HashMap();
        Iterable $this$forEach$iv = this$0.getEmojiList();
        for (Object element$iv : $this$forEach$iv) {
            IEmoji emoji = (IEmoji) element$iv;
            Iterable tags = emoji.getTags();
            if (tags != null) {
                Iterable $this$forEach$iv2 = tags;
                for (Object element$iv2 : $this$forEach$iv2) {
                    String tag = (String) element$iv2;
                    if (emojiTagMap.get(tag) == null) {
                        emojiTagMap.put(tag, new HashSet());
                    }
                    Set set = (Set) emojiTagMap.get(tag);
                    if (set != null) {
                        set.add(emoji);
                    }
                }
            }
        }
        return emojiTagMap;
    }

    public final EmojiTrie getEmojiTrie$emojify_release() {
        return (EmojiTrie) this.emojiTrie.getValue();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final EmojiTrie emojiTrie_delegate$lambda$6(EmojiManager this$0) {
        return new EmojiTrie(this$0.getEmojiList());
    }

    @Override // io.wax911.emojify.manager.IEmojiManager
    public Collection<IEmoji> getForTag(String tag) {
        return tag != null ? getEmojiByTag().get(tag) : null;
    }

    @Override // io.wax911.emojify.manager.IEmojiManager
    public IEmoji getForAlias(String alias) {
        if (alias != null) {
            return getEmojiByAlias().get(trimAlias(alias));
        }
        return null;
    }

    public final String trimAlias(String alias) {
        Intrinsics.checkNotNullParameter(alias, "alias");
        int len = alias.length();
        String substring = alias.substring(StringsKt.first(alias) == ':' ? 1 : 0, StringsKt.last(alias) == ':' ? len - 1 : len);
        Intrinsics.checkNotNullExpressionValue(substring, "substring(...)");
        return substring;
    }

    @Override // io.wax911.emojify.manager.IEmojiManager
    public IEmoji getByUnicode(String unicode) {
        if (unicode == null) {
            return null;
        }
        EmojiTrie emojiTrie$emojify_release = getEmojiTrie$emojify_release();
        char[] charArray = unicode.toCharArray();
        Intrinsics.checkNotNullExpressionValue(charArray, "toCharArray(...)");
        return EmojiTrie.getEmoji$default(emojiTrie$emojify_release, charArray, 0, 0, 6, null);
    }

    @Override // io.wax911.emojify.manager.IEmojiManager
    public boolean isEmoji(String string) {
        if (string == null) {
            return false;
        }
        char[] charArray = string.toCharArray();
        Intrinsics.checkNotNullExpressionValue(charArray, "toCharArray(...)");
        UnicodeCandidate unicodeCandidate = EmojiParserKt.nextUnicodeCandidate(this, charArray, 0);
        return unicodeCandidate != null && unicodeCandidate.getEmojiStartIndex() == 0 && unicodeCandidate.getFitzpatrickEndIndex() == string.length();
    }

    @Override // io.wax911.emojify.manager.IEmojiManager
    public boolean isOnlyEmojis(String string) {
        if (string != null) {
            return EmojiParserKt.removeAllEmojis(this, string).length() == 0;
        }
        return false;
    }

    @Override // io.wax911.emojify.manager.IEmojiManager
    public Matches isEmoji(char[] sequence) {
        Intrinsics.checkNotNullParameter(sequence, "sequence");
        return EmojiTrie.isEmoji$default(getEmojiTrie$emojify_release(), sequence, 0, 0, 6, null);
    }

    @Override // io.wax911.emojify.manager.IEmojiManager
    public Collection<String> getAllTags() {
        Set<String> keySet = getEmojiByTag().keySet();
        Intrinsics.checkNotNullExpressionValue(keySet, "<get-keys>(...)");
        return keySet;
    }

    /* compiled from: EmojiManager.kt */
    @Metadata(m858d1 = {"\u00006\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0003\n\u0002\u0010\u000e\n\u0000\n\u0002\u0010 \n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\b\u0086\u0003\u0018\u00002\u00020\u0001B\t\b\u0002¢\u0006\u0004\b\u0002\u0010\u0003J(\u0010\u0006\u001a\b\u0012\u0004\u0012\u00020\b0\u00072\u0006\u0010\t\u001a\u00020\n2\u0006\u0010\u000b\u001a\u00020\f2\b\b\u0002\u0010\r\u001a\u00020\u0005H\u0002J\u0016\u0010\u000e\u001a\u00020\u000f2\u0006\u0010\u0010\u001a\u00020\u00112\u0006\u0010\u000b\u001a\u00020\fR\u000e\u0010\u0004\u001a\u00020\u0005X\u0082T¢\u0006\u0002\n\u0000¨\u0006\u0012"}, m859d2 = {"Lio/wax911/emojify/EmojiManager$Companion;", "", "<init>", "()V", "DEFAULT_EMOJI_PATH", "", "initEmojiData", "", "Lio/wax911/emojify/contract/model/IEmoji;", "assetManager", "Landroid/content/res/AssetManager;", "serializer", "Lio/wax911/emojify/contract/serializer/IEmojiDeserializer;", FileManagerActivity.EXTRA_PATH, "create", "Lio/wax911/emojify/EmojiManager;", CoreConstants.CONTEXT_SCOPE_VALUE, "Landroid/content/Context;", "emojify_release"}, m860k = 1, m861mv = {2, 0, 0}, m863xi = 48)
    /* loaded from: classes19.dex */
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        static /* synthetic */ List initEmojiData$default(Companion companion, AssetManager assetManager, IEmojiDeserializer iEmojiDeserializer, String str, int i, Object obj) throws IOException {
            if ((i & 4) != 0) {
                str = EmojiManager.DEFAULT_EMOJI_PATH;
            }
            return companion.initEmojiData(assetManager, iEmojiDeserializer, str);
        }

        private final List<IEmoji> initEmojiData(AssetManager assetManager, IEmojiDeserializer serializer, String path) throws IOException {
            InputStream open = assetManager.open(path);
            try {
                InputStream inputStream = open;
                Intrinsics.checkNotNull(inputStream);
                List<IEmoji> decodeFromStream = serializer.decodeFromStream(inputStream);
                CloseableKt.closeFinally(open, null);
                return decodeFromStream;
            } finally {
            }
        }

        public final EmojiManager create(Context context, IEmojiDeserializer serializer) {
            Object result;
            Intrinsics.checkNotNullParameter(context, "context");
            Intrinsics.checkNotNullParameter(serializer, "serializer");
            try {
                Result.Companion companion = Result.INSTANCE;
                Companion $this$create_u24lambda_u241 = this;
                AssetManager assets = context.getAssets();
                Intrinsics.checkNotNullExpressionValue(assets, "getAssets(...)");
                List emojis = initEmojiData$default($this$create_u24lambda_u241, assets, serializer, null, 4, null);
                result = Result.m1269constructorimpl(new EmojiManager(emojis));
            } catch (Throwable th) {
                Result.Companion companion2 = Result.INSTANCE;
                result = Result.m1269constructorimpl(ResultKt.createFailure(th));
            }
            Throwable p0 = Result.m1272exceptionOrNullimpl(result);
            if (p0 != null) {
                p0.printStackTrace();
            }
            return (EmojiManager) (Result.m1272exceptionOrNullimpl(result) == null ? result : new EmojiManager(CollectionsKt.emptyList()));
        }
    }
}
