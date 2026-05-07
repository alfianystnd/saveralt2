package id.icapps.savera.devices.cmfwatchpro.workout;

import id.icapps.savera.entities.BaseActivitySummary;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.ActivityKind;
import id.icapps.savera.model.ActivitySummaryData;
import id.icapps.savera.model.ActivitySummaryEntries;
import id.icapps.savera.model.ActivitySummaryParser;
import id.icapps.savera.service.devices.cmfwatchpro.CmfActivityType;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.Date;

/* loaded from: classes6.dex */
public class CmfWorkoutSummaryParser implements ActivitySummaryParser {
    private final GBDevice gbDevice;

    public CmfWorkoutSummaryParser(GBDevice device) {
        this.gbDevice = device;
    }

    @Override // id.icapps.savera.model.ActivitySummaryParser
    public BaseActivitySummary parseBinaryData(BaseActivitySummary summary, boolean forDetails) {
        byte[] rawSummaryData = summary.getRawSummaryData();
        if (rawSummaryData == null) {
            return summary;
        }
        ByteBuffer buf = ByteBuffer.wrap(rawSummaryData).order(ByteOrder.LITTLE_ENDIAN);
        ActivitySummaryData summaryData = new ActivitySummaryData();
        int startTime = buf.getInt();
        int duration = buf.getShort();
        byte workoutType = buf.get();
        buf.get(new byte[19]);
        int endTime = buf.getInt();
        boolean z = buf.get() == 1;
        buf.get();
        summary.setStartTime(new Date(startTime * 1000));
        summary.setEndTime(new Date(endTime * 1000));
        CmfActivityType cmfActivityType = CmfActivityType.fromCode(workoutType);
        if (cmfActivityType != null) {
            summary.setActivityKind(cmfActivityType.getActivityKind().getCode());
        } else {
            summary.setActivityKind(ActivityKind.UNKNOWN.getCode());
        }
        summaryData.add(ActivitySummaryEntries.ACTIVE_SECONDS, Integer.valueOf(duration), ActivitySummaryEntries.UNIT_SECONDS);
        return summary;
    }
}
