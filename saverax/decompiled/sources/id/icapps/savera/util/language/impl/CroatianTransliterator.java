package id.icapps.savera.util.language.impl;

import ch.qos.logback.core.rolling.helper.DateTokenConverter;
import id.icapps.savera.util.language.SimpleTransliterator;
import java.util.HashMap;

/* loaded from: classes11.dex */
public class CroatianTransliterator extends SimpleTransliterator {
    public CroatianTransliterator() {
        super(new HashMap<Character, String>() { // from class: id.icapps.savera.util.language.impl.CroatianTransliterator.1
            {
                put((char) 268, "C");
                put((char) 269, "c");
                put((char) 262, "C");
                put((char) 263, "c");
                put((char) 272, "D");
                put((char) 273, DateTokenConverter.CONVERTER_KEY);
                put((char) 352, "S");
                put((char) 353, "s");
                put((char) 381, "z");
                put((char) 382, "z");
            }
        });
    }
}
