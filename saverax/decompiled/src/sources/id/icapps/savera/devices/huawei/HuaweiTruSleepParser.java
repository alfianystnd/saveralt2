package id.icapps.savera.devices.huawei;

import ch.qos.logback.core.CoreConstants;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;

/* loaded from: classes15.dex */
public class HuaweiTruSleepParser {

    /* loaded from: classes15.dex */
    public static class TruSleepStatus {
        public final int endTime;
        public final int startTime;

        public TruSleepStatus(int startTime, int endTime) {
            this.startTime = startTime;
            this.endTime = endTime;
        }

        public boolean equals(Object o) {
            if (o == null || getClass() != o.getClass()) {
                return false;
            }
            TruSleepStatus that = (TruSleepStatus) o;
            return this.startTime == that.startTime && this.endTime == that.endTime;
        }

        public String toString() {
            return "TruSleepStatus{endTime=" + this.endTime + ", startTime=" + this.startTime + CoreConstants.CURLY_RIGHT;
        }
    }

    public static TruSleepStatus[] parseState(byte[] stateData) {
        ByteBuffer buffer = ByteBuffer.wrap(stateData);
        buffer.order(ByteOrder.LITTLE_ENDIAN);
        TruSleepStatus[] retv = new TruSleepStatus[buffer.remaining() / 16];
        int c = 0;
        while (stateData.length - buffer.position() >= 16) {
            int startTime = buffer.getInt();
            int endTime = buffer.getInt();
            buffer.get();
            buffer.get();
            buffer.get();
            buffer.get();
            buffer.get();
            buffer.get();
            buffer.get();
            buffer.get();
            retv[c] = new TruSleepStatus(startTime, endTime);
            c++;
        }
        return retv;
    }
}
