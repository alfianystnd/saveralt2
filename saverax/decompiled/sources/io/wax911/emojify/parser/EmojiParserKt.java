package io.wax911.emojify.parser;

import ch.qos.logback.core.CoreConstants;
import io.wax911.emojify.EmojiManager;
import io.wax911.emojify.contract.model.IEmoji;
import io.wax911.emojify.contract.util.trie.Matches;
import io.wax911.emojify.parser.action.FitzpatrickAction;
import io.wax911.emojify.parser.candidate.AliasCandidate;
import io.wax911.emojify.parser.candidate.UnicodeCandidate;
import io.wax911.emojify.parser.transformer.EmojiTransformer;
import io.wax911.emojify.util.AbstractEmojiExtensionKt;
import io.wax911.emojify.util.Fitzpatrick;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import kotlin.Metadata;
import kotlin.NoWhenBranchMatchedException;
import kotlin.collections.ArraysKt;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.StringsKt;

/* compiled from: EmojiParser.kt */
@Metadata(m858d1 = {"\u0000L\n\u0000\n\u0002\u0010\u000e\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0002\b\u0006\n\u0002\u0010\u001e\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010 \n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0019\n\u0002\b\u0004\u001a\u001e\u0010\u0000\u001a\u00020\u0001*\u00020\u00022\u0006\u0010\u0003\u001a\u00020\u00012\b\b\u0002\u0010\u0004\u001a\u00020\u0005H\u0007\u001a\u001a\u0010\u0006\u001a\u00020\u0001*\u00020\u00022\u0006\u0010\u0007\u001a\u00020\u00012\u0006\u0010\b\u001a\u00020\u0001\u001a\u0012\u0010\t\u001a\u00020\u0001*\u00020\u00022\u0006\u0010\u0003\u001a\u00020\u0001\u001a\u001e\u0010\n\u001a\u0004\u0018\u00010\u000b*\u00020\u00022\u0006\u0010\u0003\u001a\u00020\u00012\u0006\u0010\f\u001a\u00020\rH\u0000\u001a\u001e\u0010\u000e\u001a\u0004\u0018\u00010\u000b*\u00020\u00022\u0006\u0010\u0003\u001a\u00020\u00012\u0006\u0010\f\u001a\u00020\rH\u0000\u001a\u001e\u0010\u000f\u001a\u00020\u0001*\u00020\u00022\u0006\u0010\u0003\u001a\u00020\u00012\b\b\u0002\u0010\u0004\u001a\u00020\u0005H\u0007\u001a\u001e\u0010\u0010\u001a\u00020\u0001*\u00020\u00022\u0006\u0010\u0003\u001a\u00020\u00012\b\b\u0002\u0010\u0004\u001a\u00020\u0005H\u0007\u001a\u0012\u0010\u0011\u001a\u00020\u0001*\u00020\u00022\u0006\u0010\u0007\u001a\u00020\u0001\u001a \u0010\u0012\u001a\u00020\u0001*\u00020\u00022\u0006\u0010\u0007\u001a\u00020\u00012\f\u0010\u0013\u001a\b\u0012\u0004\u0012\u00020\u00150\u0014\u001a \u0010\u0016\u001a\u00020\u0001*\u00020\u00022\u0006\u0010\u0007\u001a\u00020\u00012\f\u0010\u0017\u001a\b\u0012\u0004\u0012\u00020\u00150\u0014\u001a\u001a\u0010\u0018\u001a\u00020\u0001*\u00020\u00022\u0006\u0010\u0003\u001a\u00020\u00012\u0006\u0010\u0019\u001a\u00020\u001a\u001a\u0018\u0010\u001b\u001a\b\u0012\u0004\u0012\u00020\u00010\u001c*\u00020\u00022\u0006\u0010\u0003\u001a\u00020\u0001\u001a\u001a\u0010\u001d\u001a\b\u0012\u0004\u0012\u00020\u001e0\u001c*\u00020\u00022\u0006\u0010\u0003\u001a\u00020\u0001H\u0000\u001a\u001e\u0010\u001f\u001a\u0004\u0018\u00010\u001e*\u00020\u00022\u0006\u0010 \u001a\u00020!2\u0006\u0010\f\u001a\u00020\rH\u0000\u001a\u001c\u0010\"\u001a\u00020\r*\u00020\u00022\u0006\u0010#\u001a\u00020!2\u0006\u0010$\u001a\u00020\rH\u0000¨\u0006%"}, m859d2 = {"parseToAliases", "", "Lio/wax911/emojify/EmojiManager;", "input", "fitzpatrickAction", "Lio/wax911/emojify/parser/action/FitzpatrickAction;", "replaceAllEmojis", "str", "replacementString", "parseToUnicode", "aliasCandidateAt", "Lio/wax911/emojify/parser/candidate/AliasCandidate;", "start", "", "htmlEncodedEmojiAt", "parseToHtmlDecimal", "parseToHtmlHexadecimal", "removeAllEmojis", "removeEmojis", "emojisToRemove", "", "Lio/wax911/emojify/contract/model/IEmoji;", "removeAllEmojisExcept", "emojisToKeep", "parseFromUnicode", "transformer", "Lio/wax911/emojify/parser/transformer/EmojiTransformer;", "extractEmojis", "", "unicodeCandidates", "Lio/wax911/emojify/parser/candidate/UnicodeCandidate;", "nextUnicodeCandidate", "chars", "", "emojiEndPosition", "text", "startPos", "emojify_release"}, m860k = 2, m861mv = {2, 0, 0}, m863xi = 48)
/* loaded from: classes19.dex */
public final class EmojiParserKt {
    public static /* synthetic */ String parseToAliases$default(EmojiManager emojiManager, String str, FitzpatrickAction fitzpatrickAction, int i, Object obj) {
        if ((i & 2) != 0) {
            fitzpatrickAction = FitzpatrickAction.PARSE.INSTANCE;
        }
        return parseToAliases(emojiManager, str, fitzpatrickAction);
    }

