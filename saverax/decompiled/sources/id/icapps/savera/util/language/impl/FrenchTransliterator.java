package id.icapps.savera.util.language.impl;

import id.icapps.savera.util.language.SimpleTransliterator;
import java.util.HashMap;

/* loaded from: classes11.dex */
public class FrenchTransliterator extends SimpleTransliterator {
    public FrenchTransliterator() {
        super(new HashMap<Character, String>() { // from class: id.icapps.savera.util.language.impl.FrenchTransliterator.1
            {
                put((char) 224, "a");
                put((char) 226, "a");
                put((char) 233, "e");
                put((char) 232, "e");
                put((char) 234, "e");
                put((char) 235, "e");
                put((char) 249, "u");
                put((char) 252, "u");
                put((char) 255, "y");
                put((char) 231, "c");
            }
        });
    }
}
