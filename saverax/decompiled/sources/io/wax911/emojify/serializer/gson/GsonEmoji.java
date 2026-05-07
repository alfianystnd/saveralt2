package io.wax911.emojify.serializer.gson;

import androidx.window.embedding.ActivityRule$$ExternalSyntheticBackport0;
import com.google.gson.annotations.SerializedName;
import id.icapps.savera.externalevents.opentracks.Track;
import io.wax911.emojify.contract.model.IEmoji;
import java.util.List;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* compiled from: GsonEmoji.kt */
@Metadata(m858d1 = {"\u0000,\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010 \n\u0002\u0010\u000e\n\u0002\b\u0004\n\u0002\u0010\u000b\n\u0002\b!\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\b\n\u0002\b\u0002\b\u0086\b\u0018\u00002\u00020\u0001Bi\u0012\u000e\u0010\u0002\u001a\n\u0012\u0004\u0012\u00020\u0004\u0018\u00010\u0003\u0012\b\u0010\u0005\u001a\u0004\u0018\u00010\u0004\u0012\u0006\u0010\u0006\u001a\u00020\u0004\u0012\u0006\u0010\u0007\u001a\u00020\u0004\u0012\u0006\u0010\b\u001a\u00020\t\u0012\u0006\u0010\n\u001a\u00020\t\u0012\u000e\u0010\u000b\u001a\n\u0012\u0004\u0012\u00020\u0004\u0018\u00010\u0003\u0012\u0006\u0010\f\u001a\u00020\u0004\u0012\u0006\u0010\r\u001a\u00020\u0004\u0012\u0006\u0010\u000e\u001a\u00020\u0004¢\u0006\u0004\b\u000f\u0010\u0010J\u0011\u0010\u001e\u001a\n\u0012\u0004\u0012\u00020\u0004\u0018\u00010\u0003HÆ\u0003J\u000b\u0010\u001f\u001a\u0004\u0018\u00010\u0004HÆ\u0003J\t\u0010 \u001a\u00020\u0004HÆ\u0003J\t\u0010!\u001a\u00020\u0004HÆ\u0003J\t\u0010\"\u001a\u00020\tHÆ\u0003J\t\u0010#\u001a\u00020\tHÆ\u0003J\u0011\u0010$\u001a\n\u0012\u0004\u0012\u00020\u0004\u0018\u00010\u0003HÆ\u0003J\t\u0010%\u001a\u00020\u0004HÆ\u0003J\t\u0010&\u001a\u00020\u0004HÆ\u0003J\t\u0010'\u001a\u00020\u0004HÆ\u0003J\u007f\u0010(\u001a\u00020\u00002\u0010\b\u0002\u0010\u0002\u001a\n\u0012\u0004\u0012\u00020\u0004\u0018\u00010\u00032\n\b\u0002\u0010\u0005\u001a\u0004\u0018\u00010\u00042\b\b\u0002\u0010\u0006\u001a\u00020\u00042\b\b\u0002\u0010\u0007\u001a\u00020\u00042\b\b\u0002\u0010\b\u001a\u00020\t2\b\b\u0002\u0010\n\u001a\u00020\t2\u0010\b\u0002\u0010\u000b\u001a\n\u0012\u0004\u0012\u00020\u0004\u0018\u00010\u00032\b\b\u0002\u0010\f\u001a\u00020\u00042\b\b\u0002\u0010\r\u001a\u00020\u00042\b\b\u0002\u0010\u000e\u001a\u00020\u0004HÆ\u0001J\u0013\u0010)\u001a\u00020\t2\b\u0010*\u001a\u0004\u0018\u00010+HÖ\u0003J\t\u0010,\u001a\u00020-HÖ\u0001J\t\u0010.\u001a\u00020\u0004HÖ\u0001R\u001e\u0010\u0002\u001a\n\u0012\u0004\u0012\u00020\u0004\u0018\u00010\u00038\u0016X\u0097\u0004¢\u0006\b\n\u0000\u001a\u0004\b\u0011\u0010\u0012R\u0018\u0010\u0005\u001a\u0004\u0018\u00010\u00048\u0016X\u0097\u0004¢\u0006\b\n\u0000\u001a\u0004\b\u0013\u0010\u0014R\u0016\u0010\u0006\u001a\u00020\u00048\u0016X\u0097\u0004¢\u0006\b\n\u0000\u001a\u0004\b\u0015\u0010\u0014R\u0016\u0010\u0007\u001a\u00020\u00048\u0016X\u0097\u0004¢\u0006\b\n\u0000\u001a\u0004\b\u0016\u0010\u0014R\u0016\u0010\b\u001a\u00020\t8\u0016X\u0097\u0004¢\u0006\b\n\u0000\u001a\u0004\b\u0017\u0010\u0018R\u0016\u0010\n\u001a\u00020\t8\u0016X\u0097\u0004¢\u0006\b\n\u0000\u001a\u0004\b\u0019\u0010\u0018R\u001e\u0010\u000b\u001a\n\u0012\u0004\u0012\u00020\u0004\u0018\u00010\u00038\u0016X\u0097\u0004¢\u0006\b\n\u0000\u001a\u0004\b\u001a\u0010\u0012R\u0016\u0010\f\u001a\u00020\u00048\u0016X\u0097\u0004¢\u0006\b\n\u0000\u001a\u0004\b\u001b\u0010\u0014R\u0016\u0010\r\u001a\u00020\u00048\u0016X\u0097\u0004¢\u0006\b\n\u0000\u001a\u0004\b\u001c\u0010\u0014R\u0016\u0010\u000e\u001a\u00020\u00048\u0016X\u0097\u0004¢\u0006\b\n\u0000\u001a\u0004\b\u001d\u0010\u0014¨\u0006/"}, m859d2 = {"Lio/wax911/emojify/serializer/gson/GsonEmoji;", "Lio/wax911/emojify/contract/model/IEmoji;", "aliases", "", "", Track.DESCRIPTION, "emoji", "emojiChar", "supportsFitzpatrick", "", "supportsGender", "tags", "unicode", "htmlDec", "htmlHex", "<init>", "(Ljava/util/List;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;ZZLjava/util/List;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)V", "getAliases", "()Ljava/util/List;", "getDescription", "()Ljava/lang/String;", "getEmoji", "getEmojiChar", "getSupportsFitzpatrick", "()Z", "getSupportsGender", "getTags", "getUnicode", "getHtmlDec", "getHtmlHex", "component1", "component2", "component3", "component4", "component5", "component6", "component7", "component8", "component9", "component10", "copy", "equals", "other", "", "hashCode", "", "toString", "gson_release"}, m860k = 1, m861mv = {2, 0, 0}, m863xi = 48)
/* loaded from: classes19.dex */
public final /* data */ class GsonEmoji implements IEmoji {

    @SerializedName("aliases")
    private final List<String> aliases;

    @SerializedName(Track.DESCRIPTION)
    private final String description;

    @SerializedName("emoji")
    private final String emoji;

    @SerializedName("emojiChar")
    private final String emojiChar;

    @SerializedName("htmlDec")
    private final String htmlDec;

    @SerializedName("htmlHex")
    private final String htmlHex;

    @SerializedName("supports_fitzpatrick")
    private final boolean supportsFitzpatrick;

    @SerializedName("supports_gender")
    private final boolean supportsGender;

    @SerializedName("tags")
    private final List<String> tags;

    @SerializedName("unicode")
    private final String unicode;

    public final List<String> component1() {
        return this.aliases;
    }

    /* renamed from: component10, reason: from getter */
    public final String getHtmlHex() {
        return this.htmlHex;
    }

    /* renamed from: component2, reason: from getter */
    public final String getDescription() {
        return this.description;
    }

    /* renamed from: component3, reason: from getter */
    public final String getEmoji() {
        return this.emoji;
    }

    /* renamed from: component4, reason: from getter */
    public final String getEmojiChar() {
        return this.emojiChar;
    }

    /* renamed from: component5, reason: from getter */
    public final boolean getSupportsFitzpatrick() {
        return this.supportsFitzpatrick;
    }

    /* renamed from: component6, reason: from getter */
    public final boolean getSupportsGender() {
        return this.supportsGender;
    }

    public final List<String> component7() {
        return this.tags;
    }

    /* renamed from: component8, reason: from getter */
    public final String getUnicode() {
        return this.unicode;
    }

    /* renamed from: component9, reason: from getter */
    public final String getHtmlDec() {
        return this.htmlDec;
    }

    public final GsonEmoji copy(List<String> aliases, String description, String emoji, String emojiChar, boolean supportsFitzpatrick, boolean supportsGender, List<String> tags, String unicode, String htmlDec, String htmlHex) {
        Intrinsics.checkNotNullParameter(emoji, "emoji");
        Intrinsics.checkNotNullParameter(emojiChar, "emojiChar");
        Intrinsics.checkNotNullParameter(unicode, "unicode");
        Intrinsics.checkNotNullParameter(htmlDec, "htmlDec");
        Intrinsics.checkNotNullParameter(htmlHex, "htmlHex");
        return new GsonEmoji(aliases, description, emoji, emojiChar, supportsFitzpatrick, supportsGender, tags, unicode, htmlDec, htmlHex);
    }

    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof GsonEmoji)) {
            return false;
        }
        GsonEmoji gsonEmoji = (GsonEmoji) other;
        return Intrinsics.areEqual(this.aliases, gsonEmoji.aliases) && Intrinsics.areEqual(this.description, gsonEmoji.description) && Intrinsics.areEqual(this.emoji, gsonEmoji.emoji) && Intrinsics.areEqual(this.emojiChar, gsonEmoji.emojiChar) && this.supportsFitzpatrick == gsonEmoji.supportsFitzpatrick && this.supportsGender == gsonEmoji.supportsGender && Intrinsics.areEqual(this.tags, gsonEmoji.tags) && Intrinsics.areEqual(this.unicode, gsonEmoji.unicode) && Intrinsics.areEqual(this.htmlDec, gsonEmoji.htmlDec) && Intrinsics.areEqual(this.htmlHex, gsonEmoji.htmlHex);
    }

    public int hashCode() {
        return ((((((((((((((((((this.aliases == null ? 0 : this.aliases.hashCode()) * 31) + (this.description == null ? 0 : this.description.hashCode())) * 31) + this.emoji.hashCode()) * 31) + this.emojiChar.hashCode()) * 31) + ActivityRule$$ExternalSyntheticBackport0.m297m(this.supportsFitzpatrick)) * 31) + ActivityRule$$ExternalSyntheticBackport0.m297m(this.supportsGender)) * 31) + (this.tags != null ? this.tags.hashCode() : 0)) * 31) + this.unicode.hashCode()) * 31) + this.htmlDec.hashCode()) * 31) + this.htmlHex.hashCode();
    }

    public String toString() {
        return "GsonEmoji(aliases=" + this.aliases + ", description=" + this.description + ", emoji=" + this.emoji + ", emojiChar=" + this.emojiChar + ", supportsFitzpatrick=" + this.supportsFitzpatrick + ", supportsGender=" + this.supportsGender + ", tags=" + this.tags + ", unicode=" + this.unicode + ", htmlDec=" + this.htmlDec + ", htmlHex=" + this.htmlHex + ")";
    }

    public GsonEmoji(List<String> list, String description, String emoji, String emojiChar, boolean supportsFitzpatrick, boolean supportsGender, List<String> list2, String unicode, String htmlDec, String htmlHex) {
        Intrinsics.checkNotNullParameter(emoji, "emoji");
        Intrinsics.checkNotNullParameter(emojiChar, "emojiChar");
        Intrinsics.checkNotNullParameter(unicode, "unicode");
        Intrinsics.checkNotNullParameter(htmlDec, "htmlDec");
        Intrinsics.checkNotNullParameter(htmlHex, "htmlHex");
        this.aliases = list;
        this.description = description;
        this.emoji = emoji;
        this.emojiChar = emojiChar;
        this.supportsFitzpatrick = supportsFitzpatrick;
        this.supportsGender = supportsGender;
        this.tags = list2;
        this.unicode = unicode;
        this.htmlDec = htmlDec;
        this.htmlHex = htmlHex;
    }

    @Override // io.wax911.emojify.contract.model.IEmoji
    public List<String> getAliases() {
        return this.aliases;
    }

    @Override // io.wax911.emojify.contract.model.IEmoji
    public String getDescription() {
        return this.description;
    }

    @Override // io.wax911.emojify.contract.model.IEmoji
    public String getEmoji() {
        return this.emoji;
    }

    @Override // io.wax911.emojify.contract.model.IEmoji
    public String getEmojiChar() {
        return this.emojiChar;
    }

    @Override // io.wax911.emojify.contract.model.IEmoji
    public boolean getSupportsFitzpatrick() {
        return this.supportsFitzpatrick;
    }

    @Override // io.wax911.emojify.contract.model.IEmoji
    public boolean getSupportsGender() {
        return this.supportsGender;
    }

    @Override // io.wax911.emojify.contract.model.IEmoji
    public List<String> getTags() {
        return this.tags;
    }

    @Override // io.wax911.emojify.contract.model.IEmoji
    public String getUnicode() {
        return this.unicode;
    }

    @Override // io.wax911.emojify.contract.model.IEmoji
    public String getHtmlDec() {
        return this.htmlDec;
    }

    @Override // io.wax911.emojify.contract.model.IEmoji
    public String getHtmlHex() {
        return this.htmlHex;
    }
}