    public static final String parseToAliases(EmojiManager $this$parseToAliases, String input, final FitzpatrickAction fitzpatrickAction) {
        Intrinsics.checkNotNullParameter($this$parseToAliases, "<this>");
        Intrinsics.checkNotNullParameter(input, "input");
        Intrinsics.checkNotNullParameter(fitzpatrickAction, "fitzpatrickAction");
        return parseFromUnicode($this$parseToAliases, input, new EmojiTransformer() { // from class: io.wax911.emojify.parser.EmojiParserKt$parseToAliases$emojiTransformer$1
            @Override // io.wax911.emojify.parser.transformer.EmojiTransformer
            public String invoke(UnicodeCandidate unicodeCandidate) {
                List<String> aliases;
                Intrinsics.checkNotNullParameter(unicodeCandidate, "unicodeCandidate");
                IEmoji emoji = unicodeCandidate.getEmoji();
                String alias = (emoji == null || (aliases = emoji.getAliases()) == null) ? null : aliases.get(0);
                String fitzpatrickType = unicodeCandidate.getFitzpatrickType();
                String fitzpatrickUnicode = unicodeCandidate.getFitzpatrickUnicode();
                FitzpatrickAction fitzpatrickAction2 = FitzpatrickAction.this;
                if (Intrinsics.areEqual(fitzpatrickAction2, FitzpatrickAction.PARSE.INSTANCE)) {
                    if (unicodeCandidate.hasFitzpatrick()) {
                        return ":" + alias + "|" + fitzpatrickType + ":";
                    }
                    return ":" + alias + ":";
                }
                if (Intrinsics.areEqual(fitzpatrickAction2, FitzpatrickAction.REMOVE.INSTANCE)) {
                    return ":" + alias + ":";
                }
                if (Intrinsics.areEqual(fitzpatrickAction2, FitzpatrickAction.IGNORE.INSTANCE)) {
                    return ":" + alias + ":" + fitzpatrickUnicode;
                }
                if (unicodeCandidate.hasFitzpatrick()) {
                    return ":" + alias + "|" + fitzpatrickType + ":";
                }
                return ":" + alias + ":";
            }
        });
    }

