package id.icapps.savera.util.language;

import java.util.Map;
import org.apache.commons.lang3.text.WordUtils;

/* loaded from: classes6.dex */
public class SimpleTransliterator implements Transliterator {
    private final boolean convertToLowercase;
    private final Map<Character, String> transliterateMap;

    public SimpleTransliterator(Map<Character, String> transliterateMap, boolean convertToLowercase) {
        this.transliterateMap = transliterateMap;
        this.convertToLowercase = convertToLowercase;
    }

    public SimpleTransliterator(Map<Character, String> transliterateMap) {
        this(transliterateMap, true);
    }

    @Override // id.icapps.savera.util.language.Transliterator
    public String transliterate(String txt) {
        if (txt == null || txt.isEmpty()) {
            return txt;
        }
        StringBuilder messageBuilder = new StringBuilder();
        char[] chars = txt.toCharArray();
        for (char c : chars) {
            messageBuilder.append(transliterate(c));
        }
        String message = messageBuilder.toString();
        return message;
    }

    private String transliterate(char c) {
        char sourceChar = this.convertToLowercase ? Character.toLowerCase(c) : c;
        if (this.transliterateMap.containsKey(Character.valueOf(sourceChar))) {
            String replace = this.transliterateMap.get(Character.valueOf(sourceChar));
            if (sourceChar != c) {
                return this.convertToLowercase ? WordUtils.capitalize(replace) : replace;
            }
            return replace;
        }
        return String.valueOf(c);
    }
}
