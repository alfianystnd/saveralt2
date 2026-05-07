package id.icapps.savera.util;

import id.icapps.savera.GBApplication;
import id.icapps.savera.entities.BaseActivitySummary;
import id.icapps.savera.export.ActivityTrackExporter;
import id.icapps.savera.export.GPXExporter;
import id.icapps.savera.model.ActivityPoint;
import id.icapps.savera.model.ActivityTrack;
import id.icapps.savera.service.devices.garmin.fit.FitFile;
import id.icapps.savera.service.devices.garmin.fit.RecordData;
import id.icapps.savera.service.devices.garmin.fit.messages.FitRecord;
import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.function.Function;
import java.util.function.Predicate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import p010j$.util.Collection;
import p010j$.util.function.Function$CC;
import p010j$.util.function.Predicate$CC;
import p010j$.util.stream.Collectors;

/* loaded from: classes3.dex */
public final class ActivitySummaryUtils {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) ActivitySummaryUtils.class);

    private ActivitySummaryUtils() {
    }

    public static File getTrackFile(BaseActivitySummary summary) {
        String gpxTrack = summary.getGpxTrack();
        if (gpxTrack != null) {
            return FileUtils.tryFixPath(new File(gpxTrack));
        }
        String rawDetails = summary.getRawDetailsPath();
        if (rawDetails != null && rawDetails.endsWith(".fit")) {
            return FileUtils.tryFixPath(new File(rawDetails));
        }
        return null;
    }

    public static File getGpxFile(BaseActivitySummary summary) {
        File trackFile = getTrackFile(summary);
        if (trackFile == null) {
            return null;
        }
        try {
        } catch (Exception e) {
            LOG.error("Failed to get gpx track", (Throwable) e);
        }
        if (trackFile.getName().endsWith(".gpx")) {
            return trackFile;
        }
        if (trackFile.getName().endsWith(".fit")) {
            return convertFitToGpx(summary, trackFile);
        }
        LOG.error("Unknown track format for {}", trackFile.getName());
        return null;
    }

    private static File convertFitToGpx(BaseActivitySummary summary, File file) throws IOException, ActivityTrackExporter.GPXTrackEmptyException {
        FitFile fitFile = FitFile.parseIncoming(file);
        List<ActivityPoint> activityPoints = (List) Collection.EL.stream(fitFile.getRecords()).filter(new Predicate() { // from class: id.icapps.savera.util.ActivitySummaryUtils$$ExternalSyntheticLambda0
            @Override // java.util.function.Predicate
            public /* synthetic */ Predicate and(Predicate predicate) {
                return Predicate$CC.$default$and(this, predicate);
            }

            @Override // java.util.function.Predicate
            public /* synthetic */ Predicate negate() {
                return Predicate$CC.$default$negate(this);
            }

            @Override // java.util.function.Predicate
            /* renamed from: or */
            public /* synthetic */ Predicate mo298or(Predicate predicate) {
                return Predicate$CC.$default$or(this, predicate);
            }

            @Override // java.util.function.Predicate
            public final boolean test(Object obj) {
                return ActivitySummaryUtils.lambda$convertFitToGpx$0((RecordData) obj);
            }
        }).map(new Function() { // from class: id.icapps.savera.util.ActivitySummaryUtils$$ExternalSyntheticLambda1
            @Override // java.util.function.Function
            public /* synthetic */ Function andThen(Function function) {
                return Function$CC.$default$andThen(this, function);
            }

            @Override // java.util.function.Function
            public final Object apply(Object obj) {
                ActivityPoint activityPoint;
                activityPoint = ((FitRecord) ((RecordData) obj)).toActivityPoint();
                return activityPoint;
            }

            @Override // java.util.function.Function
            public /* synthetic */ Function compose(Function function) {
                return Function$CC.$default$compose(this, function);
            }
        }).filter(new Predicate() { // from class: id.icapps.savera.util.ActivitySummaryUtils$$ExternalSyntheticLambda2
            @Override // java.util.function.Predicate
            public /* synthetic */ Predicate and(Predicate predicate) {
                return Predicate$CC.$default$and(this, predicate);
            }

            @Override // java.util.function.Predicate
            public /* synthetic */ Predicate negate() {
                return Predicate$CC.$default$negate(this);
            }

            @Override // java.util.function.Predicate
            /* renamed from: or */
            public /* synthetic */ Predicate mo298or(Predicate predicate) {
                return Predicate$CC.$default$or(this, predicate);
            }

            @Override // java.util.function.Predicate
            public final boolean test(Object obj) {
                return ActivitySummaryUtils.lambda$convertFitToGpx$2((ActivityPoint) obj);
            }
        }).collect(Collectors.toList());
        ActivityTrack activityTrack = new ActivityTrack();
        activityTrack.setName(summary.getName());
        activityTrack.addTrackPoints(activityPoints);
        File cacheDir = GBApplication.getContext().getCacheDir();
        File rawCacheDir = new File(cacheDir, "gpx");
        rawCacheDir.mkdir();
        File gpxFile = new File(rawCacheDir, file.getName().replace(".fit", ".gpx"));
        GPXExporter gpxExporter = new GPXExporter();
        gpxExporter.performExport(activityTrack, gpxFile);
        return gpxFile;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static /* synthetic */ boolean lambda$convertFitToGpx$0(RecordData r) {
        return r instanceof FitRecord;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static /* synthetic */ boolean lambda$convertFitToGpx$2(ActivityPoint ap) {
        return ap.getLocation() != null;
    }
}