    public static final String parseToAliases(EmojiManager $this$parseToAliases, String input) {
        Intrinsics.checkNotNullParameter($this$parseToAliases, "<this>");
        Intrinsics.checkNotNullParameter(input, "input");
        return parseToAliases$default($this$parseToAliases, input, null, 2, null);
    }

    public static final String replaceAllEmojis(EmojiManager $this$replaceAllEmojis, String str, final String replacementString) {
        Intrinsics.checkNotNullParameter($this$replaceAllEmojis, "<this>");
        Intrinsics.checkNotNullParameter(str, "str");
        Intrinsics.checkNotNullParameter(replacementString, "replacementString");
        return parseFromUnicode($this$replaceAllEmojis, str, new EmojiTransformer() { // from class: io.wax911.emojify.parser.EmojiParserKt$replaceAllEmojis$emojiTransformer$1
            @Override // io.wax911.emojify.parser.transformer.EmojiTransformer
            public String invoke(UnicodeCandidate unicodeCandidate) {
                Intrinsics.checkNotNullParameter(unicodeCandidate, "unicodeCandidate");
                return replacementString;
            }
        });
    }

    public static final String parseToUnicode(EmojiManager $this$parseToUnicode, String input) {
        Intrinsics.checkNotNullParameter($this$parseToUnicode, "<this>");
        Intrinsics.checkNotNullParameter(input, "input");
        StringBuilder sb = new StringBuilder(input.length());
        int last = 0;
        while (last < input.length()) {
            AliasCandidate alias = aliasCandidateAt($this$parseToUnicode, input, last);
            if (alias == null) {
                alias = htmlEncodedEmojiAt($this$parseToUnicode, input, last);
            }
            if (alias != null) {
                sb.append(alias.getEmoji().getUnicode());
                last = alias.getEndIndex();
                if (alias.getFitzpatrick() != null) {
                    Fitzpatrick fitzpatrick = alias.getFitzpatrick();
                    Intrinsics.checkNotNull(fitzpatrick);
                    sb.append(fitzpatrick.getUnicode());
                }
            } else {
                sb.append(input.charAt(last));
            }
            last++;
        }
        String sb2 = sb.toString();
        Intrinsics.checkNotNullExpressionValue(sb2, "toString(...)");
        return sb2;
    }

    public static final AliasCandidate aliasCandidateAt(EmojiManager $this$aliasCandidateAt, String input, int start) {
        int aliasEnd;
        Intrinsics.checkNotNullParameter($this$aliasCandidateAt, "<this>");
        Intrinsics.checkNotNullParameter(input, "input");
        if (input.length() < start + 2 || input.charAt(start) != ':' || (aliasEnd = StringsKt.indexOf$default((CharSequence) input, CoreConstants.COLON_CHAR, start + 2, false, 4, (Object) null)) == -1) {
            return null;
        }
        int fitzpatrickStart = StringsKt.indexOf$default((CharSequence) input, '|', start + 2, false, 4, (Object) null);
        if (fitzpatrickStart != -1 && fitzpatrickStart < aliasEnd) {
            String substring = input.substring(start, fitzpatrickStart);
            Intrinsics.checkNotNullExpressionValue(substring, "substring(...)");
            IEmoji emoji = $this$aliasCandidateAt.getForAlias(substring);
            if (emoji == null || !emoji.getSupportsFitzpatrick()) {
                return null;
            }
            Fitzpatrick.Companion companion = Fitzpatrick.INSTANCE;
            String substring2 = input.substring(fitzpatrickStart + 1, aliasEnd);
            Intrinsics.checkNotNullExpressionValue(substring2, "substring(...)");
            Fitzpatrick fitzpatrick = companion.fitzpatrickFromType(substring2);
            return new AliasCandidate(emoji, fitzpatrick, start, aliasEnd);
        }
        String substring3 = input.substring(start, aliasEnd);
        Intrinsics.checkNotNullExpressionValue(substring3, "substring(...)");
        IEmoji emoji2 = $this$aliasCandidateAt.getForAlias(substring3);
        if (emoji2 == null) {
            return null;
        }
        return new AliasCandidate(emoji2, null, start, aliasEnd);
    }

