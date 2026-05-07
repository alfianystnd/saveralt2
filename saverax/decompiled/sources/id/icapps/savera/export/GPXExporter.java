package id.icapps.savera.export;

import android.util.Xml;
import cyanogenmod.providers.ThemesContract;
import de.cketti.library.changelog.ChangeLog;
import id.icapps.savera.GBApplication;
import id.icapps.savera.activities.HeartRateUtils;
import id.icapps.savera.entities.User;
import id.icapps.savera.export.ActivityTrackExporter;
import id.icapps.savera.model.ActivityPoint;
import id.icapps.savera.model.ActivityTrack;
import id.icapps.savera.model.GPSCoordinate;
import id.icapps.savera.util.DateTimeUtils;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.List;
import java.util.UUID;
import org.xmlpull.v1.XmlSerializer;

/* loaded from: classes6.dex */
public class GPXExporter implements ActivityTrackExporter {
    private static final String NS_GPX_PREFIX = "";
    private static final String NS_GPX_URI = "http://www.topografix.com/GPX/1/1";
    private static final String NS_TRACKPOINT_EXTENSION = "gpxtpx";
    private static final String NS_TRACKPOINT_EXTENSION_URI = "https://www8.garmin.com/xmlschemas/TrackPointExtensionv2.xsd";
    private static final String NS_XSI_URI = "http://www.w3.org/2001/XMLSchema-instance";
    private static final String OPENTRACKS_NAMESPACE_URI = "http://opentracksapp.com/xmlschemas/v1";
    private static final String OPENTRACKS_PREFIX = "opentracks";
    private static final String TOPOGRAFIX_NAMESPACE_XSD = "http://www.topografix.com/GPX/1/1/gpx.xsd";
    private String creator;
    private boolean includeHeartRate = true;
    private boolean includeHeartRateOfNearestSample = true;

    @Override // id.icapps.savera.export.ActivityTrackExporter
    public void performExport(ActivityTrack track, File targetFile) throws IOException, ActivityTrackExporter.GPXTrackEmptyException {
        String encoding = StandardCharsets.UTF_8.name();
        XmlSerializer ser = Xml.newSerializer();
        FileOutputStream outputStream = new FileOutputStream(targetFile);
        try {
            ser.setOutput(outputStream, encoding);
            ser.startDocument(encoding, Boolean.TRUE);
            ser.setPrefix("xsi", NS_XSI_URI);
            ser.setPrefix(NS_TRACKPOINT_EXTENSION, NS_TRACKPOINT_EXTENSION_URI);
            ser.setPrefix("", NS_GPX_URI);
            ser.setPrefix(OPENTRACKS_PREFIX, OPENTRACKS_NAMESPACE_URI);
            ser.startTag(NS_GPX_URI, "gpx");
            ser.attribute(null, ChangeLog.ReleaseTag.ATTRIBUTE_VERSION, "1.1");
            if (this.creator != null) {
                ser.attribute(null, "creator", this.creator);
            } else {
                ser.attribute(null, "creator", GBApplication.app().getNameAndVersion());
            }
            ser.attribute(NS_XSI_URI, "schemaLocation", "http://www.topografix.com/GPX/1/1 http://www.topografix.com/GPX/1/1/gpx.xsd");
            exportMetadata(ser, track);
            exportTrack(ser, track);
            ser.endTag(NS_GPX_URI, "gpx");
            ser.endDocument();
            ser.flush();
            outputStream.close();
        } catch (Throwable th) {
            try {
                outputStream.close();
            } catch (Throwable th2) {
                th.addSuppressed(th2);
            }
            throw th;
        }
    }

    private void exportMetadata(XmlSerializer ser, ActivityTrack track) throws IOException {
        ser.startTag(NS_GPX_URI, "metadata");
        if (track.getName() != null) {
            ser.startTag(NS_GPX_URI, "name").text(track.getName()).endTag(NS_GPX_URI, "name");
        }
        User user = track.getUser();
        if (user != null) {
            ser.startTag(NS_GPX_URI, ThemesContract.ThemesColumns.AUTHOR);
            ser.startTag(NS_GPX_URI, "name").text(user.getName()).endTag(NS_GPX_URI, "name");
            ser.endTag(NS_GPX_URI, ThemesContract.ThemesColumns.AUTHOR);
        }
        ser.startTag(NS_GPX_URI, "time").text(formatTime(new Date())).endTag(NS_GPX_URI, "time");
        ser.endTag(NS_GPX_URI, "metadata");
    }

    private String formatTime(Date date) {
        return DateTimeUtils.formatIso8601(date);
    }

