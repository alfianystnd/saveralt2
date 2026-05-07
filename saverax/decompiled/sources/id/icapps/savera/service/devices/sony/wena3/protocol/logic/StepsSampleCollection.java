package id.icapps.savera.service.devices.sony.wena3.protocol.logic;

import java.util.Date;
import java.util.List;

/* loaded from: classes13.dex */
public class StepsSampleCollection {
    public final List<Integer> everyMinuteCount;
    public final Date startDate;

    public StepsSampleCollection(Date startDate, List<Integer> everyMinuteCount) {
        this.startDate = startDate;
        this.everyMinuteCount = everyMinuteCount;
    }
}