    /* JADX WARN: Code restructure failed: missing block: B:31:0x00bd, code lost:
    
        return null;
     */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    public static final io.wax911.emojify.parser.candidate.AliasCandidate htmlEncodedEmojiAt(io.wax911.emojify.EmojiManager r18, java.lang.String r19, int r20) {
        /*
            r1 = r19
            r2 = r20
            java.lang.String r0 = "<this>"
            r3 = r18
            kotlin.jvm.internal.Intrinsics.checkNotNullParameter(r3, r0)
            java.lang.String r0 = "input"
            kotlin.jvm.internal.Intrinsics.checkNotNullParameter(r1, r0)
            int r0 = r19.length()
            int r4 = r2 + 4
            r5 = 0
            if (r0 < r4) goto Lc8
            char r0 = r19.charAt(r20)
            r4 = 38
            if (r0 != r4) goto Lc8
            int r0 = r2 + 1
            char r0 = r1.charAt(r0)
            r6 = 35
            if (r0 == r6) goto L2d
            goto Lc8
        L2d:
            r0 = 0
            r7 = -1
            io.wax911.emojify.util.EmojiTrie r8 = r18.getEmojiTrie$emojify_release()
            int r8 = r8.getMaxDepth()
            char[] r8 = new char[r8]
            r9 = 0
            r10 = r20
            r11 = r10
            r10 = r9
            r9 = r7
            r7 = r0
        L40:
            r12 = r1
            java.lang.CharSequence r12 = (java.lang.CharSequence) r12
            int r14 = r11 + 3
            r16 = 4
            r17 = 0
            r13 = 59
            r15 = 0
            int r0 = kotlin.text.StringsKt.indexOf$default(r12, r13, r14, r15, r16, r17)
            r12 = r0
            r0 = -1
            if (r12 == r0) goto Lbb
        L55:
            int r0 = r11 + 2
            char r0 = r1.charAt(r0)     // Catch: java.lang.IllegalArgumentException -> Lb7 java.lang.NumberFormatException -> Lb9
            r13 = 120(0x78, float:1.68E-43)
            if (r0 != r13) goto L62
            r0 = 16
            goto L64
        L62:
            r0 = 10
        L64:
            int r13 = r11 + 2
            int r14 = r0 / 16
            int r13 = r13 + r14
            java.lang.String r13 = r1.substring(r13, r12)     // Catch: java.lang.IllegalArgumentException -> Lb7 java.lang.NumberFormatException -> Lb9
            java.lang.String r14 = "substring(...)"
            kotlin.jvm.internal.Intrinsics.checkNotNullExpressionValue(r13, r14)     // Catch: java.lang.IllegalArgumentException -> Lb7 java.lang.NumberFormatException -> Lb9
            int r14 = kotlin.text.CharsKt.checkRadix(r0)     // Catch: java.lang.IllegalArgumentException -> Lb7 java.lang.NumberFormatException -> Lb9
            int r13 = java.lang.Integer.parseInt(r13, r14)     // Catch: java.lang.IllegalArgumentException -> Lb7 java.lang.NumberFormatException -> Lb9
            int r14 = java.lang.Character.toChars(r13, r8, r10)     // Catch: java.lang.IllegalArgumentException -> Lb7 java.lang.NumberFormatException -> Lb9
            int r10 = r10 + r14
            io.wax911.emojify.util.EmojiTrie r0 = r18.getEmojiTrie$emojify_release()
            r13 = 0
            io.wax911.emojify.contract.model.IEmoji r0 = r0.getEmoji(r8, r13, r10)
            if (r0 == 0) goto L8d
            r7 = r0
            r9 = r12
        L8d:
            int r11 = r12 + 1
            int r0 = r19.length()
            int r12 = r11 + 4
            if (r0 <= r12) goto Lbb
            char r0 = r1.charAt(r11)
            if (r0 != r4) goto Lbb
            int r0 = r11 + 1
            char r0 = r1.charAt(r0)
            if (r0 != r6) goto Lbb
            int r0 = r8.length
            if (r10 >= r0) goto Lbb
            io.wax911.emojify.util.EmojiTrie r0 = r18.getEmojiTrie$emojify_release()
            io.wax911.emojify.contract.util.trie.Matches r0 = r0.isEmoji(r8, r13, r10)
            boolean r0 = r0.impossibleMatch()
            if (r0 == 0) goto L40
            goto Lbb
        Lb7:
            r0 = move-exception
            goto Lbb
        Lb9:
            r0 = move-exception
        Lbb:
            if (r7 != 0) goto Lbe
            return r5
        Lbe:
            io.wax911.emojify.parser.candidate.AliasCandidate r0 = new io.wax911.emojify.parser.candidate.AliasCandidate
            r0.<init>(r7, r5, r2, r9)
            return r0
        Lc8:
            return r5
        */
        throw new UnsupportedOperationException("Method not decompiled: io.wax911.emojify.parser.EmojiParserKt.htmlEncodedEmojiAt(io.wax911.emojify.EmojiManager, java.lang.String, int):io.wax911.emojify.parser.candidate.AliasCandidate");
    }

