package id.icapps.savera.util.language.impl;

import ch.qos.logback.core.rolling.helper.DateTokenConverter;
import id.icapps.savera.util.language.SimpleTransliterator;
import java.util.HashMap;

/* loaded from: classes11.dex */
public class IcelandicTransliterator extends SimpleTransliterator {
    public IcelandicTransliterator() {
        super(new HashMap<Character, String>() { // from class: id.icapps.savera.util.language.impl.IcelandicTransliterator.1
            {
                put((char) 222, "Th");
                put((char) 254, "th");
                put((char) 208, "D");
                put((char) 240, DateTokenConverter.CONVERTER_KEY);
            }
        });
    }
}
