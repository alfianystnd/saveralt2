package id.icapps.savera.util.language.impl;

import id.icapps.savera.util.language.SimpleTransliterator;
import java.util.HashMap;

/* loaded from: classes11.dex */
public class GermanTransliterator extends SimpleTransliterator {
    public GermanTransliterator() {
        super(new HashMap<Character, String>() { // from class: id.icapps.savera.util.language.impl.GermanTransliterator.1
            {
                put((char) 228, "ae");
                put((char) 246, "oe");
                put((char) 252, "ue");
                put((char) 196, "Ae");
                put((char) 214, "Oe");
                put((char) 220, "Üe");
                put((char) 223, "ss");
                put((char) 7838, "SS");
            }
        });
    }
}
