package id.icapps.savera.devices.garmin;

import android.content.Context;
import id.icapps.savera.entities.BaseActivitySummary;
import id.icapps.savera.model.ActivityKind;
import id.icapps.savera.model.ActivityPoint;
import id.icapps.savera.model.ActivitySummaryParser;
import id.icapps.savera.service.devices.garmin.fit.FitFile;
import id.icapps.savera.service.devices.garmin.fit.RecordData;
import id.icapps.savera.service.devices.garmin.fit.enums.GarminSport;
import id.icapps.savera.service.devices.garmin.fit.messages.FitPhysiologicalMetrics;
import id.icapps.savera.service.devices.garmin.fit.messages.FitRecord;
import id.icapps.savera.service.devices.garmin.fit.messages.FitSession;
import id.icapps.savera.service.devices.garmin.fit.messages.FitSet;
import id.icapps.savera.service.devices.garmin.fit.messages.FitSport;
import id.icapps.savera.service.devices.garmin.fit.messages.FitTimeInZone;
import id.icapps.savera.util.FileUtils;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import p010j$.util.Optional;

/* loaded from: classes5.dex */
public class GarminWorkoutParser implements ActivitySummaryParser {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) GarminWorkoutParser.class);
    private final Context context;
    private final List<FitTimeInZone> timesInZone = new ArrayList();
    private final List<ActivityPoint> activityPoints = new ArrayList();
    private FitSession session = null;
    private FitSport sport = null;
    private FitPhysiologicalMetrics physiologicalMetrics = null;
    private final List<FitSet> sets = new ArrayList();

    public GarminWorkoutParser(Context context) {
        this.context = context;
    }

    @Override // id.icapps.savera.model.ActivitySummaryParser
    public BaseActivitySummary parseBinaryData(BaseActivitySummary summary, boolean forDetails) {
        if (!forDetails) {
            return summary;
        }
        long nanoStart = System.nanoTime();
        reset();
        String rawDetailsPath = summary.getRawDetailsPath();
        if (rawDetailsPath == null) {
            LOG.warn("No rawDetailsPath");
            return summary;
        }
        File file = FileUtils.tryFixPath(new File(rawDetailsPath));
        if (file == null || !file.isFile() || !file.canRead()) {
            LOG.warn("Unable to read {}", rawDetailsPath);
            return summary;
        }
        try {
            FitFile fitFile = FitFile.parseIncoming(file);
            for (RecordData record : fitFile.getRecords()) {
                handleRecord(record);
            }
            updateSummary(summary);
            long nanoEnd = System.nanoTime();
            long executionTime = (nanoEnd - nanoStart) / 1000000;
            LOG.trace("Updating summary took {}ms", Long.valueOf(executionTime));
            return summary;
        } catch (IOException e) {
            LOG.error("Failed to parse fit file", (Throwable) e);
            return summary;
        }
    }

    public void reset() {
        this.timesInZone.clear();
        this.activityPoints.clear();
        this.session = null;
        this.sport = null;
        this.physiologicalMetrics = null;
        this.sets.clear();
    }

    public boolean handleRecord(RecordData record) {
        if (record instanceof FitRecord) {
            this.activityPoints.add(((FitRecord) record).toActivityPoint());
            return true;
        }
        if (record instanceof FitSession) {
            LOG.debug("Session: {}", record);
            if (this.session != null) {
                LOG.warn("Got multiple sessions - NOT SUPPORTED: {}", record);
                return true;
            }
            this.session = (FitSession) record;
            return true;
        }
        if (record instanceof FitPhysiologicalMetrics) {
            LOG.debug("Physiological Metrics: {}", record);
            this.physiologicalMetrics = (FitPhysiologicalMetrics) record;
            return true;
        }
        if (record instanceof FitSport) {
            LOG.debug("Sport: {}", record);
            if (this.sport != null) {
                LOG.warn("Got multiple sports - NOT SUPPORTED: {}", record);
                return true;
            }
            this.sport = (FitSport) record;
            return true;
        }
        if (record instanceof FitTimeInZone) {
            LOG.trace("Time in zone: {}", record);
            this.timesInZone.add((FitTimeInZone) record);
            return true;
        }
        if (record instanceof FitSet) {
            LOG.trace("Set: {}", record);
            this.sets.add((FitSet) record);
            return true;
        }
        return false;
    }

    /* JADX WARN: Removed duplicated region for block: B:115:0x035f  */
    /* JADX WARN: Removed duplicated region for block: B:132:0x03de  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    public void updateSummary(id.icapps.savera.entities.BaseActivitySummary r28) {
        /*
            Method dump skipped, instructions count: 1294
            To view this dump add '--comments-level debug' option
        */
        throw new UnsupportedOperationException("Method not decompiled: id.icapps.savera.devices.garmin.GarminWorkoutParser.updateSummary(id.icapps.savera.entities.BaseActivitySummary):void");
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static /* synthetic */ boolean lambda$updateSummary$0(FitSet s) {
        return s.getRepetitions() != null;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static /* synthetic */ boolean lambda$updateSummary$1(FitSet s) {
        return s.getWeight() != null;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static /* synthetic */ boolean lambda$updateSummary$2(ActivityPoint p) {
        return p.getLocation() != null;
    }

    /* JADX WARN: Generic types in debug info not equals: j$.util.Optional != java.util.Optional<id.icapps.savera.service.devices.garmin.fit.enums.GarminSport> */
    private static ActivityKind getActivityKind(Integer sport, Integer subsport) {
        Optional<GarminSport> fromCodes = GarminSport.fromCodes(sport.intValue(), subsport.intValue());
        if (fromCodes.isPresent()) {
            return fromCodes.get().getActivityKind();
        }
        LOG.warn("Unknown garmin sport {}/{}", sport, subsport);
        Optional<GarminSport> fromCodes2 = GarminSport.fromCodes(sport.intValue(), 0);
        if (!fromCodes2.isEmpty()) {
            return fromCodes2.get().getActivityKind();
        }
        return ActivityKind.UNKNOWN;
    }
}