    public static /* synthetic */ String parseToHtmlDecimal$default(EmojiManager emojiManager, String str, FitzpatrickAction fitzpatrickAction, int i, Object obj) {
        if ((i & 2) != 0) {
            fitzpatrickAction = FitzpatrickAction.PARSE.INSTANCE;
        }
        return parseToHtmlDecimal(emojiManager, str, fitzpatrickAction);
    }

    public static final String parseToHtmlDecimal(EmojiManager $this$parseToHtmlDecimal, String input, final FitzpatrickAction fitzpatrickAction) {
        Intrinsics.checkNotNullParameter($this$parseToHtmlDecimal, "<this>");
        Intrinsics.checkNotNullParameter(input, "input");
        Intrinsics.checkNotNullParameter(fitzpatrickAction, "fitzpatrickAction");
        return parseFromUnicode($this$parseToHtmlDecimal, input, new EmojiTransformer() { // from class: io.wax911.emojify.parser.EmojiParserKt$parseToHtmlDecimal$emojiTransformer$1
            @Override // io.wax911.emojify.parser.transformer.EmojiTransformer
            public String invoke(UnicodeCandidate unicodeCandidate) {
                Intrinsics.checkNotNullParameter(unicodeCandidate, "unicodeCandidate");
                FitzpatrickAction fitzpatrickAction2 = FitzpatrickAction.this;
                if (Intrinsics.areEqual(fitzpatrickAction2, FitzpatrickAction.PARSE.INSTANCE) || Intrinsics.areEqual(fitzpatrickAction2, FitzpatrickAction.REMOVE.INSTANCE)) {
                    IEmoji emoji = unicodeCandidate.getEmoji();
                    if (emoji != null) {
                        return emoji.getHtmlDec();
                    }
                    return null;
                }
                if (!Intrinsics.areEqual(fitzpatrickAction2, FitzpatrickAction.IGNORE.INSTANCE)) {
                    throw new NoWhenBranchMatchedException();
                }
                IEmoji emoji2 = unicodeCandidate.getEmoji();
                return (emoji2 != null ? emoji2.getHtmlDec() : null) + unicodeCandidate.getFitzpatrickUnicode();
            }
        });
    }

