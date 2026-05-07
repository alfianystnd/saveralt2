package id.icapps.savera.service.devices.qhybrid.requests.fossil_hr.translation;

import id.icapps.savera.service.devices.qhybrid.adapter.fossil.FossilWatchAdapter;
import id.icapps.savera.service.devices.qhybrid.file.FileHandle;
import id.icapps.savera.service.devices.qhybrid.requests.fossil.file.FileGetRequest;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.ArrayList;

/* loaded from: classes17.dex */
public abstract class TranslationsGetRequest extends FileGetRequest {
    public abstract void handleTranslations(TranslationData translationData);

    public TranslationsGetRequest(FossilWatchAdapter adapter) {
        super(FileHandle.ASSET_TRANSLATIONS, adapter);
    }

    @Override // id.icapps.savera.service.devices.qhybrid.requests.fossil.file.FileGetRequest
    public void handleFileData(byte[] fileData) {
        ByteBuffer buffer = ByteBuffer.wrap(fileData);
        buffer.order(ByteOrder.LITTLE_ENDIAN);
        byte[] localeBytes = new byte[5];
        buffer.get(localeBytes);
        String locale = new String(localeBytes);
        buffer.get();
        ArrayList<TranslationItem> translations = new ArrayList<>();
        while (buffer.remaining() > 0) {
            int originalLength = buffer.getShort() - 1;
            byte[] originalBytes = new byte[originalLength];
            buffer.get(originalBytes);
            buffer.get();
            int translatedLength = buffer.getShort() - 1;
            byte[] translatedBytes = new byte[translatedLength];
            buffer.get(translatedBytes);
            buffer.get();
            String original = new String(originalBytes);
            String translated = new String(translatedBytes);
            translations.add(new TranslationItem(original, translated));
        }
        handleTranslations(new TranslationData(locale, (TranslationItem[]) translations.toArray(new TranslationItem[0])));
    }
}
