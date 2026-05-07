package id.icapps.savera.service.devices.xiaomi.activity.impl;

import id.icapps.savera.service.devices.xiaomi.activity.XiaomiActivityFileId;
import id.icapps.savera.service.devices.xiaomi.activity.XiaomiActivityParser;
import id.icapps.savera.util.FileUtils;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes13.dex */
public class WorkoutGpsParser extends XiaomiActivityParser {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) WorkoutGpsParser.class);

    /* JADX WARN: Removed duplicated region for block: B:44:0x01cf A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:52:? A[Catch: Exception -> 0x01d9, SYNTHETIC, TRY_LEAVE, TryCatch #5 {Exception -> 0x01d9, blocks: (B:36:0x01bc, B:51:0x01d8, B:50:0x01d5, B:45:0x01cf), top: B:21:0x010e, inners: #1 }] */
    @Override // id.icapps.savera.service.devices.xiaomi.activity.XiaomiActivityParser
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    public boolean parse(id.icapps.savera.service.devices.xiaomi.XiaomiSupport r32, id.icapps.savera.service.devices.xiaomi.activity.XiaomiActivityFileId r33, byte[] r34) {
        /*
            Method dump skipped, instructions count: 502
            To view this dump add '--comments-level debug' option
        */
        throw new UnsupportedOperationException("Method not decompiled: id.icapps.savera.service.devices.xiaomi.activity.impl.WorkoutGpsParser.parse(id.icapps.savera.service.devices.xiaomi.XiaomiSupport, id.icapps.savera.service.devices.xiaomi.activity.XiaomiActivityFileId, byte[]):boolean");
    }

    private String saveRawBytes(XiaomiActivityFileId fileId, byte[] bytes) {
        try {
            File targetFolder = new File(FileUtils.getExternalFilesDir(), "rawDetails");
            targetFolder.mkdirs();
            File targetFile = new File(targetFolder, fileId.getFilename());
            FileOutputStream outputStream = new FileOutputStream(targetFile);
            outputStream.write(fileId.toBytes());
            outputStream.write(bytes);
            outputStream.close();
            return targetFile.getAbsolutePath();
        } catch (IOException e) {
            LOG.error("Failed to save raw bytes", (Throwable) e);
            return null;
        }
    }
}