    public static final String parseToHtmlDecimal(EmojiManager $this$parseToHtmlDecimal, String input) {
        Intrinsics.checkNotNullParameter($this$parseToHtmlDecimal, "<this>");
        Intrinsics.checkNotNullParameter(input, "input");
        return parseToHtmlDecimal$default($this$parseToHtmlDecimal, input, null, 2, null);
    }

    public static /* synthetic */ String parseToHtmlHexadecimal$default(EmojiManager emojiManager, String str, FitzpatrickAction fitzpatrickAction, int i, Object obj) {
        if ((i & 2) != 0) {
            fitzpatrickAction = FitzpatrickAction.PARSE.INSTANCE;
        }
        return parseToHtmlHexadecimal(emojiManager, str, fitzpatrickAction);
    }

    public static final String parseToHtmlHexadecimal(EmojiManager $this$parseToHtmlHexadecimal, String input, final FitzpatrickAction fitzpatrickAction) {
        Intrinsics.checkNotNullParameter($this$parseToHtmlHexadecimal, "<this>");
        Intrinsics.checkNotNullParameter(input, "input");
        Intrinsics.checkNotNullParameter(fitzpatrickAction, "fitzpatrickAction");
        return parseFromUnicode($this$parseToHtmlHexadecimal, input, new EmojiTransformer() { // from class: io.wax911.emojify.parser.EmojiParserKt$parseToHtmlHexadecimal$emojiTransformer$1
            @Override // io.wax911.emojify.parser.transformer.EmojiTransformer
            public String invoke(UnicodeCandidate unicodeCandidate) {
                Intrinsics.checkNotNullParameter(unicodeCandidate, "unicodeCandidate");
                FitzpatrickAction fitzpatrickAction2 = FitzpatrickAction.this;
                if (Intrinsics.areEqual(fitzpatrickAction2, FitzpatrickAction.PARSE.INSTANCE) || Intrinsics.areEqual(fitzpatrickAction2, FitzpatrickAction.REMOVE.INSTANCE)) {
                    IEmoji emoji = unicodeCandidate.getEmoji();
                    if (emoji != null) {
                        return emoji.getHtmlHex();
                    }
                    return null;
                }
                if (!Intrinsics.areEqual(fitzpatrickAction2, FitzpatrickAction.IGNORE.INSTANCE)) {
                    throw new NoWhenBranchMatchedException();
                }
                IEmoji emoji2 = unicodeCandidate.getEmoji();
                return (emoji2 != null ? emoji2.getHtmlHex() : null) + unicodeCandidate.getFitzpatrickUnicode();
            }
        });
    }

    public static final String parseToHtmlHexadecimal(EmojiManager $this$parseToHtmlHexadecimal, String input) {
        Intrinsics.checkNotNullParameter($this$parseToHtmlHexadecimal, "<this>");
        Intrinsics.checkNotNullParameter(input, "input");
        return parseToHtmlHexadecimal$default($this$parseToHtmlHexadecimal, input, null, 2, null);
    }

    public static final String removeAllEmojis(EmojiManager $this$removeAllEmojis, String str) {
        Intrinsics.checkNotNullParameter($this$removeAllEmojis, "<this>");
        Intrinsics.checkNotNullParameter(str, "str");
        return parseFromUnicode($this$removeAllEmojis, str, new EmojiTransformer() { // from class: io.wax911.emojify.parser.EmojiParserKt$removeAllEmojis$emojiTransformer$1
            @Override // io.wax911.emojify.parser.transformer.EmojiTransformer
            public String invoke(UnicodeCandidate unicodeCandidate) {
                Intrinsics.checkNotNullParameter(unicodeCandidate, "unicodeCandidate");
                return "";
            }
        });
    }

