package id.icapps.savera.util.language.impl;

import ch.qos.logback.core.rolling.helper.IntegerTokenConverter;
import id.icapps.savera.util.language.SimpleTransliterator;
import java.util.HashMap;

/* loaded from: classes11.dex */
public class HungarianTransliterator extends SimpleTransliterator {
    public HungarianTransliterator() {
        super(new HashMap<Character, String>() { // from class: id.icapps.savera.util.language.impl.HungarianTransliterator.1
            {
                put((char) 225, "a");
                put((char) 233, "e");
                put((char) 237, IntegerTokenConverter.CONVERTER_KEY);
                put((char) 243, "o");
                put((char) 246, "o");
                put((char) 337, "o");
                put((char) 252, "u");
                put((char) 369, "u");
            }
        });
    }
}
