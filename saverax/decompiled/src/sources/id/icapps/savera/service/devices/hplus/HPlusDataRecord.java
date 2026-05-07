package id.icapps.savera.service.devices.hplus;

import id.icapps.savera.model.ActivityKind;

/* loaded from: classes15.dex */
public class HPlusDataRecord {
    public static final int TYPE_DAY_SLOT = 102;
    public static final int TYPE_DAY_SUMMARY = 101;
    public static final int TYPE_REALTIME = 103;
    public static final int TYPE_SLEEP = 100;
    public static final int TYPE_UNKNOWN = 0;
    public int activityKindRaw;
    public byte[] rawData;
    public int timestamp;
    public int type;

    protected HPlusDataRecord() {
        this.type = 0;
        this.activityKindRaw = ActivityKind.UNKNOWN.getCode();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public HPlusDataRecord(byte[] data, int type) {
        this.type = 0;
        this.activityKindRaw = ActivityKind.UNKNOWN.getCode();
        this.rawData = data;
        this.type = type;
    }

    public byte[] getRawData() {
        return this.rawData;
    }

    /* loaded from: classes15.dex */
    public static class RecordInterval {
        public ActivityKind activityKind;
        public int timestampFrom;
        public int timestampTo;

        /* JADX INFO: Access modifiers changed from: package-private */
        public RecordInterval(int timestampFrom, int timestampTo, ActivityKind activityKind) {
            this.timestampFrom = timestampFrom;
            this.timestampTo = timestampTo;
            this.activityKind = activityKind;
        }
    }
}
