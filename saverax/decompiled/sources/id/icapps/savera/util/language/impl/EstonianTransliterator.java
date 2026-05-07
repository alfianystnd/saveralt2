package id.icapps.savera.util.language.impl;

import id.icapps.savera.util.language.SimpleTransliterator;
import java.util.HashMap;

/* loaded from: classes11.dex */
public class EstonianTransliterator extends SimpleTransliterator {
    public EstonianTransliterator() {
        super(new HashMap<Character, String>() { // from class: id.icapps.savera.util.language.impl.EstonianTransliterator.1
            {
                put((char) 228, "a");
                put((char) 196, "A");
                put((char) 246, "o");
                put((char) 245, "o");
                put((char) 214, "O");
                put((char) 213, "O");
                put((char) 252, "u");
                put((char) 220, "U");
            }
        });
    }
}
