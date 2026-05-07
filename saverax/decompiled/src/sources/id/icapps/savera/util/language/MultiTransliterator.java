package id.icapps.savera.util.language;

import java.util.List;

/* loaded from: classes6.dex */
public class MultiTransliterator implements Transliterator {
    private final List<Transliterator> transliterators;

    public MultiTransliterator(List<Transliterator> transliterators) {
        this.transliterators = transliterators;
    }

    @Override // id.icapps.savera.util.language.Transliterator
    public String transliterate(String txt) {
        if (txt == null || txt.isEmpty()) {
            return txt;
        }
        for (Transliterator transliterator : this.transliterators) {
            txt = transliterator.transliterate(txt);
        }
        return txt;
    }
}
