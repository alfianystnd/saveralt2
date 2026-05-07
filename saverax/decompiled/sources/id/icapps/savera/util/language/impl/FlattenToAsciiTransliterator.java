package id.icapps.savera.util.language.impl;

import id.icapps.savera.util.language.Transliterator;
import java.nio.charset.StandardCharsets;
import java.text.Normalizer;

/* loaded from: classes11.dex */
public class FlattenToAsciiTransliterator implements Transliterator {
    @Override // id.icapps.savera.util.language.Transliterator
    public String transliterate(String txt) {
        if (txt == null || txt.isEmpty()) {
            return txt;
        }
        return new String(Normalizer.normalize(txt, Normalizer.Form.NFKD).replaceAll("\\p{M}", "").getBytes(StandardCharsets.US_ASCII), StandardCharsets.US_ASCII);
    }
}
