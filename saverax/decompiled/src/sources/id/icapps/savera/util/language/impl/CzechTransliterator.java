package id.icapps.savera.util.language.impl;

import ch.qos.logback.core.rolling.helper.DateTokenConverter;
import ch.qos.logback.core.rolling.helper.IntegerTokenConverter;
import id.icapps.savera.util.language.SimpleTransliterator;
import java.util.HashMap;
import kotlin.text.Typography;

/* loaded from: classes11.dex */
public class CzechTransliterator extends SimpleTransliterator {
    public CzechTransliterator() {
        super(new HashMap<Character, String>() { // from class: id.icapps.savera.util.language.impl.CzechTransliterator.1
            {
                put((char) 345, "r");
                put((char) 283, "e");
                put((char) 253, "y");
                put((char) 225, "a");
                put((char) 237, IntegerTokenConverter.CONVERTER_KEY);
                put((char) 233, "e");
                put((char) 243, "o");
                put((char) 250, "u");
                put((char) 367, "u");
                put((char) 271, DateTokenConverter.CONVERTER_KEY);
                put((char) 357, "t");
                put((char) 328, "n");
                put(Character.valueOf(Typography.lowDoubleQuote), "\"");
                put(Character.valueOf(Typography.leftDoubleQuote), "\"");
                put(Character.valueOf(Typography.lowSingleQuote), "'");
                put(Character.valueOf(Typography.leftSingleQuote), "'");
            }
        });
    }
}
