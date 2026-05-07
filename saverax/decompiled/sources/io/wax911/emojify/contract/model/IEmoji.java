package io.wax911.emojify.contract.model;

import id.icapps.savera.externalevents.opentracks.Track;
import java.util.List;
import kotlin.Metadata;

/* compiled from: IEmoji.kt */
@Metadata(m858d1 = {"\u0000\u001e\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010 \n\u0002\u0010\u000e\n\u0002\b\n\n\u0002\u0010\u000b\n\u0002\b\r\bf\u0018\u00002\u00020\u0001R\u001a\u0010\u0002\u001a\n\u0012\u0004\u0012\u00020\u0004\u0018\u00010\u0003X¦\u0004¢\u0006\u0006\u001a\u0004\b\u0005\u0010\u0006R\u0014\u0010\u0007\u001a\u0004\u0018\u00010\u0004X¦\u0004¢\u0006\u0006\u001a\u0004\b\b\u0010\tR\u0012\u0010\n\u001a\u00020\u0004X¦\u0004¢\u0006\u0006\u001a\u0004\b\u000b\u0010\tR\u0012\u0010\f\u001a\u00020\u0004X¦\u0004¢\u0006\u0006\u001a\u0004\b\r\u0010\tR\u0012\u0010\u000e\u001a\u00020\u000fX¦\u0004¢\u0006\u0006\u001a\u0004\b\u0010\u0010\u0011R\u0012\u0010\u0012\u001a\u00020\u000fX¦\u0004¢\u0006\u0006\u001a\u0004\b\u0013\u0010\u0011R\u001a\u0010\u0014\u001a\n\u0012\u0004\u0012\u00020\u0004\u0018\u00010\u0003X¦\u0004¢\u0006\u0006\u001a\u0004\b\u0015\u0010\u0006R\u0012\u0010\u0016\u001a\u00020\u0004X¦\u0004¢\u0006\u0006\u001a\u0004\b\u0017\u0010\tR\u0012\u0010\u0018\u001a\u00020\u0004X¦\u0004¢\u0006\u0006\u001a\u0004\b\u0019\u0010\tR\u0012\u0010\u001a\u001a\u00020\u0004X¦\u0004¢\u0006\u0006\u001a\u0004\b\u001b\u0010\t¨\u0006\u001c"}, m859d2 = {"Lio/wax911/emojify/contract/model/IEmoji;", "", "aliases", "", "", "getAliases", "()Ljava/util/List;", Track.DESCRIPTION, "getDescription", "()Ljava/lang/String;", "emoji", "getEmoji", "emojiChar", "getEmojiChar", "supportsFitzpatrick", "", "getSupportsFitzpatrick", "()Z", "supportsGender", "getSupportsGender", "tags", "getTags", "unicode", "getUnicode", "htmlDec", "getHtmlDec", "htmlHex", "getHtmlHex", "contract_release"}, m860k = 1, m861mv = {2, 0, 0}, m863xi = 48)
/* loaded from: classes19.dex */
public interface IEmoji {
    List<String> getAliases();

    String getDescription();

    String getEmoji();

    String getEmojiChar();

    String getHtmlDec();

    String getHtmlHex();

    boolean getSupportsFitzpatrick();

    boolean getSupportsGender();

    List<String> getTags();

    String getUnicode();
}
