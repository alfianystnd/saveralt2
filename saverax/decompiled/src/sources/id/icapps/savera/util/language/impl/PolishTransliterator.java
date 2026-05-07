package id.icapps.savera.util.language.impl;

import id.icapps.savera.util.language.SimpleTransliterator;
import java.util.HashMap;

/* loaded from: classes11.dex */
public class PolishTransliterator extends SimpleTransliterator {
    public PolishTransliterator() {
        super(new HashMap<Character, String>() { // from class: id.icapps.savera.util.language.impl.PolishTransliterator.1
            {
                put((char) 321, "L");
                put((char) 322, "l");
            }
        });
    }
}
