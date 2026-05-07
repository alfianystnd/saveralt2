package id.icapps.savera.service.devices.xiaomi.activity.impl;

import id.icapps.savera.entities.BaseActivitySummary;
import id.icapps.savera.model.ActivityKind;
import id.icapps.savera.model.ActivitySummaryData;
import id.icapps.savera.model.ActivitySummaryEntries;
import id.icapps.savera.service.devices.xiaomi.activity.impl.XiaomiSimpleActivityParser;
import id.icapps.savera.service.devices.xiaomi.activity.impl.XiaomiSimpleDataEntry;
import id.icapps.savera.util.C2505GB;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes13.dex */
public class XiaomiSimpleActivityParser {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) XiaomiSimpleActivityParser.class);
    public static final String XIAOMI_WORKOUT_TYPE = "xiaomiWorkoutType";
    private final List<XiaomiSimpleDataEntry> dataEntries;
    private final int headerSize;

    public XiaomiSimpleActivityParser(int headerSize, List<XiaomiSimpleDataEntry> dataEntries) {
        this.headerSize = headerSize;
        this.dataEntries = dataEntries;
    }

    public void parse(BaseActivitySummary summary, ByteBuffer buf) {
        ActivitySummaryData summaryData = new ActivitySummaryData();
        byte[] header = new byte[this.headerSize];
        buf.get(header);
        LOG.debug("Header: {}", C2505GB.hexdump(header));
        for (int i = 0; i < this.dataEntries.size(); i++) {
            XiaomiSimpleDataEntry dataEntry = this.dataEntries.get(i);
            Number value = dataEntry.get(buf);
            if (value == null) {
                LOG.debug("Skipping unknown field {}", Integer.valueOf(i));
            } else {
                boolean z = (header[i / 8] & (1 << (7 - (i % 8)))) != 0;
                if (dataEntry.getKey().equals(ActivitySummaryEntries.TIME_END)) {
                    if (dataEntry.getUnit().equals(ActivitySummaryEntries.UNIT_UNIX_EPOCH_SECONDS)) {
                        summary.setEndTime(new Date(value.intValue() * 1000));
                    } else {
                        throw new IllegalArgumentException("endTime should be an unix epoch");
                    }
                } else if (!dataEntry.getKey().equals(ActivitySummaryEntries.TIME_START)) {
                    if (dataEntry.getKey().equals(ActivitySummaryEntries.SWIM_STYLE)) {
                        String swimStyleName = "unknown";
                        float swimStyle = value.floatValue();
                        if (swimStyle == 0.0f) {
                            swimStyleName = "medley";
                        } else if (swimStyle == 1.0f) {
                            swimStyleName = "breaststroke";
                        } else if (swimStyle == 2.0f) {
                            swimStyleName = "freestyle";
                        } else if (swimStyle == 3.0f) {
                            swimStyleName = "backstroke";
                        } else if (swimStyle == 4.0f) {
                            swimStyleName = "butterfly";
                        }
                        summaryData.add(dataEntry.getKey(), swimStyleName);
                    } else if (dataEntry.getKey().equals(XIAOMI_WORKOUT_TYPE)) {
                        switch (value.intValue()) {
                            case 1:
                                summary.setActivityKind(ActivityKind.OUTDOOR_RUNNING.getCode());
                                break;
                            case 2:
                                summary.setActivityKind(ActivityKind.OUTDOOR_WALKING.getCode());
                                break;
                            case 6:
                                summary.setActivityKind(ActivityKind.OUTDOOR_CYCLING.getCode());
                                break;
                            default:
                                summary.setActivityKind(ActivityKind.UNKNOWN.getCode());
                                break;
                        }
                    } else {
                        summaryData.add(dataEntry.getKey(), Float.valueOf(value.floatValue()), dataEntry.getUnit());
                    }
                }
            }
        }
        summary.setSummaryData(summaryData.toString());
    }

    /* loaded from: classes13.dex */
    public static class Builder {
        private List<XiaomiSimpleDataEntry> dataEntries = new ArrayList();
        private int headerSize;

        public Builder setHeaderSize(int headerSize) {
            this.headerSize = headerSize;
            return this;
        }

        public Builder addByte(String key, String unit) {
            this.dataEntries.add(new XiaomiSimpleDataEntry(key, unit, new XiaomiSimpleDataEntry.Getter() { // from class: id.icapps.savera.service.devices.xiaomi.activity.impl.XiaomiSimpleActivityParser$Builder$$ExternalSyntheticLambda1
                @Override // id.icapps.savera.service.devices.xiaomi.activity.impl.XiaomiSimpleDataEntry.Getter
                public final Number get(ByteBuffer byteBuffer) {
                    Number valueOf;
                    valueOf = Integer.valueOf(byteBuffer.get() & 255);
                    return valueOf;
                }
            }));
            return this;
        }

        public Builder addShort(String key, String unit) {
            this.dataEntries.add(new XiaomiSimpleDataEntry(key, unit, new XiaomiSimpleDataEntry.Getter() { // from class: id.icapps.savera.service.devices.xiaomi.activity.impl.XiaomiSimpleActivityParser$Builder$$ExternalSyntheticLambda4
                @Override // id.icapps.savera.service.devices.xiaomi.activity.impl.XiaomiSimpleDataEntry.Getter
                public final Number get(ByteBuffer byteBuffer) {
                    return Short.valueOf(byteBuffer.getShort());
                }
            }));
            return this;
        }

        public Builder addInt(String key, String unit) {
            this.dataEntries.add(new XiaomiSimpleDataEntry(key, unit, new XiaomiSimpleDataEntry.Getter() { // from class: id.icapps.savera.service.devices.xiaomi.activity.impl.XiaomiSimpleActivityParser$Builder$$ExternalSyntheticLambda2
                @Override // id.icapps.savera.service.devices.xiaomi.activity.impl.XiaomiSimpleDataEntry.Getter
                public final Number get(ByteBuffer byteBuffer) {
                    return Integer.valueOf(byteBuffer.getInt());
                }
            }));
            return this;
        }

        public Builder addFloat(String key, String unit) {
            this.dataEntries.add(new XiaomiSimpleDataEntry(key, unit, new XiaomiSimpleDataEntry.Getter() { // from class: id.icapps.savera.service.devices.xiaomi.activity.impl.XiaomiSimpleActivityParser$Builder$$ExternalSyntheticLambda3
                @Override // id.icapps.savera.service.devices.xiaomi.activity.impl.XiaomiSimpleDataEntry.Getter
                public final Number get(ByteBuffer byteBuffer) {
                    return Float.valueOf(byteBuffer.getFloat());
                }
            }));
            return this;
        }

        public Builder addUnknown(final int sizeBytes) {
            this.dataEntries.add(new XiaomiSimpleDataEntry(null, null, new XiaomiSimpleDataEntry.Getter() { // from class: id.icapps.savera.service.devices.xiaomi.activity.impl.XiaomiSimpleActivityParser$Builder$$ExternalSyntheticLambda0
                @Override // id.icapps.savera.service.devices.xiaomi.activity.impl.XiaomiSimpleDataEntry.Getter
                public final Number get(ByteBuffer byteBuffer) {
                    return XiaomiSimpleActivityParser.Builder.lambda$addUnknown$1(sizeBytes, byteBuffer);
                }
            }));
            return this;
        }

        /* JADX INFO: Access modifiers changed from: package-private */
        public static /* synthetic */ Number lambda$addUnknown$1(int sizeBytes, ByteBuffer buf) {
            for (int i = 0; i < sizeBytes; i++) {
                buf.get();
            }
            return null;
        }

        public XiaomiSimpleActivityParser build() {
            return new XiaomiSimpleActivityParser(this.headerSize, this.dataEntries);
        }
    }
}
