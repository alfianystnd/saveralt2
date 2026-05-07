package id.icapps.savera.util.language.impl;

import id.icapps.savera.util.language.SimpleTransliterator;
import java.util.HashMap;

/* loaded from: classes11.dex */
public class ScandinavianTransliterator extends SimpleTransliterator {
    public ScandinavianTransliterator() {
        super(new HashMap<Character, String>() { // from class: id.icapps.savera.util.language.impl.ScandinavianTransliterator.1
            {
                put((char) 198, "Ae");
                put((char) 230, "ae");
                put((char) 216, "Oe");
                put((char) 248, "oe");
                put((char) 197, "Aa");
                put((char) 229, "aa");
            }
        });
    }
}
