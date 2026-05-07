package io.wax911.emojify.serializer.gson;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import io.wax911.emojify.contract.model.IEmoji;
import io.wax911.emojify.contract.serializer.IEmojiDeserializer;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.lang.reflect.Type;
import java.util.List;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.Charsets;

/* compiled from: GsonDeserializer.kt */
@Metadata(m858d1 = {"\u0000\"\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010 \n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\u0018\u00002\u00020\u0001B\u0007¢\u0006\u0004\b\u0002\u0010\u0003J\u0016\u0010\u0006\u001a\b\u0012\u0004\u0012\u00020\b0\u00072\u0006\u0010\t\u001a\u00020\nH\u0016R\u000e\u0010\u0004\u001a\u00020\u0005X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u000b"}, m859d2 = {"Lio/wax911/emojify/serializer/gson/GsonDeserializer;", "Lio/wax911/emojify/contract/serializer/IEmojiDeserializer;", "<init>", "()V", "gson", "Lcom/google/gson/Gson;", "decodeFromStream", "", "Lio/wax911/emojify/contract/model/IEmoji;", "inputStream", "Ljava/io/InputStream;", "gson_release"}, m860k = 1, m861mv = {2, 0, 0}, m863xi = 48)
/* loaded from: classes19.dex */
public final class GsonDeserializer implements IEmojiDeserializer {
    private final Gson gson = new Gson();

    @Override // io.wax911.emojify.contract.serializer.IEmojiDeserializer
    public List<IEmoji> decodeFromStream(InputStream inputStream) {
        Intrinsics.checkNotNullParameter(inputStream, "inputStream");
        Type myType = TypeToken.getParameterized(List.class, GsonEmoji.class).getType();
        Object fromJson = this.gson.fromJson(new InputStreamReader(inputStream, Charsets.UTF_8), myType);
        Intrinsics.checkNotNullExpressionValue(fromJson, "fromJson(...)");
        return (List) fromJson;
    }
}
