package io.wax911.emojify.contract.serializer;

import io.wax911.emojify.contract.model.IEmoji;
import java.io.InputStream;
import java.util.List;
import kotlin.Metadata;

/* compiled from: IEmojiDeserializer.kt */
@Metadata(m858d1 = {"\u0000\u001a\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010 \n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\bf\u0018\u00002\u00020\u0001J\u0016\u0010\u0002\u001a\b\u0012\u0004\u0012\u00020\u00040\u00032\u0006\u0010\u0005\u001a\u00020\u0006H&¨\u0006\u0007"}, m859d2 = {"Lio/wax911/emojify/contract/serializer/IEmojiDeserializer;", "", "decodeFromStream", "", "Lio/wax911/emojify/contract/model/IEmoji;", "inputStream", "Ljava/io/InputStream;", "contract_release"}, m860k = 1, m861mv = {2, 0, 0}, m863xi = 48)
/* loaded from: classes19.dex */
public interface IEmojiDeserializer {
    List<IEmoji> decodeFromStream(InputStream inputStream);
}
