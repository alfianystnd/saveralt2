package id.icapps.savera.service.devices.xiaomi.activity.impl;

import id.icapps.savera.service.devices.xiaomi.activity.XiaomiActivityParser;
import java.nio.ByteBuffer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes13.dex */
public class SleepDetailsParser extends XiaomiActivityParser {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) SleepDetailsParser.class);

    /* JADX WARN: Removed duplicated region for block: B:139:0x03e6 A[Catch: Exception -> 0x046f, TRY_ENTER, TRY_LEAVE, TryCatch #0 {Exception -> 0x046f, blocks: (B:131:0x046e, B:130:0x046b, B:139:0x03e6, B:125:0x0465), top: B:95:0x035b, inners: #4 }] */
    /* JADX WARN: Removed duplicated region for block: B:141:0x03ec  */
    /* JADX WARN: Removed duplicated region for block: B:151:0x0425 A[Catch: all -> 0x043b, LOOP:3: B:149:0x041f->B:151:0x0425, LOOP_END, TryCatch #11 {all -> 0x043b, blocks: (B:148:0x0406, B:149:0x041f, B:151:0x0425, B:153:0x0432), top: B:147:0x0406, outer: #3 }] */
    /* JADX WARN: Removed duplicated region for block: B:155:0x0437 A[Catch: Exception -> 0x0449, TRY_ENTER, TRY_LEAVE, TryCatch #3 {Exception -> 0x0449, blocks: (B:145:0x0401, B:155:0x0437, B:167:0x0448, B:166:0x0445, B:161:0x043f, B:148:0x0406, B:149:0x041f, B:151:0x0425, B:153:0x0432), top: B:144:0x0401, inners: #2, #11 }] */
    /* JADX WARN: Removed duplicated region for block: B:91:0x0353  */
    /* JADX WARN: Removed duplicated region for block: B:99:0x0372 A[Catch: all -> 0x045f, TRY_LEAVE, TryCatch #14 {all -> 0x045f, blocks: (B:96:0x035b, B:97:0x036c, B:99:0x0372), top: B:95:0x035b }] */
    @Override // id.icapps.savera.service.devices.xiaomi.activity.XiaomiActivityParser
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    public boolean parse(id.icapps.savera.service.devices.xiaomi.XiaomiSupport r38, id.icapps.savera.service.devices.xiaomi.activity.XiaomiActivityFileId r39, byte[] r40) {
        /*
            Method dump skipped, instructions count: 1158
            To view this dump add '--comments-level debug' option
        */
        throw new UnsupportedOperationException("Method not decompiled: id.icapps.savera.service.devices.xiaomi.activity.impl.SleepDetailsParser.parse(id.icapps.savera.service.devices.xiaomi.XiaomiSupport, id.icapps.savera.service.devices.xiaomi.activity.XiaomiActivityFileId, byte[]):boolean");
    }

    private static boolean readStagePacketHeader(ByteBuffer buffer) {
        while (buffer.remaining() >= 17) {
            if (buffer.getInt() != -197893) {
                buffer.position(buffer.position() - 3);
            } else {
                return true;
            }
        }
        return false;
    }

    private static int decodeStage(int rawStage) {
        switch (rawStage) {
            case 0:
                return 5;
            case 1:
                return 3;
            case 2:
                return 2;
            case 3:
                return 4;
            case 4:
                return 0;
            default:
                return 1;
        }
    }
}
