package id.icapps.savera.util.language.impl;

import ch.qos.logback.core.rolling.helper.IntegerTokenConverter;
import id.icapps.savera.util.language.SimpleTransliterator;
import java.util.HashMap;

/* loaded from: classes11.dex */
public class TurkishTransliterator extends SimpleTransliterator {
    public TurkishTransliterator() {
        super(new HashMap<Character, String>() { // from class: id.icapps.savera.util.language.impl.TurkishTransliterator.1
            {
                put((char) 305, IntegerTokenConverter.CONVERTER_KEY);
            }
        });
    }
}