    private void exportTrack(XmlSerializer ser, ActivityTrack track) throws IOException, ActivityTrackExporter.GPXTrackEmptyException {
        String uuid = UUID.randomUUID().toString();
        ser.startTag(NS_GPX_URI, "trk");
        ser.startTag(NS_GPX_URI, "extensions");
        ser.startTag(NS_GPX_URI, "opentracks:trackid").text(uuid).endTag(NS_GPX_URI, "opentracks:trackid");
        ser.endTag(NS_GPX_URI, "extensions");
        List<List<ActivityPoint>> segments = track.getSegments();
        boolean atLeastOnePointExported = false;
        for (List<ActivityPoint> segment : segments) {
            if (!segment.isEmpty()) {
                ser.startTag(NS_GPX_URI, "trkseg");
                for (ActivityPoint point : segment) {
                    atLeastOnePointExported |= exportTrackPoint(ser, point, segment);
                }
                ser.endTag(NS_GPX_URI, "trkseg");
            }
        }
        if (!atLeastOnePointExported) {
            throw new ActivityTrackExporter.GPXTrackEmptyException();
        }
        ser.endTag(NS_GPX_URI, "trk");
    }

    private boolean exportTrackPoint(XmlSerializer ser, ActivityPoint point, List<ActivityPoint> trackPoints) throws IOException {
        GPSCoordinate location = point.getLocation();
        if (location == null) {
            return false;
        }
        ser.startTag(NS_GPX_URI, "trkpt");
        ser.attribute(null, "lon", formatDouble(location.getLongitude()));
        ser.attribute(null, "lat", formatDouble(location.getLatitude()));
        if (location.getAltitude() != -20000.0d) {
            ser.startTag(NS_GPX_URI, "ele").text(formatDouble(location.getAltitude())).endTag(NS_GPX_URI, "ele");
        }
        ser.startTag(NS_GPX_URI, "time").text(DateTimeUtils.formatIso8601UTC(point.getTime())).endTag(NS_GPX_URI, "time");
        String description = point.getDescription();
        if (description != null) {
            ser.startTag(NS_GPX_URI, "desc").text(description).endTag(NS_GPX_URI, "desc");
        }
        exportTrackpointExtensions(ser, point, trackPoints);
        ser.endTag(NS_GPX_URI, "trkpt");
        return true;
    }

    private void exportTrackpointExtensions(XmlSerializer ser, ActivityPoint point, List<ActivityPoint> trackPoints) throws IOException {
        ActivityPoint closestPointItem;
        if (!this.includeHeartRate) {
            return;
        }
        float speed = point.getSpeed();
        int cadence = point.getCadence();
        int hr = point.getHeartRate();
        if (!HeartRateUtils.getInstance().isValidHeartRateValue(hr) && this.includeHeartRateOfNearestSample && (closestPointItem = findClosestSensibleActivityPoint(point.getTime(), trackPoints)) != null) {
            hr = closestPointItem.getHeartRate();
        }
        boolean exportHr = HeartRateUtils.getInstance().isValidHeartRateValue(hr) && this.includeHeartRate;
        if (!exportHr && speed < 0.0f && cadence < 0) {
            return;
        }
        ser.startTag(NS_GPX_URI, "extensions");
        ser.setPrefix(NS_TRACKPOINT_EXTENSION, NS_TRACKPOINT_EXTENSION_URI);
        ser.startTag(NS_TRACKPOINT_EXTENSION_URI, "TrackPointExtension");
        if (exportHr) {
            ser.startTag(NS_TRACKPOINT_EXTENSION_URI, "hr").text(String.valueOf(hr)).endTag(NS_TRACKPOINT_EXTENSION_URI, "hr");
        }
        if (cadence >= 0) {
            ser.startTag(NS_TRACKPOINT_EXTENSION_URI, "cad").text(String.valueOf(cadence)).endTag(NS_TRACKPOINT_EXTENSION_URI, "cad");
        }
        if (speed >= 0.0f) {
            ser.startTag(NS_TRACKPOINT_EXTENSION_URI, "speed").text(formatDouble(speed)).endTag(NS_TRACKPOINT_EXTENSION_URI, "speed");
        }
        ser.endTag(NS_TRACKPOINT_EXTENSION_URI, "TrackPointExtension");
        ser.endTag(NS_GPX_URI, "extensions");
    }

    private ActivityPoint findClosestSensibleActivityPoint(Date time, List<ActivityPoint> trackPoints) {
        ActivityPoint closestPointItem = null;
        HeartRateUtils heartRateUtilsInstance = HeartRateUtils.getInstance();
        long lowestDifference = 120000;
        for (ActivityPoint pointItem : trackPoints) {
            int hrItem = pointItem.getHeartRate();
            if (heartRateUtilsInstance.isValidHeartRateValue(hrItem)) {
                Date timeItem = pointItem.getTime();
                if (timeItem.after(time) || timeItem.equals(time)) {
                    break;
                }
                long difference = time.getTime() - timeItem.getTime();
                if (difference < lowestDifference) {
                    lowestDifference = difference;
                    closestPointItem = pointItem;
                }
            }
        }
        return closestPointItem;
    }

    private String formatDouble(double value) {
        return new BigDecimal(value).setScale(6, RoundingMode.HALF_UP).toPlainString();
    }

    public String getCreator() {
        return this.creator;
    }

    public void setCreator(String creator) {
        this.creator = creator;
    }

    public void setIncludeHeartRate(boolean includeHeartRate) {
        this.includeHeartRate = includeHeartRate;
    }

    public boolean isIncludeHeartRate() {
        return this.includeHeartRate;
    }
}
