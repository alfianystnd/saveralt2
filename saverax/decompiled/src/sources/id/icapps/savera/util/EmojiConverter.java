package id.icapps.savera.util;

import android.content.Context;
import io.wax911.emojify.EmojiManager;
import io.wax911.emojify.contract.model.IEmoji;
import io.wax911.emojify.parser.EmojiParserKt;
import io.wax911.emojify.parser.candidate.UnicodeCandidate;
import io.wax911.emojify.parser.transformer.EmojiTransformer;
import io.wax911.emojify.serializer.gson.GsonDeserializer;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes3.dex */
public class EmojiConverter {
    private static EmojiManager emojiManagerInstance;
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) EmojiConverter.class);
    private static final String[][] simpleEmojiMapping = {new String[]{"😀", ":-D"}, new String[]{"😁", ":-D"}, new String[]{"😂", ":'D"}, new String[]{"😃", ":-D"}, new String[]{"😄", ":-D"}, new String[]{"😅", ":'D"}, new String[]{"😆", "X-D"}, new String[]{"😇", "O:-)"}, new String[]{"😉", ";-)"}, new String[]{"😊", ":-)"}, new String[]{"😋", ":-p"}, new String[]{"😎", "B-)"}, new String[]{"😕", ":-/"}, new String[]{"😖", ":-S"}, new String[]{"😗", ":*"}, new String[]{"😘", ";-*"}, new String[]{"😙", ":-*"}, new String[]{"😚", ":-*"}, new String[]{"😛", ":-P"}, new String[]{"😜", ";-P"}, new String[]{"😝", "X-P"}, new String[]{"😞", ":-S"}, new String[]{"😠", ":-@"}, new String[]{"😡", ":-@"}, new String[]{"😢", ":'("}, new String[]{"😣", ":-("}, new String[]{"😥", ":'("}, new String[]{"😭", ":'("}, new String[]{"😮", ":-O"}, new String[]{"😲", "X-o"}, new String[]{"🙂", ":)"}, new String[]{"🙃", "(-:"}, new String[]{"☹", ":-("}, new String[]{"❤", "<3"}};
    private static final EmojiTransformer EMOJI_TRANSFORMER_NO_FITZPATRICK = new EmojiTransformer() { // from class: id.icapps.savera.util.EmojiConverter.1
        @Override // io.wax911.emojify.parser.transformer.EmojiTransformer
        public String invoke(UnicodeCandidate unicodeCandidate) {
            List<String> aliases;
            IEmoji emoji = unicodeCandidate.getEmoji();
            if (emoji == null || (aliases = emoji.getAliases()) == null || aliases.isEmpty()) {
                return null;
            }
            return String.format(":%s:", aliases.get(0));
        }
    };

    private static String convertSimpleEmojiToAscii(String text) {
        for (String[] emojiMap : simpleEmojiMapping) {
            text = text.replace(emojiMap[0], emojiMap[1]);
        }
        return text;
    }

    public static synchronized EmojiManager getEmojiManager(Context context) {
        EmojiManager emojiManager;
        synchronized (EmojiConverter.class) {
            if (emojiManagerInstance == null) {
                emojiManagerInstance = EmojiManager.INSTANCE.create(context, new GsonDeserializer());
            }
            emojiManager = emojiManagerInstance;
        }
        return emojiManager;
    }

    private static String convertAdvancedEmojiToAscii(String text, Context context) {
        EmojiManager emojiManager = getEmojiManager(context);
        try {
            return EmojiParserKt.parseFromUnicode(emojiManager, text, EMOJI_TRANSFORMER_NO_FITZPATRICK);
        } catch (Exception e) {
            LOG.warn("An exception occurred when converting advanced emoji to ASCII: {}", text);
            return text;
        }
    }

    public static String convertUnicodeEmojiToAscii(String text, Context context) {
        return convertAdvancedEmojiToAscii(convertSimpleEmojiToAscii(text), context);
    }
}
