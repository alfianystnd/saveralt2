package id.icapps.savera.activities;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import id.icapps.savera.C1661R;
import id.icapps.savera.GBApplication;
import id.icapps.savera.model.ActivityPoint;
import id.icapps.savera.model.GPSCoordinate;
import id.icapps.savera.service.devices.garmin.fit.FitFile;
import id.icapps.savera.service.devices.garmin.fit.RecordData;
import id.icapps.savera.service.devices.garmin.fit.messages.FitRecord;
import id.icapps.savera.util.gpx.GpxParseException;
import id.icapps.savera.util.gpx.GpxParser;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Function;
import java.util.function.Predicate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import p010j$.util.Collection;
import p010j$.util.Objects;
import p010j$.util.function.Function$CC;
import p010j$.util.function.Predicate$CC;
import p010j$.util.stream.Collectors;

/* loaded from: classes5.dex */
public class ActivitySummariesGpsFragment extends AbstractGBFragment {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) ActivitySummariesGpsFragment.class);
    private final int CANVAS_SIZE = 360;
    private ImageView gpsView;
    private File inputFile;

    @Override // androidx.fragment.app.Fragment
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View rootView = inflater.inflate(C1661R.layout.fragment_gps, container, false);
        this.gpsView = (ImageView) rootView.findViewById(C1661R.id.activitygpsview);
        if (this.inputFile != null) {
            processInBackgroundThread();
        }
        return rootView;
    }

    public void set_data(File inputFile) {
        this.inputFile = inputFile;
        if (this.gpsView != null) {
            processInBackgroundThread();
        }
    }

    private void processInBackgroundThread() {
        final Canvas canvas = createCanvas(this.gpsView);
        new Thread(new Runnable() { // from class: id.icapps.savera.activities.ActivitySummariesGpsFragment$$ExternalSyntheticLambda2
            @Override // java.lang.Runnable
            public final void run() {
                ActivitySummariesGpsFragment.this.m425x9df0b29c(canvas);
            }
        }).start();
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$processInBackgroundThread$0$id-icapps-savera-activities-ActivitySummariesGpsFragment */
    public /* synthetic */ void m425x9df0b29c(Canvas canvas) {
        List<GPSCoordinate> points = (List) Collection.EL.stream(getActivityPoints(this.inputFile)).map(new Function() { // from class: id.icapps.savera.activities.ActivitySummariesGpsFragment$$ExternalSyntheticLambda0
            @Override // java.util.function.Function
            public /* synthetic */ Function andThen(Function function) {
                return Function$CC.$default$andThen(this, function);
            }

            @Override // java.util.function.Function
            public final Object apply(Object obj) {
                return ((ActivityPoint) obj).getLocation();
            }

            @Override // java.util.function.Function
            public /* synthetic */ Function compose(Function function) {
                return Function$CC.$default$compose(this, function);
            }
        }).filter(new Predicate() { // from class: id.icapps.savera.activities.ActivitySummariesGpsFragment$$ExternalSyntheticLambda1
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
                return Objects.nonNull((GPSCoordinate) obj);
            }
        }).collect(Collectors.toList());
        if (!points.isEmpty()) {
            drawTrack(canvas, points);
        }
    }

    public static List<ActivityPoint> getActivityPoints(File trackFile) {
        List<ActivityPoint> points = new ArrayList<>();
        if (trackFile.getName().endsWith(".gpx")) {
            try {
                FileInputStream inputStream = new FileInputStream(trackFile);
                try {
                    GpxParser gpxParser = new GpxParser(inputStream);
                    points.addAll(gpxParser.getGpxFile().getActivityPoints());
                    inputStream.close();
                } finally {
                }
            } catch (GpxParseException e) {
                LOG.error("Failed to parse gpx file", (Throwable) e);
            } catch (IOException e2) {
                LOG.error("Failed to open {}", trackFile, e2);
            }
        } else if (trackFile.getName().endsWith(".fit")) {
            try {
                FitFile fitFile = FitFile.parseIncoming(trackFile);
                for (RecordData record : fitFile.getRecords()) {
                    if (record instanceof FitRecord) {
                        points.add(((FitRecord) record).toActivityPoint());
                    }
                }
            } catch (IOException e3) {
                LOG.error("Failed to open {}", trackFile, e3);
            } catch (Exception e4) {
                LOG.error("Failed to parse fit file", (Throwable) e4);
            }
        } else {
            LOG.warn("Unknown file type {}", trackFile.getName());
        }
        return points;
    }

    private void drawTrack(Canvas canvas, List<? extends GPSCoordinate> trackPoints) {
        double maxLat = ((GPSCoordinate) Collections.max(trackPoints, new GPSCoordinate.compareLatitude())).getLatitude();
        double minLat = ((GPSCoordinate) Collections.min(trackPoints, new GPSCoordinate.compareLatitude())).getLatitude();
        double maxLon = ((GPSCoordinate) Collections.max(trackPoints, new GPSCoordinate.compareLongitude())).getLongitude();
        double minLon = ((GPSCoordinate) Collections.min(trackPoints, new GPSCoordinate.compareLongitude())).getLongitude();
        double maxAlt = ((GPSCoordinate) Collections.max(trackPoints, new GPSCoordinate.compareElevation())).getAltitude();
        double minAlt = ((GPSCoordinate) Collections.min(trackPoints, new GPSCoordinate.compareElevation())).getAltitude();
        float scale_factor_w = (float) ((maxLon - minLon) / (maxLat - minLat));
        float scale_factor_h = (float) ((maxLat - minLat) / (maxLon - minLon));
        if (scale_factor_h > scale_factor_w) {
            scale_factor_h = 1.0f;
        } else {
            scale_factor_w = 1.0f;
        }
        Paint paint = new Paint(1);
        paint.setStrokeWidth(1.0f);
        float scale_factor_h2 = scale_factor_h;
        paint.setColor(getResources().getColor(C1661R.color.chart_activity_light));
        for (GPSCoordinate p : trackPoints) {
            double maxLat2 = maxLat;
            float lat = (float) ((p.getLatitude() - minLat) / (maxLat - minLat));
            double minLat2 = minLat;
            float lon = (float) ((p.getLongitude() - minLon) / (maxLon - minLon));
            float alt = (float) ((p.getAltitude() - minAlt) / (maxAlt - minAlt));
            paint.setStrokeWidth(alt + 1.0f);
            canvas.drawPoint(lon * 360.0f * scale_factor_w, 360.0f * lat * scale_factor_h2, paint);
            maxLon = maxLon;
            maxLat = maxLat2;
            minLat = minLat2;
        }
    }

    private Canvas createCanvas(ImageView imageView) {
        Bitmap bitmap = Bitmap.createBitmap(360, 360, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        canvas.drawColor(GBApplication.getWindowBackgroundColor(requireActivity()));
        imageView.setImageBitmap(bitmap);
        imageView.setScaleY(-1.0f);
        return canvas;
    }

    @Override // id.icapps.savera.activities.AbstractGBFragment
    protected CharSequence getTitle() {
        return null;
    }
}