    public static final String removeEmojis(EmojiManager $this$removeEmojis, String str, final Collection<? extends IEmoji> emojisToRemove) {
        Intrinsics.checkNotNullParameter($this$removeEmojis, "<this>");
        Intrinsics.checkNotNullParameter(str, "str");
        Intrinsics.checkNotNullParameter(emojisToRemove, "emojisToRemove");
        return parseFromUnicode($this$removeEmojis, str, new EmojiTransformer() { // from class: io.wax911.emojify.parser.EmojiParserKt$removeEmojis$emojiTransformer$1
            @Override // io.wax911.emojify.parser.transformer.EmojiTransformer
            public String invoke(UnicodeCandidate unicodeCandidate) {
                Intrinsics.checkNotNullParameter(unicodeCandidate, "unicodeCandidate");
                if (!CollectionsKt.contains(emojisToRemove, unicodeCandidate.getEmoji())) {
                    IEmoji emoji = unicodeCandidate.getEmoji();
                    return (emoji != null ? emoji.getUnicode() : null) + unicodeCandidate.getFitzpatrickUnicode();
                }
                return "";
            }
        });
    }

    public static final String removeAllEmojisExcept(EmojiManager $this$removeAllEmojisExcept, String str, final Collection<? extends IEmoji> emojisToKeep) {
        Intrinsics.checkNotNullParameter($this$removeAllEmojisExcept, "<this>");
        Intrinsics.checkNotNullParameter(str, "str");
        Intrinsics.checkNotNullParameter(emojisToKeep, "emojisToKeep");
        return parseFromUnicode($this$removeAllEmojisExcept, str, new EmojiTransformer() { // from class: io.wax911.emojify.parser.EmojiParserKt$removeAllEmojisExcept$emojiTransformer$1
            @Override // io.wax911.emojify.parser.transformer.EmojiTransformer
            public String invoke(UnicodeCandidate unicodeCandidate) {
                Intrinsics.checkNotNullParameter(unicodeCandidate, "unicodeCandidate");
                if (CollectionsKt.contains(emojisToKeep, unicodeCandidate.getEmoji())) {
                    IEmoji emoji = unicodeCandidate.getEmoji();
                    return (emoji != null ? emoji.getUnicode() : null) + unicodeCandidate.getFitzpatrickUnicode();
                }
                return "";
            }
        });
    }

    public static final String parseFromUnicode(EmojiManager $this$parseFromUnicode, String input, EmojiTransformer transformer) {
        Intrinsics.checkNotNullParameter($this$parseFromUnicode, "<this>");
        Intrinsics.checkNotNullParameter(input, "input");
        Intrinsics.checkNotNullParameter(transformer, "transformer");
        int prev = 0;
        StringBuilder sb = new StringBuilder(input.length());
        List replacements = unicodeCandidates($this$parseFromUnicode, input);
        for (UnicodeCandidate candidate : replacements) {
            String substring = input.substring(prev, candidate.getEmojiStartIndex());
            Intrinsics.checkNotNullExpressionValue(substring, "substring(...)");
            sb.append(substring);
            sb.append(transformer.invoke(candidate));
            prev = candidate.getFitzpatrickEndIndex();
        }
        String substring2 = input.substring(prev);
        Intrinsics.checkNotNullExpressionValue(substring2, "substring(...)");
        String sb2 = sb.append(substring2).toString();
        Intrinsics.checkNotNullExpressionValue(sb2, "toString(...)");
        return sb2;
    }

