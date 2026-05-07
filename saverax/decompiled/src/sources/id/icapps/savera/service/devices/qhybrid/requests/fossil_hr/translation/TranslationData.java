package id.icapps.savera.service.devices.qhybrid.requests.fossil_hr.translation;

/* loaded from: classes17.dex */
public class TranslationData {
    private String locale;
    private TranslationItem[] translations;

    public TranslationData(String locale, TranslationItem[] translations) {
        this.locale = locale;
        this.translations = translations;
    }

    public String getLocale() {
        return this.locale;
    }

    public void setLocale(String locale) {
        this.locale = locale;
    }

    public TranslationItem[] getTranslations() {
        return this.translations;
    }

    public void setTranslations(TranslationItem[] translations) {
        this.translations = translations;
    }

    public void replaceByOriginal(String originalKey, String translated) {
        for (TranslationItem translationItem : this.translations) {
            if (translationItem.getOriginal().equals(originalKey)) {
                translationItem.setTranslated(translated);
            }
        }
    }

    public void replaceByTranslated(String translatedOld, String translatedNew) {
        for (TranslationItem translationItem : this.translations) {
            if (translationItem.getTranslated().equals(translatedOld)) {
                translationItem.setTranslated(translatedNew);
            }
        }
    }
}
