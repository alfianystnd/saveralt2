package id.icapps.savera.util.language.impl;

import id.icapps.savera.util.language.SimpleTransliterator;
import java.util.HashMap;

/* loaded from: classes11.dex */
public class ExtendedAsciiTransliterator extends SimpleTransliterator {
    public ExtendedAsciiTransliterator() {
        super(new HashMap<Character, String>() { // from class: id.icapps.savera.util.language.impl.ExtendedAsciiTransliterator.1
            {
                put((char) 339, "oe");
                put((char) 170, "a");
                put((char) 186, "o");
                put((char) 171, "\"");
                put((char) 187, "\"");
            }
        });
    }
}