    public static final List<String> extractEmojis(EmojiManager $this$extractEmojis, String input) {
        Iterable $this$mapNotNull$iv;
        Intrinsics.checkNotNullParameter($this$extractEmojis, "<this>");
        Intrinsics.checkNotNullParameter(input, "input");
        Iterable $this$mapNotNull$iv2 = unicodeCandidates($this$extractEmojis, input);
        Collection destination$iv$iv = new ArrayList();
        for (Object element$iv$iv$iv : $this$mapNotNull$iv2) {
            UnicodeCandidate unicodeCandidate = (UnicodeCandidate) element$iv$iv$iv;
            IEmoji emoji = unicodeCandidate.getEmoji();
            boolean z = false;
            if (emoji != null) {
                $this$mapNotNull$iv = $this$mapNotNull$iv2;
                if (emoji.getSupportsFitzpatrick()) {
                    z = true;
                }
            } else {
                $this$mapNotNull$iv = $this$mapNotNull$iv2;
            }
            String unicode = (z && unicodeCandidate.hasFitzpatrick()) ? AbstractEmojiExtensionKt.getUnicode(emoji, unicodeCandidate.getFitzpatrick()) : emoji != null ? emoji.getUnicode() : null;
            if (unicode != null) {
                destination$iv$iv.add(unicode);
            }
            $this$mapNotNull$iv2 = $this$mapNotNull$iv;
        }
        return (List) destination$iv$iv;
    }

    public static final List<UnicodeCandidate> unicodeCandidates(EmojiManager $this$unicodeCandidates, String input) {
        UnicodeCandidate next;
        Intrinsics.checkNotNullParameter($this$unicodeCandidates, "<this>");
        Intrinsics.checkNotNullParameter(input, "input");
        char[] inputCharArray = input.toCharArray();
        Intrinsics.checkNotNullExpressionValue(inputCharArray, "toCharArray(...)");
        ArrayList candidates = new ArrayList();
        int i = 0;
        do {
            UnicodeCandidate $this$unicodeCandidates_u24lambda_u241 = nextUnicodeCandidate($this$unicodeCandidates, inputCharArray, i);
            if ($this$unicodeCandidates_u24lambda_u241 != null) {
                candidates.add($this$unicodeCandidates_u24lambda_u241);
                i = $this$unicodeCandidates_u24lambda_u241.getFitzpatrickEndIndex();
            } else {
                $this$unicodeCandidates_u24lambda_u241 = null;
            }
            next = $this$unicodeCandidates_u24lambda_u241;
        } while (next != null);
        return candidates;
    }

    public static final UnicodeCandidate nextUnicodeCandidate(EmojiManager $this$nextUnicodeCandidate, char[] chars, int start) {
        Intrinsics.checkNotNullParameter($this$nextUnicodeCandidate, "<this>");
        Intrinsics.checkNotNullParameter(chars, "chars");
        int index = start;
        int length = chars.length;
        while (true) {
            if (index >= length) {
                return null;
            }
            int emojiEnd = emojiEndPosition($this$nextUnicodeCandidate, chars, index);
            if (emojiEnd == -1) {
                index++;
            } else {
                IEmoji emoji = $this$nextUnicodeCandidate.getByUnicode(new String(chars, index, emojiEnd - index));
                String fitzpatrickString = emojiEnd + 2 <= chars.length ? new String(chars, emojiEnd, 2) : null;
                return new UnicodeCandidate(emoji, fitzpatrickString, index);
            }
        }
    }

    public static final int emojiEndPosition(EmojiManager $this$emojiEndPosition, char[] text, int startPos) {
        Intrinsics.checkNotNullParameter($this$emojiEndPosition, "<this>");
        Intrinsics.checkNotNullParameter(text, "text");
        int best = -1;
        int j = startPos + 1;
        int length = text.length;
        if (j <= length) {
            while (true) {
                Matches status = $this$emojiEndPosition.isEmoji(ArraysKt.copyOfRange(text, startPos, j));
                if (status.exactMatch()) {
                    best = j;
                } else if (status.impossibleMatch()) {
                    return best;
                }
                if (j == length) {
                    break;
                }
                j++;
            }
        }
        return best;
    }
}
