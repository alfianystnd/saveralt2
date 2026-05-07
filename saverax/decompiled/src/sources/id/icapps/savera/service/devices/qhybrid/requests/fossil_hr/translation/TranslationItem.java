package id.icapps.savera.service.devices.qhybrid.requests.fossil_hr.translation;

/* loaded from: classes17.dex */
public class TranslationItem {
    private String originalTranslation;
    private String translated;

    public TranslationItem(String originalTranslation, String translated) {
        this.originalTranslation = originalTranslation;
        this.translated = translated;
    }

    public String getOriginal() {
        return this.originalTranslation;
    }

    public void setOriginalTranslation(String originalTranslation) {
        this.originalTranslation = originalTranslation;
    }

    public String getTranslated() {
        return this.translated;
    }

    public void setTranslated(String translated) {
        this.translated = translated;
    }

    public String toString() {
        return this.originalTranslation + " => " + this.translated;
    }
}
