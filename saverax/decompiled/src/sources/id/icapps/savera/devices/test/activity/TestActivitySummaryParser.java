package id.icapps.savera.devices.test.activity;

import id.icapps.savera.entities.BaseActivitySummary;
import id.icapps.savera.model.ActivitySummaryParser;

/* loaded from: classes10.dex */
public class TestActivitySummaryParser implements ActivitySummaryParser {
    @Override // id.icapps.savera.model.ActivitySummaryParser
    public BaseActivitySummary parseBinaryData(BaseActivitySummary summary, boolean forDetails) {
        return summary;
    }
}
