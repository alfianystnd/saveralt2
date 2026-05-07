package id.icapps.savera.service.devices.qhybrid.requests.fossil_hr.translation;

import id.icapps.savera.service.devices.qhybrid.adapter.fossil.FossilWatchAdapter;
import id.icapps.savera.service.devices.qhybrid.file.FileHandle;
import id.icapps.savera.service.devices.qhybrid.requests.fossil.file.FilePutRequest;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;

/* loaded from: classes17.dex */
public class TranslationsPutRequest extends FilePutRequest {
    public TranslationsPutRequest(TranslationData translationData, FossilWatchAdapter adapter) {
        super(FileHandle.ASSET_TRANSLATIONS, createPayload(translationData), adapter);
    }

    private static byte[] createPayload(TranslationData translationData) {
        TranslationItem[] translations = translationData.getTranslations();
        int fileLength = (translations.length * 6) + 6;
        for (TranslationItem translation : translations) {
            fileLength += translation.getOriginal().getBytes().length + translation.getTranslated().getBytes().length;
        }
        ByteBuffer buffer = ByteBuffer.allocate(fileLength);
        buffer.order(ByteOrder.LITTLE_ENDIAN);
        buffer.put(translationData.getLocale().getBytes()).put((byte) 0);
        for (TranslationItem translation2 : translations) {
            byte[] originalBytes = translation2.getOriginal().getBytes();
            byte[] translatedBytes = translation2.getTranslated().getBytes();
            buffer.putShort((short) (originalBytes.length + 1)).put(originalBytes).put((byte) 0).putShort((short) (translatedBytes.length + 1)).put(translatedBytes).put((byte) 0);
        }
        return buffer.array();
    }
}
